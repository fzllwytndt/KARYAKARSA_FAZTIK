package com.scriptsmiths.karyakarsa.ui.screens.admin

import androidx.compose.ui.graphics.Color
import com.scriptsmiths.karyakarsa.ui.components.latarTopBarMerek
import com.scriptsmiths.karyakarsa.ui.components.warnaTopBarMerek
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.scriptsmiths.karyakarsa.ui.AppViewModelProvider
import com.scriptsmiths.karyakarsa.ui.components.EmptyState
import com.scriptsmiths.karyakarsa.ui.components.KelolaKaryaCard
import com.scriptsmiths.karyakarsa.ui.components.KonfirmasiDialog
import com.scriptsmiths.karyakarsa.ui.components.LoadingBox
import com.scriptsmiths.karyakarsa.ui.theme.UkuranKaryaKarsa

/**
 * Halaman kelola karya (Admin).
 *
 * Menampilkan seluruh karya — katalog bawaan maupun unggahan pengguna — dengan pencarian
 * judul dan penulis, lalu menyediakan aksi tambah, ubah, kelola bab, dan hapus.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminWorksScreen(
    onTambahKarya: () -> Unit,
    onLihatKarya: (String) -> Unit,
    onUbahKarya: (String) -> Unit,
    onKelolaBab: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val container = AppViewModelProvider.container(context)
    val viewModel: AdminWorksViewModel =
        viewModel(factory = AppViewModelProvider.adminWorksFactory(container))

    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val kueri by viewModel.kueri.collectAsStateWithLifecycle()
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
                colors = warnaTopBarMerek(),
                modifier = Modifier.latarTopBarMerek(),
                title = {
                    Column {
                        Text("Kelola Karya")
                        Text(
                            text = "${state.works.size} karya tampil - " +
                                "${state.totalUnggahan} unggahan pengguna",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onTambahKarya,
                icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                text = { Text("Tambah Karya") },
                modifier = Modifier.semantics {
                    contentDescription = "Tambah karya baru sebagai admin"
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            OutlinedTextField(
                value = kueri,
                onValueChange = viewModel::ubahKueri,
                placeholder = { Text("Cari judul atau penulis") },
                singleLine = true,
                leadingIcon = {
                    Icon(imageVector = Icons.Filled.Search, contentDescription = null)
                },
                trailingIcon = {
                    if (kueri.isNotEmpty()) {
                        IconButton(
                            onClick = { viewModel.ubahKueri("") },
                            modifier = Modifier.semantics {
                                contentDescription = "Bersihkan pencarian karya"
                            }
                        ) {
                            Icon(imageVector = Icons.Filled.Clear, contentDescription = null)
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = UkuranKaryaKarsa.jarakTepi, vertical = 8.dp)
                    .semantics { contentDescription = "Kolom pencarian karya admin" }
            )

            when {
                state.memuat -> LoadingBox()

                state.works.isEmpty() -> EmptyState(
                    icon = Icons.Filled.SearchOff,
                    title = "Tidak ada karya yang cocok",
                    message = if (kueri.isBlank()) {
                        "Katalog masih kosong. Tambahkan karya lewat tombol Tambah Karya."
                    } else {
                        "Tidak ada judul atau penulis yang memuat \"$kueri\"."
                    },
                    modifier = Modifier.fillMaxSize()
                )

                else -> LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        start = UkuranKaryaKarsa.jarakTepi,
                        end = UkuranKaryaKarsa.jarakTepi,
                        bottom = 96.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item { Spacer(Modifier.height(4.dp)) }

                    items(state.works, key = { it.id }) { item ->
                        KelolaKaryaCard(
                            item = item,
                            onLihat = { onLihatKarya(item.id) },
                            onUbah = { onUbahKarya(item.id) },
                            onKelolaBab = { onKelolaBab(item.id) },
                            onHapus = { konfirmasiHapus = item.id to item.title },
                            tampilkanPemilik = true
                        )
                    }
                }
            }
        }
    }

    val hapus = konfirmasiHapus
    if (hapus != null) {
        KonfirmasiDialog(
            judul = "Hapus karya ini?",
            pesan = "Karya \"${hapus.second}\" beserta seluruh bab, bookmark, dan progres " +
                "bacanya akan dihapus permanen dari basis data.",
            labelSetuju = "Hapus",
            onSetuju = {
                viewModel.hapusKarya(hapus.first)
                konfirmasiHapus = null
            },
            onBatal = { konfirmasiHapus = null }
        )
    }
}
