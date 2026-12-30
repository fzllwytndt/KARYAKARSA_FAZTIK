# KARYAKARSA FAZTIK (KaryaKarsa Clone)

Aplikasi Android untuk membaca novel dan komik, replika pembelajaran dari **KaryaKarsa: Read Write Stories**.
Dibangun dengan Kotlin + Jetpack Compose + MVVM, dengan backend **PHP + MySQL**, dan dijadikan objek
pengujian aplikasi mobile (manual, unit, backend, dan otomatis dengan **Maestro**).

> **Kelompok 10 — ScriptSmiths**: Rico Adicahyo Nirwikoro · Muhammad Syarif · Faizal Wiyatnodito
> Mata kuliah Pengujian Aplikasi Mobile (Pak Triyono) · Nama paket `com.scriptsmiths.karyakarsa`

Repositori ini dikerjakan **bertahap**. Tiap tahap punya **branch sendiri** supaya terlihat apa yang dikerjakan sejak awal
sampai sekarang; hasil akhirnya digabung ke `main`. Cabang bisa dibuka lewat menu *Branch* di GitHub, dan tiap commit di
cabangnya menjelaskan isi tahapnya.

| Branch | Tanggal | Yang dikerjakan | Status |
|---|---|---|---|
| `main` | — | Gabungan seluruh tahap + dokumentasi ini | — |
| `tahap-1-aplikasi-dasar` | 20 Nov 2026 | Aplikasi Compose: katalog 14 karya, reader novel/komik, pencarian, koleksi, Kakoin, skenario Maestro 01–06 | Selesai |
| `tahap-2-backend-dan-fitur-akun` | 25 Des 2026 | Backend PHP + MySQL, login/daftar, ulasan, komentar, Karya Saya, dasbor admin, sinkronisasi, mode gelap | Selesai |
| `tahap-3-unit-test-dan-prd` | 25 Des 2026 | Unit test (JVM), instrumented test DAO, pembaruan PRD | Selesai |
| `tahap-4-login-tanpa-pilihan-peran` | 25 Des 2026 | Peran mengikuti akun, tanpa pilihan peran di halaman masuk; skenario Maestro 07–09 | Selesai |
| `tahap-5-perbaikan-flow-maestro` | 25 Des 2026 | Perbaikan skenario Maestro, daftar hasil pencarian, layout masuk, status pengujian dicatat apa adanya | Selesai |
| `tahap-6-perbaikan-temuan-uat` | 30 Des 2026 | Perbaikan dua temuan UAT: dialog Tambah Akun (TMN-02) dan snackbar yang menutupi tombol (TMN-03) | Selesai, terverifikasi Maestro |
| `tahap-7-pisah-admin-dan-user` | 30 Des 2026 | Data admin dipisah dari user di MySQL, 12 akun user realistis, uji backend 138 butir | Selesai, terverifikasi Maestro (07 dan 14) |
| `tahap-8-uat-maestro-dan-laporan-excel` | 30 Des 2026 | Dokumen UAT: 84 test case, 14 skenario Maestro, laporan Excel 5 fitur, bukti screenshot | Selesai |
| `tahap-9-dokumentasi-readme-dan-screenshot` | 30 Des 2026 | README ini, folder `screenshot/` | Selesai |
| `tahap-10-akun-realistis-dan-verifikasi` | 30 Des 2026 | Akun pengujian bernama seperti orang sungguhan, 32 akun `uji…` dibersihkan, flow 05, 07, 10, 11, 13, 14 diulang dan lulus | Selesai, terverifikasi Maestro |
| `tahap-11-verifikasi-lima-fitur-dan-excel-final` | 30 Des 2026 | Flow 11, 13, 14 diulang dan lulus; Excel UAT dan screenshot dibuat ulang dari run dengan nama realistis | Selesai |
| `tahap-12-hapus-akun-contoh` | 30 Des 2026 | Kartu "Akun contoh (data simulasi)" dihapus dari halaman masuk | Selesai |

> Semua tahap dibuat dari riwayat commit yang sama (tanpa menulis ulang riwayat), jadi `main` memuat semuanya.

---

# Riwayat Pengerjaan per Tahap

## Tahap 12 — branch `tahap-12-hapus-akun-contoh`
Kartu **"Akun contoh (data simulasi)"** yang menampilkan nama akun dan kata sandi contoh dihapus dari halaman masuk (kode Compose, layout XML, teks, dan fungsi pengisi otomatis).
Akun contoh tetap ada di database untuk pengujian dan daftarnya hanya di [`backend/README.md`](backend/README.md). Build berhasil dan 42 unit test lulus.

| Halaman masuk sekarang |
|:-:|
| <img src="screenshot/22_masuk_tanpa_akun_contoh.png" width="220"> |

## Tahap 11 — branch `tahap-11-verifikasi-lima-fitur-dan-excel-final`
Flow 11 (Ganti Sandi), 13 (Profil & Tema), dan 14 (Admin) dijalankan ulang dengan akun bernama realistis dan **lulus** (86, 58, dan 69 langkah). Flow dijalankan satu per satu
karena dua batch sebelumnya dihentikan sistem akibat memori komputer habis. Seluruh screenshot di `Dokumen UAT/.../Screenshot/` dan laporan
[`UAT_KaryaKarsa_Maestro.xlsx`](Dokumen%20UAT/UAT_KaryaKarsa_Maestro.xlsx) dibuat ulang dari run ini. Lembar *Pengujian Manual* di Excel tetap dikosongkan untuk diisi penguji.

## Tahap 10 — branch `tahap-10-akun-realistis-dan-verifikasi`

### Deskripsi
Akun yang dibuat saat pengujian kini terlihat seperti orang sungguhan mendaftar, bukan `uji123` dengan nama "Penguji".

### Yang dikerjakan
* `_pilih_nama.js` memilih satu dari 12 nama lengkap yang wajar dan membuat nama akun `nama.belakang` + tiga angka (mis. `maya.sari418`).
* Judul dan isi karya (flow 10), nama yang diubah (flow 13), dan akun buatan admin (flow 14) juga memakai data bernada nyata.
* 32 akun `uji…`/`uatadm…` lama dihapus dari database (setelah backup); tersisa 15 akun bawaan bernama realistis dan akun dari run baru.
* Run ulang setelah perubahan: **05 (Kakoin), 07 (login, termasuk admin), 10 (Karya Saya), 11 (Ganti Sandi), 13 (Profil & Tema), 14 (Admin) lulus**.
* Screenshot bukti dan laporan Excel dibuat ulang dari run ini.

### Tangkapan Layar
| Dasbor admin: hanya nama wajar, 1 admin terpisah |
|:-:|
| <img src="screenshot/uat-14-04_akun_ditambahkan_nama_realistis.png" width="220"> |

## Tahap 9 — branch `tahap-9-dokumentasi-readme-dan-screenshot`
Merapikan dokumentasi GitHub: tabel cabang, ringkasan tiap tahap, dan tangkapan layar di folder [`screenshot/`](screenshot).
Folder `docs/screenshots` dipindah ke `screenshot/` dan rujukan di `docs/MVP.md` disesuaikan.

## Tahap 8 — branch `tahap-8-uat-maestro-dan-laporan-excel`

### Deskripsi
Pengujian penerimaan pengguna (UAT) seluruh fitur. Semua berkas ada di folder [`Dokumen UAT/`](Dokumen%20UAT).

| Hal | Hasil |
|---|---|
| Test case | 84 (54 positif, 30 negatif): 83 PASS, 1 FAIL (TC-REL-03) |
| Skenario Maestro | 14 dari 14 lulus |
| Uji unit (JVM) | 42 test, 0 gagal |
| Uji backend (API) | 138 butir, 0 gagal |
| Crash selama pengujian | 0 |
| Cacat aplikasi ditemukan | 1 (BUG-01: pesan galat SQL tampil di layar saat database mati) |

### Isi folder
| Berkas | Isi |
|---|---|
| [`UAT_KaryaKarsa_Maestro.xlsx`](Dokumen%20UAT/UAT_KaryaKarsa_Maestro.xlsx) | Laporan Excel 5 fitur (Kakoin, Karya Saya, Ganti Sandi, Profil & Tema, Admin), 30 test case dengan screenshot, rekap otomatis, lembar pengujian manual |
| [`01_Dokumentasi_Testing_Seluruh_Fitur/`](Dokumen%20UAT/01_Dokumentasi_Testing_Seluruh_Fitur) | `Test_Case.md`, `Hasil_Testing.md`, `Bug_Report.md`, log uji otomatis |
| [`02_Maestro_Automation_Testing/`](Dokumen%20UAT/02_Maestro_Automation_Testing) | 14 skenario (`flows/`), hasil, log tiap run, 40 screenshot, panduan dan skrip `.bat` |
| [`03_Laporan_Akhir_UAT.md`](Dokumen%20UAT/03_Laporan_Akhir_UAT.md) | Ringkasan, temuan, kendala, dan kesimpulan |

Keluaran mentah Maestro (folder `hasil/` dan `device-logcat.txt`, ±260 MB) **tidak** ikut Git; yang resmi ada di `Log_Eksekusi/` dan `Screenshot/`.

### Catatan kejujuran
* Langkah antarmuka dijalankan oleh skrip Maestro di emulator, **bukan diketuk tangan**. Lembar *Pengujian Manual* di Excel sengaja dikosongkan untuk diisi penguji.
* Satu percobaan flow 14 berhenti mendadak karena gangguan Maestro, dan dua run (flow 07 dan 14 setelah admin dipisah) gagal karena emulator dipakai aplikasi lain. Semuanya dicatat sebagai **tidak valid** dan tidak dihitung.

### Tangkapan Layar
| Dialog konfirmasi pembelian (Kakoin) | Saldo setelah beli paket | Karya terunggah (Karya Saya) | Mode gelap | Dasbor admin |
|:-:|:-:|:-:|:-:|:-:|
| <img src="screenshot/uat-05-02_dialog_konfirmasi_pembelian.png" width="170"> | <img src="screenshot/uat-05-03_saldo_setelah_beli_paket.png" width="170"> | <img src="screenshot/uat-10-04_karya_terunggah.png" width="170"> | <img src="screenshot/uat-13-02_mode_gelap.png" width="170"> | <img src="screenshot/uat-14-01_dasbor_admin.png" width="170"> |

## Tahap 7 — branch `tahap-7-pisah-admin-dan-user`

### Deskripsi
Akun **admin disimpan di tabel `admins`**, terpisah dari pembaca di tabel `users`. Bentuk respons API tidak berubah, jadi aplikasi Android tidak perlu diubah.

### Yang dikerjakan
* Tabel baru `admins` dan `admin_tokens`; kolom `users.role` dihapus.
* `install.php` memigrasi data lama (admin dipindah beserta sesinya) dan aman diulang.
* Nama akun tetap unik lintas kedua tabel. Admin tidak punya ulasan, komentar, koleksi, saldo, atau karya pribadi (403 `ADMIN_NOT_ALLOWED`), dan peran akun tidak dapat diubah (409 `ROLE_LOCKED`).
* 12 akun user baru bernama realistis (mis. `budi.santoso`, `siti.nurhaliza`) untuk uji masuk, termasuk satu akun nonaktif (`yoga.firmansyah`). Daftar sandi ada di [`backend/README.md`](backend/README.md).
* Backup database dibuat sebelum migrasi.

### Hasil di MySQL
```
admins                                          users (cuplikan)
id        username  display_name                id        username          display_name        is_active
u-admin   admin     Admin KaryaKarsa            u-budi    budi.santoso      Budi Santoso        1
                                                u-siti    siti.nurhaliza    Siti Nurhaliza      1
                                                u-andi    andi.pratama      Andi Pratama        1
                                                u-yoga    yoga.firmansyah   Yoga Firmansyah     0
```

### Pengujian
* `api_smoke_test.php`: **138 LULUS, 0 GAGAL** (125 lama + 13 butir pemisahan admin).
* Login lewat API: pembaca baru berhasil, akun nonaktif ditolak ("Akun dinonaktifkan oleh admin"), admin berhasil dengan peran ADMIN.
* **Verifikasi lewat aplikasi:** flow Maestro 07 (login pembaca dan admin) dan 14 (admin) dijalankan ulang setelah perubahan ini dan **lulus**.

## Tahap 6 — branch `tahap-6-perbaikan-temuan-uat`

### Deskripsi
Dua temuan kecil dari UAT diperbaiki dan **dibuktikan dengan run ulang Maestro** (flow 11 dan 14 lulus).

| Temuan | Penyebab | Perbaikan |
|---|---|---|
| **TMN-03** Ketukan pertama "Keluar dari akun" setelah ganti sandi tidak merespons | Snackbar "Kata sandi diganti…" menutupi tombol di dasar halaman, sehingga ketukan mengenai snackbar | Snackbar Profil dipindah ke atas layar (`ProfileScreen.kt`) |
| **TMN-02** Dialog Tambah Akun tertutup saat nama akun ditolak, isian hilang | Dialog ditutup tanpa menunggu hasil dari server | Dialog tetap terbuka dan menampilkan pesan di dalamnya (`AdminUsersScreen.kt`, `AdminUsersViewModel.kt`) |

### Tangkapan Layar (sebelum dan sesudah)
| TMN-03 sebelum | TMN-03 sesudah | TMN-02 sebelum | TMN-02 sesudah |
|:-:|:-:|:-:|:-:|
| <img src="screenshot/uat-11-04_SEBELUM_snackbar_menutupi_tombol.png" width="200"> | <img src="screenshot/uat-11-04_SESUDAH_snackbar_di_atas.png" width="200"> | <img src="screenshot/uat-14-05_SEBELUM_dialog_tertutup.png" width="200"> | <img src="screenshot/uat-14-05_SESUDAH_dialog_tetap_terbuka.png" width="200"> |
| Snackbar menutupi "Keluar dari akun" | Snackbar di atas, tombol bebas | Dialog tertutup, pesan hanya snackbar | Dialog terbuka, pesan di dalamnya |

## Tahap 5 — branch `tahap-5-perbaikan-flow-maestro`
Skenario Maestro diperbaiki (selector, jeda tunggu), tampilan daftar hasil pencarian diperbaiki (`SearchScreen.kt`), layout XML halaman masuk ditambahkan,
dan status pengujian dicatat **apa adanya** (saat itu 06 perlu diulang, 08 dan 09 belum dijalankan).

## Tahap 4 — branch `tahap-4-login-tanpa-pilihan-peran`

### Deskripsi
Halaman masuk tidak lagi meminta memilih peran: **peran mengikuti akun**. Admin otomatis ke dasbor admin, pembaca ke beranda.
Backend menjadikan `role` opsional agar klien lama tetap berjalan. Skenario Maestro 07 (login), 08 (ulasan), dan 09 (komentar) ditulis.

### Tangkapan Layar
| Masuk | Daftar | Dasbor admin |
|:-:|:-:|:-:|
| <img src="screenshot/17_masuk.png" width="200"> | <img src="screenshot/18_daftar.png" width="200"> | <img src="screenshot/19_admin_dasbor.png" width="200"> |

## Tahap 3 — branch `tahap-3-unit-test-dan-prd`
Unit test JVM (`KakoinRepositoryTest`, `ValidasiAkunTest`, `SeedCatalogTest`), instrumented test Room
(`DaoInstrumentedTest`, 14 test), dan PRD/README diperbarui. Total unit test pada akhir proyek: 42, 0 gagal.

## Tahap 2 — branch `tahap-2-backend-dan-fitur-akun`

### Deskripsi
Aplikasi mulai terhubung ke server: backend **PHP + MySQL** (XAMPP), akun, ulasan, komentar, unggah karya, dasbor admin, sinkronisasi data akun, dan mode gelap.
Cara menjalankan backend ada di [`backend/README.md`](backend/README.md).

### Tangkapan Layar
| Karya Saya | Ulasan dan rating | Dasbor admin |
|:-:|:-:|:-:|
| <img src="screenshot/20_karya_saya.png" width="200"> | <img src="screenshot/21_ulasan.png" width="200"> | <img src="screenshot/19_admin_dasbor.png" width="200"> |

## Tahap 1 — branch `tahap-1-aplikasi-dasar`

### Deskripsi
Aplikasi baca novel dan komik dengan empat fokus fitur: **Reader Mode**, **pencarian lintas genre**, **koleksi karya tersimpan**, dan **alur Kakoin** (simulasi).
Katalog 14 karya (7 novel + 7 komik, 56 bab, 8 genre). Skenario Maestro 01–06 serta dokumen PRD, MVP, dan pengujian ditulis di tahap ini.

### Tangkapan Layar
| Splash | Beranda | Pencarian | Detail karya |
|:-:|:-:|:-:|:-:|
| <img src="screenshot/00_splash.png" width="170"> | <img src="screenshot/01_beranda.png" width="170"> | <img src="screenshot/02_pencarian.png" width="170"> | <img src="screenshot/03_detail_karya.png" width="170"> |

| Reader novel | Reader komik | Kakoin | Koleksi |
|:-:|:-:|:-:|:-:|
| <img src="screenshot/05_reader_novel.png" width="170"> | <img src="screenshot/07_reader_komik.png" width="170"> | <img src="screenshot/10_kakoin.png" width="170"> | <img src="screenshot/14_koleksi.png" width="170"> |

---

# Panduan Teknis

## 1. Deskripsi Aplikasi

KaryaKarsa Clone adalah aplikasi baca novel dan komik dengan backend **PHP + MySQL** (akun,
katalog, ulasan, komentar, dan sinkronisasi data pembaca). Katalog, koleksi, dan progres baca
disalin ke Room di perangkat, sehingga membaca tetap bisa dilakukan saat offline. Aplikasi ini
dibuat sebagai objek pengujian aplikasi mobile, sehingga setiap fitur utamanya benar-benar
berfungsi — bukan tampilan statis. Cara menjalankan backend ada di
[`backend/README.md`](backend/README.md).

Empat fokus fitur sesuai brief:

| Fokus | Wujud di aplikasi |
|---|---|
| **Reader Mode** | Reader novel (teks bergulir, ukuran teks 14–26 sp, tema Terang/Sepia/Gelap, navigasi bab) dan reader komik (panel vertikal) |
| **Pencarian lintas genre** | Cari berdasarkan judul **atau** nama penulis, filter 8 genre, filter kategori Novel/Komik, keadaan "karya tidak ditemukan" |
| **Koleksi karya tersimpan** | Simpan/hapus bookmark, halaman koleksi, data bertahan setelah aplikasi ditutup |
| **Alur Kakoin** | Saldo, paket pembelian (simulasi), dialog konfirmasi, pembukaan bab premium yang memotong saldo, riwayat transaksi |

Katalog berisi **14 karya** (7 novel + 7 komik) dengan **56 bab**, mencakup seluruh
delapan genre: Romance, Fantasy, Action, Comedy, Horror, Mystery, Drama, dan Slice of Life.

> **Catatan hak cipta.** Seluruh judul, naskah novel, naskah komik, nama penulis, warna, ikon,
> dan ilustrasi di dalam aplikasi ini **ditulis dan dibuat sendiri oleh kelompok**. Tidak ada
> teks, gambar, logo, atau aset lain yang diambil dari aplikasi KaryaKarsa. Yang direplikasi
> hanyalah pola antarmuka dan model interaksinya sebagai bahan belajar.
>
> **Catatan transaksi.** Seluruh pembelian Kakoin adalah **simulasi**. Tidak ada pembayaran
> sungguhan, tidak ada integrasi penyedia pembayaran, dan tidak ada data finansial nyata.

---

## 2. Teknologi yang Digunakan

| Kategori | Teknologi | Versi |
|---|---|---|
| Bahasa | Kotlin | 2.2.10 (bawaan AGP) |
| UI | Jetpack Compose + Material 3 | Compose BOM 2026.09.00 |
| Arsitektur | MVVM + Repository + `StateFlow` | — |
| Navigasi | Navigation Compose | 2.10.2 |
| Basis data lokal | Room (+ KSP) | 2.8.5 |
| Preferensi | DataStore Preferences | 1.3.0 |
| Build | Android Gradle Plugin / Gradle | 9.4.1 / 9.6.0 |
| SDK | `compileSdk` 37 · `targetSdk` 37 · `minSdk` 24 | — |
| Pengujian otomatis | Maestro | — |
| Alat bantu | Scrcpy (cermin perangkat), Ruby (opsional) | — |

Komunikasi dengan server memakai `HttpURLConnection` + `org.json` bawaan Android (tanpa
pustaka jaringan tambahan) dan memerlukan izin internet. Aplikasi tidak memuat gambar dari
luar: seluruh cover karya dan panel komik digambar secara prosedural memakai Compose `Canvas`.

---

## 3. Prasyarat

* **Android Studio** (versi yang mendukung AGP 9.4.1) atau Gradle CLI.
* **JDK 17** (sudah tertanam di Android Studio).
* **Android SDK Platform 37** dan **Build Tools 36.0.0** terpasang melalui SDK Manager.
* Emulator Android (API 24+) atau perangkat Android fisik dengan USB debugging aktif.
* **XAMPP** (Apache + MySQL + PHP) untuk menjalankan backend. Aplikasi memerlukan backend untuk
  masuk akun, ulasan, komentar, dan sinkronisasi — langkahnya ada di
  [`backend/README.md`](backend/README.md). Dari emulator, server di komputer dibaca lewat
  `http://10.0.2.2:3001` (bawaan); untuk perangkat fisik isi `api.url=http://<IP-komputer>:3001`
  di `local.properties`.

---

## 4. Cara Instalasi

1. **Salin proyek** ke komputer, lalu buka foldernya:

   ```
   KaryaKarsaClone
   ```

2. **Buka melalui Android Studio** — `File ▸ Open…` lalu pilih folder di atas.
   Android Studio akan menjalankan Gradle sync secara otomatis.

3. **Sesuaikan lokasi SDK.** Berkas `local.properties` di akar proyek harus menunjuk ke
   folder Android SDK pada komputer yang dipakai:

   ```properties
   sdk.dir=C:/Android/sdk
   ```

   Berkas ini bersifat lokal dan tidak perlu dibagikan.

4. **Tunggu unduhan dependensi selesai** (hanya pada build pertama).

---

## 5. Cara Menjalankan Aplikasi

### Lewat Android Studio
1. Pilih perangkat/emulator pada toolbar.
2. Tekan tombol **Run ▸ app** (Shift+F10).

### Lewat baris perintah

```bash
# Membangun APK debug
./gradlew assembleDebug

# Membangun sekaligus memasang ke perangkat/emulator yang terhubung
./gradlew installDebug

# Menjalankan aplikasi
adb shell am start -n com.scriptsmiths.karyakarsa/.MainActivity
```

Berkas APK hasil build berada di:
`app/build/outputs/apk/debug/KARYAKARSA-FAZTIK-debug.apk`

### Menampilkan perangkat fisik di layar komputer (Scrcpy)

```bash
adb devices          # pastikan perangkat terbaca
scrcpy               # menampilkan dan mengontrol layar perangkat
```

---

## 6. Struktur Folder

```
KaryaKarsaClone/
├── app/
│   ├── build.gradle.kts                 Konfigurasi modul aplikasi
│   ├── proguard-rules.pro
│   ├── schemas/                         Skema Room hasil ekspor
│   └── src/main/
│       ├── AndroidManifest.xml
│       ├── java/com/scriptsmiths/karyakarsa/
│       │   ├── KaryaKarsaApp.kt         Application + pengisian data awal
│       │   ├── MainActivity.kt          Satu-satunya Activity
│       │   ├── di/                      AppContainer (injeksi manual)
│       │   ├── data/
│       │   │   ├── model/               WorkType, Genre, ReaderTheme, TransactionType
│       │   │   ├── local/               Entity, DAO, Converters, AppDatabase
│       │   │   ├── prefs/               UserPreferencesRepository (DataStore)
│       │   │   ├── repository/          KaryaRepository, KakoinRepository
│       │   │   └── seed/                Katalog + naskah novel & komik
│       │   ├── navigation/              Rute, item navigasi bawah, NavHost
│       │   └── ui/
│       │       ├── theme/               Warna, tipografi, ukuran
│       │       ├── components/          Cover prosedural, kartu, dialog, panel komik
│       │       ├── AppViewModelProvider.kt
│       │       └── screens/             splash, home, search, category, detail,
│       │                                reader, library, kakoin, profile
│       └── res/
│           ├── layout/                  Rancangan tampilan XML (ConstraintLayout)
│           ├── drawable/                Bentuk latar dan ikon vektor
│           ├── mipmap/                  Ikon peluncur
│           └── values/                  colors, dimens, styles, strings
├── gradle/libs.versions.toml            Katalog versi dependensi
├── backend/                             API PHP + MySQL (database/, src/, public/, tests/, postman/)
├── .maestro/                            Skenario pengujian Maestro 01–09
├── Dokumen UAT/                         Dokumen UAT, skenario Maestro 01–14, hasil, laporan Excel
├── docs/                                MVP.md, TESTING.md, presentasi
├── screenshot/                          Tangkapan layar aplikasi dan bukti UAT
├── PRD.md                               Product Requirements Document
└── README.md
```

---

## 7. Daftar Fitur

### Halaman
1. **Splash Screen** — lambang aplikasi dengan animasi, ±1,6 detik.
2. **Beranda** — sapaan + saldo Kakoin, banner sorotan yang dapat digeser, pintasan genre,
   baris "Lanjut Baca", "Sedang Populer", "Novel Terbaru", "Komik Pilihan".
3. **Kategori & Genre** — kartu 8 genre beserta jumlah karya, dan daftar karya per genre.
4. **Jelajah (Pencarian)** — pencarian dinamis + filter kategori + filter genre.
5. **Detail Karya** — cover, metadata, rating, jumlah pembaca, sinopsis yang dapat dilipat,
   daftar bab beserta status gratis/premium/terbuka.
6. **Reader Novel** — teks bergulir, pengaturan ukuran teks dan tema baca, navigasi bab.
7. **Reader Komik** — panel vertikal prosedural beserta keterangan panel.
8. **Koleksi** — daftar karya tersimpan, hapus dengan konfirmasi, keadaan kosong.
9. **Kakoin** — saldo, ringkasan pemakaian, informasi, paket pembelian, riwayat transaksi.
10. **Profil** — identitas pengguna, statistik, pengaturan baca, identitas kelompok,
    tombol reset data simulasi.

### Fitur tambahan (23 Desember 2026)
11. **Ulasan dan rating pembaca** — pada Detail Karya: ringkasan bintang, tulis/ubah/hapus ulasan
    sendiri, daftar ulasan berhalaman. Penulis tidak dapat menilai karyanya sendiri; admin dapat
    menghapus ulasan siapa pun. Rating karya = campuran rating awal dan ulasan pembaca.
12. **Komentar per bab** — tombol "Komentar bab ini" di Reader membuka lembar komentar (terbaru
    dulu, 20 per halaman, maksimal 500 karakter, jeda 5 detik antarkomentar). Penulis, pemilik
    karya, dan admin dapat menghapus komentar.
13. **Mode gelap penuh** — Profil → Tampilan: *Ikuti sistem / Terang / Gelap*; admin memakai tombol
    matahari/bulan di bilah atas dasbor. Pilihan tersimpan di DataStore.
14. **Ganti kata sandi** (Profil) dan **Lupa kata sandi** (halaman masuk). Lupa sandi memakai kode
    6 angka yang berlaku 10 menit dan maksimal 5 kali percobaan. Karena akun tidak menyimpan
    email/nomor telepon, pengiriman kode **disimulasikan**: server menulisnya ke
    `backend/storage/outbox.log` dan, selama `demo_reset_code` menyala, menampilkannya di layar.
    Akun admin diatur ulang oleh admin lain.
15. **Sinkronisasi data akun** — koleksi, progres baca, bab terbuka, saldo, dan riwayat Kakoin
    disimpan per akun di server. Perubahan dikirim ±1,5 detik setelah terjadi; bila offline,
    ditandai "Menunggu terkirim" dan dicoba lagi otomatis tiap menit. Saat keluar, data lokal
    dikosongkan agar akun berikutnya tidak melihat milik akun sebelumnya.
    *Batasan:* dua perangkat yang mengubah data bersamaan diselesaikan dengan "yang terakhir
    mengunggah menang" (per seluruh data, bukan per butir).

### Halaman tambahan (v2.0)
11. **Masuk / Daftar** — satu halaman untuk semua akun, tanpa pilihan peran: akun admin otomatis
    diarahkan ke dasbor admin, akun pembaca ke beranda. Pendaftaran selalu menghasilkan akun pembaca.
12. **Lupa kata sandi** — kode 6 angka (pengiriman disimulasikan).
13. **Karya Saya** + **Editor Karya** + **Daftar Bab** + **Editor Bab** — pembaca mengunggah,
    mengubah, dan menghapus novel/komik miliknya.
14. **Dasbor Admin**, **Kelola Pengguna**, **Kelola Karya** — statistik, tambah/ubah/nonaktifkan/hapus
    akun, dan moderasi seluruh karya.

### Perilaku penting
* Koleksi, progres baca, saldo Kakoin, riwayat transaksi, dan daftar bab terbuka
  **tetap tersimpan** setelah aplikasi ditutup.
* Bab premium yang sudah dibuka **tidak dipungut dua kali**.
* Setiap transaksi **wajib dikonfirmasi** lewat dialog yang menampilkan saldo sebelum
  dan sesudah transaksi.
* Saldo awal pengguna baru: **1.000.000 Kakoin**. Bab premium novel 20 Kakoin, komik 15 Kakoin.

---

## 8. Cara Melakukan Pengujian

### 8.1 Pengujian otomatis dengan Maestro

Pasang Maestro terlebih dahulu (belum terpasang pada komputer pengembangan saat dokumen
ini ditulis):

```bash
# Windows (PowerShell)
winget install --id mobile-dev-inc.Maestro

# atau lewat installer resmi
curl -Ls "https://get.maestro.mobile.dev" | bash
```

Jalankan skenario:

```bash
cd "KaryaKarsaClone"

maestro test .maestro/01_navigasi.yaml      # pengujian navigasi
maestro test .maestro/02_pencarian.yaml     # pengujian pencarian
maestro test .maestro/03_koleksi.yaml       # pengujian bookmark
maestro test .maestro/04_reader.yaml        # pengujian reader mode
maestro test .maestro/05_kakoin.yaml        # pengujian alur Kakoin
maestro test .maestro/06_premium_beruntun.yaml  # pengujian bab premium beruntun
maestro test .maestro/07_login.yaml         # pengujian masuk, daftar, keluar, dan peran admin
maestro test .maestro/08_ulasan.yaml        # pengujian ulasan dan rating
maestro test .maestro/09_komentar.yaml      # pengujian komentar bab

maestro test .maestro/00_semua.yaml         # seluruh skenario berurutan
maestro studio                              # mode interaktif
```

Syarat: emulator atau perangkat sudah terhubung (`adb devices`), aplikasi sudah terpasang
(`./gradlew installDebug`), dan **backend menyala** (Apache + MySQL XAMPP, lihat
[`backend/README.md`](backend/README.md)). Setiap skenario memulai dengan mendaftarkan akun
pembaca baru bernama `uji<angka>` lewat sub-flow `_daftar_baru.yaml`, supaya data selalu bersih;
akun-akun uji itu tertinggal di database server dan dapat dihapus lewat dasbor Admin.
Pada Android 17 muncul dialog izin "jaringan lokal"; flow menekannya otomatis bila tampil.

Skenario 10–14 (Karya Saya, ganti sandi, lupa sandi, profil/tema, admin) ada di
[`Dokumen UAT/02_Maestro_Automation_Testing/flows/`](Dokumen%20UAT/02_Maestro_Automation_Testing/flows), bersama skrip `.bat` untuk menjalankannya.

**Hasil eksekusi UAT (25 Des 2026, emulator Android 17, Maestro 2.14.0):** 14 dari 14 skenario lulus (835 langkah).
Flow 05, 07, 10, 11, 13, dan 14 dijalankan ulang pada 30 Des 2026 (setelah perbaikan, setelah admin dipisah ke tabel `admins`, dan dengan akun bernama realistis) dan semuanya lulus. Rincian:
[`Hasil_Testing_Maestro.md`](Dokumen%20UAT/02_Maestro_Automation_Testing/Hasil_Testing_Maestro.md). Catatan lama di [`docs/TESTING.md`](docs/TESTING.md) bagian 5.1
mencerminkan keadaan sebelum UAT.

### 8.2 Pengujian manual
Langkah per fitur beserta kriteria lulusnya ada pada [`docs/TESTING.md`](docs/TESTING.md).

### 8.3 Pengujian unit & instrumentasi

```bash
./gradlew testDebugUnitTest          # unit test (JUnit, JVM)
./gradlew connectedDebugAndroidTest  # instrumented test (perlu perangkat)
C:\xampp\php\php.exe backend\tests\api_smoke_test.php   # uji backend (perlu XAMPP menyala)
```

| Jenis | Berkas | Jumlah | Yang diuji |
|---|---|---|---|
| Unit (JVM) | `KakoinRepositoryTest` | 11 | Beli paket, potong saldo, bab tidak dipungut dua kali, saldo tidak cukup, reset |
| Unit (JVM) | `ValidasiAkunTest` | 12 | Aturan nama akun, kata sandi, nama tampilan |
| Unit (JVM) | `ValidasiSosialTest` | 6 | Aturan ulasan dan komentar |
| Unit (JVM) | `SeedCatalogTest` | 13 | 14 karya, 56 bab, 8 genre, harga bab premium |
| Instrumented | `DaoInstrumentedTest` | 14 | Kueri Room sungguhan: pencarian (judul, penulis, kategori, genre), koleksi, bab terbuka |
| Backend | `api_smoke_test.php` | 138 | Seluruh endpoint: akun, karya, ulasan, komentar, sandi, sinkronisasi |

---

## 8.4 Berkas rancangan tampilan (`res/layout`)

Antarmuka yang berjalan di aplikasi ditulis dengan **Jetpack Compose** sesuai brief.
Selain itu, seluruh tampilan juga disediakan sebagai **berkas rancangan XML** di
`app/src/main/res/layout/` agar bisa dibuka lewat panel **Design** Android Studio dan
dilampirkan pada laporan. Semua berkas memakai **ConstraintLayout**, dan setiap ukuran
(jarak, sudut, tinggi, ukuran huruf, warna) disalin langsung dari kode Compose yang
menghasilkan APK, sehingga tampilannya sama dengan tangkapan layar aplikasi.

**Cara membukanya:** klik berkas di `res/layout`, lalu pilih tombol **Design** atau
**Split** di sudut kanan atas editor.

### Berkas per tampilan

| Berkas layout | Tampilan | Tangkapan layar | Sumber Compose |
|---|---|---|---|
| `layar_splash.xml` | Splash screen | `00_splash.png` | `screens/splash/SplashScreen.kt` |
| `layar_beranda.xml` | Beranda | `01_beranda.png` | `screens/home/HomeScreen.kt` |
| `layar_pencarian.xml` | Jelajah / pencarian | `02_pencarian.png`, `13_jelajah_semua.png` | `screens/search/SearchScreen.kt` |
| `layar_pencarian_kosong.xml` | Karya tidak ditemukan | `12_hasil_kosong.png` | `components/CommonUi.kt` (`EmptyState`) |
| `layar_detail_karya.xml` | Detail karya + daftar bab | `03_detail_karya.png`, `04_daftar_bab.png` | `screens/detail/DetailScreen.kt` |
| `layar_reader_novel.xml` | Reader novel | `05_reader_novel.png` | `screens/reader/ReaderScreen.kt` |
| `lembar_pengaturan_baca.xml` | Lembar pengaturan baca | `06_pengaturan_baca.png` | `screens/reader/ReaderScreen.kt` |
| `layar_reader_komik.xml` | Reader komik | `07_reader_komik.png` | `screens/reader/ReaderScreen.kt` |
| `dialog_bab_premium.xml` | Dialog konfirmasi Kakoin | `08_dialog_premium.png` | `components/KakoinDialogs.kt` |
| `layar_profil.xml` | Profil | `09_profil.png` | `screens/profile/ProfileScreen.kt` |
| `layar_kakoin.xml` | Kakoin (saldo, paket, riwayat) | `10_kakoin.png`, `11_paket_riwayat.png` | `screens/kakoin/KakoinScreen.kt` |
| `layar_koleksi.xml` | Koleksi | `14_koleksi.png` | `screens/library/LibraryScreen.kt` |
| `layar_koleksi_kosong.xml` | Koleksi masih kosong | — | `screens/library/LibraryScreen.kt` |
| `layar_kategori.xml` | Kategori & genre | `15_kategori.png` | `screens/category/CategoryScreen.kt` |
| `layar_daftar_genre.xml` | Daftar karya satu genre | — | `screens/category/CategoryScreen.kt` (`GenreScreen`) |

### Berkas komponen dan item daftar

| Berkas layout | Isi | Sumber Compose |
|---|---|---|
| `komponen_navigasi_beranda.xml` … `_profil.xml` | Bilah navigasi bawah, satu berkas untuk tiap tab aktif | `navigation/KaryaKarsaNavHost.kt` |
| `komponen_penggeser_ukuran.xml` | Penggeser ukuran teks 14–26 sp (13 posisi) | `Slider` pada reader dan profil |
| `item_karya_baris.xml` | Kartu karya mendatar pada daftar | `WorkRowCard` |
| `item_karya_poster.xml` | Kartu karya tegak pada beranda | `WorkPosterCard` |
| `item_lanjut_baca.xml` | Kartu "Lanjut Baca" beserta progres | `ContinueReadingCard` |
| `item_banner_sorotan.xml` | Banner sorotan beranda | `BannerSorotan` |
| `item_keripik_genre.xml` | Pintasan genre pada beranda | `PintasanGenre` |
| `item_kartu_genre.xml` | Kartu genre pada halaman kategori | `KartuGenre` |
| `item_bab.xml` | Baris bab pada halaman detail | `BarisBab` |
| `item_paket_kakoin.xml` | Kartu paket pembelian Kakoin | `KartuPaket` |
| `item_riwayat_transaksi.xml` | Baris riwayat transaksi | `BarisTransaksi` |
| `item_panel_komik.xml` | Panel komik beserta keterangan | `ComicPanel` |

### Sumber daya pendukung

| Berkas | Isi |
|---|---|
| `res/values/colors.xml` | Seluruh warna, disalin dari `ui/theme/Color.kt` |
| `res/values/dimens.xml` | Jarak, sudut, dan ukuran, disalin dari `UkuranKaryaKarsa` |
| `res/values/styles.xml` | Gaya teks Material 3 (titleLarge, bodyMedium, labelSmall, dan seterusnya) |
| `res/values/strings_tampilan.xml` | Seluruh teks tetap yang dipakai berkas layout |
| `res/drawable/bg_*.xml` | Bentuk latar: kartu, keripik, pil saldo, gradasi cover dan genre |
| `res/drawable/ic_*.xml` | Ikon vektor: navigasi bawah, bintang, mata, gembok, koin, dan lainnya |

> **Catatan.** Teks yang berasal dari data (judul karya, nama penulis, isi bab, nominal
> saldo) ditulis memakai atribut `tools:text`, sehingga tampil sebagai contoh di panel
> Design namun tidak ikut terpasang saat aplikasi berjalan.
>
> Satu hal yang tidak dapat ditiru persis oleh XML adalah **tekstur cover dan panel komik**:
> pada aplikasi, garis diagonal dan kotak-kotak itu digambar dengan `Canvas`
> (`ui/components/WorkCover.kt` dan `ComicPanel.kt`). Pada berkas layout, cover memakai
> gradasi warna, lapis gelap bawah, dan plakat jenis karya yang sama persis — hanya pola
> hiasnya yang tidak digambar.

---

## 9. Dokumen Terkait

| Dokumen | Isi |
|---|---|
| [`PRD.md`](PRD.md) | Latar belakang, tujuan, target pengguna, kebutuhan fungsional & nonfungsional, user flow, use case, struktur navigasi |
| [`docs/MVP.md`](docs/MVP.md) | Cakupan MVP, status tiap fitur, dan hasil verifikasi di emulator |
| [`docs/TESTING.md`](docs/TESTING.md) | Skenario pengujian manual & otomatis beserta kriteria lulus |
| [`docs/PRESENTASI KARYAKARSA FAZTIK.pptx`](docs/) | Slide presentasi (12 halaman, berisi tangkapan layar aplikasi) |
| [`screenshot/`](screenshot) | Tangkapan layar aplikasi dan bukti UAT |
| [`Dokumen UAT/`](Dokumen%20UAT) | Dokumen UAT, laporan Excel, hasil Maestro |

---

## 10. Status Build

| Hal | Hasil |
|---|---|
| `./gradlew assembleDebug` | ✅ BUILD SUCCESSFUL |
| Pemasangan ke emulator (Android 17 / API 37, 720×1280) | ✅ Berhasil |
| Aplikasi dibuka | ✅ Tidak *crash*, seluruh halaman dapat diakses |
| Ukuran APK debug | ±23 MB (`KARYAKARSA-FAZTIK-debug.apk`) |
| `./gradlew testDebugUnitTest` | ✅ 42 test, 0 gagal |
| `./gradlew connectedDebugAndroidTest` | ✅ 14 test, 0 gagal (emulator API 37) |
| Uji backend | ✅ 138 LULUS, 0 GAGAL |
| Maestro (UAT, 25 Des) | ✅ 14 dari 14 skenario lulus; flow 11 dan 14 diulang 30 Des dan lulus |
| Maestro setelah admin dipisah | ✅ flow 07 dan 14 lulus (30 Des) |
