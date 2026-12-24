package com.scriptsmiths.karyakarsa.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.LibraryBooks
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.ManageAccounts
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.Bookmarks
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.ManageAccounts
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
    const val MASUK = "masuk"
    const val LUPA_SANDI = "lupa-sandi"
    const val BERANDA = "beranda"
    const val PENCARIAN = "pencarian"
    const val KOLEKSI = "koleksi"
    const val KAKOIN = "kakoin"
    const val PROFIL = "profil"
    const val KATEGORI = "kategori"

    /** Halaman karya milik pengguna yang sedang masuk. */
    const val KARYA_SAYA = "karya-saya"

    // Halaman khusus peran Admin.
    const val ADMIN_DASBOR = "admin-dasbor"
    const val ADMIN_KARYA = "admin-karya"
    const val ADMIN_PENGGUNA = "admin-pengguna"

    private const val GENRE_DASAR = "genre"
    private const val DETAIL_DASAR = "detail"
    private const val READER_DASAR = "reader"
    private const val EDITOR_KARYA_DASAR = "editor-karya"
    private const val KELOLA_BAB_DASAR = "kelola-bab"
    private const val EDITOR_BAB_DASAR = "editor-bab"

    const val GENRE = "$GENRE_DASAR/{namaGenre}"
    const val DETAIL = "$DETAIL_DASAR/{idKarya}"
    const val READER = "$READER_DASAR/{idKarya}/{nomorBab}"

    /** Formulir karya; [ARG_ID_KARYA] kosong berarti sedang mengunggah karya baru. */
    const val EDITOR_KARYA = "$EDITOR_KARYA_DASAR?idKarya={idKarya}"
    const val KELOLA_BAB = "$KELOLA_BAB_DASAR/{idKarya}"

    /** Formulir bab; [ARG_NOMOR_BAB] bernilai 0 berarti bab baru. */
    const val EDITOR_BAB = "$EDITOR_BAB_DASAR/{idKarya}?nomorBab={nomorBab}"

    const val ARG_GENRE = "namaGenre"
    const val ARG_ID_KARYA = "idKarya"
    const val ARG_NOMOR_BAB = "nomorBab"

    /** Nomor bab penanda "bab baru" pada rute [EDITOR_BAB]. */
    const val BAB_BARU = 0

    fun genre(namaGenre: String) = "$GENRE_DASAR/$namaGenre"
    fun detail(idKarya: String) = "$DETAIL_DASAR/$idKarya"
    fun reader(idKarya: String, nomorBab: Int) = "$READER_DASAR/$idKarya/$nomorBab"

    fun editorKarya(idKarya: String = "") = "$EDITOR_KARYA_DASAR?idKarya=$idKarya"
    fun kelolaBab(idKarya: String) = "$KELOLA_BAB_DASAR/$idKarya"
    fun editorBab(idKarya: String, nomorBab: Int = BAB_BARU) =
        "$EDITOR_BAB_DASAR/$idKarya?nomorBab=$nomorBab"
}

/** Item pada navigasi bawah peran Pengguna. */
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

/**
 * Item pada navigasi bawah peran Admin.
 *
 * Admin memakai deretan navigasinya sendiri — bukan navigasi pembaca — agar batas hak akses
 * antara kedua peran terlihat jelas sejak dari susunan halamannya.
 */
enum class ItemNavigasiAdmin(
    val rute: String,
    val label: String,
    val ikonAktif: ImageVector,
    val ikonNonaktif: ImageVector
) {
    DASBOR(Rute.ADMIN_DASBOR, "Dasbor", Icons.Filled.Dashboard, Icons.Outlined.Dashboard),
    KARYA(
        Rute.ADMIN_KARYA,
        "Karya",
        Icons.AutoMirrored.Filled.LibraryBooks,
        Icons.AutoMirrored.Filled.LibraryBooks
    ),
    PENGGUNA(
        Rute.ADMIN_PENGGUNA,
        "Pengguna",
        Icons.Filled.ManageAccounts,
        Icons.Outlined.ManageAccounts
    )
}
