// Berkas build tingkat atas (root project) untuk KaryaKarsa Clone.
// Seluruh plugin dideklarasikan di sini dengan `apply false` lalu dipakai pada modul :app.
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.ksp) apply false
}
