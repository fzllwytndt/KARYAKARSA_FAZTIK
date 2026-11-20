package com.scriptsmiths.karyakarsa.data.model

/**
 * Jenis karya yang didukung aplikasi.
 * Disimpan ke Room sebagai teks (lihat [com.scriptsmiths.karyakarsa.data.local.Converters]).
 */
enum class WorkType(val label: String) {
    NOVEL("Novel"),
    KOMIK("Komik");

    companion object {
        fun fromName(value: String?): WorkType? = entries.firstOrNull { it.name == value }
    }
}

/**
 * Delapan genre yang dipakai pada fitur pencarian lintas genre.
 * Urutan enum ini juga dipakai sebagai urutan tampil pada deretan chip dan halaman kategori.
 */
enum class Genre(val label: String) {
    ROMANCE("Romance"),
    FANTASY("Fantasy"),
    ACTION("Action"),
    COMEDY("Comedy"),
    HORROR("Horror"),
    MYSTERY("Mystery"),
    DRAMA("Drama"),
    SLICE_OF_LIFE("Slice of Life");

    companion object {
        fun fromName(value: String?): Genre? = entries.firstOrNull { it.name == value }

        fun fromLabel(label: String): Genre? = entries.firstOrNull { it.label == label }
    }
}

/** Tema latar yang dapat dipilih pengguna di dalam reader novel. */
enum class ReaderTheme(val label: String) {
    TERANG("Terang"),
    SEPIA("Sepia"),
    GELAP("Gelap");

    companion object {
        fun fromName(value: String?): ReaderTheme = entries.firstOrNull { it.name == value } ?: TERANG
    }
}

/** Jenis transaksi pada simulasi Kakoin. */
enum class TransactionType(val label: String) {
    TOPUP("Pembelian Kakoin"),
    SPEND("Penggunaan Kakoin"),
    BONUS("Bonus");

    companion object {
        fun fromName(value: String?): TransactionType = entries.firstOrNull { it.name == value } ?: TOPUP
    }
}
