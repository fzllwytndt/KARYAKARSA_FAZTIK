<?php
declare(strict_types=1);

require __DIR__ . '/../src/bootstrap.php';
require __DIR__ . '/../src/works.php';
require __DIR__ . '/../src/features.php';

header('Access-Control-Allow-Origin: *');
header('Access-Control-Allow-Headers: Content-Type, Authorization');
header('Access-Control-Allow-Methods: GET, POST, PUT, PATCH, DELETE, OPTIONS');

$method = $_SERVER['REQUEST_METHOD'];
if ($method === 'OPTIONS') {
    http_response_code(204);
    exit;
}

$path = rtrim(parse_url($_SERVER['REQUEST_URI'], PHP_URL_PATH) ?: '/', '/');
if ($path === '') $path = '/';

try {
    route($method, $path);
} catch (PDOException $e) {
    fail(500, 'DB_ERROR', 'Database tidak dapat diakses: ' . $e->getMessage());
} catch (Throwable $e) {
    fail(500, 'SERVER_ERROR', $e->getMessage());
}

function route(string $method, string $path)
{
    // ----- Umum -----
    if ($path === '/' || $path === '/api' || $path === '/api/health') {
        $pembaca = (int) db()->query('SELECT COUNT(*) FROM users')->fetchColumn();
        $admin = (int) db()->query('SELECT COUNT(*) FROM admins')->fetchColumn();
        ok('KaryaKarsa API aktif', [
            'database' => 'terhubung',
            'totalAkun' => $pembaca + $admin,
            'totalPembaca' => $pembaca,
            'totalAdmin' => $admin,
        ]);
    }

    // ----- Autentikasi -----
    if ($path === '/api/auth/login' && $method === 'POST') return login();
    if ($path === '/api/auth/register' && $method === 'POST') return register();
    if ($path === '/api/auth/logout' && $method === 'POST') return logout();
    if ($path === '/api/auth/me' && $method === 'GET') return me();
    if ($path === '/api/auth/me' && ($method === 'PATCH' || $method === 'PUT')) return updateMe();
    if ($path === '/api/auth/change-password' && $method === 'POST') return changePassword();
    if ($path === '/api/auth/forgot-password' && $method === 'POST') return forgotPassword();
    if ($path === '/api/auth/reset-password' && $method === 'POST') return resetPassword();

    // ----- Data pembaca (sinkronisasi) -----
    if ($path === '/api/me/state') {
        if ($method === 'GET') return getState();
        if ($method === 'PUT') return putState();
    }

    // ----- Pengelolaan akun (admin) -----
    if ($path === '/api/users' && $method === 'GET') return listUsers();
    if ($path === '/api/users' && $method === 'POST') return createUser();
    if (preg_match('#^/api/users/([A-Za-z0-9_-]+)$#', $path, $m)) {
        if ($method === 'GET') return showUser($m[1]);
        if ($method === 'PUT') return updateUser($m[1]);
        if ($method === 'DELETE') return deleteUser($m[1]);
    }

    // ----- Katalog karya & bab -----
    if ($path === '/api/catalog' && $method === 'GET') return catalog();
    if ($path === '/api/works' && $method === 'GET') return listWorks();
    if ($path === '/api/works' && $method === 'POST') return createWork();
    if (preg_match('#^/api/works/([A-Za-z0-9_-]+)$#', $path, $m)) {
        if ($method === 'GET') return showWork($m[1]);
        if ($method === 'PUT') return updateWork($m[1]);
        if ($method === 'DELETE') return deleteWork($m[1]);
    }
    if (preg_match('#^/api/works/([A-Za-z0-9_-]+)/chapters$#', $path, $m) && $method === 'POST') {
        return createChapter($m[1]);
    }
    if (preg_match('#^/api/works/([A-Za-z0-9_-]+)/chapters/(\d+)$#', $path, $m)) {
        if ($method === 'PUT') return updateChapter($m[1], (int) $m[2]);
        if ($method === 'DELETE') return deleteChapter($m[1], (int) $m[2]);
    }

    // ----- Ulasan & komentar -----
    if (preg_match('#^/api/works/([A-Za-z0-9_-]+)/reviews$#', $path, $m)) {
        if ($method === 'GET') return listReviews($m[1]);
        if ($method === 'PUT') return putReview($m[1]);
    }
    if (preg_match('#^/api/works/([A-Za-z0-9_-]+)/reviews/mine$#', $path, $m) && $method === 'DELETE') {
        return deleteMyReview($m[1]);
    }
    if (preg_match('#^/api/reviews/(\d+)$#', $path, $m) && $method === 'DELETE') {
        return deleteReview((int) $m[1]);
    }
    if (preg_match('#^/api/works/([A-Za-z0-9_-]+)/chapters/(\d+)/comments$#', $path, $m)) {
        if ($method === 'GET') return listComments($m[1], (int) $m[2]);
        if ($method === 'POST') return createComment($m[1], (int) $m[2]);
    }
    if (preg_match('#^/api/comments/(\d+)$#', $path, $m) && $method === 'DELETE') {
        return deleteComment((int) $m[1]);
    }

    // ----- Pemantauan (admin) -----
    if ($path === '/api/admin/login-logs' && $method === 'GET') return loginLogs();
    if ($path === '/api/admin/sessions' && $method === 'GET') return sessions();

    fail(404, 'NOT_FOUND', "Endpoint $method $path tidak ditemukan");
}

// =====================================================================================
// Autentikasi
// =====================================================================================

function login(): void
{
    $b = jsonBody();
    $username = strtolower(trim(str($b, 'username')));
    $password = str($b, 'password');
    // Peran ditentukan oleh akunnya sendiri. Kolom 'role' pada permintaan bersifat opsional dan
    // hanya dipertahankan agar klien lama tetap berfungsi: bila diisi, harus cocok dengan akun.
    $roleDiminta = strtoupper(str($b, 'role'));
    $role = $roleDiminta ?: 'USER';

    if ($username === '' || $password === '') {
        fail(422, 'VALIDATION', 'username dan password wajib diisi');
    }
    if ($roleDiminta !== '' && ($e = periksaRole($roleDiminta))) fail(422, 'VALIDATION', $e);

    $akun = findUserByUsername($username);
    if (!$akun) {
        catatLogin(null, $username, $role, false, 'NOT_FOUND');
        fail(404, 'NOT_FOUND', 'Nama akun tidak terdaftar');
    }
    if ($roleDiminta === '') $role = $akun['role'];
    if (!password_verify($password, $akun['password_hash'])) {
        catatLogin($akun['id'], $username, $role, false, 'WRONG_PASSWORD');
        fail(401, 'WRONG_PASSWORD', 'Kata sandi salah');
    }
    if ($roleDiminta !== '' && $akun['role'] !== $roleDiminta) {
        catatLogin($akun['id'], $username, $role, false, 'WRONG_ROLE');
        fail(403, 'WRONG_ROLE', 'Akun ini terdaftar sebagai ' . $akun['role'], ['actualRole' => $akun['role']]);
    }
    if (!(int) $akun['is_active']) {
        catatLogin($akun['id'], $username, $role, false, 'INACTIVE');
        fail(403, 'INACTIVE', 'Akun dinonaktifkan oleh admin');
    }

    catatLogin($akun['id'], $username, $role, true, 'OK');
    ok('Berhasil masuk', ['token' => buatToken($akun['id'], $akun['role']), 'user' => userJson($akun)]);
}

function register(): void
{
    $b = jsonBody();
    $user = buatAkun(str($b, 'username'), str($b, 'password'), str($b, 'displayName'), 'USER');
    ok('Akun dibuat', ['token' => buatToken($user['id'], 'USER'), 'user' => userJson($user)], 201);
}

function logout(): void
{
    $user = requireAuth();
    db()->prepare('DELETE FROM ' . tabelToken($user) . ' WHERE token_hash = ?')->execute([$user['_token_hash']]);
    ok('Berhasil keluar');
}

function me(): void
{
    ok('Sesi valid', userJson(requireAuth()));
}

function updateMe(): void
{
    $user = requireAuth();
    $nama = trim(str(jsonBody(), 'displayName'));
    if ($e = periksaNama($nama)) fail(422, 'VALIDATION', $e);
    db()->prepare('UPDATE ' . tabelAkun($user) . ' SET display_name = ? WHERE id = ?')->execute([$nama, $user['id']]);
    ok('Nama tampilan diperbarui', userJson(findUserById($user['id'])));
}

// =====================================================================================
// Pengelolaan akun
// =====================================================================================

/** Membuat akun baru setelah validasi; menghentikan permintaan dengan galat bila tidak valid. */
function buatAkun(string $username, string $password, string $displayName, string $role): array
{
    $username = strtolower(trim($username));
    if ($e = periksaUsername($username)) fail(422, 'VALIDATION', $e);
    if ($e = periksaSandi($password)) fail(422, 'VALIDATION', $e);
    if ($e = periksaNama($displayName)) fail(422, 'VALIDATION', $e);
    if ($e = periksaRole($role)) fail(422, 'VALIDATION', $e);
    if (findUserByUsername($username)) {
        fail(409, 'USERNAME_TAKEN', "Nama akun $username sudah dipakai");
    }

    // Admin disimpan di tabel `admins`, pembaca di `users` (terpisah). Awalan id membedakan keduanya.
    $id = ($role === 'ADMIN' ? 'a-' : 'u-') . substr(bin2hex(random_bytes(4)), 0, 8);
    $tabel = TABEL_AKUN[$role];
    db()->prepare(
        "INSERT INTO $tabel (id, username, password_hash, display_name, is_active, created_at)
         VALUES (?, ?, ?, ?, 1, ?)"
    )->execute([$id, $username, password_hash($password, PASSWORD_BCRYPT), trim($displayName), nowMs()]);
    return akunDiTabel($role, 'id', $id);
}

function listUsers(): void
{
    requireAdmin();
    $q = trim((string) ($_GET['q'] ?? ''));
    $like = '%' . $q . '%';
    $semua = [];
    // Dua tabel terpisah digabung hanya untuk tampilan admin: admin dulu, lalu pembaca.
    foreach (['ADMIN', 'USER'] as $role) {
        $tabel = TABEL_AKUN[$role];
        if ($q === '') {
            $st = db()->query("SELECT *, '$role' AS role FROM $tabel ORDER BY display_name ASC");
        } else {
            $st = db()->prepare(
                "SELECT *, '$role' AS role FROM $tabel WHERE username LIKE ? OR display_name LIKE ? ORDER BY display_name ASC"
            );
            $st->execute([$like, $like]);
        }
        foreach ($st->fetchAll() as $baris) $semua[] = $baris;
    }
    ok('Daftar akun', array_map('userJson', $semua));
}

function showUser(string $id): void
{
    requireAdmin();
    $akun = findUserById($id) ?? fail(404, 'NOT_FOUND', 'Akun tidak ditemukan');
    ok('Detail akun', userJson($akun));
}

function createUser(): void
{
    requireAdmin();
    $b = jsonBody();
    $akun = buatAkun(
        str($b, 'username'),
        str($b, 'password'),
        str($b, 'displayName'),
        strtoupper(str($b, 'role') ?: 'USER')
    );
    ok('Akun ' . $akun['username'] . ' dibuat', userJson($akun), 201);
}

function updateUser(string $id): void
{
    requireAdmin();
    $asal = findUserById($id) ?? fail(404, 'NOT_FOUND', 'Akun tidak ditemukan');
    $b = jsonBody();

    $username = strtolower(trim(str($b, 'username') ?: $asal['username']));
    $password = str($b, 'password');
    $nama = str($b, 'displayName') ?: $asal['display_name'];
    $role = strtoupper(str($b, 'role') ?: $asal['role']);
    $aktif = array_key_exists('isActive', $b) ? (bool) $b['isActive'] : (bool) $asal['is_active'];

    if ($e = periksaUsername($username)) fail(422, 'VALIDATION', $e);
    if ($e = periksaNama($nama)) fail(422, 'VALIDATION', $e);
    if ($e = periksaRole($role)) fail(422, 'VALIDATION', $e);
    if ($password !== '' && ($e = periksaSandi($password))) fail(422, 'VALIDATION', $e);

    // Admin dan pembaca disimpan di tabel berbeda, jadi peran tidak dapat dipindah lewat ubah akun.
    if ($role !== $asal['role']) {
        fail(409, 'ROLE_LOCKED', 'Peran akun tidak dapat diubah. Buat akun baru dengan peran yang diinginkan.');
    }

    $lain = findUserByUsername($username);
    if ($lain && $lain['id'] !== $id) {
        fail(409, 'USERNAME_TAKEN', "Nama akun $username sudah dipakai");
    }

    // Jangan sampai aplikasi kehilangan seluruh akun admin yang aktif.
    $melepasAdmin = $asal['role'] === 'ADMIN' && !$aktif;
    if ($melepasAdmin && adminAktif() <= 1) {
        fail(409, 'LAST_ADMIN', 'Ini satu-satunya akun admin. Buat akun admin lain lebih dahulu.');
    }

    $hash = $password !== '' ? password_hash($password, PASSWORD_BCRYPT) : $asal['password_hash'];
    db()->prepare(
        'UPDATE ' . tabelAkun($asal) . ' SET username = ?, password_hash = ?, display_name = ?, is_active = ? WHERE id = ?'
    )->execute([$username, $hash, trim($nama), $aktif ? 1 : 0, $id]);

    // Akun yang dinonaktifkan langsung kehilangan semua sesinya.
    if (!$aktif) {
        db()->prepare('DELETE FROM ' . tabelToken($asal) . ' WHERE user_id = ?')->execute([$id]);
    }
    ok("Akun $username diperbarui", userJson(findUserById($id)));
}

function deleteUser(string $id): void
{
    $admin = requireAdmin();
    $target = findUserById($id) ?? fail(404, 'NOT_FOUND', 'Akun tidak ditemukan');
    if ($id === $admin['id']) {
        fail(409, 'SELF_DELETE', 'Akun yang sedang dipakai tidak dapat dihapus');
    }
    if ($target['role'] === 'ADMIN' && adminAktif() <= 1) {
        fail(409, 'LAST_ADMIN', 'Ini satu-satunya akun admin. Buat akun admin lain lebih dahulu.');
    }
    db()->prepare('DELETE FROM ' . tabelAkun($target) . ' WHERE id = ?')->execute([$id]); // token ikut terhapus (CASCADE)
    ok('Akun ' . $target['username'] . ' dihapus');
}

function adminAktif(): int
{
    return countActiveAdmins();
}

// =====================================================================================
// Pemantauan data masuk
// =====================================================================================

function loginLogs(): void
{
    requireAdmin();
    $limit = max(1, min(500, (int) ($_GET['limit'] ?? 50)));
    $sql = 'SELECT id, user_id, username, requested_role, success, reason, ip_address, created_at
            FROM login_logs';
    $args = [];
    if (isset($_GET['success'])) {
        $sql .= ' WHERE success = ?';
        $args[] = $_GET['success'] === '1' || $_GET['success'] === 'true' ? 1 : 0;
    }
    $sql .= ' ORDER BY id DESC LIMIT ' . $limit;
    $st = db()->prepare($sql);
    $st->execute($args);
    $rows = array_map(static fn ($r) => [
        'id' => (int) $r['id'],
        'userId' => $r['user_id'],
        'username' => $r['username'],
        'requestedRole' => $r['requested_role'],
        'success' => (bool) $r['success'],
        'reason' => $r['reason'],
        'ipAddress' => $r['ip_address'],
        'createdAt' => (int) $r['created_at'],
    ], $st->fetchAll());
    ok('Riwayat percobaan masuk', $rows);
}

function sessions(): void
{
    requireAdmin();
    $sekarang = nowMs();
    $st = db()->query(
        "SELECT t.user_id, u.username, 'USER' AS role, t.created_at, t.last_used_at, t.expires_at, t.ip_address
         FROM auth_tokens t JOIN users u ON u.id = t.user_id WHERE t.expires_at > $sekarang
         UNION ALL
         SELECT t.user_id, a.username, 'ADMIN' AS role, t.created_at, t.last_used_at, t.expires_at, t.ip_address
         FROM admin_tokens t JOIN admins a ON a.id = t.user_id WHERE t.expires_at > $sekarang
         ORDER BY last_used_at DESC"
    );
    $rows = array_map(static fn ($r) => [
        'userId' => $r['user_id'],
        'username' => $r['username'],
        'role' => $r['role'],
        'createdAt' => (int) $r['created_at'],
        'lastUsedAt' => (int) $r['last_used_at'],
        'expiresAt' => (int) $r['expires_at'],
        'ipAddress' => $r['ip_address'],
    ], $st->fetchAll());
    ok('Sesi aktif', $rows);
}
