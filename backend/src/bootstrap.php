<?php
declare(strict_types=1);

/**
 * Fungsi bantu bersama: koneksi database, respons JSON, validasi akun, dan autentikasi token.
 * Aturan validasi sengaja identik dengan ValidasiAkun di aplikasi Android.
 */

function config(): array
{
    static $cfg = null;
    return $cfg ??= require __DIR__ . '/config.php';
}

function db(): PDO
{
    static $pdo = null;
    if ($pdo === null) {
        $c = config();
        $dsn = "mysql:host={$c['db_host']};port={$c['db_port']};dbname={$c['db_name']};charset=utf8mb4";
        $pdo = new PDO($dsn, $c['db_user'], $c['db_pass'], [
            PDO::ATTR_ERRMODE => PDO::ERRMODE_EXCEPTION,
            PDO::ATTR_DEFAULT_FETCH_MODE => PDO::FETCH_ASSOC,
            PDO::ATTR_EMULATE_PREPARES => false,
        ]);
    }
    return $pdo;
}

function nowMs(): int
{
    return (int) round(microtime(true) * 1000);
}

// ----- Respons -----

function respond(int $status, array $body): never
{
    http_response_code($status);
    header('Content-Type: application/json; charset=utf-8');
    echo json_encode($body, JSON_UNESCAPED_UNICODE | JSON_UNESCAPED_SLASHES);
    exit;
}

function ok(string $message, mixed $data = null, int $status = 200): never
{
    respond($status, ['success' => true, 'message' => $message, 'data' => $data]);
}

function fail(int $status, string $code, string $message, array $extra = []): never
{
    respond($status, ['success' => false, 'code' => $code, 'message' => $message] + $extra);
}

function jsonBody(): array
{
    $raw = file_get_contents('php://input');
    if ($raw === false || trim($raw) === '') {
        return [];
    }
    $data = json_decode($raw, true);
    if (!is_array($data)) {
        fail(400, 'BAD_JSON', 'Isi permintaan harus berupa JSON yang valid');
    }
    return $data;
}

function str(array $body, string $key): string
{
    $v = $body[$key] ?? '';
    return is_string($v) ? $v : '';
}

// ----- Validasi (cermin ValidasiAkun.kt) -----

function periksaUsername(string $nilai): ?string
{
    $bersih = strtolower(trim($nilai));
    $len = strlen($bersih);
    if ($bersih === '') return 'Nama akun belum diisi';
    if ($len < 4) return 'Nama akun minimal 4 karakter';
    if ($len > 16) return 'Nama akun maksimal 16 karakter';
    if (!preg_match('/^[a-z0-9._]+$/', $bersih)) {
        return 'Nama akun hanya boleh huruf kecil, angka, titik, dan garis bawah';
    }
    return null;
}

function periksaSandi(string $nilai): ?string
{
    if ($nilai === '') return 'Kata sandi belum diisi';
    if (mb_strlen($nilai) < 6) return 'Kata sandi minimal 6 karakter';
    if (str_contains($nilai, ' ')) return 'Kata sandi tidak boleh memakai spasi';
    return null;
}

function periksaNama(string $nilai): ?string
{
    $n = trim($nilai);
    if ($n === '') return 'Nama tampilan belum diisi';
    if (mb_strlen($n) < 3) return 'Nama tampilan minimal 3 karakter';
    return null;
}

function periksaRole(string $nilai): ?string
{
    return in_array($nilai, ['USER', 'ADMIN'], true) ? null : 'Peran harus USER atau ADMIN';
}

// ----- Penyimpanan akun: pembaca di `users`, admin di `admins` (terpisah) -----

/** Peran => tabel akun. Nama tabel hanya berasal dari konstanta ini, tidak pernah dari input. */
const TABEL_AKUN = ['USER' => 'users', 'ADMIN' => 'admins'];
/** Peran => tabel sesi (token). */
const TABEL_TOKEN = ['USER' => 'auth_tokens', 'ADMIN' => 'admin_tokens'];

// ----- Representasi data -----

/** Bentuk akun yang dikirim ke klien. Kata sandi/hash tidak pernah ikut. */
function userJson(array $row): array
{
    return [
        'id' => $row['id'],
        'username' => $row['username'],
        'displayName' => $row['display_name'],
        'role' => $row['role'],
        'isActive' => (bool) $row['is_active'],
        'createdAt' => (int) $row['created_at'],
    ];
}

/** Satu akun dari tabel sesuai peran; kolom `role` ditambahkan dari nama tabelnya. */
function akunDiTabel(string $role, string $kolom, string $nilai): ?array
{
    $tabel = TABEL_AKUN[$role];
    $kolom = $kolom === 'id' ? 'id' : 'username';
    $st = db()->prepare("SELECT *, '$role' AS role FROM $tabel WHERE $kolom = ? LIMIT 1");
    $st->execute([$nilai]);
    return $st->fetch() ?: null;
}

/** Mencari di tabel pembaca lebih dulu, lalu admin. Nama akun unik lintas kedua tabel. */
function findUserByUsername(string $username): ?array
{
    return akunDiTabel('USER', 'username', $username) ?? akunDiTabel('ADMIN', 'username', $username);
}

function findUserById(string $id): ?array
{
    return akunDiTabel('USER', 'id', $id) ?? akunDiTabel('ADMIN', 'id', $id);
}

function tabelAkun(array $akun): string
{
    return TABEL_AKUN[$akun['role']];
}

function tabelToken(array $akun): string
{
    return TABEL_TOKEN[$akun['role']];
}

function countActiveAdmins(): int
{
    return (int) db()->query('SELECT COUNT(*) FROM admins WHERE is_active = 1')->fetchColumn();
}

// ----- Token & log masuk -----

function clientIp(): string
{
    return $_SERVER['REMOTE_ADDR'] ?? '';
}

function catatLogin(?string $userId, string $username, string $role, bool $berhasil, string $alasan): void
{
    $st = db()->prepare(
        'INSERT INTO login_logs (user_id, username, requested_role, success, reason, ip_address, created_at)
         VALUES (?, ?, ?, ?, ?, ?, ?)'
    );
    $st->execute([$userId, $username, $role, $berhasil ? 1 : 0, $alasan, clientIp(), nowMs()]);
}

/** Membuat token sesi baru; yang disimpan di database hanya hash SHA-256-nya. */
function buatToken(string $userId, string $role = 'USER'): string
{
    $token = bin2hex(random_bytes(32));
    $now = nowMs();
    $tabel = TABEL_TOKEN[$role];
    $st = db()->prepare(
        "INSERT INTO $tabel (token_hash, user_id, created_at, last_used_at, expires_at, ip_address)
         VALUES (?, ?, ?, ?, ?, ?)"
    );
    $st->execute([hash('sha256', $token), $userId, $now, $now, $now + config()['token_ttl'] * 1000, clientIp()]);
    return $token;
}

function bearerToken(): ?string
{
    $h = $_SERVER['HTTP_AUTHORIZATION'] ?? $_SERVER['REDIRECT_HTTP_AUTHORIZATION'] ?? '';
    if ($h === '' && function_exists('getallheaders')) {
        foreach (getallheaders() as $k => $v) {
            if (strcasecmp($k, 'Authorization') === 0) $h = $v;
        }
    }
    if (preg_match('/^Bearer\s+(\S+)$/i', $h, $m)) {
        return $m[1];
    }
    return null;
}

/**
 * Sesi untuk sebuah token: baris sesi + akun pemiliknya, dari tabel token pembaca atau admin.
 * Null bila token tidak dikenal. Kedaluwarsa dan status aktif diperiksa pemanggil.
 */
function sesiDariToken(string $token): ?array
{
    $hash = hash('sha256', $token);
    foreach (TABEL_TOKEN as $role => $tabel) {
        $st = db()->prepare("SELECT * FROM $tabel WHERE token_hash = ? LIMIT 1");
        $st->execute([$hash]);
        $row = $st->fetch();
        if ($row) {
            return [
                'hash' => $hash,
                'tabel' => $tabel,
                'expires_at' => (int) $row['expires_at'],
                'akun' => akunDiTabel($role, 'id', $row['user_id']),
            ];
        }
    }
    return null;
}

/** Mewajibkan token valid. Mengembalikan baris akun pemilik token. */
function requireAuth(): array
{
    $token = bearerToken();
    if ($token === null) {
        fail(401, 'UNAUTHORIZED', 'Token belum dikirim. Gunakan header Authorization: Bearer <token>');
    }
    $sesi = sesiDariToken($token);
    if (!$sesi || $sesi['expires_at'] < nowMs()) {
        fail(401, 'UNAUTHORIZED', 'Token tidak valid atau sudah kedaluwarsa');
    }
    $user = $sesi['akun'];
    if (!$user || !(int) $user['is_active']) {
        fail(401, 'UNAUTHORIZED', 'Akun tidak ditemukan atau dinonaktifkan');
    }
    db()->prepare('UPDATE ' . $sesi['tabel'] . ' SET last_used_at = ? WHERE token_hash = ?')
        ->execute([nowMs(), $sesi['hash']]);
    $user['_token_hash'] = $sesi['hash'];
    return $user;
}

/** Seperti requireAuth, tetapi hanya akun pembaca; admin tidak punya ulasan, komentar, atau data pembaca. */
function requirePembaca(): array
{
    $user = requireAuth();
    if ($user['role'] === 'ADMIN') {
        fail(403, 'ADMIN_NOT_ALLOWED', 'Akun admin tidak memiliki ulasan, komentar, atau data pembaca. Masuk dengan akun pembaca.');
    }
    return $user;
}

function requireAdmin(): array
{
    $user = requireAuth();
    if ($user['role'] !== 'ADMIN') {
        fail(403, 'FORBIDDEN', 'Hanya admin yang boleh mengakses ini');
    }
    return $user;
}
