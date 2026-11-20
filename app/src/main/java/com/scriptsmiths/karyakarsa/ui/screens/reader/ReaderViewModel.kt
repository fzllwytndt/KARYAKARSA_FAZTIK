package com.scriptsmiths.karyakarsa.ui.screens.reader

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.scriptsmiths.karyakarsa.data.local.ChapterEntity
import com.scriptsmiths.karyakarsa.data.local.WorkEntity
import com.scriptsmiths.karyakarsa.data.model.ReaderTheme
import com.scriptsmiths.karyakarsa.data.prefs.UserPreferencesRepository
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

data class ReaderUiState(
    val work: WorkEntity? = null,
    val chapters: List<ChapterEntity> = emptyList(),
    val currentIndex: Int = 1,
    val unlockedKeys: Set<String> = emptySet(),
    val fontSize: Float = UserPreferencesRepository.DEFAULT_FONT_SIZE,
    val readerTheme: ReaderTheme = ReaderTheme.TERANG,
    val kakoinBalance: Int = 0
) {
    val currentChapter: ChapterEntity?
        get() = chapters.firstOrNull { it.chapterIndex == currentIndex }

    val isLoading: Boolean get() = work == null || chapters.isEmpty()

    val hasPrevious: Boolean get() = currentIndex > 1
    val hasNext: Boolean get() = currentIndex < chapters.size

    /** Baris keterangan panel komik, satu baris per panel. */
    val comicPanels: List<String>
        get() = currentChapter?.body
            ?.lines()
            ?.map { it.trim() }
            ?.filter { it.isNotEmpty() }
            ?: emptyList()

    fun isAccessible(chapter: ChapterEntity): Boolean =
        !chapter.isPremium || unlockedKeys.contains(chapter.chapterKey)
}

sealed interface ReaderEvent {
    data class ShowMessage(val message: String) : ReaderEvent
    data class NeedTopUp(val needed: Int, val balance: Int) : ReaderEvent
}

/**
 * ViewModel reader novel maupun komik.
 *
 * Bertanggung jawab atas: bab yang sedang dibuka, penyimpanan progres baca, pengaturan
 * kenyamanan baca, serta pemeriksaan hak akses bab premium sebelum bab ditampilkan.
 */
class ReaderViewModel(
    private val workId: String,
    initialChapter: Int,
    private val karyaRepository: KaryaRepository,
    private val kakoinRepository: KakoinRepository,
    private val userPreferences: UserPreferencesRepository
) : ViewModel() {

    private val currentIndex = MutableStateFlow(initialChapter.coerceAtLeast(1))

    private val chapterPendingUnlock = MutableStateFlow<ChapterEntity?>(null)
    val pendingUnlock: StateFlow<ChapterEntity?> = chapterPendingUnlock.asStateFlow()

    private val settingsVisible = MutableStateFlow(false)
    val isSettingsVisible: StateFlow<Boolean> = settingsVisible.asStateFlow()

    private val events = MutableSharedFlow<ReaderEvent>(
        replay = 0,
        extraBufferCapacity = 4,
        onBufferOverflow = BufferOverflow.DROP_OLDEST
    )
    val uiEvents: SharedFlow<ReaderEvent> = events.asSharedFlow()

    private val karyaDanBab = combine(
        karyaRepository.work(workId),
        karyaRepository.chapters(workId)
    ) { work, chapters -> work to chapters }

    private val preferensiDanAkses = combine(
        userPreferences.preferences,
        kakoinRepository.unlockedKeys(workId),
        currentIndex
    ) { prefs, unlocked, index ->
        Triple(prefs, unlocked.toSet(), index)
    }

    val uiState: StateFlow<ReaderUiState> = combine(
        karyaDanBab,
        preferensiDanAkses
    ) { (work, chapters), (prefs, unlocked, index) ->
        ReaderUiState(
            work = work,
            chapters = chapters,
            currentIndex = index.coerceIn(1, maxOf(chapters.size, 1)),
            unlockedKeys = unlocked,
            fontSize = prefs.readerFontSize,
            readerTheme = prefs.readerTheme,
            kakoinBalance = prefs.kakoinBalance.coerceAtLeast(0)
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ReaderUiState(currentIndex = initialChapter.coerceAtLeast(1))
    )

    init {
        // Catat progres baca untuk bab pembuka.
        simpanProgres(currentIndex.value)
    }

    /** Pindah ke bab tertentu; bab premium yang belum dibuka akan memicu dialog Kakoin. */
    fun goToChapter(index: Int) {
        viewModelScope.launch {
            val chapter = karyaRepository.getChapter(workId, index) ?: return@launch
            val terbuka = !chapter.isPremium || kakoinRepository.isUnlocked(chapter.chapterKey)
            if (terbuka) {
                currentIndex.value = index
                simpanProgres(index)
            } else {
                chapterPendingUnlock.value = chapter
            }
        }
    }

    fun goToNextChapter() {
        val state = uiState.value
        if (state.hasNext) goToChapter(state.currentIndex + 1)
    }

    fun goToPreviousChapter() {
        val state = uiState.value
        if (state.hasPrevious) goToChapter(state.currentIndex - 1)
    }

    fun dismissUnlockDialog() {
        chapterPendingUnlock.value = null
    }

    fun confirmUnlock() {
        val chapter = chapterPendingUnlock.value ?: return
        val judul = uiState.value.work?.title ?: ""
        viewModelScope.launch {
            when (val hasil = kakoinRepository.unlockChapter(chapter, judul, System.currentTimeMillis())) {
                is TransactionResult.Success -> {
                    chapterPendingUnlock.value = null
                    currentIndex.value = chapter.chapterIndex
                    simpanProgres(chapter.chapterIndex)
                    events.tryEmit(ReaderEvent.ShowMessage(hasil.message))
                }
                is TransactionResult.AlreadyUnlocked -> {
                    chapterPendingUnlock.value = null
                    currentIndex.value = chapter.chapterIndex
                    simpanProgres(chapter.chapterIndex)
                }
                is TransactionResult.InsufficientFunds -> {
                    chapterPendingUnlock.value = null
                    events.tryEmit(ReaderEvent.NeedTopUp(hasil.needed, hasil.balance))
                }
            }
        }
    }

    fun showSettings() {
        settingsVisible.value = true
    }

    fun hideSettings() {
        settingsVisible.value = false
    }

    fun setFontSize(size: Float) {
        viewModelScope.launch { userPreferences.setReaderFontSize(size) }
    }

    fun setReaderTheme(theme: ReaderTheme) {
        viewModelScope.launch { userPreferences.setReaderTheme(theme) }
    }

    private fun simpanProgres(index: Int) {
        viewModelScope.launch {
            karyaRepository.saveProgress(workId, index, System.currentTimeMillis())
        }
    }
}
