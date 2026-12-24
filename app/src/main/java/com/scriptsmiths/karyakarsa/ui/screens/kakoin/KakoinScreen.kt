package com.scriptsmiths.karyakarsa.ui.screens.kakoin

import com.scriptsmiths.karyakarsa.ui.components.klikBerskala
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingDown
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.scriptsmiths.karyakarsa.data.local.TransactionEntity
import com.scriptsmiths.karyakarsa.data.model.TransactionType
import com.scriptsmiths.karyakarsa.data.repository.KakoinPackage
import com.scriptsmiths.karyakarsa.ui.AppViewModelProvider
import com.scriptsmiths.karyakarsa.ui.components.EmptyState
import com.scriptsmiths.karyakarsa.ui.components.InfoBanner
import com.scriptsmiths.karyakarsa.ui.components.formatKakoin
import com.scriptsmiths.karyakarsa.ui.components.KonfirmasiTransaksiDialog
import com.scriptsmiths.karyakarsa.ui.theme.KuningKarsa
import com.scriptsmiths.karyakarsa.ui.theme.KuningKarsaTua
import com.scriptsmiths.karyakarsa.ui.theme.TintaGelap
import com.scriptsmiths.karyakarsa.ui.theme.UkuranKaryaKarsa
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Halaman Kakoin.
 *
 * Berisi saldo, informasi tentang Kakoin, paket pembelian (simulasi), ringkasan pemakaian,
 * dan riwayat transaksi. Setiap pembelian wajib melewati dialog konfirmasi.
 */
@Composable
fun KakoinScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val container = AppViewModelProvider.container(context)
    val viewModel: KakoinViewModel =
        viewModel(factory = AppViewModelProvider.kakoinFactory(container))

    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val pendingPackage by viewModel.packagePendingConfirm.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.messages.collect { pesan -> snackbarHostState.showSnackbar(pesan) }
    }

    Scaffold(
        modifier = modifier,
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item { KartuSaldo(saldo = state.balance) }

            item {
                RingkasanKakoin(
                    totalMasuk = state.totalTopUp,
                    totalKeluar = state.totalSpend,
                    babTerbuka = state.unlockedChapters
                )
            }

            item {
                InfoBanner(
                    text = "Kakoin adalah koin dalam aplikasi untuk membuka bab premium dan " +
                        "mendukung kreator. Pada aplikasi ini seluruh pembelian bersifat " +
                        "SIMULASI — tidak ada pembayaran sungguhan maupun data kartu.",
                    icon = Icons.Filled.Info,
                    modifier = Modifier.padding(horizontal = UkuranKaryaKarsa.jarakTepi)
                )
            }

            item {
                Text(
                    text = "Beli Kakoin (Simulasi)",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(horizontal = UkuranKaryaKarsa.jarakTepi)
                )
            }

            items(state.packages, key = { it.id }) { paket ->
                KartuPaket(
                    paket = paket,
                    onClick = { viewModel.askBuy(paket) },
                    modifier = Modifier.padding(horizontal = UkuranKaryaKarsa.jarakTepi)
                )
            }

            item {
                Text(
                    text = "Riwayat Transaksi",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(
                        start = UkuranKaryaKarsa.jarakTepi,
                        end = UkuranKaryaKarsa.jarakTepi,
                        top = 6.dp
                    )
                )
            }

            if (state.transactions.isEmpty()) {
                item {
                    EmptyState(
                        icon = Icons.AutoMirrored.Filled.ReceiptLong,
                        title = "Belum ada transaksi",
                        message = "Riwayat pembelian dan penggunaan Kakoin akan muncul di sini."
                    )
                }
            } else {
                items(state.transactions, key = { it.id }) { transaksi ->
                    BarisTransaksi(
                        transaksi = transaksi,
                        modifier = Modifier.padding(horizontal = UkuranKaryaKarsa.jarakTepi)
                    )
                }
            }
        }
    }

    pendingPackage?.let { paket ->
        KonfirmasiTransaksiDialog(
            judul = "Konfirmasi pembelian",
            pesan = "Paket ${paket.name} berisi ${paket.amount} Kakoin" +
                (if (paket.bonus > 0) " dan bonus ${paket.bonus} Kakoin" else "") +
                ". Harga ${paket.priceLabel} (simulasi).",
            saldoSekarang = state.balance,
            jumlah = paket.totalAmount,
            labelSetuju = "Beli sekarang",
            onSetuju = viewModel::confirmBuy,
            onBatal = viewModel::cancelBuy
        )
    }
}

@Composable
private fun KartuSaldo(saldo: Int) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = UkuranKaryaKarsa.jarakTepi, vertical = 12.dp)
            .clip(RoundedCornerShape(UkuranKaryaKarsa.sudutKartu))
            .background(Brush.linearGradient(listOf(KuningKarsa, KuningKarsaTua)))
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Text(
                text = "Saldo Kakoin kamu",
                style = MaterialTheme.typography.labelLarge,
                color = TintaGelap.copy(alpha = 0.8f)
            )
            Spacer(Modifier.height(6.dp))
            Row(
                verticalAlignment = Alignment.Bottom,
                modifier = Modifier.semantics { contentDescription = "Saldo Kakoin" }
            ) {
                Text(
                    text = formatKakoin(saldo),
                    fontSize = if (saldo >= 100_000) 32.sp else 40.sp,
                    fontWeight = FontWeight.Black,
                    color = TintaGelap
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "Kakoin",
                    style = MaterialTheme.typography.titleMedium,
                    color = TintaGelap.copy(alpha = 0.85f),
                    modifier = Modifier.padding(bottom = 6.dp)
                )
            }
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Dipakai untuk membuka bab premium dan mendukung kreator.",
                style = MaterialTheme.typography.bodySmall,
                color = TintaGelap.copy(alpha = 0.75f)
            )
        }
    }
}

@Composable
private fun RingkasanKakoin(totalMasuk: Int, totalKeluar: Int, babTerbuka: Int) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = UkuranKaryaKarsa.jarakTepi),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        KotakRingkasan(
            label = "Total masuk",
            nilai = "+${formatKakoin(totalMasuk)}",
            icon = Icons.AutoMirrored.Filled.TrendingUp,
            modifier = Modifier.weight(1f)
        )
        KotakRingkasan(
            label = "Total keluar",
            nilai = "-${formatKakoin(totalKeluar)}",
            icon = Icons.AutoMirrored.Filled.TrendingDown,
            modifier = Modifier.weight(1f)
        )
        KotakRingkasan(
            label = "Bab terbuka",
            nilai = babTerbuka.toString(),
            icon = Icons.AutoMirrored.Filled.ReceiptLong,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun KotakRingkasan(
    label: String,
    nilai: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(16.dp)
            )
            Spacer(Modifier.height(6.dp))
            // Nilai bisa mencapai tujuh digit, jadi dibatasi satu baris agar kotak tetap rapi.
            Text(
                text = nilai,
                style = MaterialTheme.typography.titleSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun KartuPaket(
    paket: KakoinPackage,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .klikBerskala(onClick = onClick)
            .semantics { contentDescription = "Paket ${paket.name}" },
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = formatKakoin(paket.amount),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = paket.name, style = MaterialTheme.typography.titleSmall)
                Spacer(Modifier.height(2.dp))
                // Keterangan ditulis sebagai satu baris teks supaya tidak pernah
                // bertabrakan dengan harga di kolom kanan.
                Text(
                    text = buildString {
                        append(if (paket.bonus > 0) {
                            "${paket.amount} + bonus ${paket.bonus} Kakoin"
                        } else {
                            "${paket.amount} Kakoin"
                        })
                        if (paket.isBestValue) append(" · Paling hemat")
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = if (paket.isBestValue) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(text = paket.priceLabel, style = MaterialTheme.typography.titleSmall)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.AddCircle,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(Modifier.width(3.dp))
                    Text(
                        text = "Beli",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

@Composable
private fun BarisTransaksi(transaksi: TransactionEntity, modifier: Modifier = Modifier) {
    val masuk = transaksi.amount >= 0
    val warna = if (masuk) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.error
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(warna.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (masuk) {
                        Icons.AutoMirrored.Filled.TrendingUp
                    } else {
                        Icons.AutoMirrored.Filled.TrendingDown
                    },
                    contentDescription = null,
                    tint = warna,
                    modifier = Modifier.size(17.dp)
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = transaksi.description,
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 2
                )
                Text(
                    text = "${labelJenis(transaksi.type)} · ${formatTanggal(transaksi.createdAt)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.width(8.dp))
            Text(
                text = "${if (masuk) "+" else ""}${formatKakoin(transaksi.amount)}",
                style = MaterialTheme.typography.titleSmall,
                color = warna
            )
        }
    }
}

private fun labelJenis(type: TransactionType): String = type.label

private fun formatTanggal(waktu: Long): String {
    val formatter = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.forLanguageTag("id-ID"))
    return formatter.format(Date(waktu))
}
