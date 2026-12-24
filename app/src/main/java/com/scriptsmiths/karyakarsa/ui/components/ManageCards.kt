package com.scriptsmiths.karyakarsa.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.scriptsmiths.karyakarsa.data.local.WorkWithChapterCount
import com.scriptsmiths.karyakarsa.ui.theme.UkuranKaryaKarsa

/**
 * Kartu satu karya pada halaman pengelolaan, lengkap dengan empat aksi CRUD.
 *
 * Komponen ini dipakai bersama oleh halaman "Karya Saya" (pengguna) dan halaman kelola karya
 * (admin) sehingga kedua peran melihat susunan aksi yang sama: lihat, ubah, kelola bab, hapus.
 */
@Composable
fun KelolaKaryaCard(
    item: WorkWithChapterCount,
    onLihat: () -> Unit,
    onUbah: () -> Unit,
    onKelolaBab: () -> Unit,
    onHapus: () -> Unit,
    modifier: Modifier = Modifier,
    tampilkanPemilik: Boolean = false
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(UkuranKaryaKarsa.sudutKartu))
            .semantics { contentDescription = "Kelola karya ${item.title}" },
        shape = RoundedCornerShape(UkuranKaryaKarsa.sudutKartu),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onLihat)
                    .padding(12.dp)
            ) {
                WorkCover(
                    title = item.title,
                    coverSeed = item.coverSeed,
                    type = item.type,
                    width = 62.dp,
                    height = 88.dp,
                    showTitle = false
                )
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = item.author,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(6.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        GenreTag(label = item.type.label, highlight = true)
                        Spacer(Modifier.width(6.dp))
                        GenreTag(label = item.genre.label)
                    }
                    Spacer(Modifier.height(6.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.MenuBook,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "${item.chapterCount} bab",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (item.chapterCount == 0) {
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "belum bisa dibaca",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                    if (tampilkanPemilik) {
                        Text(
                            text = item.ownerName?.let { "Diunggah oleh $it" }
                                ?: "Katalog bawaan aplikasi",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TombolAksiKartu(
                    label = "Ubah",
                    icon = Icons.Filled.Edit,
                    deskripsi = "Ubah karya ${item.title}",
                    onClick = onUbah
                )
                TombolAksiKartu(
                    label = "Bab",
                    icon = Icons.Filled.Layers,
                    deskripsi = "Kelola bab karya ${item.title}",
                    onClick = onKelolaBab
                )
                TombolAksiKartu(
                    label = "Hapus",
                    icon = Icons.Filled.Delete,
                    deskripsi = "Hapus karya ${item.title}",
                    onClick = onHapus,
                    merah = true
                )
            }
        }
    }
}

@Composable
private fun TombolAksiKartu(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    deskripsi: String,
    onClick: () -> Unit,
    merah: Boolean = false
) {
    val warna = if (merah) {
        MaterialTheme.colorScheme.error
    } else {
        MaterialTheme.colorScheme.primary
    }
    TextButton(
        onClick = onClick,
        modifier = Modifier.semantics { contentDescription = deskripsi }
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = warna,
            modifier = Modifier.size(16.dp)
        )
        Spacer(Modifier.width(6.dp))
        Text(text = label, style = MaterialTheme.typography.labelLarge, color = warna)
    }
}
