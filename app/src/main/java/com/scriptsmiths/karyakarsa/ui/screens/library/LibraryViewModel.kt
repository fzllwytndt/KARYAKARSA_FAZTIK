package com.scriptsmiths.karyakarsa.ui.screens.library

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.scriptsmiths.karyakarsa.data.local.WorkEntity
import com.scriptsmiths.karyakarsa.data.repository.KaryaRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class LibraryUiState(
    val works: List<WorkEntity> = emptyList(),
    val isEmpty: Boolean = true,
    /**
     * True selama emisi pertama dari Room belum datang. Dipisahkan dari [isEmpty] supaya
     * halaman tidak sempat menampilkan "koleksi masih kosong" padahal datanya masih dimuat.
     */
    val isLoading: Boolean = true
)

/** ViewModel halaman Koleksi (karya tersimpan). */
class LibraryViewModel(
    private val karyaRepository: KaryaRepository
) : ViewModel() {

    /** Karya yang sedang dikonfirmasi penghapusannya dari koleksi. */
    private val pendingRemove = MutableStateFlow<WorkEntity?>(null)
    val workPendingRemove: StateFlow<WorkEntity?> = pendingRemove.asStateFlow()

    val uiState: StateFlow<LibraryUiState> = karyaRepository.bookmarkedWorks()
        .map { daftar ->
            LibraryUiState(
                works = daftar,
                isEmpty = daftar.isEmpty(),
                isLoading = false
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = LibraryUiState()
        )

    fun askRemove(work: WorkEntity) {
        pendingRemove.value = work
    }

    fun cancelRemove() {
        pendingRemove.value = null
    }

    fun confirmRemove() {
        val work = pendingRemove.value ?: return
        viewModelScope.launch {
            karyaRepository.removeBookmark(work.id)
            pendingRemove.value = null
        }
    }
}
