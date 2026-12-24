package com.scriptsmiths.karyakarsa.ui.screens.mywork

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.scriptsmiths.karyakarsa.data.model.Genre
import com.scriptsmiths.karyakarsa.data.model.WorkType
import com.scriptsmiths.karyakarsa.data.repository.ValidasiKarya
import com.scriptsmiths.karyakarsa.ui.AppViewModelProvider
import com.scriptsmiths.karyakarsa.ui.components.LoadingBox
import com.scriptsmiths.karyakarsa.ui.theme.UkuranKaryaKarsa

/**
 * Formulir unggah dan sunting karya.
 *
 * Satu halaman melayani dua peran: pengguna memakainya untuk mengunggah novel miliknya,
 * admin memakainya untuk menambah atau memperbaiki data novel di katalog. Bagian rating,
 * jumlah pembaca, dan sorotan hanya muncul untuk admin.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun WorkEditorScreen(
    workId: String?,
    isAdmin: Boolean,
    requesterId: String?,
    defaultAuthor: String,
    onBack: () -> Unit,
    onSelesai: (String, Boolean) -> Unit,
    onKelolaBab: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val container = AppViewModelProvider.container(context)
    val viewModel: WorkEditorViewModel = viewModel(
        key = "editor-karya-${workId.orEmpty()}",
        factory = AppViewModelProvider.workEditorFactory(
            container = container,
            workId = workId,
            isAdmin = isAdmin,
            requesterId = requesterId,
            defaultAuthor = defaultAuthor
        )
    )

    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.uiEvents.collect { event ->
            when (event) {
                is WorkEditorEvent.Tersimpan -> onSelesai(event.workId, event.lanjutKeBab)
                is WorkEditorEvent.Pesan -> snackbarHostState.showSnackbar(event.pesan)
            }
        }
    }

    Scaffold(
        modifier = modifier,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text(state.judulHalaman) },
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
                KotakGalat(pesan = state.pesanGalat ?: "Karya ini tidak dapat diubah")
                return@Column
            }

            Spacer(Modifier.height(12.dp))
            Text(
                text = if (state.karyaBaru) {
                    "Isi data karyamu. Setelah tersimpan, lanjutkan dengan menambahkan bab."
                } else {
                    "Perubahan langsung berlaku di katalog, pencarian, dan halaman detail."
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(Modifier.height(16.dp))

            OutlinedTextField(
                value = state.draft.title,
                onValueChange = viewModel::ubahJudul,
                label = { Text("Judul karya") },
                singleLine = true,
                supportingText = {
                    Text("${state.draft.title.length}/${ValidasiKarya.MAX_JUDUL} karakter")
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics { contentDescription = "Kolom judul karya" }
            )

            Spacer(Modifier.height(12.dp))

            OutlinedTextField(
                value = state.draft.author,
                onValueChange = viewModel::ubahPenulis,
                label = { Text("Nama penulis") },
                singleLine = true,
                supportingText = { Text("Boleh memakai nama pena") },
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics { contentDescription = "Kolom nama penulis" }
            )

            Spacer(Modifier.height(16.dp))

            Text(text = "Jenis karya", style = MaterialTheme.typography.titleSmall)
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                WorkType.entries.forEach { jenis ->
                    FilterChip(
                        selected = state.draft.type == jenis,
                        onClick = { viewModel.ubahJenis(jenis) },
                        label = { Text(jenis.label) },
                        modifier = Modifier.semantics {
                            contentDescription = "Pilih jenis ${jenis.label}"
                        }
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            Text(text = "Genre", style = MaterialTheme.typography.titleSmall)
            Spacer(Modifier.height(8.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Genre.entries.forEach { genre ->
                    FilterChip(
                        selected = state.draft.genre == genre,
                        onClick = { viewModel.ubahGenre(genre) },
                        label = { Text(genre.label) },
                        modifier = Modifier.semantics {
                            contentDescription = "Pilih genre ${genre.label}"
                        }
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            OutlinedTextField(
                value = state.draft.tagline,
                onValueChange = viewModel::ubahTagline,
                label = { Text("Tagline (satu baris penarik)") },
                singleLine = true,
                supportingText = {
                    Text("${state.draft.tagline.length}/${ValidasiKarya.MAX_TAGLINE} karakter")
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics { contentDescription = "Kolom tagline" }
            )

            Spacer(Modifier.height(12.dp))

            OutlinedTextField(
                value = state.draft.synopsis,
                onValueChange = viewModel::ubahSinopsis,
                label = { Text("Sinopsis") },
                minLines = 5,
                maxLines = 10,
                supportingText = {
                    Text(
                        "${state.draft.synopsis.length} karakter " +
                            "(minimal ${ValidasiKarya.MIN_SINOPSIS})"
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics { contentDescription = "Kolom sinopsis" }
            )

            if (state.isAdmin) {
                Spacer(Modifier.height(18.dp))
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = "Data kurasi (khusus admin)",
                            style = MaterialTheme.typography.titleSmall
                        )
                        Spacer(Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedTextField(
                                value = state.ratingText,
                                onValueChange = viewModel::ubahRating,
                                label = { Text("Rating") },
                                singleLine = true,
                                placeholder = { Text("0.0") },
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Decimal,
                                    imeAction = ImeAction.Next
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .semantics { contentDescription = "Kolom rating" }
                            )
                            OutlinedTextField(
                                value = state.pembacaText,
                                onValueChange = viewModel::ubahJumlahPembaca,
                                label = { Text("Jumlah pembaca") },
                                singleLine = true,
                                placeholder = { Text("0") },
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Number,
                                    imeAction = ImeAction.Done
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .semantics { contentDescription = "Kolom jumlah pembaca" }
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Tampilkan di banner sorotan",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                Text(
                                    text = "Beranda menampilkan maksimal lima karya sorotan",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = state.draft.isFeatured,
                                onCheckedChange = viewModel::ubahSorotan,
                                modifier = Modifier.semantics {
                                    contentDescription = "Saklar karya sorotan"
                                }
                            )
                        }
                    }
                }
            }

            if (state.pesanGalat != null) {
                Spacer(Modifier.height(14.dp))
                KotakGalat(pesan = state.pesanGalat.orEmpty())
            }

            Spacer(Modifier.height(18.dp))

            Button(
                onClick = viewModel::simpan,
                enabled = !state.menyimpan,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .semantics { contentDescription = "Tombol ${state.labelSimpan}" }
            ) {
                if (state.menyimpan) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                    Spacer(Modifier.width(10.dp))
                }
                Text(state.labelSimpan)
            }

            if (!state.karyaBaru && workId != null) {
                Spacer(Modifier.height(10.dp))
                OutlinedButton(
                    onClick = { onKelolaBab(workId) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .semantics { contentDescription = "Kelola bab karya" }
                ) {
                    Icon(
                        imageVector = Icons.Filled.Layers,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text("Kelola Bab (${state.jumlahBab})")
                }
            }
        }
    }
}

@Composable
private fun KotakGalat(pesan: String) {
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
                modifier = Modifier.semantics { contentDescription = "Pesan kesalahan formulir" }
            )
        }
    }
}
