package com.scriptsmiths.karyakarsa.ui.screens.profile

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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.scriptsmiths.karyakarsa.data.model.ThemeMode
import com.scriptsmiths.karyakarsa.data.repository.HasilSandi
import com.scriptsmiths.karyakarsa.data.repository.StatusSinkron
import com.scriptsmiths.karyakarsa.ui.theme.UkuranKaryaKarsa
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Bagian "Tampilan": pilihan mode terang, gelap, atau ikuti sistem. */
@Composable
fun BagianTampilan(
    mode: ThemeMode,
    onPilih: (ThemeMode) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Text(text = "Tampilan", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(4.dp))
        Text(
            text = "Berlaku untuk seluruh aplikasi dan tetap tersimpan saat aplikasi ditutup.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ThemeMode.entries.forEach { pilihan ->
                FilterChip(
                    selected = mode == pilihan,
                    onClick = { onPilih(pilihan) },
                    label = { Text(pilihan.label) },
                    leadingIcon = {
                        Icon(
                            imageVector = when (pilihan) {
                                ThemeMode.SISTEM -> Icons.Filled.PhoneAndroid
                                ThemeMode.TERANG -> Icons.Filled.LightMode
                                ThemeMode.GELAP -> Icons.Filled.DarkMode
                            },
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    },
                    modifier = Modifier.semantics { contentDescription = "Mode tampilan ${pilihan.label}" }
                )
            }
        }
    }
}

/** Kartu status sinkronisasi data pembaca ke server beserta tombol sinkron manual. */
@Composable
fun KartuSinkronisasi(
    status: StatusSinkron,
    onSinkronkan: () -> Unit,
    modifier: Modifier = Modifier
) {
    val (ikon, judul, keterangan) = when {
        status.sedangProses -> Triple(Icons.Filled.CloudSync, "Menyinkronkan…", "Mengirim dan mengambil data akunmu.")
        status.adaTertunda -> Triple(
            Icons.Filled.CloudOff,
            "Menunggu terkirim",
            status.pesanGalat?.let { "$it. Akan dicoba lagi otomatis." }
                ?: "Perubahan terbaru akan dikirim sebentar lagi."
        )
        status.terakhir > 0L -> Triple(
            Icons.Filled.CloudDone,
            "Tersinkron",
            "Terakhir: ${formatWaktu(status.terakhir)}"
        )
        else -> Triple(Icons.Filled.CloudSync, "Belum tersinkron", "Tekan tombol di bawah untuk menyinkronkan.")
    }
    val bentuk = RoundedCornerShape(UkuranKaryaKarsa.sudutKartu)
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = bentuk,
        color = MaterialTheme.colorScheme.surfaceVariant
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (status.sedangProses) {
                    CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.dp)
                } else {
                    Icon(
                        imageVector = ikon,
                        contentDescription = null,
                        tint = if (status.adaTertunda) MaterialTheme.colorScheme.error
                        else MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Sinkronisasi · $judul",
                        style = MaterialTheme.typography.titleSmall,
                        modifier = Modifier.semantics { contentDescription = "Status sinkronisasi $judul" }
                    )
                    Text(
                        text = keterangan,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = "Koleksi, progres baca, bab terbuka, saldo, dan riwayat Kakoin disimpan di " +
                    "akunmu, jadi tidak hilang saat berganti perangkat.",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(8.dp))
            OutlinedButton(
                onClick = onSinkronkan,
                enabled = !status.sedangProses,
                modifier = Modifier.semantics { contentDescription = "Sinkronkan sekarang" }
            ) {
                Icon(
                    imageVector = Icons.Filled.CloudSync,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text("Sinkronkan sekarang")
            }
        }
    }
}

private fun formatWaktu(epochMs: Long): String =
    SimpleDateFormat("d MMM yyyy, HH:mm", Locale("id", "ID")).format(Date(epochMs))

/**
 * Dialog ganti kata sandi akun yang sedang masuk.
 *
 * [onKirim] menghubungi server; dialog menampilkan galatnya di tempat dan menutup diri hanya
 * bila berhasil.
 */
@Composable
fun DialogGantiSandi(
    onKirim: suspend (lama: String, baru: String) -> HasilSandi,
    onTutup: () -> Unit
) {
    var lama by remember { mutableStateOf("") }
    var baru by remember { mutableStateOf("") }
    var ulang by remember { mutableStateOf("") }
    var terlihat by remember { mutableStateOf(false) }
    var galat by remember { mutableStateOf<String?>(null) }
    var memproses by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    fun kirim() {
        galat = when {
            lama.isEmpty() -> "Kata sandi lama belum diisi"
            baru != ulang -> "Kata sandi baru dan konfirmasinya tidak sama"
            else -> null
        }
        if (galat != null) return
        memproses = true
        scope.launch {
            when (val hasil = onKirim(lama, baru)) {
                HasilSandi.Berhasil -> onTutup()
                is HasilSandi.Gagal -> {
                    galat = hasil.pesan
                    memproses = false
                }
            }
        }
    }

    AlertDialog(
        onDismissRequest = { if (!memproses) onTutup() },
        icon = { Icon(imageVector = Icons.Filled.Lock, contentDescription = null) },
        title = { Text("Ganti kata sandi") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                KolomSandi("Kata sandi lama", lama, terlihat, { lama = it; galat = null }, { terlihat = !terlihat })
                KolomSandi("Kata sandi baru", baru, terlihat, { baru = it; galat = null }, null)
                KolomSandi("Ulangi kata sandi baru", ulang, terlihat, { ulang = it; galat = null }, null)
                Text(
                    text = "Minimal 6 karakter, tanpa spasi. Setelah diganti, perangkat lain perlu masuk ulang.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                galat?.let {
                    Text(
                        text = it,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.semantics { contentDescription = "Pesan kesalahan ganti sandi" }
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = ::kirim,
                enabled = !memproses,
                modifier = Modifier.semantics { contentDescription = "Simpan kata sandi baru" }
            ) {
                if (memproses) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Text("Simpan")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onTutup, enabled = !memproses) { Text("Batal") }
        }
    )
}

@Composable
private fun KolomSandi(
    label: String,
    nilai: String,
    terlihat: Boolean,
    onUbah: (String) -> Unit,
    onToggleTerlihat: (() -> Unit)?
) {
    OutlinedTextField(
        value = nilai,
        onValueChange = onUbah,
        label = { Text(label) },
        singleLine = true,
        visualTransformation = if (terlihat) VisualTransformation.None else PasswordVisualTransformation(),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
        trailingIcon = onToggleTerlihat?.let { aksi ->
            {
                IconButton(
                    onClick = aksi,
                    modifier = Modifier.semantics {
                        contentDescription = if (terlihat) "Sembunyikan kata sandi" else "Tampilkan kata sandi"
                    }
                ) {
                    Icon(
                        imageVector = if (terlihat) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                        contentDescription = null
                    )
                }
            }
        },
        modifier = Modifier
            .fillMaxWidth()
            .semantics { contentDescription = "Kolom $label" }
    )
}
