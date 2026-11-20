package com.scriptsmiths.karyakarsa.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.scriptsmiths.karyakarsa.data.model.Genre
import com.scriptsmiths.karyakarsa.ui.screens.category.CategoryScreen
import com.scriptsmiths.karyakarsa.ui.screens.category.GenreScreen
import com.scriptsmiths.karyakarsa.ui.screens.detail.DetailScreen
import com.scriptsmiths.karyakarsa.ui.screens.home.HomeScreen
import com.scriptsmiths.karyakarsa.ui.screens.kakoin.KakoinScreen
import com.scriptsmiths.karyakarsa.ui.screens.library.LibraryScreen
import com.scriptsmiths.karyakarsa.ui.screens.profile.ProfileScreen
import com.scriptsmiths.karyakarsa.ui.screens.reader.ReaderScreen
import com.scriptsmiths.karyakarsa.ui.screens.search.SearchScreen
import com.scriptsmiths.karyakarsa.ui.screens.splash.SplashScreen

/**
 * Susunan navigasi aplikasi.
 *
 * Navigasi bawah hanya ditampilkan pada lima halaman utama. Halaman kategori, genre,
 * detail, dan reader tampil penuh tanpa navigasi bawah agar fokus pada kontennya.
 */
@Composable
fun KaryaKarsaNavHost(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController()
) {
    val backStackEntry by navController.currentBackStackEntryAsState()
    val ruteSekarang = backStackEntry?.destination?.route
    val tampilkanNavigasiBawah = ItemNavigasiBawah.entries.any { it.rute == ruteSekarang }

    Scaffold(
        modifier = modifier,
        bottomBar = {
            if (tampilkanNavigasiBawah) {
                NavigationBar {
                    ItemNavigasiBawah.entries.forEach { item ->
                        val terpilih = backStackEntry?.destination?.hierarchy
                            ?.any { it.route == item.rute } == true
                        NavigationBarItem(
                            selected = terpilih,
                            onClick = {
                                if (!terpilih) {
                                    navController.navigate(item.rute) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            },
                            icon = {
                                Icon(
                                    imageVector = if (terpilih) item.ikonAktif else item.ikonNonaktif,
                                    contentDescription = item.label
                                )
                            },
                            label = { Text(item.label) },
                            modifier = Modifier.semantics {
                                contentDescription = "Tab ${item.label}"
                            }
                        )
                    }
                }
            }
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = Rute.SPLASH,
            modifier = Modifier.padding(padding)
        ) {
            composable(Rute.SPLASH) {
                SplashScreen(
                    onFinished = {
                        navController.navigate(Rute.BERANDA) {
                            popUpTo(Rute.SPLASH) { inclusive = true }
                        }
                    }
                )
            }

            composable(Rute.BERANDA) {
                HomeScreen(
                    onWorkClick = { id -> navController.navigate(Rute.detail(id)) },
                    onGenreClick = { genre -> navController.navigate(Rute.genre(genre.name)) },
                    onSeeAllCategories = { navController.navigate(Rute.KATEGORI) },
                    onKakoinClick = { navController.navigate(Rute.KAKOIN) },
                    onContinueReading = { id, bab ->
                        navController.navigate(Rute.reader(id, bab))
                    }
                )
            }

            composable(Rute.PENCARIAN) {
                SearchScreen(
                    onWorkClick = { id -> navController.navigate(Rute.detail(id)) }
                )
            }

            composable(Rute.KOLEKSI) {
                LibraryScreen(
                    onWorkClick = { id -> navController.navigate(Rute.detail(id)) },
                    onBrowse = {
                        navController.navigate(Rute.PENCARIAN) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                        }
                    }
                )
            }

            composable(Rute.KAKOIN) {
                KakoinScreen()
            }

            composable(Rute.PROFIL) {
                ProfileScreen(
                    onGoToKakoin = {
                        navController.navigate(Rute.KAKOIN) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                        }
                    }
                )
            }

            composable(Rute.KATEGORI) {
                CategoryScreen(
                    onBack = { navController.popBackStack() },
                    onGenreClick = { genre -> navController.navigate(Rute.genre(genre.name)) }
                )
            }

            composable(
                route = Rute.GENRE,
                arguments = listOf(navArgument(Rute.ARG_GENRE) { type = NavType.StringType })
            ) { entry ->
                val namaGenre = entry.arguments?.getString(Rute.ARG_GENRE)
                val genre = Genre.fromName(namaGenre) ?: Genre.ROMANCE
                GenreScreen(
                    genre = genre,
                    onBack = { navController.popBackStack() },
                    onWorkClick = { id -> navController.navigate(Rute.detail(id)) }
                )
            }

            composable(
                route = Rute.DETAIL,
                arguments = listOf(navArgument(Rute.ARG_ID_KARYA) { type = NavType.StringType })
            ) { entry ->
                val idKarya = entry.arguments?.getString(Rute.ARG_ID_KARYA).orEmpty()
                DetailScreen(
                    workId = idKarya,
                    onBack = { navController.popBackStack() },
                    onOpenReader = { id, bab -> navController.navigate(Rute.reader(id, bab)) },
                    onGoToKakoin = { navController.navigate(Rute.KAKOIN) }
                )
            }

            composable(
                route = Rute.READER,
                arguments = listOf(
                    navArgument(Rute.ARG_ID_KARYA) { type = NavType.StringType },
                    navArgument(Rute.ARG_NOMOR_BAB) { type = NavType.IntType }
                )
            ) { entry ->
                val idKarya = entry.arguments?.getString(Rute.ARG_ID_KARYA).orEmpty()
                val nomorBab = entry.arguments?.getInt(Rute.ARG_NOMOR_BAB) ?: 1
                ReaderScreen(
                    workId = idKarya,
                    chapterIndex = nomorBab,
                    onBack = { navController.popBackStack() },
                    onGoToKakoin = { navController.navigate(Rute.KAKOIN) }
                )
            }
        }
    }
}
