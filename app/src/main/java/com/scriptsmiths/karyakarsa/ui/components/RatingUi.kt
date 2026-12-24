package com.scriptsmiths.karyakarsa.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarHalf
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.scriptsmiths.karyakarsa.ui.theme.KuningKarsaTua
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Deretan lima bintang untuk nilai desimal (dibulatkan ke setengah bintang terdekat). */
@Composable
fun BarisBintang(
    nilai: Double,
    modifier: Modifier = Modifier,
    ukuran: Dp = 16.dp
) {
    val dibulatkan = Math.round(nilai * 2) / 2.0
    Row(
        modifier = modifier.semantics { contentDescription = "Rating $nilai dari 5" },
        horizontalArrangement = Arrangement.spacedBy(1.dp)
    ) {
        for (i in 1..5) {
            val ikon = when {
                dibulatkan >= i -> Icons.Filled.Star
                dibulatkan >= i - 0.5 -> Icons.Filled.StarHalf
                else -> Icons.Filled.StarBorder
            }
            Icon(
                imageVector = ikon,
                contentDescription = null,
                tint = KuningKarsaTua,
                modifier = Modifier.size(ukuran)
            )
        }
    }
}

/** Lima bintang yang bisa diketuk untuk memilih nilai 1–5. */
@Composable
fun PemilihBintang(
    nilai: Int,
    onPilih: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(modifier = modifier, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
        for (i in 1..5) {
            IconButton(
                onClick = { onPilih(i) },
                modifier = Modifier
                    .size(44.dp)
                    .semantics {
                        contentDescription = "Bintang $i" + if (i == nilai) ", terpilih" else ""
                    }
            ) {
                Icon(
                    imageVector = if (i <= nilai) Icons.Filled.Star else Icons.Filled.StarBorder,
                    contentDescription = null,
                    tint = KuningKarsaTua,
                    modifier = Modifier.size(34.dp)
                )
            }
        }
    }
}

/** Lingkaran berisi inisial nama, dipakai pada ulasan dan komentar. */
@Composable
fun AvatarInisial(nama: String, modifier: Modifier = Modifier, ukuran: Dp = 36.dp) {
    val inisial = nama.trim().split(" ").filter { it.isNotBlank() }.take(2)
        .joinToString("") { it.first().uppercase() }.ifEmpty { "?" }
    Box(
        modifier = modifier
            .size(ukuran)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.primaryContainer),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = inisial,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
            fontSize = (ukuran.value * 0.38f).sp,
            fontWeight = FontWeight.Bold
        )
    }
}

private val formatTanggal = ThreadLocal.withInitial {
    SimpleDateFormat("d MMM yyyy", Locale("id", "ID"))
}

private val formatTanggalJam = ThreadLocal.withInitial {
    SimpleDateFormat("d MMM yyyy, HH:mm", Locale("id", "ID"))
}

fun formatTanggal(epochMs: Long): String = formatTanggal.get()!!.format(Date(epochMs))

fun formatTanggalJam(epochMs: Long): String = formatTanggalJam.get()!!.format(Date(epochMs))
