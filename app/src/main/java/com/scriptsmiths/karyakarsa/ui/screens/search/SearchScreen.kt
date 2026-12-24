package com.scriptsmiths.karyakarsa.ui.screens.search

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.scriptsmiths.karyakarsa.data.model.Genre
import com.scriptsmiths.karyakarsa.data.model.WorkType
import com.scriptsmiths.karyakarsa.ui.AppViewModelProvider
import com.scriptsmiths.karyakarsa.ui.components.EmptyState
import com.scriptsmiths.karyakarsa.ui.components.LoadingBox
import com.scriptsmiths.karyakarsa.ui.components.WorkRowCard
import com.scriptsmiths.karyakarsa.ui.theme.UkuranKaryaKarsa

/**
 * Halaman Pencarian lintas genre.
 *
 * Hasil diperbarui secara dinamis setiap kali kata kunci atau filter berubah —
 * tidak ada tombol "cari" yang perlu ditekan.
 */
@Composable
fun SearchScreen(
    onWorkClick: (String) -> Unit,
    modifier: Modifier = Modifier,
    initialGenre: Genre? = null
) {
    val context = LocalContext.current
    val container = AppViewModelProvider.container(context)
    val viewModel: SearchViewModel =
        viewModel(factory = AppViewModelProvider.searchFactory(container))
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(initialGenre) {
        if (initialGenre != null) viewModel.applyGenre(initialGenre)
    }

    // Isi kolom pencarian disimpan secara lokal, bukan dibaca balik dari ViewModel.
    // Bila nilainya bolak-balik lewat StateFlow, posisi kursor bisa tertinggal satu langkah
    // sehingga huruf yang diketik cepat tersusun acak.
    var teksPencarian by rememberSaveable { mutableStateOf("") }

    // Menyamakan isi kolom ketika ViewModel yang mengosongkan kata kunci
    // (misalnya lewat tombol "Hapus semua filter").
    LaunchedEffect(state.query) {
        if (state.query.isEmpty() && teksPencarian.isNotEmpty()) teksPencarian = ""
    }

    // Daftar hasil kembali ke atas setiap kali kata kunci atau filter berubah. Tanpa ini Compose
    // mempertahankan item yang sebelumnya terlihat sebagai item teratas, sehingga setelah filter
    // dilepas karya terpopuler tertinggal di atas layar.
    val daftarHasil = rememberLazyListState()
    LaunchedEffect(state.query, state.selectedType, state.selectedGenre) {
        daftarHasil.scrollToItem(0)
    }

    Column(modifier = modifier.fillMaxSize()) {
        OutlinedTextField(
            value = teksPencarian,
            onValueChange = { nilai ->
                teksPencarian = nilai
                viewModel.onQueryChange(nilai)
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    start = UkuranKaryaKarsa.jarakTepi,
                    end = UkuranKaryaKarsa.jarakTepi,
                    top = 12.dp
                )
                .semantics { contentDescription = "Kolom pencarian karya" },
            placeholder = { Text("Cari judul atau nama penulis") },
            leadingIcon = {
                Icon(imageVector = Icons.Filled.Search, contentDescription = null)
            },
            trailingIcon = {
                if (teksPencarian.isNotEmpty()) {
                    IconButton(
                        onClick = {
                            teksPencarian = ""
                            viewModel.onClearQuery()
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Clear,
                            contentDescription = "Hapus kata kunci"
                        )
                    }
                }
            },
            singleLine = true,
            keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                imeAction = ImeAction.Search
            )
        )

        Spacer(Modifier.height(10.dp))

        // Filter kategori: Semua / Novel / Komik
        LazyRow(
            contentPadding = PaddingValues(horizontal = UkuranKaryaKarsa.jarakTepi),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                FilterChip(
                    selected = state.selectedType == null,
                    onClick = { viewModel.onTypeSelected(null) },
                    label = { Text("Semua") }
                )
            }
            items(WorkType.entries.toList()) { tipe ->
                FilterChip(
                    selected = state.selectedType == tipe,
                    onClick = { viewModel.onTypeSelected(tipe) },
                    label = { Text(tipe.label) }
                )
            }
        }

        Spacer(Modifier.height(8.dp))

        // Filter genre
        LazyRow(
            contentPadding = PaddingValues(horizontal = UkuranKaryaKarsa.jarakTepi),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(Genre.entries.toList()) { genre ->
                FilterChip(
                    selected = state.selectedGenre == genre,
                    onClick = { viewModel.onGenreSelected(genre) },
                    label = { Text(genre.label) },
                    modifier = Modifier.semantics {
                        contentDescription = "Filter genre ${genre.label}"
                    }
                )
            }
        }

        Spacer(Modifier.height(10.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = UkuranKaryaKarsa.jarakTepi)
        ) {
            Text(
                text = when {
                    state.isLoading -> "Memuat katalog..."
                    state.hasActiveFilter -> "${state.results.size} karya ditemukan"
                    else -> "Menampilkan ${state.results.size} karya"
                },
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.semantics { contentDescription = "Jumlah hasil pencarian" }
            )
        }

        Spacer(Modifier.height(8.dp))

        if (state.isLoading) {
            LoadingBox(modifier = Modifier.weight(1f))
        } else if (state.isEmptyResult) {
            EmptyState(
                modifier = Modifier.weight(1f),
                icon = Icons.Filled.SearchOff,
                title = "Karya tidak ditemukan",
                message = "Tidak ada karya yang cocok dengan kata kunci atau filter yang dipilih. " +
                    "Coba kata kunci lain atau hapus filternya.",
                actionLabel = "Hapus semua filter",
                onActionClick = viewModel::onResetFilter
            )
        } else {
            LazyColumn(
                state = daftarHasil,
                contentPadding = PaddingValues(
                    start = UkuranKaryaKarsa.jarakTepi,
                    end = UkuranKaryaKarsa.jarakTepi,
                    bottom = 24.dp
                ),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(state.results, key = { it.id }) { work ->
                    WorkRowCard(work = work, onClick = { onWorkClick(work.id) })
                }
            }
        }
    }
}
