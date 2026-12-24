package com.scriptsmiths.karyakarsa.ui.screens.mywork

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.scriptsmiths.karyakarsa.data.local.WorkWithChapterCount
import com.scriptsmiths.karyakarsa.data.model.WorkType
import com.scriptsmiths.karyakarsa.data.repository.KaryaResult
import com.scriptsmiths.karyakarsa.data.repository.KaryaRepository
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class MyWorksUiState(
    val works: List<WorkWithChapterCount> = emptyList(),
    val memuat: Boolean = true
) {
    val totalKarya: Int get() = works.size
    val totalNovel: Int get() = works.count { it.type == WorkType.NOVEL }
    val totalBab: Int get() = works.sumOf { it.chapterCount }
}

/**
 * ViewModel halaman "Karya Saya".
 *
 * Daftar karya dibaca memakai [KaryaRepository.worksByOwner] sehingga pengguna hanya pernah
 * melihat karya miliknya sendiri; penghapusan pun dikirim bersama id pemilik agar
 * pemeriksaan hak akses tetap terjadi di lapisan data, bukan hanya di tampilan.
 */
class MyWorksViewModel(
    private val ownerId: String,
    private val karyaRepository: KaryaRepository
) : ViewModel() {

    init {
        viewModelScope.launch { karyaRepository.syncCatalog() }
    }

    private val events = MutableSharedFlow<String>(replay = 0, extraBufferCapacity = 3)
    val messages: SharedFlow<String> = events.asSharedFlow()

    val uiState: StateFlow<MyWorksUiState> = karyaRepository.worksByOwner(ownerId)
        .map { daftar -> MyWorksUiState(works = daftar, memuat = false) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = MyWorksUiState()
        )

    fun hapusKarya(workId: String) {
        viewModelScope.launch {
            val hasil = karyaRepository.deleteWork(
                workId = workId,
                requesterId = ownerId,
                isAdmin = false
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
