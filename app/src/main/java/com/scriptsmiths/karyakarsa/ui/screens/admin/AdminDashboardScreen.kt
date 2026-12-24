package com.scriptsmiths.karyakarsa.ui.screens.admin

import com.scriptsmiths.karyakarsa.ui.components.latarTopBarMerek
import com.scriptsmiths.karyakarsa.ui.components.warnaTopBarMerek
import com.scriptsmiths.karyakarsa.ui.theme.BiruKarsa
import com.scriptsmiths.karyakarsa.ui.theme.MagentaKarsa
import com.scriptsmiths.karyakarsa.ui.theme.KuningKarsaTua
import com.scriptsmiths.karyakarsa.ui.theme.TealKarsa
import com.scriptsmiths.karyakarsa.ui.theme.KoralKarsa
import com.scriptsmiths.karyakarsa.ui.theme.UnguKarsa
import androidx.compose.ui.graphics.Color
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import com.scriptsmiths.karyakarsa.ui.components.klikBerskala
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.automirrored.filled.LibraryBooks
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Groups
import androidx.compose.ui.graphics.luminance
import com.scriptsmiths.karyakarsa.data.model.ThemeMode
import kotlinx.coroutines.launch
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.ManageAccounts
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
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
import com.scriptsmiths.karyakarsa.ui.AppViewModelProvider
import com.scriptsmiths.karyakarsa.ui.components.KonfirmasiDialog
import com.scriptsmiths.karyakarsa.ui.theme.UkuranKaryaKarsa

/**
 * Dasbor Admin.
 *
 * Halaman pertama peran Admin: ringkasan jumlah data, pintasan ke dua halaman pengelolaan,
 * dan tombol keluar untuk berpindah peran.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminDashboardScreen(
    adminName: String,
    onKelolaKarya: () -> Unit,
    onKelolaPengguna: () -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val container = AppViewModelProvider.container(context)
    val viewModel: AdminDashboardViewModel =
        viewModel(factory = AppViewModelProvider.adminDashboardFactory(container))

    val stats by viewModel.uiState.collectAsStateWithLifecycle()
    var konfirmasiKeluar by remember { mutableStateOf(false) }
    // Admin tidak punya halaman Profil, jadi tombol mode tampilan diletakkan di bilah atas.
    val sedangGelap = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val scope = androidx.compose.runtime.rememberCoroutineScope()

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                colors = warnaTopBarMerek(),
                modifier = Modifier.latarTopBarMerek(),
                title = {
                    Column {
                        Text("Dasbor Admin")
                        Text(
                            text = adminName,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = {
                            scope.launch {
                                container.userPreferences.setThemeMode(
                                    if (sedangGelap) ThemeMode.TERANG else ThemeMode.GELAP
                                )
                            }
                        },
                        modifier = Modifier.semantics {
                            contentDescription = if (sedangGelap) "Beralih ke tema terang" else "Beralih ke tema gelap"
                        }
                    ) {
                        Icon(
                            imageVector = if (sedangGelap) Icons.Filled.LightMode else Icons.Filled.DarkMode,
                            contentDescription = null
                        )
                    }
                    IconButton(
                        onClick = { konfirmasiKeluar = true },
                        modifier = Modifier.semantics { contentDescription = "Keluar dari admin" }
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Logout,
                            contentDescription = null
                        )
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = UkuranKaryaKarsa.jarakTepi)
                .padding(bottom = 24.dp)
        ) {
            Spacer(Modifier.height(12.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .clip(RoundedCornerShape(27.dp))
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.AdminPanelSettings,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(28.dp)
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(
                        text = "Mode Admin",
                        style = MaterialTheme.typography.titleLarge
                    )
                    Text(
                        text = "Hak akses penuh atas data novel, komik, bab, dan akun pengguna",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(Modifier.height(18.dp))
            Text(text = "Ringkasan Data", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(10.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                KartuAngka(
                    label = "Total karya",
                    warna = UnguKarsa,
                    nilai = stats.totalWorks,
                    icon = Icons.AutoMirrored.Filled.LibraryBooks,
                    modifier = Modifier.weight(1f)
                )
                KartuAngka(
                    label = "Novel",
                    warna = KoralKarsa,
                    nilai = stats.totalNovels,
                    icon = Icons.AutoMirrored.Filled.MenuBook,
                    modifier = Modifier.weight(1f)
                )
                KartuAngka(
                    label = "Komik",
                    warna = TealKarsa,
                    nilai = stats.totalComics,
                    icon = Icons.Filled.Image,
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                KartuAngka(
                    label = "Total bab",
                    warna = KuningKarsaTua,
                    nilai = stats.totalChapters,
                    icon = Icons.AutoMirrored.Filled.MenuBook,
                    modifier = Modifier.weight(1f)
                )
                KartuAngka(
                    label = "Unggahan user",
                    warna = MagentaKarsa,
                    nilai = stats.totalUploaded,
                    icon = Icons.Filled.CloudUpload,
                    modifier = Modifier.weight(1f)
                )
                KartuAngka(
                    label = "Akun pembaca",
                    warna = BiruKarsa,
                    nilai = stats.totalUsers,
                    icon = Icons.Filled.Groups,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(Modifier.height(20.dp))
            Text(text = "Pengelolaan", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(10.dp))

            KartuPintasan(
                judul = "Kelola Data Novel & Komik",
                keterangan = "Tambah, ubah, hapus karya mana pun — termasuk karya unggahan " +
                    "pengguna — beserta babnya.",
                icon = Icons.AutoMirrored.Filled.LibraryBooks,
                onClick = onKelolaKarya,
                deskripsi = "Buka halaman kelola karya"
            )
            Spacer(Modifier.height(10.dp))
            KartuPintasan(
                judul = "Kelola Data Pengguna",
                keterangan = "Tambah akun, ubah peran dan kata sandi, nonaktifkan, " +
                    "atau hapus akun. Total ${stats.totalAdmins} akun admin terdaftar.",
                icon = Icons.Filled.ManageAccounts,
                onClick = onKelolaPengguna,
                deskripsi = "Buka halaman kelola pengguna"
            )

            Spacer(Modifier.height(18.dp))

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.secondaryContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.Top) {
                    Icon(
                        imageVector = Icons.Filled.Shield,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = "Dua pembatas bawaan: akun yang sedang dipakai tidak dapat " +
                            "dihapus, dan akun admin terakhir tidak dapat dihapus maupun " +
                            "diturunkan perannya.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
            }
        }
    }

    if (konfirmasiKeluar) {
        KonfirmasiDialog(
            judul = "Keluar dari mode admin?",
            pesan = "Aplikasi akan kembali ke halaman masuk. Data yang sudah disimpan " +
                "tetap tersimpan.",
            labelSetuju = "Keluar",
            onSetuju = {
                konfirmasiKeluar = false
                onLogout()
            },
            onBatal = { konfirmasiKeluar = false }
        )
    }
}

@Composable
private fun KartuAngka(
    label: String,
    nilai: Int,
    icon: ImageVector,
    warna: Color,
    modifier: Modifier = Modifier
) {
    // Angka menghitung naik saat halaman dibuka, supaya ringkasan terasa hidup.
    val tampil by animateIntAsState(
        targetValue = nilai,
        animationSpec = tween(durationMillis = 700, easing = FastOutSlowInEasing),
        label = "angkaStat"
    )
    Surface(
        modifier = modifier.semantics { contentDescription = "$label $nilai" },
        shape = RoundedCornerShape(16.dp),
        color = warna.copy(alpha = 0.12f)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(warna),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(17.dp)
                )
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = tampil.toString(),
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun KartuPintasan(
    judul: String,
    keterangan: String,
    icon: ImageVector,
    onClick: () -> Unit,
    deskripsi: String
) {
    val bentuk = RoundedCornerShape(UkuranKaryaKarsa.sudutKartu)
    Surface(
        shape = bentuk,
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .clip(bentuk)
            .klikBerskala(onClick = onClick)
            .semantics { contentDescription = deskripsi }
    ) {
        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = judul, style = MaterialTheme.typography.titleSmall)
                Text(
                    text = keterangan,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
