package com.scriptsmiths.karyakarsa

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.scriptsmiths.karyakarsa.navigation.KaryaKarsaNavHost
import com.scriptsmiths.karyakarsa.ui.theme.KaryaKarsaCloneTheme

/** Satu-satunya Activity aplikasi; seluruh halaman dibangun dengan Jetpack Compose. */
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            KaryaKarsaCloneTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    KaryaKarsaNavHost()
                }
            }
        }
    }
}
