package com.scriptsmiths.karyakarsa.ui.theme

import com.scriptsmiths.karyakarsa.R
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.Font
import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat

private val SkemaTerang = lightColorScheme(
    primary = UnguKarsa,
    onPrimary = Color.White,
    primaryContainer = UnguKarsaMuda,
    onPrimaryContainer = Color(0xFF2A1A7A),
    secondary = KoralKarsa,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFFE3DC),
    onSecondaryContainer = Color(0xFF7A1F10),
    tertiary = TealKarsa,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFCFF5EE),
    onTertiaryContainer = Color(0xFF00504A),
    background = LatarTerang,
    onBackground = TintaGelap,
    surface = PermukaanTerang,
    onSurface = TintaGelap,
    surfaceVariant = PermukaanVarianTerang,
    onSurfaceVariant = TintaSedang,
    outline = GarisTerang,
    outlineVariant = GarisTerang,
    error = MerahPeringatan,
    onError = Color.White,
    errorContainer = Color(0xFFFFE0E1),
    onErrorContainer = Color(0xFF7A1216),
    // Keluarga "surfaceContainer" wajib diisi agar NavigationBar, Card, dan BottomSheet
    // memakai warna merek — bukan warna baku Material.
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFFCFAFF),
    surfaceContainer = Color(0xFFF7F3FF),
    surfaceContainerHigh = Color(0xFFF2EEFC),
    surfaceContainerHighest = Color(0xFFECE6FA),
    surfaceBright = Color(0xFFFFFFFF),
    surfaceDim = Color(0xFFE6E0F3)
)

private val SkemaGelap = darkColorScheme(
    primary = Color(0xFFB4A7FF),
    onPrimary = Color(0xFF1E0F6B),
    primaryContainer = Color(0xFF3A2E8C),
    onPrimaryContainer = UnguKarsaMuda,
    secondary = Color(0xFFFF9A89),
    onSecondary = Color(0xFF4A0F05),
    secondaryContainer = Color(0xFF5A2218),
    onSecondaryContainer = Color(0xFFFFDAD3),
    tertiary = Color(0xFF4FD8C4),
    onTertiary = Color(0xFF00342E),
    tertiaryContainer = Color(0xFF00504A),
    onTertiaryContainer = Color(0xFFCFF5EE),
    background = LatarGelap,
    onBackground = Color(0xFFEDE9FA),
    surface = PermukaanGelap,
    onSurface = Color(0xFFEDE9FA),
    surfaceVariant = PermukaanVarianGelap,
    onSurfaceVariant = Color(0xFFC9C2DE),
    outline = GarisGelap,
    outlineVariant = GarisGelap,
    error = Color(0xFFFF8A8E),
    onError = Color(0xFF4A0A0D),
    errorContainer = Color(0xFF5C1A1E),
    onErrorContainer = Color(0xFFFFDADB),
    surfaceContainerLowest = Color(0xFF0C0A14),
    surfaceContainerLow = Color(0xFF151221),
    surfaceContainer = Color(0xFF1B1829),
    surfaceContainerHigh = Color(0xFF252136),
    surfaceContainerHighest = Color(0xFF2F2B44),
    surfaceBright = Color(0xFF39345A),
    surfaceDim = Color(0xFF110F1B)
)

/** Keluarga huruf judul: Fredoka — bulat, ceria, dan punya karakter (lisensi OFL, dibundel di res/font). */
val FontJudul = FontFamily(
    Font(R.font.fredoka, FontWeight.Normal, variationSettings = FontVariation.Settings(FontVariation.weight(400))),
    Font(R.font.fredoka, FontWeight.Medium, variationSettings = FontVariation.Settings(FontVariation.weight(500))),
    Font(R.font.fredoka, FontWeight.SemiBold, variationSettings = FontVariation.Settings(FontVariation.weight(600))),
    Font(R.font.fredoka, FontWeight.Bold, variationSettings = FontVariation.Settings(FontVariation.weight(700)))
)

/** Keluarga huruf isi: Nunito — ujung membulat, sangat nyaman untuk teks panjang (lisensi OFL). */
val FontIsi = FontFamily(
    Font(R.font.nunito, FontWeight.Normal, variationSettings = FontVariation.Settings(FontVariation.weight(400))),
    Font(R.font.nunito, FontWeight.Medium, variationSettings = FontVariation.Settings(FontVariation.weight(500))),
    Font(R.font.nunito, FontWeight.SemiBold, variationSettings = FontVariation.Settings(FontVariation.weight(600))),
    Font(R.font.nunito, FontWeight.Bold, variationSettings = FontVariation.Settings(FontVariation.weight(700))),
    Font(R.font.nunito, FontWeight.ExtraBold, variationSettings = FontVariation.Settings(FontVariation.weight(800)))
)

/**
 * Tipografi aplikasi: judul Fredoka yang ceria, isi Nunito yang lembut.
 * Tinggi baris disetel ulang supaya teks panjang tetap nyaman dibaca.
 */
private val TipografiKaryaKarsa = Typography().run {
    copy(
        displayLarge = displayLarge.copy(fontFamily = FontJudul, fontWeight = FontWeight.Bold),
        displayMedium = displayMedium.copy(fontFamily = FontJudul, fontWeight = FontWeight.Bold),
        displaySmall = displaySmall.copy(fontFamily = FontJudul, fontWeight = FontWeight.Bold),
        headlineLarge = headlineLarge.copy(fontFamily = FontJudul, fontWeight = FontWeight.Bold),
        headlineMedium = headlineMedium.copy(fontFamily = FontJudul, fontWeight = FontWeight.Bold),
        headlineSmall = headlineSmall.copy(fontFamily = FontJudul, fontWeight = FontWeight.SemiBold),
        titleLarge = titleLarge.copy(fontFamily = FontJudul, fontWeight = FontWeight.SemiBold, fontSize = 21.sp),
        titleMedium = titleMedium.copy(fontFamily = FontIsi, fontWeight = FontWeight.Bold),
        titleSmall = titleSmall.copy(fontFamily = FontIsi, fontWeight = FontWeight.Bold),
        bodyLarge = TextStyle(
            fontFamily = FontIsi,
            fontWeight = FontWeight.Normal,
            fontSize = 16.sp,
            lineHeight = 26.sp,
            lineHeightStyle = LineHeightStyle(
                alignment = LineHeightStyle.Alignment.Center,
                trim = LineHeightStyle.Trim.None
            )
        ),
        bodyMedium = bodyMedium.copy(fontFamily = FontIsi, lineHeight = 22.sp),
        bodySmall = bodySmall.copy(fontFamily = FontIsi),
        labelLarge = labelLarge.copy(fontFamily = FontIsi, fontWeight = FontWeight.Bold),
        labelMedium = labelMedium.copy(fontFamily = FontIsi, fontWeight = FontWeight.SemiBold),
        labelSmall = labelSmall.copy(fontFamily = FontIsi, fontWeight = FontWeight.SemiBold)
    )
}

/** Sudut lebih besar dan lembut di seluruh komponen Material (tombol, kartu, kolom isian, dialog). */
private val BentukKaryaKarsa = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(30.dp)
)

/** Sudut lengkung yang dipakai berulang pada kartu dan cover. */
object UkuranKaryaKarsa {
    val sudutKartu = 18.dp
    val sudutCover = 12.dp
    val jarakTepi = 16.dp
    val jarakAntarKartu = 12.dp
    val lebarCoverBesar = 132.dp
    val tinggiCoverBesar = 186.dp
    val lebarCoverKecil = 104.dp
    val tinggiCoverKecil = 148.dp
}

@Composable
fun KaryaKarsaCloneTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) SkemaGelap else SkemaTerang
    val context = LocalContext.current

    // Menyesuaikan warna ikon status bar dengan tema aktif.
    SideEffect {
        val activity = context as? Activity ?: return@SideEffect
        WindowCompat.getInsetsController(activity.window, activity.window.decorView)
            .isAppearanceLightStatusBars = !darkTheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = TipografiKaryaKarsa,
        shapes = BentukKaryaKarsa,
        content = content
    )
}
