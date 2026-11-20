package com.scriptsmiths.karyakarsa.ui.screens.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.scriptsmiths.karyakarsa.data.local.WorkEntity
import com.scriptsmiths.karyakarsa.data.model.Genre
import com.scriptsmiths.karyakarsa.data.model.WorkType
import com.scriptsmiths.karyakarsa.data.repository.KaryaRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

/** Kombinasi filter yang sedang aktif pada halaman pencarian. */
private data class FilterPencarian(
    val query: String,
    val type: WorkType?,
    val genre: Genre?
)

data class SearchUiState(
    val query: String = "",
    val selectedType: WorkType? = null,
    val selectedGenre: Genre? = null,
    val results: List<WorkEntity> = emptyList(),
    /** True selama hasil kueri pertama belum tiba dari Room. */
    val isLoading: Boolean = true
) {
    /** True bila pengguna sudah mengetik atau memilih filter, tetapi tidak ada hasil. */
    val isEmptyResult: Boolean get() = results.isEmpty()

    val hasActiveFilter: Boolean
        get() = query.isNotBlank() || selectedType != null || selectedGenre != null
}

/**
 * ViewModel pencarian lintas genre.
 *
 * Setiap perubahan kata kunci, kategori, atau genre memicu kueri baru ke Room melalui
 * [flatMapLatest] — kueri sebelumnya dibatalkan sehingga hasil selalu sesuai filter terakhir.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class SearchViewModel(
    private val karyaRepository: KaryaRepository
) : ViewModel() {

    private val query = MutableStateFlow("")
    private val selectedType = MutableStateFlow<WorkType?>(null)
    private val selectedGenre = MutableStateFlow<Genre?>(null)

    val currentQuery: StateFlow<String> = query.asStateFlow()

    private val filter = combine(query, selectedType, selectedGenre) { q, type, genre ->
        FilterPencarian(q, type, genre)
    }

    val uiState: StateFlow<SearchUiState> = filter
        .flatMapLatest { aktif ->
            karyaRepository.search(aktif.query, aktif.type, aktif.genre).map { hasil ->
                SearchUiState(
                    query = aktif.query,
                    selectedType = aktif.type,
                    selectedGenre = aktif.genre,
                    results = hasil,
                    isLoading = false
                )
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = SearchUiState()
        )

    fun onQueryChange(value: String) {
        query.value = value
    }

    fun onClearQuery() {
        query.value = ""
    }

    /** Memilih kategori; memilih yang sama dua kali akan melepas filter. */
    fun onTypeSelected(type: WorkType?) {
        selectedType.value = if (selectedType.value == type) null else type
    }

    /** Memilih genre; memilih yang sama dua kali akan melepas filter. */
    fun onGenreSelected(genre: Genre?) {
        selectedGenre.value = if (selectedGenre.value == genre) null else genre
    }

    fun onResetFilter() {
        query.value = ""
        selectedType.value = null
        selectedGenre.value = null
    }

    /** Dipakai ketika pengguna masuk ke pencarian dari pintasan genre di beranda. */
    fun applyGenre(genre: Genre) {
        selectedGenre.value = genre
    }
}
