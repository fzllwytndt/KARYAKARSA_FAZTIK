// Memilih identitas seperti orang yang sungguh mendaftar: nama lengkap yang wajar, nama akun
// "nama.belakang" ditambah tiga angka (seperti kebiasaan orang saat nama akunnya sudah dipakai).
// Hasil: output.namaBaru dan output.akunBaru (identitas kedua, untuk akun yang dibuat admin). Nama akun maksimal 16 karakter.
var orang = [
  ['Budi Hartono', 'budi.hartono'],
  ['Rina Kusuma', 'rina.kusuma'],
  ['Agus Salim', 'agus.salim'],
  ['Maya Sari', 'maya.sari'],
  ['Eko Prasetyo', 'eko.prasetyo'],
  ['Lia Marlina', 'lia.marlina'],
  ['Joko Susilo', 'joko.susilo'],
  ['Tia Amelia', 'tia.amelia'],
  ['Reza Pahlevi', 'reza.pahlevi'],
  ['Wulan Sari', 'wulan.sari'],
  ['Bayu Aji', 'bayu.aji'],
  ['Citra Dewi', 'citra.dewi']
];
var pilih = orang[Math.floor(Math.random() * orang.length)];
output.namaBaru = pilih[0];
output.akunBaru = pilih[1] + String(Date.now()).slice(-3);
