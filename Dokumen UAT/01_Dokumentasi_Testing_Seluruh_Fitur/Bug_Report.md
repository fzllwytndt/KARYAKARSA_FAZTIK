# Bug Report UAT — KARYAKARSA FAZTIK

Tanggal uji : 25 Desember 2026
Lingkungan  : emulator Android 17 (API 37), backend PHP + MariaDB lokal
Sumber temuan: eksekusi skenario Maestro, uji backend `api_smoke_test.php`, dan telaah kode untuk menelusuri penyebab.

Kode aplikasi **tidak diubah** selama UAT ini. Seluruh temuan di bawah berstatus **Terbuka** (dicatat, belum diperbaiki).

## Ringkasan

| ID | Judul | Jenis | Tingkat | Status |
|---|---|---|---|---|
| BUG-01 | Pesan galat internal server (SQL) tampil mentah di layar pengguna | Cacat aplikasi (backend) | Sedang | Terbuka |
| TMN-01 | `00_semua.yaml` tidak menjalankan skenario 07–09 | Cacat skrip uji | Rendah | Terbuka |
| TMN-02 | Dialog "Tambah Akun" admin tertutup saat nama akun ditolak, isian hilang | Saran kebergunaan | Rendah | **Diperbaiki dan terverifikasi** (Maestro 14, 30 Des 2026) |
| TMN-03 | Ketukan pertama pada "Keluar dari akun" setelah ganti sandi tidak membuka dialog | Cacat aplikasi (penyebab ditemukan) | Rendah | **Diperbaiki dan terverifikasi** (Maestro 11, 30 Des 2026) |

Temuan lain yang **bukan cacat aplikasi** (kendala lingkungan dan perbaikan skrip uji) ada di bagian 3 dan 4.

---

## 1. Cacat aplikasi

### BUG-01 — Pesan galat internal server (SQL) tampil mentah di layar pengguna

| | |
|---|---|
| Tingkat | Sedang (pembocoran informasi internal) |
| Modul | Backend (`backend/public/index.php`) → tampil di layar Daftar/Masuk aplikasi |
| Test case terkait | TC-REL-03 (**FAIL**) di `Hasil_Testing.md` |
| Ditemukan lewat | Flow Maestro `02_pencarian` (tahap pendaftaran akun uji) saat MySQL berhenti |
| Bukti | `Bukti_Screenshot/BUG-01_galat_sql_bocor_di_layar_daftar.png` |

**Deskripsi.** Ketika database tidak dapat dijangkau, server meneruskan teks *exception* PDO apa adanya ke aplikasi, dan aplikasi
menampilkannya kepada pengguna. Teks itu memuat kode SQLSTATE dan alasan koneksi ditolak. Pengguna biasa tidak perlu dan tidak
seharusnya melihat detail internal ini; bagi penyerang, informasi itu menggambarkan teknologi dan kondisi server.

**Langkah reproduksi**
1. Hentikan MySQL (backend tetap menyala).
2. Buka aplikasi → "Daftar akun pembaca" → isi nama tampilan, nama akun, kata sandi.
3. Tekan "Daftar & Masuk".

**Hasil yang diharapkan.** Pesan umum yang ramah, misalnya "Server sedang bermasalah, coba lagi nanti".
**Hasil aktual.** Kotak galat merah berisi: `Database tidak dapat diakses: SQLSTATE[HY000] [2002] No connection could be made because the target machine actively refused it`.

**Penelusuran penyebab.**
- `backend/public/index.php:24` → `fail(500, 'DB_ERROR', 'Database tidak dapat diakses: ' . $e->getMessage());`
- `backend/public/index.php:26` → `fail(500, 'SERVER_ERROR', $e->getMessage());` (jalur yang sama untuk galat tak terduga lain)

**Saran perbaikan.** Catat `$e->getMessage()` ke berkas log server, dan kirim ke klien hanya pesan generik beserta kode galat (`DB_ERROR`, `SERVER_ERROR`).

---

## 2. Cacat skrip dan saran

### TMN-01 — `00_semua.yaml` tidak menjalankan skenario 07–09
Berkas `.maestro/00_semua.yaml` dan salinannya hanya memanggil `01_navigasi` sampai `06_premium_beruntun`, padahal komentarnya menyebut
"seluruh skenario" dan `docs/TESTING.md` mendaftarkan skenario 07 (login), 08 (ulasan), dan 09 (komentar). Menjalankan
`maestro test 00_semua.yaml` karenanya melewatkan tiga skenario. **Saran:** tambahkan tiga baris `runFlow` untuk 07–09.

### TMN-02 — Dialog "Tambah Akun" admin tertutup saat nama akun ditolak
Saat admin menambah akun dengan nama akun yang sudah dipakai, server menolak dengan benar dan pesan
"Nama akun … sudah dipakai" tampil sebagai Snackbar (test TC-ADM-03 **PASS**). Namun dialog ikut tertutup, sehingga admin harus
mengetik ulang seluruh isian. **Saran:** biarkan dialog terbuka dan tampilkan pesan di dalam dialog.

**Perbaikan (setelah UAT):** `AdminUsersViewModel.tambahAkun/ubahAkun` kini mengembalikan hasilnya, dan `DialogFormAkun` (`AdminUsersScreen.kt`) menutup diri hanya bila berhasil. Bila ditolak, pesan tampil di dalam dialog (berwarna galat) dan isian tetap ada; tombol Simpan dan Batal dinonaktifkan selama diproses. Pesan penolakan dari `AuthRepository` tidak berubah.

### TMN-03 — Ketukan pertama pada "Keluar dari akun" setelah ganti sandi tidak membuka dialog
Pada skenario Maestro `11_ganti_sandi`, setelah dialog "Ganti kata sandi" ditutup lewat tombol Simpan, ketukan **pertama**
pada tombol "Keluar dari akun" di halaman Profil tidak memunculkan dialog "Keluar dari akun ini?". Ketukan **kedua** berhasil.
Kejadian ini muncul pada 3 dari 3 run (dua run gagal pada satu ketukan; run ketiga lulus setelah skrip mengetuk ulang sekali).
Pada skenario `07_login`, tombol yang sama langsung merespons pada ketukan pertama (tanpa ganti sandi sebelumnya).

**Penyebab (ditemukan setelah UAT):** screenshot `11-04_sandi_diganti.png` memperlihatkan snackbar "Kata sandi diganti. Perangkat lain perlu masuk ulang." tepat menutupi tombol "Keluar dari akun" di dasar halaman Profil. Ketukan pertama mengenai snackbar, bukan tombolnya, sehingga ini cacat aplikasi (manusia pun akan mengalaminya), bukan keterbatasan Maestro.

**Perbaikan:** pada `ProfileScreen.kt`, `SnackbarHost` dipindah dari dasar ke bagian atas layar sehingga tidak menutupi tombol mana pun di dasar halaman.

**Status verifikasi (30 Des 2026):** kode terkompilasi, 42 unit test lulus, 0 gagal. APK dibangun ulang, dipasang, lalu flow 11 dan 14 dijalankan ulang di emulator dan **lulus**. Flow 11 lulus tanpa retry ketukan (satu ketukan membuka dialog); flow 14 menunjukkan dialog tetap terbuka dengan pesan di dalamnya (`14-05_nama_akun_duplikat.png`) dan dengan langkah `Batal` ditambahkan. Detail run dan percobaan yang tidak dihitung: `Hasil_Testing_Maestro.md` bagian 9.

---

## 3. Kendala lingkungan (bukan cacat aplikasi)

| ID | Kejadian | Dampak | Penanganan |
|---|---|---|---|
| ENV-01 | MySQL XAMPP berhenti mendadak sekitar pukul 21:55. Log: `InnoDB: Trying to read page number 5497 in space 0 … outside the tablespace bounds` — berkas `ibdata1` tidak konsisten dengan log redo, sehingga MySQL crash setiap dinyalakan | Run Maestro 02, 03, 04 yang berjalan saat itu tidak valid | Folder data dicadangkan; seluruh database di-dump; database `karyakarsa` dipulihkan ke instance MySQL terpisah di port 3306; seluruh skenario diulang. Log run tidak valid disimpan di `Log_Eksekusi/_percobaan_tidak_valid_mysql_mati/` |
| ENV-02 | Android 17 menampilkan dialog izin "find, connect to, and determine the relative position of nearby devices" saat aplikasi pertama kali menghubungi server | Dialog menutupi layar masuk pada peluncuran pertama | Skenario Maestro menekan "Allow" secara otomatis |
| ENV-03 | `uiautomator dump` bawaan Android gagal terhubung di emulator API 37 (`UiAutomationConnection.connect`) | Pembacaan hierarki UI lewat `adb` tidak dapat dipakai | Seluruh interaksi UI memakai driver Maestro |

## 4. Cacat skrip uji yang ditemukan dan diperbaiki selama UAT

Semuanya cacat pada **skrip Maestro**, bukan pada aplikasi. Fungsi aplikasi tidak diubah.

| Flow | Gejala | Penyebab | Perbaikan |
|---|---|---|---|
| 09 | Gagal *parsing* di baris 31 | `\(` di dalam string YAML berkutip ganda adalah *escape* yang tidak valid | Pakai kutip tunggal |
| 09 | Tombol "Komentar bab ini" tidak ditemukan | Tombol bertuliskan "Komentar bab ini (2)" bila sudah ada komentar; selector cocok persis | Selector `"Komentar bab ini.*"` |
| 09 | Langkah ketuk "Hapus" gagal | Hapus komentar tidak memakai dialog konfirmasi | Langkah dihapus |
| 09 | Assertion "Terlalu cepat" tidak pernah terpenuhi | Satu langkah Maestro di emulator ini 5–15 detik, lebih lama dari jeda 5 detik di server | Batas jeda dipindah ke uji API (`api_smoke_test.php`, 429 `TOO_FAST`) |
| 10 | Tombol "Unggah Karya Pertama" tidak terbaca | Tombol tanpa label semantik yang stabil | Pakai label "Unggah karya baru" |
| 10 | Menunggu daftar Karya Saya setelah unggah | Setelah unggah aplikasi membuka layar kelola bab | Menunggu "Belum ada bab", lalu kembali ke daftar |
| 14 | Mengetuk "Batal" setelah akun duplikat | Dialog sudah tertutup sendiri (lihat TMN-02) | Ganti dengan assertion pesan penolakan |
| 10–14 | `takeScreenshot` ditolak | Maestro 2.14 melarang path di luar folder keluaran run | Pakai nama berkas polos |
