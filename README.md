# KARYAKARSA FAZTIK (KaryaKarsa Clone)

Aplikasi Android untuk membaca novel dan komik — replika pembelajaran dari aplikasi
**KaryaKarsa: Read Write Stories**, dibangun dengan Kotlin + Jetpack Compose + MVVM.

* **Nama aplikasi di peluncur:** KARYAKARSA FAZTIK
* **Berkas APK:** `KARYAKARSA-FAZTIK-debug.apk`
* **Nama paket:** `com.scriptsmiths.karyakarsa`
* **Folder proyek:** `D:\KULIAH\semester 7\PAK TRIYONO\TUGAS\KaryaKarsaClone`

> **Kelompok 10 — ScriptSmiths**
> Rico Adicahyo Nirwikoro · Muhammad Syarif · Faizal Wiyatnodito
> Mata kuliah Pengujian Aplikasi Mobile (Pak Triyono)

---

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
   D:\KULIAH\semester 7\PAK TRIYONO\TUGAS\KaryaKarsaClone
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
├── .maestro/                            Skenario pengujian Maestro
├── docs/                                MVP.md, TESTING.md, screenshots/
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
cd "D:\KULIAH\semester 7\PAK TRIYONO\TUGAS\KaryaKarsaClone"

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

**Hasil eksekusi terakhir (25 Des 2026, emulator Android 17, Maestro 2.14.0):** 01–05 dan 07
lulus. Skenario 06 belum lulus penuh (assertion sudah diperbaiki, belum diulang), sedangkan 08 dan 09
sudah ditulis tetapi belum dijalankan. Rinciannya ada di [`docs/TESTING.md`](docs/TESTING.md) bagian 5.1.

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
| Backend | `api_smoke_test.php` | 125 | Seluruh endpoint: akun, karya, ulasan, komentar, sandi, sinkronisasi |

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
| [`docs/screenshots/`](docs/screenshots) | 16 tangkapan layar dari emulator |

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
| Uji backend | ✅ 125 LULUS, 0 GAGAL |
| Maestro | 01–05 dan 07 ✅ lulus; 06 belum lulus penuh; 08 dan 09 belum dijalankan (`docs/TESTING.md` bagian 5.1) |

# KARYAKARSA_FAZTIK
