package com.scriptsmiths.karyakarsa.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.scriptsmiths.karyakarsa.data.model.WorkType
import com.scriptsmiths.karyakarsa.ui.theme.PasanganCover
import com.scriptsmiths.karyakarsa.ui.theme.UkuranKaryaKarsa
import kotlin.math.abs

/**
 * Cover karya yang digambar secara prosedural.
 *
 * Aplikasi ini sengaja tidak memuat berkas gambar dari internet maupun aset berhak cipta.
 * Setiap cover dibangun dari gradien, pola geometris, dan judul karya — hasilnya selalu sama
 * untuk karya yang sama karena pola ditentukan oleh `coverSeed` dan panjang judul.
 */
@Composable
fun WorkCover(
    title: String,
    coverSeed: Int,
    type: WorkType,
    modifier: Modifier = Modifier,
    width: Dp = UkuranKaryaKarsa.lebarCoverBesar,
    height: Dp = UkuranKaryaKarsa.tinggiCoverBesar,
    showTitle: Boolean = true,
    cornerRadius: Dp = UkuranKaryaKarsa.sudutCover
) {
    val pasangan = PasanganCover[abs(coverSeed) % PasanganCover.size]

    Box(
        modifier = modifier
            .size(width = width, height = height)
            .clip(RoundedCornerShape(cornerRadius))
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            // Lapis 1: gradien dasar.
            drawRect(
                brush = Brush.linearGradient(
                    colors = listOf(pasangan.first, pasangan.second),
                    start = Offset.Zero,
                    end = Offset(size.width, size.height)
                )
            )

            // Lapis 2: pola geometris yang berbeda untuk novel dan komik.
            val putihTipis = Color.White.copy(alpha = 0.14f)
            val putihSangatTipis = Color.White.copy(alpha = 0.07f)

            if (type == WorkType.NOVEL) {
                // Garis-garis diagonal menyerupai halaman yang membuka.
                val jumlahGaris = 7
                val langkah = size.height / jumlahGaris
                repeat(jumlahGaris) { i ->
                    val y = langkah * i + (coverSeed % 3) * 4f
                    drawLine(
                        color = if (i % 2 == 0) putihTipis else putihSangatTipis,
                        start = Offset(0f, y),
                        end = Offset(size.width, y + size.height * 0.22f),
                        strokeWidth = size.height * 0.035f
                    )
                }
                // Lingkaran besar sebagai aksen.
                drawCircle(
                    color = putihSangatTipis,
                    radius = size.width * 0.52f,
                    center = Offset(size.width * 0.82f, size.height * 0.18f)
                )
            } else {
                // Kotak-kotak panel menyerupai tata letak komik.
                val kolom = 3
                val baris = 4
                val lebarKotak = size.width / kolom
                val tinggiKotak = size.height / baris
                repeat(baris) { b ->
                    repeat(kolom) { k ->
                        if ((b + k + coverSeed) % 3 != 0) return@repeat
                        drawRect(
                            color = putihTipis,
                            topLeft = Offset(k * lebarKotak, b * tinggiKotak),
                            size = Size(lebarKotak * 0.86f, tinggiKotak * 0.86f)
                        )
                    }
                }
            }

            // Lapis 3: gelap di bagian bawah agar judul tetap terbaca.
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.62f)),
                    startY = size.height * 0.45f,
                    endY = size.height
                )
            )
        }

        if (showTitle) {
            Text(
                text = title,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = if (height > 160.dp) 13.sp else 11.sp,
                lineHeight = if (height > 160.dp) 17.sp else 14.sp,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Start,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(horizontal = 8.dp, vertical = 8.dp)
            )
        }

        // Label kecil jenis karya di sudut kanan atas.
        Badge(
            text = type.label,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(6.dp)
        )
    }
}

/** Label kecil berlatar gelap transparan, dipakai di atas cover. */
@Composable
private fun Badge(text: String, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(Color.Black.copy(alpha = 0.45f))
            .padding(horizontal = 6.dp, vertical = 2.dp)
    ) {
        Text(
            text = text,
            color = Color.White,
            fontSize = 9.sp,
            fontWeight = FontWeight.SemiBold,
            style = MaterialTheme.typography.labelSmall
        )
    }
}
