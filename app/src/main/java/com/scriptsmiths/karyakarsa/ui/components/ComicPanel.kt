package com.scriptsmiths.karyakarsa.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.scriptsmiths.karyakarsa.ui.theme.PasanganCover
import kotlin.math.abs
import kotlin.math.sin

/**
 * Satu panel komik.
 *
 * Gambar panel dihasilkan secara prosedural dari nomor panel dan benih warna karya,
 * sehingga tiap panel tampil berbeda namun selalu sama setiap kali dibuka. Pendekatan ini
 * dipilih karena aplikasi tidak boleh memakai aset gambar berhak cipta.
 */
@Composable
fun ComicPanel(
    panelNumber: Int,
    caption: String,
    coverSeed: Int,
    modifier: Modifier = Modifier,
    panelHeight: androidx.compose.ui.unit.Dp = 230.dp
) {
    val pasangan = PasanganCover[abs(coverSeed + panelNumber) % PasanganCover.size]

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(panelHeight)
                    .clip(RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp))
            ) {
                Canvas(modifier = Modifier.fillMaxWidth().height(panelHeight)) {
                    // Latar panel.
                    drawRect(
                        brush = Brush.verticalGradient(
                            listOf(pasangan.first.copy(alpha = 0.92f), pasangan.second)
                        )
                    )

                    val putih = Color.White.copy(alpha = 0.22f)
                    val gelap = Color.Black.copy(alpha = 0.18f)

                    // Garis cakrawala atau garis kecepatan, bergantung nomor panel.
                    when (panelNumber % 4) {
                        0 -> {
                            // Pemandangan: cakrawala + matahari.
                            drawCircle(
                                color = putih,
                                radius = size.minDimension * 0.18f,
                                center = Offset(size.width * 0.74f, size.height * 0.3f)
                            )
                            drawRect(
                                color = gelap,
                                topLeft = Offset(0f, size.height * 0.62f),
                                size = Size(size.width, size.height * 0.38f)
                            )
                        }
                        1 -> {
                            // Garis kecepatan diagonal untuk adegan aksi.
                            repeat(9) { i ->
                                val y = size.height * (i / 9f)
                                drawLine(
                                    color = if (i % 2 == 0) putih else gelap,
                                    start = Offset(0f, y),
                                    end = Offset(size.width, y + size.height * 0.1f),
                                    strokeWidth = 6f
                                )
                            }
                        }
                        2 -> {
                            // Dua siluet tokoh berhadapan.
                            drawRoundRect(
                                color = gelap,
                                topLeft = Offset(size.width * 0.16f, size.height * 0.34f),
                                size = Size(size.width * 0.18f, size.height * 0.66f),
                                cornerRadius = androidx.compose.ui.geometry.CornerRadius(18f, 18f)
                            )
                            drawCircle(
                                color = gelap,
                                radius = size.width * 0.07f,
                                center = Offset(size.width * 0.25f, size.height * 0.28f)
                            )
                            drawRoundRect(
                                color = gelap,
                                topLeft = Offset(size.width * 0.66f, size.height * 0.4f),
                                size = Size(size.width * 0.16f, size.height * 0.6f),
                                cornerRadius = androidx.compose.ui.geometry.CornerRadius(18f, 18f)
                            )
                            drawCircle(
                                color = gelap,
                                radius = size.width * 0.06f,
                                center = Offset(size.width * 0.74f, size.height * 0.34f)
                            )
                        }
                        else -> {
                            // Pola gelombang untuk adegan tenang.
                            val titik = 40
                            repeat(titik) { i ->
                                val x = size.width * (i / titik.toFloat())
                                val y = size.height * 0.5f +
                                    sin(i * 0.5f + panelNumber) * size.height * 0.12f
                                drawCircle(
                                    color = putih,
                                    radius = size.width * 0.012f,
                                    center = Offset(x, y)
                                )
                            }
                            drawRect(
                                color = gelap,
                                topLeft = Offset(0f, size.height * 0.78f),
                                size = Size(size.width, size.height * 0.22f)
                            )
                        }
                    }

                    // Bingkai panel.
                    drawRect(
                        color = Color.Black.copy(alpha = 0.35f),
                        style = androidx.compose.ui.graphics.drawscope.Stroke(width = 5f)
                    )
                }

                Text(
                    text = "PANEL $panelNumber",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.labelSmall,
                    modifier = Modifier.padding(10.dp)
                )
            }

            Text(
                text = caption,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(12.dp)
            )
        }
    }
}
