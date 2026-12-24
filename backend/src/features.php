<?php
declare(strict_types=1);

/**
 * Fitur interaksi pembaca: ulasan & rating, komentar per bab, ganti/lupa kata sandi,
 * dan sinkronisasi data pembaca (koleksi, progres, bab terbuka, saldo, riwayat transaksi).
 *
 * Catatan kode HTTP: 401 hanya dipakai untuk token yang tidak valid (klien menganggapnya
 * "sesi berakhir"). Galat lain — sandi lama salah, kode pemulihan salah, dsb. — memakai 403/400/422/429.
 */

const BATAS_ULASAN = 500;
const BATAS_KOMENTAR = 500;
const JEDA_KOMENTAR_MS = 5000;
const JEDA_LUPA_SANDI_MS = 60000;
const MASA_KODE_MS = 600000;      // 10 menit
const MAKS_PERCOBAAN_KODE = 5;
const MAKS_UKURAN_STATE = 1048576; // 1 MB

// =====================================================================================
// Bantuan umum
// =====================================================================================

/** Akun pemilik token bila valid; null (tanpa galat) bila tamu atau token salah. */
function userOpsional(): ?array
{
    $token = bearerToken();
    if ($token === null) return null;
    $st = db()->prepare('SELECT * FROM auth_tokens WHERE token_hash = ? LIMIT 1');
    $st->execute([hash('sha256', $token)]);
    $row = $st->fetch();
    if (!$row || (int) $row['expires_at'] < nowMs()) return null;
    $user = findUserById($row['user_id']);
    return ($user && (int) $user['is_active']) ? $user : null;
}

function karyaAtau404(string $id): array
{
    return findWork($id) ?? fail(404, 'NOT_FOUND', 'Karya tidak ditemukan');
}

/** Bilangan bulat dari JSON (int atau string angka bulat); null bila bukan. */
function bacaInt(mixed $v): ?int
{
    if (is_int($v)) return $v;
    if (is_string($v) && preg_match('/^-?\d{1,12}$/', $v)) return (int) $v;
    return null;
}

// =====================================================================================
// Ulasan & rating
// =====================================================================================

/** Rating tampilan: basis dari admin dicampur dengan ulasan pembaca (basis dihitung bobot 5 ulasan). */
function hitungRating(float $base, int $jumlahBintang, int $jumlah): float
{
    if ($jumlah === 0) return round($base, 1);
    if ($base <= 0) return round($jumlahBintang / $jumlah, 1);
    return round(($base * 5 + $jumlahBintang) / (5 + $jumlah), 1);
}

/** Menghitung ulang works.rating dari base_rating + ulasan; mengembalikan nilai barunya. */
function hitungUlangRating(string $workId): float
{
    $st = db()->prepare('SELECT IFNULL(SUM(rating), 0) AS total, COUNT(*) AS jumlah FROM reviews WHERE work_id = ?');
    $st->execute([$workId]);
    $r = $st->fetch();
    $st = db()->prepare('SELECT base_rating FROM works WHERE id = ?');
    $st->execute([$workId]);
    $base = (float) ($st->fetchColumn() ?: 0);
    $rating = hitungRating($base, (int) $r['total'], (int) $r['jumlah']);
    db()->prepare('UPDATE works SET rating = ? WHERE id = ?')->execute([$rating, $workId]);
    return $rating;
}

function ringkasanUlasan(string $workId): array
{
    $st = db()->prepare('SELECT rating, COUNT(*) AS n FROM reviews WHERE work_id = ? GROUP BY rating');
    $st->execute([$workId]);
    $sebaran = ['1' => 0, '2' => 0, '3' => 0, '4' => 0, '5' => 0];
    $jumlah = 0;
    $total = 0;
    foreach ($st->fetchAll() as $r) {
        $sebaran[(string) $r['rating']] = (int) $r['n'];
        $jumlah += (int) $r['n'];
        $total += (int) $r['rating'] * (int) $r['n'];
    }
    return [
        'average' => $jumlah === 0 ? 0.0 : round($total / $jumlah, 1),
        'count' => $jumlah,
        'distribution' => $sebaran,
    ];
}

function reviewJson(array $r): array
{
    return [
        'id' => (int) $r['id'],
        'workId' => $r['work_id'],
        'userId' => $r['user_id'],
        'username' => $r['username'],
        'displayName' => $r['display_name'],
        'rating' => (int) $r['rating'],
        'body' => $r['body'],
        'createdAt' => (int) $r['created_at'],
        'updatedAt' => (int) $r['updated_at'],
    ];
}

function ambilUlasan(string $where, array $args): ?array
{
    $st = db()->prepare(
        'SELECT v.*, u.username, u.display_name FROM reviews v JOIN users u ON u.id = v.user_id WHERE ' . $where . ' LIMIT 1'
    );
    $st->execute($args);
    return $st->fetch() ?: null;
}

function listReviews(string $workId): void
{
    $work = karyaAtau404($workId);
    $limit = max(1, min(50, (int) ($_GET['limit'] ?? 10)));
    $offset = max(0, (int) ($_GET['offset'] ?? 0));

    $st = db()->prepare(
        'SELECT v.*, u.username, u.display_name FROM reviews v JOIN users u ON u.id = v.user_id
         WHERE v.work_id = ? ORDER BY v.updated_at DESC, v.id DESC LIMIT ' . ($limit + 1) . ' OFFSET ' . $offset
    );
    $st->execute([$workId]);
    $baris = $st->fetchAll();
    $adaLagi = count($baris) > $limit;
    $baris = array_slice($baris, 0, $limit);

    $mine = null;
    if ($user = userOpsional()) {
        $punya = ambilUlasan('v.work_id = ? AND v.user_id = ?', [$workId, $user['id']]);
        $mine = $punya ? reviewJson($punya) : null;
    }
    ok('Ulasan karya', [
        'summary' => ringkasanUlasan($workId),
        'rating' => (float) $work['rating'],
        'mine' => $mine,
        'reviews' => array_map('reviewJson', $baris),
        'hasMore' => $adaLagi,
    ]);
}

function putReview(string $workId): void
{
    $user = requireAuth();
    $work = karyaAtau404($workId);
    if ($work['owner_id'] !== null && $work['owner_id'] === $user['id']) {
        fail(403, 'OWN_WORK', 'Penulis tidak dapat menilai karyanya sendiri');
    }
    $b = jsonBody();
    $bintang = bacaInt($b['rating'] ?? null);
    if ($bintang === null || $bintang < 1 || $bintang > 5) {
        fail(422, 'VALIDATION', 'Rating harus berupa angka 1 sampai 5');
    }
    $isi = isset($b['body']) ? $b['body'] : '';
    if (!is_string($isi)) fail(422, 'VALIDATION', 'Isi ulasan harus berupa teks');
    $isi = trim($isi);
    if (mb_strlen($isi) > BATAS_ULASAN) {
        fail(422, 'VALIDATION', 'Ulasan maksimal ' . BATAS_ULASAN . ' karakter');
    }

    $now = nowMs();
    $lama = ambilUlasan('v.work_id = ? AND v.user_id = ?', [$workId, $user['id']]);
    if ($lama) {
        db()->prepare('UPDATE reviews SET rating = ?, body = ?, updated_at = ? WHERE id = ?')
            ->execute([$bintang, $isi, $now, $lama['id']]);
        $id = (int) $lama['id'];
        $status = 200;
    } else {
        db()->prepare(
            'INSERT INTO reviews (work_id, user_id, rating, body, created_at, updated_at) VALUES (?, ?, ?, ?, ?, ?)'
        )->execute([$workId, $user['id'], $bintang, $isi, $now, $now]);
        $id = (int) db()->lastInsertId();
        $status = 201;
    }
    $rating = hitungUlangRating($workId);
    $review = ambilUlasan('v.id = ?', [$id]);
    ok($status === 201 ? 'Ulasan tersimpan' : 'Ulasan diperbarui', [
        'review' => reviewJson($review),
        'summary' => ringkasanUlasan($workId),
        'rating' => $rating,
    ], $status);
}

function deleteMyReview(string $workId): void
{
    $user = requireAuth();
    karyaAtau404($workId);
    $punya = ambilUlasan('v.work_id = ? AND v.user_id = ?', [$workId, $user['id']]);
    if (!$punya) fail(404, 'NOT_FOUND', 'Kamu belum menulis ulasan untuk karya ini');
    db()->prepare('DELETE FROM reviews WHERE id = ?')->execute([$punya['id']]);
    $rating = hitungUlangRating($workId);
    ok('Ulasan dihapus', ['summary' => ringkasanUlasan($workId), 'rating' => $rating]);
}

function deleteReview(int $id): void
{
    $user = requireAuth();
    $ulasan = ambilUlasan('v.id = ?', [$id]) ?? fail(404, 'NOT_FOUND', 'Ulasan tidak ditemukan');
    if ($user['role'] !== 'ADMIN' && $ulasan['user_id'] !== $user['id']) {
        fail(403, 'FORBIDDEN', 'Hanya penulis ulasan atau admin yang boleh menghapus ulasan ini');
    }
    db()->prepare('DELETE FROM reviews WHERE id = ?')->execute([$id]);
    $rating = hitungUlangRating($ulasan['work_id']);
    ok('Ulasan dihapus', ['summary' => ringkasanUlasan($ulasan['work_id']), 'rating' => $rating]);
}

// =====================================================================================
// Komentar per bab
// =====================================================================================

function commentJson(array $r, ?string $ownerId): array
{
    return [
        'id' => (int) $r['id'],
        'workId' => $r['work_id'],
        'chapterIndex' => (int) $r['chapter_index'],
        'userId' => $r['user_id'],
        'username' => $r['username'],
        'displayName' => $r['display_name'],
        'isWorkOwner' => $ownerId !== null && $r['user_id'] === $ownerId,
        'body' => $r['body'],
        'createdAt' => (int) $r['created_at'],
    ];
}

function babAtau404(string $workId, int $nomor): array
{
    $work = karyaAtau404($workId);
    $st = db()->prepare('SELECT COUNT(*) FROM chapters WHERE work_id = ? AND chapter_index = ?');
    $st->execute([$workId, $nomor]);
    if ((int) $st->fetchColumn() === 0) fail(404, 'NOT_FOUND', 'Bab tidak ditemukan');
    return $work;
}

function totalKomentar(string $workId, int $nomor): int
{
    $st = db()->prepare('SELECT COUNT(*) FROM comments WHERE work_id = ? AND chapter_index = ?');
    $st->execute([$workId, $nomor]);
    return (int) $st->fetchColumn();
}

function listComments(string $workId, int $nomor): void
{
    $work = babAtau404($workId, $nomor);
    $limit = max(1, min(50, (int) ($_GET['limit'] ?? 20)));
    $sql = 'SELECT c.*, u.username, u.display_name FROM comments c JOIN users u ON u.id = c.user_id
            WHERE c.work_id = ? AND c.chapter_index = ?';
    $args = [$workId, $nomor];
    if (isset($_GET['before']) && (int) $_GET['before'] > 0) {
        $sql .= ' AND c.id < ?';
        $args[] = (int) $_GET['before'];
    }
    $sql .= ' ORDER BY c.id DESC LIMIT ' . ($limit + 1);
    $st = db()->prepare($sql);
    $st->execute($args);
    $baris = $st->fetchAll();
    $adaLagi = count($baris) > $limit;
    $baris = array_slice($baris, 0, $limit);
    ok('Komentar bab', [
        'total' => totalKomentar($workId, $nomor),
        'comments' => array_map(static fn ($r) => commentJson($r, $work['owner_id']), $baris),
        'hasMore' => $adaLagi,
    ]);
}

function createComment(string $workId, int $nomor): void
{
    $user = requireAuth();
    $work = babAtau404($workId, $nomor);
    $isi = jsonBody()['body'] ?? '';
    if (!is_string($isi)) fail(422, 'VALIDATION', 'Isi komentar harus berupa teks');
    $isi = trim($isi);
    if ($isi === '') fail(422, 'VALIDATION', 'Komentar belum diisi');
    if (mb_strlen($isi) > BATAS_KOMENTAR) {
        fail(422, 'VALIDATION', 'Komentar maksimal ' . BATAS_KOMENTAR . ' karakter');
    }

    $now = nowMs();
    $st = db()->prepare('SELECT MAX(created_at) FROM comments WHERE user_id = ?');
    $st->execute([$user['id']]);
    $terakhir = $st->fetchColumn();
    if ($terakhir !== null && $terakhir !== false && $now - (int) $terakhir < JEDA_KOMENTAR_MS) {
        fail(429, 'TOO_FAST', 'Terlalu cepat, tunggu beberapa detik');
    }

    db()->prepare(
        'INSERT INTO comments (work_id, chapter_index, user_id, body, created_at) VALUES (?, ?, ?, ?, ?)'
    )->execute([$workId, $nomor, $user['id'], $isi, $now]);
    $id = (int) db()->lastInsertId();
    $st = db()->prepare(
        'SELECT c.*, u.username, u.display_name FROM comments c JOIN users u ON u.id = c.user_id WHERE c.id = ?'
    );
    $st->execute([$id]);
    ok('Komentar terkirim', [
        'comment' => commentJson($st->fetch(), $work['owner_id']),
        'total' => totalKomentar($workId, $nomor),
    ], 201);
}

function deleteComment(int $id): void
{
    $user = requireAuth();
    $st = db()->prepare('SELECT * FROM comments WHERE id = ?');
    $st->execute([$id]);
    $c = $st->fetch() ?: fail(404, 'NOT_FOUND', 'Komentar tidak ditemukan');
    $work = findWork($c['work_id']);
    $pemilikKarya = $work && $work['owner_id'] !== null && $work['owner_id'] === $user['id'];
    if ($user['role'] !== 'ADMIN' && $c['user_id'] !== $user['id'] && !$pemilikKarya) {
        fail(403, 'FORBIDDEN', 'Hanya penulis komentar, pemilik karya, atau admin yang boleh menghapus komentar ini');
    }
    db()->prepare('DELETE FROM comments WHERE id = ?')->execute([$id]);
    ok('Komentar dihapus', ['total' => totalKomentar($c['work_id'], (int) $c['chapter_index'])]);
}

// =====================================================================================
// Kata sandi
// =====================================================================================

function changePassword(): void
{
    $user = requireAuth();
    $b = jsonBody();
    $lama = str($b, 'oldPassword');
    $baru = str($b, 'newPassword');
    if (!password_verify($lama, $user['password_hash'])) {
        fail(403, 'WRONG_PASSWORD', 'Kata sandi lama salah');
    }
    if ($e = periksaSandi($baru)) fail(422, 'VALIDATION', $e);
    if ($baru === $lama) fail(422, 'VALIDATION', 'Kata sandi baru tidak boleh sama dengan yang lama');

    db()->prepare('UPDATE users SET password_hash = ? WHERE id = ?')
        ->execute([password_hash($baru, PASSWORD_BCRYPT), $user['id']]);
    // Sesi di perangkat lain dicabut; sesi yang sedang dipakai tetap berlaku.
    db()->prepare('DELETE FROM auth_tokens WHERE user_id = ? AND token_hash <> ?')
        ->execute([$user['id'], $user['_token_hash']]);
    ok('Kata sandi diganti');
}

/** Akun untuk alur lupa sandi; menghentikan permintaan bila tidak boleh memakai fitur ini. */
function akunLupaSandi(string $username): array
{
    $akun = findUserByUsername(strtolower(trim($username))) ?? fail(404, 'NOT_FOUND', 'Nama akun tidak terdaftar');
    if ($akun['role'] === 'ADMIN') {
        fail(403, 'ADMIN_NOT_ALLOWED', 'Akun admin tidak dapat memakai fitur ini. Minta admin lain mengatur ulang kata sandimu.');
    }
    if (!(int) $akun['is_active']) fail(403, 'INACTIVE', 'Akun dinonaktifkan oleh admin');
    return $akun;
}

function forgotPassword(): void
{
    $username = strtolower(trim(str(jsonBody(), 'username')));
    if ($username === '') fail(422, 'VALIDATION', 'Nama akun belum diisi');
    $akun = akunLupaSandi($username);

    $now = nowMs();
    $st = db()->prepare('SELECT created_at FROM password_resets WHERE user_id = ?');
    $st->execute([$akun['id']]);
    $sebelumnya = $st->fetchColumn();
    if ($sebelumnya !== false && $now - (int) $sebelumnya < JEDA_LUPA_SANDI_MS) {
        fail(429, 'TOO_FAST', 'Permintaan terlalu sering, coba lagi sebentar lagi');
    }

    $kode = str_pad((string) random_int(0, 999999), 6, '0', STR_PAD_LEFT);
    db()->prepare(
        'INSERT INTO password_resets (user_id, code_hash, expires_at, attempts, created_at) VALUES (?, ?, ?, 0, ?)
         ON DUPLICATE KEY UPDATE code_hash = VALUES(code_hash), expires_at = VALUES(expires_at), attempts = 0, created_at = VALUES(created_at)'
    )->execute([$akun['id'], password_hash($kode, PASSWORD_BCRYPT), $now + MASA_KODE_MS, $now]);

    // "Email simulasi": kode ditulis ke berkas log, bukan dikirim ke surel sungguhan.
    $folder = __DIR__ . '/../storage';
    if (!is_dir($folder)) @mkdir($folder, 0775, true);
    @file_put_contents(
        $folder . '/outbox.log',
        date('Y-m-d H:i:s') . "\t" . $akun['username'] . "\t" . $kode . "\n",
        FILE_APPEND | LOCK_EX
    );

    ok('Kode pemulihan dibuat', [
        'expiresInSeconds' => (int) (MASA_KODE_MS / 1000),
        'channel' => 'simulasi',
        'demoCode' => !empty(config()['demo_reset_code']) ? $kode : null,
    ]);
}

function resetPassword(): void
{
    $b = jsonBody();
    $username = strtolower(trim(str($b, 'username')));
    $kode = trim(str($b, 'code'));
    $baru = str($b, 'newPassword');
    if ($username === '') fail(422, 'VALIDATION', 'Nama akun belum diisi');
    if ($e = periksaSandi($baru)) fail(422, 'VALIDATION', $e);

    $akun = findUserByUsername($username);
    if ($akun && $akun['role'] === 'ADMIN') {
        fail(403, 'ADMIN_NOT_ALLOWED', 'Akun admin tidak dapat memakai fitur ini. Minta admin lain mengatur ulang kata sandimu.');
    }
    $tidakAda = 'Kode pemulihan tidak ditemukan atau sudah kedaluwarsa. Minta kode baru.';
    if (!$akun || !(int) $akun['is_active']) fail(400, 'CODE_INVALID', $tidakAda);

    $st = db()->prepare('SELECT * FROM password_resets WHERE user_id = ?');
    $st->execute([$akun['id']]);
    $reset = $st->fetch();
    if (!$reset || (int) $reset['expires_at'] < nowMs()) {
        if ($reset) db()->prepare('DELETE FROM password_resets WHERE user_id = ?')->execute([$akun['id']]);
        fail(400, 'CODE_INVALID', $tidakAda);
    }

    if (!password_verify($kode, $reset['code_hash'])) {
        $percobaan = (int) $reset['attempts'] + 1;
        if ($percobaan >= MAKS_PERCOBAAN_KODE) {
            db()->prepare('DELETE FROM password_resets WHERE user_id = ?')->execute([$akun['id']]);
            fail(429, 'TOO_MANY_ATTEMPTS', 'Terlalu banyak kode yang salah. Minta kode baru.');
        }
        db()->prepare('UPDATE password_resets SET attempts = ? WHERE user_id = ?')->execute([$percobaan, $akun['id']]);
        fail(400, 'CODE_INVALID', 'Kode salah, sisa percobaan ' . (MAKS_PERCOBAAN_KODE - $percobaan));
    }

    db()->prepare('UPDATE users SET password_hash = ? WHERE id = ?')
        ->execute([password_hash($baru, PASSWORD_BCRYPT), $akun['id']]);
    db()->prepare('DELETE FROM password_resets WHERE user_id = ?')->execute([$akun['id']]);
    db()->prepare('DELETE FROM auth_tokens WHERE user_id = ?')->execute([$akun['id']]);
    catatLogin($akun['id'], $akun['username'], $akun['role'], true, 'PASSWORD_RESET');
    ok('Kata sandi berhasil diatur ulang. Silakan masuk dengan kata sandi baru.');
}

// =====================================================================================
// Sinkronisasi data pembaca
// =====================================================================================

function getState(): void
{
    $user = requireAuth();
    $st = db()->prepare('SELECT * FROM user_state WHERE user_id = ?');
    $st->execute([$user['id']]);
    $row = $st->fetch();
    if (!$row) ok('Belum ada data tersimpan', null);
    $data = json_decode($row['data'], true) ?: [];
    ok('Data pembaca', [
        'revision' => (int) $row['revision'],
        'updatedAt' => (int) $row['updated_at'],
        'balance' => (int) ($data['balance'] ?? 0),
        'bookmarks' => $data['bookmarks'] ?? [],
        'progress' => $data['progress'] ?? [],
        'unlocked' => $data['unlocked'] ?? [],
        'transactions' => $data['transactions'] ?? [],
    ]);
}

/** Memvalidasi & menormalkan satu daftar; $baca mengubah satu elemen mentah menjadi bentuk bersih atau null. */
function normalkanDaftar(array $b, string $kunci, int $maks, callable $baca): array
{
    if (!array_key_exists($kunci, $b) || !is_array($b[$kunci]) || !array_is_list($b[$kunci])) {
        fail(422, 'VALIDATION', "Field $kunci harus berupa daftar");
    }
    if (count($b[$kunci]) > $maks) fail(422, 'VALIDATION', "Field $kunci maksimal $maks elemen");
    $hasil = [];
    foreach ($b[$kunci] as $i => $e) {
        $bersih = is_array($e) ? $baca($e) : null;
        if ($bersih === null) fail(422, 'VALIDATION', "Field $kunci elemen ke-" . ($i + 1) . ' tidak valid');
        $hasil[] = $bersih;
    }
    return $hasil;
}

function teksState(mixed $v, int $maks, bool $boleKosong = false): ?string
{
    if (!is_string($v)) return null;
    $v = mb_substr($v, 0, $maks);
    return ($v === '' && !$boleKosong) ? null : $v;
}

function putState(): void
{
    $user = requireAuth();
    $mentah = file_get_contents('php://input');
    if ($mentah === false || strlen($mentah) > MAKS_UKURAN_STATE) {
        fail(422, 'VALIDATION', 'Ukuran data melebihi 1 MB');
    }
    $b = json_decode($mentah, true);
    if (!is_array($b)) fail(400, 'BAD_JSON', 'Isi permintaan harus berupa JSON yang valid');

    $saldo = $b['balance'] ?? null;
    if (!is_int($saldo) || $saldo < 0 || $saldo > 100000000) {
        fail(422, 'VALIDATION', 'balance harus bilangan bulat 0 sampai 100.000.000');
    }

    $waktu = static fn ($v) => is_int($v) && $v >= 0 ? $v : null;
    $data = [
        'balance' => $saldo,
        'bookmarks' => normalkanDaftar($b, 'bookmarks', 1000, static function (array $e) use ($waktu) {
            $id = teksState($e['workId'] ?? null, 40);
            $t = $waktu($e['savedAt'] ?? null);
            return ($id === null || $t === null) ? null : ['workId' => $id, 'savedAt' => $t];
        }),
        'progress' => normalkanDaftar($b, 'progress', 1000, static function (array $e) use ($waktu) {
            $id = teksState($e['workId'] ?? null, 40);
            $bab = $e['lastChapterIndex'] ?? null;
            $t = $waktu($e['updatedAt'] ?? null);
            if ($id === null || $t === null || !is_int($bab) || $bab < 0 || $bab > 100000) return null;
            return ['workId' => $id, 'lastChapterIndex' => $bab, 'updatedAt' => $t];
        }),
        'unlocked' => normalkanDaftar($b, 'unlocked', 1000, static function (array $e) use ($waktu) {
            $id = teksState($e['workId'] ?? null, 40);
            $bab = $e['chapterIndex'] ?? null;
            $t = $waktu($e['unlockedAt'] ?? null);
            if ($id === null || $t === null || !is_int($bab) || $bab < 1 || $bab > 100000) return null;
            return ['workId' => $id, 'chapterIndex' => $bab, 'unlockedAt' => $t];
        }),
        'transactions' => normalkanDaftar($b, 'transactions', 300, static function (array $e) use ($waktu) {
            $jenis = $e['type'] ?? null;
            $jumlah = $e['amount'] ?? null;
            $ket = teksState($e['description'] ?? null, 200, true);
            $t = $waktu($e['createdAt'] ?? null);
            if (!in_array($jenis, ['TOPUP', 'SPEND', 'BONUS'], true)) return null;
            if (!is_int($jumlah) || abs($jumlah) > 100000000 || $ket === null || $t === null) return null;
            return ['type' => $jenis, 'amount' => $jumlah, 'description' => $ket, 'createdAt' => $t];
        }),
    ];

    $now = nowMs();
    db()->prepare(
        'INSERT INTO user_state (user_id, revision, data, updated_at) VALUES (?, 1, ?, ?)
         ON DUPLICATE KEY UPDATE revision = revision + 1, data = VALUES(data), updated_at = VALUES(updated_at)'
    )->execute([$user['id'], json_encode($data, JSON_UNESCAPED_UNICODE | JSON_UNESCAPED_SLASHES), $now]);
    $st = db()->prepare('SELECT revision FROM user_state WHERE user_id = ?');
    $st->execute([$user['id']]);
    ok('Data pembaca tersimpan', ['revision' => (int) $st->fetchColumn(), 'updatedAt' => $now]);
}
