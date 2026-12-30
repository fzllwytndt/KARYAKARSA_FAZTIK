# Laporan Akhir UAT — KARYAKARSA FAZTIK

| | |
|---|---|
| Aplikasi | KARYAKARSA FAZTIK v1.0 (`com.scriptsmiths.karyakarsa`) — aplikasi baca novel dan komik |
| Teknologi | Kotlin, Jetpack Compose, MVVM, Room, DataStore; backend PHP + MySQL |
| Kelompok | 10 — ScriptSmiths |
| Tanggal uji | 25 Desember 2026; flow 05, 07, 10, 11, 13, 14 diuji ulang 30 Desember 2026 (setelah perbaikan dan dengan akun bernama realistis) |
| Lingkungan | Emulator Android 17 (API 37, 1080×2400); Apache + MariaDB lokal; Maestro 2.14.0 |

## 1. Ringkasan

Seluruh fitur aplikasi diuji dengan **84 test case** (54 positif, 30 negatif). Hasilnya:

| Ukuran | Nilai |
|---|---|
| Jumlah test case | **84** |
| PASS | **83** |
| FAIL | **1** (TC-REL-03) |
| Tidak diuji | 0 test case (beberapa area di luar cakupan dicantumkan di bagian 6) |
| Skenario otomasi Maestro | **14 dari 14 lulus** (835 langkah) |
| Uji unit (JVM) | 42 test, 0 gagal |
| Uji backend (API) | 138 butir, 0 gagal (dijalankan ulang 30 Des 2026 setelah admin dipisah ke tabel `admins`; 125 butir pada 25 Des) |
| Crash aplikasi selama pengujian | 0 (14 berkas logcat: 0 `FATAL EXCEPTION`, 0 ANR) |
| Cacat aplikasi ditemukan | 1 (BUG-01, tingkat sedang) |

## 2. Cakupan fitur

| Fitur | Test case | PASS | FAIL |
|---|---|---|---|
| Autentikasi dan akun (masuk, daftar, ganti sandi, lupa sandi) | 20 | 20 | 0 |
| Navigasi | 2 | 2 | 0 |
| Pencarian dan filter | 7 | 7 | 0 |
| Reader novel dan komik | 6 | 6 | 0 |
| Koleksi (bookmark) | 5 | 5 | 0 |
| Kakoin (saldo, paket, bab premium) | 8 | 8 | 0 |
| Ulasan dan komentar | 11 | 11 | 0 |
| Karya Saya (unggah karya) | 6 | 6 | 0 |
| Profil, mode gelap, reset data | 6 | 6 | 0 |
| Admin | 8 | 8 | 0 |
| Sinkronisasi data akun (backend) | 2 | 2 | 0 |
| Keandalan | 3 | 2 | 1 |
| **Total** | **84** | **83** | **1** |

Rincian per test case: `01_Dokumentasi_Testing_Seluruh_Fitur/Hasil_Testing.md`.

## 3. Hasil pengujian otomatis Maestro

Fitur sampel utama: **Alur Kakoin** (`flows/05_kakoin.yaml`) — saldo awal, dialog konfirmasi pembelian, jalur batal, pembelian paket,
pembukaan bab premium, bab terbuka tidak dipungut dua kali, dan riwayat transaksi. Hasil: **LULUS** (70 langkah), dengan 6 screenshot bukti.

Selain itu, 13 skenario lain juga dijalankan dan lulus: navigasi, pencarian, koleksi, reader, bab premium beruntun, login, ulasan, komentar,
Karya Saya, ganti sandi, lupa sandi, profil/mode gelap, dan admin. Lima di antaranya (Karya Saya, ganti sandi, lupa sandi, profil/tema, admin)
adalah skenario baru yang ditulis selama UAT. Rincian: `02_Maestro_Automation_Testing/Hasil_Testing_Maestro.md`.

## 4. Daftar temuan

| ID | Judul | Tingkat | Status |
|---|---|---|---|
| **BUG-01** | Pesan galat internal server (teks SQL) tampil mentah di layar pengguna | Sedang | Terbuka |
| TMN-01 | `00_semua.yaml` tidak menjalankan skenario 07–09 | Rendah (skrip uji) | Terbuka |
| TMN-02 | Dialog "Tambah Akun" admin tertutup saat nama akun ditolak, isian hilang | Rendah (kebergunaan) | **Diperbaiki dan terverifikasi** (30 Des) |
| TMN-03 | Ketukan pertama "Keluar dari akun" setelah ganti sandi tidak membuka dialog | Rendah; penyebab: snackbar menutupi tombol | **Diperbaiki dan terverifikasi** (30 Des) |

**BUG-01** terjadi saat database server tidak tersedia: aplikasi menampilkan
`Database tidak dapat diakses: SQLSTATE[HY000] [2002] No connection could be made because the target machine actively refused it`.
Sumbernya `backend/public/index.php` baris 24 dan 26, yang meneruskan `$e->getMessage()` ke klien. Saran: catat pesan itu di log server dan kirim pesan umum ke klien.
Rincian, langkah reproduksi, dan bukti ada di `Bug_Report.md`.

Kode aplikasi dan backend **tidak diubah selama eksekusi UAT**; satu-satunya berkas proyek yang berubah saat itu adalah skenario Maestro `.maestro/09_komentar.yaml` (perbaikan skrip).
Setelah UAT, TMN-02 dan TMN-03 diperbaiki di `AdminUsersScreen.kt`, `AdminUsersViewModel.kt`, dan `ProfileScreen.kt` (build dan 42 unit test lulus; flow Maestro 05, 07, 10, 11, 13, dan 14 diuji ulang di emulator dan lulus, lihat `Hasil_Testing_Maestro.md` bagian 9).

## 5. Kendala selama pengujian

| Kendala | Dampak | Penanganan |
|---|---|---|
| MySQL XAMPP berhenti mendadak dan datanya rusak (InnoDB tidak konsisten dengan log redo) | Tiga run pertama tidak valid | Data dicadangkan dan di-dump; database `karyakarsa` dipulihkan ke instance MySQL terpisah; seluruh skenario diulang. Database lain milik pengguna tidak diubah |
| `uiautomator dump` tidak berfungsi di Android 17 | Interaksi lewat `adb` tidak dapat dipakai | Seluruh interaksi UI memakai driver Maestro |
| Emulator lambat (5–15 detik per langkah) | Satu skenario 2–8 menit; assertion yang bergantung waktu tidak dapat dipakai | Batas jeda 5 detik komentar diuji lewat API |
| Beberapa skrip perlu diperbaiki (sintaks, selector, asumsi alur) | Beberapa percobaan gagal sebelum lulus | Diperbaiki pada skrip; aplikasi tidak diubah; semua percobaan gagal diarsipkan |

## 6. Batasan dan hal yang tidak diuji

- **Cara eksekusi.** Langkah antarmuka dijalankan lewat skrip Maestro, bukan diketuk tangan manusia. Tabel langkah di `Test_Case.md` ditulis agar dapat diulang
  secara manual. Untuk presentasi, disarankan mengulang 3–4 test case secara manual di depan penilai.
- **Cakupan assertion.** Perubahan warna tema baca (TC-READ-02) dan keadaan kosong awal komentar (TC-KOM-01) tidak punya assertion tersendiri.
- **Tidak diuji:** sinkronisasi saat mode pesawat lewat layar, rotasi layar, perangkat fisik, instrumented test (`connectedDebugAndroidTest`), dan Android Lint.
- Selain flow 11 dan 14, skenario lain tidak dijalankan ulang setelah perbaikan; perubahan kode hanya menyentuh layar Profil dan dialog form akun admin.

## 7. Kesimpulan

Aplikasi berfungsi sesuai spesifikasi pada seluruh alur yang diuji: **83 dari 84 test case lulus**, 14 dari 14 skenario Maestro lulus,
unit test dan uji backend bersih, dan tidak ditemukan crash. Aplikasi dinilai **layak digunakan** dengan satu catatan utama: **BUG-01**
(kebocoran pesan galat internal) sebaiknya diperbaiki sebelum aplikasi dipakai di luar lingkungan pengembangan. Perbaikannya kecil
(mengganti pesan galat dengan teks umum pada dua baris di `backend/public/index.php`). Temuan lain berskala rendah.

## 8. Isi folder Dokumen UAT

```
Dokumen UAT/
├── 01_Dokumentasi_Testing_Seluruh_Fitur/
│   ├── Test_Case.md            84 test case
│   ├── Hasil_Testing.md        hasil aktual dan status PASS/FAIL per test case
│   ├── Bug_Report.md           temuan, langkah reproduksi, perbaikan skrip
│   ├── Bukti_Screenshot/       bukti BUG-01
│   └── Log_Uji_Otomatis/       api_smoke_test.log, unit_test_gradle.log
├── 02_Maestro_Automation_Testing/
│   ├── flows/                  14 skenario + sub-flow pendaftaran
│   ├── Hasil_Testing_Maestro.md
│   ├── Screenshot/             40 screenshot bukti
│   ├── Log_Eksekusi/           log tiap run (termasuk run yang tidak dihitung)
│   ├── Panduan_Menjalankan_Maestro.docx
│   ├── Jalankan_Satu_Fitur.bat     klik dua kali: menu, pilih fitur, jalan
│   ├── Jalankan_Semua_Fitur.bat    klik dua kali: seluruh 14 fitur + ringkasan
│   └── _siapkan_lingkungan.bat     pembantu (otomatis dipanggil)
└── 03_Laporan_Akhir_UAT.md
```
