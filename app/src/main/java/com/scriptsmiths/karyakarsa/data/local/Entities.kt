package com.scriptsmiths.karyakarsa.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.scriptsmiths.karyakarsa.data.model.Genre
import com.scriptsmiths.karyakarsa.data.model.TransactionType
import com.scriptsmiths.karyakarsa.data.model.WorkType

/**
 * Satu karya (novel atau komik) di dalam katalog.
 *
 * Katalog sengaja disimpan di Room — bukan sebagai daftar di memori — supaya fitur pencarian
 * dan filter genre benar-benar berjalan sebagai kueri SQL seperti aplikasi nyata.
 */
@Entity(
    tableName = "works",
    indices = [Index("genre"), Index("type"), Index("title")]
)
data class WorkEntity(
    @PrimaryKey val id: String,
    val title: String,
    val author: String,
    val type: WorkType,
    val genre: Genre,
    val tagline: String,
    val synopsis: String,
    val rating: Double,
    val readerCount: Int,
    /** Urutan rilis; dipakai untuk baris "Novel Terbaru" dan "Komik Pilihan". */
    val releaseOrder: Int,
    /** Benih warna cover (0..7) agar cover prosedural tiap karya berbeda namun konsisten. */
    val coverSeed: Int,
    val isFeatured: Boolean
)

/**
 * Satu bab dari sebuah karya.
 *
 * Untuk novel, [body] berisi teks bab. Untuk komik, [body] berisi keterangan panel
 * (satu baris per panel) yang dirender bersama panel gambar prosedural.
 */
@Entity(
    tableName = "chapters",
    primaryKeys = ["workId", "chapterIndex"],
    foreignKeys = [
        ForeignKey(
            entity = WorkEntity::class,
            parentColumns = ["id"],
            childColumns = ["workId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("workId")]
)
data class ChapterEntity(
    val workId: String,
    /** Nomor bab, dimulai dari 1. */
    val chapterIndex: Int,
    val title: String,
    val body: String,
    val isPremium: Boolean,
    /** Harga buka bab dalam Kakoin; 0 bila bab gratis. */
    val priceKakoin: Int
) {
    /** Kunci unik bab, dipakai pada tabel bab terbuka. */
    val chapterKey: String get() = "$workId#$chapterIndex"
}

/** Karya yang disimpan pengguna ke koleksi (bookmark). */
@Entity(
    tableName = "bookmarks",
    foreignKeys = [
        ForeignKey(
            entity = WorkEntity::class,
            parentColumns = ["id"],
            childColumns = ["workId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class BookmarkEntity(
    @PrimaryKey val workId: String,
    val savedAt: Long
)

/** Posisi baca terakhir pengguna pada sebuah karya. */
@Entity(
    tableName = "read_progress",
    foreignKeys = [
        ForeignKey(
            entity = WorkEntity::class,
            parentColumns = ["id"],
            childColumns = ["workId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class ReadProgressEntity(
    @PrimaryKey val workId: String,
    val lastChapterIndex: Int,
    val updatedAt: Long
)

/** Bab premium yang sudah dibuka memakai Kakoin; sekali terbuka, selamanya terbuka. */
@Entity(tableName = "unlocked_chapters")
data class UnlockedChapterEntity(
    @PrimaryKey val chapterKey: String,
    val workId: String,
    val chapterIndex: Int,
    val unlockedAt: Long
)

/** Satu baris riwayat transaksi pada simulasi Kakoin. */
@Entity(tableName = "transactions")
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val type: TransactionType,
    /** Nilai positif untuk pemasukan, negatif untuk pengeluaran. */
    val amount: Int,
    val description: String,
    val createdAt: Long
)

/** Hasil agregasi jumlah karya per genre untuk halaman Kategori. */
data class GenreCount(
    val genre: Genre,
    val total: Int
)

/** Karya beserta posisi baca terakhir, untuk baris "Lanjut Baca" di beranda. */
data class WorkWithProgress(
    val id: String,
    val title: String,
    val author: String,
    val type: WorkType,
    val genre: Genre,
    val tagline: String,
    val synopsis: String,
    val rating: Double,
    val readerCount: Int,
    val releaseOrder: Int,
    val coverSeed: Int,
    val isFeatured: Boolean,
    val lastChapterIndex: Int,
    val totalChapters: Int
) {
    fun toWork(): WorkEntity = WorkEntity(
        id = id,
        title = title,
        author = author,
        type = type,
        genre = genre,
        tagline = tagline,
        synopsis = synopsis,
        rating = rating,
        readerCount = readerCount,
        releaseOrder = releaseOrder,
        coverSeed = coverSeed,
        isFeatured = isFeatured
    )
}
