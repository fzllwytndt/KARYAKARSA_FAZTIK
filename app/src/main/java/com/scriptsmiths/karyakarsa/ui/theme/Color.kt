package com.scriptsmiths.karyakarsa.ui.theme

import androidx.compose.ui.graphics.Color

/**
 * Palet warna KaryaKarsa — "Senja Karsa".
 *
 * Ungu elektrik, magenta, dan koral membentuk gradien merek yang hangat dan berenergi,
 * dipadu latar krem-lavender yang bersih supaya mata tidak lelah. Emas dipertahankan khusus
 * untuk koin Kakoin. Seluruh nilai ditentukan sendiri oleh kelompok.
 */

// Warna merek utama
val UnguKarsa = Color(0xFF6C4DFF)
val UnguKarsaTua = Color(0xFF4B2FD6)
val UnguKarsaMuda = Color(0xFFE9E3FF)
val MagentaKarsa = Color(0xFFC23FD6)
val KoralKarsa = Color(0xFFFF6B57)
val TealKarsa = Color(0xFF12B5A0)
val BiruKarsa = Color(0xFF3B82F6)

/** Gradien merek: dipakai di splash, kepala halaman masuk, dan tombol utama. */
val GradienMerek: List<Color> = listOf(UnguKarsa, MagentaKarsa, KoralKarsa)

// Emas koin (Kakoin) — nama lama dipertahankan agar layar Kakoin tidak perlu diubah.
val KuningKarsa = Color(0xFFFFC83D)
val KuningKarsaTua = Color(0xFFF5A100)
val KuningKarsaMuda = Color(0xFFFFF0C2)

val TintaGelap = Color(0xFF1D1A2B)
val TintaSedang = Color(0xFF5E5873)

// Warna pendukung
val JinggaSenja = Color(0xFFFF7A59)
val BiruArunika = Color(0xFF3B82F6)
val HijauLulus = Color(0xFF16A37F)
val MerahPeringatan = Color(0xFFE5484D)

// Permukaan terang
val LatarTerang = Color(0xFFFBF9FF)
val PermukaanTerang = Color(0xFFFFFFFF)
val PermukaanVarianTerang = Color(0xFFF2EEFC)
val GarisTerang = Color(0xFFE4DEF4)

// Permukaan gelap
val LatarGelap = Color(0xFF110F1B)
val PermukaanGelap = Color(0xFF1A1727)
val PermukaanVarianGelap = Color(0xFF272339)
val GarisGelap = Color(0xFF353050)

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
