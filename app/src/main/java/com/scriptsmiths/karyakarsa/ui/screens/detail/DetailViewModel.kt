package com.scriptsmiths.karyakarsa.ui.screens.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.scriptsmiths.karyakarsa.data.local.ChapterEntity
import com.scriptsmiths.karyakarsa.data.local.WorkEntity
import com.scriptsmiths.karyakarsa.data.repository.KakoinRepository
import com.scriptsmiths.karyakarsa.data.repository.KaryaRepository
import com.scriptsmiths.karyakarsa.data.repository.TransactionResult
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class DetailUiState(
    val work: WorkEntity? = null,
    val chapters: List<ChapterEntity> = emptyList(),
    val unlockedKeys: Set<String> = emptySet(),
    val isBookmarked: Boolean = false,
    val lastReadChapter: Int = 0,
    val kakoinBalance: Int = 0
) {
    val isLoading: Boolean get() = work == null

    /** Bab yang akan dibuka tombol aksi utama. */
    val nextChapterIndex: Int
        get() = when {
            lastReadChapter <= 0 -> 1
            lastReadChapter >= chapters.size -> lastReadChapter
            else -> lastReadChapter
        }

    val actionLabel: String
        get() = if (lastReadChapter <= 0) "Mulai Baca" else "Lanjut Bab $lastReadChapter"

    fun isChapterAccessible(chapter: ChapterEntity): Boolean =
        !chapter.isPremium || unlockedKeys.contains(chapter.chapterKey)
}

/** Kejadian sekali pakai yang perlu ditindaklanjuti oleh UI. */
sealed interface DetailEvent {
    data class ShowMessage(val message: String) : DetailEvent
    data class OpenReader(val chapterIndex: Int) : DetailEvent
    data class NeedTopUp(val needed: Int, val balance: Int) : DetailEvent
}

class DetailViewModel(
    private val workId: String,
    private val karyaRepository: KaryaRepository,
    private val kakoinRepository: KakoinRepository
) : ViewModel() {

    /** Bab premium yang sedang dikonfirmasi pembeliannya; null berarti dialog tertutup. */
    private val chapterPendingUnlock = MutableStateFlow<ChapterEntity?>(null)
    val pendingUnlock: StateFlow<ChapterEntity?> = chapterPendingUnlock.asStateFlow()

    private val events = MutableSharedFlow<DetailEvent>(
        replay = 0,
        extraBufferCapacity = 4,
        onBufferOverflow = BufferOverflow.DROP_OLDEST
    )
    val uiEvents: SharedFlow<DetailEvent> = events.asSharedFlow()

    private val karyaDanBab = combine(
        karyaRepository.work(workId),
        karyaRepository.chapters(workId)
    ) { work, chapters -> work to chapters }

    private val statusPengguna = combine(
        karyaRepository.isBookmarked(workId),
        karyaRepository.progress(workId),
        kakoinRepository.unlockedKeys(workId),
        kakoinRepository.balance
    ) { bookmarked, progress, unlocked, saldo ->
        StatusPengguna(
            bookmarked = bookmarked,
            lastChapter = progress?.lastChapterIndex ?: 0,
            unlocked = unlocked.toSet(),
            saldo = saldo
        )
    }

    val uiState: StateFlow<DetailUiState> = combine(
        karyaDanBab,
        statusPengguna
    ) { (work, chapters), status ->
        DetailUiState(
            work = work,
            chapters = chapters,
            unlockedKeys = status.unlocked,
            isBookmarked = status.bookmarked,
            lastReadChapter = status.lastChapter,
            kakoinBalance = status.saldo
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = DetailUiState()
    )

    /** Menyimpan atau mengeluarkan karya dari koleksi. */
    fun toggleBookmark() {
        viewModelScope.launch {
            val sudahTersimpan = uiState.value.isBookmarked
            if (sudahTersimpan) {
                karyaRepository.removeBookmark(workId)
                events.tryEmit(DetailEvent.ShowMessage("Dihapus dari koleksi"))
            } else {
                karyaRepository.addBookmark(workId, System.currentTimeMillis())
                events.tryEmit(DetailEvent.ShowMessage("Disimpan ke koleksi"))
            }
        }
    }

    /**
     * Permintaan membuka satu bab.
     *
     * Bab gratis atau bab premium yang sudah dibuka langsung diteruskan ke reader;
     * bab premium yang belum dibuka memunculkan dialog konfirmasi pembelian.
     */
    fun requestOpenChapter(chapter: ChapterEntity) {
        val state = uiState.value
        if (state.isChapterAccessible(chapter)) {
            events.tryEmit(DetailEvent.OpenReader(chapter.chapterIndex))
        } else {
            chapterPendingUnlock.value = chapter
        }
    }

    fun dismissUnlockDialog() {
        chapterPendingUnlock.value = null
    }

    /** Menjalankan pembelian bab premium setelah pengguna menekan setuju pada dialog. */
    fun confirmUnlock() {
        val chapter = chapterPendingUnlock.value ?: return
        val judul = uiState.value.work?.title ?: ""
        viewModelScope.launch {
            when (val hasil = kakoinRepository.unlockChapter(chapter, judul, System.currentTimeMillis())) {
                is TransactionResult.Success -> {
                    chapterPendingUnlock.value = null
                    events.tryEmit(DetailEvent.ShowMessage(hasil.message))
                    events.tryEmit(DetailEvent.OpenReader(chapter.chapterIndex))
                }
                is TransactionResult.AlreadyUnlocked -> {
                    chapterPendingUnlock.value = null
                    events.tryEmit(DetailEvent.OpenReader(chapter.chapterIndex))
                }
                is TransactionResult.InsufficientFunds -> {
                    chapterPendingUnlock.value = null
                    events.tryEmit(DetailEvent.NeedTopUp(hasil.needed, hasil.balance))
                }
            }
        }
    }

    private data class StatusPengguna(
        val bookmarked: Boolean,
        val lastChapter: Int,
        val unlocked: Set<String>,
        val saldo: Int
    )
}
