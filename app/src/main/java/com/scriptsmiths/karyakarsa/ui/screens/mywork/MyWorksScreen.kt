package com.scriptsmiths.karyakarsa.ui.screens.mywork

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.scriptsmiths.karyakarsa.ui.AppViewModelProvider
import com.scriptsmiths.karyakarsa.ui.components.KelolaKaryaCard
import com.scriptsmiths.karyakarsa.ui.components.KonfirmasiDialog
import com.scriptsmiths.karyakarsa.ui.components.LoadingBox
import com.scriptsmiths.karyakarsa.ui.theme.UkuranKaryaKarsa

/**
 * Halaman "Karya Saya" — pusat CRUD bagi peran Pengguna.
 *
 * Dari satu halaman ini pengguna dapat mengunggah karya baru (Create), melihat daftar dan
 * membuka detailnya (Read), menyunting metadata maupun babnya (Update), serta menghapus
 * karyanya sendiri (Delete).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyWorksScreen(
    ownerId: String,
    onBack: () -> Unit,
    onUnggahBaru: () -> Unit,
    onLihatKarya: (String) -> Unit,
    onUbahKarya: (String) -> Unit,
    onKelolaBab: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val container = AppViewModelProvider.container(context)
    val viewModel: MyWorksViewModel = viewModel(
        key = "karya-saya-$ownerId",
        factory = AppViewModelProvider.myWorksFactory(container, ownerId)
    )

    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var konfirmasiHapus by remember { mutableStateOf<Pair<String, String>?>(null) }

    LaunchedEffect(Unit) {
        viewModel.messages.collect { pesan -> snackbarHostState.showSnackbar(pesan) }
    }

    Scaffold(
        modifier = modifier,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Karya Saya")
                        Text(
                            text = "${state.totalKarya} karya - ${state.totalBab} bab",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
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
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onUnggahBaru,
                icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                text = { Text("Unggah Karya") },
                modifier = Modifier.semantics {
                    contentDescription = "Unggah karya baru"
                }
            )
        }
    ) { padding ->
        if (state.memuat) {
            LoadingBox(modifier = Modifier.padding(padding))
            return@Scaffold
        }

        if (state.works.isEmpty()) {
            KosongKaryaSaya(
                onUnggahBaru = onUnggahBaru,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            )
            return@Scaffold
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(
                start = UkuranKaryaKarsa.jarakTepi,
                end = UkuranKaryaKarsa.jarakTepi,
                top = 12.dp,
                bottom = 96.dp
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item { CatatanKaryaSaya() }

            items(state.works, key = { it.id }) { item ->
                KelolaKaryaCard(
                    item = item,
                    onLihat = { onLihatKarya(item.id) },
                    onUbah = { onUbahKarya(item.id) },
                    onKelolaBab = { onKelolaBab(item.id) },
                    onHapus = { konfirmasiHapus = item.id to item.title }
                )
            }
        }
    }

    val hapus = konfirmasiHapus
    if (hapus != null) {
        KonfirmasiDialog(
            judul = "Hapus karya ini?",
            pesan = "Karya \"${hapus.second}\" beserta seluruh babnya akan dihapus permanen. " +
                "Karya yang sudah dihapus tidak dapat dikembalikan.",
            labelSetuju = "Hapus",
            onSetuju = {
                viewModel.hapusKarya(hapus.first)
                konfirmasiHapus = null
            },
            onBatal = { konfirmasiHapus = null }
        )
    }
}

/** Catatan singkat tentang alur unggah; menggantikan kebutuhan halaman bantuan terpisah. */
@Composable
private fun CatatanKaryaSaya() {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.secondaryContainer,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.Top) {
            Icon(
                imageVector = Icons.Filled.CloudUpload,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.width(10.dp))
            Text(
                text = "Alur unggah: isi data karya, lalu tambahkan bab lewat tombol Bab. " +
                    "Karya baru langsung tampil di katalog dan pencarian setelah babnya ada.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSecondaryContainer
            )
        }
    }
}

@Composable
private fun KosongKaryaSaya(onUnggahBaru: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.padding(horizontal = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Filled.CloudUpload,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(56.dp)
        )
        Spacer(Modifier.height(14.dp))
        Text(text = "Belum ada karya yang diunggah", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(6.dp))
        Text(
            text = "Tulis novelmu sendiri di sini. Isi judul, genre, dan sinopsis, " +
                "lalu tambahkan bab satu per satu.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(16.dp))
        ExtendedFloatingActionButton(
            onClick = onUnggahBaru,
            icon = { Icon(Icons.Filled.Add, contentDescription = null) },
            text = { Text("Unggah Karya Pertama") }
        )
    }
}
