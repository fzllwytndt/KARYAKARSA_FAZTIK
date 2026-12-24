package com.scriptsmiths.karyakarsa.ui.screens.mywork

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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Error
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.scriptsmiths.karyakarsa.data.repository.ValidasiKarya
import com.scriptsmiths.karyakarsa.ui.AppViewModelProvider
import com.scriptsmiths.karyakarsa.ui.components.LoadingBox
import com.scriptsmiths.karyakarsa.ui.theme.UkuranKaryaKarsa

/**
 * Formulir tambah dan sunting bab.
 *
 * Isi bab ditulis langsung di dalam aplikasi — tidak ada unggah berkas — sehingga karya
 * tetap ringan, dapat dicari lewat SQL, dan bisa dibaca sepenuhnya tanpa koneksi internet.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChapterEditorScreen(
    workId: String,
    chapterIndex: Int,
    isAdmin: Boolean,
    requesterId: String?,
    onBack: () -> Unit,
    onSelesai: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val container = AppViewModelProvider.container(context)
    val viewModel: ChapterEditorViewModel = viewModel(
        key = "editor-bab-$workId-$chapterIndex",
        factory = AppViewModelProvider.chapterEditorFactory(
            container = container,
            workId = workId,
            chapterIndex = chapterIndex,
            isAdmin = isAdmin,
            requesterId = requesterId
        )
    )

    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.uiEvents.collect { event ->
            when (event) {
                is ChapterEditorEvent.Tersimpan -> onSelesai(event.pesan)
            }
        }
    }

    Scaffold(
        modifier = modifier,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(state.judulHalaman)
                        Text(
                            text = state.judulKarya,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Kembali"
                        )
                    }
                }
            )
        }
    ) { padding ->
        if (state.memuat) {
            LoadingBox(modifier = Modifier.padding(padding))
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = UkuranKaryaKarsa.jarakTepi)
                .padding(bottom = 28.dp)
        ) {
            if (!state.bolehKelola) {
                Spacer(Modifier.height(16.dp))
                KotakGalatBab(pesan = state.pesanGalat ?: "Bab ini tidak dapat diubah")
                return@Column
            }

            Spacer(Modifier.height(12.dp))

            OutlinedTextField(
                value = state.draft.title,
                onValueChange = viewModel::ubahJudul,
                label = { Text("Judul bab") },
                singleLine = true,
                supportingText = {
                    Text("${state.draft.title.length}/${ValidasiKarya.MAX_JUDUL_BAB} karakter")
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics { contentDescription = "Kolom judul bab" }
            )

            Spacer(Modifier.height(12.dp))

            OutlinedTextField(
                value = state.draft.body,
                onValueChange = viewModel::ubahIsi,
                label = { Text("Isi bab") },
                minLines = 12,
                supportingText = {
                    Text(
                        "${state.draft.body.length} karakter " +
                            "(minimal ${ValidasiKarya.MIN_ISI_BAB}). ${state.panduanIsi}"
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics { contentDescription = "Kolom isi bab" }
            )

            Spacer(Modifier.height(16.dp))

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Bab premium",
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Text(
                                text = "Pembaca membuka bab ini dengan Kakoin (simulasi)",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = state.draft.isPremium,
                            onCheckedChange = viewModel::ubahPremium,
                            modifier = Modifier.semantics {
                                contentDescription = "Saklar bab premium"
                            }
                        )
                    }

                    if (state.draft.isPremium) {
                        Spacer(Modifier.height(10.dp))
                        OutlinedTextField(
                            value = if (state.draft.priceKakoin == 0) {
                                ""
                            } else {
                                state.draft.priceKakoin.toString()
                            },
                            onValueChange = viewModel::ubahHarga,
                            label = { Text("Harga buka bab (Kakoin)") },
                            singleLine = true,
                            placeholder = { Text("15") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            supportingText = {
                                Text("Maksimal ${ValidasiKarya.MAX_HARGA_BAB} Kakoin")
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .semantics { contentDescription = "Kolom harga bab" }
                        )
                    }
                }
            }

            if (state.pesanGalat != null) {
                Spacer(Modifier.height(14.dp))
                KotakGalatBab(pesan = state.pesanGalat.orEmpty())
            }

            Spacer(Modifier.height(18.dp))

            Button(
                onClick = viewModel::simpan,
                enabled = !state.menyimpan,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .semantics { contentDescription = "Simpan bab" }
            ) {
                if (state.menyimpan) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                    Spacer(Modifier.width(10.dp))
                }
                Text(if (state.babBaru) "Simpan Bab" else "Simpan Perubahan")
            }
        }
    }
}

@Composable
private fun KotakGalatBab(pesan: String) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.errorContainer,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Filled.Error,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onErrorContainer,
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.width(10.dp))
            Text(
                text = pesan,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onErrorContainer,
                modifier = Modifier.semantics { contentDescription = "Pesan kesalahan bab" }
            )
        }
    }
}
