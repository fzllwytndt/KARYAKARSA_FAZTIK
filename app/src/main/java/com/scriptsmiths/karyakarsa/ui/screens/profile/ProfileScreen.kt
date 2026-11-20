package com.scriptsmiths.karyakarsa.ui.screens.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.scriptsmiths.karyakarsa.data.model.ReaderTheme
import com.scriptsmiths.karyakarsa.data.prefs.UserPreferencesRepository
import com.scriptsmiths.karyakarsa.ui.AppViewModelProvider
import com.scriptsmiths.karyakarsa.ui.components.KakoinPill
import com.scriptsmiths.karyakarsa.ui.components.KonfirmasiDialog
import com.scriptsmiths.karyakarsa.ui.theme.UkuranKaryaKarsa

/**
 * Halaman Profil.
 *
 * Menampilkan identitas pengguna, statistik pemakaian, pengaturan kenyamanan baca,
 * identitas kelompok pengembang, dan tombol reset data simulasi.
 */
@Composable
fun ProfileScreen(
    onGoToKakoin: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val container = AppViewModelProvider.container(context)
    val viewModel: ProfileViewModel =
        viewModel(factory = AppViewModelProvider.profileFactory(container))

    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var sedangUbahNama by remember { mutableStateOf(false) }
    var namaSementara by remember { mutableStateOf("") }
    var konfirmasiReset by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.messages.collect { pesan -> snackbarHostState.showSnackbar(pesan) }
    }

    Scaffold(
        modifier = modifier,
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(bottom = 28.dp)
        ) {
            // Identitas pengguna
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(UkuranKaryaKarsa.jarakTepi),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(66.dp)
                        .clip(RoundedCornerShape(33.dp))
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = state.initial,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
                Spacer(Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = state.displayName,
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.semantics { contentDescription = "Nama pengguna" }
                    )
                    Text(
                        text = "Pembaca KARYAKARSA FAZTIK",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(8.dp))
                    KakoinPill(balance = state.kakoinBalance, onClick = onGoToKakoin)
                }
                IconButton(
                    onClick = {
                        namaSementara = state.displayName
                        sedangUbahNama = true
                    },
                    modifier = Modifier.semantics { contentDescription = "Ubah nama tampilan" }
                ) {
                    Icon(imageVector = Icons.Filled.Edit, contentDescription = null)
                }
            }

            // Statistik
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = UkuranKaryaKarsa.jarakTepi),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                KotakStatistik(
                    label = "Tersimpan",
                    nilai = state.savedCount.toString(),
                    icon = Icons.Filled.Bookmark,
                    modifier = Modifier.weight(1f)
                )
                KotakStatistik(
                    label = "Dibaca",
                    nilai = state.readCount.toString(),
                    icon = Icons.AutoMirrored.Filled.MenuBook,
                    modifier = Modifier.weight(1f)
                )
                KotakStatistik(
                    label = "Bab terbuka",
                    nilai = state.unlockedCount.toString(),
                    icon = Icons.Filled.LockOpen,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(Modifier.height(20.dp))

            // Pengaturan baca
            Column(modifier = Modifier.padding(horizontal = UkuranKaryaKarsa.jarakTepi)) {
                Text(text = "Pengaturan Baca", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "Ukuran teks",
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = "${state.fontSize.toInt()} sp",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Slider(
                    value = state.fontSize,
                    onValueChange = viewModel::setFontSize,
                    valueRange = UserPreferencesRepository.MIN_FONT_SIZE..
                        UserPreferencesRepository.MAX_FONT_SIZE,
                    steps = 11
                )
                Spacer(Modifier.height(6.dp))
                Text(text = "Tema baca", style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ReaderTheme.entries.forEach { pilihan ->
                        FilterChip(
                            selected = state.readerTheme == pilihan,
                            onClick = { viewModel.setReaderTheme(pilihan) },
                            label = { Text(pilihan.label) }
                        )
                    }
                }
            }

            Spacer(Modifier.height(22.dp))

            // Identitas kelompok
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = UkuranKaryaKarsa.jarakTepi),
                shape = RoundedCornerShape(UkuranKaryaKarsa.sudutKartu),
                color = MaterialTheme.colorScheme.surfaceVariant
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.Groups,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "Kelompok 10 — ScriptSmiths",
                            style = MaterialTheme.typography.titleSmall
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    listOf(
                        "Rico Adicahyo Nirwikoro",
                        "Muhammad Syarif",
                        "Faizal Wiyatnodito"
                    ).forEach { anggota ->
                        Text(
                            text = "• $anggota",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "KARYAKARSA FAZTIK v1.0 — replika pembelajaran untuk tugas mata " +
                            "kuliah pengujian aplikasi mobile. Seluruh karya, cover, dan " +
                            "transaksi di dalamnya adalah data contoh buatan kelompok.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(Modifier.height(20.dp))

            // Reset data simulasi
            Column(modifier = Modifier.padding(horizontal = UkuranKaryaKarsa.jarakTepi)) {
                Text(text = "Data Simulasi", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Mengembalikan saldo, koleksi, progres baca, dan riwayat transaksi " +
                        "ke kondisi awal. Berguna sebelum menjalankan ulang skenario pengujian.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(10.dp))
                Button(
                    onClick = { konfirmasiReset = true },
                    modifier = Modifier.semantics {
                        contentDescription = "Reset data simulasi"
                    }
                ) {
                    Icon(
                        imageVector = Icons.Filled.RestartAlt,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text("Reset data simulasi")
                }
            }
        }
    }

    if (sedangUbahNama) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { sedangUbahNama = false },
            title = { Text("Ubah nama tampilan") },
            text = {
                OutlinedTextField(
                    value = namaSementara,
                    onValueChange = { namaSementara = it },
                    singleLine = true,
                    label = { Text("Nama") },
                    modifier = Modifier.semantics {
                        contentDescription = "Kolom nama tampilan"
                    }
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.setDisplayName(namaSementara)
                        sedangUbahNama = false
                    }
                ) { Text("Simpan") }
            },
            dismissButton = {
                androidx.compose.material3.TextButton(
                    onClick = { sedangUbahNama = false }
                ) { Text("Batal") }
            }
        )
    }

    if (konfirmasiReset) {
        KonfirmasiDialog(
            judul = "Reset data simulasi?",
            pesan = "Saldo Kakoin kembali ke 1.000.000, koleksi dikosongkan, progres baca dihapus, " +
                "dan riwayat transaksi diisi ulang dengan data contoh.",
            labelSetuju = "Reset",
            onSetuju = {
                viewModel.resetSimulationData()
                konfirmasiReset = false
            },
            onBatal = { konfirmasiReset = false }
        )
    }
}

@Composable
private fun KotakStatistik(
    label: String,
    nilai: String,
    icon: ImageVector,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(16.dp)
            )
            Spacer(Modifier.height(6.dp))
            Text(text = nilai, style = MaterialTheme.typography.titleMedium)
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
