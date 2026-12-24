package com.scriptsmiths.karyakarsa

import android.app.Application
import com.scriptsmiths.karyakarsa.di.AppContainer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * Kelas Application KaryaKarsa Clone.
 *
 * Bertugas membuat [AppContainer] dan mengisi basis data dengan katalog awal
 * pada saat aplikasi pertama kali dijalankan.
 */
class KaryaKarsaApp : Application() {

    lateinit var container: AppContainer
        private set

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        appScope.launch {
            container.seedIfNeeded(System.currentTimeMillis())
            // Dimulai setelah seeding supaya saldo awal sudah terisi sebelum snapshot pertama dibaca.
            container.sinkronRepository.mulai(appScope)
        }
    }
}
