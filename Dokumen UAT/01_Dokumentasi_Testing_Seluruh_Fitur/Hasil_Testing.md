# Hasil Testing UAT — KARYAKARSA FAZTIK

Tanggal uji : 25 Desember 2026
Lingkungan  : emulator Android 17 (API 37, 1080×2400), backend PHP + MariaDB lokal, Maestro 2.14.0
Rincian test case : [`Test_Case.md`](Test_Case.md) · Temuan : [`Bug_Report.md`](Bug_Report.md)

## Ringkasan

| Status | Jumlah |
|---|---|
| PASS | 83 |
| FAIL | 1 |
| TIDAK DIUJI | 0 |
| **Total test case** | **84** |

| Jenis | PASS | FAIL |
|---|---|---|
| Positif | 54 | 0 |
| Negatif | 29 | 1 |

**Cara eksekusi.** Langkah antarmuka dijalankan di emulator lewat skrip langkah Maestro (bukan diketuk tangan); tiap langkah punya assertion pada teks layar, dan titik penting diabadikan sebagai screenshot (`../02_Maestro_Automation_Testing/Screenshot/`). Kasus yang butuh kendali waktu atau peran lain dijalankan lewat uji API; logika bisnis lewat unit test; stabilitas lewat logcat. Status PASS hanya diberikan bila langkah dan assertion terkait benar-benar dijalankan dan lulus pada putaran ini; tidak ada status yang disalin dari dokumen pengujian sebelumnya.

**Catatan jujur tentang cakupan.** Perubahan warna tema baca (TC-READ-02) dan keadaan kosong awal komentar (TC-KOM-01) tidak punya assertion tersendiri; keterbatasannya tertulis pada kolom bukti. Sinkronisasi saat mode pesawat dan rotasi layar tidak diuji (lihat bagian akhir).


## Autentikasi dan Akun

| ID | Skenario | Jenis | Hasil aktual | Status | Bukti |
|---|---|---|---|---|---|
| TC-AUTH-01 | Masuk dengan akun pembaca valid | Positif | Setelah masuk `faztik`, beranda pembaca tampil ("Jelajahi Genre"). | **PASS** | Maestro 07, langkah 6 |
| TC-AUTH-02 | Masuk dengan formulir kosong | Negatif | Pesan "Nama akun belum diisi" tampil. | **PASS** | Maestro 07 |
| TC-AUTH-03 | Masuk dengan sandi kosong | Negatif | Pesan "Kata sandi belum diisi" tampil. | **PASS** | Maestro 07 |
| TC-AUTH-04 | Masuk dengan sandi salah | Negatif | Pesan "Kata sandi salah" tampil. | **PASS** | Maestro 07 |
| TC-AUTH-05 | Masuk dengan akun tidak terdaftar | Negatif | Pesan "Nama akun tidak terdaftar" tampil. | **PASS** | Maestro 07 |
| TC-AUTH-06 | Daftar dengan nama akun terlalu pendek | Negatif | Pesan "Nama akun minimal 4 karakter" tampil; kembali ke halaman masuk berfungsi. | **PASS** | Maestro 07 |
| TC-AUTH-07 | Daftar akun pembaca baru | Positif | Akun `uji<angka>` terdaftar dan langsung masuk ke beranda pada setiap skenario. | **PASS** | Maestro 07 dan sub-flow `_daftar_baru` di 13 skenario lain |
| TC-AUTH-08 | Sesi bertahan setelah aplikasi ditutup | Positif | Setelah aplikasi ditutup dan dibuka lagi, beranda langsung tampil tanpa masuk ulang. | **PASS** | Maestro 07 |
| TC-AUTH-09 | Keluar dari akun | Positif | Dialog "Keluar dari akun ini?" tampil; setelah Keluar, halaman "Selamat datang" tampil. | **PASS** | Maestro 07 |
| TC-AUTH-10 | Akun admin diarahkan ke dasbor admin | Positif | "Mode Admin" dan "Ringkasan Data" tampil; "Jelajahi Genre" tidak tampil. | **PASS** | Maestro 07 |
| TC-AUTH-11 | Ganti sandi — sandi lama salah | Negatif | Pesan "Kata sandi lama salah" tampil. | **PASS** | Maestro 11; `11-01_sandi_lama_salah.png` |
| TC-AUTH-12 | Ganti sandi — konfirmasi tidak sama | Negatif | Pesan "Kata sandi baru dan konfirmasinya tidak sama" tampil. | **PASS** | Maestro 11; `11-02_konfirmasi_beda.png` |
| TC-AUTH-13 | Ganti sandi — sandi baru terlalu pendek | Negatif | Pesan kesalahan validasi tampil dan dialog tetap terbuka (isian bisa diperbaiki). | **PASS** | Maestro 11; `11-03_sandi_pendek.png` |
| TC-AUTH-14 | Ganti sandi berhasil | Positif | Dialog menutup. Masuk dengan sandi lama menampilkan "Kata sandi salah"; sandi baru diterima dan beranda tampil. | **PASS** | Maestro 11; `11-05`, `11-06`. TMN-03 (ketukan pertama "Keluar dari akun" setelah ganti sandi) diperbaiki; diuji ulang 30 Des 2026 tanpa retry, satu ketukan cukup |
| TC-AUTH-15 | Lupa sandi — akun tidak terdaftar | Negatif | Pesan berisi "tidak terdaftar" tampil. | **PASS** | Maestro 12; `12-01_akun_tidak_terdaftar.png` |
| TC-AUTH-16 | Lupa sandi — akun admin ditolak | Negatif | Pesan "Akun admin tidak dapat memakai fitur ini…" tampil. | **PASS** | Maestro 12; `12-02_admin_ditolak.png` |
| TC-AUTH-17 | Lupa sandi — kode pemulihan salah | Negatif | Pesan "Kode salah, sisa percobaan 4" tampil. | **PASS** | Maestro 12; `12-04_kode_salah.png` |
| TC-AUTH-18 | Lupa sandi berhasil | Positif | Kartu "Mode simulasi" menampilkan kode 6 angka; dengan kode itu "Kata sandi berhasil diganti" tampil dan masuk dengan sandi baru berhasil. | **PASS** | Maestro 12; `12-03`, `12-05`, `12-06` |
| TC-AUTH-19 | Kode pemulihan salah 5 kali dibatalkan | Negatif | Kode salah ke-1 sampai ke-4 → 400 `CODE_INVALID` (sisa 4…1); ke-5 → 429 `TOO_MANY_ATTEMPTS`. | **PASS** | API, `api_smoke_test.log` baris 87-91 |
| TC-AUTH-20 | Permintaan kode < 60 detik ditolak | Negatif | Permintaan kode kedua < 60 detik → 429 `TOO_FAST`. | **PASS** | API, `api_smoke_test.log` baris 86 |

## Navigasi

| ID | Skenario | Jenis | Hasil aktual | Status | Bukti |
|---|---|---|---|---|---|
| TC-NAV-01 | Lima tab navigasi bawah | Positif | Beranda, Jelajah, Koleksi ("Koleksi Saya"), Kakoin ("Saldo Kakoin kamu"), dan Profil ("Pengaturan Baca") terbuka dengan isi yang benar. | **PASS** | Maestro 01 |
| TC-NAV-02 | Halaman kategori dan tombol kembali | Positif | "Kategori & Genre" dan genre "Romance" tampil; tombol Kembali menuju beranda. | **PASS** | Maestro 01 |

## Pencarian dan Filter

| ID | Skenario | Jenis | Hasil aktual | Status | Bukti |
|---|---|---|---|---|---|
| TC-CARI-01 | Cari berdasarkan judul | Positif | "Senja di Ujung Tangga" dan "1 karya ditemukan" tampil. | **PASS** | Maestro 02 |
| TC-CARI-02 | Cari berdasarkan nama penulis | Positif | "Detektif Kampus" dan "Hanif Rasendriya" tampil. | **PASS** | Maestro 02 |
| TC-CARI-03 | Hasil pencarian kosong | Negatif | "Karya tidak ditemukan" tampil; "Hapus semua filter" berfungsi. | **PASS** | Maestro 02 |
| TC-CARI-04 | Filter kategori Novel / Komik | Positif | Filter Novel menampilkan "Senja di Ujung Tangga" dan menyembunyikan "Garuda Senja"; filter Komik menampilkan "Garuda Senja". | **PASS** | Maestro 02 |
| TC-CARI-05 | Filter genre digabung kategori | Positif | Komik + Horror hanya menampilkan "Lorong Belakang Sekolah"; "Garuda Senja" tersembunyi. | **PASS** | Maestro 02 |
| TC-CARI-06 | Melepas filter genre | Positif | Setelah chip Horror ditekan lagi, "Garuda Senja" muncul kembali. | **PASS** | Maestro 02 |
| TC-CARI-07 | Membuka hasil pencarian | Positif | Detail "Garuda Senja" terbuka ("Studio Lintang", "Daftar Bab (4)"); Kembali ke pencarian berfungsi. | **PASS** | Maestro 02 |

## Reader Novel dan Komik

| ID | Skenario | Jenis | Hasil aktual | Status | Bukti |
|---|---|---|---|---|---|
| TC-READ-01 | Membuka reader novel | Positif | "Bab 1 — Undakan Ketiga dari Atas" dan "Bab 1 dari 4 · Senja di Ujung Tangga" tampil. | **PASS** | Maestro 04 |
| TC-READ-02 | Pengaturan baca (ukuran dan tema) | Positif | Lembar "Pengaturan Baca" dengan "Ukuran teks" tampil; tema Sepia dipilih dan reader tetap tampil normal. | **PASS** | Maestro 04. Perubahan warna latar tidak diverifikasi dengan assertion otomatis |
| TC-READ-03 | Pindah ke bab berikutnya (gratis) | Positif | "Bab 2 dari 4 · Senja di Ujung Tangga" tampil. | **PASS** | Maestro 04 |
| TC-READ-04 | Bab premium memicu dialog | Negatif | Dialog "Bab premium" tampil; setelah Batal tetap di Bab 2. | **PASS** | Maestro 04 |
| TC-READ-05 | Progres baca tersimpan | Positif | Detail menampilkan "Lanjut Bab 2"; beranda menampilkan "Lanjut Baca". | **PASS** | Maestro 04 |
| TC-READ-06 | Reader komik | Positif | "PANEL 1" tampil dan "PANEL 3" tercapai setelah gulir. | **PASS** | Maestro 04 |

## Koleksi (Bookmark)

| ID | Skenario | Jenis | Hasil aktual | Status | Bukti |
|---|---|---|---|---|---|
| TC-KOL-01 | Koleksi awal kosong | Positif | "Koleksi masih kosong" tampil. | **PASS** | Maestro 03 |
| TC-KOL-02 | Simpan karya ke koleksi | Positif | "Disimpan ke koleksi" tampil; "Naga Kecil di Atap" dan "1 karya tersimpan" tampil di tab Koleksi. | **PASS** | Maestro 03 |
| TC-KOL-03 | Koleksi bertahan setelah aplikasi ditutup | Positif | Setelah aplikasi ditutup dan dibuka lagi, karya dan "1 karya tersimpan" masih ada. | **PASS** | Maestro 03 |
| TC-KOL-04 | Batal menghapus dari koleksi | Negatif | Dialog "Hapus dari koleksi?" tampil; setelah Batal karya masih ada. | **PASS** | Maestro 03 |
| TC-KOL-05 | Hapus dari koleksi | Positif | Setelah Hapus, "Koleksi masih kosong" tampil. | **PASS** | Maestro 03 |

## Kakoin (Simulasi Transaksi)

| ID | Skenario | Jenis | Hasil aktual | Status | Bukti |
|---|---|---|---|---|---|
| TC-KAK-01 | Saldo awal akun baru | Positif | "1.000.000 Kakoin" dan "Saldo Kakoin kamu" tampil. | **PASS** | Maestro 05; `05-01_saldo_awal.png` |
| TC-KAK-02 | Batal membeli paket | Negatif | Dialog "Konfirmasi pembelian" menampilkan saldo sekarang 1.000.000, +20, dan "Saldo setelah transaksi" 1.000.020; setelah Batal saldo tetap 1.000.000. | **PASS** | Maestro 05; `05-02_dialog_konfirmasi_pembelian.png` |
| TC-KAK-03 | Beli paket | Positif | Saldo menjadi 1.000.020; riwayat "Pembelian paket Coba Dulu (simulasi)" tercatat. | **PASS** | Maestro 05; `05-03`, `05-04` |
| TC-KAK-04 | Batal membuka bab premium | Negatif | Dialog "Buka bab premium?" tampil; setelah Batal saldo tetap 1.000.020. | **PASS** | Maestro 05; `05-05_dialog_buka_bab_premium.png` |
| TC-KAK-05 | Membuka bab premium | Positif | Reader "Bab 3 dari 4 · Rumah Nomor Tiga Belas" terbuka; saldo kembali 1.000.000 (−20); riwayat "Buka bab premium: Rumah Nomor Tiga Belas — Bab 3" tercatat. | **PASS** | Maestro 05; `05-06_riwayat_buka_bab.png` |
| TC-KAK-06 | Bab terbuka tidak dipungut dua kali | Positif | Membuka bab yang sudah dibuka langsung masuk reader tanpa dialog. | **PASS** | Maestro 05 dan 06 |
| TC-KAK-07 | Enam pembukaan beruntun | Positif | Enam bab dari tiga novel terbuka; saldo akhir 999.880 dan total keluar −150 tampil. | **PASS** | Maestro 06 |
| TC-KAK-08 | Saldo tidak mencukupi | Negatif | `bukaBab_saldoTidakCukup_ditolakTanpaMengubahApaPun` lulus: hasil `InsufficientFunds(needed=20, balance=19)`. | **PASS** | UNIT, `unit_test_gradle.log` |

## Ulasan dan Komentar

| ID | Skenario | Jenis | Hasil aktual | Status | Bukti |
|---|---|---|---|---|---|
| TC-ULA-01 | Kirim ulasan tanpa bintang | Negatif | Pesan kesalahan ulasan tampil. | **PASS** | Maestro 08 |
| TC-ULA-02 | Tulis ulasan | Positif | Kartu "Ulasanmu" dan teks ulasan tampil. | **PASS** | Maestro 08 |
| TC-ULA-03 | Ubah ulasan | Positif | Ulasan berubah menjadi 5 bintang dan "Ulasanmu" tetap tampil. | **PASS** | Maestro 08 |
| TC-ULA-04 | Hapus ulasan sendiri | Positif | Setelah dihapus, "Ulasanmu" hilang dan "Tulis ulasan" kembali. | **PASS** | Maestro 08 |
| TC-ULA-05 | Penulis menilai karya sendiri | Negatif | Penulis menilai karya sendiri → 403 `OWN_WORK`. | **PASS** | API, log baris 18 |
| TC-ULA-06 | Admin memoderasi ulasan | Positif | Admin menghapus ulasan → 200 dan rating kembali ke 4.0. | **PASS** | API, log baris 31 |
| TC-KOM-01 | Lembar komentar kosong | Positif | Judul "Komentar · Bab 1" tampil. Keadaan kosong ("Belum ada komentar di bab ini") terbukti pada akhir skenario setelah komentar dihapus. | **PASS** | Maestro 09. Keadaan kosong awal tidak dipisahkan assertion tersendiri |
| TC-KOM-02 | Kirim komentar | Positif | Komentar "Pembukaan yang menegangkan" tampil dan judul menjadi "Komentar · Bab 1 (1)". | **PASS** | Maestro 09 |
| TC-KOM-03 | Hapus komentar sendiri | Positif | Setelah hapus, "Belum ada komentar di bab ini" tampil. | **PASS** | Maestro 09 |
| TC-KOM-04 | Komentar kedua < 5 detik | Negatif | Komentar kedua < 5 detik → 429 `TOO_FAST`. | **PASS** | API, log baris 49. Sengaja tidak diuji lewat Maestro (lihat Bug_Report bagian 4) |
| TC-KOM-05 | Hapus komentar orang lain oleh non-pemilik | Negatif | Akun biasa menghapus komentar orang lain → 403; pemilik karya dan admin dapat menghapus. | **PASS** | API, log baris 59-62 |

## Karya Saya (Unggah Karya Pembaca)

| ID | Skenario | Jenis | Hasil aktual | Status | Bukti |
|---|---|---|---|---|---|
| TC-KS-01 | Daftar karya kosong | Positif | "Belum ada karya yang diunggah" dan "0 karya - 0 bab" tampil. | **PASS** | Maestro 10; `10-01_karya_saya_kosong.png` |
| TC-KS-02 | Unggah dengan formulir kosong | Negatif | Pesan "Judul belum diisi" tampil. | **PASS** | Maestro 10; `10-02_validasi_judul_kosong.png` |
| TC-KS-03 | Unggah karya valid | Positif | Karya terunggah; aplikasi membuka layar kelola bab ("Belum ada bab"); setelah Kembali karya tampil di daftar Karya Saya. | **PASS** | Maestro 10; `10-04`, `10-05b` |
| TC-KS-04 | Tambah bab | Positif | "Bab 1 Bab Uji Satu" tampil di daftar bab. | **PASS** | Maestro 10; `10-05_bab_tersimpan.png` |
| TC-KS-05 | Batal menghapus karya | Negatif | Dialog "Hapus karya ini?" tampil; setelah Batal karya masih ada. | **PASS** | Maestro 10; `10-06_dialog_hapus.png` |
| TC-KS-06 | Hapus karya | Positif | "Belum ada karya yang diunggah" tampil kembali. | **PASS** | Maestro 10; `10-07_karya_terhapus.png` |

## Profil, Tema, dan Reset Data

| ID | Skenario | Jenis | Hasil aktual | Status | Bukti |
|---|---|---|---|---|---|
| TC-PRO-01 | Ubah nama tampilan | Positif | "Nama Uji UAT" tampil di Profil dan di sapaan beranda. | **PASS** | Maestro 13; `13-01`, `13-03` |
| TC-PRO-02 | Mode gelap | Positif | Seluruh Profil berlatar gelap; pilihan "Gelap" aktif. | **PASS** | Maestro 13; `13-02_mode_gelap.png` |
| TC-PRO-03 | Mode gelap bertahan | Positif | Setelah aplikasi ditutup dan dibuka lagi, beranda tetap gelap. | **PASS** | Maestro 13; `13-03_gelap_bertahan_setelah_tutup.png` |
| TC-PRO-04 | Kembali ke mode terang | Positif | Tampilan kembali terang. | **PASS** | Maestro 13; `13-04_kembali_terang.png` |
| TC-PRO-05 | Batal reset data simulasi | Negatif | Dialog "Reset data simulasi?" tampil; setelah Batal "Naga Kecil di Atap" masih di Koleksi. | **PASS** | Maestro 13; `13-05_dialog_reset.png` |
| TC-PRO-06 | Reset data simulasi | Positif | Setelah Reset, "Koleksi masih kosong" tampil. | **PASS** | Maestro 13; `13-06` |

## Admin

| ID | Skenario | Jenis | Hasil aktual | Status | Bukti |
|---|---|---|---|---|---|
| TC-ADM-01 | Dasbor admin | Positif | "Mode Admin", "Ringkasan Data", dan kartu "Total karya" tampil. | **PASS** | Maestro 14; `14-01_dasbor_admin.png` |
| TC-ADM-02 | Tambah akun | Positif | Akun "uatadm…" tampil di daftar "Kelola Pengguna". | **PASS** | Maestro 14; `14-04_akun_ditambahkan.png` |
| TC-ADM-03 | Tambah akun dengan nama sama | Negatif | Pesan "Nama akun … sudah dipakai" tampil; akun tidak ganda. Dialog tetap terbuka dengan pesan di dalamnya dan isian utuh (TMN-02 diperbaiki; diuji ulang 30 Des 2026). | **PASS** | Maestro 14; `14-05_nama_akun_duplikat.png` |
| TC-ADM-04 | Cari akun | Positif | Akun yang dicari tampil. | **PASS** | Maestro 14 |
| TC-ADM-05 | Batal hapus akun | Negatif | Dialog "Hapus akun …?" tampil; setelah Batal akun masih ada. | **PASS** | Maestro 14; `14-06_dialog_hapus_akun.png` |
| TC-ADM-06 | Hapus akun | Positif | Akun hilang dari daftar. | **PASS** | Maestro 14; `14-07_akun_terhapus.png` |
| TC-ADM-07 | Kelola karya: cari karya | Positif | "Naga Kecil di Atap" tampil pada hasil pencarian Kelola Karya. | **PASS** | Maestro 14; `14-08_kelola_karya_cari.png` |
| TC-ADM-08 | Keluar dari mode admin | Positif | Dialog keluar admin tampil; setelah Keluar, halaman "Selamat datang" tampil. | **PASS** | Maestro 14 |

## Sinkronisasi Data Akun (backend)

| ID | Skenario | Jenis | Hasil aktual | Status | Bukti |
|---|---|---|---|---|---|
| TC-SYN-01 | Simpan dan baca ulang state akun | Positif | PUT state valid → 200 (revision 1, lalu 2); GET mengembalikan data yang sama persis; state terpisah per akun. | **PASS** | API, log baris 101-107 |
| TC-SYN-02 | State tidak valid ditolak | Negatif | Saldo negatif/desimal/melebihi batas, daftar bukan array, tipe salah, 1001 bookmark, 301 transaksi, > 1 MB → 422; JSON rusak → 400; data lama tetap utuh. | **PASS** | API, log baris 108-127 |

## Keandalan

| ID | Skenario | Jenis | Hasil aktual | Status | Bukti |
|---|---|---|---|---|---|
| TC-REL-01 | Tidak ada crash selama seluruh sesi uji | Positif | 14 berkas logcat dari seluruh run valid: 0 `FATAL EXCEPTION`, 0 crash pada paket aplikasi, 0 ANR. | **PASS** | LOG, `Log_Eksekusi/*/**/device-logcat.txt`. Cakupan: hanya selama skenario Maestro; tanpa rotasi layar dan mode pesawat |
| TC-REL-02 | Unit test logika bisnis | Positif | 42 unit test, 0 gagal (KakoinRepositoryTest 11, ValidasiAkunTest 12, ValidasiSosialTest 6, SeedCatalogTest 13). | **PASS** | UNIT, `unit_test_gradle.log` |
| TC-REL-03 | Respons aplikasi saat database server tidak tersedia | Negatif | Kotak galat menampilkan teks mentah server: `Database tidak dapat diakses: SQLSTATE[HY000] [2002] No connection could be made because the target machine actively refused it`. Pesan umum yang ramah tidak ada. | **FAIL** | Bug_Report BUG-01; `Bukti_Screenshot/BUG-01_galat_sql_bocor_di_layar_daftar.png`. Terjadi tidak terencana saat MySQL berhenti (ENV-01), lalu dikonfirmasi dari kode `backend/public/index.php:24,26` |

## Yang tidak diuji pada putaran ini

| Hal | Alasan |
|---|---|
| Sinkronisasi saat mode pesawat lewat layar (antrean "Menunggu terkirim") | Tidak dijalankan demi waktu; logika server tercakup TC-SYN-01 dan TC-SYN-02 |
| Rotasi layar | Tidak dijalankan |
| Aplikasi pada perangkat fisik | Hanya emulator tersedia |
| Instrumented test (`connectedDebugAndroidTest`) | Tidak dijalankan pada putaran ini |
| Android Lint | Tidak dijalankan pada putaran ini |
