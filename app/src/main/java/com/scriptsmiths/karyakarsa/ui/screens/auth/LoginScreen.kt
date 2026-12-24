package com.scriptsmiths.karyakarsa.ui.screens.auth

import com.scriptsmiths.karyakarsa.ui.components.TombolGradien
import com.scriptsmiths.karyakarsa.ui.components.mengambangMengembang
import com.scriptsmiths.karyakarsa.ui.components.rememberGradienBergerak
import com.scriptsmiths.karyakarsa.ui.theme.FontJudul
import com.scriptsmiths.karyakarsa.ui.theme.UnguKarsa
import com.scriptsmiths.karyakarsa.ui.theme.GradienMerek
import androidx.core.content.ContextCompat
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.compose.rememberLauncherForActivityResult
import android.os.Build
import android.content.pm.PackageManager
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import com.scriptsmiths.karyakarsa.ui.components.Gerak
import com.scriptsmiths.karyakarsa.ui.components.klikBerskala
import com.scriptsmiths.karyakarsa.ui.components.munculHalus
import com.scriptsmiths.karyakarsa.ui.theme.KuningKarsaMuda
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.scriptsmiths.karyakarsa.data.model.UserRole
import com.scriptsmiths.karyakarsa.ui.AppViewModelProvider
import com.scriptsmiths.karyakarsa.ui.theme.KuningKarsa
import com.scriptsmiths.karyakarsa.ui.theme.KuningKarsaTua
import com.scriptsmiths.karyakarsa.ui.theme.TintaGelap
import com.scriptsmiths.karyakarsa.ui.theme.UkuranKaryaKarsa

private const val IZIN_JARINGAN_LOKAL = "android.permission.ACCESS_LOCAL_NETWORK"

/**
 * Halaman Masuk.
 *
 * Halaman pertama yang dilihat pengguna setelah splash. Di sini peran dipilih lebih dahulu —
 * Pengguna atau Admin — karena peran itulah yang menentukan seluruh isi aplikasi sesudahnya:
 * pembaca masuk ke beranda katalog, admin masuk ke dasbor pengelolaan data.
 */
@Composable
fun LoginScreen(
    onMasukSebagaiUser: () -> Unit,
    onMasukSebagaiAdmin: () -> Unit,
    onLupaSandi: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val container = AppViewModelProvider.container(context)
    val viewModel: LoginViewModel =
        viewModel(factory = AppViewModelProvider.loginFactory(container))

    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    // Android 17+ mewajibkan izin "jaringan lokal" untuk menghubungi server di komputer sendiri.
    val peminta = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }
    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= 37 &&
            ContextCompat.checkSelfPermission(context, IZIN_JARINGAN_LOKAL) != PackageManager.PERMISSION_GRANTED
        ) {
            peminta.launch(IZIN_JARINGAN_LOKAL)
        }
    }

    LaunchedEffect(Unit) {
        viewModel.uiEvents.collect { event ->
            when (event) {
                is LoginEvent.Berhasil -> {
                    if (event.isAdmin) onMasukSebagaiAdmin() else onMasukSebagaiUser()
                }
            }
        }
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
            KepalaMasuk()

            Column(modifier = Modifier.padding(horizontal = UkuranKaryaKarsa.jarakTepi)) {
                Spacer(Modifier.height(24.dp))
                Column(modifier = Modifier.munculHalus(1)) {
                    Text(text = "Selamat datang", style = MaterialTheme.typography.headlineSmall)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Pilih peran, lalu masuk dengan akunmu.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(Modifier.height(16.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.munculHalus(2)
                ) {
                    KartuPeran(
                        role = UserRole.USER,
                        judul = "User",
                        keterangan = "Baca, simpan koleksi, dan unggah karya sendiri",
                        icon = Icons.Filled.MenuBook,
                        terpilih = state.role == UserRole.USER,
                        onClick = { viewModel.pilihRole(UserRole.USER) },
                        modifier = Modifier.weight(1f)
                    )
                    KartuPeran(
                        role = UserRole.ADMIN,
                        judul = "Admin",
                        keterangan = "Kelola seluruh data novel dan data pengguna",
                        icon = Icons.Filled.AdminPanelSettings,
                        terpilih = state.role == UserRole.ADMIN,
                        onClick = { viewModel.pilihRole(UserRole.ADMIN) },
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(Modifier.height(20.dp))

                AnimatedVisibility(
                    visible = state.mode == ModeMasuk.DAFTAR,
                    enter = Gerak.munculNaik,
                    exit = Gerak.hilangTurun
                ) {
                    Column {
                        OutlinedTextField(
                            value = state.displayName,
                            onValueChange = viewModel::ubahNama,
                            label = { Text("Nama tampilan") },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .semantics { contentDescription = "Kolom nama tampilan" }
                        )
                        Spacer(Modifier.height(12.dp))
                    }
                }

                OutlinedTextField(
                    value = state.username,
                    onValueChange = viewModel::ubahUsername,
                    label = { Text("Nama akun") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Text,
                        imeAction = ImeAction.Next
                    ),
                    supportingText = {
                        Text("Huruf kecil, angka, titik, dan garis bawah")
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .munculHalus(3)
                        .semantics { contentDescription = "Kolom nama akun" }
                )

                Spacer(Modifier.height(12.dp))

                OutlinedTextField(
                    value = state.password,
                    onValueChange = viewModel::ubahSandi,
                    label = { Text("Kata sandi") },
                    singleLine = true,
                    visualTransformation = if (state.sandiTerlihat) {
                        VisualTransformation.None
                    } else {
                        PasswordVisualTransformation()
                    },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        imeAction = ImeAction.Done
                    ),
                    trailingIcon = {
                        IconButton(
                            onClick = viewModel::toggleSandiTerlihat,
                            modifier = Modifier.semantics {
                                contentDescription = if (state.sandiTerlihat) {
                                    "Sembunyikan kata sandi"
                                } else {
                                    "Tampilkan kata sandi"
                                }
                            }
                        ) {
                            Icon(
                                imageVector = if (state.sandiTerlihat) {
                                    Icons.Filled.VisibilityOff
                                } else {
                                    Icons.Filled.Visibility
                                },
                                contentDescription = null
                            )
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .munculHalus(4)
                        .semantics { contentDescription = "Kolom kata sandi" }
                )

                // Lupa sandi hanya untuk akun pembaca yang sedang masuk (bukan daftar, bukan admin).
                if (state.mode == ModeMasuk.MASUK && state.role == UserRole.USER) {
                    TextButton(
                        onClick = onLupaSandi,
                        modifier = Modifier
                            .align(Alignment.End)
                            .semantics { contentDescription = "Lupa kata sandi" }
                    ) {
                        Text("Lupa kata sandi?")
                    }
                }

                // Pesan terakhir ditahan supaya teks tidak kosong saat animasi hilang berjalan.
                var galatTerakhir by remember { mutableStateOf("") }
                if (state.pesanGalat != null) galatTerakhir = state.pesanGalat.orEmpty()
                AnimatedVisibility(
                    visible = state.pesanGalat != null,
                    enter = Gerak.munculNaik,
                    exit = Gerak.hilangTurun
                ) {
                  Column {
                    Spacer(Modifier.height(12.dp))
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.errorContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Error,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(10.dp))
                            Text(
                                text = galatTerakhir,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.semantics {
                                    contentDescription = "Pesan kesalahan masuk"
                                }
                            )
                        }
                    }
                  }
                }

                Spacer(Modifier.height(18.dp))

                TombolGradien(
                    teks = state.labelTombol,
                    onClick = viewModel::kirim,
                    enabled = !state.sedangProses,
                    memuat = state.sedangProses,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .munculHalus(5)
                        .semantics { contentDescription = "Tombol ${state.labelTombol}" }
                )

                if (state.bolehDaftar) {
                    Spacer(Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (state.mode == ModeMasuk.MASUK) {
                                "Belum punya akun?"
                            } else {
                                "Sudah punya akun?"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        TextButton(
                            onClick = {
                                viewModel.pilihMode(
                                    if (state.mode == ModeMasuk.MASUK) {
                                        ModeMasuk.DAFTAR
                                    } else {
                                        ModeMasuk.MASUK
                                    }
                                )
                            }
                        ) {
                            Text(
                                text = if (state.mode == ModeMasuk.MASUK) {
                                    "Daftar akun pembaca"
                                } else {
                                    "Kembali ke halaman masuk"
                                }
                            )
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))
                Box(modifier = Modifier.munculHalus(6)) {
                    KartuAkunContoh(
                        role = state.role,
                        onIsiContoh = viewModel::isiContoh
                    )
                }
            }
        }
    }
}

/** Kepala halaman dengan lambang aplikasi; warnanya sama dengan splash agar terasa menyambung. */
@Composable
private fun KepalaMasuk() {
    val gradien = rememberGradienBergerak(GradienMerek)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp))
            .background(gradien)
            .padding(top = 40.dp, bottom = 36.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.munculHalus(0)
        ) {
            Box(
                modifier = Modifier
                    .mengambangMengembang(jarak = 4.dp, skalaMaks = 1.05f)
                    .size(72.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(Color.White),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "KK",
                    color = UnguKarsa,
                    fontSize = 28.sp,
                    fontFamily = FontJudul,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(Modifier.height(16.dp))
            Text(
                text = "KaryaKarsa",
                style = MaterialTheme.typography.headlineMedium,
                color = Color.White
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = "Baca, unggah, dan kelola karya",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.85f),
                textAlign = TextAlign.Center
            )
        }
    }
}

/** Satu pilihan peran berbentuk kartu; yang terpilih diberi garis tepi warna merek. */
@Composable
private fun KartuPeran(
    role: UserRole,
    judul: String,
    keterangan: String,
    icon: ImageVector,
    terpilih: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bentuk = RoundedCornerShape(UkuranKaryaKarsa.sudutKartu)
    val warnaGaris by animateColorAsState(
        targetValue = if (terpilih) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outline,
        animationSpec = tween(Gerak.DURASI_SEDANG),
        label = "garisPeran"
    )
    val warnaLatar by animateColorAsState(
        targetValue = if (terpilih) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
        animationSpec = tween(Gerak.DURASI_SEDANG),
        label = "latarPeran"
    )
    Surface(
        modifier = modifier
            .clip(bentuk)
            .klikBerskala(onClick = onClick)
            .border(
                width = if (terpilih) 2.dp else 1.dp,
                color = warnaGaris,
                shape = bentuk
            )
            .semantics {
                contentDescription = "Pilih peran $judul" + if (terpilih) ", terpilih" else ""
            },
        shape = bentuk,
        color = warnaLatar
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (terpilih) {
                    MaterialTheme.colorScheme.onPrimaryContainer
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
                modifier = Modifier.size(26.dp)
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = judul,
                style = MaterialTheme.typography.titleMedium,
                color = if (terpilih) {
                    MaterialTheme.colorScheme.onPrimaryContainer
                } else {
                    MaterialTheme.colorScheme.onSurface
                }
            )
            Text(
                text = keterangan,
                style = MaterialTheme.typography.labelSmall,
                color = if (terpilih) {
                    MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                }
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "Peran: ${role.label}",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = if (terpilih) {
                    MaterialTheme.colorScheme.onPrimaryContainer
                } else {
                    MaterialTheme.colorScheme.primary
                }
            )
        }
    }
}

/**
 * Kartu kredensial contoh.
 *
 * Seluruh akun pada aplikasi ini adalah data simulasi, sehingga kredensialnya memang
 * ditampilkan supaya dosen maupun penguji dapat mencoba kedua peran tanpa menebak.
 */
@Composable
private fun KartuAkunContoh(role: UserRole, onIsiContoh: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(text = "Akun contoh (data simulasi)", style = MaterialTheme.typography.titleSmall)
            Spacer(Modifier.height(8.dp))
            BarisAkunContoh(peran = "User", akun = "faztik", sandi = "faztik123")
            BarisAkunContoh(peran = "User", akun = "rico", sandi = "rico123")
            BarisAkunContoh(peran = "Admin", akun = "admin", sandi = "admin123")
            Spacer(Modifier.height(6.dp))
            TextButton(
                onClick = onIsiContoh,
                modifier = Modifier.semantics {
                    contentDescription = "Isi otomatis akun contoh"
                }
            ) {
                Text("Isi otomatis akun ${role.label}")
            }
        }
    }
}

@Composable
private fun BarisAkunContoh(peran: String, akun: String, sandi: String) {
    Row(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = peran,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.width(52.dp)
        )
        Text(
            text = "$akun / $sandi",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
