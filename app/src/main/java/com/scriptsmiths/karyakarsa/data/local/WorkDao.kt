package com.scriptsmiths.karyakarsa.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

/** Akses katalog karya dan bab. Semua pencarian serta penyaringan dilakukan di level SQL. */
@Dao
interface WorkDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWorks(works: List<WorkEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChapters(chapters: List<ChapterEntity>)

    @Query("SELECT COUNT(*) FROM works")
    suspend fun countWorks(): Int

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
}
