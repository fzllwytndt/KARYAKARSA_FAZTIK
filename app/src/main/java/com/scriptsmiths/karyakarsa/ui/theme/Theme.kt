package com.scriptsmiths.karyakarsa.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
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
    primary = KuningKarsaTua,
    onPrimary = TintaGelap,
    primaryContainer = KuningKarsa,
    onPrimaryContainer = TintaGelap,
    secondary = JinggaSenja,
    onSecondary = Color.White,
    secondaryContainer = KuningKarsaMuda,
    onSecondaryContainer = TintaSedang,
    tertiary = BiruArunika,
    onTertiary = Color.White,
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
    // Keluarga "surfaceContainer" wajib diisi agar NavigationBar, Card, dan BottomSheet
    // memakai warna merek — bukan warna baku Material yang keunguan.
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFFFFBF2),
    surfaceContainer = Color(0xFFFDF6E8),
    surfaceContainerHigh = Color(0xFFF8EFDD),
    surfaceContainerHighest = Color(0xFFF2E7D2),
    surfaceBright = Color(0xFFFFFDF8),
    surfaceDim = Color(0xFFEDE3D1)
)

private val SkemaGelap = darkColorScheme(
    primary = KuningKarsa,
    onPrimary = TintaGelap,
    primaryContainer = KuningKarsaTua,
    onPrimaryContainer = TintaGelap,
    secondary = JinggaSenja,
    onSecondary = TintaGelap,
    secondaryContainer = PermukaanVarianGelap,
    onSecondaryContainer = KuningKarsaMuda,
    tertiary = Color(0xFF7FB2E5),
    onTertiary = TintaGelap,
    background = LatarGelap,
    onBackground = Color(0xFFEDE7DC),
    surface = PermukaanGelap,
    onSurface = Color(0xFFEDE7DC),
    surfaceVariant = PermukaanVarianGelap,
    onSurfaceVariant = Color(0xFFC6BDAD),
    outline = GarisGelap,
    outlineVariant = GarisGelap,
    error = Color(0xFFFF8A80),
    onError = TintaGelap,
    surfaceContainerLowest = Color(0xFF0F0D09),
    surfaceContainerLow = Color(0xFF1A1711),
    surfaceContainer = Color(0xFF201C14),
    surfaceContainerHigh = Color(0xFF2A251B),
    surfaceContainerHighest = Color(0xFF352E22),
    surfaceBright = Color(0xFF3A3326),
    surfaceDim = Color(0xFF14110C)
)

/**
 * Tipografi aplikasi.
 *
 * Memakai keluarga huruf bawaan sistem (tanpa berkas font pihak ketiga) namun dengan
 * tinggi baris dan ketebalan yang disetel ulang agar nyaman untuk membaca teks panjang.
 */
private val TipografiKaryaKarsa = Typography().run {
    copy(
        displaySmall = displaySmall.copy(fontWeight = FontWeight.Bold),
        headlineMedium = headlineMedium.copy(fontWeight = FontWeight.Bold),
        headlineSmall = headlineSmall.copy(fontWeight = FontWeight.Bold),
        titleLarge = titleLarge.copy(fontWeight = FontWeight.Bold, fontSize = 20.sp),
        titleMedium = titleMedium.copy(fontWeight = FontWeight.SemiBold),
        titleSmall = titleSmall.copy(fontWeight = FontWeight.SemiBold),
        bodyLarge = TextStyle(
            fontFamily = FontFamily.Default,
            fontWeight = FontWeight.Normal,
            fontSize = 16.sp,
            lineHeight = 26.sp,
            lineHeightStyle = LineHeightStyle(
                alignment = LineHeightStyle.Alignment.Center,
                trim = LineHeightStyle.Trim.None
            )
        ),
        bodyMedium = bodyMedium.copy(lineHeight = 22.sp),
        labelLarge = labelLarge.copy(fontWeight = FontWeight.SemiBold)
    )
}

/** Sudut lengkung yang dipakai berulang pada kartu dan cover. */
object UkuranKaryaKarsa {
    val sudutKartu = 16.dp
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
        content = content
    )
}
