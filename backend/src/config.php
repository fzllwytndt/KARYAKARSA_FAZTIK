<?php
// Konfigurasi backend KaryaKarsa. Nilai dapat ditimpa lewat variabel lingkungan.
return [
    'db_host' => getenv('KK_DB_HOST') ?: '127.0.0.1',
    'db_port' => getenv('KK_DB_PORT') ?: '3306',
    'db_name' => getenv('KK_DB_NAME') ?: 'karyakarsa',
    'db_user' => getenv('KK_DB_USER') ?: 'root',
    'db_pass' => getenv('KK_DB_PASS') ?: '',

    // Masa berlaku token sesi (detik): 30 hari.
    'token_ttl' => 60 * 60 * 24 * 30,

    // Mode demo "lupa kata sandi": true = kode pemulihan 6 digit ikut dikirim di respons API
    // (karena tidak ada layanan email sungguhan). WAJIB false di produksi — kalau tidak,
    // siapa pun bisa mengambil alih akun hanya dengan menebak nama akun.
    'demo_reset_code' => true,
];
