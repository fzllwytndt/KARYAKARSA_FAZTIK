-- Skema database KaryaKarsa (MySQL / MariaDB). Dibaca oleh install.php.

-- Akun PEMBACA saja. Akun admin disimpan terpisah di tabel `admins`.
CREATE TABLE IF NOT EXISTS users (
    id            VARCHAR(40)  NOT NULL PRIMARY KEY,
    username      VARCHAR(16)  NOT NULL,
    password_hash VARCHAR(255) NOT NULL,              -- bcrypt, bukan kata sandi asli
    display_name  VARCHAR(100) NOT NULL,
    is_active     TINYINT(1)   NOT NULL DEFAULT 1,
    created_at    BIGINT       NOT NULL,              -- epoch milidetik, sama seperti di Android
    UNIQUE KEY uq_users_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Akun ADMIN saja, sengaja dipisah dari pembaca. Admin tidak punya ulasan, komentar, koleksi,
-- saldo, atau karya pribadi; ia hanya mengelola akun dan katalog. Nama akun unik lintas
-- `users` dan `admins` (dijaga oleh kode, karena MySQL tidak bisa UNIQUE lintas tabel).
CREATE TABLE IF NOT EXISTS admins (
    id            VARCHAR(40)  NOT NULL PRIMARY KEY,
    username      VARCHAR(16)  NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    display_name  VARCHAR(100) NOT NULL,
    is_active     TINYINT(1)   NOT NULL DEFAULT 1,
    created_at    BIGINT       NOT NULL,
    UNIQUE KEY uq_admins_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Sesi masuk: satu baris per token. Yang disimpan hanya hash SHA-256 token.
CREATE TABLE IF NOT EXISTS auth_tokens (
    token_hash   CHAR(64)    NOT NULL PRIMARY KEY,
    user_id      VARCHAR(40) NOT NULL,
    created_at   BIGINT      NOT NULL,
    last_used_at BIGINT      NOT NULL,
    expires_at   BIGINT      NOT NULL,
    ip_address   VARCHAR(45) NULL,
    KEY idx_tokens_user (user_id),
    CONSTRAINT fk_tokens_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Sesi masuk akun admin (bentuk sama dengan auth_tokens, tetapi mengacu ke tabel admins).
CREATE TABLE IF NOT EXISTS admin_tokens (
    token_hash   CHAR(64)    NOT NULL PRIMARY KEY,
    user_id      VARCHAR(40) NOT NULL,                -- id baris di tabel admins
    created_at   BIGINT      NOT NULL,
    last_used_at BIGINT      NOT NULL,
    expires_at   BIGINT      NOT NULL,
    ip_address   VARCHAR(45) NULL,
    KEY idx_admin_tokens_user (user_id),
    CONSTRAINT fk_admin_tokens_admin FOREIGN KEY (user_id) REFERENCES admins (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Riwayat setiap percobaan masuk (berhasil maupun gagal).
CREATE TABLE IF NOT EXISTS login_logs (
    id             BIGINT      NOT NULL AUTO_INCREMENT PRIMARY KEY,
    user_id        VARCHAR(40) NULL,                  -- NULL bila nama akun tidak terdaftar
    username       VARCHAR(50) NOT NULL,
    requested_role VARCHAR(10) NOT NULL,
    success        TINYINT(1)  NOT NULL,
    reason         VARCHAR(20) NOT NULL,              -- OK, NOT_FOUND, WRONG_PASSWORD, WRONG_ROLE, INACTIVE
    ip_address     VARCHAR(45) NULL,
    created_at     BIGINT      NOT NULL,
    KEY idx_logs_created (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Katalog karya (novel & komik). owner_id NULL = katalog resmi aplikasi.
CREATE TABLE IF NOT EXISTS works (
    id            VARCHAR(40)  NOT NULL PRIMARY KEY,
    title         VARCHAR(80)  NOT NULL,
    author        VARCHAR(60)  NOT NULL,
    type          ENUM('NOVEL','KOMIK') NOT NULL,
    genre         ENUM('ROMANCE','FANTASY','ACTION','COMEDY','HORROR','MYSTERY','DRAMA','SLICE_OF_LIFE') NOT NULL,
    tagline       VARCHAR(120) NOT NULL DEFAULT '',
    synopsis      TEXT         NOT NULL,
    rating        DOUBLE       NOT NULL DEFAULT 0,        -- rating tampilan = campuran base_rating + ulasan pembaca
    base_rating   DOUBLE       NOT NULL DEFAULT 0,        -- rating dasar yang diatur admin
    reader_count  INT          NOT NULL DEFAULT 0,
    release_order INT          NOT NULL DEFAULT 0,
    cover_seed    TINYINT      NOT NULL DEFAULT 0,
    is_featured   TINYINT(1)   NOT NULL DEFAULT 0,
    owner_id      VARCHAR(40)  NULL,
    created_at    BIGINT       NOT NULL,
    updated_at    BIGINT       NOT NULL,
    UNIQUE KEY uq_works_title (title),               -- collation ci (bawaan): judul unik tanpa peduli huruf besar/kecil
    KEY idx_works_genre (genre),
    KEY idx_works_type (type),
    KEY idx_works_owner (owner_id),
    -- Akun dihapus -> karyanya tidak ikut hilang, hanya kehilangan pemilik (jadi katalog umum).
    CONSTRAINT fk_works_owner FOREIGN KEY (owner_id) REFERENCES users (id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS chapters (
    work_id       VARCHAR(40) NOT NULL,
    chapter_index INT         NOT NULL,                -- mulai dari 1, selalu berurutan tanpa lubang
    title         VARCHAR(80) NOT NULL,
    body          MEDIUMTEXT  NOT NULL,
    is_premium    TINYINT(1)  NOT NULL DEFAULT 0,
    price_kakoin  INT         NOT NULL DEFAULT 0,
    PRIMARY KEY (work_id, chapter_index),
    CONSTRAINT fk_chapters_work FOREIGN KEY (work_id) REFERENCES works (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Ulasan pembaca: satu ulasan per akun per karya. Rating tampilan karya (works.rating)
-- dihitung dari base_rating + ulasan ini.
CREATE TABLE IF NOT EXISTS reviews (
    id         BIGINT      NOT NULL AUTO_INCREMENT PRIMARY KEY,
    work_id    VARCHAR(40) NOT NULL,
    user_id    VARCHAR(40) NOT NULL,
    rating     TINYINT     NOT NULL,                      -- 1..5
    body       VARCHAR(500) NOT NULL DEFAULT '',
    created_at BIGINT      NOT NULL,
    updated_at BIGINT      NOT NULL,
    UNIQUE KEY uq_reviews_work_user (work_id, user_id),
    KEY idx_reviews_created (created_at),
    CONSTRAINT fk_reviews_work FOREIGN KEY (work_id) REFERENCES works (id) ON DELETE CASCADE,
    CONSTRAINT fk_reviews_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Komentar per bab.
CREATE TABLE IF NOT EXISTS comments (
    id            BIGINT      NOT NULL AUTO_INCREMENT PRIMARY KEY,
    work_id       VARCHAR(40) NOT NULL,
    chapter_index INT         NOT NULL,
    user_id       VARCHAR(40) NOT NULL,
    body          VARCHAR(500) NOT NULL,
    created_at    BIGINT      NOT NULL,
    KEY idx_comments_chapter (work_id, chapter_index, id),
    CONSTRAINT fk_comments_work FOREIGN KEY (work_id) REFERENCES works (id) ON DELETE CASCADE,
    CONSTRAINT fk_comments_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Kode pemulihan kata sandi (hanya hash-nya yang disimpan), satu baris aktif per akun.
CREATE TABLE IF NOT EXISTS password_resets (
    user_id    VARCHAR(40)  NOT NULL PRIMARY KEY,
    code_hash  VARCHAR(255) NOT NULL,
    expires_at BIGINT       NOT NULL,
    attempts   INT          NOT NULL DEFAULT 0,
    created_at BIGINT       NOT NULL,
    CONSTRAINT fk_resets_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Data pembaca yang disinkronkan ke server: koleksi, progres, bab terbuka, saldo, riwayat (JSON).
CREATE TABLE IF NOT EXISTS user_state (
    user_id    VARCHAR(40) NOT NULL PRIMARY KEY,
    revision   INT         NOT NULL DEFAULT 1,
    data       MEDIUMTEXT  NOT NULL,
    updated_at BIGINT      NOT NULL,
    CONSTRAINT fk_state_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
