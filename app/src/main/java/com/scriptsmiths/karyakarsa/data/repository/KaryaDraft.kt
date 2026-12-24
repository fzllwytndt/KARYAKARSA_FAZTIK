package com.scriptsmiths.karyakarsa.data.repository

import com.scriptsmiths.karyakarsa.data.model.Genre
import com.scriptsmiths.karyakarsa.data.model.WorkType

/**
 * Isian formulir satu karya.
 *
 * Dipakai bersama oleh halaman "Unggah Karya" milik pengguna dan halaman kelola karya milik
 * admin. Field [rating], [readerCount], dan [isFeatured] hanya dapat diisi admin; karya baru
 * dari pengguna selalu dimulai dari nol agar angka pembaca tidak bisa dikarang sendiri.
 */
data class WorkDraft(
    val title: String = "",
    val author: String = "",
    val type: WorkType = WorkType.NOVEL,
    val genre: Genre = Genre.ROMANCE,
    val tagline: String = "",
    val synopsis: String = "",
    val rating: Double = 0.0,
    val readerCount: Int = 0,
    val isFeatured: Boolean = false
)

/** Isian formulir satu bab. */
data class ChapterDraft(
    val title: String = "",
    val body: String = "",
    val isPremium: Boolean = false,
    val priceKakoin: Int = 0
)

/** Hasil operasi tulis pada katalog karya dan bab. */
sealed interface KaryaResult {
    data class Success(val workId: String, val message: String) : KaryaResult
    data class Failure(val message: String) : KaryaResult
}

/**
 * Aturan isi karya dan bab.
 *
 * Batas-batas di bawah dipilih agar tampilan tidak rusak: judul yang terlalu panjang
 * memenuhi kartu, sinopsis yang terlalu pendek membuat halaman detail terlihat kosong,
 * dan harga bab dibatasi supaya simulasi Kakoin tetap wajar.
 */
object ValidasiKarya {
    const val MIN_JUDUL = 3
    const val MAX_JUDUL = 80
    const val MAX_TAGLINE = 120
    const val MIN_SINOPSIS = 40
    const val MAX_SINOPSIS = 1200
    const val MIN_JUDUL_BAB = 3
    const val MAX_JUDUL_BAB = 80
    const val MIN_ISI_BAB = 120
    const val MAX_HARGA_BAB = 500

    fun periksaJudul(nilai: String): String? {
        val bersih = nilai.trim()
        return when {
            bersih.isEmpty() -> "Judul belum diisi"
            bersih.length < MIN_JUDUL -> "Judul minimal $MIN_JUDUL karakter"
            bersih.length > MAX_JUDUL -> "Judul maksimal $MAX_JUDUL karakter"
            else -> null
        }
    }

    fun periksaPenulis(nilai: String): String? = when {
        nilai.trim().isEmpty() -> "Nama penulis belum diisi"
        nilai.trim().length > 60 -> "Nama penulis maksimal 60 karakter"
        else -> null
    }

    fun periksaTagline(nilai: String): String? = when {
        nilai.trim().length > MAX_TAGLINE -> "Tagline maksimal $MAX_TAGLINE karakter"
        else -> null
    }

    fun periksaSinopsis(nilai: String): String? {
        val bersih = nilai.trim()
        return when {
            bersih.isEmpty() -> "Sinopsis belum diisi"
            bersih.length < MIN_SINOPSIS -> "Sinopsis minimal $MIN_SINOPSIS karakter"
            bersih.length > MAX_SINOPSIS -> "Sinopsis maksimal $MAX_SINOPSIS karakter"
            else -> null
        }
    }

    /** Memeriksa seluruh isian karya sekaligus; mengembalikan pesan pertama yang bermasalah. */
    fun periksaKarya(draft: WorkDraft): String? =
        periksaJudul(draft.title)
            ?: periksaPenulis(draft.author)
            ?: periksaTagline(draft.tagline)
            ?: periksaSinopsis(draft.synopsis)
            ?: periksaRating(draft.rating)
            ?: periksaJumlahPembaca(draft.readerCount)

    fun periksaRating(nilai: Double): String? = when {
        nilai < 0.0 || nilai > 5.0 -> "Rating harus di antara 0,0 dan 5,0"
        else -> null
    }

    fun periksaJumlahPembaca(nilai: Int): String? = when {
        nilai < 0 -> "Jumlah pembaca tidak boleh negatif"
        else -> null
    }

    fun periksaJudulBab(nilai: String): String? {
        val bersih = nilai.trim()
        return when {
            bersih.isEmpty() -> "Judul bab belum diisi"
            bersih.length < MIN_JUDUL_BAB -> "Judul bab minimal $MIN_JUDUL_BAB karakter"
            bersih.length > MAX_JUDUL_BAB -> "Judul bab maksimal $MAX_JUDUL_BAB karakter"
            else -> null
        }
    }

    fun periksaIsiBab(nilai: String): String? {
        val bersih = nilai.trim()
        return when {
            bersih.isEmpty() -> "Isi bab belum diisi"
            bersih.length < MIN_ISI_BAB ->
                "Isi bab minimal $MIN_ISI_BAB karakter (baru ${bersih.length})"
            else -> null
        }
    }

    fun periksaHarga(isPremium: Boolean, harga: Int): String? = when {
        isPremium && harga <= 0 -> "Bab premium harus punya harga Kakoin"
        isPremium && harga > MAX_HARGA_BAB -> "Harga bab maksimal $MAX_HARGA_BAB Kakoin"
        else -> null
    }

    fun periksaBab(draft: ChapterDraft): String? =
        periksaJudulBab(draft.title)
            ?: periksaIsiBab(draft.body)
            ?: periksaHarga(draft.isPremium, draft.priceKakoin)
}
