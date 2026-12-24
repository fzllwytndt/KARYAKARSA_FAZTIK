package com.scriptsmiths.karyakarsa.ui.screens.detail

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.scriptsmiths.karyakarsa.data.local.ChapterEntity
import com.scriptsmiths.karyakarsa.data.local.WorkEntity
import com.scriptsmiths.karyakarsa.ui.AppViewModelProvider
import com.scriptsmiths.karyakarsa.ui.components.GenreTag
import com.scriptsmiths.karyakarsa.ui.components.KonfirmasiTransaksiDialog
import com.scriptsmiths.karyakarsa.ui.components.LoadingBox
import com.scriptsmiths.karyakarsa.ui.components.SaldoTidakCukupDialog
import com.scriptsmiths.karyakarsa.ui.components.WorkCover
import com.scriptsmiths.karyakarsa.ui.components.formatPembaca
import com.scriptsmiths.karyakarsa.ui.theme.UkuranKaryaKarsa

/**
 * Halaman Detail Karya.
 *
 * Menampilkan metadata lengkap, sinopsis yang dapat dilipat, daftar bab beserta status
 * gratis/premium/terbuka, tombol koleksi, dan tombol aksi baca yang menyesuaikan progres.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailScreen(
    workId: String,
    onBack: () -> Unit,
    onOpenReader: (String, Int) -> Unit,
    onGoToKakoin: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val container = AppViewModelProvider.container(context)
    val viewModel: DetailViewModel = viewModel(
        key = "detail-$workId",
        factory = AppViewModelProvider.detailFactory(container, workId)
    )

    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val pendingUnlock by viewModel.pendingUnlock.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var saldoKurang by remember { mutableStateOf<Pair<Int, Int>?>(null) }

    val ulasanViewModel: UlasanViewModel = viewModel(
        key = "ulasan-$workId",
        factory = AppViewModelProvider.ulasanFactory(container, workId)
    )
    val ulasanState by ulasanViewModel.uiState.collectAsStateWithLifecycle()
    var dialogUlasan by remember { mutableStateOf(false) }
    var ulasanDihapus by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        ulasanViewModel.pesanUntukLayar.collect { snackbarHostState.showSnackbar(it) }
    }

    LaunchedEffect(Unit) {
        viewModel.uiEvents.collect { event ->
            when (event) {
                is DetailEvent.ShowMessage -> snackbarHostState.showSnackbar(event.message)
                is DetailEvent.OpenReader -> onOpenReader(workId, event.chapterIndex)
                is DetailEvent.NeedTopUp -> saldoKurang = event.needed to event.balance
            }
        }
    }

    Scaffold(
        modifier = modifier,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = state.work?.title ?: "Detail Karya",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Kembali"
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = viewModel::toggleBookmark,
                        modifier = Modifier.semantics {
                            contentDescription = if (state.isBookmarked) {
                                "Hapus dari koleksi"
                            } else {
                                "Simpan ke koleksi"
                            }
                        }
                    ) {
                        Icon(
                            imageVector = if (state.isBookmarked) {
                                Icons.Filled.Bookmark
                            } else {
                                Icons.Filled.BookmarkBorder
                            },
                            contentDescription = null,
                            tint = if (state.isBookmarked) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            }
                        )
                    }
                }
            )
        }
    ) { padding ->
        val work = state.work
        if (work == null) {
            LoadingBox(modifier = Modifier.padding(padding))
            return@Scaffold
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item { KepalaDetail(work = work) }

            item {
                TombolAksi(
                    label = state.actionLabel,
                    tersimpan = state.isBookmarked,
                    onBaca = {
                        val target = state.chapters
                            .firstOrNull { it.chapterIndex == state.nextChapterIndex }
                            ?: state.chapters.firstOrNull()
                        if (target != null) viewModel.requestOpenChapter(target)
                    },
                    onToggleBookmark = viewModel::toggleBookmark
                )
            }

            item { Sinopsis(text = work.synopsis) }

            item {
                Text(
                    text = "Daftar Bab (${state.chapters.size})",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(horizontal = UkuranKaryaKarsa.jarakTepi)
                )
            }

            if (state.chapters.isEmpty()) {
                item {
                    Text(
                        text = "Karya ini belum memiliki bab. Pemiliknya masih menulis — " +
                            "simpan ke koleksi agar mudah ditemukan saat babnya terbit.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = UkuranKaryaKarsa.jarakTepi)
                    )
                }
            }

            items(state.chapters.size) { indeks ->
                val chapter = state.chapters[indeks]
                BarisBab(
                    chapter = chapter,
                    terbuka = state.isChapterAccessible(chapter),
                    sedangDibaca = chapter.chapterIndex == state.lastReadChapter,
                    onClick = { viewModel.requestOpenChapter(chapter) },
                    modifier = Modifier.padding(horizontal = UkuranKaryaKarsa.jarakTepi)
                )
            }

            bagianUlasan(
                state = ulasanState,
                onTulis = { dialogUlasan = true },
                onHapusMilikku = { ulasanDihapus = true },
                onHapusUlasan = ulasanViewModel::hapusUlasan,
                onMuatLagi = ulasanViewModel::muatLagi,
                onCobaLagi = ulasanViewModel::muat
            )
        }
    }

    if (dialogUlasan) {
        DialogUlasan(
            ulasanAwal = ulasanState.data.milikku,
            onKirim = ulasanViewModel::kirim,
            onTutup = { dialogUlasan = false }
        )
    }

    if (ulasanDihapus) {
        com.scriptsmiths.karyakarsa.ui.components.KonfirmasiDialog(
            judul = "Hapus ulasanmu?",
            pesan = "Bintang dan teks ulasanmu dihapus, dan rating karya dihitung ulang.",
            labelSetuju = "Hapus",
            onSetuju = {
                ulasanDihapus = false
                ulasanViewModel.hapusMilikku()
            },
            onBatal = { ulasanDihapus = false }
        )
    }

    // Dialog konfirmasi pembelian bab premium.
    pendingUnlock?.let { chapter ->
        KonfirmasiTransaksiDialog(
            judul = "Buka bab premium?",
            pesan = "Bab ${chapter.chapterIndex} — ${chapter.title} adalah bab premium. " +
                "Membuka bab ini memakai ${chapter.priceKakoin} Kakoin dan hanya dipungut sekali.",
            saldoSekarang = state.kakoinBalance,
            jumlah = -chapter.priceKakoin,
            labelSetuju = "Buka dengan ${chapter.priceKakoin} Kakoin",
            icon = Icons.Filled.LockOpen,
            onSetuju = viewModel::confirmUnlock,
            onBatal = viewModel::dismissUnlockDialog
        )
    }

    // Dialog saldo tidak cukup.
    saldoKurang?.let { (dibutuhkan, saldo) ->
        SaldoTidakCukupDialog(
            dibutuhkan = dibutuhkan,
            saldo = saldo,
            onTopUp = {
                saldoKurang = null
                onGoToKakoin()
            },
            onTutup = { saldoKurang = null }
        )
    }
}

@Composable
private fun KepalaDetail(work: WorkEntity) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = UkuranKaryaKarsa.jarakTepi, vertical = 8.dp)
    ) {
        WorkCover(
            title = work.title,
            coverSeed = work.coverSeed,
            type = work.type,
            width = 118.dp,
            height = 168.dp,
            showTitle = false
        )
        Spacer(Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = work.title, style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(4.dp))
            Text(
                text = work.author,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(8.dp))
            Row {
                GenreTag(label = work.type.label, highlight = true)
                Spacer(Modifier.width(6.dp))
                GenreTag(label = work.genre.label)
            }
            Spacer(Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.Star,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(15.dp)
                )
                Spacer(Modifier.width(4.dp))
                Text(text = work.rating.toString(), style = MaterialTheme.typography.labelLarge)
                Spacer(Modifier.width(12.dp))
                Icon(
                    imageVector = Icons.Outlined.Visibility,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(15.dp)
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    text = formatPembaca(work.readerCount),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = work.tagline,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun TombolAksi(
    label: String,
    tersimpan: Boolean,
    onBaca: () -> Unit,
    onToggleBookmark: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = UkuranKaryaKarsa.jarakTepi),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Button(
            onClick = onBaca,
            modifier = Modifier
                .weight(1f)
                .height(48.dp)
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.MenuBook,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.width(8.dp))
            Text(text = label)
        }
        Spacer(Modifier.width(10.dp))
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = if (tersimpan) {
                MaterialTheme.colorScheme.primaryContainer
            } else {
                MaterialTheme.colorScheme.surfaceVariant
            },
            modifier = Modifier
                .size(48.dp)
                .clickable(onClick = onToggleBookmark)
                .semantics {
                    contentDescription = if (tersimpan) {
                        "Hapus dari koleksi"
                    } else {
                        "Tombol simpan koleksi"
                    }
                }
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = if (tersimpan) {
                        Icons.Filled.Bookmark
                    } else {
                        Icons.Filled.BookmarkBorder
                    },
                    contentDescription = null,
                    tint = if (tersimpan) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    }
                )
            }
        }
    }
}

@Composable
private fun Sinopsis(text: String) {
    var dibentangkan by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = UkuranKaryaKarsa.jarakTepi)
    ) {
        Text(text = "Sinopsis", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(6.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            maxLines = if (dibentangkan) Int.MAX_VALUE else 4,
            overflow = TextOverflow.Ellipsis,
            // Sinopsis mengembang dan menciut dengan halus, bukan melompat.
            modifier = Modifier.animateContentSize(
                animationSpec = androidx.compose.animation.core.tween(320)
            )
        )
        Row(
            modifier = Modifier
                .clickable { dibentangkan = !dibentangkan }
                .padding(vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (dibentangkan) "Tutup sinopsis" else "Baca selengkapnya",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary
            )
            Icon(
                imageVector = if (dibentangkan) {
                    Icons.Filled.ExpandLess
                } else {
                    Icons.Filled.ExpandMore
                },
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun BarisBab(
    chapter: ChapterEntity,
    terbuka: Boolean,
    sedangDibaca: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .semantics { contentDescription = "Bab ${chapter.chapterIndex} ${chapter.title}" },
        color = if (sedangDibaca) {
            MaterialTheme.colorScheme.secondaryContainer
        } else {
            MaterialTheme.colorScheme.surface
        },
        tonalElevation = 1.dp
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(17.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = chapter.chapterIndex.toString(),
                    style = MaterialTheme.typography.labelLarge
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = chapter.title,
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = when {
                        !chapter.isPremium -> "Gratis"
                        terbuka -> "Premium · sudah dibuka"
                        else -> "Premium · ${chapter.priceKakoin} Kakoin"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(
                imageVector = when {
                    !chapter.isPremium -> Icons.AutoMirrored.Filled.MenuBook
                    terbuka -> Icons.Filled.CheckCircle
                    else -> Icons.Filled.Lock
                },
                contentDescription = null,
                tint = when {
                    !chapter.isPremium -> MaterialTheme.colorScheme.onSurfaceVariant
                    terbuka -> MaterialTheme.colorScheme.primary
                    else -> MaterialTheme.colorScheme.error
                },
                modifier = Modifier.size(18.dp)
            )
        }
    }
}
