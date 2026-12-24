package com.scriptsmiths.karyakarsa.ui.screens.admin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.scriptsmiths.karyakarsa.data.local.WorkWithChapterCount
import com.scriptsmiths.karyakarsa.data.repository.KaryaRepository
import com.scriptsmiths.karyakarsa.data.repository.KaryaResult
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class AdminWorksUiState(
    val works: List<WorkWithChapterCount> = emptyList(),
    val memuat: Boolean = true
) {
    val totalUnggahan: Int get() = works.count { it.ownerId != null }
}

/**
 * ViewModel halaman kelola karya milik admin.
 *
 * Penghapusan dikirim dengan penanda admin sehingga berlaku untuk karya mana pun, termasuk
 * karya unggahan pengguna lain — inilah pembeda hak aksesnya dengan halaman "Karya Saya".
 */
class AdminWorksViewModel(
    private val karyaRepository: KaryaRepository
) : ViewModel() {

    init {
        viewModelScope.launch { karyaRepository.syncCatalog() }
    }

    private val _kueri = MutableStateFlow("")
    val kueri: StateFlow<String> = _kueri.asStateFlow()

    private val events = MutableSharedFlow<String>(replay = 0, extraBufferCapacity = 3)
    val messages: SharedFlow<String> = events.asSharedFlow()

    @OptIn(ExperimentalCoroutinesApi::class)
    val uiState: StateFlow<AdminWorksUiState> = _kueri
        .flatMapLatest { kata ->
            karyaRepository.allWorks(kata).map { daftar ->
                AdminWorksUiState(works = daftar, memuat = false)
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = AdminWorksUiState()
        )

    fun ubahKueri(nilai: String) {
        _kueri.value = nilai
    }

    fun hapusKarya(workId: String) {
        viewModelScope.launch {
            val hasil = karyaRepository.deleteWork(
                workId = workId,
                requesterId = null,
                isAdmin = true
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
