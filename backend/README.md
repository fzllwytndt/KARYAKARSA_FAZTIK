# Backend KaryaKarsa (PHP + MySQL)

Menyimpan akun dan data login di database MySQL, dapat dicek lewat Postman.

## Menjalankan
1. XAMPP: nyalakan **Apache** dan **MySQL**.
2. Pasang database (sekali saja, aman diulang): `C:\xampp\php\php.exe backend\database\install.php`
   (`--reset` untuk membuat ulang dari nol).
3. Apache melayani `backend/public` di **port 3001** (vhost di `C:\xampp\apache\conf\extra\httpd-vhosts.conf`,
   path-nya absolut — ubah bila folder project dipindah).
4. Cek: <http://localhost:3001/api/health>

## Akun bawaan
| Peran | Username | Sandi |
|---|---|---|
| Admin (tabel `admins`) | `admin` | `admin123` |
| User (tabel `users`) | `faztik` / `rico` / `syarif` | `faztik123` / `rico123` / `syarif123` |
| User | `budi.santoso` | `budi123` |
| User | `siti.nurhaliza` | `siti123` |
| User | `andi.pratama` | `andi123` |
| User | `dewi.lestari` | `dewi123` |
| User | `rizky.ramadhan` | `rizky123` |
| User | `ayu.wulandari` | `ayu123` |
| User | `fajar.nugroho` | `fajar123` |
| User | `nadia.putri` | `nadia123` |
| User | `dimas.saputra` | `dimas123` |
| User | `intan.permata` | `intan123` |
| User | `hendra.wijaya` | `hendra123` |
| User **nonaktif** (uji pesan akun dinonaktifkan) | `yoga.firmansyah` | `yoga123` |

Nama dan nama akun user di atas fiktif tetapi berbentuk seperti pengguna sungguhan. Pola sandi akun baru: `<nama depan>123`.
Sandi disimpan sebagai hash bcrypt (kolom `password_hash`), tidak pernah dikirim balik oleh API.

**Admin dan user disimpan di tabel terpisah.** `admins` hanya berisi admin; `users` hanya berisi pembaca.
Nama akun tetap unik lintas kedua tabel. Admin tidak punya ulasan, komentar, koleksi, saldo, atau karya pribadi
(endpoint itu membalas 403 `ADMIN_NOT_ALLOWED`), dan peran sebuah akun tidak dapat diubah (409 `ROLE_LOCKED`):
buat akun baru dengan peran yang diinginkan. Bentuk respons API tidak berubah, jadi aplikasi Android tidak perlu diubah.

## Endpoint
| Metode | Path | Akses |
|---|---|---|
| GET | `/api/health` | publik |
| POST | `/api/auth/login` `{username,password}` — peran mengikuti akun; `role` opsional, bila diisi harus cocok | publik |
| POST | `/api/auth/register` `{username,password,displayName}` | publik (role USER) |
| POST | `/api/auth/logout` | token |
| GET / PUT | `/api/auth/me` | token |
| POST | `/api/auth/change-password` `{oldPassword,newPassword}` | token |
| POST | `/api/auth/forgot-password` `{username}` | publik (akun USER) |
| POST | `/api/auth/reset-password` `{username,code,newPassword}` | publik (akun USER) |
| GET / PUT | `/api/me/state` (sinkron koleksi, progres, bab terbuka, saldo, riwayat) | token |
| GET / POST | `/api/users` (`?q=`) | admin |
| GET / PUT / DELETE | `/api/users/{id}` | admin |
| GET | `/api/admin/login-logs` (`?limit=&success=`) | admin |
| GET | `/api/admin/sessions` | admin |
| GET | `/api/catalog` (seluruh karya + bab, untuk sinkron aplikasi) | publik |
| GET | `/api/works` (`?q=&type=&genre=&owner=`) | publik |
| GET | `/api/works/{id}` (karya + bab) | publik |
| POST | `/api/works` | token (pemilik = akun itu; admin + `"official": true` = katalog resmi) |
| PUT / DELETE | `/api/works/{id}` | admin atau pemilik |
| POST | `/api/works/{id}/chapters` | admin atau pemilik |
| PUT / DELETE | `/api/works/{id}/chapters/{n}` (hapus = nomor bab sesudahnya digeser, komentarnya ikut bergeser) | admin atau pemilik |
| GET | `/api/works/{id}/reviews` (`?limit=&offset=`; menyertakan `mine` bila token valid) | publik |
| PUT | `/api/works/{id}/reviews` `{rating 1-5, body ≤500}` (upsert ulasan sendiri) | token (bukan penulis karya itu) |
| DELETE | `/api/works/{id}/reviews/mine` | token |
| DELETE | `/api/reviews/{id}` | penulis ulasan atau admin |
| GET | `/api/works/{id}/chapters/{n}/comments` (`?limit=&before=<idKomentar>`) | publik |
| POST | `/api/works/{id}/chapters/{n}/comments` `{body 1-500}` (jeda 5 detik per akun) | token |
| DELETE | `/api/comments/{id}` | penulis komentar, pemilik karya, atau admin |

`rating` dasar, `readerCount`, dan `isFeatured` hanya bisa diatur admin; dari akun biasa diabaikan.
Akun yang dihapus tidak menghapus karyanya: `owner_id` menjadi `NULL` (jadi katalog umum).

Token dikirim lewat header `Authorization: Bearer <token>`.

## Ulasan, komentar, sandi, dan sinkron

**Rating campuran.** Kolom `works.rating` (yang dikirim ke aplikasi) adalah rating *tampilan*, dihitung ulang tiap ada
ulasan ditulis/dihapus: tanpa ulasan = rating dasar (`works.base_rating`, diatur admin); dasar 0 = rata-rata ulasan;
selain itu `(dasar × 5 + jumlahBintang) / (5 + jumlahUlasan)` dibulatkan 1 desimal — jadi rating dasar bernilai
setara 5 ulasan dan perlahan tergeser oleh pembaca. Admin yang mengirim `rating` pada `PUT /api/works/{id}` mengubah
rating *dasar*; tanpa `rating` pada permintaan, rating dasar dipertahankan. Satu akun satu ulasan per karya;
penulis tidak boleh menilai karyanya sendiri (`403 OWN_WORK`).

**Komentar bab** dikaitkan ke `(karya, nomor bab)`. Saat sebuah bab dihapus, komentarnya ikut terhapus dan komentar
bab-bab sesudahnya ikut turun satu nomor (sejalan dengan penomoran ulang bab). Komentar dibatasi 500 karakter dan
satu komentar per 5 detik per akun (`429 TOO_FAST`).

**Ganti sandi** (`change-password`): sandi lama yang salah dibalas **403 `WRONG_PASSWORD`** — sengaja bukan 401, karena
aplikasi menganggap 401 = sesi berakhir. Setelah berhasil, sesi di perangkat lain dicabut; sesi yang sedang dipakai tetap hidup.

**Lupa sandi** (`forgot-password` → `reset-password`): kode 6 digit berlaku 10 menit, hanya hash-nya yang disimpan,
maksimal 5 kali salah (kali ke-5 → `429 TOO_MANY_ATTEMPTS` dan kode dihapus), permintaan kode baru minimal berjarak
60 detik. Karena tidak ada layanan email, kode **ditulis ke `backend/storage/outbox.log`** (kotak surat simulasi, tidak
ikut Git) dan — selama `demo_reset_code` bernilai `true` di `src/config.php` — ikut dikirim di respons (`data.demoCode`)
agar bisa dicoba di aplikasi. **Wajib `false` di produksi**, kalau tidak siapa pun yang tahu nama akun bisa mengambil alih
akunnya. Akun admin ditolak (`403 ADMIN_NOT_ALLOWED`): sandi admin diatur ulang oleh admin lain lewat halaman kelola pengguna.
Reset yang berhasil mencabut semua sesi akun itu dan dicatat di `login_logs` dengan alasan `PASSWORD_RESET`.

**Sinkron data pembaca** (`/api/me/state`): satu dokumen JSON per akun berisi `balance`, `bookmarks`, `progress`,
`unlocked`, `transactions`. `GET` mengembalikan `data: null` bila belum pernah disimpan; `PUT` mengganti seluruh dokumen
(divalidasi ketat: tipe, rentang, batas 1000/1000/1000/300 elemen, maks 1 MB) dan menaikkan `revision` tiap simpan.
Server tidak menggabungkan data — penyelesaian konflik (mana yang menang) ada di klien.

## Menguji
Uji asap otomatis untuk semua endpoint di atas (±120 butir, ±10 detik; membuat dan menghapus data ujinya sendiri):

    C:\xampp\php\php.exe backend\tests\api_smoke_test.php [http://localhost:3001]

Exit code 0 = semua lulus. Folder **5b** di koleksi Postman menguji alur yang sama lewat Collection Runner.

## Postman
Impor `postman/KaryaKarsa_API.postman_collection.json` dan `postman/KaryaKarsa_Lokal.postman_environment.json`,
pilih environment **KaryaKarsa Lokal**, lalu jalankan koleksi dengan Collection Runner (berurutan).
Folder 1 mengisi `admin_token` dan `user_token` otomatis.

## Android
- Emulator memakai `http://10.0.2.2:3001` (bawaan). HP asli: isi `api.url=http://<IP-komputer>:3001`
  di `local.properties` lalu build ulang.
- Android 17+ butuh izin **Jaringan lokal** (`ACCESS_LOCAL_NETWORK`); aplikasi memintanya di halaman masuk.
- Windows Firewall: bila HP asli tidak bisa terhubung, izinkan inbound TCP 3001 untuk `httpd.exe`
  (profil Wi-Fi yang dipakai).

## Tabel
`users` (akun pembaca), `admins` (akun admin, terpisah dari pembaca), `auth_tokens` (sesi pembaca, hanya hash token),
`admin_tokens` (sesi admin), `login_logs` (setiap percobaan masuk, berhasil/gagal),
`works` (karya; `rating` = tampilan, `base_rating` = dasar dari admin), `chapters` (bab), `reviews` (ulasan),
`comments` (komentar bab), `password_resets` (kode pemulihan, hash), `user_state` (data pembaca, JSON).
`install.php` aman diulang di database lama: tabel baru dibuat, kolom `works.base_rating` ditambahkan, dan admin lama
(dulu di `users` dengan kolom `role`) dipindah ke `admins` beserta sesinya lalu kolom `users.role` dihapus. Backup dulu dengan
`mysqldump -uroot karyakarsa > backup.sql` sebelum menjalankannya pada database yang berisi data penting. Data awal katalog dibaca dari `database/seed_catalog.json` oleh `install.php`.

## Cara kerja di aplikasi
Server adalah sumber kebenaran. Room di HP hanya **cache**: katalog disalin dari `/api/catalog` saat beranda,
dasbor admin, atau "Karya Saya" dibuka, dan semua tambah/ubah/hapus karya & bab dikirim ke API lebih dulu.
Tanpa koneksi, aplikasi tetap menampilkan cache terakhir, tetapi tidak bisa menyunting. Koleksi, progres baca, bab
terbuka, saldo Kakoin, dan riwayat transaksi disimpan di HP dan disalin ke server lewat `/api/me/state`.

## Sebelum rilis ke Play Store (belum dikerjakan)
- Deploy backend ke hosting publik dengan **HTTPS**, isi `api.url` dengan alamat itu, lalu hapus
  `usesCleartextTraffic` dan izin `ACCESS_LOCAL_NETWORK` dari manifest.
- Ganti kredensial database (`KK_DB_*`) dan hapus/ganti akun contoh (`admin123` dst.). Halaman masuk aplikasi sudah tidak menampilkan kartu "Akun contoh".
- Isi bab premium saat ini dikirim ke semua pengguna (paywall Kakoin hanya simulasi di aplikasi).
- Set `demo_reset_code` ke `false` di `src/config.php` dan sambungkan `forgot-password` ke layanan email sungguhan
  (sekarang kode hanya ditulis ke `storage/outbox.log`).
- Batasi laju percobaan **login** (belum ada; pembatasan hanya ada untuk kode pemulihan sandi dan jeda komentar),
  siapkan backup database, kebijakan privasi + formulir Data Safety, dan fitur lapor/moderasi karya unggahan
  (admin sudah bisa menghapus ulasan & komentar, tetapi pembaca belum bisa melaporkannya).
