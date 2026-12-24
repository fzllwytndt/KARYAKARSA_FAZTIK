# PRODUCT REQUIREMENTS DOCUMENT (PRD)
## KaryaKarsa Clone — Aplikasi Android Baca Novel & Komik

| | |
|---|---|
| **Nama Produk** | KARYAKARSA FAZTIK (KaryaKarsa Clone) |
| **Kelompok** | Kelompok 10 — ScriptSmiths |
| **Anggota** | Rico Adicahyo Nirwikoro · Muhammad Syarif · Faizal Wiyatnodito |
| **Mata Kuliah** | Pengujian Aplikasi Mobile (Pak Triyono) |
| **Aplikasi Referensi** | KaryaKarsa: Read Write Stories — `com.karyakarsa` (Google Play) |
| **Platform** | Android (Kotlin + Jetpack Compose) |
| **Versi Dokumen** | 2.0 — 25 Desember 2026 (1.0: 19 November 2026) |

---

## 1. LATAR BELAKANG PROYEK

KaryaKarsa adalah platform karya digital asal Indonesia yang mempertemukan kreator (penulis novel,
komikus, ilustrator) dengan pembacanya. Pembaca dapat menemukan karya lintas genre, membacanya
langsung di aplikasi, menyimpan karya favorit, serta mendukung kreator melalui mata uang dalam
aplikasi bernama **Kakoin**.

Mata kuliah ini menuntut sebuah aplikasi Android **nyata dan interaktif** sebagai objek pengujian
(bukan mockup statis), dengan alur yang cukup kaya untuk diuji secara otomatis: navigasi berlapis,
pencarian dengan filter, penyimpanan data lokal, dan alur transaksi yang mengubah state.
KaryaKarsa dipilih karena keempat fokus pengujian — *reader mode*, *pencarian lintas genre*,
*koleksi karya tersimpan*, dan *alur Kakoin* — hidup dalam satu aplikasi dan saling berkaitan:
membuka bab premium memotong saldo, karya tersimpan harus bertahan setelah aplikasi ditutup,
progres baca menentukan isi baris "Lanjut Baca", dan seterusnya.

Karena aplikasi asli bersifat tertutup (kode sumber, API, dan asetnya tidak publik), proyek ini
membangun **replika pembelajaran**: pola UI, struktur navigasi, dan model interaksinya direplikasi,
sementara seluruh teks karya, data katalog, warna, ikon, dan ilustrasi **dibuat sendiri oleh
kelompok** dan tidak mengambil aset berhak cipta milik KaryaKarsa.

### 1.1 Masalah yang diangkat
1. Pembaca kesulitan menemukan karya yang sesuai selera bila pencarian hanya mengandalkan judul.
2. Karya yang sedang dibaca mudah hilang jejaknya tanpa koleksi dan penanda progres.
3. Pembaca butuh cara sederhana dan transparan untuk membuka konten premium.

### 1.2 Batasan (scope)
* **Masuk scope (MVP, v1.0):** seluruh fitur baca, cari, koleksi, dan simulasi Kakoin yang berjalan
  **offline** dengan data lokal (Room + DataStore).
* **Masuk scope (v2.0, 23 Desember 2026):** backend **PHP + MySQL** (REST API), akun & autentikasi
  (peran Pembaca dan Admin), unggah karya oleh pembaca, ulasan & rating, komentar per bab, mode gelap,
  ganti/lupa kata sandi, dan sinkronisasi data akun. Katalog, koleksi, dan progres tetap disalin ke Room
  sehingga membaca masih bisa dilakukan saat offline.
* **Di luar scope:** pembayaran sungguhan (seluruh Kakoin adalah simulasi), notifikasi push, pengiriman
  email/SMS sungguhan untuk kode lupa sandi (disimulasikan), dan penyelesaian konflik sinkronisasi per butir
  (aturannya "unggahan terakhir menang").

---

## 2. TUJUAN PENGEMBANGAN

| Kode | Tujuan | Indikator keberhasilan | Status |
|---|---|---|---|
| T-01 | Aplikasi Android Kotlin yang benar-benar berjalan | `gradlew assembleDebug` sukses; aplikasi tidak *crash* saat dibuka | ✅ Tercapai |
| T-02 | Mereplikasi tampilan & pengalaman aplikasi referensi | 10 halaman MVP dengan bottom navigation, kartu karya, dan reader | ✅ Tercapai |
| T-03 | Empat fokus fitur dapat diuji | Reader, pencarian, koleksi, dan Kakoin berfungsi penuh | ✅ Tercapai |
| T-04 | Data pengguna bertahan | Koleksi, progres, saldo, transaksi tetap ada setelah aplikasi ditutup | ✅ Tercapai |
| T-05 | Bahan pengujian otomatis siap | Tersedia 6 berkas skenario Maestro | ✅ Tercapai |
| T-06 | Kualitas kode terjaga | MVVM berlapis, modular, satu sumber kebenaran | ✅ Tercapai |

---

## 3. TARGET PENGGUNA

### 3.1 Persona utama

**Pembaca Kasual — "Dinda", 21 tahun, mahasiswi.**
Membaca 15–30 menit sebelum tidur memakai ponsel kelas menengah, sering berganti karya, dan ingin
melanjutkan bacaan tepat di bab terakhir. Kebutuhan: beranda yang langsung menyodorkan rekomendasi,
ukuran teks yang bisa diperbesar, koleksi yang rapi.

**Pemburu Genre — "Raka", 19 tahun, pelajar.**
Hanya tertarik pada genre tertentu (Fantasy & Action) dan sering mencari berdasarkan nama penulis
favoritnya. Kebutuhan: pencarian cepat dengan filter genre serta pemisahan novel/komik.

**Pendukung Kreator — "Bagas", 24 tahun, pekerja.**
Rela mengeluarkan Kakoin untuk membuka bab premium. Kebutuhan: saldo yang jelas, konfirmasi sebelum
saldo terpotong, dan riwayat transaksi yang bisa ditelusuri.

### 3.2 Persona sekunder
**Dosen/penguji** — membutuhkan aplikasi yang alurnya deterministik dan mudah diuji otomatis.

### 3.3 Karakteristik teknis pengguna
* Perangkat Android 7.0 (API 24) ke atas, layar 5"–6,9", orientasi portrait.
* Dapat berada dalam kondisi **tanpa koneksi internet** — aplikasi wajib tetap berfungsi penuh.

---

## 4. KEBUTUHAN FUNGSIONAL

Prioritas: **W** = wajib (MVP), **S** = sebaiknya ada, **T** = tambahan.
Kolom *Status* menunjukkan kondisi implementasi saat dokumen ini ditulis.

### 4.1 Katalog & Beranda
| ID | Kebutuhan | Prioritas | Status |
|---|---|---|---|
| F-01 | Splash screen bermerek ±1,6 detik lalu masuk beranda | W | ✅ |
| F-02 | Beranda menampilkan sapaan pengguna dan saldo Kakoin terkini | W | ✅ |
| F-03 | Beranda menampilkan banner sorotan yang dapat digeser (carousel) | W | ✅ |
| F-04 | Beranda menampilkan baris "Lanjut Baca" berisi karya yang pernah dibuka | W | ✅ |
| F-05 | Beranda menampilkan baris "Sedang Populer", "Novel Terbaru", "Komik Pilihan" | W | ✅ |
| F-06 | Beranda menampilkan deretan pintasan genre yang dapat diketuk | W | ✅ |
| F-07 | Halaman Kategori menampilkan seluruh genre beserta jumlah karyanya | W | ✅ |
| F-08 | Halaman Genre menampilkan daftar karya pada genre terpilih | W | ✅ |

### 4.2 Detail Karya
| ID | Kebutuhan | Prioritas | Status |
|---|---|---|---|
| F-10 | Detail menampilkan cover, judul, penulis, genre, tipe, rating, jumlah pembaca | W | ✅ |
| F-11 | Detail menampilkan sinopsis yang dapat dilipat/dibentangkan | W | ✅ |
| F-12 | Detail menampilkan daftar bab beserta status gratis/premium/terbuka | W | ✅ |
| F-13 | Detail menyediakan tombol simpan/hapus koleksi dengan status visual | W | ✅ |
| F-14 | Tombol aksi utama berubah antara "Mulai Baca" dan "Lanjut Bab N" | W | ✅ |
| F-15 | Detail menyediakan tombol kembali ke halaman sebelumnya | W | ✅ |

### 4.3 Reader Mode
| ID | Kebutuhan | Prioritas | Status |
|---|---|---|---|
| F-20 | Reader novel menampilkan teks bab yang dapat digulir | W | ✅ |
| F-21 | Reader novel menyediakan pengaturan ukuran teks 14–26 sp | W | ✅ |
| F-22 | Reader novel menyediakan tema baca (Terang, Sepia, Gelap) | S | ✅ |
| F-23 | Reader komik menampilkan panel secara vertikal selebar layar | W | ✅ |
| F-24 | Reader menyediakan navigasi bab sebelumnya/berikutnya | W | ✅ |
| F-25 | Reader menyimpan posisi bab terakhir sebagai progres baca | W | ✅ |
| F-26 | Reader menyediakan tombol kembali | W | ✅ |
| F-27 | Membuka bab premium yang belum dibuka memicu dialog pembelian Kakoin | W | ✅ |

### 4.4 Pencarian Lintas Genre
| ID | Kebutuhan | Prioritas | Status |
|---|---|---|---|
| F-30 | Tersedia kolom pencarian dengan tombol hapus isi | W | ✅ |
| F-31 | Pencarian mencocokkan kata kunci pada judul karya | W | ✅ |
| F-32 | Pencarian mencocokkan kata kunci pada nama penulis | W | ✅ |
| F-33 | Hasil dapat difilter berdasarkan 8 genre | W | ✅ |
| F-34 | Hasil dapat difilter berdasarkan kategori Semua/Novel/Komik | W | ✅ |
| F-35 | Hasil diperbarui dinamis tanpa menekan tombol cari | W | ✅ |
| F-36 | Pesan "Karya tidak ditemukan" muncul bila hasil kosong | W | ✅ |
| F-37 | Jumlah karya yang ditemukan ditampilkan | S | ✅ |

### 4.5 Koleksi Karya Tersimpan
| ID | Kebutuhan | Prioritas | Status |
|---|---|---|---|
| F-40 | Pengguna dapat menyimpan karya ke koleksi dari halaman detail | W | ✅ |
| F-41 | Pengguna dapat menghapus karya dari koleksi (detail maupun halaman koleksi) | W | ✅ |
| F-42 | Halaman khusus berisi karya tersimpan, terbaru di atas | W | ✅ |
| F-43 | Data koleksi tetap tersimpan setelah aplikasi ditutup | W | ✅ |
| F-44 | Pengguna dapat membuka kembali karya dari koleksi | W | ✅ |
| F-45 | Halaman koleksi menampilkan keadaan kosong yang informatif | W | ✅ |

### 4.6 Alur Penggunaan Kakoin
| ID | Kebutuhan | Prioritas | Status |
|---|---|---|---|
| F-50 | Halaman Kakoin menampilkan saldo secara menonjol (format ribuan, mis. 1.000.000) | W | ✅ |
| F-51 | Halaman Kakoin menampilkan informasi/edukasi tentang Kakoin | W | ✅ |
| F-52 | Halaman Kakoin menampilkan daftar paket pembelian (simulasi) | W | ✅ |
| F-53 | Halaman Kakoin menampilkan riwayat transaksi (dummy + aksi pengguna) | W | ✅ |
| F-54 | Setiap transaksi simulasi meminta konfirmasi lewat dialog | W | ✅ |
| F-55 | Saldo bertambah saat top-up dan berkurang saat membuka konten premium | W | ✅ |
| F-56 | Sistem menolak pembelian bila saldo tidak cukup dan memberi pesan jelas | W | ✅ |
| F-57 | Bab premium yang sudah dibuka tetap terbuka (tidak dipungut dua kali) | W | ✅ |

### 4.7 Profil & Preferensi
| ID | Kebutuhan | Prioritas | Status |
|---|---|---|---|
| F-60 | Profil menampilkan nama pengguna, avatar inisial, dan statistik ringkas | W | ✅ |
| F-61 | Pengguna dapat mengubah nama tampilan | S | ✅ |
| F-62 | Pengguna dapat mengatur ukuran teks dan tema baca dari profil | S | ✅ |
| F-63 | Profil menampilkan identitas kelompok & versi aplikasi | W | ✅ |
| F-64 | Pengguna dapat mengatur ulang data simulasi (saldo, koleksi, progres) | T | ✅ |

### 4.8 Fitur tambahan v2.0 (23 Desember 2026)
Fitur yang pada v1.0 berstatus "di luar MVP" kini dikerjakan di atas backend PHP + MySQL
(lihat [`backend/README.md`](backend/README.md)).

| ID | Kebutuhan | Prioritas | Status |
|---|---|---|---|
| F-70 | Pengguna dapat mendaftar akun pembaca (nama akun 4–16 karakter huruf kecil/angka/titik/garis bawah, sandi ≥ 6 karakter tanpa spasi) | M | ✅ |
| F-71 | Semua akun masuk lewat satu halaman tanpa memilih peran; peran ditentukan akunnya sendiri — admin otomatis ke dasbor admin, pembaca ke beranda | M | ✅ |
| F-72 | Sandi disimpan sebagai hash bcrypt di server dan tidak pernah dikirim balik ke aplikasi | M | ✅ |
| F-73 | Pembaca dapat mengunggah, mengubah, dan menghapus novel/komik miliknya sendiri beserta babnya ("Karya Saya") | S | ✅ |
| F-74 | Admin mengelola seluruh karya dan seluruh akun (tambah, ubah, nonaktifkan, hapus) lewat dasbor | S | ✅ |
| F-75 | Pembaca memberi ulasan bintang 1–5 + teks (≤ 500 karakter); satu ulasan per akun; penulis tidak dapat menilai karyanya sendiri | S | ✅ |
| F-76 | Komentar per bab (terbaru dahulu, 20 per halaman, ≤ 500 karakter, jeda 5 detik); dapat dihapus oleh penulis komentar, pemilik karya, dan admin | S | ✅ |
| F-77 | Mode tampilan Ikuti sistem / Terang / Gelap, tersimpan di DataStore | C | ✅ |
| F-78 | Ganti kata sandi (memutus sesi perangkat lain) dan lupa kata sandi (kode 6 angka, berlaku 10 menit, maks. 5 percobaan; pengiriman disimulasikan) | S | ✅ |
| F-79 | Sinkronisasi koleksi, progres baca, bab terbuka, saldo, dan riwayat Kakoin per akun; antrean otomatis saat offline | S | ✅ |

### 4.9 Di luar cakupan
Pembayaran nyata (Google Play Billing), notifikasi push, mengikuti penulis, dan unduh bab untuk
dibaca offline.

---

## 5. KEBUTUHAN NONFUNGSIONAL

| ID | Kategori | Kebutuhan | Cara verifikasi |
|---|---|---|---|
| NF-01 | Kinerja | Splash → beranda ≤ 2 detik pada emulator standar | Pengamatan & Maestro |
| NF-02 | Kinerja | Hasil pencarian tampil ≤ 300 ms untuk katalog MVP | Kueri Room terindeks pada kolom `title`, `genre`, `type` |
| NF-03 | Keandalan | Tidak *crash* pada seluruh alur MVP | Uji Maestro seluruh flow |
| NF-04 | Ketersediaan | Membaca katalog, koleksi, dan bab yang sudah disalin tetap berjalan tanpa koneksi internet; masuk akun, ulasan, komentar, dan sinkronisasi memerlukan server | Uji dalam mode pesawat |
| NF-05 | Persistensi | Koleksi, progres, saldo, transaksi bertahan setelah proses dimatikan | Tutup paksa lalu buka kembali |
| NF-06 | Kompatibilitas | Android 7.0 (API 24) hingga API 37 | `minSdk 24`, `targetSdk 37` |
| NF-07 | Responsivitas | Layout rapi pada lebar 320 dp hingga tablet 7" | Grid adaptif, teks `Ellipsis`, cover berukuran relatif |
| NF-08 | Aksesibilitas | Kontras memadai, ukuran teks baca dapat diperbesar, ikon bermakna | Inspeksi manual |
| NF-09 | Kebergunaan | Seluruh tombol memberi umpan balik; aksi destruktif dikonfirmasi | Telusur manual |
| NF-10 | Keterpeliharaan | Lapisan data–repository–ViewModel–UI terpisah; tanpa logika bisnis di Composable | Tinjauan kode |
| NF-11 | Keamanan data | Tanpa izin berbahaya; hanya izin `INTERNET` (dan izin jaringan lokal pada Android 17) untuk menghubungi backend; sandi di-hash bcrypt di server; lalu lintas HTTP biasa hanya untuk demo lokal | `AndroidManifest.xml`, `backend/database/schema.sql` |
| NF-12 | Legalitas aset | Seluruh teks, warna, ikon, ilustrasi orisinal buatan kelompok | Inspeksi `res/` dan `data/seed/` |
| NF-13 | Ukuran | APK debug < 25 MB (hasil aktual ±20,5 MB) | Berkas `app-debug.apk` |
| NF-14 | Testability | Elemen interaktif penting memiliki teks/`contentDescription` stabil | Skrip Maestro |

---

## 6. DAFTAR FITUR UTAMA

1. **Splash Screen** bermerek dengan animasi logo.
2. **Beranda** — sapaan, saldo, banner carousel, pintasan genre, Lanjut Baca, tiga baris kurasi.
3. **Kategori & Genre** — 8 genre dengan jumlah karya dan halaman daftar per genre.
4. **Pencarian** — kata kunci judul/penulis, filter genre, kategori novel/komik, keadaan kosong.
5. **Detail Karya** — metadata lengkap, sinopsis, daftar bab, tombol koleksi, aksi baca kontekstual.
6. **Reader Novel** — gulir teks, ukuran teks, tema baca, navigasi bab, progres tersimpan.
7. **Reader Komik** — panel vertikal prosedural, navigasi bab.
8. **Koleksi** — daftar tersimpan, hapus dengan konfirmasi, buka kembali, keadaan kosong.
9. **Kakoin** — saldo, info, ringkasan, paket top-up, riwayat transaksi, dialog konfirmasi.
10. **Buka Bab Premium** — dialog harga, pengurangan saldo, status terbuka permanen.
11. **Profil** — identitas, statistik, preferensi baca, info kelompok, reset data simulasi.

---

## 7. USER FLOW

### 7.1 Alur utama
```
Splash
  └─> Beranda ──(ketuk kartu karya)──> Detail Karya ──(Mulai Baca)──> Reader
         │                                   │                           │
         │                                   ├──(Simpan)──> Koleksi      ├──(bab berikutnya)
         │                                   │                           └──(kembali)──> Detail
         ├──(tab Jelajah)──> Pencarian ──> Detail Karya
         ├──(tab Koleksi)──> Koleksi ──(ketuk)──> Detail Karya
         ├──(tab Kakoin)──> Kakoin ──(Beli paket)──> Dialog konfirmasi ──> Saldo bertambah
         └──(tab Profil)──> Profil ──> Pengaturan baca / Reset data
```

### 7.2 Alur pencarian lintas genre
```
Tab Jelajah
  ├─ Ketik kata kunci ──> hasil diperbarui tiap ketikan (judul ATAU penulis)
  ├─ Pilih kategori (Semua/Novel/Komik) ──> hasil tersaring
  ├─ Pilih chip genre ──> hasil tersaring ganda (kata kunci × kategori × genre)
  ├─ Hasil kosong ──> "Karya tidak ditemukan" + tombol "Hapus semua filter"
  └─ Ketuk hasil ──> Detail Karya
```

### 7.3 Alur koleksi
```
Detail Karya ──(ikon bookmark)──> tersimpan (ikon terisi + Snackbar "Disimpan ke koleksi")
     │
     └─ Tab Koleksi ──> daftar tersimpan (terbaru di atas)
             ├─(ketuk kartu)──> Detail Karya
             └─(ikon hapus)──> dialog konfirmasi ──> terhapus dari daftar
Aplikasi ditutup & dibuka kembali ──> daftar koleksi tetap sama (tabel `bookmarks` di Room)
```

### 7.4 Alur Kakoin & konten premium
```
A. Top-up simulasi
Tab Kakoin ──> pilih paket (mis. Pembaca Rutin 100+15) ──> dialog "Konfirmasi pembelian"
   ├─ Batal   ──> saldo tidak berubah
   └─ Setuju  ──> saldo += 115, transaksi TOPUP tercatat, Snackbar sukses
       (saldo awal simulasi: 1.000.000 Kakoin)

B. Membuka bab premium
Detail Karya ──> ketuk bab berlabel "Premium" (ikon kunci)
   ├─ Sudah dibuka      ──> langsung masuk Reader
   ├─ Saldo cukup       ──> dialog "Buka bab premium?" berisi rincian saldo sebelum/sesudah
   │       ├─ Batal     ──> tetap di Detail, saldo utuh
   │       └─ Setuju    ──> saldo -= harga, bab tercatat terbuka, transaksi SPEND, masuk Reader
   └─ Saldo tidak cukup ──> dialog "Saldo Kakoin belum cukup" + tombol ke halaman Kakoin
```

### 7.5 Alur reader
```
Reader: [< kembali] [judul bab + posisi] [Aa pengaturan]
   ├─ Geser slider ukuran teks ──> teks langsung berubah & tersimpan di DataStore
   ├─ Pilih tema baca          ──> latar & warna teks berubah
   ├─ Gulir ke bawah           ──> tombol "Sebelumnya" / "Bab N" / "Selesai"
   │      ├─ bab gratis        ──> langsung berpindah, progres tersimpan
   │      └─ bab premium       ──> dialog Kakoin
   └─ Kembali                  ──> balik ke Detail (progres sudah tersimpan)
```

---

## 8. USE CASE

**Aktor:** Pembaca (pengguna yang masuk dengan akun peran User) dan Admin (UC-14 s.d. UC-18). UC-01 s.d. UC-13 berlaku setelah pengguna masuk.

| ID | Use Case | Prasyarat | Alur normal | Alur alternatif / pengecualian | Pascakondisi |
|---|---|---|---|---|---|
| UC-01 | Menjelajah beranda | Aplikasi terbuka | Pengguna menggulir beranda dan melihat banner, genre, serta baris kurasi | Katalog belum terisi → tampil indikator memuat | Pengguna mengetahui karya yang tersedia |
| UC-02 | Mencari karya | Berada di tab Jelajah | Pengguna mengetik kata kunci → sistem menampilkan karya yang cocok pada judul/penulis | Tidak ada yang cocok → pesan "Karya tidak ditemukan" | Hasil pencarian tampil |
| UC-03 | Menyaring berdasarkan genre | Berada di tab Jelajah | Pengguna memilih chip genre → sistem menyaring hasil | Chip dipilih ulang → filter dilepas | Daftar tersaring |
| UC-04 | Melihat detail karya | Ada karya yang dipilih | Sistem menampilkan metadata, sinopsis, dan daftar bab | — | Pengguna siap membaca |
| UC-05 | Membaca novel | Karya bertipe NOVEL dipilih | Sistem membuka reader novel pada bab terpilih | Bab premium belum dibuka → UC-09 | Progres baca diperbarui |
| UC-06 | Membaca komik | Karya bertipe KOMIK dipilih | Sistem membuka reader komik berisi panel vertikal | Bab premium belum dibuka → UC-09 | Progres baca diperbarui |
| UC-07 | Mengatur kenyamanan baca | Reader terbuka | Pengguna mengubah ukuran teks/tema → tampilan berubah seketika | — | Preferensi tersimpan di DataStore |
| UC-08 | Mengelola koleksi | Detail karya terbuka | Pengguna menekan bookmark → karya masuk koleksi | Tekan lagi → karya dikeluarkan | Tabel `bookmarks` diperbarui |
| UC-09 | Membuka bab premium | Bab premium belum dibuka | Dialog harga tampil → pengguna setuju → saldo dipotong → bab terbuka | Saldo kurang → dialog top-up; Batal → tidak ada perubahan | Saldo, transaksi, status bab diperbarui |
| UC-10 | Top-up Kakoin (simulasi) | Berada di halaman Kakoin | Pengguna memilih paket → konfirmasi → saldo bertambah | Batal → tidak ada perubahan | Saldo & riwayat transaksi diperbarui |
| UC-11 | Melihat riwayat transaksi | Berada di halaman Kakoin | Sistem menampilkan transaksi terbaru di atas | Belum ada transaksi → keadaan kosong | — |
| UC-12 | Melanjutkan bacaan | Ada progres baca tersimpan | Pengguna menekan kartu "Lanjut Baca" → reader terbuka pada bab terakhir | Belum ada progres → baris disembunyikan | Pengguna membaca dari posisi terakhir |
| UC-13 | Mengatur ulang data simulasi | Berada di halaman Profil | Tekan "Reset data simulasi" → konfirmasi → saldo, koleksi, progres kembali awal | Batal → tidak ada perubahan | Basis data kembali ke kondisi awal |
| UC-14 | Mendaftar dan masuk | Aplikasi terbuka, belum ada sesi | Pengguna mengisi nama akun dan sandi → sistem memeriksa ke server → peran dibaca dari akun → masuk ke beranda (User) atau dasbor (Admin) | Akun tidak ada / sandi salah / akun dinonaktifkan / server tidak terjangkau → pesan galat spesifik | Sesi tersimpan; data akun disinkronkan |
| UC-15 | Mengunggah dan mengelola karya sendiri | Sudah masuk sebagai User | Profil → Karya Saya → tambah karya → isi data → tambah bab | Data tidak valid → pesan galat; hanya pemilik yang dapat mengubah/menghapus | Karya muncul di katalog |
| UC-16 | Memberi ulasan dan rating | Berada di detail karya milik orang lain | Tulis ulasan → pilih bintang → kirim | Karya sendiri → tombol diganti catatan; ulasan dapat diubah/dihapus | Rating karya diperbarui |
| UC-17 | Berkomentar pada bab | Reader terbuka | Komentar bab ini → tulis → kirim | Terlalu cepat (< 5 detik) → ditolak; > 500 karakter → ditolak | Komentar tampil paling atas |
| UC-18 | Mengelola karya dan akun sebagai Admin | Masuk sebagai Admin | Dasbor → karya/pengguna → ubah, nonaktifkan, atau hapus; moderasi ulasan & komentar | Admin lain tidak dapat dihapus oleh dirinya sendiri | Data server dan lokal diperbarui |
| UC-19 | Mengganti atau memulihkan kata sandi | Sudah masuk / di halaman masuk | Profil → Ganti kata sandi; atau "Lupa kata sandi?" → kode 6 angka → sandi baru | Kode salah 5 kali / kedaluwarsa 10 menit → ditolak | Sesi perangkat lain diputus |

---

## 9. STRUKTUR NAVIGASI APLIKASI

```
NavHost (root)
├── splash                                  [tanpa bottom bar]
├── beranda        — Beranda                [dengan bottom bar]
├── pencarian      — Jelajah/Pencarian      [dengan bottom bar]
├── koleksi        — Koleksi                [dengan bottom bar]
├── kakoin         — Kakoin                 [dengan bottom bar]
├── profil         — Profil                 [dengan bottom bar]
├── kategori                                [tanpa bottom bar]
├── genre/{namaGenre}                       [tanpa bottom bar]
├── detail/{idKarya}                        [tanpa bottom bar]
└── reader/{idKarya}/{nomorBab}             [tanpa bottom bar]
```

* **Rute terpusat:** seluruh alamat rute dan nama argumen dideklarasikan pada objek `Rute`
  (`navigation/Routes.kt`) sehingga Composable tidak pernah menyusun string rute secara manual.
* **Back stack:** perpindahan antar tab memakai `launchSingleTop` + `popUpTo(startDestination)`
  dengan `saveState`/`restoreState`, agar tab tidak menumpuk dan posisi gulir tiap tab terjaga.
* **Perilaku tombol kembali:** Reader → Detail → halaman asal (Beranda/Jelajah/Koleksi).
* Navigasi bawah otomatis disembunyikan pada rute kategori, genre, detail, dan reader.

---

## 10. TEKNOLOGI YANG DIGUNAKAN

| Lapisan | Teknologi | Versi | Alasan pemilihan |
|---|---|---|---|
| Bahasa | Kotlin | 2.2.10 (bawaan AGP) | Wajib; ringkas, aman terhadap null, coroutine bawaan |
| Build | Android Gradle Plugin | 9.4.1 | Versi yang terpasang dan kompatibel dengan Android Studio di komputer pengembang |
| Build | Gradle | 9.6.0 | Minimum yang diminta AGP 9.4.1 |
| UI | Jetpack Compose (BOM 2026.09.00) + Material 3 | — | UI deklaratif, state-driven, mudah dibuat responsif |
| Arsitektur | MVVM + Repository | — | Memisahkan UI, state, dan sumber data |
| State | `StateFlow` + `collectAsStateWithLifecycle` | lifecycle 2.11.0 | Satu sumber kebenaran, sadar daur hidup |
| Navigasi | Navigation Compose | 2.10.2 | Navigasi antarhalaman beserta argumen rute |
| Basis data | Room | 2.8.5 | Katalog, koleksi, transaksi, progres, bab terbuka |
| Anotasi | KSP | 2.2.10-2.0.2 | Pembuat kode Room |
| Preferensi | DataStore Preferences | 1.3.0 | Nama, ukuran teks, tema baca, mode tampilan, saldo Kakoin, token sesi |
| Jaringan | `HttpURLConnection` + `org.json` | bawaan Android | Berbicara dengan REST API tanpa pustaka tambahan |
| Backend | PHP + MySQL (XAMPP) | — | Akun, katalog, ulasan, komentar, sinkronisasi; dapat dicek lewat Postman (`backend/postman`) |
| Pengujian otomatis | Maestro | — | Skenario UI end-to-end berbasis YAML (`.maestro/`) |
| Cermin perangkat | Scrcpy | — | Menampilkan & mengontrol perangkat fisik dari komputer |
| Lingkungan uji | Ruby | — | Prasyarat sebagian alat bantu pengujian Maestro (opsional) |
| Unit/UI test | JUnit 4 (unit, JVM), AndroidX Test + Room in-memory (instrumented) | — | Verifikasi logika transaksi, validasi, katalog, dan kueri pencarian/koleksi |
| Uji backend | `backend/tests/api_smoke_test.php`, koleksi Postman | — | Verifikasi endpoint REST |

### 10.1 Keputusan desain teknis

1. **Tanpa Hilt/Dagger.** Injeksi dilakukan manual melalui `AppContainer` yang dibuat di
   `KaryaKarsaApp`. Untuk ukuran MVP ini, DI manual lebih transparan dan mengurangi risiko build.
2. **Tanpa gambar jaringan maupun aset bitmap.** Cover karya dan panel komik digambar prosedural
   dengan Compose `Canvas` (gradien + pola + judul). Konsekuensinya: ukuran APK ringan dan bebas
   masalah hak cipta aset. (Izin internet baru ditambahkan pada v2.0, hanya untuk memanggil backend.)
3. **Katalog ikut masuk Room.** Data awal ditulis ke basis data saat pertama dijalankan sehingga
   pencarian dan filter benar-benar berjalan sebagai kueri SQL — bukan filter daftar di memori.
4. **Saldo Kakoin di DataStore, riwayat di Room.** Saldo adalah satu nilai yang sering dibaca di
   banyak halaman; riwayat adalah kumpulan baris yang perlu diurutkan dan dikueri.
5. **Bab premium dicatat per bab (`unlocked_chapters`).** Dengan begitu bab yang sudah dibuka tidak
   pernah dipungut dua kali, bahkan setelah aplikasi ditutup.

### 10.2 Struktur paket

```
com.scriptsmiths.karyakarsa
├── KaryaKarsaApp.kt            Application + seeding data awal
├── MainActivity.kt             Satu-satunya Activity
├── di/AppContainer.kt          Injeksi manual
├── data
│   ├── model/Enums.kt          WorkType, Genre, ReaderTheme, TransactionType
│   ├── local/                  Entity, DAO, Converters, AppDatabase
│   ├── prefs/                  UserPreferencesRepository (DataStore)
│   ├── repository/             KaryaRepository, KakoinRepository
│   └── seed/                   Katalog awal + naskah novel & komik
├── navigation/                 Rute, item navigasi bawah, NavHost
└── ui
    ├── theme/                  Warna, tipografi, ukuran
    ├── components/             Cover prosedural, kartu, dialog, panel komik
    ├── AppViewModelProvider.kt Factory seluruh ViewModel
    └── screens/                splash, home, search, category, detail, reader, library, kakoin, profile
```

---

## 11. RENCANA PENGUJIAN (ringkas)

| Flow Maestro | Fokus brief | Berkas |
|---|---|---|
| Navigasi seluruh tab | Pengujian navigasi | `.maestro/01_navigasi.yaml` |
| Pencarian judul, penulis, filter genre, hasil kosong | Pengujian pencarian | `.maestro/02_pencarian.yaml` |
| Simpan, buka, hapus koleksi + persistensi | Pengujian bookmark | `.maestro/03_koleksi.yaml` |
| Reader novel, ukuran teks, pindah bab, reader komik | Pengujian reader mode | `.maestro/04_reader.yaml` |
| Top-up, konfirmasi, buka bab premium, saldo berkurang | Pengujian alur Kakoin | `.maestro/05_kakoin.yaml` |
| Bab premium beruntun & hitungan saldo | Pengujian alur Kakoin | `.maestro/06_premium_beruntun.yaml` |
| Seluruh flow berurutan | Regresi MVP | `.maestro/00_semua.yaml` |

Rincian langkah dan kriteria lulus ada pada `docs/TESTING.md`.

---

## 12. RISIKO & MITIGASI

| Risiko | Dampak | Mitigasi |
|---|---|---|
| Tampilan & aset asli KaryaKarsa tidak dapat diakses langsung | Kemiripan visual tidak 100% | Mengikuti pola UI aplikasi baca modern; warna & ikon orisinal; dijelaskan di README |
| Versi AGP/Gradle berbeda antar komputer | Build gagal | Versi dikunci di `gradle/libs.versions.toml`; prasyarat dicatat di README |
| Pengujian Maestro bergantung pada teks UI | Flow mudah rusak bila teks diubah | Memakai teks stabil dan `contentDescription` yang dinamai konsisten |
| Simulasi transaksi disalahpahami sebagai pembayaran nyata | Kesalahpahaman penguji | Label "Simulasi" eksplisit di halaman Kakoin dan di setiap dialog konfirmasi |
| Skema basis data berubah saat pengembangan | Data lama tidak kompatibel | `fallbackToDestructiveMigration` pada tahap MVP; versi skema diekspor ke `app/schemas` |
