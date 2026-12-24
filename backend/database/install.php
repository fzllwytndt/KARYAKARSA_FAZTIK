<?php
declare(strict_types=1);

/**
 * Memasang database KaryaKarsa: membuat database + tabel, lalu mengisi akun bawaan.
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

$now = (int) round(microtime(true) * 1000);
$akun = [
    ['u-admin',   'admin',   'admin123',  'Admin KaryaKarsa',        'ADMIN'],
    ['u-faztik',  'faztik',  'faztik123', 'Faizal Wiyatnodito',      'USER'],
    ['u-rico',    'rico',    'rico123',   'Rico Adicahyo Nirwikoro', 'USER'],
    ['u-syarif',  'syarif',  'syarif123', 'Muhammad Syarif',         'USER'],
];
$cek = $pdo->prepare('SELECT COUNT(*) FROM users WHERE id = ?');
$ins = $pdo->prepare(
    'INSERT INTO users (id, username, password_hash, display_name, role, is_active, created_at)
     VALUES (?, ?, ?, ?, ?, 1, ?)'
);
foreach ($akun as [$id, $user, $sandi, $tampil, $role]) {
    $cek->execute([$id]);
    if ((int) $cek->fetchColumn() === 0) {
        $ins->execute([$id, $user, password_hash($sandi, PASSWORD_BCRYPT), $tampil, $role, $now]);
        echo "  + akun $user ($role)\n";
    } else {
        echo "  = akun $user sudah ada\n";
    }
}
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
