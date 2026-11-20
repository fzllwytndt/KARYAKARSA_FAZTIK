package com.scriptsmiths.karyakarsa.ui

import android.content.Context
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.scriptsmiths.karyakarsa.KaryaKarsaApp
import com.scriptsmiths.karyakarsa.data.model.Genre
import com.scriptsmiths.karyakarsa.di.AppContainer
import com.scriptsmiths.karyakarsa.ui.screens.category.CategoryViewModel
import com.scriptsmiths.karyakarsa.ui.screens.category.GenreViewModel
import com.scriptsmiths.karyakarsa.ui.screens.detail.DetailViewModel
import com.scriptsmiths.karyakarsa.ui.screens.home.HomeViewModel
import com.scriptsmiths.karyakarsa.ui.screens.kakoin.KakoinViewModel
import com.scriptsmiths.karyakarsa.ui.screens.library.LibraryViewModel
import com.scriptsmiths.karyakarsa.ui.screens.profile.ProfileViewModel
import com.scriptsmiths.karyakarsa.ui.screens.reader.ReaderViewModel
import com.scriptsmiths.karyakarsa.ui.screens.search.SearchViewModel

/**
 * Kumpulan factory ViewModel.
 *
 * Karena proyek ini memakai injeksi manual (tanpa Hilt), setiap ViewModel dibuat di sini
 * dengan dependensi yang diambil dari [AppContainer].
 */
object AppViewModelProvider {

    fun container(context: Context): AppContainer =
        (context.applicationContext as KaryaKarsaApp).container

    fun homeFactory(container: AppContainer): ViewModelProvider.Factory = viewModelFactory {
        initializer { HomeViewModel(container.karyaRepository, container.userPreferences) }
    }

    fun searchFactory(container: AppContainer): ViewModelProvider.Factory = viewModelFactory {
        initializer { SearchViewModel(container.karyaRepository) }
    }

    fun libraryFactory(container: AppContainer): ViewModelProvider.Factory = viewModelFactory {
        initializer { LibraryViewModel(container.karyaRepository) }
    }

    fun kakoinFactory(container: AppContainer): ViewModelProvider.Factory = viewModelFactory {
        initializer { KakoinViewModel(container.kakoinRepository) }
    }

    fun profileFactory(container: AppContainer): ViewModelProvider.Factory = viewModelFactory {
        initializer {
            ProfileViewModel(
                container.karyaRepository,
                container.kakoinRepository,
                container.userPreferences
            )
        }
    }

    fun categoryFactory(container: AppContainer): ViewModelProvider.Factory = viewModelFactory {
        initializer { CategoryViewModel(container.karyaRepository) }
    }

    fun genreFactory(container: AppContainer, genre: Genre): ViewModelProvider.Factory =
        viewModelFactory {
            initializer { GenreViewModel(genre, container.karyaRepository) }
        }

    fun detailFactory(container: AppContainer, workId: String): ViewModelProvider.Factory =
        viewModelFactory {
            initializer {
                DetailViewModel(workId, container.karyaRepository, container.kakoinRepository)
            }
        }

    fun readerFactory(
        container: AppContainer,
        workId: String,
        chapterIndex: Int
    ): ViewModelProvider.Factory = viewModelFactory {
        initializer {
            ReaderViewModel(
                workId = workId,
                initialChapter = chapterIndex,
                karyaRepository = container.karyaRepository,
                kakoinRepository = container.kakoinRepository,
                userPreferences = container.userPreferences
            )
        }
    }
}
