package com.scriptsmiths.karyakarsa

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.scriptsmiths.karyakarsa.data.model.ThemeMode
import com.scriptsmiths.karyakarsa.navigation.KaryaKarsaNavHost
import com.scriptsmiths.karyakarsa.ui.theme.KaryaKarsaCloneTheme
import kotlinx.coroutines.flow.map

/** Satu-satunya Activity aplikasi; seluruh halaman dibangun dengan Jetpack Compose. */
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        val container = (application as KaryaKarsaApp).container
        // Nilai awal SISTEM dipakai sampai preferensi terbaca (hanya sekejap).
        val modeTema = container.userPreferences.preferences.map { it.themeMode }

        setContent {
            val mode by modeTema.collectAsStateWithLifecycle(initialValue = ThemeMode.SISTEM)
            val gelap = when (mode) {
                ThemeMode.SISTEM -> isSystemInDarkTheme()
                ThemeMode.TERANG -> false
                ThemeMode.GELAP -> true
            }

            // Bilah status & navigasi sistem mengikuti pilihan di aplikasi, bukan setelan sistem.
            DisposableEffect(gelap) {
                enableEdgeToEdge(
                    statusBarStyle = SystemBarStyle.auto(
                        android.graphics.Color.TRANSPARENT,
                        android.graphics.Color.TRANSPARENT
                    ) { gelap },
                    navigationBarStyle = SystemBarStyle.auto(
                        android.graphics.Color.TRANSPARENT,
                        android.graphics.Color.TRANSPARENT
                    ) { gelap }
                )
                onDispose { }
            }

            KaryaKarsaCloneTheme(darkTheme = gelap) {
                Surface(modifier = Modifier.fillMaxSize()) {
                    KaryaKarsaNavHost()
                }
            }
        }
    }
}
