# Test Case UAT — KARYAKARSA FAZTIK

Aplikasi : KARYAKARSA FAZTIK (Android, Kotlin + Jetpack Compose, backend PHP + MySQL)
Paket    : `com.scriptsmiths.karyakarsa` v1.0
Lingkungan uji : emulator Android 17 (API 37, 1080×2400), backend `http://10.0.2.2:3001` → Apache + MariaDB lokal
Tanggal  : 25 Desember 2026

## Cara membaca dokumen ini

Setiap test case memuat: **ID**, **fitur**, **skenario**, **jenis** (Positif = jalur berhasil, Negatif = jalur gagal/penolakan),
**langkah**, **hasil yang diharapkan**, dan **sumber eksekusi** (bagaimana test case itu dijalankan).
Hasil aktual dan status PASS/FAIL ada di [`Hasil_Testing.md`](Hasil_Testing.md).

**Sumber eksekusi**

| Kode | Arti |
|---|---|
| `M07` … `M14` | Skenario Maestro bernomor itu, berkas di `../02_Maestro_Automation_Testing/flows/` |
| `API` | Uji backend `backend/tests/api_smoke_test.php` (permintaan HTTP langsung ke server) |
| `UNIT` | Unit test JVM (`./gradlew testDebugUnitTest`) |
| `LOG` | Pemeriksaan logcat selama sesi uji |

Seluruh langkah UI dijalankan pada emulator melalui skrip langkah (Maestro), bukan diketuk tangan. Setiap
langkah punya assertion pada teks yang tampil, dan titik pemeriksaan penting diabadikan sebagai screenshot.
Dokumen ini ditulis agar langkahnya juga bisa diulang secara manual oleh penguji.

Prasyarat umum: Apache + MySQL menyala; aplikasi terpasang; akun bawaan `faztik/faztik123` (pembaca) dan
`admin/admin123` (admin). Skenario yang butuh akun bersih mendaftarkan akun `uji<angka>` baru (sandi `sandi12345`).

---

## 1. Autentikasi dan Akun

| ID | Skenario | Jenis | Langkah | Hasil yang diharapkan | Sumber |
|---|---|---|---|---|---|
| TC-AUTH-01 | Masuk dengan akun pembaca valid | Positif | Isi `faztik` / `faztik123` → Masuk | Beranda pembaca tampil ("Jelajahi Genre") | M07 |
| TC-AUTH-02 | Masuk dengan formulir kosong | Negatif | Tekan Masuk tanpa isian | Pesan "Nama akun belum diisi" | M07 |
| TC-AUTH-03 | Masuk dengan sandi kosong | Negatif | Isi nama akun saja → Masuk | Pesan "Kata sandi belum diisi" | M07 |
| TC-AUTH-04 | Masuk dengan sandi salah | Negatif | `faztik` + sandi salah → Masuk | Pesan "Kata sandi salah" | M07 |
| TC-AUTH-05 | Masuk dengan akun tidak terdaftar | Negatif | `tidakada99` → Masuk | Pesan "Nama akun tidak terdaftar" | M07 |
| TC-AUTH-06 | Daftar dengan nama akun terlalu pendek | Negatif | Daftar akun pembaca, nama akun `abc` | Pesan "Nama akun minimal 4 karakter" | M07 |
| TC-AUTH-07 | Daftar akun pembaca baru | Positif | Isi nama tampilan, nama akun unik, sandi → Daftar & Masuk | Masuk otomatis, beranda tampil | M07 + sub-flow pendaftaran di semua skenario |
| TC-AUTH-08 | Sesi bertahan setelah aplikasi ditutup | Positif | Masuk → tutup paksa → buka lagi | Langsung ke beranda tanpa masuk ulang | M07 |
| TC-AUTH-09 | Keluar dari akun | Positif | Profil → Keluar dari akun → Keluar | Kembali ke halaman masuk | M07 |
| TC-AUTH-10 | Akun admin diarahkan ke dasbor admin | Positif | Masuk `admin` / `admin123` | "Mode Admin" dan "Ringkasan Data" tampil; beranda pembaca tidak | M07 |
| TC-AUTH-11 | Ganti sandi — sandi lama salah | Negatif | Profil → Ganti kata sandi, isi sandi lama salah | Pesan "Kata sandi lama salah" | M11 |
| TC-AUTH-12 | Ganti sandi — konfirmasi tidak sama | Negatif | Sandi baru ≠ ulangan | Pesan "Kata sandi baru dan konfirmasinya tidak sama" | M11 |
| TC-AUTH-13 | Ganti sandi — sandi baru terlalu pendek | Negatif | Sandi baru `abc` | Pesan kesalahan validasi tampil, dialog tetap terbuka | M11 |
| TC-AUTH-14 | Ganti sandi berhasil | Positif | Isian benar → Simpan → keluar → masuk | Dialog menutup; sandi lama ditolak, sandi baru diterima | M11 |
| TC-AUTH-15 | Lupa sandi — akun tidak terdaftar | Negatif | Lupa kata sandi? → `tidakada99` → Minta kode | Pesan "tidak terdaftar" | M12 |
| TC-AUTH-16 | Lupa sandi — akun admin ditolak | Negatif | Nama akun `admin` → Minta kode | "Akun admin tidak dapat memakai fitur ini…" | M12 |
| TC-AUTH-17 | Lupa sandi — kode pemulihan salah | Negatif | Kode `000000` + sandi baru → Simpan | Pesan "Kode salah…" | M12 |
| TC-AUTH-18 | Lupa sandi berhasil | Positif | Minta kode (mode simulasi menampilkan kode) → kode benar + sandi baru | "Kata sandi berhasil diganti"; masuk dengan sandi baru berhasil | M12 |
| TC-AUTH-19 | Kode pemulihan salah 5 kali dibatalkan | Negatif | 5 kode salah beruntun (API) | Percobaan ke-5 → 429 `TOO_MANY_ATTEMPTS` | API |
| TC-AUTH-20 | Permintaan kode < 60 detik ditolak | Negatif | Minta kode dua kali berturut-turut (API) | 429 `TOO_FAST` | API |

## 2. Navigasi

| ID | Skenario | Jenis | Langkah | Hasil yang diharapkan | Sumber |
|---|---|---|---|---|---|
| TC-NAV-01 | Lima tab navigasi bawah | Positif | Beranda → Jelajah → Koleksi → Kakoin → Profil | Tiap halaman terbuka dengan judul/isi yang benar | M01 |
| TC-NAV-02 | Halaman kategori dan tombol kembali | Positif | Beranda → "Semua kategori" → Kembali | "Kategori & Genre" tampil (8 genre), kembali ke beranda | M01 |

## 3. Pencarian dan Filter

| ID | Skenario | Jenis | Langkah | Hasil yang diharapkan | Sumber |
|---|---|---|---|---|---|
| TC-CARI-01 | Cari berdasarkan judul | Positif | Jelajah → ketik "Senja di Ujung" | "Senja di Ujung Tangga" dan "1 karya ditemukan" | M02 |
| TC-CARI-02 | Cari berdasarkan nama penulis | Positif | Ketik "Rasendriya" | "Detektif Kampus" oleh "Hanif Rasendriya" | M02 |
| TC-CARI-03 | Hasil pencarian kosong | Negatif | Ketik "qwerty tidak ada" | "Karya tidak ditemukan" + tombol "Hapus semua filter" | M02 |
| TC-CARI-04 | Filter kategori Novel / Komik | Positif | Tekan chip Novel lalu Komik | Daftar menyesuaikan kategori | M02 |
| TC-CARI-05 | Filter genre digabung kategori | Positif | Komik + genre Horror | Hanya komik Horror ("Lorong Belakang Sekolah") | M02 |
| TC-CARI-06 | Melepas filter genre | Positif | Tekan chip Horror lagi | Daftar kembali penuh ("Garuda Senja" muncul) | M02 |
| TC-CARI-07 | Membuka hasil pencarian | Positif | Tekan satu hasil | Halaman detail terbuka ("Daftar Bab (4)") | M02 |

## 4. Reader Novel dan Komik

| ID | Skenario | Jenis | Langkah | Hasil yang diharapkan | Sumber |
|---|---|---|---|---|---|
| TC-READ-01 | Membuka reader novel | Positif | Detail → Mulai Baca | Bab 1 tampil beserta judul bab di bilah atas | M04 |
| TC-READ-02 | Pengaturan baca (ukuran dan tema) | Positif | Ikon pengaturan → pilih tema Sepia | Lembar pengaturan tampil; tema berubah, reader tetap normal | M04 |
| TC-READ-03 | Pindah ke bab berikutnya (gratis) | Positif | "Bab berikutnya" | Bab 2 dari 4 tampil | M04 |
| TC-READ-04 | Bab premium memicu dialog | Negatif | "Bab berikutnya" menuju bab 3 | Dialog "Bab premium" tampil; Batal tetap di bab 2 | M04 |
| TC-READ-05 | Progres baca tersimpan | Positif | Kembali ke detail → beranda | Tombol "Lanjut Bab 2"; kartu "Lanjut Baca" di beranda | M04 |
| TC-READ-06 | Reader komik | Positif | Buka komik → Mulai Baca → gulir | Panel berlabel PANEL 1 … PANEL 3 | M04 |

## 5. Koleksi (Bookmark)

| ID | Skenario | Jenis | Langkah | Hasil yang diharapkan | Sumber |
|---|---|---|---|---|---|
| TC-KOL-01 | Koleksi awal kosong | Positif | Tab Koleksi pada akun baru | "Koleksi masih kosong" | M03 |
| TC-KOL-02 | Simpan karya ke koleksi | Positif | Detail → ikon simpan | "Disimpan ke koleksi"; karya muncul di tab Koleksi, "1 karya tersimpan" | M03 |
| TC-KOL-03 | Koleksi bertahan setelah aplikasi ditutup | Positif | Tutup paksa → buka lagi → tab Koleksi | Karya masih ada | M03 |
| TC-KOL-04 | Batal menghapus dari koleksi | Negatif | Ikon hapus → Batal | Dialog "Hapus dari koleksi?" tampil; karya tetap ada | M03 |
| TC-KOL-05 | Hapus dari koleksi | Positif | Ikon hapus → Hapus | Karya hilang; "Koleksi masih kosong" | M03 |

## 6. Kakoin (Simulasi Transaksi)

| ID | Skenario | Jenis | Langkah | Hasil yang diharapkan | Sumber |
|---|---|---|---|---|---|
| TC-KAK-01 | Saldo awal akun baru | Positif | Tab Kakoin | Saldo 1.000.000 | M05 |
| TC-KAK-02 | Batal membeli paket | Negatif | Paket "Coba Dulu" → Batal | Dialog "Konfirmasi pembelian" dengan "Saldo setelah transaksi"; saldo tetap | M05 |
| TC-KAK-03 | Beli paket | Positif | Paket → Beli sekarang | Saldo 1.000.020; riwayat "Pembelian paket Coba Dulu (simulasi)" | M05 |
| TC-KAK-04 | Batal membuka bab premium | Negatif | Bab premium → Batal | Saldo tidak berubah | M05 |
| TC-KAK-05 | Membuka bab premium | Positif | Bab premium → "Buka dengan 20 Kakoin" | Reader terbuka; saldo −20; riwayat tercatat | M05 |
| TC-KAK-06 | Bab terbuka tidak dipungut dua kali | Positif | Buka bab yang sama lagi | Langsung masuk reader tanpa dialog | M05, M06 |
| TC-KAK-07 | Enam pembukaan beruntun | Positif | Buka 6 bab premium dari 3 novel | Saldo akhir 999.880; total keluar −150 (30 contoh + 120) | M06 |
| TC-KAK-08 | Saldo tidak mencukupi | Negatif | Buka bab premium dengan saldo < harga | `InsufficientFunds`; saldo dan bab terbuka tidak berubah | UNIT |

## 7. Ulasan dan Komentar

| ID | Skenario | Jenis | Langkah | Hasil yang diharapkan | Sumber |
|---|---|---|---|---|---|
| TC-ULA-01 | Kirim ulasan tanpa bintang | Negatif | Tulis ulasan → Kirim tanpa memilih bintang | Pesan kesalahan tampil, dialog tetap terbuka | M08 |
| TC-ULA-02 | Tulis ulasan | Positif | 4 bintang + teks → Kirim | Kartu "Ulasanmu" tampil dengan teks | M08 |
| TC-ULA-03 | Ubah ulasan | Positif | "Ubah ulasanku" → 5 bintang | Ulasan terbarui | M08 |
| TC-ULA-04 | Hapus ulasan sendiri | Positif | "Hapus ulasanku" → Hapus | "Ulasanmu" hilang; tombol "Tulis ulasan" kembali | M08 |
| TC-ULA-05 | Penulis menilai karya sendiri | Negatif | Pemilik karya mengirim ulasan (API) | 403 `OWN_WORK` | API |
| TC-ULA-06 | Admin memoderasi ulasan | Positif | Admin menghapus ulasan orang (API) | 200; rating karya kembali | API |
| TC-KOM-01 | Lembar komentar kosong | Positif | Reader → "Komentar bab ini" | "Komentar · Bab 1" dan "Belum ada komentar" | M09 |
| TC-KOM-02 | Kirim komentar | Positif | Tulis → kirim | Komentar muncul; judul "Komentar · Bab 1 (1)" | M09 |
| TC-KOM-03 | Hapus komentar sendiri | Positif | Ikon hapus pada komentar sendiri | Komentar hilang, "Belum ada komentar" | M09 |
| TC-KOM-04 | Komentar kedua < 5 detik | Negatif | Dua komentar beruntun (API) | 429 `TOO_FAST` | API |
| TC-KOM-05 | Hapus komentar orang lain oleh non-pemilik | Negatif | Akun biasa menghapus komentar orang (API) | 403 | API |

## 8. Karya Saya (Unggah Karya Pembaca)

| ID | Skenario | Jenis | Langkah | Hasil yang diharapkan | Sumber |
|---|---|---|---|---|---|
| TC-KS-01 | Daftar karya kosong | Positif | Profil → Karya Saya pada akun baru | "Belum ada karya yang diunggah", "0 karya - 0 bab" | M10 |
| TC-KS-02 | Unggah dengan formulir kosong | Negatif | Tombol Unggah Karya tanpa isian | Pesan "Judul belum diisi" | M10 |
| TC-KS-03 | Unggah karya valid | Positif | Isi judul, penulis, sinopsis (≥ 40 karakter) → Unggah | Karya tampil di daftar Karya Saya | M10 |
| TC-KS-04 | Tambah bab | Positif | Kelola bab → Tambah bab → judul + isi (≥ 120 karakter) → Simpan | "Bab 1 Bab Uji Satu" tampil di daftar bab | M10 |
| TC-KS-05 | Batal menghapus karya | Negatif | Hapus → Batal | Dialog "Hapus karya ini?"; karya tetap ada | M10 |
| TC-KS-06 | Hapus karya | Positif | Hapus → Hapus | "Belum ada karya yang diunggah" | M10 |

## 9. Profil, Tema, dan Reset Data

| ID | Skenario | Jenis | Langkah | Hasil yang diharapkan | Sumber |
|---|---|---|---|---|---|
| TC-PRO-01 | Ubah nama tampilan | Positif | Ikon pensil → nama baru → Simpan | Nama baru tampil di Profil | M13 |
| TC-PRO-02 | Mode gelap | Positif | Profil → Tampilan → Gelap | Seluruh aplikasi berlatar gelap | M13 |
| TC-PRO-03 | Mode gelap bertahan | Positif | Tutup aplikasi → buka lagi | Tema tetap gelap | M13 |
| TC-PRO-04 | Kembali ke mode terang | Positif | Pilih Terang | Tampilan terang | M13 |
| TC-PRO-05 | Batal reset data simulasi | Negatif | Reset data simulasi → Batal | Koleksi tetap ada | M13 |
| TC-PRO-06 | Reset data simulasi | Positif | Reset data simulasi → Reset | Koleksi kosong | M13 |

## 10. Admin

| ID | Skenario | Jenis | Langkah | Hasil yang diharapkan | Sumber |
|---|---|---|---|---|---|
| TC-ADM-01 | Dasbor admin | Positif | Masuk `admin` | "Mode Admin", "Ringkasan Data", kartu statistik "Total karya" | M14 |
| TC-ADM-02 | Tambah akun | Positif | Pengguna → Tambah akun → isi → Simpan | Akun baru tampil di daftar | M14 |
| TC-ADM-03 | Tambah akun dengan nama sama | Negatif | Ulangi dengan nama akun yang sama | Ditolak dengan pesan kesalahan | M14 |
| TC-ADM-04 | Cari akun | Positif | Ketik nama akun di kolom pencarian | Hanya akun itu tampil | M14 |
| TC-ADM-05 | Batal hapus akun | Negatif | Hapus akun → Batal | Dialog "Hapus akun …?"; akun tetap ada | M14 |
| TC-ADM-06 | Hapus akun | Positif | Hapus akun → Hapus | Akun hilang dari daftar | M14 |
| TC-ADM-07 | Kelola karya: cari karya | Positif | Tab Karya → cari "Naga" | "Naga Kecil di Atap" tampil | M14 |
| TC-ADM-08 | Keluar dari mode admin | Positif | Dasbor → Keluar dari admin → Keluar | Halaman masuk tampil | M14 |

## 11. Sinkronisasi Data Akun (backend)

| ID | Skenario | Jenis | Langkah | Hasil yang diharapkan | Sumber |
|---|---|---|---|---|---|
| TC-SYN-01 | Simpan dan baca ulang state akun | Positif | PUT lalu GET `/state` (API) | Data identik | API |
| TC-SYN-02 | State tidak valid ditolak | Negatif | PUT dengan bookmark/progres/transaksi salah tipe, >1000 bookmark, >300 transaksi, >1 MB, JSON rusak | 422 / 400 dan data lama utuh | API |

## 12. Keandalan

| ID | Skenario | Jenis | Langkah | Hasil yang diharapkan | Sumber |
|---|---|---|---|---|---|
| TC-REL-01 | Tidak ada crash selama seluruh sesi uji | Positif | Periksa logcat setelah semua skenario | Tidak ada `FATAL EXCEPTION` untuk paket aplikasi | LOG |
| TC-REL-02 | Unit test logika bisnis | Positif | `./gradlew testDebugUnitTest` | Seluruh unit test lulus | UNIT |
| TC-REL-03 | Respons aplikasi saat database server tidak tersedia | Negatif | Hentikan MySQL → Daftar akun pembaca → Daftar & Masuk | Pesan umum yang ramah, tanpa detail teknis server (SQLSTATE, host, port) | Pengamatan pada run M02 saat MySQL berhenti (ENV-01) |

## Yang tidak diuji pada putaran ini

| Hal | Alasan |
|---|---|
| Sinkronisasi saat mode pesawat (antrean "Menunggu terkirim") lewat layar | Tidak dijalankan di putaran ini demi waktu; logika server tercakup TC-SYN-01/02 |
| Rotasi layar | Tidak dijalankan di putaran ini |
| Aplikasi pada perangkat fisik | Hanya emulator yang tersedia |
