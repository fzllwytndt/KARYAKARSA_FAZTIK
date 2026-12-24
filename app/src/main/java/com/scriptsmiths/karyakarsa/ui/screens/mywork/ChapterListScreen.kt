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
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.scriptsmiths.karyakarsa.data.local.ChapterEntity
import com.scriptsmiths.karyakarsa.ui.AppViewModelProvider
import com.scriptsmiths.karyakarsa.ui.components.GenreTag
import com.scriptsmiths.karyakarsa.ui.components.KonfirmasiDialog
import com.scriptsmiths.karyakarsa.ui.components.LoadingBox
import com.scriptsmiths.karyakarsa.ui.theme.UkuranKaryaKarsa

/**
 * Halaman kelola bab satu karya.
 *
 * Bab adalah isi sesungguhnya dari sebuah karya, jadi CRUD-nya dipisahkan dari formulir
 * metadata: di sini bab ditambah, diurutkan ulang otomatis saat dihapus, dan disunting.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChapterListScreen(
    workId: String,
    isAdmin: Boolean,
    requesterId: String?,
    onBack: () -> Unit,
    onTambahBab: () -> Unit,
    onUbahBab: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val container = AppViewModelProvider.container(context)
    val viewModel: ChapterListViewModel = viewModel(
        key = "kelola-bab-$workId",
        factory = AppViewModelProvider.chapterListFactory(
            container = container,
            workId = workId,
            isAdmin = isAdmin,
            requesterId = requesterId
        )
    )

    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var konfirmasiHapus by remember { mutableStateOf<ChapterEntity?>(null) }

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
                        Text(
                            text = state.work?.title ?: "Kelola Bab",
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${state.chapters.size} bab - " +
                                "${state.jumlahPremium} premium",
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
            if (state.bolehKelola) {
                ExtendedFloatingActionButton(
                    onClick = onTambahBab,
                    icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                    text = { Text("Tambah Bab") },
                    modifier = Modifier.semantics { contentDescription = "Tambah bab baru" }
                )
            }
        }
    ) { padding ->
        if (state.memuat) {
            LoadingBox(modifier = Modifier.padding(padding))
            return@Scaffold
        }

        if (!state.bolehKelola) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(horizontal = 32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Lock,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(48.dp)
                )
                Spacer(Modifier.height(12.dp))
                Text(
                    text = "Bab karya ini tidak dapat kamu kelola",
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Hanya pemilik karya dan admin yang boleh menambah, mengubah, " +
                        "atau menghapus bab.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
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
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (state.chapters.isEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = "Belum ada bab",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "Karya tanpa bab belum bisa dibaca pembaca lain. " +
                                    "Tambahkan Bab 1 lewat tombol Tambah Bab.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                    }
                }
            }

            items(state.chapters, key = { it.chapterIndex }) { bab ->
                BarisKelolaBab(
                    chapter = bab,
                    onUbah = { onUbahBab(bab.chapterIndex) },
                    onHapus = { konfirmasiHapus = bab }
                )
            }
        }
    }

    val hapus = konfirmasiHapus
    if (hapus != null) {
        KonfirmasiDialog(
            judul = "Hapus Bab ${hapus.chapterIndex}?",
            pesan = "Bab \"${hapus.title}\" akan dihapus dan bab sesudahnya dinomori ulang " +
                "agar urutannya tetap rapi.",
            labelSetuju = "Hapus",
            onSetuju = {
                viewModel.hapusBab(hapus.chapterIndex)
                konfirmasiHapus = null
            },
            onBatal = { konfirmasiHapus = null }
        )
    }
}

@Composable
private fun BarisKelolaBab(
    chapter: ChapterEntity,
    onUbah: () -> Unit,
    onHapus: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .semantics { contentDescription = "Bab ${chapter.chapterIndex} ${chapter.title}" }
    ) {
        Row(
            modifier = Modifier.padding(start = 14.dp, top = 10.dp, bottom = 10.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Bab ${chapter.chapterIndex}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = chapter.title,
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = if (chapter.isPremium) {
                            Icons.Filled.Lock
                        } else {
                            Icons.Filled.LockOpen
                        },
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = if (chapter.isPremium) {
                            "Premium - ${chapter.priceKakoin} Kakoin"
                        } else {
                            "Gratis"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.width(8.dp))
                    GenreTag(label = "${chapter.body.length} karakter")
                }
            }
            IconButton(
                onClick = onUbah,
                modifier = Modifier.semantics {
                    contentDescription = "Ubah bab ${chapter.chapterIndex}"
                }
            ) {
                Icon(
                    imageVector = Icons.Filled.Edit,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
            }
            IconButton(
                onClick = onHapus,
                modifier = Modifier.semantics {
                    contentDescription = "Hapus bab ${chapter.chapterIndex}"
                }
            ) {
                Icon(
                    imageVector = Icons.Filled.Delete,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}
