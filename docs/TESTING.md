# PANDUAN PENGUJIAN
## KARYAKARSA FAZTIK (KaryaKarsa Clone) — Kelompok 10 ScriptSmiths

Dokumen ini berisi skenario pengujian manual dan otomatis untuk empat fokus pengujian
pada brief: navigasi, pencarian, bookmark/koleksi, reader mode, dan alur Kakoin.

---

## 1. Persiapan

1. Pasang aplikasi:
   ```bash
   cd "D:\KULIAH\semester 7\PAK TRIYONO\TUGAS\KaryaKarsaClone"
   ./gradlew installDebug
   ```
2. Pastikan perangkat terbaca: `adb devices`
3. Untuk memulai dari kondisi bersih:
   ```bash
   adb shell pm clear com.scriptsmiths.karyakarsa
   ```
   atau lewat aplikasi: **Profil ▸ Reset data simulasi**.

**Kondisi awal setelah data dibersihkan**

| Hal | Nilai |
|---|---|
| Saldo Kakoin | 1.000.000 |
| Koleksi | kosong |
| Progres baca | kosong |
| Bab premium terbuka | 0 |
| Riwayat transaksi | 4 baris contoh |
| Katalog | 14 karya · 56 bab |

---

## 2. Pengujian Otomatis (Maestro)

### 2.1 Pemasangan Maestro

```powershell
winget install --id mobile-dev-inc.Maestro
```
atau
```bash
curl -Ls "https://get.maestro.mobile.dev" | bash
```

Verifikasi: `maestro --version`

### 2.2 Menjalankan skenario

```bash
maestro test .maestro/00_semua.yaml          # seluruh skenario
maestro test .maestro/02_pencarian.yaml      # satu skenario saja
maestro studio                               # mode interaktif untuk menyusun flow baru
```

### 2.3 Daftar skenario

| Berkas | Fokus brief | Yang diperiksa |
|---|---|---|
| `01_navigasi.yaml` | Pengujian navigasi | Splash → beranda, lima tab, halaman kategori, tombol kembali |
| `02_pencarian.yaml` | Pengujian pencarian | Cari judul, cari penulis, hasil kosong, filter kategori, filter genre, melepas filter, membuka hasil |
| `03_koleksi.yaml` | Pengujian bookmark | Koleksi kosong, simpan, muncul di koleksi, **persistensi setelah aplikasi ditutup**, buka kembali, batal hapus, hapus |
| `04_reader.yaml` | Pengujian reader mode | Teks novel, pengaturan ukuran teks, tema baca, pindah bab, bab premium memicu dialog, progres baca, panel komik |
| `05_kakoin.yaml` | Pengujian alur Kakoin | Saldo awal, batal beli, beli paket, riwayat, buka bab premium, bab terbuka tidak dipungut dua kali |
| `06_premium_beruntun.yaml` | Pengujian alur Kakoin | Enam pembukaan bab premium berturut-turut, hitungan saldo (1.000.000 → 999.880), dan jaminan tidak dipungut dua kali |
| `07_login.yaml` | Akun & peran | Validasi form kosong, sandi salah, akun tidak terdaftar, validasi pendaftaran, masuk pembaca, sesi bertahan setelah aplikasi ditutup, keluar, masuk admin langsung ke dasbor admin |
| `08_ulasan.yaml` | Ulasan & rating | Kirim tanpa bintang ditolak, tulis, ubah, dan hapus ulasan sendiri |
| `09_komentar.yaml` | Komentar bab | Lembar komentar kosong, kirim komentar, batas jeda 5 detik, hapus komentar sendiri |
| `_daftar_baru.yaml` | Sub-flow bersama | Mendaftarkan akun pembaca unik di awal tiap skenario (bukan skenario mandiri) |
| `00_semua.yaml` | Regresi | Menjalankan seluruh skenario berurutan |

### 2.4 Catatan penyusunan flow

* Backend (Apache + MySQL XAMPP) harus menyala; semua skenario dimulai dengan daftar akun baru.
* Setiap `inputText` diikuti `hideKeyboard`. Tanpa itu keyboard menutupi kolom berikutnya dan
  ketukan Maestro jatuh ke saran *clipboard* keyboard, lalu isi clipboard tertempel ke kolom yang salah.
* Setelah menekan "Buka dengan N Kakoin", flow menunggu reader terbuka sebelum menekan "Kembali".
* Menjalankan Maestro di emulator ini lambat (≈ 5–15 detik per langkah); beri batas waktu longgar.

Elemen penting di aplikasi diberi `contentDescription` yang stabil supaya skrip Maestro
tidak bergantung pada posisi koordinat:

| contentDescription | Letak |
|---|---|
| `Tab Beranda`, `Tab Jelajah`, `Tab Koleksi`, `Tab Kakoin`, `Tab Profil` | Navigasi bawah |
| `Kolom pencarian karya`, `Hapus kata kunci`, `Jumlah hasil pencarian` | Halaman Jelajah |
| `Filter genre <Nama>` | Chip genre |
| `Karya <Judul>` | Kartu karya (poster maupun baris) |
| `Bab <nomor> <judul>` | Baris bab pada halaman detail |
| `Tombol simpan koleksi` / `Hapus dari koleksi` | Halaman detail |
| `Hapus <Judul> dari koleksi` | Halaman koleksi |
| `Pengaturan baca`, `Penggeser ukuran teks`, `Bab berikutnya`, `Selesai membaca` | Reader |
| `Saldo Kakoin`, `Paket <Nama>` | Halaman Kakoin |
| `Nama pengguna`, `Ubah nama tampilan`, `Reset data simulasi` | Halaman Profil |
| `Lanjut baca <Judul>` | Kartu Lanjut Baca di beranda |

---

## 3. Pengujian Manual

Tanda ✅ berarti skenario tersebut sudah dijalankan dan lulus pada emulator Android 17
(API 37) pada 19 November 2026. Test case **tanpa** tanda ✅ belum dijalankan secara
formal — TC-12 diverifikasi lewat telaah kode, TC-05 dan TC-14 masih tertunda.

### TC-01 — Navigasi ✅
| Langkah | Hasil yang diharapkan |
|---|---|
| 1. Buka aplikasi | Splash screen tampil ±1,6 detik lalu beranda terbuka |
| 2. Tekan tab Jelajah | Halaman pencarian terbuka, kolom pencarian tampil |
| 3. Tekan tab Koleksi | Halaman "Koleksi Saya" terbuka |
| 4. Tekan tab Kakoin | Kartu saldo tampil |
| 5. Tekan tab Profil | Identitas dan statistik tampil |
| 6. Beranda ▸ "Semua kategori" | Halaman Kategori & Genre terbuka, navigasi bawah hilang |
| 7. Tekan tombol kembali | Kembali ke beranda |

### TC-02 — Pencarian berdasarkan judul ✅
| Langkah | Hasil yang diharapkan |
|---|---|
| 1. Tab Jelajah, ketik "Senja" | Muncul "Senja di Ujung Tangga", teks "1 karya ditemukan" |
| 2. Tekan hasil | Halaman detail karya terbuka |

### TC-03 — Pencarian berdasarkan penulis ✅
| Langkah | Hasil yang diharapkan |
|---|---|
| 1. Ketik "Rasendriya" | Muncul "Detektif Kampus" oleh Hanif Rasendriya |

### TC-04 — Hasil pencarian kosong ✅
| Langkah | Hasil yang diharapkan |
|---|---|
| 1. Ketik kata acak (mis. "qwerty") | Tampil "Karya tidak ditemukan" beserta tombol "Hapus semua filter" |
| 2. Tekan "Hapus semua filter" | Seluruh karya tampil kembali |

### TC-05 — Filter kategori & genre
| Langkah | Hasil yang diharapkan |
|---|---|
| 1. Tekan chip "Novel" | Hanya novel tampil |
| 2. Tekan chip genre "Horror" | Hanya novel bergenre Horror tampil |
| 3. Tekan chip "Horror" sekali lagi | Filter genre dilepas |

### TC-06 — Detail karya ✅
| Langkah | Hasil yang diharapkan |
|---|---|
| 1. Buka sebuah karya | Cover, judul, penulis, genre, rating, jumlah pembaca tampil |
| 2. Tekan "Baca selengkapnya" | Sinopsis terbentang penuh |
| 3. Perhatikan daftar bab | Bab gratis berikon buku; bab premium berikon gembok + harga |

### TC-07 — Reader novel ✅
| Langkah | Hasil yang diharapkan |
|---|---|
| 1. Tekan "Mulai Baca" | Reader terbuka pada Bab 1, judul bab tampil di app bar |
| 2. Gulir ke bawah | Teks bab bergulir lancar |
| 3. Tekan ikon "Aa" | Lembar pengaturan baca muncul |
| 4. Geser slider ukuran teks | Ukuran teks berubah seketika |
| 5. Pilih tema "Sepia"/"Gelap" | Warna latar dan teks berubah |
| 6. Tekan "Bab 2" di bawah | Berpindah ke bab 2, gulir kembali ke atas |
| 7. Tekan kembali | Kembali ke detail; tombol aksi berubah menjadi "Lanjut Bab 2" |

### TC-08 — Reader komik ✅
| Langkah | Hasil yang diharapkan |
|---|---|
| 1. Buka komik lalu "Mulai Baca" | Panel komik tampil vertikal, berlabel PANEL 1, PANEL 2, … |
| 2. Gulir ke bawah | Panel berikutnya beserta keterangannya tampil |

### TC-09 — Koleksi ✅
| Langkah | Hasil yang diharapkan |
|---|---|
| 1. Pada detail, tekan ikon bookmark | Ikon terisi, muncul Snackbar "Disimpan ke koleksi" |
| 2. Buka tab Koleksi | Karya tampil, jumlah tersimpan bertambah |
| 3. Tutup aplikasi (`adb shell am force-stop …`), buka lagi | Karya tetap ada di koleksi |
| 4. Tekan ikon hapus lalu "Batal" | Karya tetap ada |
| 5. Tekan ikon hapus lalu "Hapus" | Karya hilang; bila habis, tampil "Koleksi masih kosong" |

### TC-10 — Pembelian Kakoin (simulasi) ✅
| Langkah | Hasil yang diharapkan |
|---|---|
| 1. Tab Kakoin | Saldo tampil besar di kartu kuning |
| 2. Tekan satu paket | Dialog "Konfirmasi pembelian" menampilkan saldo sebelum & sesudah |
| 3. Tekan "Batal" | Saldo tidak berubah |
| 4. Tekan paket lalu "Beli sekarang" | Saldo bertambah sesuai paket + bonus; riwayat bertambah |

### TC-11 — Membuka bab premium ✅
| Langkah | Hasil yang diharapkan |
|---|---|
| 1. Buka karya, tekan bab berlabel Premium | Dialog "Buka bab premium?" tampil lengkap dengan rincian saldo |
| 2. Tekan "Batal" | Saldo tidak berubah, tetap di halaman detail |
| 3. Tekan bab itu lagi lalu setuju | Saldo berkurang, reader terbuka, transaksi tercatat |
| 4. Kembali lalu buka bab yang sama | Langsung masuk reader tanpa dialog (tidak dipungut dua kali) |

### TC-12 — Saldo tidak mencukupi
Saldo awal simulasi adalah **1.000.000 Kakoin**, sehingga keadaan "saldo tidak cukup" tidak
praktis dicapai hanya lewat antarmuka. Logikanya tetap ada dan dapat diuji dengan salah satu
cara berikut:

**Cara A — menurunkan saldo awal sementara**
1. Buka `app/src/main/java/com/scriptsmiths/karyakarsa/data/seed/SeedCatalog.kt`.
2. Ubah `const val SALDO_AWAL = 1_000_000` menjadi mis. `const val SALDO_AWAL = 10`.
3. `./gradlew installDebug` lalu `adb shell pm clear com.scriptsmiths.karyakarsa`.
4. Buka sebuah bab premium (20 Kakoin) dan setujui dialognya.

| Langkah | Hasil yang diharapkan |
|---|---|
| 1. Buka bab premium lalu tekan "Buka dengan 20 Kakoin" | Dialog "Saldo Kakoin belum cukup" muncul dan menyebut kekurangannya |
| 2. Tekan "Ke halaman Kakoin" | Halaman Kakoin terbuka |
| 3. Tekan "Nanti saja" | Dialog tertutup, saldo tidak berubah |

**Cara B — membaca kode**
Pemeriksaan dilakukan di `KakoinRepository.unlockChapter()`, yang mengembalikan
`TransactionResult.InsufficientFunds` sebelum saldo dipotong.

> Jangan lupa mengembalikan `SALDO_AWAL` ke `1_000_000` setelah pengujian selesai.

### TC-13 — Profil & preferensi ✅
| Langkah | Hasil yang diharapkan |
|---|---|
| 1. Tab Profil | Nama (bawaan: Faizal Wiyatnodito), avatar inisial, dan tiga statistik tampil |
| 2. Tekan ikon pensil, ubah nama, simpan | Nama berubah di profil dan di sapaan beranda |
| 3. Ubah ukuran teks / tema baca | Pengaturan ikut terpakai saat membuka reader |
| 4. Tekan "Reset data simulasi" lalu setuju | Saldo kembali 1.000.000, koleksi & progres kosong |

### TC-15 — Mode gelap ✅
| Langkah | Hasil yang diharapkan |
|---|---|
| 1. Profil → bagian "Tampilan" → pilih **Gelap** | Seluruh aplikasi (beranda, jelajah, koleksi, Kakoin, detail, dialog) langsung berlatar gelap |
| 2. Tutup aplikasi sepenuhnya lalu buka lagi | Pilihan tema tetap Gelap |
| 3. Pilih **Terang**, lalu **Ikuti sistem** | Tampilan kembali terang / mengikuti setelan gelap-terang perangkat |
| 4. Buka reader novel bertema baca "Terang" saat aplikasi gelap | Ikon bilah atas dan tombol bab tetap terbaca (kontras mengikuti latar baca) |
| 5. Masuk sebagai Admin → ikon matahari/bulan di bilah atas dasbor | Tema berpindah terang ↔ gelap |

### TC-16 — Ulasan dan rating pembaca ✅
| Langkah | Hasil yang diharapkan |
|---|---|
| 1. Detail karya → gulir ke "Ulasan Pembaca" | Ringkasan bintang (rata-rata, jumlah, sebaran 1–5) tampil; karya tanpa ulasan menampilkan "belum ada" |
| 2. Tekan "Tulis ulasan" → pilih 4 bintang, isi teks → Kirim | Ulasan muncul sebagai kartu "Ulasanmu"; rata-rata & sebaran bertambah; rating di kepala detail ikut bergeser |
| 3. Kirim tanpa memilih bintang | Pesan "Pilih jumlah bintang 1 sampai 5"; dialog tetap terbuka |
| 4. Ubah ulasan, lalu hapus | Nilai terbarui; setelah dihapus rating karya kembali seperti semula |
| 5. Masuk sebagai pemilik karya, buka karyanya sendiri | Tombol tulis ulasan diganti catatan "Penulis tidak dapat menilai karyanya sendiri" |
| 6. Masuk sebagai Admin, buka detail karya | Ikon tempat sampah muncul di ulasan orang lain (moderasi) |

### TC-17 — Komentar bab ✅
| Langkah | Hasil yang diharapkan |
|---|---|
| 1. Reader → tombol "Komentar bab ini" | Lembar komentar terbuka; bab tanpa komentar menampilkan "Belum ada komentar" |
| 2. Tulis komentar → kirim | Komentar muncul paling atas, jumlah di judul & tombol bertambah |
| 3. Kirim dua komentar berturut-turut < 5 detik | Pesan "Terlalu cepat, tunggu beberapa detik" |
| 4. Ketik lebih dari 500 karakter | Kolom berhenti menerima ketikan; penghitung 500/500 |
| 5. Hapus komentar sendiri | Komentar hilang, jumlah berkurang |
| 6. Pindah ke bab lain | Komentar yang tampil adalah milik bab tersebut |
| 7. Pemilik karya / admin membuka komentar orang lain | Ikon hapus tersedia (moderasi); akun biasa hanya bisa menghapus miliknya |

### TC-18 — Ganti kata sandi ✅
| Langkah | Hasil yang diharapkan |
|---|---|
| 1. Profil → "Ganti kata sandi" → sandi lama salah | Pesan "Kata sandi lama salah"; sesi tetap aktif |
| 2. Sandi baru dan konfirmasi berbeda | Pesan "Kata sandi baru dan konfirmasinya tidak sama" |
| 3. Sandi baru kurang dari 6 karakter / memakai spasi | Pesan validasi yang sama dengan pendaftaran |
| 4. Isian benar | Dialog menutup, notifikasi "Kata sandi diganti"; sesi di perangkat ini tetap aktif |
| 5. Keluar lalu masuk dengan sandi lama / baru | Sandi lama ditolak, sandi baru diterima |

### TC-19 — Lupa kata sandi ✅
| Langkah | Hasil yang diharapkan |
|---|---|
| 1. Halaman masuk → "Lupa kata sandi?" | Halaman "Lupa kata sandi" langkah 1 terbuka |
| 2. Nama akun tidak terdaftar → Minta kode | Pesan "tidak terdaftar" |
| 3. Nama akun benar → Minta kode | Langkah 2; kartu "Mode simulasi" menampilkan kode 6 angka (nol di depan tetap tampil) |
| 4. Kode salah beberapa kali | Pesan "Kode salah, sisa percobaan N"; setelah 5 kali kode dibatalkan |
| 5. Kode benar + sandi baru | Layar "Kata sandi berhasil diganti"; masuk memakai sandi baru berhasil |
| 6. Isi nama akun `admin` pada langkah 1 → Minta kode | Ditolak: "Akun admin tidak dapat memakai fitur ini. Minta admin lain mengatur ulang kata sandimu." (akun admin diatur ulang oleh admin lain) |

### TC-20 — Sinkronisasi data akun ✅
| Langkah | Hasil yang diharapkan |
|---|---|
| 1. Masuk, simpan satu karya ke koleksi, tunggu ±3 detik | Kartu "Sinkronisasi" di Profil: *Tersinkron* + jam terakhir; baris `user_state` akun itu di MySQL berisi bookmark tersebut |
| 2. Keluar, masuk dengan akun lain | Koleksi, progres, saldo, dan riwayat akun lain itu yang tampil — tidak ada data akun sebelumnya |
| 3. Keluar, masuk kembali dengan akun semula | Koleksi/progres/saldo semula kembali dari server |
| 4. Mode pesawat → ubah koleksi | Kartu menampilkan *Menunggu terkirim* + "Server tidak terjangkau" |
| 5. Matikan mode pesawat → "Sinkronkan sekarang" (atau tunggu ±1 menit) | Status kembali *Tersinkron*; server menerima perubahan |
| 6. Daftar akun baru | Akun mulai dari saldo 1.000.000 dan koleksi kosong |

### TC-14 — Keandalan
| Langkah | Hasil yang diharapkan |
|---|---|
| 1. Aktifkan mode pesawat, buka aplikasi | Data lokal (cache katalog, koleksi, saldo) tetap tampil dan bacaan tetap berjalan; fitur yang butuh server (ulasan, komentar, ganti sandi, sinkron) menampilkan pesan "tidak dapat terhubung" atau menunggu |
| 2. Putar perangkat (jika rotasi aktif) | Aplikasi tidak *crash* |
| 3. Pantau logcat selama pengujian | Tidak ada `FATAL EXCEPTION` |

Perintah pemantauan logcat:
```bash
adb logcat -c
adb logcat | grep -E "FATAL|AndroidRuntime"
```

---

## 4. Pengujian Berbasis Kode

```bash
# Backend (butuh Apache + MySQL XAMPP menyala): uji end-to-end seluruh endpoint ulasan, komentar,
# sandi, dan sinkron; membersihkan data ujinya sendiri.
C:\xampp\php\php.exe backend\tests\api_smoke_test.php
./gradlew testDebugUnitTest            # unit test
./gradlew connectedDebugAndroidTest    # instrumented test (butuh perangkat/emulator)
./gradlew lintDebug                    # analisis statis Android Lint
```

---

## 4.1 Cacat yang Ditemukan & Diperbaiki

| Cacat | Gejala | Perbaikan |
|---|---|---|
| Teks pencarian teracak | Mengetik cepat menghasilkan urutan huruf kacau (mis. "Senja" → "enjaS") | Isi kolom pencarian disimpan lokal dengan `rememberSaveable`, tidak lagi dibaca balik dari `StateFlow` |
| Keadaan kosong terpotong | Tombol "Hapus semua filter" terpotong pada layar 720×1280 | `EmptyState` dibuat dapat digulir dan paddingnya dirapikan |
| Label paket menimpa harga | Label "Paling hemat" bertabrakan dengan harga pada kartu paket Kakoin | Label diubah menjadi teks pada baris keterangan paket |
| Halaman sempat tampak kosong | Koleksi/pencarian sekilas menampilkan keadaan kosong sebelum data Room tiba | Status `isLoading` dipisahkan dari status kosong |
| Daftar hasil tidak kembali ke atas | Setelah filter genre dilepas, karya terpopuler (*Garuda Senja*) tertinggal di atas layar karena Compose mempertahankan item yang tadi terlihat sebagai item teratas. Ditemukan oleh Maestro `02_pencarian` | `SearchScreen` memakai `rememberLazyListState` dan `scrollToItem(0)` tiap kata kunci/filter berubah |

---

## 5. Ringkasan Hasil Terakhir

| Aspek | Hasil |
|---|---|
| Build `assembleDebug` | ✅ BUILD SUCCESSFUL |
| Pemasangan ke emulator API 37 | ✅ Success |
| Aplikasi dibuka | ✅ Tanpa *crash* |
| Skenario manual yang dijalankan | ✅ **11 dari 14** test case dijalankan dan lulus — TC-01…TC-04, TC-06…TC-11, TC-13 |
| TC-12 — saldo tidak mencukupi | ✅ Diverifikasi lewat telaah kode `KakoinRepository.unlockChapter()`; eksekusi penuh perlu menurunkan `SALDO_AWAL` sementara (lihat TC-12) |
| TC-05 — filter kategori & genre · TC-14 — keandalan | ⏳ Belum dijalankan secara formal; keduanya tercakup skenario Maestro `02_pencarian` dan pemantauan logcat |
| Pemeriksaan basis data langsung (`adb` + SQLite) | ✅ Katalog 14 karya / 56 bab; bookmark, progres, bab terbuka, dan transaksi tercatat sesuai aksi pengguna |
| Fitur tambahan (TC-15…TC-20) | ✅ Alur inti dijalankan di emulator API 37 pada 23 Des 2026: mode gelap (pengguna & admin), tulis ulasan, komentar, ganti sandi (sandi lama salah & benar), lupa sandi sampai masuk ulang, pindah akun, dan antrean sinkron saat offline. Langkah penolakan/izin — penulis menilai karya sendiri, batas 5 detik komentar, kode salah 5×, moderasi admin, hapus oleh pemilik karya — diverifikasi lewat uji backend otomatis, belum diulang lewat layar |
| Uji backend `backend/tests/api_smoke_test.php` | ✅ 120 butir LULUS, 0 GAGAL |
| Android Lint (`./gradlew lintDebug`) | ✅ BUILD SUCCESSFUL — 0 error (tersisa peringatan "versi lebih baru tersedia") |
| Unit test JVM (`testDebugUnitTest`) | ✅ 42 test, 0 gagal — `KakoinRepositoryTest` (11), `ValidasiAkunTest` (12), `SeedCatalogTest` (13), `ValidasiSosialTest` (6). TC-12 (saldo tidak cukup) kini terverifikasi otomatis lewat `bukaBab_saldoTidakCukup_ditolakTanpaMengubahApaPun` |
| Instrumented test (`connectedDebugAndroidTest`) | ✅ 14 test, 0 gagal — pencarian judul/penulis/kategori/genre dan kombinasinya, koleksi, bab terbuka, hapus karya (Room sungguhan di emulator) |
| Skenario Maestro (25 Des 2026, Maestro 2.14.0, emulator API 37) | **Hasil di tabel 5.1** |

### 5.1 Hasil skenario Maestro

| Skenario | Hasil | Catatan |
|---|---|---|
| 01 Navigasi | ✅ Lulus | |
| 02 Pencarian | ✅ Lulus | Menemukan bug (lihat 4.1) dan kesalahan asumsi flow ("Senja" cocok dengan 2 karya) |
| 03 Koleksi | ✅ Lulus | |
| 04 Reader | ✅ Lulus | |
| 05 Kakoin | ✅ Lulus | |
| 06 Bab premium beruntun | ⚠️ Belum lulus penuh | Run terakhir: enam pembukaan bab dan saldo akhir 999.880 terverifikasi, lalu gagal di assertion "Total keluar −120" (seharusnya −150, karena akun baru membawa 4 riwayat contoh senilai −30). Assertion sudah diperbaiki tetapi **belum dijalankan ulang** |
| 07 Masuk, daftar, keluar | ✅ Lulus | Termasuk akun admin otomatis masuk ke dasbor admin |
| 08 Ulasan | ⏳ Ditulis, **belum terverifikasi** | Dihentikan karena emulator lambat; belum ada hasil lulus/gagal |
| 09 Komentar | ⏳ Ditulis, **belum terverifikasi** | Belum dijalankan. Fiturnya sudah diuji manual (TC-17) dan lewat uji backend |

> Skenario Karya Saya dan dasbor Admin belum punya flow Maestro; fiturnya diuji manual (TC-15…TC-20) dan lewat uji backend.
