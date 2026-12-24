package com.scriptsmiths.karyakarsa.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.scriptsmiths.karyakarsa.data.local.WorkEntity
import com.scriptsmiths.karyakarsa.ui.theme.UkuranKaryaKarsa

/** Kartu karya tegak (poster) untuk daftar mendatar di beranda. */
@Composable
fun WorkPosterCard(
    work: WorkEntity,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {
    val lebar = if (compact) UkuranKaryaKarsa.lebarCoverKecil else UkuranKaryaKarsa.lebarCoverBesar
    val tinggi = if (compact) UkuranKaryaKarsa.tinggiCoverKecil else UkuranKaryaKarsa.tinggiCoverBesar

    Column(
        modifier = modifier
            .width(lebar)
            .clip(RoundedCornerShape(UkuranKaryaKarsa.sudutCover))
            .klikBerskala(onClick = onClick)
            .semantics { contentDescription = "Karya ${work.title}" }
    ) {
        WorkCover(
            title = work.title,
            coverSeed = work.coverSeed,
            type = work.type,
            width = lebar,
            height = tinggi
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = work.title,
            style = MaterialTheme.typography.titleSmall,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = work.author,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Filled.Star,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(13.dp)
            )
            Spacer(Modifier.width(3.dp))
            Text(
                text = work.rating.toString(),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.width(8.dp))
            GenreTag(label = work.genre.label)
        }
    }
}

/** Kartu karya mendatar (baris) untuk hasil pencarian, halaman genre, dan koleksi. */
@Composable
fun WorkRowCard(
    work: WorkEntity,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    trailing: @Composable (() -> Unit)? = null
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(UkuranKaryaKarsa.sudutKartu))
            .klikBerskala(onClick = onClick)
            .semantics { contentDescription = "Karya ${work.title}" },
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            WorkCover(
                title = work.title,
                coverSeed = work.coverSeed,
                type = work.type,
                width = 64.dp,
                height = 92.dp,
                showTitle = false
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = work.title,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = work.author,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    GenreTag(label = work.genre.label)
                    Spacer(Modifier.width(6.dp))
                    GenreTag(label = work.type.label, highlight = true)
                }
                Spacer(Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.Star,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(Modifier.width(3.dp))
                    Text(
                        text = work.rating.toString(),
                        style = MaterialTheme.typography.labelSmall
                    )
                    Spacer(Modifier.width(10.dp))
                    Icon(
                        imageVector = Icons.Outlined.Visibility,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(Modifier.width(3.dp))
                    Text(
                        text = formatPembaca(work.readerCount),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            if (trailing != null) {
                Spacer(Modifier.width(6.dp))
                trailing()
            }
        }
    }
}

/** Kartu "Lanjut Baca" dengan indikator progres bab. */
@Composable
fun ContinueReadingCard(
    title: String,
    author: String,
    coverSeed: Int,
    type: com.scriptsmiths.karyakarsa.data.model.WorkType,
    lastChapter: Int,
    totalChapters: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val progres = if (totalChapters <= 0) 0f else lastChapter.toFloat() / totalChapters

    Surface(
        modifier = modifier
            .width(260.dp)
            .clip(RoundedCornerShape(UkuranKaryaKarsa.sudutKartu))
            .klikBerskala(onClick = onClick)
            .semantics { contentDescription = "Lanjut baca $title" },
        color = MaterialTheme.colorScheme.surfaceVariant
    ) {
        Row(modifier = Modifier.padding(10.dp)) {
            WorkCover(
                title = title,
                coverSeed = coverSeed,
                type = type,
                width = 54.dp,
                height = 78.dp,
                showTitle = false
            )
            Spacer(Modifier.width(10.dp))
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = author,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
                Spacer(Modifier.height(6.dp))
                LinearProgressIndicator(
                    progress = { progres.coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .clip(RoundedCornerShape(4.dp))
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Bab $lastChapter dari $totalChapters",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

/** Label genre/tipe berukuran kecil. */
@Composable
fun GenreTag(
    label: String,
    modifier: Modifier = Modifier,
    highlight: Boolean = false
) {
    val warnaLatar = if (highlight) {
        MaterialTheme.colorScheme.primaryContainer
    } else {
        MaterialTheme.colorScheme.surfaceVariant
    }
    val warnaTeks = if (highlight) {
        MaterialTheme.colorScheme.onPrimaryContainer
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(warnaLatar)
            .padding(horizontal = 7.dp, vertical = 2.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = warnaTeks,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            softWrap = false
        )
    }
}

/** Mengubah jumlah pembaca menjadi bentuk ringkas, misal 182400 menjadi "182,4 rb". */
fun formatPembaca(jumlah: Int): String = when {
    jumlah >= 1_000_000 -> satuDesimal(jumlah / 1_000_000.0) + " jt"
    jumlah >= 1_000 -> satuDesimal(jumlah / 1_000.0) + " rb"
    else -> jumlah.toString()
}

/** Satu angka di belakang koma dengan pemisah desimal gaya Indonesia. */
private fun satuDesimal(nilai: Double): String {
    val dibulatkan = kotlin.math.round(nilai * 10) / 10.0
    val teks = if (dibulatkan % 1.0 == 0.0) dibulatkan.toInt().toString() else dibulatkan.toString()
    return teks.replace('.', ',')
}

/**
 * Memformat jumlah Kakoin dengan pemisah ribuan gaya Indonesia,
 * misalnya 1000000 menjadi "1.000.000". Tanda minus tetap dipertahankan.
 */
fun formatKakoin(nilai: Int): String {
    val negatif = nilai < 0
    val angka = kotlin.math.abs(nilai).toString()
    val hasil = StringBuilder()
    angka.forEachIndexed { indeks, huruf ->
        if (indeks > 0 && (angka.length - indeks) % 3 == 0) hasil.append('.')
        hasil.append(huruf)
    }
    return if (negatif) "-$hasil" else hasil.toString()
}
