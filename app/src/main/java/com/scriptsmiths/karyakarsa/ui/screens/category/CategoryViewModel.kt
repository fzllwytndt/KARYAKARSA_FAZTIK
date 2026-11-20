package com.scriptsmiths.karyakarsa.ui.screens.category

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.scriptsmiths.karyakarsa.data.local.GenreCount
import com.scriptsmiths.karyakarsa.data.local.WorkEntity
import com.scriptsmiths.karyakarsa.data.model.Genre
import com.scriptsmiths.karyakarsa.data.repository.KaryaRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

/** ViewModel halaman Kategori: daftar seluruh genre beserta jumlah karyanya. */
class CategoryViewModel(
    karyaRepository: KaryaRepository
) : ViewModel() {

    val genreCounts: StateFlow<List<GenreCount>> = karyaRepository.genreCounts()
        .map { daftar ->
            // Pastikan seluruh genre tampil, termasuk yang belum memiliki karya.
            Genre.entries.map { genre ->
                GenreCount(
                    genre = genre,
                    total = daftar.firstOrNull { it.genre == genre }?.total ?: 0
                )
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )
}

/** ViewModel halaman daftar karya pada satu genre. */
class GenreViewModel(
    val genre: Genre,
    karyaRepository: KaryaRepository
) : ViewModel() {

    val works: StateFlow<List<WorkEntity>> = karyaRepository.byGenre(genre)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )
}
