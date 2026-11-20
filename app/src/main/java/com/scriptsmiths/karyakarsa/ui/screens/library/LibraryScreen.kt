package com.scriptsmiths.karyakarsa.ui.screens.library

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
import androidx.compose.material.icons.filled.BookmarkRemove
import androidx.compose.material.icons.outlined.Bookmarks
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.scriptsmiths.karyakarsa.ui.AppViewModelProvider
import com.scriptsmiths.karyakarsa.ui.components.EmptyState
import com.scriptsmiths.karyakarsa.ui.components.KonfirmasiDialog
import com.scriptsmiths.karyakarsa.ui.components.LoadingBox
import com.scriptsmiths.karyakarsa.ui.components.WorkRowCard
import com.scriptsmiths.karyakarsa.ui.theme.UkuranKaryaKarsa

/**
 * Halaman Koleksi.
 *
 * Menampilkan karya yang disimpan pengguna (terbaru di atas). Data dibaca dari tabel
 * `bookmarks` di Room sehingga tetap ada setelah aplikasi ditutup.
 */
@Composable
fun LibraryScreen(
    onWorkClick: (String) -> Unit,
    onBrowse: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val container = AppViewModelProvider.container(context)
    val viewModel: LibraryViewModel =
        viewModel(factory = AppViewModelProvider.libraryFactory(container))

    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val pendingRemove by viewModel.workPendingRemove.collectAsStateWithLifecycle()

    Column(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = UkuranKaryaKarsa.jarakTepi, vertical = 12.dp)
        ) {
            Text(text = "Koleksi Saya", style = MaterialTheme.typography.titleLarge)
            Text(
                text = when {
                    state.isLoading -> "Memuat koleksi..."
                    state.isEmpty -> "Belum ada karya tersimpan"
                    else -> "${state.works.size} karya tersimpan"
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.semantics { contentDescription = "Jumlah karya tersimpan" }
            )
        }

        if (state.isLoading) {
            LoadingBox(modifier = Modifier.weight(1f))
        } else if (state.isEmpty) {
            EmptyState(
                modifier = Modifier.weight(1f),
                icon = Icons.Outlined.Bookmarks,
                title = "Koleksi masih kosong",
                message = "Simpan karya favoritmu lewat tombol bookmark pada halaman detail, " +
                    "lalu karya itu akan muncul di sini.",
                actionLabel = "Jelajahi karya",
                onActionClick = onBrowse
            )
        } else {
            LazyColumn(
                contentPadding = PaddingValues(
                    start = UkuranKaryaKarsa.jarakTepi,
                    end = UkuranKaryaKarsa.jarakTepi,
                    bottom = 24.dp
                ),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(state.works, key = { it.id }) { work ->
                    WorkRowCard(
                        work = work,
                        onClick = { onWorkClick(work.id) },
                        trailing = {
                            IconButton(
                                onClick = { viewModel.askRemove(work) },
                                modifier = Modifier.semantics {
                                    contentDescription = "Hapus ${work.title} dari koleksi"
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.BookmarkRemove,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    )
                }
                item { Spacer(Modifier.height(4.dp)) }
            }
        }
    }

    pendingRemove?.let { work ->
        KonfirmasiDialog(
            judul = "Hapus dari koleksi?",
            pesan = "\"${work.title}\" akan dikeluarkan dari koleksi. Karya tetap bisa " +
                "dicari kembali lewat halaman Jelajah.",
            labelSetuju = "Hapus",
            onSetuju = viewModel::confirmRemove,
            onBatal = viewModel::cancelRemove
        )
    }
}
