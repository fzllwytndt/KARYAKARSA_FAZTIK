package com.scriptsmiths.karyakarsa.di

import android.content.Context
import com.scriptsmiths.karyakarsa.data.local.AppDatabase
import com.scriptsmiths.karyakarsa.data.prefs.UserPreferencesRepository
import com.scriptsmiths.karyakarsa.data.repository.KakoinRepository
import com.scriptsmiths.karyakarsa.data.repository.KaryaRepository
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

    val karyaRepository: KaryaRepository by lazy {
        KaryaRepository(database.workDao(), database.libraryDao())
    }

    val kakoinRepository: KakoinRepository by lazy {
        KakoinRepository(database.kakoinDao(), userPreferences)
    }

    /**
     * Mengisi basis data dengan katalog awal bila masih kosong.
     *
     * Dipanggil sekali saat aplikasi dibuat. Aman dipanggil berulang karena setiap bagian
     * diperiksa lebih dahulu (katalog, riwayat transaksi, dan saldo awal).
     */
    suspend fun seedIfNeeded(now: Long) {
        val workDao = database.workDao()
        if (workDao.countWorks() == 0) {
            workDao.insertWorks(SeedCatalog.works)
            workDao.insertChapters(SeedCatalog.chapters)
        }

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
