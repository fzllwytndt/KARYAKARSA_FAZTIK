package com.scriptsmiths.karyakarsa.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

/** Akses koleksi karya tersimpan (bookmark) dan progres baca. */
@Dao
interface LibraryDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveBookmark(bookmark: BookmarkEntity)

    @Query("DELETE FROM bookmarks WHERE workId = :workId")
    suspend fun removeBookmark(workId: String)

    @Query("SELECT EXISTS(SELECT 1 FROM bookmarks WHERE workId = :workId)")
    fun observeIsBookmarked(workId: String): Flow<Boolean>

    @Query(
        """
        SELECT works.* FROM works
        INNER JOIN bookmarks ON works.id = bookmarks.workId
        ORDER BY bookmarks.savedAt DESC
        """
    )
    fun observeBookmarkedWorks(): Flow<List<WorkEntity>>

    @Query("SELECT COUNT(*) FROM bookmarks")
    fun observeBookmarkCount(): Flow<Int>

    @Query("DELETE FROM bookmarks")
    suspend fun clearBookmarks()

    // ----- Dipakai sinkronisasi dengan server -----

    @Query("SELECT * FROM bookmarks ORDER BY savedAt DESC")
    fun observeAllBookmarks(): Flow<List<BookmarkEntity>>

    @Query("SELECT * FROM bookmarks")
    suspend fun getAllBookmarks(): List<BookmarkEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveBookmarks(bookmarks: List<BookmarkEntity>)

    @Query("SELECT * FROM read_progress ORDER BY updatedAt DESC")
    fun observeAllProgress(): Flow<List<ReadProgressEntity>>

    @Query("SELECT * FROM read_progress")
    suspend fun getAllProgress(): List<ReadProgressEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveProgressList(progress: List<ReadProgressEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveProgress(progress: ReadProgressEntity)

    @Query("SELECT * FROM read_progress WHERE workId = :workId")
    fun observeProgress(workId: String): Flow<ReadProgressEntity?>

    @Query("SELECT * FROM read_progress WHERE workId = :workId")
    suspend fun getProgress(workId: String): ReadProgressEntity?

    @Query("SELECT COUNT(*) FROM read_progress")
    fun observeReadCount(): Flow<Int>

    /** Daftar "Lanjut Baca": karya yang pernah dibuka, terbaru lebih dahulu. */
    @Query(
        """
        SELECT works.*, read_progress.lastChapterIndex AS lastChapterIndex,
               (SELECT COUNT(*) FROM chapters WHERE chapters.workId = works.id) AS totalChapters
        FROM works
        INNER JOIN read_progress ON works.id = read_progress.workId
        ORDER BY read_progress.updatedAt DESC
        LIMIT :limit
        """
    )
    fun observeContinueReading(limit: Int = 6): Flow<List<WorkWithProgress>>

    @Query("DELETE FROM read_progress")
    suspend fun clearProgress()
}
