<?php
declare(strict_types=1);

/**
 * Endpoint katalog karya & bab. Aturan validasi dan hak akses sengaja identik dengan
 * ValidasiKarya / KaryaRepository di aplikasi Android.
 *
 *  - Membaca katalog: publik.
 *  - Membuat karya: akun mana pun (pemiliknya akun itu); admin boleh membuat karya resmi (tanpa pemilik).
 *  - Mengubah / menghapus karya & bab: admin, atau pemilik karya.
 *  - rating, readerCount, isFeatured hanya boleh diatur admin.
 */

const GENRE_URUT = ['ROMANCE', 'FANTASY', 'ACTION', 'COMEDY', 'HORROR', 'MYSTERY', 'DRAMA', 'SLICE_OF_LIFE'];

// ----- Representasi data -----

function workJson(array $r): array
{
    return [
        'id' => $r['id'],
        'title' => $r['title'],
        'author' => $r['author'],
        'type' => $r['type'],
        'genre' => $r['genre'],
        'tagline' => $r['tagline'],
        'synopsis' => $r['synopsis'],
        'rating' => (float) $r['rating'],
        'readerCount' => (int) $r['reader_count'],
        'releaseOrder' => (int) $r['release_order'],
        'coverSeed' => (int) $r['cover_seed'],
        'isFeatured' => (bool) $r['is_featured'],
        'ownerId' => $r['owner_id'],
        'createdAt' => (int) $r['created_at'],
        'chapterCount' => isset($r['chapter_count']) ? (int) $r['chapter_count'] : null,
    ];
}

function chapterJson(array $r): array
{
    return [
        'workId' => $r['work_id'],
        'chapterIndex' => (int) $r['chapter_index'],
        'title' => $r['title'],
        'body' => $r['body'],
        'isPremium' => (bool) $r['is_premium'],
        'priceKakoin' => (int) $r['price_kakoin'],
    ];
}

function findWork(string $id): ?array
{
    $st = db()->prepare(
        'SELECT w.*, (SELECT COUNT(*) FROM chapters c WHERE c.work_id = w.id) AS chapter_count
         FROM works w WHERE w.id = ? LIMIT 1'
    );
    $st->execute([$id]);
    return $st->fetch() ?: null;
}

function chaptersOf(string $workId): array
{
    $st = db()->prepare('SELECT * FROM chapters WHERE work_id = ? ORDER BY chapter_index ASC');
    $st->execute([$workId]);
    return array_map('chapterJson', $st->fetchAll());
}

function boleKelola(array $work, array $user): bool
{
    return $user['role'] === 'ADMIN' || ($work['owner_id'] !== null && $work['owner_id'] === $user['id']);
}

function wajibKelola(string $workId, array $user): array
{
    $work = findWork($workId) ?? fail(404, 'NOT_FOUND', 'Karya tidak ditemukan');
    if (!boleKelola($work, $user)) {
        fail(403, 'NOT_OWNER', 'Karya ini bukan milikmu, jadi tidak dapat diubah');
    }
    return $work;
}

// ----- Validasi (cermin ValidasiKarya.kt) -----

function periksaKarya(array $d): ?string
{
    $judul = trim($d['title']);
    $len = mb_strlen($judul);
    if ($judul === '') return 'Judul belum diisi';
    if ($len < 3) return 'Judul minimal 3 karakter';
    if ($len > 80) return 'Judul maksimal 80 karakter';

    $penulis = trim($d['author']);
    if ($penulis === '') return 'Nama penulis belum diisi';
    if (mb_strlen($penulis) > 60) return 'Nama penulis maksimal 60 karakter';

    if (mb_strlen(trim($d['tagline'])) > 120) return 'Tagline maksimal 120 karakter';

    $sin = mb_strlen(trim($d['synopsis']));
    if ($sin === 0) return 'Sinopsis belum diisi';
    if ($sin < 40) return 'Sinopsis minimal 40 karakter';
    if ($sin > 1200) return 'Sinopsis maksimal 1200 karakter';

    if ($d['rating'] < 0 || $d['rating'] > 5) return 'Rating harus di antara 0,0 dan 5,0';
    if ($d['readerCount'] < 0) return 'Jumlah pembaca tidak boleh negatif';
    if (!in_array($d['type'], ['NOVEL', 'KOMIK'], true)) return 'Jenis karya harus NOVEL atau KOMIK';
    if (!in_array($d['genre'], GENRE_URUT, true)) return 'Genre tidak dikenal';
    return null;
}

function periksaBabIsi(array $d): ?string
{
    $judul = trim($d['title']);
    if ($judul === '') return 'Judul bab belum diisi';
    if (mb_strlen($judul) < 3) return 'Judul bab minimal 3 karakter';
    if (mb_strlen($judul) > 80) return 'Judul bab maksimal 80 karakter';

    $isi = mb_strlen(trim($d['body']));
    if ($isi === 0) return 'Isi bab belum diisi';
    if ($isi < 120) return "Isi bab minimal 120 karakter (baru $isi)";

    if ($d['isPremium'] && $d['priceKakoin'] <= 0) return 'Bab premium harus punya harga Kakoin';
    if ($d['isPremium'] && $d['priceKakoin'] > 500) return 'Harga bab maksimal 500 Kakoin';
    return null;
}

/** Mengambil isian karya dari JSON; nilai yang tidak dikirim memakai $dasar (untuk penyuntingan). */
function bacaDraftKarya(array $b, ?array $dasar = null): array
{
    return [
        'title' => array_key_exists('title', $b) ? str($b, 'title') : ($dasar['title'] ?? ''),
        'author' => array_key_exists('author', $b) ? str($b, 'author') : ($dasar['author'] ?? ''),
        'type' => strtoupper(array_key_exists('type', $b) ? str($b, 'type') : ($dasar['type'] ?? 'NOVEL')),
        'genre' => strtoupper(array_key_exists('genre', $b) ? str($b, 'genre') : ($dasar['genre'] ?? 'ROMANCE')),
        'tagline' => array_key_exists('tagline', $b) ? str($b, 'tagline') : ($dasar['tagline'] ?? ''),
        'synopsis' => array_key_exists('synopsis', $b) ? str($b, 'synopsis') : ($dasar['synopsis'] ?? ''),
        'rating' => (float) ($b['rating'] ?? ($dasar['rating'] ?? 0)),
        'readerCount' => (int) ($b['readerCount'] ?? ($dasar['reader_count'] ?? 0)),
        'isFeatured' => (bool) ($b['isFeatured'] ?? ($dasar['is_featured'] ?? false)),
    ];
}

function bacaDraftBab(array $b, ?array $dasar = null): array
{
    return [
        'title' => array_key_exists('title', $b) ? str($b, 'title') : ($dasar['title'] ?? ''),
        'body' => array_key_exists('body', $b) ? str($b, 'body') : ($dasar['body'] ?? ''),
        'isPremium' => (bool) ($b['isPremium'] ?? ($dasar['is_premium'] ?? false)),
        'priceKakoin' => (int) ($b['priceKakoin'] ?? ($dasar['price_kakoin'] ?? 0)),
    ];
}

function judulSudahAda(string $judul, string $kecualiId): bool
{
    $st = db()->prepare('SELECT COUNT(*) FROM works WHERE title = ? AND id <> ?');
    $st->execute([$judul, $kecualiId]);
    return (int) $st->fetchColumn() > 0;
}

// ----- Katalog (publik) -----

function listWorks(): void
{
    $sql = 'SELECT w.*, (SELECT COUNT(*) FROM chapters c WHERE c.work_id = w.id) AS chapter_count FROM works w WHERE 1=1';
    $args = [];
    $q = trim((string) ($_GET['q'] ?? ''));
    if ($q !== '') {
        $sql .= ' AND (w.title LIKE ? OR w.author LIKE ?)';
        $args[] = "%$q%";
        $args[] = "%$q%";
    }
    foreach (['type', 'genre'] as $k) {
        if (!empty($_GET[$k])) {
            $sql .= " AND w.$k = ?";
            $args[] = strtoupper((string) $_GET[$k]);
        }
    }
    if (!empty($_GET['owner'])) {
        $sql .= ' AND w.owner_id = ?';
        $args[] = (string) $_GET['owner'];
    }
    $sql .= ' ORDER BY w.release_order DESC';
    $st = db()->prepare($sql);
    $st->execute($args);
    ok('Daftar karya', array_map('workJson', $st->fetchAll()));
}

function showWork(string $id): void
{
    $w = findWork($id) ?? fail(404, 'NOT_FOUND', 'Karya tidak ditemukan');
    ok('Detail karya', workJson($w) + ['chapters' => chaptersOf($id)]);
}

/** Seluruh katalog beserta bab dalam satu panggilan; dipakai aplikasi untuk menyinkronkan cache lokal. */
function catalog(): void
{
    $works = db()->query(
        'SELECT w.*, (SELECT COUNT(*) FROM chapters c WHERE c.work_id = w.id) AS chapter_count
         FROM works w ORDER BY w.release_order ASC'
    )->fetchAll();
    $babPerKarya = [];
    foreach (db()->query('SELECT * FROM chapters ORDER BY work_id, chapter_index')->fetchAll() as $c) {
        $babPerKarya[$c['work_id']][] = chapterJson($c);
    }
    $hasil = array_map(
        static fn ($w) => workJson($w) + ['chapters' => $babPerKarya[$w['id']] ?? []],
        $works
    );
    ok('Katalog lengkap', $hasil);
}

// ----- Karya (perlu login) -----

function createWork(): void
{
    $user = requireAuth();
    $b = jsonBody();
    $d = bacaDraftKarya($b);
    $admin = $user['role'] === 'ADMIN';

    // Angka pembaca/rating tidak boleh dikarang pengguna biasa.
    if (!$admin) {
        $d['rating'] = 0.0;
        $d['readerCount'] = 0;
        $d['isFeatured'] = false;
    }
    if ($e = periksaKarya($d)) fail(422, 'VALIDATION', $e);

    $judul = trim($d['title']);
    if (judulSudahAda($judul, '')) fail(409, 'TITLE_TAKEN', "Sudah ada karya berjudul $judul");

    // Admin tidak punya karya pribadi (akunnya terpisah dari pembaca): karya buatannya selalu katalog resmi.
    $owner = $admin ? null : $user['id'];
    $id = 'k-' . substr(bin2hex(random_bytes(4)), 0, 8);
    $now = nowMs();
    $urutan = (int) db()->query('SELECT IFNULL(MAX(release_order), 0) FROM works')->fetchColumn() + 1;

    db()->prepare(
        'INSERT INTO works (id, title, author, type, genre, tagline, synopsis, rating, reader_count,
                            release_order, cover_seed, is_featured, owner_id, created_at, updated_at, base_rating)
         VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)'
    )->execute([
        $id, $judul, trim($d['author']), $d['type'], $d['genre'], trim($d['tagline']), trim($d['synopsis']),
        $d['rating'], $d['readerCount'], $urutan, array_search($d['genre'], GENRE_URUT, true),
        $d['isFeatured'] ? 1 : 0, $owner, $now, $now, $d['rating'],   // karya baru belum punya ulasan: rating = basis
    ]);
    ok("Karya $judul tersimpan", workJson(findWork($id)) + ['chapters' => []], 201);
}

function updateWork(string $id): void
{
    $user = requireAuth();
    $asal = wajibKelola($id, $user);
    $b = jsonBody();
    $d = bacaDraftKarya($b, $asal);
    $admin = $user['role'] === 'ADMIN';

    if (!$admin) {   // pengguna biasa tidak boleh mengubah angka-angka ini
        $d['rating'] = (float) $asal['rating'];
        $d['readerCount'] = (int) $asal['reader_count'];
        $d['isFeatured'] = (bool) $asal['is_featured'];
    }
    if ($e = periksaKarya($d)) fail(422, 'VALIDATION', $e);

    $judul = trim($d['title']);
    if (judulSudahAda($judul, $id)) fail(409, 'TITLE_TAKEN', "Sudah ada karya lain berjudul $judul");

    // Rating yang dikirim admin menjadi rating dasar; rating tampilan dicampur ulang dengan ulasan.
    // Bila admin tidak mengirim rating, rating dasar lama dipertahankan.
    $base = ($admin && array_key_exists('rating', $b)) ? $d['rating'] : (float) $asal['base_rating'];
    db()->prepare(
        'UPDATE works SET title=?, author=?, type=?, genre=?, tagline=?, synopsis=?, base_rating=?, reader_count=?,
                cover_seed=?, is_featured=?, updated_at=? WHERE id=?'
    )->execute([
        $judul, trim($d['author']), $d['type'], $d['genre'], trim($d['tagline']), trim($d['synopsis']),
        $base, $d['readerCount'], array_search($d['genre'], GENRE_URUT, true),
        $d['isFeatured'] ? 1 : 0, nowMs(), $id,
    ]);
    hitungUlangRating($id);
    ok("Perubahan pada $judul tersimpan", workJson(findWork($id)));
}

function deleteWork(string $id): void
{
    $user = requireAuth();
    $w = wajibKelola($id, $user);
    db()->prepare('DELETE FROM works WHERE id = ?')->execute([$id]);   // bab ikut terhapus (CASCADE)
    ok('Karya ' . $w['title'] . ' dihapus');
}

// ----- Bab (perlu login) -----

function createChapter(string $workId): void
{
    $user = requireAuth();
    wajibKelola($workId, $user);
    $d = bacaDraftBab(jsonBody());
    if ($e = periksaBabIsi($d)) fail(422, 'VALIDATION', $e);

    $st = db()->prepare('SELECT IFNULL(MAX(chapter_index), 0) FROM chapters WHERE work_id = ?');
    $st->execute([$workId]);
    $nomor = (int) $st->fetchColumn() + 1;

    db()->prepare(
        'INSERT INTO chapters (work_id, chapter_index, title, body, is_premium, price_kakoin) VALUES (?, ?, ?, ?, ?, ?)'
    )->execute([$workId, $nomor, trim($d['title']), trim($d['body']), $d['isPremium'] ? 1 : 0, $d['isPremium'] ? $d['priceKakoin'] : 0]);
    db()->prepare('UPDATE works SET updated_at = ? WHERE id = ?')->execute([nowMs(), $workId]);
    ok("Bab $nomor ditambahkan", chaptersOf($workId), 201);
}

function updateChapter(string $workId, int $nomor): void
{
    $user = requireAuth();
    wajibKelola($workId, $user);
    $st = db()->prepare('SELECT * FROM chapters WHERE work_id = ? AND chapter_index = ?');
    $st->execute([$workId, $nomor]);
    $asal = $st->fetch() ?: fail(404, 'NOT_FOUND', 'Bab tidak ditemukan');

    $d = bacaDraftBab(jsonBody(), $asal);
    if ($e = periksaBabIsi($d)) fail(422, 'VALIDATION', $e);

    db()->prepare(
        'UPDATE chapters SET title=?, body=?, is_premium=?, price_kakoin=? WHERE work_id=? AND chapter_index=?'
    )->execute([trim($d['title']), trim($d['body']), $d['isPremium'] ? 1 : 0, $d['isPremium'] ? $d['priceKakoin'] : 0, $workId, $nomor]);
    db()->prepare('UPDATE works SET updated_at = ? WHERE id = ?')->execute([nowMs(), $workId]);
    ok("Bab $nomor diperbarui", chaptersOf($workId));
}

function deleteChapter(string $workId, int $nomor): void
{
    $user = requireAuth();
    wajibKelola($workId, $user);
    $st = db()->prepare('SELECT COUNT(*) FROM chapters WHERE work_id = ? AND chapter_index = ?');
    $st->execute([$workId, $nomor]);
    if ((int) $st->fetchColumn() === 0) fail(404, 'NOT_FOUND', 'Bab tidak ditemukan');

    $pdo = db();
    $pdo->beginTransaction();
    $pdo->prepare('DELETE FROM chapters WHERE work_id = ? AND chapter_index = ?')->execute([$workId, $nomor]);
    // Komentar bab yang dihapus ikut hilang; komentar bab sesudahnya ikut bergeser nomornya.
    $pdo->prepare('DELETE FROM comments WHERE work_id = ? AND chapter_index = ?')->execute([$workId, $nomor]);
    $pdo->prepare('UPDATE comments SET chapter_index = chapter_index - 1 WHERE work_id = ? AND chapter_index > ?')
        ->execute([$workId, $nomor]);
    // Nomori ulang bab sesudahnya supaya tidak ada lubang (reader berpindah bab dengan +1 / -1).
    $pdo->prepare('UPDATE chapters SET chapter_index = chapter_index - 1 WHERE work_id = ? AND chapter_index > ? ORDER BY chapter_index ASC')
        ->execute([$workId, $nomor]);
    $pdo->prepare('UPDATE works SET updated_at = ? WHERE id = ?')->execute([nowMs(), $workId]);
    $pdo->commit();
    ok("Bab $nomor dihapus", chaptersOf($workId));
}
