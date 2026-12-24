package com.scriptsmiths.karyakarsa.di

import android.content.Context
import com.scriptsmiths.karyakarsa.BuildConfig
import com.scriptsmiths.karyakarsa.data.local.AppDatabase
import com.scriptsmiths.karyakarsa.data.remote.ApiClient
import com.scriptsmiths.karyakarsa.data.prefs.UserPreferencesRepository
import com.scriptsmiths.karyakarsa.data.repository.AuthRepository
import com.scriptsmiths.karyakarsa.data.repository.KakoinRepository
import com.scriptsmiths.karyakarsa.data.repository.KaryaRepository
import com.scriptsmiths.karyakarsa.data.repository.SinkronRepository
import com.scriptsmiths.karyakarsa.data.repository.SosialRepository
import com.scriptsmiths.karyakarsa.data.seed.SeedCatalog

/**
 * Wadah dependensi sederhana (injeksi manual).
 *
 * Proyek MVP ini sengaja tidak memakai Hilt/Dagger agar alur dependensinya terlihat jelas
 * dan risiko kegagalan build berkurang. Semua objek berumur panjang dibuat sekali di sini.
 */
class AppContainer(private val context: Context) {

    private val database: AppDatabase by lazy { AppDatabase.getInstance(context) }

    val userPreferences: UserPreferencesRepository by lazy { UserPreferencesRepository(context) }

    /** Klien API backend MySQL; token sesi dibaca dari DataStore pada tiap permintaan. */
    val apiClient: ApiClient by lazy {
        ApiClient(BuildConfig.API_BASE_URL) { userPreferences.token() }
    }

    val authRepository: AuthRepository by lazy {
        AuthRepository(database.userDao(), userPreferences, apiClient)
    }

    val karyaRepository: KaryaRepository by lazy {
        KaryaRepository(database.workDao(), database.libraryDao(), database.kakoinDao(), apiClient)
    }

    val kakoinRepository: KakoinRepository by lazy {
        KakoinRepository(database.kakoinDao(), userPreferences)
    }

    /** Ulasan dan komentar: datanya di server, tidak disimpan di Room. */
    val sosialRepository: SosialRepository by lazy {
        SosialRepository(apiClient, database.workDao())
    }

    /** Sinkronisasi koleksi, progres, saldo, dan riwayat Kakoin per akun ke server. */
    val sinkronRepository: SinkronRepository by lazy {
        SinkronRepository(database, apiClient, userPreferences, authRepository, karyaRepository)
    }

    /**
     * Mengisi basis data dengan katalog awal bila masih kosong.
     *
     * Dipanggil sekali saat aplikasi dibuat. Aman dipanggil berulang karena setiap bagian
     * diperiksa lebih dahulu (akun, katalog, riwayat transaksi, dan saldo awal).
     */
    suspend fun seedIfNeeded(now: Long) {
        // Akun tidak lagi diisi di sini: sumber kebenarannya database MySQL di server.
        // Tabel users di Room hanya salinan (cache) yang diisi saat masuk / membuka halaman admin,
        // dipakai untuk menghitung karya per pemilik tanpa memanggil server berulang kali.

        // Katalog karya juga tidak diisi di sini: sumbernya database MySQL di server, disalin ke
        // Room lewat KaryaRepository.syncCatalog() setelah masuk.
        val kakoinDao = database.kakoinDao()
        if (kakoinDao.countTransactions() == 0) {
            kakoinDao.insertTransactions(SeedCatalog.dummyTransactions(now))
        }

        // Saldo awal hanya diberikan satu kali, pada pemasangan pertama.
        if (userPreferences.rawBalance() == UserPreferencesRepository.UNINITIALIZED_BALANCE) {
            userPreferences.setBalance(SeedCatalog.SALDO_AWAL)
            userPreferences.markOnboarded()
        }
    }
}
