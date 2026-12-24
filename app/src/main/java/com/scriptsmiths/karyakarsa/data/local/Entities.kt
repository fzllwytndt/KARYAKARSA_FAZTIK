package com.scriptsmiths.karyakarsa.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.scriptsmiths.karyakarsa.data.model.Genre
import com.scriptsmiths.karyakarsa.data.model.TransactionType
import com.scriptsmiths.karyakarsa.data.model.UserRole
import com.scriptsmiths.karyakarsa.data.model.WorkType

/**
 * Satu karya (novel atau komik) di dalam katalog.
 *
 * Katalog sengaja disimpan di Room — bukan sebagai daftar di memori — supaya fitur pencarian
 * dan filter genre benar-benar berjalan sebagai kueri SQL seperti aplikasi nyata.
 */
@Entity(
    tableName = "works",
    indices = [Index("genre"), Index("type"), Index("title"), Index("ownerId")]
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
    val isFeatured: Boolean,
    /**
     * Pemilik karya: id akun pengguna yang mengunggahnya.
     *
     * Bernilai null untuk katalog bawaan aplikasi. Kolom inilah yang membatasi hak akses —
     * seorang pengguna hanya boleh mengubah atau menghapus karya dengan [ownerId] miliknya.
     */
    val ownerId: String? = null,
    /** Waktu karya diunggah; dipakai mengurutkan daftar "Karya Saya" dan daftar karya admin. */
    val createdAt: Long = 0L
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
    val ownerId: String?,
    val createdAt: Long,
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
        isFeatured = isFeatured,
        ownerId = ownerId,
        createdAt = createdAt
    )
}

/**
 * Satu akun pengguna aplikasi.
 *
 * Akun inilah yang dipakai pada halaman masuk: [username] dan [password] diperiksa,
 * lalu [role] menentukan halaman tujuan — pembaca masuk ke beranda, admin ke dasbor admin.
 *
 * Catatan keamanan: [password] disimpan apa adanya karena seluruh data pada proyek ini
 * bersifat simulasi dan offline. Pada aplikasi sungguhan, kata sandi wajib disimpan
 * sebagai hash (misalnya bcrypt) dan tidak pernah ditampilkan kembali.
 */
@Entity(
    tableName = "users",
    indices = [Index(value = ["username"], unique = true)]
)
data class UserEntity(
    @PrimaryKey val id: String,
    /** Nama akun untuk masuk; selalu disimpan dalam huruf kecil agar pencocokan konsisten. */
    val username: String,
    val password: String,
    val displayName: String,
    val role: UserRole,
    /** Akun nonaktif tetap tersimpan namun tidak dapat masuk. */
    val isActive: Boolean,
    val createdAt: Long
)

/** Satu baris daftar pengguna pada halaman admin, beserta jumlah karya yang ia unggah. */
data class UserWithWorkCount(
    val id: String,
    val username: String,
    val password: String,
    val displayName: String,
    val role: UserRole,
    val isActive: Boolean,
    val createdAt: Long,
    val workCount: Int
) {
    fun toUser(): UserEntity = UserEntity(
        id = id,
        username = username,
        password = password,
        displayName = displayName,
        role = role,
        isActive = isActive,
        createdAt = createdAt
    )
}

/** Ringkasan jumlah data untuk dasbor admin. */
data class AdminStats(
    val totalWorks: Int = 0,
    val totalNovels: Int = 0,
    val totalComics: Int = 0,
    val totalChapters: Int = 0,
    val totalUploaded: Int = 0,
    val totalUsers: Int = 0,
    val totalAdmins: Int = 0
)

/**
 * Satu baris daftar pengelolaan karya.
 *
 * Selain kolom karya, baris ini membawa jumlah bab dan nama pemilik agar halaman "Karya Saya"
 * maupun halaman kelola karya admin tidak perlu melakukan kueri tambahan per baris.
 */
data class WorkWithChapterCount(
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
    val ownerId: String?,
    val createdAt: Long,
    val chapterCount: Int,
    /** Nama pemilik; null berarti karya katalog bawaan aplikasi. */
    val ownerName: String?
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
        isFeatured = isFeatured,
        ownerId = ownerId,
        createdAt = createdAt
    )
}
