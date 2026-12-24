package com.scriptsmiths.karyakarsa.ui.screens.reader

import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Comment
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material.icons.automirrored.filled.NavigateBefore
import androidx.compose.material.icons.automirrored.filled.NavigateNext
import androidx.compose.material.icons.filled.FormatSize
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.scriptsmiths.karyakarsa.data.model.ReaderTheme
import com.scriptsmiths.karyakarsa.data.model.WorkType
import com.scriptsmiths.karyakarsa.data.prefs.UserPreferencesRepository
import com.scriptsmiths.karyakarsa.ui.AppViewModelProvider
import com.scriptsmiths.karyakarsa.ui.components.ComicPanel
import com.scriptsmiths.karyakarsa.ui.components.KonfirmasiTransaksiDialog
import com.scriptsmiths.karyakarsa.ui.components.LoadingBox
import com.scriptsmiths.karyakarsa.ui.components.SaldoTidakCukupDialog
import com.scriptsmiths.karyakarsa.ui.theme.BacaGelapLatar
import com.scriptsmiths.karyakarsa.ui.theme.BacaGelapTeks
import com.scriptsmiths.karyakarsa.ui.theme.BacaSepiaLatar
import com.scriptsmiths.karyakarsa.ui.theme.BacaSepiaTeks
import com.scriptsmiths.karyakarsa.ui.theme.BacaTerangLatar
import com.scriptsmiths.karyakarsa.ui.theme.BacaTerangTeks
import com.scriptsmiths.karyakarsa.ui.theme.UkuranKaryaKarsa

/**
 * Halaman Reader.
 *
 * Satu Composable melayani dua jenis karya: novel (teks bergulir dengan pengaturan
 * kenyamanan baca) dan komik (panel vertikal). Pemilihan tampilan mengikuti tipe karya.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReaderScreen(
    workId: String,
    chapterIndex: Int,
    onBack: () -> Unit,
    onGoToKakoin: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val container = AppViewModelProvider.container(context)
    val viewModel: ReaderViewModel = viewModel(
        key = "reader-$workId",
        factory = AppViewModelProvider.readerFactory(container, workId, chapterIndex)
    )

    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val pendingUnlock by viewModel.pendingUnlock.collectAsStateWithLifecycle()
    val pengaturanTampil by viewModel.isSettingsVisible.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var saldoKurang by remember { mutableStateOf<Pair<Int, Int>?>(null) }
    val sheetState = rememberModalBottomSheetState()
    var komentarTampil by remember { mutableStateOf(false) }
    val komentarSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    // Komentar dimuat per bab: berganti bab berarti ViewModel komentar yang baru.
    val komentarViewModel: KomentarViewModel = viewModel(
        key = "komentar-$workId-${state.currentIndex}",
        factory = AppViewModelProvider.komentarFactory(container, workId, state.currentIndex)
    )
    val komentarState by komentarViewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.uiEvents.collect { event ->
            when (event) {
                is ReaderEvent.ShowMessage -> snackbarHostState.showSnackbar(event.message)
                is ReaderEvent.NeedTopUp -> saldoKurang = event.needed to event.balance
            }
        }
    }
    LaunchedEffect(komentarViewModel) {
        komentarViewModel.pesanUntukLayar.collect { snackbarHostState.showSnackbar(it) }
    }

    val latar = when (state.readerTheme) {
        ReaderTheme.TERANG -> BacaTerangLatar
        ReaderTheme.SEPIA -> BacaSepiaLatar
        ReaderTheme.GELAP -> BacaGelapLatar
    }
    val warnaTeks = when (state.readerTheme) {
        ReaderTheme.TERANG -> BacaTerangTeks
        ReaderTheme.SEPIA -> BacaSepiaTeks
        ReaderTheme.GELAP -> BacaGelapTeks
    }
    val isNovel = state.work?.type != WorkType.KOMIK

    Scaffold(
        modifier = modifier,
        containerColor = if (isNovel) latar else MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = if (isNovel) latar else MaterialTheme.colorScheme.surface,
                    titleContentColor = if (isNovel) warnaTeks else MaterialTheme.colorScheme.onSurface,
                    // Latar baca (terang/sepia/gelap) tidak selalu sama dengan tema aplikasi, jadi
                    // ikon harus mengikuti warna teks baca agar tetap terbaca.
                    navigationIconContentColor = if (isNovel) warnaTeks else MaterialTheme.colorScheme.onSurface,
                    actionIconContentColor = if (isNovel) warnaTeks else MaterialTheme.colorScheme.onSurface
                ),
                title = {
                    Column {
                        Text(
                            text = state.currentChapter?.title ?: "Membaca",
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Bab ${state.currentIndex} dari ${state.chapters.size} · " +
                                (state.work?.title ?: ""),
                            style = MaterialTheme.typography.labelSmall,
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
                },
                actions = {
                    IconButton(
                        onClick = viewModel::showSettings,
                        modifier = Modifier.semantics {
                            contentDescription = "Pengaturan baca"
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Filled.FormatSize,
                            contentDescription = null
                        )
                    }
                }
            )
        }
    ) { padding ->
        if (state.isLoading) {
            LoadingBox(modifier = Modifier.padding(padding))
            return@Scaffold
        }

        val listState = rememberLazyListState()
        LaunchedEffect(state.currentIndex) {
            listState.scrollToItem(0)
        }

        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(if (isNovel) latar else MaterialTheme.colorScheme.background),
            contentPadding = PaddingValues(
                start = UkuranKaryaKarsa.jarakTepi,
                end = UkuranKaryaKarsa.jarakTepi,
                top = 10.dp,
                bottom = 28.dp
            ),
            verticalArrangement = Arrangement.spacedBy(if (isNovel) 0.dp else 12.dp)
        ) {
            if (isNovel) {
                item {
                    Text(
                        text = "Bab ${state.currentIndex} — ${state.currentChapter?.title ?: ""}",
                        style = MaterialTheme.typography.titleLarge,
                        color = warnaTeks
                    )
                }
                item { Spacer(Modifier.height(14.dp)) }
                items(state.currentChapter?.body?.split("\n\n") ?: emptyList()) { paragraf ->
                    Text(
                        text = paragraf.trim().replace("\n", " "),
                        fontSize = state.fontSize.sp,
                        lineHeight = (state.fontSize * 1.72f).sp,
                        color = warnaTeks,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )
                }
            } else {
                itemsIndexed(state.comicPanels) { indeks, keterangan ->
                    ComicPanel(
                        panelNumber = indeks + 1,
                        caption = keterangan,
                        coverSeed = state.work?.coverSeed ?: 0
                    )
                }
            }

            item { Spacer(Modifier.height(10.dp)) }
            item {
                NavigasiBab(
                    adaSebelumnya = state.hasPrevious,
                    adaBerikutnya = state.hasNext,
                    nomorBabBerikutnya = state.currentIndex + 1,
                    babBerikutnyaPremium = state.chapters
                        .firstOrNull { it.chapterIndex == state.currentIndex + 1 }
                        ?.let { !state.isAccessible(it) } == true,
                    onSebelumnya = viewModel::goToPreviousChapter,
                    onBerikutnya = viewModel::goToNextChapter,
                    onSelesai = onBack,
                    warnaTeksBaca = if (isNovel) warnaTeks else null
                )
            }
            item {
                Spacer(Modifier.height(8.dp))
                OutlinedButton(
                    onClick = {
                        komentarViewModel.muat()
                        komentarTampil = true
                    },
                    colors = if (isNovel) {
                        ButtonDefaults.outlinedButtonColors(contentColor = warnaTeks)
                    } else {
                        ButtonDefaults.outlinedButtonColors()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .semantics { contentDescription = "Buka komentar bab" }
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Comment,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    val total = komentarState.data.total
                    Text(if (total > 0) "Komentar bab ini ($total)" else "Komentar bab ini")
                }
            }
        }
    }

    // Lembar komentar bab.
    if (komentarTampil) {
        ModalBottomSheet(
            onDismissRequest = { komentarTampil = false },
            sheetState = komentarSheetState
        ) {
            IsiLembarKomentar(
                nomorBab = state.currentIndex,
                state = komentarState,
                onIsianBerubah = komentarViewModel::ubahIsian,
                onKirim = komentarViewModel::kirim,
                onHapus = komentarViewModel::hapus,
                onMuatLagi = komentarViewModel::muatLagi,
                onCobaLagi = komentarViewModel::muat
            )
        }
    }

    // Lembar pengaturan kenyamanan baca.
    if (pengaturanTampil) {
        ModalBottomSheet(
            onDismissRequest = viewModel::hideSettings,
            sheetState = sheetState
        ) {
            PengaturanBaca(
                fontSize = state.fontSize,
                tema = state.readerTheme,
                onFontSizeChange = viewModel::setFontSize,
                onTemaChange = viewModel::setReaderTheme
            )
        }
    }

    pendingUnlock?.let { chapter ->
        KonfirmasiTransaksiDialog(
            judul = "Bab premium",
            pesan = "Bab ${chapter.chapterIndex} — ${chapter.title} perlu dibuka memakai Kakoin " +
                "sebelum bisa dibaca.",
            saldoSekarang = state.kakoinBalance,
            jumlah = -chapter.priceKakoin,
            labelSetuju = "Buka dengan ${chapter.priceKakoin} Kakoin",
            icon = Icons.Filled.LockOpen,
            onSetuju = viewModel::confirmUnlock,
            onBatal = viewModel::dismissUnlockDialog
        )
    }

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
private fun NavigasiBab(
    adaSebelumnya: Boolean,
    adaBerikutnya: Boolean,
    nomorBabBerikutnya: Int,
    babBerikutnyaPremium: Boolean,
    onSebelumnya: () -> Unit,
    onBerikutnya: () -> Unit,
    onSelesai: () -> Unit,
    warnaTeksBaca: androidx.compose.ui.graphics.Color? = null
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = onSebelumnya,
                enabled = adaSebelumnya,
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = warnaTeksBaca ?: MaterialTheme.colorScheme.primary,
                    disabledContentColor = (warnaTeksBaca ?: MaterialTheme.colorScheme.onSurface).copy(alpha = 0.35f)
                ),
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.NavigateBefore,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Text("Sebelumnya")
            }
            Button(
                onClick = if (adaBerikutnya) onBerikutnya else onSelesai,
                modifier = Modifier
                    .weight(1f)
                    .semantics {
                        contentDescription = if (adaBerikutnya) {
                            "Bab berikutnya"
                        } else {
                            "Selesai membaca"
                        }
                    }
            ) {
                Text(if (adaBerikutnya) "Bab $nomorBabBerikutnya" else "Selesai")
                if (adaBerikutnya) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.NavigateNext,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
        if (adaBerikutnya && babBerikutnyaPremium) {
            Spacer(Modifier.height(6.dp))
            Text(
                text = "Bab berikutnya adalah bab premium — akan muncul konfirmasi Kakoin.",
                style = MaterialTheme.typography.labelSmall,
                color = warnaTeksBaca?.copy(alpha = 0.7f) ?: MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

/** Isi lembar pengaturan: ukuran teks dan tema baca. */
@Composable
private fun PengaturanBaca(
    fontSize: Float,
    tema: ReaderTheme,
    onFontSizeChange: (Float) -> Unit,
    onTemaChange: (ReaderTheme) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = UkuranKaryaKarsa.jarakTepi)
            .padding(bottom = 28.dp)
    ) {
        Text(text = "Pengaturan Baca", style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(18.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(text = "Ukuran teks", style = MaterialTheme.typography.titleSmall)
            Spacer(Modifier.width(8.dp))
            Text(
                text = "${fontSize.toInt()} sp",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary
            )
        }
        Slider(
            value = fontSize,
            onValueChange = onFontSizeChange,
            valueRange = UserPreferencesRepository.MIN_FONT_SIZE..UserPreferencesRepository.MAX_FONT_SIZE,
            steps = 11,
            modifier = Modifier.semantics { contentDescription = "Penggeser ukuran teks" }
        )
        Text(
            text = "Contoh teks dengan ukuran saat ini.",
            fontSize = fontSize.sp,
            lineHeight = (fontSize * 1.6f).sp
        )

        Spacer(Modifier.height(20.dp))
        Text(text = "Tema baca", style = MaterialTheme.typography.titleSmall)
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ReaderTheme.entries.forEach { pilihan ->
                FilterChip(
                    selected = tema == pilihan,
                    onClick = { onTemaChange(pilihan) },
                    label = { Text(pilihan.label) },
                    leadingIcon = {
                        Box(
                            modifier = Modifier
                                .size(14.dp)
                                .background(
                                    when (pilihan) {
                                        ReaderTheme.TERANG -> BacaTerangLatar
                                        ReaderTheme.SEPIA -> BacaSepiaLatar
                                        ReaderTheme.GELAP -> BacaGelapLatar
                                    }
                                )
                        )
                    }
                )
            }
        }

        Spacer(Modifier.height(16.dp))
        Text(
            text = "Pengaturan ini tersimpan lewat DataStore, sehingga tetap sama " +
                "saat aplikasi dibuka kembali.",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
