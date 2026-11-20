package com.scriptsmiths.karyakarsa.ui.screens.splash

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.scriptsmiths.karyakarsa.ui.theme.KuningKarsa
import com.scriptsmiths.karyakarsa.ui.theme.KuningKarsaTua
import com.scriptsmiths.karyakarsa.ui.theme.TintaGelap
import kotlinx.coroutines.delay

/**
 * Halaman pembuka (splash screen).
 *
 * Menampilkan lambang aplikasi dengan animasi sederhana selama ±1,6 detik,
 * lalu memanggil [onFinished] untuk berpindah ke beranda.
 */
@Composable
fun SplashScreen(onFinished: () -> Unit) {
    var mulaiAnimasi by remember { mutableStateOf(false) }

    val skala by animateFloatAsState(
        targetValue = if (mulaiAnimasi) 1f else 0.72f,
        animationSpec = tween(durationMillis = 700),
        label = "skalaLogo"
    )
    val transparansi by animateFloatAsState(
        targetValue = if (mulaiAnimasi) 1f else 0f,
        animationSpec = tween(durationMillis = 700),
        label = "transparansiLogo"
    )

    LaunchedEffect(Unit) {
        mulaiAnimasi = true
        delay(1_600)
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(listOf(KuningKarsa, KuningKarsaTua))
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .scale(skala)
                .alpha(transparansi)
        ) {
            // Lambang "KK" buatan sendiri, bukan logo aplikasi referensi.
            Box(
                modifier = Modifier
                    .size(104.dp)
                    .clip(RoundedCornerShape(26.dp))
                    .background(TintaGelap),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "KK",
                    color = KuningKarsa,
                    fontSize = 40.sp,
                    fontWeight = FontWeight.Black
                )
            }
            Spacer(Modifier.height(20.dp))
            Text(
                text = "KARYAKARSA FAZTIK",
                style = MaterialTheme.typography.headlineSmall,
                color = TintaGelap,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "Baca novel dan komik karya kreator",
                style = MaterialTheme.typography.bodyMedium,
                color = TintaGelap.copy(alpha = 0.75f),
                textAlign = TextAlign.Center
            )
        }

        Text(
            text = "Kelompok 10 — ScriptSmiths",
            style = MaterialTheme.typography.labelMedium,
            color = TintaGelap.copy(alpha = 0.7f),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 36.dp)
        )
    }
}
