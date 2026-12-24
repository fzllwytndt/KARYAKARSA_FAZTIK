package com.scriptsmiths.karyakarsa.ui.screens.splash

import com.scriptsmiths.karyakarsa.ui.components.mengambangMengembang
import com.scriptsmiths.karyakarsa.ui.components.rememberGradienBergerak
import com.scriptsmiths.karyakarsa.ui.theme.FontJudul
import com.scriptsmiths.karyakarsa.ui.theme.UnguKarsa
import com.scriptsmiths.karyakarsa.ui.theme.GradienMerek
import com.scriptsmiths.karyakarsa.ui.theme.KuningKarsaMuda
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.graphics.Color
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
 * lalu memanggil [onFinished] untuk berpindah ke halaman tujuan.
 *
 * [siapLanjut] bernilai false selama sesi masuk belum selesai dibaca dari penyimpanan.
 * Splash menahan perpindahan sampai nilainya true agar aplikasi tidak pernah salah tujuan —
 * misalnya membuka beranda padahal akun yang tersimpan berperan admin.
 */
@Composable
fun SplashScreen(
    onFinished: () -> Unit,
    siapLanjut: Boolean = true
) {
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
    }

    LaunchedEffect(siapLanjut) {
        delay(1_600)
        if (siapLanjut) onFinished()
    }

    val gradien = rememberGradienBergerak(GradienMerek)
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                gradien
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
                    .mengambangMengembang(jarak = 6.dp, skalaMaks = 1.07f)
                    .size(100.dp)
                    .clip(RoundedCornerShape(30.dp))
                    .background(Color.White),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "KK",
                    color = UnguKarsa,
                    fontSize = 40.sp,
                    fontFamily = FontJudul,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(Modifier.height(20.dp))
            Text(
                text = "KaryaKarsa",
                style = MaterialTheme.typography.headlineMedium,
                color = Color.White,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "Baca novel dan komik karya kreator",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.85f),
                textAlign = TextAlign.Center
            )
        }

        Text(
            text = "Kelompok 10 — ScriptSmiths",
            style = MaterialTheme.typography.labelMedium,
            color = Color.White.copy(alpha = 0.7f),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 36.dp)
        )
    }
}
