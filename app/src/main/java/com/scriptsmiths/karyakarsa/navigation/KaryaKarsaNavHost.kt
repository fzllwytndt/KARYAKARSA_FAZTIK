package com.scriptsmiths.karyakarsa.navigation

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import com.scriptsmiths.karyakarsa.ui.components.Gerak
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.scriptsmiths.karyakarsa.data.model.Genre
import com.scriptsmiths.karyakarsa.ui.AppViewModelProvider
import com.scriptsmiths.karyakarsa.ui.screens.admin.AdminDashboardScreen
import com.scriptsmiths.karyakarsa.ui.screens.admin.AdminUsersScreen
import com.scriptsmiths.karyakarsa.ui.screens.admin.AdminWorksScreen
import com.scriptsmiths.karyakarsa.ui.screens.auth.LoginScreen
import com.scriptsmiths.karyakarsa.ui.screens.auth.LupaSandiScreen
import com.scriptsmiths.karyakarsa.ui.screens.category.CategoryScreen
import com.scriptsmiths.karyakarsa.ui.screens.category.GenreScreen
import com.scriptsmiths.karyakarsa.ui.screens.detail.DetailScreen
import com.scriptsmiths.karyakarsa.ui.screens.home.HomeScreen
import com.scriptsmiths.karyakarsa.ui.screens.kakoin.KakoinScreen
import com.scriptsmiths.karyakarsa.ui.screens.library.LibraryScreen
import com.scriptsmiths.karyakarsa.ui.screens.mywork.ChapterEditorScreen
import com.scriptsmiths.karyakarsa.ui.screens.mywork.ChapterListScreen
import com.scriptsmiths.karyakarsa.ui.screens.mywork.MyWorksScreen
import com.scriptsmiths.karyakarsa.ui.screens.mywork.WorkEditorScreen
import com.scriptsmiths.karyakarsa.ui.screens.profile.ProfileScreen
import com.scriptsmiths.karyakarsa.ui.screens.reader.ReaderScreen
import com.scriptsmiths.karyakarsa.ui.screens.search.SearchScreen
import com.scriptsmiths.karyakarsa.ui.screens.splash.SplashScreen
import com.scriptsmiths.karyakarsa.ui.session.SessionViewModel

/**
 * Susunan navigasi aplikasi.
 *
 * Satu NavHost melayani dua peran. Pembedanya ada pada sesi: deretan navigasi bawah pembaca
 * hanya tampil untuk peran Pengguna, deretan navigasi admin hanya untuk peran Admin, dan
 * sebuah penjaga sesi mengembalikan aplikasi ke halaman masuk begitu sesi berakhir —
 * baik karena pengguna menekan keluar maupun karena akunnya dihapus admin.
 */
@Composable
fun KaryaKarsaNavHost(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController()
) {
    val context = LocalContext.current
    val container = AppViewModelProvider.container(context)
    val sessionViewModel: SessionViewModel =
        viewModel(factory = AppViewModelProvider.sessionFactory(container))
    val sesi by sessionViewModel.uiState.collectAsStateWithLifecycle()

    val backStackEntry by navController.currentBackStackEntryAsState()
    val ruteSekarang = backStackEntry?.destination?.route
    val tampilkanNavPembaca = !sesi.isAdmin &&
        ItemNavigasiBawah.entries.any { it.rute == ruteSekarang }
    val tampilkanNavAdmin = sesi.isAdmin &&
        ItemNavigasiAdmin.entries.any { it.rute == ruteSekarang }

    PenjagaSesi(
        navController = navController,
        memuat = sesi.memuat,
        userId = sesi.userId,
        isAdmin = sesi.isAdmin,
        ruteSekarang = ruteSekarang
    )

    Scaffold(
        modifier = modifier,
        bottomBar = {
            // Bilah bawah naik dan memudar saat muncul, turun saat disembunyikan.
            AnimatedVisibility(
                visible = tampilkanNavPembaca || tampilkanNavAdmin,
                enter = slideInVertically(tween(Gerak.DURASI_SEDANG, easing = FastOutSlowInEasing)) { it } +
                    fadeIn(tween(Gerak.DURASI_SEDANG)),
                exit = slideOutVertically(tween(Gerak.DURASI_SEDANG, easing = FastOutSlowInEasing)) { it } +
                    fadeOut(tween(Gerak.DURASI_CEPAT))
            ) {
                if (sesi.isAdmin) {
                    NavigasiBawahAdmin(navController, ruteSekarang)
                } else {
                    NavigasiBawahPembaca(navController, ruteSekarang)
                }
            }
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = Rute.SPLASH,
            modifier = Modifier.padding(padding),
            enterTransition = { transisiMasuk(initialState.destination.route, targetState.destination.route) },
            exitTransition = { transisiKeluar(initialState.destination.route, targetState.destination.route) },
            popEnterTransition = { transisiKembaliMasuk(initialState.destination.route, targetState.destination.route) },
            popExitTransition = { transisiKembaliKeluar(initialState.destination.route, targetState.destination.route) }
        ) {
            composable(Rute.SPLASH) {
                SplashScreen(
                    siapLanjut = !sesi.memuat,
                    onFinished = {
                        navController.navigate(sesi.ruteAwal) {
                            popUpTo(Rute.SPLASH) { inclusive = true }
                            launchSingleTop = true
                        }
                    }
                )
            }

            composable(Rute.MASUK) {
                LoginScreen(
                    onMasukSebagaiUser = {
                        navController.navigate(Rute.BERANDA) {
                            popUpTo(Rute.MASUK) { inclusive = true }
                            launchSingleTop = true
                        }
                    },
                    onMasukSebagaiAdmin = {
                        navController.navigate(Rute.ADMIN_DASBOR) {
                            popUpTo(Rute.MASUK) { inclusive = true }
                            launchSingleTop = true
                        }
                    },
                    onLupaSandi = { navController.navigate(Rute.LUPA_SANDI) }
                )
            }

            composable(Rute.LUPA_SANDI) {
                LupaSandiScreen(onBack = { navController.popBackStack() })
            }

            composable(Rute.BERANDA) {
                HomeScreen(
                    onWorkClick = { id -> navController.navigate(Rute.detail(id)) },
                    onGenreClick = { genre -> navController.navigate(Rute.genre(genre.name)) },
                    onSeeAllCategories = { navController.navigate(Rute.KATEGORI) },
                    onKakoinClick = { navController.navigate(Rute.KAKOIN) },
                    onKaryaSayaClick = { navController.navigate(Rute.KARYA_SAYA) },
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
                    },
                    onKaryaSaya = { navController.navigate(Rute.KARYA_SAYA) }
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

            // ----- Pengelolaan karya oleh pengguna -----

            composable(Rute.KARYA_SAYA) {
                MyWorksScreen(
                    ownerId = sesi.userId.orEmpty(),
                    onBack = { navController.popBackStack() },
                    onUnggahBaru = { navController.navigate(Rute.editorKarya()) },
                    onLihatKarya = { id -> navController.navigate(Rute.detail(id)) },
                    onUbahKarya = { id -> navController.navigate(Rute.editorKarya(id)) },
                    onKelolaBab = { id -> navController.navigate(Rute.kelolaBab(id)) }
                )
            }

            composable(
                route = Rute.EDITOR_KARYA,
                arguments = listOf(
                    navArgument(Rute.ARG_ID_KARYA) {
                        type = NavType.StringType
                        defaultValue = ""
                    }
                )
            ) { entry ->
                val idKarya = entry.arguments?.getString(Rute.ARG_ID_KARYA).orEmpty()
                WorkEditorScreen(
                    workId = idKarya.ifEmpty { null },
                    isAdmin = sesi.isAdmin,
                    requesterId = sesi.userId,
                    defaultAuthor = sesi.user?.displayName.orEmpty(),
                    onBack = { navController.popBackStack() },
                    onSelesai = { workId, lanjutKeBab ->
                        if (lanjutKeBab) {
                            // Karya baru belum punya bab, jadi langsung diarahkan ke pengisian bab.
                            navController.navigate(Rute.kelolaBab(workId)) {
                                popUpTo(Rute.EDITOR_KARYA) { inclusive = true }
                            }
                        } else {
                            navController.popBackStack()
                        }
                    },
                    onKelolaBab = { workId -> navController.navigate(Rute.kelolaBab(workId)) }
                )
            }

            composable(
                route = Rute.KELOLA_BAB,
                arguments = listOf(navArgument(Rute.ARG_ID_KARYA) { type = NavType.StringType })
            ) { entry ->
                val idKarya = entry.arguments?.getString(Rute.ARG_ID_KARYA).orEmpty()
                ChapterListScreen(
                    workId = idKarya,
                    isAdmin = sesi.isAdmin,
                    requesterId = sesi.userId,
                    onBack = { navController.popBackStack() },
                    onTambahBab = { navController.navigate(Rute.editorBab(idKarya)) },
                    onUbahBab = { nomor -> navController.navigate(Rute.editorBab(idKarya, nomor)) }
                )
            }

            composable(
                route = Rute.EDITOR_BAB,
                arguments = listOf(
                    navArgument(Rute.ARG_ID_KARYA) { type = NavType.StringType },
                    navArgument(Rute.ARG_NOMOR_BAB) {
                        type = NavType.IntType
                        defaultValue = Rute.BAB_BARU
                    }
                )
            ) { entry ->
                val idKarya = entry.arguments?.getString(Rute.ARG_ID_KARYA).orEmpty()
                val nomorBab = entry.arguments?.getInt(Rute.ARG_NOMOR_BAB) ?: Rute.BAB_BARU
                ChapterEditorScreen(
                    workId = idKarya,
                    chapterIndex = nomorBab,
                    isAdmin = sesi.isAdmin,
                    requesterId = sesi.userId,
                    onBack = { navController.popBackStack() },
                    onSelesai = { navController.popBackStack() }
                )
            }

            // ----- Halaman admin -----

            composable(Rute.ADMIN_DASBOR) {
                AdminDashboardScreen(
                    adminName = sesi.user?.displayName.orEmpty(),
                    onKelolaKarya = { navController.navigate(Rute.ADMIN_KARYA) },
                    onKelolaPengguna = { navController.navigate(Rute.ADMIN_PENGGUNA) },
                    onLogout = sessionViewModel::logout
                )
            }

            composable(Rute.ADMIN_KARYA) {
                AdminWorksScreen(
                    onTambahKarya = { navController.navigate(Rute.editorKarya()) },
                    onLihatKarya = { id -> navController.navigate(Rute.detail(id)) },
                    onUbahKarya = { id -> navController.navigate(Rute.editorKarya(id)) },
                    onKelolaBab = { id -> navController.navigate(Rute.kelolaBab(id)) }
                )
            }

            composable(Rute.ADMIN_PENGGUNA) {
                AdminUsersScreen(currentUserId = sesi.userId)
            }
        }
    }
}

/**
 * Penjaga sesi.
 *
 * Memastikan halaman yang sedang terbuka selalu cocok dengan sesi: tanpa sesi aplikasi
 * kembali ke halaman masuk, dan peran yang berubah di tengah pemakaian dipindahkan ke
 * halaman awal peran barunya.
 */
@Composable
private fun PenjagaSesi(
    navController: NavHostController,
    memuat: Boolean,
    userId: String?,
    isAdmin: Boolean,
    ruteSekarang: String?
) {
    LaunchedEffect(memuat, userId, isAdmin, ruteSekarang) {
        if (memuat || ruteSekarang == null) return@LaunchedEffect
        if (ruteSekarang == Rute.SPLASH) return@LaunchedEffect

        // Halaman lupa sandi dibuka tanpa sesi, jadi diperlakukan sebagai bagian dari halaman masuk.
        val diHalamanMasuk = ruteSekarang == Rute.MASUK || ruteSekarang == Rute.LUPA_SANDI
        val diHalamanAdmin = ruteSekarang.startsWith("admin-")
        val diTabPembaca = ItemNavigasiBawah.entries.any { it.rute == ruteSekarang }

        val tujuan = when {
            userId == null && !diHalamanMasuk -> Rute.MASUK
            userId != null && diHalamanMasuk -> if (isAdmin) Rute.ADMIN_DASBOR else Rute.BERANDA
            userId != null && !isAdmin && diHalamanAdmin -> Rute.BERANDA
            userId != null && isAdmin && diTabPembaca -> Rute.ADMIN_DASBOR
            else -> null
        } ?: return@LaunchedEffect

        navController.navigate(tujuan) {
            popUpTo(navController.graph.id) { inclusive = true }
            launchSingleTop = true
        }
    }
}

@Composable
private fun NavigasiBawahPembaca(navController: NavHostController, ruteSekarang: String?) {
    NavigationBar {
        ItemNavigasiBawah.entries.forEach { item ->
            val terpilih = item.rute == ruteSekarang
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
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.primary,
                    selectedTextColor = MaterialTheme.colorScheme.primary,
                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                ),
                modifier = Modifier.semantics {
                    contentDescription = "Tab ${item.label}"
                }
            )
        }
    }
}

@Composable
private fun NavigasiBawahAdmin(navController: NavHostController, ruteSekarang: String?) {
    NavigationBar {
        ItemNavigasiAdmin.entries.forEach { item ->
            val terpilih = item.rute == ruteSekarang
            NavigationBarItem(
                selected = terpilih,
                onClick = {
                    if (!terpilih) {
                        navController.navigate(item.rute) {
                            popUpTo(Rute.ADMIN_DASBOR) {
                                inclusive = item.rute == Rute.ADMIN_DASBOR
                            }
                            launchSingleTop = true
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
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.primary,
                    selectedTextColor = MaterialTheme.colorScheme.primary,
                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                ),
                modifier = Modifier.semantics {
                    contentDescription = "Tab admin ${item.label}"
                }
            )
        }
    }
}


// ----- Transisi antarhalaman -----
//
// Tiga gaya, supaya pengguna langsung "merasa" jenis perpindahannya:
//  1. Pindah tab (beranda/cari/koleksi/...): memudar silang dengan sedikit zoom — setara, tanpa arah.
//  2. Masuk/keluar aplikasi (splash, halaman masuk): memudar lembut.
//  3. Membuka halaman lebih dalam (detail, baca, editor): geser dari kanan; kembali menggeser balik.

private val kurva = FastOutSlowInEasing

private val rutePenanda = setOf(Rute.SPLASH, Rute.MASUK)

private fun adalahTab(rute: String?): Boolean =
    rute != null && (
        ItemNavigasiBawah.entries.any { it.rute == rute } ||
            ItemNavigasiAdmin.entries.any { it.rute == rute }
        )

private fun gayaTab(dari: String?, ke: String?) = adalahTab(dari) && adalahTab(ke)

private fun gayaMemudar(dari: String?, ke: String?) = dari in rutePenanda || ke in rutePenanda

private fun transisiMasuk(dari: String?, ke: String?): EnterTransition = when {
    gayaMemudar(dari, ke) -> fadeIn(tween(Gerak.DURASI_LAMBAT, easing = kurva))
    gayaTab(dari, ke) -> fadeIn(tween(Gerak.DURASI_SEDANG, delayMillis = 60, easing = kurva)) +
        scaleIn(tween(Gerak.DURASI_SEDANG, delayMillis = 60, easing = kurva), initialScale = 0.97f)
    else -> slideInHorizontally(tween(Gerak.DURASI_LAMBAT, easing = kurva)) { it / 4 } +
        fadeIn(tween(Gerak.DURASI_SEDANG, easing = kurva))
}

private fun transisiKeluar(dari: String?, ke: String?): ExitTransition = when {
    gayaMemudar(dari, ke) -> fadeOut(tween(Gerak.DURASI_SEDANG, easing = kurva))
    gayaTab(dari, ke) -> fadeOut(tween(Gerak.DURASI_CEPAT))
    else -> slideOutHorizontally(tween(Gerak.DURASI_LAMBAT, easing = kurva)) { -it / 6 } +
        fadeOut(tween(Gerak.DURASI_SEDANG, easing = kurva))
}

private fun transisiKembaliMasuk(dari: String?, ke: String?): EnterTransition = when {
    gayaMemudar(dari, ke) -> fadeIn(tween(Gerak.DURASI_LAMBAT, easing = kurva))
    gayaTab(dari, ke) -> fadeIn(tween(Gerak.DURASI_SEDANG, delayMillis = 60, easing = kurva))
    else -> slideInHorizontally(tween(Gerak.DURASI_LAMBAT, easing = kurva)) { -it / 6 } +
        fadeIn(tween(Gerak.DURASI_SEDANG, easing = kurva))
}

private fun transisiKembaliKeluar(dari: String?, ke: String?): ExitTransition = when {
    gayaMemudar(dari, ke) -> fadeOut(tween(Gerak.DURASI_SEDANG, easing = kurva))
    gayaTab(dari, ke) -> fadeOut(tween(Gerak.DURASI_CEPAT))
    else -> slideOutHorizontally(tween(Gerak.DURASI_LAMBAT, easing = kurva)) { it / 4 } +
        fadeOut(tween(Gerak.DURASI_SEDANG, easing = kurva))
}
