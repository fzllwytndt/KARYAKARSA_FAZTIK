package com.scriptsmiths.karyakarsa.ui.screens.home

import kotlinx.coroutines.launch
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.scriptsmiths.karyakarsa.data.local.GenreCount
import com.scriptsmiths.karyakarsa.data.local.WorkEntity
import com.scriptsmiths.karyakarsa.data.local.WorkWithProgress
import com.scriptsmiths.karyakarsa.data.prefs.UserPreferencesRepository
import com.scriptsmiths.karyakarsa.data.repository.KaryaRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

/** Seluruh data yang dibutuhkan halaman Beranda. */
data class HomeUiState(
    val displayName: String = "",
    val kakoinBalance: Int = 0,
    val featured: List<WorkEntity> = emptyList(),
    val popular: List<WorkEntity> = emptyList(),
    val newestNovels: List<WorkEntity> = emptyList(),
    val newestComics: List<WorkEntity> = emptyList(),
    val continueReading: List<WorkWithProgress> = emptyList(),
    val genreCounts: List<GenreCount> = emptyList()
) {
    val isLoading: Boolean get() = popular.isEmpty() && featured.isEmpty()
}

/** Bagian katalog beranda, dikumpulkan lebih dulu agar jumlah aliran yang digabung tetap kecil. */
private data class KatalogBeranda(
    val featured: List<WorkEntity>,
    val popular: List<WorkEntity>,
    val novels: List<WorkEntity>,
    val comics: List<WorkEntity>
)

class HomeViewModel(
    karyaRepository: KaryaRepository,
    userPreferences: UserPreferencesRepository
) : ViewModel() {

    init {
        // Ambil katalog terbaru dari server; tampilan langsung memakai cache lalu ikut diperbarui.
        viewModelScope.launch { karyaRepository.syncCatalog() }
    }

    private val katalog = combine(
        karyaRepository.featured(),
        karyaRepository.popular(),
        karyaRepository.newestNovels(),
        karyaRepository.newestComics()
    ) { featured, popular, novels, comics ->
        KatalogBeranda(featured, popular, novels, comics)
    }

    val uiState: StateFlow<HomeUiState> = combine(
        katalog,
        karyaRepository.continueReading(),
        karyaRepository.genreCounts(),
        userPreferences.preferences
    ) { katalog, lanjutBaca, genre, prefs ->
        HomeUiState(
            displayName = prefs.displayName,
            kakoinBalance = prefs.kakoinBalance.coerceAtLeast(0),
            featured = katalog.featured,
            popular = katalog.popular,
            newestNovels = katalog.novels,
            newestComics = katalog.comics,
            continueReading = lanjutBaca,
            genreCounts = genre
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = HomeUiState()
    )
}
