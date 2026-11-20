package com.scriptsmiths.karyakarsa.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp

/**
 * Dialog konfirmasi transaksi Kakoin.
 *
 * Seluruh transaksi pada aplikasi ini bersifat simulasi; dialog ini wajib muncul sebelum
 * saldo berubah, sesuai kebutuhan F-54 pada PRD.
 */
@Composable
fun KonfirmasiTransaksiDialog(
    judul: String,
    pesan: String,
    saldoSekarang: Int,
    jumlah: Int,
    labelSetuju: String,
    onSetuju: () -> Unit,
    onBatal: () -> Unit,
    icon: ImageVector = Icons.Filled.ShoppingCart,
    saldoSetelah: Int = saldoSekarang + jumlah
) {
    AlertDialog(
        onDismissRequest = onBatal,
        icon = { Icon(imageVector = icon, contentDescription = null) },
        title = { Text(judul) },
        text = {
            Column {
                Text(text = pesan, style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.height(12.dp))
                BarisRincian(label = "Saldo sekarang", nilai = "${formatKakoin(saldoSekarang)} Kakoin")
                BarisRincian(
                    label = if (jumlah >= 0) "Penambahan" else "Pengurangan",
                    nilai = "${if (jumlah >= 0) "+" else ""}${formatKakoin(jumlah)} Kakoin"
                )
                BarisRincian(
                    label = "Saldo setelah transaksi",
                    nilai = "${formatKakoin(saldoSetelah)} Kakoin",
                    tebal = true
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "Catatan: transaksi ini hanya simulasi untuk keperluan pengujian. " +
                        "Tidak ada pembayaran sungguhan.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        confirmButton = {
            Button(onClick = onSetuju) { Text(labelSetuju) }
        },
        dismissButton = {
            TextButton(onClick = onBatal) { Text("Batal") }
        }
    )
}

/** Dialog ketika saldo Kakoin tidak mencukupi. */
@Composable
fun SaldoTidakCukupDialog(
    dibutuhkan: Int,
    saldo: Int,
    onTopUp: () -> Unit,
    onTutup: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onTutup,
        icon = { Icon(imageVector = Icons.Filled.Lock, contentDescription = null) },
        title = { Text("Saldo Kakoin belum cukup") },
        text = {
            Column {
                Text(
                    text = "Bab ini membutuhkan ${formatKakoin(dibutuhkan)} Kakoin, sedangkan saldo " +
                        "kamu ${formatKakoin(saldo)} Kakoin. Kurang ${formatKakoin(dibutuhkan - saldo)} Kakoin lagi.",
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "Kamu bisa menambah Kakoin lewat halaman Kakoin (simulasi).",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        confirmButton = {
            Button(onClick = onTopUp) { Text("Ke halaman Kakoin") }
        },
        dismissButton = {
            TextButton(onClick = onTutup) { Text("Nanti saja") }
        }
    )
}

/** Dialog konfirmasi umum (hapus koleksi, reset data simulasi). */
@Composable
fun KonfirmasiDialog(
    judul: String,
    pesan: String,
    labelSetuju: String,
    onSetuju: () -> Unit,
    onBatal: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onBatal,
        title = { Text(judul) },
        text = { Text(pesan) },
        confirmButton = { Button(onClick = onSetuju) { Text(labelSetuju) } },
        dismissButton = { TextButton(onClick = onBatal) { Text("Batal") } }
    )
}

@Composable
private fun BarisRincian(label: String, nilai: String, tebal: Boolean = false) {
    Row(
        modifier = Modifier.height(24.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f)
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = nilai,
            style = if (tebal) {
                MaterialTheme.typography.titleSmall
            } else {
                MaterialTheme.typography.bodySmall
            }
        )
    }
}
