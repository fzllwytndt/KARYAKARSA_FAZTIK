package com.scriptsmiths.karyakarsa.ui

import android.content.Context
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.scriptsmiths.karyakarsa.KaryaKarsaApp
import com.scriptsmiths.karyakarsa.data.model.Genre
import com.scriptsmiths.karyakarsa.di.AppContainer
import com.scriptsmiths.karyakarsa.ui.screens.admin.AdminDashboardViewModel
import com.scriptsmiths.karyakarsa.ui.screens.admin.AdminUsersViewModel
import com.scriptsmiths.karyakarsa.ui.screens.admin.AdminWorksViewModel
import com.scriptsmiths.karyakarsa.ui.screens.auth.LoginViewModel
import com.scriptsmiths.karyakarsa.ui.screens.category.CategoryViewModel
import com.scriptsmiths.karyakarsa.ui.screens.category.GenreViewModel
import com.scriptsmiths.karyakarsa.ui.screens.detail.DetailViewModel
import com.scriptsmiths.karyakarsa.ui.screens.home.HomeViewModel
import com.scriptsmiths.karyakarsa.ui.screens.kakoin.KakoinViewModel
import com.scriptsmiths.karyakarsa.ui.screens.library.LibraryViewModel
import com.scriptsmiths.karyakarsa.ui.screens.mywork.ChapterEditorViewModel
import com.scriptsmiths.karyakarsa.ui.screens.mywork.ChapterListViewModel
import com.scriptsmiths.karyakarsa.ui.screens.mywork.MyWorksViewModel
import com.scriptsmiths.karyakarsa.ui.screens.mywork.WorkEditorViewModel
import com.scriptsmiths.karyakarsa.ui.screens.profile.ProfileViewModel
import com.scriptsmiths.karyakarsa.ui.screens.reader.ReaderViewModel
import com.scriptsmiths.karyakarsa.ui.screens.search.SearchViewModel
import com.scriptsmiths.karyakarsa.ui.session.SessionViewModel

/**
 * Kumpulan factory ViewModel.
 *
 * Karena proyek ini memakai injeksi manual (tanpa Hilt), setiap ViewModel dibuat di sini
 * dengan dependensi yang diambil dari [AppContainer].
 */
object AppViewModelProvider {

    fun container(context: Context): AppContainer =
        (context.applicationContext as KaryaKarsaApp).container

    fun sessionFactory(container: AppContainer): ViewModelProvider.Factory = viewModelFactory {
        initializer { SessionViewModel(container.authRepository) }
    }

    fun loginFactory(container: AppContainer): ViewModelProvider.Factory = viewModelFactory {
        initializer { LoginViewModel(container.authRepository) }
    }

    fun lupaSandiFactory(container: AppContainer): ViewModelProvider.Factory = viewModelFactory {
        initializer { com.scriptsmiths.karyakarsa.ui.screens.auth.LupaSandiViewModel(container.authRepository) }
    }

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
                container.userPreferences,
                container.authRepository,
                container.sinkronRepository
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

    fun ulasanFactory(container: AppContainer, workId: String): ViewModelProvider.Factory =
        viewModelFactory {
            initializer {
                com.scriptsmiths.karyakarsa.ui.screens.detail.UlasanViewModel(
                    workId = workId,
                    sosialRepository = container.sosialRepository,
                    karyaRepository = container.karyaRepository,
                    authRepository = container.authRepository
                )
            }
        }

    fun komentarFactory(
        container: AppContainer,
        workId: String,
        chapterIndex: Int
    ): ViewModelProvider.Factory = viewModelFactory {
        initializer {
            com.scriptsmiths.karyakarsa.ui.screens.reader.KomentarViewModel(
                workId = workId,
                chapterIndex = chapterIndex,
                sosialRepository = container.sosialRepository,
                karyaRepository = container.karyaRepository,
                authRepository = container.authRepository
            )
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

    // ----- Halaman pengelolaan karya -----

    fun myWorksFactory(container: AppContainer, ownerId: String): ViewModelProvider.Factory =
        viewModelFactory {
            initializer { MyWorksViewModel(ownerId, container.karyaRepository) }
        }

    fun workEditorFactory(
        container: AppContainer,
        workId: String?,
        isAdmin: Boolean,
        requesterId: String?,
        defaultAuthor: String
    ): ViewModelProvider.Factory = viewModelFactory {
        initializer {
            WorkEditorViewModel(
                workId = workId,
                isAdmin = isAdmin,
                requesterId = requesterId,
                defaultAuthor = defaultAuthor,
                karyaRepository = container.karyaRepository
            )
        }
    }

    fun chapterListFactory(
        container: AppContainer,
        workId: String,
        isAdmin: Boolean,
        requesterId: String?
    ): ViewModelProvider.Factory = viewModelFactory {
        initializer {
            ChapterListViewModel(
                workId = workId,
                isAdmin = isAdmin,
                requesterId = requesterId,
                karyaRepository = container.karyaRepository
            )
        }
    }

    fun chapterEditorFactory(
        container: AppContainer,
        workId: String,
        chapterIndex: Int,
        isAdmin: Boolean,
        requesterId: String?
    ): ViewModelProvider.Factory = viewModelFactory {
        initializer {
            ChapterEditorViewModel(
                workId = workId,
                chapterIndex = chapterIndex,
                isAdmin = isAdmin,
                requesterId = requesterId,
                karyaRepository = container.karyaRepository
            )
        }
    }

    // ----- Halaman admin -----

    fun adminDashboardFactory(container: AppContainer): ViewModelProvider.Factory =
        viewModelFactory {
            initializer {
                AdminDashboardViewModel(container.karyaRepository, container.authRepository)
            }
        }

    fun adminWorksFactory(container: AppContainer): ViewModelProvider.Factory = viewModelFactory {
        initializer { AdminWorksViewModel(container.karyaRepository) }
    }

    fun adminUsersFactory(
        container: AppContainer,
        currentUserId: String?
    ): ViewModelProvider.Factory = viewModelFactory {
        initializer { AdminUsersViewModel(container.authRepository, currentUserId) }
    }
}
