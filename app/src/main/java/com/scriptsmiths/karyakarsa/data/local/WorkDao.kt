package com.scriptsmiths.karyakarsa.data.local

import androidx.room.Upsert
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

/** Akses katalog karya dan bab. Semua pencarian serta penyaringan dilakukan di level SQL. */
@Dao
interface WorkDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWorks(works: List<WorkEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChapters(chapters: List<ChapterEntity>)

    /**
     * Menyimpan hasil sinkronisasi dari server. Memakai upsert (bukan REPLACE) supaya baris karya
     * tidak dihapus-lalu-dibuat-ulang: REPLACE akan memicu ON DELETE CASCADE dan menghapus koleksi
     * serta progres baca milik karya itu.
     */
    @Upsert
    suspend fun upsertWorks(works: List<WorkEntity>)

    @Upsert
    suspend fun upsertWork(work: WorkEntity)

    @Query("SELECT id FROM works")
    suspend fun allWorkIds(): List<String>

    /** Memperbarui rating tampilan setelah pembaca menulis/menghapus ulasan (nilai dari server). */
    @Query("UPDATE works SET rating = :rating WHERE id = :workId")
    suspend fun updateRating(workId: String, rating: Double)

    @Query("SELECT COUNT(*) FROM works")
    suspend fun countWorks(): Int

    /** Mengganti seluruh bab satu karya dengan versi terbaru dari server (nomor bab ikut berubah). */
    @Transaction
    suspend fun replaceChapters(workId: String, chapters: List<ChapterEntity>) {
        deleteChaptersOf(workId)
        insertChapters(chapters)
    }

    @Query("SELECT * FROM works WHERE id = :workId")
    fun observeWork(workId: String): Flow<WorkEntity?>

    @Query("SELECT * FROM works WHERE id = :workId")
    suspend fun getWork(workId: String): WorkEntity?

    @Query("SELECT * FROM works WHERE isFeatured = 1 ORDER BY releaseOrder DESC LIMIT 5")
    fun observeFeatured(): Flow<List<WorkEntity>>

    @Query("SELECT * FROM works ORDER BY readerCount DESC LIMIT :limit")
    fun observePopular(limit: Int = 8): Flow<List<WorkEntity>>

    @Query("SELECT * FROM works WHERE type = :type ORDER BY releaseOrder DESC LIMIT :limit")
    fun observeNewestByType(type: String, limit: Int = 8): Flow<List<WorkEntity>>

    @Query("SELECT * FROM works WHERE genre = :genre ORDER BY readerCount DESC")
    fun observeByGenre(genre: String): Flow<List<WorkEntity>>

    @Query("SELECT genre, COUNT(*) AS total FROM works GROUP BY genre")
    fun observeGenreCounts(): Flow<List<GenreCount>>

    /**
     * Pencarian lintas genre.
     *
     * [query] dicocokkan pada judul maupun nama penulis. [type] dan [genre] bersifat opsional —
     * bila null, penyaringan pada kolom tersebut dilewati sehingga satu kueri melayani
     * seluruh kombinasi filter.
     */
    @Query(
        """
        SELECT * FROM works
        WHERE (
            :query = ''
            OR title LIKE '%' || :query || '%'
            OR author LIKE '%' || :query || '%'
        )
        AND (:type IS NULL OR type = :type)
        AND (:genre IS NULL OR genre = :genre)
        ORDER BY
            CASE WHEN title LIKE :query || '%' THEN 0 ELSE 1 END,
            readerCount DESC
        """
    )
    fun search(query: String, type: String?, genre: String?): Flow<List<WorkEntity>>

    @Query("SELECT * FROM chapters WHERE workId = :workId ORDER BY chapterIndex ASC")
    fun observeChapters(workId: String): Flow<List<ChapterEntity>>

    @Query("SELECT * FROM chapters WHERE workId = :workId ORDER BY chapterIndex ASC")
    suspend fun getChapters(workId: String): List<ChapterEntity>

    @Query("SELECT * FROM chapters WHERE workId = :workId AND chapterIndex = :chapterIndex")
    suspend fun getChapter(workId: String, chapterIndex: Int): ChapterEntity?

    @Query("SELECT COUNT(*) FROM chapters WHERE workId = :workId")
    suspend fun countChapters(workId: String): Int
    // ----- Pengelolaan karya (CRUD oleh pengguna maupun admin) -----

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertWork(work: WorkEntity)

    @Update
    suspend fun updateWork(work: WorkEntity)

    @Query("DELETE FROM works WHERE id = :workId")
    suspend fun deleteWorkById(workId: String)

    /** Karya milik satu akun; inilah isi halaman "Karya Saya". */
    @Query(
        """
        SELECT works.*,
               (SELECT COUNT(*) FROM chapters WHERE chapters.workId = works.id) AS chapterCount,
               users.displayName AS ownerName
        FROM works
        LEFT JOIN users ON users.id = works.ownerId
        WHERE works.ownerId = :ownerId
        ORDER BY works.createdAt DESC, works.title ASC
        """
    )
    fun observeWorksByOwner(ownerId: String): Flow<List<WorkWithChapterCount>>

    @Query("SELECT COUNT(*) FROM works WHERE ownerId = :ownerId")
    fun observeWorkCountByOwner(ownerId: String): Flow<Int>

    /**
     * Seluruh karya untuk halaman admin, dengan pencarian opsional pada judul dan penulis.
     * Karya unggahan pengguna tampil lebih dahulu karena biasanya itu yang sedang diperiksa.
     */
    @Query(
        """
        SELECT works.*,
               (SELECT COUNT(*) FROM chapters WHERE chapters.workId = works.id) AS chapterCount,
               users.displayName AS ownerName
        FROM works
        LEFT JOIN users ON users.id = works.ownerId
        WHERE (
            :query = ''
            OR works.title LIKE '%' || :query || '%'
            OR works.author LIKE '%' || :query || '%'
        )
        ORDER BY (works.ownerId IS NULL) ASC, works.createdAt DESC, works.releaseOrder DESC
        """
    )
    fun observeAllWorks(query: String): Flow<List<WorkWithChapterCount>>

    @Query("SELECT IFNULL(MAX(releaseOrder), 0) FROM works")
    suspend fun maxReleaseOrder(): Int

    @Query("SELECT EXISTS(SELECT 1 FROM works WHERE LOWER(title) = LOWER(:title) AND id <> :exceptId)")
    suspend fun titleExists(title: String, exceptId: String): Boolean

    // ----- Ringkasan untuk dasbor admin -----

    @Query("SELECT COUNT(*) FROM works")
    fun observeWorkTotal(): Flow<Int>

    @Query("SELECT COUNT(*) FROM works WHERE type = :type")
    fun observeWorkTotalByType(type: String): Flow<Int>

    @Query("SELECT COUNT(*) FROM works WHERE ownerId IS NOT NULL")
    fun observeUploadedTotal(): Flow<Int>

    @Query("SELECT COUNT(*) FROM chapters")
    fun observeChapterTotal(): Flow<Int>

    // ----- Pengelolaan bab -----

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertChapter(chapter: ChapterEntity)

    @Update
    suspend fun updateChapter(chapter: ChapterEntity)

    @Query("SELECT IFNULL(MAX(chapterIndex), 0) FROM chapters WHERE workId = :workId")
    suspend fun maxChapterIndex(workId: String): Int

    @Query("DELETE FROM chapters WHERE workId = :workId")
    suspend fun deleteChaptersOf(workId: String)

    /**
     * Menghapus satu bab lalu menomori ulang bab sesudahnya.
     *
     * Penomoran ulang wajib dilakukan karena reader berpindah bab dengan menambah atau
     * mengurangi satu pada nomor bab — nomor yang berlubang akan memutus alur baca.
     */
    @Transaction
    suspend fun deleteChapterAndRenumber(workId: String, chapterIndex: Int) {
        val sisa = getChapters(workId)
            .filterNot { it.chapterIndex == chapterIndex }
            .sortedBy { it.chapterIndex }
        deleteChaptersOf(workId)
        insertChapters(
            sisa.mapIndexed { posisi, bab -> bab.copy(chapterIndex = posisi + 1) }
        )
    }
}
