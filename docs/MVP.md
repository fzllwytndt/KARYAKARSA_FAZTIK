# MINIMUM VIABLE PRODUCT (MVP)
## KARYAKARSA FAZTIK (KaryaKarsa Clone) — Kelompok 10 ScriptSmiths

Dokumen ini merinci cakupan MVP sesuai bagian 8 pada brief proyek, status implementasinya,
dan hasil verifikasi langsung di emulator Android.

**Tanggal verifikasi:** 19 November 2026
**Perangkat uji:** Emulator Android 17 (API 37), resolusi 720×1280, density 320 dpi
**Hasil build:** `./gradlew assembleDebug` → BUILD SUCCESSFUL
**Berkas APK:** `app/build/outputs/apk/debug/KARYAKARSA-FAZTIK-debug.apk` (±20,5 MB)
**Nama aplikasi di peluncur:** KARYAKARSA FAZTIK

---

## 1. Daftar MVP yang Diminta Brief

| No | Fitur MVP (brief bagian 8) | Status | Bukti / catatan |
|---|---|---|---|
| 1 | Halaman Splash Screen | ✅ Selesai | Lambang "KK" beranimasi 1,6 detik lalu otomatis masuk beranda |
| 2 | Halaman Beranda | ✅ Selesai | Sapaan + saldo, banner sorotan geser, pintasan genre, Lanjut Baca, 3 baris kurasi |
| 3 | Halaman Kategori dan Genre | ✅ Selesai | Grid 8 genre beserta jumlah karya; tiap genre membuka daftar karyanya |
| 4 | Fitur Pencarian | ✅ Selesai | Judul & penulis, filter genre, filter kategori, keadaan kosong |
| 5 | Halaman Detail Novel atau Komik | ✅ Selesai | Cover, metadata, rating, pembaca, sinopsis lipat, daftar bab |
| 6 | Fitur Reader Mode | ✅ Selesai | Reader novel (teks + pengaturan) dan reader komik (panel vertikal) |
| 7 | Fitur Bookmark atau Koleksi | ✅ Selesai | Simpan/hapus + halaman koleksi + bertahan setelah aplikasi ditutup |
| 8 | Halaman Profil Pengguna | ✅ Selesai | Avatar inisial, statistik, pengaturan baca, identitas kelompok |
| 9 | Halaman Kakoin | ✅ Selesai | Saldo, ringkasan, info, 4 paket, riwayat transaksi |
| 10 | Simulasi Transaksi Kakoin | ✅ Selesai | Dialog konfirmasi, saldo bertambah/berkurang, riwayat tercatat |

**Kesimpulan: 10 dari 10 fitur MVP selesai dan dapat dijalankan.**

---

## 2. Bukti Verifikasi di Emulator

Seluruh poin di bawah ini diuji langsung pada emulator, bukan sekadar hasil build.

| # | Yang diuji | Hasil | Tangkapan layar |
|---|---|---|---|
| 1 | Aplikasi dibuka tanpa *crash* | ✅ Tidak ada `FATAL EXCEPTION` di logcat | `../screenshot/01_beranda.png` |
| 2 | Splash → beranda otomatis | ✅ Berpindah sendiri < 2 detik | — |
| 3 | Beranda tampil lengkap | ✅ Banner, genre, baris kurasi tampil | `../screenshot/01_beranda.png` |
| 4 | Navigasi lima tab | ✅ Semua tab berpindah dengan benar | — |
| 5 | Pencarian berdasarkan penulis | ✅ Kata kunci "ase" menemukan "Detektif Kampus" (penulis Hanif Ras**ase**ndriya) | `../screenshot/02_pencarian.png` |
| 6 | Hasil pencarian kosong | ✅ Tampil "Karya tidak ditemukan" + tombol hapus filter | `../screenshot/12_hasil_kosong.png` |
| 7 | Detail karya | ✅ Metadata, sinopsis, tombol aksi tampil benar | `../screenshot/03_detail_karya.png` |
| 8 | Daftar bab & status premium | ✅ Bab 1–3 gratis, bab 4 "Premium · 15 Kakoin" berikon gembok | `../screenshot/04_daftar_bab.png` |
| 9 | Reader novel | ✅ Teks bab tampil dan dapat digulir | `../screenshot/05_reader_novel.png` |
| 10 | Pengaturan baca | ✅ Slider ukuran teks + 3 tema baca | `../screenshot/06_pengaturan_baca.png` |
| 11 | Reader komik | ✅ Panel prosedural vertikal + keterangan panel | `../screenshot/07_reader_komik.png` |
| 12 | Dialog konfirmasi bab premium | ✅ Menampilkan saldo sebelum dan sesudah transaksi | `../screenshot/08_dialog_premium.png` |
| 13 | Saldo berkurang setelah transaksi | ✅ Saldo terpotong sesuai harga bab, "Bab terbuka: 1" | `../screenshot/10_kakoin.png` |
| 14 | Riwayat transaksi tercatat | ✅ "Buka bab premium: Detektif Kampus — Bab 4, −15" | `../screenshot/11_paket_riwayat.png` |
| 15 | Bookmark | ✅ Ikon terisi + Snackbar "Disimpan ke koleksi" | — |
| 16 | **Persistensi data** | ✅ Setelah `am force-stop` lalu dibuka lagi: saldo, koleksi, dan "Lanjut Baca" tetap sama | `../screenshot/01_beranda.png` |
| 17 | Profil | ✅ Nama, inisial avatar, statistik (0 tersimpan / 1 dibaca / 1 bab terbuka) | `../screenshot/09_profil.png` |
| 18 | Paket Kakoin | ✅ 4 paket dengan bonus dan label harga | `../screenshot/11_paket_riwayat.png` |
| 19 | Reset data simulasi | ✅ Setelah reset: koleksi 0, progres 0, bab terbuka 0, transaksi kembali 4 baris contoh, katalog tetap 14 karya / 56 bab | — |
| 20 | Perbaikan dari sesi pengujian | ✅ Tiga cacat ditemukan & diperbaiki: teks pencarian teracak saat diketik cepat, keadaan kosong terpotong di layar pendek, label paket menimpa harga | — |
| 21 | Nama aplikasi & saldo baru | ✅ Peluncur menampilkan "KARYAKARSA FAZTIK"; saldo awal 1.000.000 Kakoin tampil berformat ribuan | — |

---

## 3. Isi Katalog MVP

| Jenis | Jumlah | Bab per karya | Bab premium |
|---|---|---|---|
| Novel | 7 | 4 | Bab 3 & 4 (20 Kakoin per bab) |
| Komik | 7 | 4 | Bab 4 (15 Kakoin) |
| **Total** | **14 karya** | **56 bab** | **28 bab premium** |

Sebaran genre (seluruh 8 genre terpakai):

| Genre | Novel | Komik |
|---|---|---|
| Romance | Senja di Ujung Tangga | Bunga di Halte 7 |
| Fantasy | Penjaga Gerbang Arunika | Naga Kecil di Atap |
| Action | — | Garuda Senja |
| Comedy | Tuan Kucing dan Tetangga Barunya | Kedai Mie Dimensi |
| Horror | Rumah Nomor Tiga Belas | Lorong Belakang Sekolah |
| Mystery | Kode Sunyi Kota Lama | Detektif Kampus |
| Drama | Kelas Terakhir Pak Wiryo | — |
| Slice of Life | Kopi, Hujan, dan Skripsi | Hari Libur Si Bumi |

Nilai awal simulasi:
* Saldo Kakoin pengguna baru: **1.000.000** (ditampilkan dengan pemisah ribuan)
* Riwayat transaksi contoh: **4 baris** (bonus, top-up, dua penggunaan)
* Paket pembelian: **4 paket** (20, 50+5, 100+15, 250+50 Kakoin)

---

## 4. Di Luar Cakupan MVP

Fitur berikut sengaja tidak dikerjakan karena berada di luar brief MVP:

* Pembayaran sungguhan (Google Play Billing)
* Notifikasi push
* Mengikuti penulis dan halaman profil penulis
* Unduh bab untuk dibaca offline

### Sudah ditambahkan setelah MVP (23 Desember 2026)

Fitur yang semula masuk daftar di atas, kini dikerjakan di atas backend PHP + MySQL:

| Fitur | Ringkasan |
|---|---|
| Login, registrasi, peran Admin, dan unggah karya | Akun di MySQL, sandi di-hash bcrypt, token sesi; pembaca dapat mengunggah novel/komik sendiri |
| Ulasan dan rating pembaca | Bintang 1–5 + teks per karya, satu ulasan per akun, ringkasan sebaran bintang; rating karya dicampur dengan rating awal |
| Komentar per bab | Komentar terbaru dulu, paginasi, hapus oleh penulis komentar / pemilik karya / admin, batas laju 5 detik |
| Mode gelap penuh | Pilihan Ikuti sistem / Terang / Gelap di Profil (dan tombol di dasbor admin), tersimpan di DataStore |
| Ganti dan lupa kata sandi | Ganti sandi memutus sesi perangkat lain; lupa sandi memakai kode 6 angka berumur 10 menit (pengiriman disimulasikan) |
| Sinkronisasi antarperangkat | Koleksi, progres baca, bab terbuka, saldo, dan riwayat Kakoin per akun; antrean otomatis saat offline |

---

## 5. Hal yang Belum Dapat Dijalankan di Komputer Pengembangan

| Hal | Keterangan | Alternatif yang sudah disiapkan |
|---|---|---|
| Menjalankan Maestro | Sudah dijalankan pada 25 Desember 2026 (Maestro 2.14.0, emulator API 37) | Hasil per skenario ada di `docs/TESTING.md` bagian 5; Maestro tidak tersedia lewat `winget`, dipasang dari `maestro.zip` rilis resmi |
| Dialog "saldo tidak cukup" | Saldo awal simulasi 1.000.000 Kakoin, sehingga sulit dihabiskan lewat UI | Logikanya tetap ada di `KakoinRepository`; cara mengujinya dijelaskan pada `docs/TESTING.md` TC-12 |
| Scrcpy | Belum terpasang | Perintah penggunaan didokumentasikan di README bagian 5 |
| Ruby | Belum terpasang | Hanya dibutuhkan sebagian alat bantu Maestro; tidak dipakai aplikasi |
| Pengujian pada perangkat fisik | Tidak ada perangkat terhubung saat pengembangan | Sudah diuji penuh pada emulator API 37; `minSdk 24` menjaga kompatibilitas perangkat lama |
