# Hasil Testing Maestro — KARYAKARSA FAZTIK

Tanggal eksekusi : 25 Desember 2026; flow 05, 07, 10, 11, 13, 14 dijalankan ulang 30 Desember 2026 (setelah perbaikan TMN-02/TMN-03 dan dengan akun bernama realistis)
Alat             : Maestro 2.14.0
Perangkat        : emulator Android 17 (API 37), 1080×2400
Aplikasi         : `com.scriptsmiths.karyakarsa` v1.0 (kode tidak diubah)
Backend          : Apache (port 3001) + MariaDB lokal (port 3306)

## 1. Ringkasan

| Hal | Hasil |
|---|---|
| Skenario dijalankan | 14 |
| Skenario **lulus** | **14** |
| Skenario gagal pada putaran akhir | 0 |
| Total langkah Maestro berstatus COMPLETED | 835 (flow 05, 07, 10, 11, 13, 14 dari run 30 Des 2026) |
| Crash aplikasi selama seluruh eksekusi | 0 (14 berkas logcat: 0 `FATAL EXCEPTION`, 0 ANR) |

## 2. Fitur sampel utama: Alur Kakoin (`flows/05_kakoin.yaml`)

Fitur ini dipilih sebagai sampel utama karena melibatkan seluruh unsur yang perlu diuji pada aplikasi transaksi: saldo, dialog
konfirmasi, jalur batal, perubahan saldo, dan pencatatan riwayat. Alurnya dari awal sampai selesai:

| # | Langkah | Pemeriksaan | Bukti |
|---|---|---|---|
| 1 | Daftarkan akun pembaca baru, buka tab **Kakoin** | Saldo "1.000.000 Kakoin" dan "Saldo Kakoin kamu" tampil | `Screenshot/05-01_saldo_awal.png` |
| 2 | Pilih paket **Coba Dulu** | Dialog "Konfirmasi pembelian" menampilkan "Saldo setelah transaksi" | `Screenshot/05-02_dialog_konfirmasi_pembelian.png` |
| 3 | Tekan **Batal** | Saldo tetap 1.000.000 | (assertion) |
| 4 | Pilih paket lagi → **Beli sekarang** | Saldo menjadi 1.000.020 | `Screenshot/05-03_saldo_setelah_beli_paket.png` |
| 5 | Gulir ke **Riwayat Transaksi** | "Pembelian paket Coba Dulu (simulasi)" tercatat | `Screenshot/05-04_riwayat_pembelian_paket.png` |
| 6 | Buka novel "Rumah Nomor Tiga Belas", ketuk bab premium | Dialog "Buka bab premium?" dan "Buka dengan 20 Kakoin" tampil | `Screenshot/05-05_dialog_buka_bab_premium.png` |
| 7 | Tekan **Batal** | Saldo tetap 1.000.020 | (assertion) |
| 8 | Ketuk bab premium lagi → **Buka dengan 20 Kakoin** | Reader "Bab 3 dari 4 · Rumah Nomor Tiga Belas" terbuka | (assertion) |
| 9 | Kembali, ketuk bab yang sama | Langsung masuk reader tanpa dialog (tidak dipungut dua kali) | (assertion) |
| 10 | Tab Kakoin | Saldo kembali 1.000.000 (−20); "Bab terbuka" tampil | (assertion) |
| 11 | Gulir ke Riwayat | "Buka bab premium: Rumah Nomor Tiga Belas — Bab 3" tercatat | `Screenshot/05-06_riwayat_buka_bab.png` |

**Hasil: LULUS** — 70 langkah, 0 gagal, durasi 249 detik. Log: `Log_Eksekusi/05_kakoin.log`.

![Dialog konfirmasi pembelian](Screenshot/05-02_dialog_konfirmasi_pembelian.png)

## 3. Seluruh skenario

| Flow | Fitur | Langkah OK | Gagal | Durasi | Hasil |
|---|---|---|---|---|---|
| `01_navigasi` | Navigasi lima tab dan kategori | 38 | 0 | 116 dtk | LULUS |
| `02_pencarian` | Cari judul/penulis, filter kategori dan genre | 50 | 0 | 151 dtk | LULUS |
| `03_koleksi` | Simpan, bertahan setelah tutup, hapus | 46 | 0 | 142 dtk | LULUS |
| `04_reader` | Reader novel dan komik, progres baca | 56 | 0 | 157 dtk | LULUS |
| `05_kakoin` | Alur Kakoin (**fitur sampel**) | 70 | 0 | 215 dtk | LULUS (ulang 30 Des, nama realistis) |
| `06_premium_beruntun` | Enam bab premium beruntun | 77 | 0 | 221 dtk | LULUS |
| `07_login` | Masuk, daftar, keluar, admin | 70 | 0 | 574 dtk | LULUS (ulang 30 Des, nama realistis, setelah admin dipisah) |
| `08_ulasan` | Tulis, ubah, hapus ulasan | 41 | 0 | 169 dtk | LULUS |
| `09_komentar` | Kirim dan hapus komentar | 33 | 0 | 148 dtk | LULUS |
| `10_karya_saya` | Unggah karya, tambah bab, hapus | 67 | 0 | 278 dtk | LULUS (ulang 30 Des, nama realistis) |
| `11_ganti_sandi` | Ganti kata sandi | 86 | 0 | 485 dtk | LULUS (ulang 30 Des, tanpa retry ketukan, nama realistis) |
| `12_lupa_sandi` | Lupa kata sandi | 74 | 0 | 288 dtk | LULUS |
| `13_profil_tema` | Profil, mode gelap, reset data | 58 | 0 | 340 dtk | LULUS (ulang 30 Des, nama realistis) |
| `14_admin` | Dasbor, kelola pengguna dan karya | 69 | 0 | 270 dtk | LULUS (ulang 30 Des, nama realistis, setelah admin dipisah) |
| | **Total** | **835** | **0** | | **14 / 14** |

Screenshot bukti dari skenario 05 dan 10–14 (40 berkas) ada di folder `Screenshot/`.

## 4. Asal skenario

| Flow | Asal |
|---|---|
| 01–04, 06–08 | Skenario bawaan proyek (`.maestro/`), dijalankan **tanpa perubahan** |
| 05 | Skenario bawaan + 6 titik `takeScreenshot` (langkah dan assertion tidak berubah) |
| 09 | Skenario bawaan yang **diperbaiki** (lihat bagian 5); perbaikan juga diterapkan ke `.maestro/09_komentar.yaml` |
| 10–14 | **Skenario baru** yang ditulis selama UAT untuk fitur yang belum punya otomasi |

## 5. Masalah yang ditemukan pada skrip dan perbaikannya

Semua masalah ada pada **skrip**; fungsi aplikasi tidak diubah.

| Flow | Masalah | Perbaikan |
|---|---|---|
| 09 | Gagal *parsing* YAML di baris 31 (`\(` pada string kutip ganda) | Kutip tunggal |
| 09 | Selector "Komentar bab ini" tidak cocok dengan "Komentar bab ini (2)" | `"Komentar bab ini.*"` |
| 09 | Mengetuk "Hapus" padahal tidak ada dialog konfirmasi | Langkah dihapus |
| 09 | Assertion "Terlalu cepat" tak pernah terpicu: satu langkah Maestro (5–15 dtk) lebih lama dari jeda 5 dtk server | Dipindahkan ke uji API (TC-KOM-04) |
| 10 | Tombol kosong-keadaan tidak terbaca; menunggu layar yang salah; judul karya ganda ditolak server pada run ulang | Pakai label "Unggah karya baru", tunggu layar kelola bab, judul unik per run |
| 11 | Ketukan pertama "Keluar dari akun" tidak membuka dialog | Run 25 Des: ketuk ulang sekali. **Penyebab sebenarnya cacat aplikasi** (snackbar menutupi tombol), diperbaiki di kode; pada run ulang 30 Des retry dihapus dan satu ketukan cukup (lihat bagian 9) |
| 14 | Mengetuk "Batal" padahal dialog sudah tertutup | Run 25 Des: assertion pesan penolakan. Run 30 Des: dialog kini tetap terbuka (TMN-02 diperbaiki), sehingga langkah "Batal" dikembalikan setelah assertion |
| 10–14 | `takeScreenshot` ke path di luar folder keluaran ditolak Maestro 2.14 | Nama berkas polos |

## 6. Eksekusi yang tidak dihitung

Run berikut **bukan** hasil resmi dan disimpan di `Log_Eksekusi/_percobaan_tidak_valid_mysql_mati/`. Hasil resmi tiap flow adalah
run terakhir yang tercantum pada bagian 3 (folder `Log_Eksekusi/<nama-flow>/`).

| Flow | Percobaan sebelum lulus | Penyebab |
|---|---|---|
| 02, 03, 04 | 1 tiap flow | MySQL XAMPP berhenti mendadak (ENV-01); pendaftaran akun uji gagal atau run saya hentikan. Seluruhnya diulang setelah database dipulihkan |
| 09 | 4 (2 log tersimpan; 2 tertimpa saat diulang) | Sintaks YAML, selector tidak cocok, assertion yang bergantung waktu, langkah "Hapus" tanpa dialog |
| 10 | 4 | Path screenshot, tombol tidak terbaca, layar tujuan salah, judul karya ganda dari run sebelumnya |
| 11 | 3 | Path screenshot, ketukan "Keluar dari akun" tidak merespons (TMN-03) |
| 12, 13 | 1 tiap flow | Path screenshot |
| 14 | 2 | Path screenshot, langkah "Batal" pada dialog yang sudah tertutup |

Satu run lama flow 05 (`run2_flow_perlu_perbaikan/05_kakoin.log`, 64 langkah, 0 gagal) **lulus**; ia dijalankan sebelum titik screenshot ditambahkan,
lalu diganti oleh run dengan screenshot (70 langkah) sebagai bukti resmi.

## 7. Cara mengulang

Klik dua kali `Jalankan_Satu_Fitur.bat` (menu pilih fitur) atau `Jalankan_Semua_Fitur.bat` (14 fitur + ringkasan LULUS/GAGAL).
Petunjuk lengkap dan perintah manual ada di `Panduan_Menjalankan_Maestro.docx`. Contoh manual:

```
cd "D:\KULIAH\semester 7\PAK TRIYONO\TUGAS\KaryaKarsaClone\Dokumen UAT\02_Maestro_Automation_Testing\flows"
maestro test 05_kakoin.yaml
```

## 8. Keterbatasan

- Eksekusi memakai satu emulator; belum dicoba pada perangkat fisik atau versi Android lain.
- Setiap skenario mendaftarkan akun `uji<angka>` baru, sehingga akun uji menumpuk di database dan bisa dihapus lewat dasbor admin.
- `00_semua.yaml` hanya memanggil flow 01–06 (lihat TMN-01 di `Bug_Report.md`); seluruh 14 flow dijalankan satu per satu.

## 9. Run ulang setelah perbaikan (30 Desember 2026)

Dua temuan UAT diperbaiki di kode aplikasi, APK debug dibangun ulang dan dipasang, lalu flow 11 dan 14 dijalankan ulang di emulator yang sama.

| Temuan | Perbaikan | Bukti run ulang |
|---|---|---|
| TMN-03: ketukan pertama "Keluar dari akun" setelah ganti sandi tidak merespons | Snackbar Profil dipindah ke atas layar (`ProfileScreen.kt`) | Flow 11 lulus (86 langkah) **tanpa** retry ketukan: satu `tapOn "Keluar dari akun"` langsung memunculkan "Keluar dari akun ini?". Screenshot `11-04_sandi_diganti.png` kini menampilkan snackbar di atas dan tombol bebas |
| TMN-02: dialog Tambah Akun tertutup saat nama akun ditolak | Dialog tetap terbuka, pesan tampil di dalamnya (`AdminUsersScreen.kt`, `AdminUsersViewModel.kt`) | Flow 14 lulus (69 langkah). Screenshot `14-05_nama_akun_duplikat.png` menampilkan dialog dengan isian utuh dan pesan "Nama akun ... sudah dipakai" |

Perubahan skrip: flow 11 kehilangan blok retry ketukan; flow 14 mendapat langkah `tapOn "Batal"` setelah assertion penolakan (karena dialog tidak lagi tertutup sendiri).

Hasil resmi: `Log_Eksekusi/11_ganti_sandi*` dan `Log_Eksekusi/14_admin*`; keluaran mentah: `hasil/20261230_ulang_perbaikan_TMN/`. Screenshot 11-xx dan 14-xx di `Screenshot/` diganti dengan hasil run ini.
Run lama (sebelum perbaikan) diarsipkan di `Log_Eksekusi/_run_sebelum_perbaikan_TMN/`.

Percobaan yang **tidak dihitung** (`Log_Eksekusi/_percobaan_tidak_valid_setelah_perbaikan/`):

| Percobaan | Penyebab |
|---|---|
| Flow 14, percobaan 1 | Proses Maestro berhenti mendadak (exit 1, tanpa pesan galat) saat mengetik sandi admin di langkah ke-7, sebelum bagian yang diperbaiki; gangguan eksekusi, bukan kegagalan fitur |
| Flow 14, percobaan 2 | Gagal di "Kolom pencarian pengguna" karena dialog sekarang tetap terbuka (perilaku yang diperbaiki). Skrip disesuaikan pada percobaan 3 |

## 10. Run pertama setelah admin dipisah ke tabel `admins` (30 Desember 2026): tidak valid

Setelah backend memisahkan admin dari pembaca, flow 07 (login) dan 14 (admin) dijalankan sekali. Keduanya **gagal di langkah awal** (mengetuk "Tombol Masuk" dan "Kolom kata sandi"),
dan screenshot kegagalan menunjukkan layar aplikasi **lain** (KirimKita, Expo Go) di emulator: aplikasi lain dipakai pada emulator yang sama saat run berlangsung.
Kedua run itu **tidak dihitung** sebagai lulus maupun gagal fitur (`hasil/20261230_TIDAK_VALID_emulator_dipakai_aplikasi_lain/`).

Yang terverifikasi untuk perubahan ini pada saat itu adalah uji backend (`api_smoke_test.php`: 138 butir, 0 gagal) dan login langsung lewat API untuk admin dan pembaca baru.
Flow 07 dan 14 kemudian dijalankan ulang pada emulator yang bebas dan **lulus** (lihat bagian 11).

## 11. Run dengan identitas seperti orang sungguhan (30 Desember 2026)

Sebelumnya setiap skenario mendaftarkan akun bernama `uji<angka>` dengan nama tampilan "Penguji Maestro". Itu diganti: sub-flow `_daftar_baru.yaml` kini memanggil
`_pilih_nama.js`, yang memilih satu dari 12 nama lengkap yang wajar dan membuat nama akun `nama.belakang` + tiga angka (mis. `maya.sari418`, `bayu.aji186`).
Judul dan isi karya di flow 10, nama yang diubah di flow 13, dan akun yang dibuat admin di flow 14 juga memakai data bernada nyata.
Ke-32 akun `uji…`/`uatadm…` lama dihapus dari database (setelah backup), jadi dasbor admin hanya menampilkan akun bernama wajar.

| Flow | Hasil | Langkah | Durasi | Catatan |
|---|---|---|---|---|
| `05_kakoin` | LULUS | 70 | 215 dtk | akun `maya.sari418` |
| `07_login` | LULUS | 70 | 574 dtk | termasuk login admin ("Mode Admin") setelah admin dipisah ke tabel `admins` |
| `10_karya_saya` | LULUS | 67 | 278 dtk | akun `citra.dewi680`, karya "Senja di Kota Tua …" |
| `11_ganti_sandi` | LULUS | 86 | 485 dtk | tanpa retry ketukan; TMN-03 tetap beres |
| `13_profil_tema` | LULUS | 58 | 340 dtk | nama diubah menjadi "Siska Amelia Putri" |
| `14_admin` | LULUS | 69 | 270 dtk | admin menambah akun bernama wajar (mis. `agus.salim573`); dasbor hanya menampilkan nama wajar dan 1 admin terpisah |

Bukti resmi: `Log_Eksekusi/<nama-flow>/` dan `Screenshot/` (diganti dengan hasil run ini). Run lama (nama `uji…`) diarsipkan di `Log_Eksekusi/_run_25_dan_30_des_nama_lama/`.
Skenario 01–04, 06, 08, 09, dan 12 tidak dijalankan ulang; hasilnya tetap dari run 25 Des, dan skenario itu kini memakai nama realistis pada run berikutnya.

Percobaan yang **tidak dihitung**: dua run pertama flow 07 dan 10 (bentrok dengan aplikasi lain di emulator), satu batch yang dihentikan sistem karena memori habis (flow 11 baru 2 langkah),
dan satu batch lain yang dihentikan karena alasan yang sama sebelum flow 11 selesai. Flow dijalankan ulang satu per satu sampai lulus semua.
