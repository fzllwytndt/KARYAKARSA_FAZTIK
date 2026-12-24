package com.scriptsmiths.karyakarsa.ui.screens.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.MarkEmailRead
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.scriptsmiths.karyakarsa.ui.AppViewModelProvider
import com.scriptsmiths.karyakarsa.ui.components.TombolGradien
import com.scriptsmiths.karyakarsa.ui.theme.UkuranKaryaKarsa

/**
 * Halaman Lupa Kata Sandi.
 *
 * Akun pembaca tidak menyimpan email atau nomor telepon, jadi pengiriman kode disimulasikan:
 * server mencatat "pesan" ke berkas keluaran dan, selama mode simulasi aktif, menampilkan
 * kodenya di layar ini. Pada produksi kode dikirim lewat saluran sungguhan dan kartu kode
 * tidak tampil.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LupaSandiScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val container = AppViewModelProvider.container(context)
    val viewModel: LupaSandiViewModel =
        androidx.lifecycle.viewmodel.compose.viewModel(
            factory = AppViewModelProvider.lupaSandiFactory(container)
        )
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text("Lupa kata sandi") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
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
                .padding(bottom = 28.dp)
        ) {
            Spacer(Modifier.height(8.dp))
            when (state.langkah) {
                LangkahLupaSandi.MINTA_KODE -> LangkahMintaKode(state, viewModel)
                LangkahLupaSandi.ATUR_ULANG -> LangkahAturUlang(state, viewModel)
                LangkahLupaSandi.SELESAI -> LangkahSelesai(state.username, onBack)
            }
        }
    }
}

@Composable
private fun LangkahMintaKode(state: LupaSandiUiState, viewModel: LupaSandiViewModel) {
    Text("Langkah 1 dari 2", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
    Spacer(Modifier.height(4.dp))
    Text("Masukkan nama akunmu", style = MaterialTheme.typography.headlineSmall)
    Spacer(Modifier.height(6.dp))
    Text(
        text = "Kami akan membuat kode 6 angka untuk mengatur ulang kata sandi. Fitur ini hanya " +
            "untuk akun pembaca; akun admin diatur ulang oleh admin lain.",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
    Spacer(Modifier.height(18.dp))
    OutlinedTextField(
        value = state.username,
        onValueChange = viewModel::ubahUsername,
        label = { Text("Nama akun") },
        singleLine = true,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
        modifier = Modifier
            .fillMaxWidth()
            .semantics { contentDescription = "Kolom nama akun lupa sandi" }
    )
    PesanGalat(state.pesanGalat)
    Spacer(Modifier.height(18.dp))
    TombolGradien(
        teks = "Minta kode",
        onClick = viewModel::mintaKode,
        enabled = !state.sedangProses && state.username.isNotBlank(),
        memuat = state.sedangProses,
        modifier = Modifier
            .fillMaxWidth()
            .height(54.dp)
            .semantics { contentDescription = "Tombol minta kode" }
    )
}

@Composable
private fun ColumnScope.LangkahAturUlang(state: LupaSandiUiState, viewModel: LupaSandiViewModel) {
    Text("Langkah 2 dari 2", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
    Spacer(Modifier.height(4.dp))
    Text("Atur kata sandi baru", style = MaterialTheme.typography.headlineSmall)
    Spacer(Modifier.height(6.dp))
    Text(
        text = "Kode untuk @${state.username} berlaku ${state.berlakuMenit} menit dan hanya bisa " +
            "dicoba beberapa kali.",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )

    if (state.kodeDemo != null) {
        Spacer(Modifier.height(14.dp))
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.tertiaryContainer,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Filled.MarkEmailRead,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onTertiaryContainer,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        "Mode simulasi",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onTertiaryContainer
                    )
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    text = state.kodeDemo,
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                    modifier = Modifier.semantics { contentDescription = "Kode simulasi ${state.kodeDemo}" }
                )
                Text(
                    text = "Pada aplikasi sungguhan kode ini dikirim lewat email atau WhatsApp, bukan " +
                        "ditampilkan di layar.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onTertiaryContainer
                )
            }
        }
    }

    Spacer(Modifier.height(16.dp))
    OutlinedTextField(
        value = state.kode,
        onValueChange = viewModel::ubahKode,
        label = { Text("Kode 6 angka") },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword, imeAction = ImeAction.Next),
        modifier = Modifier
            .fillMaxWidth()
            .semantics { contentDescription = "Kolom kode pemulihan" }
    )
    Spacer(Modifier.height(10.dp))
    KolomSandiLupa("Kata sandi baru", state.sandiBaru, state.sandiTerlihat, viewModel::ubahSandiBaru) {
        viewModel.toggleSandiTerlihat()
    }
    Spacer(Modifier.height(10.dp))
    KolomSandiLupa("Ulangi kata sandi baru", state.sandiUlang, state.sandiTerlihat, viewModel::ubahSandiUlang, null)
    PesanGalat(state.pesanGalat)
    Spacer(Modifier.height(18.dp))
    TombolGradien(
        teks = "Simpan kata sandi baru",
        onClick = viewModel::aturUlang,
        enabled = !state.sedangProses && state.kode.length == 6 &&
            state.sandiBaru.isNotEmpty() && state.sandiUlang.isNotEmpty(),
        memuat = state.sedangProses,
        modifier = Modifier
            .fillMaxWidth()
            .height(54.dp)
            .semantics { contentDescription = "Tombol simpan kata sandi baru" }
    )
    TextButton(onClick = viewModel::mintaKodeBaru, modifier = Modifier.align(Alignment.CenterHorizontally)) {
        Text("Minta kode baru / ganti nama akun")
    }
}

@Composable
private fun LangkahSelesai(username: String, onKembali: () -> Unit) {
    Spacer(Modifier.height(24.dp))
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
        Icon(
            Icons.Filled.CheckCircle,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.tertiary,
            modifier = Modifier.size(64.dp)
        )
        Spacer(Modifier.height(12.dp))
        Text("Kata sandi berhasil diganti", style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.height(6.dp))
        Text(
            text = "Seluruh sesi lama akun @$username telah diakhiri. Masuk dengan kata sandi barumu.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
        Spacer(Modifier.height(22.dp))
        TombolGradien(
            teks = "Kembali ke halaman masuk",
            onClick = onKembali,
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .semantics { contentDescription = "Kembali ke halaman masuk" }
        )
    }
}

@Composable
private fun KolomSandiLupa(
    label: String,
    nilai: String,
    terlihat: Boolean,
    onUbah: (String) -> Unit,
    onToggle: (() -> Unit)?
) {
    OutlinedTextField(
        value = nilai,
        onValueChange = onUbah,
        label = { Text(label) },
        singleLine = true,
        visualTransformation = if (terlihat) VisualTransformation.None else PasswordVisualTransformation(),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
        trailingIcon = onToggle?.let { aksi ->
            {
                IconButton(onClick = aksi) {
                    Icon(
                        if (terlihat) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                        contentDescription = if (terlihat) "Sembunyikan kata sandi" else "Tampilkan kata sandi"
                    )
                }
            }
        },
        modifier = Modifier
            .fillMaxWidth()
            .semantics { contentDescription = "Kolom $label" }
    )
}

@Composable
private fun PesanGalat(pesan: String?) {
    if (pesan == null) return
    Spacer(Modifier.height(12.dp))
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.errorContainer,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(
                Icons.Filled.Error,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onErrorContainer,
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.width(10.dp))
            Text(
                text = pesan,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onErrorContainer,
                modifier = Modifier.semantics { contentDescription = "Pesan kesalahan lupa sandi" }
            )
        }
    }
}
