package com.scriptsmiths.karyakarsa.ui.screens.detail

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
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.RateReview
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.scriptsmiths.karyakarsa.data.repository.HasilSosial
import com.scriptsmiths.karyakarsa.data.repository.HasilUlasan
import com.scriptsmiths.karyakarsa.data.repository.RingkasanUlasan
import com.scriptsmiths.karyakarsa.data.repository.Ulasan
import com.scriptsmiths.karyakarsa.data.repository.ValidasiSosial
import com.scriptsmiths.karyakarsa.ui.components.AvatarInisial
import com.scriptsmiths.karyakarsa.ui.components.BarisBintang
import com.scriptsmiths.karyakarsa.ui.components.PemilihBintang
import com.scriptsmiths.karyakarsa.ui.components.formatTanggal
import com.scriptsmiths.karyakarsa.ui.theme.KuningKarsaTua
import com.scriptsmiths.karyakarsa.ui.theme.UkuranKaryaKarsa
import kotlinx.coroutines.launch

/**
 * Menambahkan bagian "Ulasan Pembaca" ke LazyColumn halaman Detail.
 *
 * Berisi ringkasan bintang, tombol menulis/mengubah ulasan, dan daftar ulasan orang lain.
 */
fun LazyListScope.bagianUlasan(
    state: UlasanUiState,
    onTulis: () -> Unit,
    onHapusMilikku: () -> Unit,
    onHapusUlasan: (Ulasan) -> Unit,
    onMuatLagi: () -> Unit,
    onCobaLagi: () -> Unit
) {
    val data = state.data
    val ulasanLain = state.ulasanLain
    val horizontal = Modifier.padding(horizontal = UkuranKaryaKarsa.jarakTepi)

    item(key = "ulasan-judul") {
        Row(
            modifier = horizontal.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Ulasan Pembaca",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.weight(1f)
            )
            if (data.ringkasan.jumlah > 0) {
                Text(
                    text = "${data.ringkasan.jumlah} ulasan",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }

    when {
        data.memuat -> item(key = "ulasan-memuat") {
            Box(modifier = horizontal.fillMaxWidth().height(80.dp), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(modifier = Modifier.size(26.dp), strokeWidth = 2.dp)
            }
        }

        data.galat != null -> item(key = "ulasan-galat") {
            Column(modifier = horizontal.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = data.galat,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                TextButton(onClick = onCobaLagi) { Text("Coba lagi") }
            }
        }

        else -> {
            item(key = "ulasan-ringkasan") {
                RingkasanBintang(data.ringkasan, modifier = horizontal)
            }

            item(key = "ulasan-aksi") {
                Column(modifier = horizontal.fillMaxWidth()) {
                    when {
                        state.pemilikKarya -> Text(
                            text = "Penulis tidak dapat menilai karyanya sendiri.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        state.bolehMenulis && data.milikku == null -> Button(
                            onClick = onTulis,
                            modifier = Modifier
                                .fillMaxWidth()
                                .semantics { contentDescription = "Tulis ulasan" }
                        ) {
                            Icon(Icons.Filled.RateReview, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Tulis ulasan")
                        }

                        data.milikku != null -> KartuUlasanKu(
                            ulasan = data.milikku,
                            onUbah = onTulis,
                            onHapus = onHapusMilikku
                        )
                    }
                }
            }

            if (ulasanLain.isEmpty() && data.milikku == null && !state.pemilikKarya) {
                item(key = "ulasan-kosong") {
                    Text(
                        text = "Belum ada ulasan. Jadilah yang pertama menilai karya ini.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = horizontal
                    )
                }
            }

            items(ulasanLain.size, key = { "ulasan-${ulasanLain[it].id}" }) { indeks ->
                val ulasan = ulasanLain[indeks]
                BarisUlasan(
                    ulasan = ulasan,
                    bolehHapus = state.isAdmin,
                    onHapus = { onHapusUlasan(ulasan) },
                    modifier = horizontal
                )
            }

            if (data.adaLagi) {
                item(key = "ulasan-lagi") {
                    Box(modifier = horizontal.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        OutlinedButton(
                            onClick = onMuatLagi,
                            enabled = !data.memuatLagi,
                            modifier = Modifier.semantics { contentDescription = "Muat ulasan lainnya" }
                        ) {
                            if (data.memuatLagi) {
                                CircularProgressIndicator(Modifier.size(16.dp), strokeWidth = 2.dp)
                                Spacer(Modifier.width(8.dp))
                            }
                            Text("Muat ulasan lainnya")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RingkasanBintang(ringkasan: RingkasanUlasan, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(UkuranKaryaKarsa.sudutKartu),
        color = MaterialTheme.colorScheme.surfaceVariant
    ) {
        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = if (ringkasan.jumlah == 0) "–" else "%.1f".format(java.util.Locale.US, ringkasan.rataRata),
                    style = MaterialTheme.typography.headlineMedium,
                    modifier = Modifier.semantics { contentDescription = "Rata-rata ulasan" }
                )
                BarisBintang(nilai = ringkasan.rataRata, ukuran = 14.dp)
                Spacer(Modifier.height(2.dp))
                Text(
                    text = if (ringkasan.jumlah == 0) "belum ada" else "dari ${ringkasan.jumlah} ulasan",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.width(18.dp))
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                for (bintang in 5 downTo 1) {
                    val jumlah = ringkasan.sebaran.getOrElse(bintang - 1) { 0 }
                    val bagian = if (ringkasan.jumlah == 0) 0f else jumlah.toFloat() / ringkasan.jumlah
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "$bintang",
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier.width(12.dp)
                        )
                        LinearProgressIndicator(
                            progress = { bagian },
                            color = KuningKarsaTua,
                            trackColor = MaterialTheme.colorScheme.outline,
                            drawStopIndicator = {},
                            modifier = Modifier
                                .weight(1f)
                                .height(6.dp)
                                .padding(horizontal = 6.dp)
                        )
                        Text(
                            text = "$jumlah",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.width(22.dp),
                            textAlign = TextAlign.End
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun KartuUlasanKu(ulasan: Ulasan, onUbah: () -> Unit, onHapus: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.primaryContainer,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "Ulasanmu",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.weight(1f)
                )
                IconButton(
                    onClick = onUbah,
                    modifier = Modifier.semantics { contentDescription = "Ubah ulasanku" }
                ) { Icon(Icons.Filled.Edit, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimaryContainer) }
                IconButton(
                    onClick = onHapus,
                    modifier = Modifier.semantics { contentDescription = "Hapus ulasanku" }
                ) { Icon(Icons.Filled.Delete, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimaryContainer) }
            }
            BarisBintang(nilai = ulasan.rating.toDouble(), ukuran = 16.dp)
            if (ulasan.isi.isNotBlank()) {
                Spacer(Modifier.height(6.dp))
                Text(
                    text = ulasan.isi,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }
    }
}

@Composable
private fun BarisUlasan(
    ulasan: Ulasan,
    bolehHapus: Boolean,
    onHapus: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(modifier = modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
        AvatarInisial(nama = ulasan.displayName)
        Spacer(Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = ulasan.displayName, style = MaterialTheme.typography.titleSmall)
            Row(verticalAlignment = Alignment.CenterVertically) {
                BarisBintang(nilai = ulasan.rating.toDouble(), ukuran = 13.dp)
                Spacer(Modifier.width(8.dp))
                Text(
                    text = formatTanggal(ulasan.diubah),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (ulasan.isi.isNotBlank()) {
                Spacer(Modifier.height(4.dp))
                Text(text = ulasan.isi, style = MaterialTheme.typography.bodyMedium)
            }
        }
        if (bolehHapus) {
            IconButton(
                onClick = onHapus,
                modifier = Modifier.semantics { contentDescription = "Hapus ulasan ${ulasan.displayName}" }
            ) { Icon(Icons.Filled.Delete, contentDescription = null, tint = MaterialTheme.colorScheme.error) }
        }
    }
}

/**
 * Dialog menulis atau mengubah ulasan. [onKirim] menghubungi server; galatnya ditampilkan di
 * dalam dialog dan dialog hanya menutup diri bila berhasil.
 */
@Composable
fun DialogUlasan(
    ulasanAwal: Ulasan?,
    onKirim: suspend (rating: Int, isi: String) -> HasilSosial<HasilUlasan>,
    onTutup: () -> Unit
) {
    var rating by remember { mutableIntStateOf(ulasanAwal?.rating ?: 0) }
    var isi by remember { mutableStateOf(ulasanAwal?.isi.orEmpty()) }
    var galat by remember { mutableStateOf<String?>(null) }
    var memproses by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    AlertDialog(
        onDismissRequest = { if (!memproses) onTutup() },
        title = { Text(if (ulasanAwal == null) "Tulis ulasan" else "Ubah ulasan") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Berapa bintang untuk karya ini?", style = MaterialTheme.typography.bodyMedium)
                PemilihBintang(nilai = rating, onPilih = { rating = it; galat = null })
                OutlinedTextField(
                    value = isi,
                    onValueChange = { if (it.length <= ValidasiSosial.MAKS_ISI) { isi = it; galat = null } },
                    label = { Text("Ulasan (opsional)") },
                    minLines = 3,
                    maxLines = 5,
                    supportingText = { Text("${isi.length}/${ValidasiSosial.MAKS_ISI} karakter") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .semantics { contentDescription = "Kolom isi ulasan" }
                )
                galat?.let {
                    Text(
                        text = it,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.semantics { contentDescription = "Pesan kesalahan ulasan" }
                    )
                }
            }
        },
        confirmButton = {
            Button(
                enabled = !memproses,
                onClick = {
                    memproses = true
                    scope.launch {
                        when (val hasil = onKirim(rating, isi)) {
                            is HasilSosial.Berhasil -> onTutup()
                            is HasilSosial.Gagal -> {
                                galat = hasil.pesan
                                memproses = false
                            }
                        }
                    }
                },
                modifier = Modifier.semantics { contentDescription = "Kirim ulasan" }
            ) {
                if (memproses) CircularProgressIndicator(Modifier.size(16.dp), strokeWidth = 2.dp, color = MaterialTheme.colorScheme.onPrimary)
                else Text("Kirim")
            }
        },
        dismissButton = { TextButton(onClick = onTutup, enabled = !memproses) { Text("Batal") } }
    )
}
