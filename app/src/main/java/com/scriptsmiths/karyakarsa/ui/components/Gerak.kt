package com.scriptsmiths.karyakarsa.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.geometry.Offset
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp

/**
 * Perangkat gerak bersama.
 *
 * Semua animasi aplikasi dikumpulkan di sini supaya durasi dan kurvanya seragam:
 * singkat (±300 ms), lembut, dan tidak pernah menghalangi pengguna.
 */
object Gerak {
    const val DURASI_CEPAT = 180
    const val DURASI_SEDANG = 320
    const val DURASI_LAMBAT = 480

    /** Muncul perlahan sambil naik sedikit; dipakai untuk pesan dan kolom yang baru tampil. */
    val munculNaik: EnterTransition =
        fadeIn(tween(DURASI_SEDANG, easing = FastOutSlowInEasing)) +
            slideInVertically(tween(DURASI_SEDANG, easing = FastOutSlowInEasing)) { it / 6 } +
            expandVertically(tween(DURASI_SEDANG, easing = FastOutSlowInEasing))

    val hilangTurun: ExitTransition =
        fadeOut(tween(DURASI_CEPAT)) + shrinkVertically(tween(DURASI_SEDANG, easing = FastOutSlowInEasing))
}

/**
 * Pengganti `clickable` yang memberi umpan balik sentuhan: elemen mengecil sedikit saat
 * ditekan lalu memantul kembali. Membuat kartu terasa hidup tanpa mengubah tata letak.
 */
fun Modifier.klikBerskala(
    enabled: Boolean = true,
    skalaTekan: Float = 0.97f,
    onClick: () -> Unit
): Modifier = composed {
    val sumber = remember { MutableInteractionSource() }
    val ditekan by sumber.collectIsPressedAsState()
    val skala by animateFloatAsState(
        targetValue = if (ditekan) skalaTekan else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "skalaTekan"
    )
    this
        .graphicsLayer {
            scaleX = skala
            scaleY = skala
        }
        .clickable(
            interactionSource = sumber,
            indication = LocalIndication.current,
            enabled = enabled,
            onClick = onClick
        )
}

/**
 * Elemen memudar masuk sambil naik saat pertama kali tampil. [urutan] menggeser waktu mulai
 * sehingga deretan elemen muncul berurutan (maksimal 8 langkah agar tidak terasa lambat).
 */
fun Modifier.munculHalus(urutan: Int = 0): Modifier = composed {
    val progres = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        progres.animateTo(
            targetValue = 1f,
            animationSpec = tween(
                durationMillis = Gerak.DURASI_LAMBAT,
                delayMillis = urutan.coerceIn(0, 8) * 60,
                easing = FastOutSlowInEasing
            )
        )
    }
    this.graphicsLayer {
        alpha = progres.value
        translationY = (1f - progres.value) * 28.dp.toPx()
    }
}

/**
 * Gradien merek yang bergeser pelan tanpa henti, sehingga latar terasa hidup namun tetap tenang.
 * Dipakai di splash dan kepala halaman masuk.
 */
@Composable
fun rememberGradienBergerak(warna: List<Color>, durasiMs: Int = 9000): Brush {
    val transisi = rememberInfiniteTransition(label = "gradienBergerak")
    val geser by transisi.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durasiMs, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "geserGradien"
    )
    return Brush.linearGradient(
        colors = warna,
        start = Offset(-300f + 700f * geser, 0f),
        end = Offset(700f + 700f * geser, 1500f),
        tileMode = TileMode.Mirror
    )
}

/**
 * Bergerak naik-turun lembut sambil mengembang-mengempis (seperti bernapas).
 * Dipakai pada lambang "KK" di splash dan halaman masuk.
 */
fun Modifier.mengambangMengembang(
    jarak: Dp = 6.dp,
    skalaMaks: Float = 1.06f,
    durasiMs: Int = 2800
): Modifier = composed {
    val transisi = rememberInfiniteTransition(label = "mengambangMengembang")
    val fase by transisi.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durasiMs, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "fase"
    )
    this.graphicsLayer {
        translationY = (fase - 0.5f) * 2f * jarak.toPx()
        val skala = 1f + (skalaMaks - 1f) * fase
        scaleX = skala
        scaleY = skala
    }
}
