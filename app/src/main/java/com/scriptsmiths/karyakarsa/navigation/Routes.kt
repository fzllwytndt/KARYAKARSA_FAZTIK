package com.scriptsmiths.karyakarsa.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.Bookmarks
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MonetizationOn
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Search
import androidx.compose.ui.graphics.vector.ImageVector

/**
 * Seluruh rute navigasi aplikasi.
 *
 * Alamat rute dibungkus di sini supaya Composable tidak pernah menyusun string rute
 * secara manual — mengurangi kesalahan penulisan dan memudahkan perubahan.
 */
object Rute {
    const val SPLASH = "splash"
    const val BERANDA = "beranda"
    const val PENCARIAN = "pencarian"
    const val KOLEKSI = "koleksi"
    const val KAKOIN = "kakoin"
    const val PROFIL = "profil"
    const val KATEGORI = "kategori"

    private const val GENRE_DASAR = "genre"
    private const val DETAIL_DASAR = "detail"
    private const val READER_DASAR = "reader"

    const val GENRE = "$GENRE_DASAR/{namaGenre}"
    const val DETAIL = "$DETAIL_DASAR/{idKarya}"
    const val READER = "$READER_DASAR/{idKarya}/{nomorBab}"

    const val ARG_GENRE = "namaGenre"
    const val ARG_ID_KARYA = "idKarya"
    const val ARG_NOMOR_BAB = "nomorBab"

    fun genre(namaGenre: String) = "$GENRE_DASAR/$namaGenre"
    fun detail(idKarya: String) = "$DETAIL_DASAR/$idKarya"
    fun reader(idKarya: String, nomorBab: Int) = "$READER_DASAR/$idKarya/$nomorBab"
}

/** Item pada navigasi bawah. */
enum class ItemNavigasiBawah(
    val rute: String,
    val label: String,
    val ikonAktif: ImageVector,
    val ikonNonaktif: ImageVector
) {
    BERANDA(Rute.BERANDA, "Beranda", Icons.Filled.Home, Icons.Outlined.Home),
    JELAJAH(Rute.PENCARIAN, "Jelajah", Icons.Filled.Search, Icons.Outlined.Search),
    KOLEKSI(Rute.KOLEKSI, "Koleksi", Icons.Outlined.Bookmarks, Icons.Outlined.Bookmarks),
    KAKOIN(Rute.KAKOIN, "Kakoin", Icons.Outlined.MonetizationOn, Icons.Outlined.MonetizationOn),
    PROFIL(Rute.PROFIL, "Profil", Icons.Filled.Person, Icons.Outlined.Person)
}
