<?php
declare(strict_types=1);

/**
 * Memasang database KaryaKarsa: membuat database + tabel, lalu mengisi akun bawaan.
 * Akun admin disimpan di tabel `admins`, terpisah dari pembaca di tabel `users`.
 *
 *   C:\xampp\php\php.exe backend\database\install.php          (aman diulang, data tidak dihapus)
 *   C:\xampp\php\php.exe backend\database\install.php --reset  (hapus & buat ulang dari nol)
 *
 * Id akun bawaan sama persis dengan SeedCatalog.kt di aplikasi Android, supaya karya
 * contoh yang menunjuk "u-faztik" dkk. tetap cocok.
 */

$c = require __DIR__ . '/../src/config.php';
$reset = in_array('--reset', $argv, true);

$pdo = new PDO(
    "mysql:host={$c['db_host']};port={$c['db_port']};charset=utf8mb4",
    $c['db_user'],
    $c['db_pass'],
    [PDO::ATTR_ERRMODE => PDO::ERRMODE_EXCEPTION, PDO::ATTR_DEFAULT_FETCH_MODE => PDO::FETCH_ASSOC]
);

$nama = $c['db_name'];
if ($reset) {
    $pdo->exec("DROP DATABASE IF EXISTS `$nama`");
    echo "Database $nama dihapus.\n";
}
$pdo->exec("CREATE DATABASE IF NOT EXISTS `$nama` CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci");
$pdo->exec("USE `$nama`");
$pdo->exec(file_get_contents(__DIR__ . '/schema.sql'));
echo "Tabel siap.\n";

// ----- Migrasi idempoten untuk database lama -----
// works.base_rating: rating dasar dari admin; works.rating kini campuran dengan ulasan pembaca.
$adaKolom = $pdo->prepare(
    "SELECT COUNT(*) FROM information_schema.COLUMNS
     WHERE TABLE_SCHEMA = ? AND TABLE_NAME = 'works' AND COLUMN_NAME = 'base_rating'"
);
$adaKolom->execute([$nama]);
if ((int) $adaKolom->fetchColumn() === 0) {
    $pdo->exec('ALTER TABLE works ADD COLUMN base_rating DOUBLE NOT NULL DEFAULT 0 AFTER rating');
    $pdo->exec('UPDATE works SET base_rating = rating');
    echo "  + kolom works.base_rating ditambahkan\n";
}

// ----- Migrasi: pisahkan admin dari pembaca -----
// Database lama menyimpan admin di tabel `users` (kolom `role`). Pindahkan ke `admins`
// (id, kata sandi, dan sesi dipertahankan), lalu buang kolom `role` dari `users`.
$adaRole = $pdo->prepare(
    "SELECT COUNT(*) FROM information_schema.COLUMNS
     WHERE TABLE_SCHEMA = ? AND TABLE_NAME = 'users' AND COLUMN_NAME = 'role'"
);
$adaRole->execute([$nama]);
if ((int) $adaRole->fetchColumn() > 0) {
    $jumlahAdminLama = (int) $pdo->query("SELECT COUNT(*) FROM users WHERE role = 'ADMIN'")->fetchColumn();
    $pdo->exec(
        "INSERT IGNORE INTO admins (id, username, password_hash, display_name, is_active, created_at)
         SELECT id, username, password_hash, display_name, is_active, created_at FROM users WHERE role = 'ADMIN'"
    );
    $pdo->exec(
        "INSERT IGNORE INTO admin_tokens (token_hash, user_id, created_at, last_used_at, expires_at, ip_address)
         SELECT token_hash, user_id, created_at, last_used_at, expires_at, ip_address FROM auth_tokens
         WHERE user_id IN (SELECT id FROM users WHERE role = 'ADMIN')"
    );
    $dipindah = (int) $pdo->query(
        "SELECT COUNT(*) FROM admins WHERE id IN (SELECT id FROM users WHERE role = 'ADMIN')"
    )->fetchColumn();
    if ($dipindah !== $jumlahAdminLama) {
        fwrite(STDERR, "Migrasi dihentikan: $jumlahAdminLama admin lama, hanya $dipindah yang tersalin ke tabel admins.
");
        exit(1);
    }
    $pdo->exec("DELETE FROM users WHERE role = 'ADMIN'");   // sesi lamanya ikut terhapus (CASCADE)
    $pdo->exec('ALTER TABLE users DROP COLUMN role');
    echo "  + $dipindah akun admin dipindah dari users ke admins; kolom users.role dihapus
";
}

$now = (int) round(microtime(true) * 1000);
$HARI = 86400000;

// Admin: tabel `admins`.
$admin = [
    ['u-admin', 'admin', 'admin123', 'Admin KaryaKarsa'],
];
// Pembaca: tabel `users`. Nama dan nama akun meniru data pengguna sungguhan (fiktif) agar uji masuk
// terasa nyata. Kata sandi akun bawaan lama tetap sama; akun baru memakai pola <nama depan>123.
// [id, nama akun, kata sandi, nama tampilan, aktif, hari lalu akun dibuat]
$pembaca = [
    ['u-faztik',  'faztik',          'faztik123',  'Faizal Wiyatnodito',      1, 60],
    ['u-rico',    'rico',            'rico123',    'Rico Adicahyo Nirwikoro', 1, 60],
    ['u-syarif',  'syarif',          'syarif123',  'Muhammad Syarif',         1, 60],
    ['u-budi',    'budi.santoso',    'budi123',    'Budi Santoso',            1, 54],
    ['u-siti',    'siti.nurhaliza',  'siti123',    'Siti Nurhaliza',          1, 49],
    ['u-andi',    'andi.pratama',    'andi123',    'Andi Pratama',            1, 45],
    ['u-dewi',    'dewi.lestari',    'dewi123',    'Dewi Lestari',            1, 41],
    ['u-rizky',   'rizky.ramadhan',  'rizky123',   'Rizky Ramadhan',          1, 38],
    ['u-ayu',     'ayu.wulandari',   'ayu123',     'Ayu Wulandari',           1, 33],
    ['u-fajar',   'fajar.nugroho',   'fajar123',   'Fajar Nugroho',           1, 29],
    ['u-nadia',   'nadia.putri',     'nadia123',   'Nadia Putri Ananda',      1, 24],
    ['u-dimas',   'dimas.saputra',   'dimas123',   'Dimas Saputra',           1, 18],
    ['u-intan',   'intan.permata',   'intan123',   'Intan Permata Sari',      1, 12],
    ['u-hendra',  'hendra.wijaya',   'hendra123',  'Hendra Wijaya',           1, 7],
    // Akun nonaktif, untuk menguji pesan "Akun dinonaktifkan oleh admin".
    ['u-yoga',    'yoga.firmansyah', 'yoga123',    'Yoga Firmansyah',         0, 21],
];

$buat = static function (PDO $pdo, string $tabel, array $baris, int $now, int $hari) {
    $cek = $pdo->prepare("SELECT COUNT(*) FROM $tabel WHERE id = ? OR username = ?");
    $ins = $pdo->prepare(
        "INSERT INTO $tabel (id, username, password_hash, display_name, is_active, created_at) VALUES (?, ?, ?, ?, ?, ?)"
    );
    foreach ($baris as [$id, $user, $sandi, $tampil, $aktif, $lalu]) {
        $cek->execute([$id, $user]);
        if ((int) $cek->fetchColumn() === 0) {
            $ins->execute([$id, $user, password_hash($sandi, PASSWORD_BCRYPT), $tampil, $aktif, $now - $lalu * $hari]);
            echo "  + $tabel: $user" . ($aktif ? '' : ' (nonaktif)') . "
";
        } else {
            echo "  = $tabel: $user sudah ada
";
        }
    }
};
$buat($pdo, 'admins', array_map(static fn ($a) => [$a[0], $a[1], $a[2], $a[3], 1, 90], $admin), $now, $HARI);
$buat($pdo, 'users', $pembaca, $now, $HARI);

// ----- Katalog awal (hasil ekspor katalog bawaan aplikasi) -----
$seed = json_decode(file_get_contents(__DIR__ . '/seed_catalog.json'), true);
$cekKarya = $pdo->prepare('SELECT COUNT(*) FROM works WHERE id = ?');
$insKarya = $pdo->prepare(
    'INSERT INTO works (id, title, author, type, genre, tagline, synopsis, rating, reader_count,
                        release_order, cover_seed, is_featured, owner_id, created_at, updated_at, base_rating)
     VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)'
);
$insBab = $pdo->prepare(
    'INSERT INTO chapters (work_id, chapter_index, title, body, is_premium, price_kakoin)
     VALUES (?, ?, ?, ?, ?, ?)'
);
$baru = 0;
foreach ($seed['works'] as $w) {
    $cekKarya->execute([$w['id']]);
    if ((int) $cekKarya->fetchColumn() > 0) continue;
    $insKarya->execute([
        $w['id'], $w['title'], $w['author'], $w['type'], $w['genre'], $w['tagline'], $w['synopsis'],
        $w['rating'], $w['readerCount'], $w['releaseOrder'], $w['coverSeed'], $w['isFeatured'] ? 1 : 0,
        $w['ownerId'], $now, $now, $w['rating'],
    ]);
    foreach ($w['chapters'] as $b) {
        $insBab->execute([$w['id'], $b['chapterIndex'], $b['title'], $b['body'], $b['isPremium'] ? 1 : 0, $b['priceKakoin']]);
    }
    $baru++;
}
echo "  karya baru dimasukkan: $baru dari " . count($seed['works']) . "\n";
echo "Selesai.\n";
