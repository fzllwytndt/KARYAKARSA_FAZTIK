package com.scriptsmiths.karyakarsa.ui.theme

import androidx.compose.ui.graphics.Color

/**
 * Palet warna KaryaKarsa Clone.
 *
 * Nuansa kuning–amber dengan tinta gelap dipilih agar terasa dekat dengan identitas visual
 * aplikasi referensi, namun seluruh nilai warna di berkas ini ditentukan sendiri oleh kelompok.
 */

// Warna merek utama
val KuningKarsa = Color(0xFFFFC928)
val KuningKarsaTua = Color(0xFFF2A60C)
val KuningKarsaMuda = Color(0xFFFFE9A8)
val TintaGelap = Color(0xFF17120B)
val TintaSedang = Color(0xFF3A3328)

// Warna pendukung
val JinggaSenja = Color(0xFFFF7A3D)
val BiruArunika = Color(0xFF2E6FB7)
val HijauLulus = Color(0xFF2E9E6B)
val MerahPeringatan = Color(0xFFD64545)

// Permukaan terang
val LatarTerang = Color(0xFFFFFBF2)
val PermukaanTerang = Color(0xFFFFFFFF)
val PermukaanVarianTerang = Color(0xFFF4EEE2)
val GarisTerang = Color(0xFFE4DCCB)

// Permukaan gelap
val LatarGelap = Color(0xFF14110C)
val PermukaanGelap = Color(0xFF1E1A13)
val PermukaanVarianGelap = Color(0xFF2B251B)
val GarisGelap = Color(0xFF3C3426)

// Latar area baca
val BacaTerangLatar = Color(0xFFFFFFFF)
val BacaTerangTeks = Color(0xFF1B1B1B)
val BacaSepiaLatar = Color(0xFFF6ECD9)
val BacaSepiaTeks = Color(0xFF473A26)
val BacaGelapLatar = Color(0xFF121212)
val BacaGelapTeks = Color(0xFFDCD6CC)

/**
 * Delapan pasang warna untuk cover prosedural.
 * Indeks dipilih lewat kolom `coverSeed` pada setiap karya agar cover selalu konsisten.
 */
val PasanganCover: List<Pair<Color, Color>> = listOf(
    Color(0xFFFF8A65) to Color(0xFFB8365A), // 0 — romance
    Color(0xFF7E6BF2) to Color(0xFF2B2A6B), // 1 — fantasy
    Color(0xFFFFB03A) to Color(0xFFB3300F), // 2 — action
    Color(0xFF72D572) to Color(0xFF1B7A4B), // 3 — comedy
    Color(0xFF5A6675) to Color(0xFF14171C), // 4 — horror
    Color(0xFF4FB9D6) to Color(0xFF1C4C73), // 5 — mystery
    Color(0xFFC79BE0) to Color(0xFF59306E), // 6 — drama
    Color(0xFFFFD773) to Color(0xFFBE7B12)  // 7 — slice of life
)
