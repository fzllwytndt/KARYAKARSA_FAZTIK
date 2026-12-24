package com.scriptsmiths.karyakarsa.ui.screens.reader

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.scriptsmiths.karyakarsa.data.repository.Komentar
import com.scriptsmiths.karyakarsa.data.repository.ValidasiSosial
import com.scriptsmiths.karyakarsa.ui.components.AvatarInisial
import com.scriptsmiths.karyakarsa.ui.components.formatTanggalJam
import com.scriptsmiths.karyakarsa.ui.theme.UkuranKaryaKarsa

/** Isi lembar bawah "Komentar" pada reader: daftar komentar bab, tombol muat lagi, dan kolom tulis. */
@Composable
fun IsiLembarKomentar(
    nomorBab: Int,
    state: KomentarUiState,
    onIsianBerubah: (String) -> Unit,
    onKirim: () -> Unit,
    onHapus: (Komentar) -> Unit,
    onMuatLagi: () -> Unit,
    onCobaLagi: () -> Unit
) {
    val data = state.data
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .imePadding()
            .navigationBarsPadding()
            .padding(horizontal = UkuranKaryaKarsa.jarakTepi)
            .padding(bottom = 12.dp)
    ) {
        Text(
            text = "Komentar · Bab $nomorBab" + if (data.total > 0) " (${data.total})" else "",
            style = MaterialTheme.typography.titleLarge
        )
        Spacer(Modifier.height(10.dp))

        Box(modifier = Modifier.fillMaxWidth().heightIn(min = 120.dp, max = 380.dp)) {
            when {
                data.memuat -> CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center).size(28.dp),
                    strokeWidth = 2.dp
                )

                data.galat != null -> Column(
                    modifier = Modifier.align(Alignment.Center),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = data.galat,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                    TextButton(onClick = onCobaLagi) { Text("Coba lagi") }
                }

                data.daftar.isEmpty() -> Text(
                    text = "Belum ada komentar di bab ini. Jadilah yang pertama.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.align(Alignment.Center)
                )

                else -> LazyColumn(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    items(data.daftar, key = { it.id }) { komentar ->
                        BarisKomentar(
                            komentar = komentar,
                            bolehHapus = state.bolehHapus(komentar),
                            onHapus = { onHapus(komentar) }
                        )
                    }
                    if (data.adaLagi) {
                        item {
                            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                                OutlinedButton(
                                    onClick = onMuatLagi,
                                    enabled = !data.memuatLagi,
                                    modifier = Modifier.semantics { contentDescription = "Muat komentar lebih lama" }
                                ) { Text(if (data.memuatLagi) "Memuat…" else "Muat komentar lebih lama") }
                            }
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(10.dp))
        if (state.userId == null) {
            Text(
                text = "Masuk untuk menulis komentar.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            data.galatKirim?.let {
                Text(
                    text = it,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier
                        .padding(bottom = 4.dp)
                        .semantics { contentDescription = "Pesan kesalahan komentar" }
                )
            }
            Row(verticalAlignment = Alignment.Bottom) {
                OutlinedTextField(
                    value = data.isian,
                    onValueChange = onIsianBerubah,
                    placeholder = { Text("Tulis komentar…") },
                    maxLines = 3,
                    supportingText = { Text("${data.isian.length}/${ValidasiSosial.MAKS_ISI}") },
                    modifier = Modifier
                        .weight(1f)
                        .semantics { contentDescription = "Kolom tulis komentar" }
                )
                Spacer(Modifier.width(8.dp))
                IconButton(
                    onClick = onKirim,
                    enabled = state.bolehKirim,
                    modifier = Modifier
                        .padding(bottom = 22.dp)
                        .size(48.dp)
                        .semantics { contentDescription = "Kirim komentar" }
                ) {
                    if (data.mengirim) {
                        CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
                    } else {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Send,
                            contentDescription = null,
                            tint = if (state.bolehKirim) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.outline
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BarisKomentar(komentar: Komentar, bolehHapus: Boolean, onHapus: () -> Unit) {
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
        AvatarInisial(nama = komentar.displayName, ukuran = 34.dp)
        Spacer(Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = komentar.displayName,
                    style = MaterialTheme.typography.titleSmall,
                    modifier = Modifier.weight(1f, fill = false)
                )
                if (komentar.penulis) {
                    Spacer(Modifier.width(6.dp))
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer
                    ) {
                        Text(
                            text = "Penulis",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                        )
                    }
                }
            }
            Text(
                text = formatTanggalJam(komentar.dibuat),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(3.dp))
            Text(text = komentar.isi, style = MaterialTheme.typography.bodyMedium)
        }
        if (bolehHapus) {
            IconButton(
                onClick = onHapus,
                modifier = Modifier
                    .size(36.dp)
                    .semantics { contentDescription = "Hapus komentar ${komentar.displayName}" }
            ) {
                Icon(Icons.Filled.Delete, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(20.dp))
            }
        }
    }
}
