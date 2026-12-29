<?php
declare(strict_types=1);

/**
 * Uji asap (smoke test) endpoint baru backend KaryaKarsa: ulasan & rating, komentar bab,
 * ganti/lupa kata sandi, dan sinkron data pembaca.
 *
 *   C:\xampp\php\php.exe backend\tests\api_smoke_test.php [http://localhost:3001]
 *
 * Memakai akun dan karya uji acak; semuanya dihapus di akhir (juga bila ada butir yang gagal).
 * Butuh: Apache + MySQL menyala, akun admin bawaan (admin/admin123), dan demo_reset_code = true.
 * Exit code 0 = semua LULUS, 1 = ada yang GAGAL. Catatan: tes ini menunggu ±6 detik
 * (batas jeda komentar 5 detik per akun).
 */

$BASE = rtrim($argv[1] ?? 'http://localhost:3001', '/');
$lulus = 0;
$gagal = 0;

function t(string $nama, bool $kondisi, string $info = ''): void
{
    global $lulus, $gagal;
    if ($kondisi) {
        $lulus++;
        echo "  LULUS  $nama\n";
    } else {
        $gagal++;
        echo "  GAGAL  $nama" . ($info !== '' ? "  -> $info" : '') . "\n";
    }
}

/** @return array{0:int,1:array} status HTTP dan isi JSON. */
function req(string $metode, string $path, ?array $badan = null, ?string $token = null, ?string $mentah = null): array
{
    global $BASE;
    $ch = curl_init($BASE . $path);
    $header = ['Accept: application/json'];
    if ($token !== null) $header[] = 'Authorization: Bearer ' . $token;
    curl_setopt_array($ch, [
        CURLOPT_CUSTOMREQUEST => $metode,
        CURLOPT_RETURNTRANSFER => true,
        CURLOPT_TIMEOUT => 30,
    ]);
    if ($badan !== null || $mentah !== null) {
        $header[] = 'Content-Type: application/json';
        curl_setopt($ch, CURLOPT_POSTFIELDS, $mentah ?? json_encode($badan, JSON_UNESCAPED_UNICODE));
    }
    curl_setopt($ch, CURLOPT_HTTPHEADER, $header);
    $isi = curl_exec($ch);
    $status = (int) curl_getinfo($ch, CURLINFO_HTTP_CODE);
    curl_close($ch);
    $json = is_string($isi) ? json_decode($isi, true) : null;
    return [$status, is_array($json) ? $json : []];
}

function kode(array $r): string
{
    return (string) ($r['code'] ?? '');
}

$acak = bin2hex(random_bytes(3));
$akunUji = [];      // id akun yang harus dihapus
$karyaUji = [];     // id karya yang harus dihapus
$adminToken = '';

function buatAkun(string $awalan, string $acak): array
{
    global $akunUji;
    $username = $awalan . $acak;
    [$s, $r] = req('POST', '/api/auth/register', [
        'username' => $username, 'password' => 'sandi123', 'displayName' => "Uji $awalan",
    ]);
    if ($s !== 201) {
        fwrite(STDERR, "Gagal membuat akun uji $username: HTTP $s " . json_encode($r) . "\n");
        exit(2);
    }
    $akunUji[] = $r['data']['user']['id'];
    return ['id' => $r['data']['user']['id'], 'username' => $username, 'token' => $r['data']['token']];
}

function bersihkan(): void
{
    global $adminToken, $akunUji, $karyaUji;
    if ($adminToken === '') return;
    foreach ($karyaUji as $id) req('DELETE', "/api/works/$id", null, $adminToken);
    foreach ($akunUji as $id) req('DELETE', "/api/users/$id", null, $adminToken);
}

try {
    echo "== Persiapan ($BASE)\n";
    [$s, $r] = req('POST', '/api/auth/login', ['username' => 'admin', 'password' => 'admin123', 'role' => 'ADMIN']);
    if ($s !== 200) {
        fwrite(STDERR, "Login admin gagal (HTTP $s). Pastikan server menyala dan install.php sudah dijalankan.\n");
        exit(2);
    }
    $adminToken = $r['data']['token'];

    $pemilik = buatAkun('kto', $acak);
    $pembaca = buatAkun('ktr', $acak);
    $lain = buatAkun('ktl', $acak);
    $nonaktif = buatAkun('ktn', $acak);

    // ------------------------------------------------------------------ login tanpa peran
    echo "== Login: peran mengikuti akun
";
    [$s, $r] = req('POST', '/api/auth/login', ['username' => 'admin', 'password' => 'admin123']);
    t('Login admin tanpa kolom role -> 200, peran ADMIN', $s === 200 && ($r['data']['user']['role'] ?? '') === 'ADMIN', "HTTP $s");
    [$s, $r] = req('POST', '/api/auth/login', ['username' => $pembaca['username'], 'password' => 'sandi123']);
    t('Login pembaca tanpa kolom role -> 200, peran USER', $s === 200 && ($r['data']['user']['role'] ?? '') === 'USER', "HTTP $s");
    [$s, $r] = req('POST', '/api/auth/login', ['username' => $pembaca['username'], 'password' => 'salah-sandi']);
    t('Login tanpa role, sandi salah -> 401', $s === 401, "HTTP $s");
    [$s, $r] = req('POST', '/api/auth/login', ['username' => 'tidakada99', 'password' => 'apa-saja']);
    t('Login tanpa role, akun tidak ada -> 404', $s === 404, "HTTP $s");
    [$s, $r] = req('POST', '/api/auth/login', ['username' => $pembaca['username'], 'password' => 'sandi123', 'role' => 'ADMIN']);
    t('Kolom role yang diisi dan tidak cocok tetap ditolak -> 403', $s === 403, "HTTP $s");

    $isiBab = str_repeat('Ini adalah isi bab uji untuk pengujian otomatis backend. ', 3);
    [$s, $r] = req('POST', '/api/works', [
        'title' => "Karya Uji $acak", 'author' => 'Penulis Uji', 'type' => 'NOVEL', 'genre' => 'DRAMA',
        'tagline' => 'Karya untuk uji asap', 'synopsis' => 'Sinopsis karya uji yang cukup panjang untuk lolos validasi minimal.',
    ], $pemilik['token']);
    t('Pemilik dapat membuat karya uji', $s === 201, "HTTP $s");
    $karya = $r['data']['id'];
    $karyaUji[] = $karya;
    for ($i = 1; $i <= 3; $i++) {
        [$s] = req('POST', "/api/works/$karya/chapters", ['title' => "Bab uji $i", 'body' => $isiBab], $pemilik['token']);
        if ($s !== 201) t("Membuat bab uji $i", false, "HTTP $s");
    }

    // ------------------------------------------------------------------ ulasan
    echo "== Ulasan & rating\n";
    [$s, $r] = req('GET', "/api/works/$karya/reviews");
    t('GET ulasan karya kosong', $s === 200 && $r['data']['summary']['count'] === 0 && $r['data']['reviews'] === [] && $r['data']['mine'] === null && $r['data']['hasMore'] === false, json_encode($r['data'] ?? []));
    t('Ringkasan memuat sebaran 1..5', array_map('strval', array_keys($r['data']['summary']['distribution'])) === ['1', '2', '3', '4', '5']);
    [$s, $r] = req('GET', '/api/works/tidak-ada/reviews');
    t('Ulasan karya tidak ada -> 404', $s === 404);

    [$s, $r] = req('PUT', "/api/works/$karya/reviews", ['rating' => 5, 'body' => 'Bagus sekali']);
    t('PUT ulasan tanpa token -> 401', $s === 401);
    [$s, $r] = req('PUT', "/api/works/$karya/reviews", ['rating' => 5, 'body' => '  Bagus sekali  '], $pembaca['token']);
    t('Ulasan baru -> 201 & rating 5.0', $s === 201 && ($r['data']['rating'] ?? null) == 5.0 && $r['data']['review']['body'] === 'Bagus sekali', "HTTP $s " . json_encode($r['data'] ?? []));
    $idUlasanPembaca = $r['data']['review']['id'] ?? 0;
    t('Review memuat username & displayName', ($r['data']['review']['username'] ?? '') === $pembaca['username'] && ($r['data']['review']['displayName'] ?? '') === 'Uji ktr');
    [$s, $r] = req('PUT', "/api/works/$karya/reviews", ['rating' => 3, 'body' => ''], $lain['token']);
    t('Ulasan kedua -> rating campuran 4.0', $s === 201 && ($r['data']['rating'] ?? null) == 4.0 && $r['data']['summary']['count'] === 2 && $r['data']['summary']['average'] == 4.0, json_encode($r['data'] ?? []));
    $idUlasanLain = $r['data']['review']['id'] ?? 0;
    [$s, $r] = req('PUT', "/api/works/$karya/reviews", ['rating' => 4, 'body' => 'Direvisi'], $pembaca['token']);
    t('Ubah ulasan sendiri -> 200 & rating bergeser ke 3.5', $s === 200 && ($r['data']['rating'] ?? null) == 3.5 && $r['data']['review']['id'] === $idUlasanPembaca && $r['data']['summary']['count'] === 2, json_encode($r['data'] ?? []));
    [$s, $r] = req('PUT', "/api/works/$karya/reviews", ['rating' => 5], $pemilik['token']);
    t('Penulis menilai karya sendiri -> 403 OWN_WORK', $s === 403 && kode($r) === 'OWN_WORK');
    foreach ([0, 6, 'abc', null] as $bad) {
        [$s, $r] = req('PUT', "/api/works/$karya/reviews", ['rating' => $bad], $lain['token']);
        t('Rating ' . json_encode($bad) . ' ditolak -> 422', $s === 422 && kode($r) === 'VALIDATION');
    }
    [$s, $r] = req('PUT', "/api/works/$karya/reviews", ['rating' => 4, 'body' => str_repeat('x', 501)], $lain['token']);
    t('Isi ulasan 501 karakter -> 422', $s === 422);
    [$s, $r] = req('PUT', "/api/works/$karya/reviews", ['rating' => 4, 'body' => str_repeat('x', 500)], $lain['token']);
    t('Isi ulasan 500 karakter diterima', $s === 200);
    // Pulihkan ulasan 'lain' ke rating 3 (updated_at terbaru -> paling atas di daftar).
    [$s, $r] = req('PUT', "/api/works/$karya/reviews", ['rating' => 3, 'body' => ''], $lain['token']);

    [$s, $r] = req('GET', "/api/works/$karya/reviews", null, $pembaca['token']);
    t('GET ulasan dengan token memuat "mine"', $s === 200 && ($r['data']['mine']['id'] ?? 0) === $idUlasanPembaca && count($r['data']['reviews']) === 2);
    [$s, $r] = req('GET', "/api/works/$karya/reviews", null, 'token-ngawur');
    t('Token salah pada GET ulasan -> tetap 200 (tamu)', $s === 200 && $r['data']['mine'] === null);
    [$s, $r] = req('GET', "/api/works/$karya/reviews?limit=1&offset=0");
    $pertama = $r['data']['reviews'][0]['id'] ?? 0;
    t('Paginasi ulasan: limit=1 -> hasMore true', $s === 200 && count($r['data']['reviews']) === 1 && $r['data']['hasMore'] === true);
    [$s, $r] = req('GET', "/api/works/$karya/reviews?limit=1&offset=1");
    t('Paginasi ulasan: offset=1 -> ulasan lain & hasMore false', count($r['data']['reviews']) === 1 && $r['data']['reviews'][0]['id'] !== $pertama && $r['data']['hasMore'] === false);
    t('Urutan ulasan: yang terakhir diubah paling atas', $pertama === $idUlasanLain);

    [$s, $r] = req('DELETE', "/api/reviews/$idUlasanLain", null, $pembaca['token']);
    t('Hapus ulasan orang lain -> 403 FORBIDDEN', $s === 403 && kode($r) === 'FORBIDDEN');
    [$s, $r] = req('DELETE', "/api/reviews/$idUlasanLain", null, $adminToken);
    t('Admin menghapus ulasan -> 200 & rating kembali 4.0', $s === 200 && ($r['data']['rating'] ?? null) == 4.0 && $r['data']['summary']['count'] === 1, json_encode($r['data'] ?? []));
    [$s, $r] = req('DELETE', "/api/works/$karya/reviews/mine", null, $pembaca['token']);
    t('Hapus ulasan sendiri -> 200 & rating 0', $s === 200 && ($r['data']['rating'] ?? null) == 0.0 && $r['data']['summary']['count'] === 0 && $r['data']['summary']['average'] == 0.0);
    [$s, $r] = req('DELETE', "/api/works/$karya/reviews/mine", null, $pembaca['token']);
    t('Hapus ulasan sendiri yang tidak ada -> 404', $s === 404);
    [$s, $r] = req('DELETE', '/api/reviews/999999999', null, $adminToken);
    t('Hapus ulasan tak dikenal -> 404', $s === 404);

    // rating campuran dengan basis dari admin
    [$s, $r] = req('POST', '/api/works', [
        'title' => "Karya Resmi Uji $acak", 'author' => 'Admin', 'type' => 'KOMIK', 'genre' => 'ACTION',
        'tagline' => '', 'synopsis' => 'Karya resmi untuk menguji rumus rating campuran pada backend.',
        'rating' => 4.0, 'official' => true,
    ], $adminToken);
    $resmi = $r['data']['id'] ?? '';
    if ($resmi !== '') $karyaUji[] = $resmi;
    t('Admin membuat karya resmi dengan rating dasar 4.0', $s === 201 && ($r['data']['rating'] ?? null) == 4.0 && $r['data']['ownerId'] === null, "HTTP $s");
    [$s, $r] = req('PUT', "/api/works/$resmi/reviews", ['rating' => 5], $pembaca['token']);
    t('Rating campuran (4.0*5+5)/6 = 4.2', ($r['data']['rating'] ?? null) == 4.2, json_encode($r['data']['rating'] ?? null));
    [$s, $r] = req('GET', "/api/works/$resmi");
    t('GET /api/works/{id} mengirim rating campuran', ($r['data']['rating'] ?? null) == 4.2);
    [$s, $r] = req('PUT', "/api/works/$resmi", ['rating' => 3.0], $adminToken);
    t('Admin mengubah rating dasar -> dicampur ulang (3.0*5+5)/6 = 3.3', $s === 200 && ($r['data']['rating'] ?? null) == 3.3, json_encode($r['data']['rating'] ?? null));
    [$s, $r] = req('PUT', "/api/works/$resmi", ['tagline' => 'tanpa rating'], $adminToken);
    t('Ubah karya tanpa kirim rating -> rating dasar dipertahankan', ($r['data']['rating'] ?? null) == 3.3);
    [$s, $r] = req('PUT', "/api/works/$resmi", ['rating' => 1.0], $pemilik['token']);
    t('Pengguna biasa tidak bisa mengubah karya resmi -> 403', $s === 403);

    // ------------------------------------------------------------------ komentar
    echo "== Komentar bab\n";
    [$s, $r] = req('GET', "/api/works/$karya/chapters/1/comments");
    t('GET komentar bab kosong', $s === 200 && $r['data']['total'] === 0 && $r['data']['comments'] === [] && $r['data']['hasMore'] === false);
    [$s] = req('GET', "/api/works/$karya/chapters/9/comments");
    t('Komentar bab tidak ada -> 404', $s === 404);
    [$s] = req('POST', "/api/works/$karya/chapters/1/comments", ['body' => 'hai']);
    t('Kirim komentar tanpa token -> 401', $s === 401);
    [$s, $r] = req('POST', "/api/works/$karya/chapters/1/comments", ['body' => '   '], $pembaca['token']);
    t('Komentar kosong -> 422', $s === 422);
    [$s, $r] = req('POST', "/api/works/$karya/chapters/1/comments", ['body' => str_repeat('k', 501)], $pembaca['token']);
    t('Komentar 501 karakter -> 422', $s === 422);
    [$s] = req('POST', "/api/works/$karya/chapters/9/comments", ['body' => 'hai'], $pembaca['token']);
    t('Komentar ke bab tidak ada -> 404', $s === 404);

    [$s, $r] = req('POST', "/api/works/$karya/chapters/1/comments", ['body' => ' Komentar pembaca '], $pembaca['token']);
    t('Kirim komentar -> 201 & total 1', $s === 201 && $r['data']['total'] === 1 && $r['data']['comment']['body'] === 'Komentar pembaca' && $r['data']['comment']['isWorkOwner'] === false, "HTTP $s " . json_encode($r));
    $kA = $r['data']['comment']['id'] ?? 0;
    [$s, $r] = req('POST', "/api/works/$karya/chapters/1/comments", ['body' => 'Terlalu cepat'], $pembaca['token']);
    t('Komentar kedua < 5 detik -> 429 TOO_FAST', $s === 429 && kode($r) === 'TOO_FAST');
    [$s, $r] = req('POST', "/api/works/$karya/chapters/1/comments", ['body' => 'Komentar lain'], $lain['token']);
    $kB = $r['data']['comment']['id'] ?? 0;
    [$s, $r] = req('POST', "/api/works/$karya/chapters/1/comments", ['body' => 'Balasan penulis'], $pemilik['token']);
    $kC = $r['data']['comment']['id'] ?? 0;
    t('Komentar penulis ditandai isWorkOwner', $s === 201 && $r['data']['comment']['isWorkOwner'] === true && $r['data']['total'] === 3);
    [$s, $r] = req('POST', "/api/works/$karya/chapters/2/comments", ['body' => 'Komentar admin bab 2'], $adminToken);
    t('Admin tidak punya komentar (akun terpisah) -> 403 ADMIN_NOT_ALLOWED', $s === 403 && kode($r) === 'ADMIN_NOT_ALLOWED');

    [$s, $r] = req('GET', "/api/works/$karya/chapters/1/comments");
    $ids = array_column($r['data']['comments'] ?? [], 'id');
    t('GET komentar: total 3, terbaru dulu', $s === 200 && $r['data']['total'] === 3 && $ids === [$kC, $kB, $kA], json_encode($ids));
    t('Comment memuat displayName & chapterIndex', ($r['data']['comments'][0]['displayName'] ?? '') === 'Uji kto' && ($r['data']['comments'][0]['chapterIndex'] ?? 0) === 1);
    [$s, $r] = req('GET', "/api/works/$karya/chapters/1/comments?limit=2");
    $akhir = $r['data']['comments'][1]['id'] ?? 0;
    t('Paginasi komentar: limit=2 -> hasMore true', count($r['data']['comments']) === 2 && $r['data']['hasMore'] === true && $r['data']['total'] === 3);
    [$s, $r] = req('GET', "/api/works/$karya/chapters/1/comments?limit=2&before=$akhir");
    t('Paginasi komentar: before -> sisa 1 & hasMore false', array_column($r['data']['comments'], 'id') === [$kA] && $r['data']['hasMore'] === false);

    echo "   (menunggu 5,5 detik untuk jeda komentar...)\n";
    usleep(5500000);
    [$s, $r] = req('POST', "/api/works/$karya/chapters/2/comments", ['body' => 'Komentar bab 2 pembaca'], $pembaca['token']);
    t('Setelah jeda, komentar kedua diterima', $s === 201, "HTTP $s");
    [$s, $r] = req('POST', "/api/works/$karya/chapters/3/comments", ['body' => 'Komentar bab 3'], $lain['token']);
    $kY = $r['data']['comment']['id'] ?? 0;
    t('Komentar bab 3 diterima', $s === 201);

    [$s, $r] = req('DELETE', "/api/comments/$kA", null, $lain['token']);
    t('Hapus komentar orang lain (bukan pemilik/admin) -> 403', $s === 403 && kode($r) === 'FORBIDDEN');
    [$s, $r] = req('DELETE', "/api/comments/$kA", null, $pembaca['token']);
    t('Penulis komentar menghapus sendiri -> total 2', $s === 200 && $r['data']['total'] === 2, json_encode($r));
    [$s, $r] = req('DELETE', "/api/comments/$kB", null, $pemilik['token']);
    t('Pemilik karya menghapus komentar orang -> total 1', $s === 200 && $r['data']['total'] === 1);
    [$s, $r] = req('DELETE', "/api/comments/$kC", null, $adminToken);
    t('Admin menghapus komentar -> total 0', $s === 200 && $r['data']['total'] === 0);
    [$s] = req('DELETE', "/api/comments/$kC", null, $adminToken);
    t('Hapus komentar yang sudah hilang -> 404', $s === 404);
    [$s] = req('DELETE', "/api/comments/$kY");
    t('Hapus komentar tanpa token -> 401', $s === 401);

    [$s, $r] = req('DELETE', "/api/works/$karya/chapters/2", null, $pemilik['token']);
    t('Hapus bab 2 -> 200', $s === 200);
    [$s, $r] = req('GET', "/api/works/$karya/chapters/2/comments");
    t('Komentar bab 2 lama hilang, komentar bab 3 bergeser jadi bab 2', $s === 200 && $r['data']['total'] === 1 && ($r['data']['comments'][0]['id'] ?? 0) === $kY && ($r['data']['comments'][0]['chapterIndex'] ?? 0) === 2, json_encode($r['data'] ?? []));
    [$s] = req('GET', "/api/works/$karya/chapters/3/comments");
    t('Bab 3 tidak ada lagi -> 404', $s === 404);

    // ------------------------------------------------------------------ ganti sandi
    echo "== Ganti kata sandi\n";
    [$s, $r] = req('POST', '/api/auth/login', ['username' => $pembaca['username'], 'password' => 'sandi123', 'role' => 'USER']);
    $tokenLain = $r['data']['token'];
    [$s, $r] = req('POST', '/api/auth/change-password', ['oldPassword' => 'sandi123', 'newPassword' => 'baru123']);
    t('Ganti sandi tanpa token -> 401', $s === 401);
    [$s, $r] = req('POST', '/api/auth/change-password', ['oldPassword' => 'salah', 'newPassword' => 'baru123'], $pembaca['token']);
    t('Sandi lama salah -> 403 WRONG_PASSWORD (bukan 401)', $s === 403 && kode($r) === 'WRONG_PASSWORD');
    [$s, $r] = req('POST', '/api/auth/change-password', ['oldPassword' => 'sandi123', 'newPassword' => 'abc'], $pembaca['token']);
    t('Sandi baru terlalu pendek -> 422', $s === 422 && kode($r) === 'VALIDATION');
    [$s, $r] = req('POST', '/api/auth/change-password', ['oldPassword' => 'sandi123', 'newPassword' => 'ada spasi'], $pembaca['token']);
    t('Sandi baru memakai spasi -> 422', $s === 422);
    [$s, $r] = req('POST', '/api/auth/change-password', ['oldPassword' => 'sandi123', 'newPassword' => 'sandi123'], $pembaca['token']);
    t('Sandi baru sama dengan lama -> 422', $s === 422 && str_contains($r['message'] ?? '', 'tidak boleh sama'));
    [$s, $r] = req('POST', '/api/auth/change-password', ['oldPassword' => 'sandi123', 'newPassword' => 'baru123'], $pembaca['token']);
    t('Ganti sandi benar -> 200', $s === 200 && array_key_exists('data', $r) && $r['data'] === null);
    [$s] = req('GET', '/api/auth/me', null, $pembaca['token']);
    t('Token yang dipakai tetap berlaku', $s === 200);
    [$s] = req('GET', '/api/auth/me', null, $tokenLain);
    t('Token sesi lain dicabut -> 401', $s === 401);
    [$s, $r] = req('POST', '/api/auth/login', ['username' => $pembaca['username'], 'password' => 'sandi123', 'role' => 'USER']);
    t('Login dengan sandi lama ditolak', $s === 401 && kode($r) === 'WRONG_PASSWORD');
    [$s, $r] = req('POST', '/api/auth/login', ['username' => $pembaca['username'], 'password' => 'baru123', 'role' => 'USER']);
    t('Login dengan sandi baru berhasil', $s === 200);

    // ------------------------------------------------------------------ lupa sandi
    echo "== Lupa & atur ulang kata sandi\n";
    [$s, $r] = req('POST', '/api/auth/forgot-password', ['username' => 'tidak.ada.' . $acak]);
    t('Lupa sandi akun tak terdaftar -> 404', $s === 404 && kode($r) === 'NOT_FOUND');
    [$s, $r] = req('POST', '/api/auth/forgot-password', ['username' => 'admin']);
    t('Lupa sandi akun admin -> 403 ADMIN_NOT_ALLOWED', $s === 403 && kode($r) === 'ADMIN_NOT_ALLOWED');
    [$s, $r] = req('POST', '/api/auth/reset-password', ['username' => 'admin', 'code' => '123456', 'newPassword' => 'baru123']);
    t('Reset sandi akun admin -> 403 ADMIN_NOT_ALLOWED', $s === 403 && kode($r) === 'ADMIN_NOT_ALLOWED');
    req('PUT', "/api/users/{$nonaktif['id']}", ['isActive' => false], $adminToken);
    [$s, $r] = req('POST', '/api/auth/forgot-password', ['username' => $nonaktif['username']]);
    t('Lupa sandi akun nonaktif -> 403 INACTIVE', $s === 403 && kode($r) === 'INACTIVE');

    [$s, $r] = req('POST', '/api/auth/forgot-password', ['username' => $lain['username']]);
    $kodeBenar = (string) ($r['data']['demoCode'] ?? '');
    t('Lupa sandi -> 200, kode 6 digit, channel simulasi, 600 detik', $s === 200 && preg_match('/^\d{6}$/', $kodeBenar) === 1 && $r['data']['channel'] === 'simulasi' && $r['data']['expiresInSeconds'] === 600, json_encode($r));
    $log = __DIR__ . '/../storage/outbox.log';
    t('Kode tercatat di storage/outbox.log', is_file($log) && str_contains((string) file_get_contents($log), $lain['username'] . "\t" . $kodeBenar));
    [$s, $r] = req('POST', '/api/auth/forgot-password', ['username' => $lain['username']]);
    t('Permintaan kode < 60 detik -> 429 TOO_FAST', $s === 429 && kode($r) === 'TOO_FAST');

    $salah = $kodeBenar === '000000' ? '111111' : '000000';
    for ($i = 1; $i <= 4; $i++) {
        [$s, $r] = req('POST', '/api/auth/reset-password', ['username' => $lain['username'], 'code' => $salah, 'newPassword' => 'reset123']);
        $sisa = 5 - $i;
        t("Kode salah ke-$i -> 400 CODE_INVALID (sisa $sisa)", $s === 400 && kode($r) === 'CODE_INVALID' && str_contains($r['message'] ?? '', "sisa percobaan $sisa"), json_encode($r));
    }
    [$s, $r] = req('POST', '/api/auth/reset-password', ['username' => $lain['username'], 'code' => $salah, 'newPassword' => 'reset123']);
    t('Kode salah ke-5 -> 429 TOO_MANY_ATTEMPTS', $s === 429 && kode($r) === 'TOO_MANY_ATTEMPTS');
    [$s, $r] = req('POST', '/api/auth/reset-password', ['username' => $lain['username'], 'code' => $kodeBenar, 'newPassword' => 'reset123']);
    t('Kode benar sesudah dikunci -> 400 CODE_INVALID', $s === 400 && kode($r) === 'CODE_INVALID');

    [$s, $r] = req('POST', '/api/auth/forgot-password', ['username' => $lain['username']]);
    $kodeBaru = (string) ($r['data']['demoCode'] ?? '');
    t('Setelah terkunci, kode baru dapat diminta', $s === 200 && preg_match('/^\d{6}$/', $kodeBaru) === 1);
    [$s, $r] = req('POST', '/api/auth/reset-password', ['username' => $lain['username'], 'code' => $kodeBaru, 'newPassword' => 'abc']);
    t('Reset dengan sandi terlalu pendek -> 422', $s === 422);
    [$s, $r] = req('POST', '/api/auth/login', ['username' => $lain['username'], 'password' => 'sandi123', 'role' => 'USER']);
    $tokenSebelumReset = $r['data']['token'] ?? '';
    [$s, $r] = req('POST', '/api/auth/reset-password', ['username' => $lain['username'], 'code' => $kodeBaru, 'newPassword' => 'reset123']);
    t('Reset sandi dengan kode benar -> 200', $s === 200 && array_key_exists('data', $r) && $r['data'] === null, json_encode($r));
    [$s] = req('GET', '/api/auth/me', null, $tokenSebelumReset);
    t('Semua token lama dicabut setelah reset -> 401', $s === 401);
    [$s, $r] = req('POST', '/api/auth/login', ['username' => $lain['username'], 'password' => 'reset123', 'role' => 'USER']);
    t('Login dengan sandi hasil reset berhasil', $s === 200);
    $tokenLainBaru = $r['data']['token'] ?? '';
    [$s, $r] = req('POST', '/api/auth/reset-password', ['username' => $lain['username'], 'code' => $kodeBaru, 'newPassword' => 'reset456']);
    t('Kode yang sudah dipakai tidak berlaku lagi -> 400', $s === 400 && kode($r) === 'CODE_INVALID');
    [$s, $r] = req('GET', '/api/admin/login-logs?limit=30', null, $adminToken);
    $adaLog = false;
    foreach ($r['data'] ?? [] as $baris) {
        if ($baris['username'] === $lain['username'] && $baris['reason'] === 'PASSWORD_RESET') $adaLog = true;
    }
    t('Reset sandi tercatat di login_logs (PASSWORD_RESET)', $adaLog);

    // ------------------------------------------------------------------ state
    echo "== Sinkron data pembaca\n";
    $tokenState = $pembaca['token'];
    [$s, $r] = req('GET', '/api/me/state');
    t('GET state tanpa token -> 401', $s === 401);
    [$s, $r] = req('GET', '/api/me/state', null, $tokenState);
    t('GET state sebelum pernah disimpan -> data null', $s === 200 && array_key_exists('data', $r) && $r['data'] === null);

    $state = [
        'balance' => 987654,
        'bookmarks' => [['workId' => 'k1', 'savedAt' => 1700000000000], ['workId' => $karya, 'savedAt' => 1700000001000]],
        'progress' => [['workId' => 'k1', 'lastChapterIndex' => 3, 'updatedAt' => 1700000002000]],
        'unlocked' => [['workId' => 'k1', 'chapterIndex' => 4, 'unlockedAt' => 1700000003000]],
        'transactions' => [
            ['type' => 'TOPUP', 'amount' => 115, 'description' => 'Pembelian paket Pembaca Rutin (simulasi)', 'createdAt' => 1700000004000],
            ['type' => 'SPEND', 'amount' => -20, 'description' => 'Buka bab premium — Bab 4', 'createdAt' => 1700000005000],
            ['type' => 'BONUS', 'amount' => 10, 'description' => '', 'createdAt' => 1700000006000],
        ],
    ];
    [$s, $r] = req('PUT', '/api/me/state', $state, $tokenState);
    t('PUT state valid -> 200, revision 1', $s === 200 && ($r['data']['revision'] ?? 0) === 1 && ($r['data']['updatedAt'] ?? 0) > 0, json_encode($r));
    [$s, $r] = req('GET', '/api/me/state', null, $tokenState);
    $dari = $r['data'] ?? [];
    $sama = ($dari['balance'] ?? null) === $state['balance'] && ($dari['bookmarks'] ?? null) === $state['bookmarks']
        && ($dari['progress'] ?? null) === $state['progress'] && ($dari['unlocked'] ?? null) === $state['unlocked']
        && ($dari['transactions'] ?? null) === $state['transactions'];
    t('GET state mengembalikan data yang sama persis', $s === 200 && $sama && ($dari['revision'] ?? 0) === 1 && ($dari['updatedAt'] ?? 0) > 0, json_encode($dari));
    [$s, $r] = req('PUT', '/api/me/state', ['balance' => 5] + $state, $tokenState);
    t('PUT state lagi -> revision 2', $s === 200 && ($r['data']['revision'] ?? 0) === 2);
    req('PUT', '/api/me/state', ['balance' => 0, 'bookmarks' => [], 'progress' => [], 'unlocked' => [], 'transactions' => []], $tokenState);
    [$s, $r] = req('GET', '/api/me/state', null, $tokenState);
    t('State kosong dapat disimpan (saldo 0)', ($r['data']['balance'] ?? -1) === 0 && ($r['data']['bookmarks'] ?? 1) === [] && ($r['data']['revision'] ?? 0) === 3);
    [$s, $r] = req('GET', '/api/me/state', null, $tokenLainBaru);
    t('State terpisah per akun (akun lain masih null)', $s === 200 && $r['data'] === null);

    $buruk = [
        'saldo negatif' => ['balance' => -1] + $state,
        'saldo bukan angka' => ['balance' => 'banyak'] + $state,
        'saldo desimal' => ['balance' => 10.5] + $state,
        'saldo melebihi batas' => ['balance' => 100000001] + $state,
        'bookmarks bukan daftar' => ['bookmarks' => 'x'] + $state,
        'bookmarks tanpa workId' => ['bookmarks' => [['savedAt' => 1]]] + $state,
        'bookmarks savedAt bertipe string' => ['bookmarks' => [['workId' => 'k1', 'savedAt' => 'kemarin']]] + $state,
        'progress tanpa lastChapterIndex' => ['progress' => [['workId' => 'k1', 'updatedAt' => 1]]] + $state,
        'unlocked chapterIndex 0' => ['unlocked' => [['workId' => 'k1', 'chapterIndex' => 0, 'unlockedAt' => 1]]] + $state,
        'transaksi bertipe asing' => ['transactions' => [['type' => 'HADIAH', 'amount' => 1, 'description' => 'x', 'createdAt' => 1]]] + $state,
        'transaksi amount string' => ['transactions' => [['type' => 'TOPUP', 'amount' => '1', 'description' => 'x', 'createdAt' => 1]]] + $state,
        'transaksi tanpa description' => ['transactions' => [['type' => 'TOPUP', 'amount' => 1, 'createdAt' => 1]]] + $state,
        'field wajib hilang' => ['balance' => 1],
        '1001 bookmark' => ['bookmarks' => array_fill(0, 1001, ['workId' => 'k1', 'savedAt' => 1])] + $state,
        '301 transaksi' => ['transactions' => array_fill(0, 301, ['type' => 'BONUS', 'amount' => 1, 'description' => 'x', 'createdAt' => 1])] + $state,
        'elemen bukan objek' => ['progress' => [5]] + $state,
    ];
    foreach ($buruk as $nama => $badan) {
        [$s, $r] = req('PUT', '/api/me/state', $badan, $tokenState);
        t("PUT state ditolak: $nama -> 422", $s === 422 && kode($r) === 'VALIDATION', "HTTP $s " . kode($r));
    }
    $besar = json_encode(['balance' => 1, 'bookmarks' => [], 'progress' => [], 'unlocked' => [], 'transactions' => [], 'sampah' => str_repeat('a', 1100000)]);
    [$s, $r] = req('PUT', '/api/me/state', null, $tokenState, $besar);
    t('PUT state > 1 MB ditolak -> 422', $s === 422);
    [$s, $r] = req('PUT', '/api/me/state', null, $tokenState, '{bukan json');
    t('PUT state JSON rusak -> 400', $s === 400);
    [$s, $r] = req('GET', '/api/me/state', null, $tokenState);
    t('Data lama utuh setelah semua PUT yang ditolak', ($r['data']['revision'] ?? 0) === 3);
    $panjang = $state;
    $panjang['transactions'][0]['description'] = str_repeat('é', 250);
    req('PUT', '/api/me/state', $panjang, $tokenState);
    [$s, $r] = req('GET', '/api/me/state', null, $tokenState);
    t('Teks description dipotong ke 200 karakter', mb_strlen($r['data']['transactions'][0]['description'] ?? '') === 200);

    // ------------------------------------------------------------------ pemisahan admin dan pembaca
    echo "== Admin terpisah dari pembaca\n";
    [$s, $r] = req('GET', '/api/health');
    t('Health memisahkan hitungan admin dan pembaca', $s === 200 && ($r['data']['totalAdmin'] ?? 0) >= 1
        && ($r['data']['totalPembaca'] ?? 0) >= 1 && $r['data']['totalAkun'] === $r['data']['totalAdmin'] + $r['data']['totalPembaca']);
    $usernameAdminBaru = 'adm' . $acak;
    [$s, $r] = req('POST', '/api/users', ['username' => $usernameAdminBaru, 'password' => 'sandi123', 'displayName' => 'Admin Uji', 'role' => 'ADMIN'], $adminToken);
    $adminBaruId = $r['data']['id'] ?? '';
    if ($adminBaruId !== '') $akunUji[] = $adminBaruId;
    t('Admin baru dibuat -> 201, peran ADMIN, id berawalan a-', $s === 201 && ($r['data']['role'] ?? '') === 'ADMIN' && str_starts_with($adminBaruId, 'a-'), "HTTP $s");
    [$s, $r] = req('POST', '/api/auth/login', ['username' => $usernameAdminBaru, 'password' => 'sandi123']);
    $tokenAdminBaru = $r['data']['token'] ?? '';
    t('Admin baru bisa masuk, peran ADMIN', $s === 200 && ($r['data']['user']['role'] ?? '') === 'ADMIN', "HTTP $s");
    [$s, $r] = req('GET', '/api/auth/me', null, $tokenAdminBaru);
    t('Token admin valid di /auth/me', $s === 200 && ($r['data']['role'] ?? '') === 'ADMIN');
    [$s, $r] = req('POST', '/api/auth/register', ['username' => $usernameAdminBaru, 'password' => 'sandi123', 'displayName' => 'Peniru Admin']);
    t('Daftar pembaca dengan nama akun milik admin -> 409 USERNAME_TAKEN', $s === 409 && kode($r) === 'USERNAME_TAKEN');
    [$s, $r] = req('GET', '/api/users?q=' . $usernameAdminBaru, null, $adminToken);
    t('Daftar akun menampilkan admin dengan peran ADMIN', $s === 200 && count($r['data'] ?? []) === 1 && $r['data'][0]['role'] === 'ADMIN');
    [$s, $r] = req('PUT', "/api/users/$adminBaruId", ['role' => 'USER'], $adminToken);
    t('Mengubah peran admin -> 409 ROLE_LOCKED', $s === 409 && kode($r) === 'ROLE_LOCKED');
    [$s, $r] = req('PUT', "/api/works/$karya/reviews", ['rating' => 5, 'body' => 'Ulasan dari admin'], $tokenAdminBaru);
    t('Admin menulis ulasan -> 403 ADMIN_NOT_ALLOWED', $s === 403 && kode($r) === 'ADMIN_NOT_ALLOWED');
    [$s, $r] = req('GET', '/api/me/state', null, $tokenAdminBaru);
    t('Admin membaca data pembaca -> 403 ADMIN_NOT_ALLOWED', $s === 403 && kode($r) === 'ADMIN_NOT_ALLOWED');
    [$s, $r] = req('GET', '/api/admin/sessions', null, $adminToken);
    $adaSesiAdmin = false;
    foreach ($r['data'] ?? [] as $baris) {
        if ($baris['username'] === $usernameAdminBaru && $baris['role'] === 'ADMIN') $adaSesiAdmin = true;
    }
    t('Sesi aktif memuat sesi admin baru', $s === 200 && $adaSesiAdmin);
    [$s, $r] = req('POST', '/api/auth/logout', null, $tokenAdminBaru);
    t('Admin keluar -> 200', $s === 200);
    [$s, $r] = req('GET', '/api/auth/me', null, $tokenAdminBaru);
    t('Token admin setelah keluar -> 401', $s === 401);
} finally {
    echo "== Pembersihan\n";
    bersihkan();
    if ($adminToken !== '') {
        foreach ($akunUji as $id) {
            [$s] = req('GET', "/api/users/$id", null, $adminToken);
            t("Akun uji $id terhapus", $s === 404);
        }
        foreach ($karyaUji as $id) {
            [$s] = req('GET', "/api/works/$id");
            t("Karya uji $id terhapus", $s === 404);
        }
    }
}

echo "\nRingkasan: $lulus LULUS, $gagal GAGAL\n";
exit($gagal === 0 ? 0 : 1);
