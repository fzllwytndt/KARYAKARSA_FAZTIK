package com.scriptsmiths.karyakarsa.ui.screens.mywork

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.scriptsmiths.karyakarsa.data.local.ChapterEntity
import com.scriptsmiths.karyakarsa.data.local.WorkEntity
import com.scriptsmiths.karyakarsa.data.repository.KaryaRepository
import com.scriptsmiths.karyakarsa.data.repository.KaryaResult
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ChapterListUiState(
    val work: WorkEntity? = null,
    val chapters: List<ChapterEntity> = emptyList(),
    val memuat: Boolean = true,
    val bolehKelola: Boolean = false
) {
    val jumlahPremium: Int get() = chapters.count { it.isPremium }
}

/**
 * ViewModel halaman kelola bab.
 *
 * Hak kelola dihitung ulang di sini dari data karya, bukan dititipkan lewat argumen navigasi,
 * supaya pengguna tidak bisa membuka halaman bab karya orang lain hanya dengan menebak rutenya.
 */
class ChapterListViewModel(
    private val workId: String,
    private val isAdmin: Boolean,
    private val requesterId: String?,
    private val karyaRepository: KaryaRepository
) : ViewModel() {

    private val events = MutableSharedFlow<String>(replay = 0, extraBufferCapacity = 3)
    val messages: SharedFlow<String> = events.asSharedFlow()

    val uiState: StateFlow<ChapterListUiState> = combine(
        karyaRepository.work(workId),
        karyaRepository.chapters(workId)
    ) { karya, babs ->
        ChapterListUiState(
            work = karya,
            chapters = babs,
            memuat = false,
            bolehKelola = karya != null &&
                karyaRepository.dapatDikelola(karya, requesterId, isAdmin)
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ChapterListUiState()
    )

    fun hapusBab(chapterIndex: Int) {
        viewModelScope.launch {
            val hasil = karyaRepository.deleteChapter(
                workId = workId,
                chapterIndex = chapterIndex,
                requesterId = requesterId,
                isAdmin = isAdmin
            )
            events.tryEmit(
                when (hasil) {
                    is KaryaResult.Success -> hasil.message
                    is KaryaResult.Failure -> hasil.message
                }
            )
        }
    }
}
