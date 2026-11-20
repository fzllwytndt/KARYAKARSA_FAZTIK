package com.scriptsmiths.karyakarsa.data.repository

import com.scriptsmiths.karyakarsa.data.local.BookmarkEntity
import com.scriptsmiths.karyakarsa.data.local.ChapterEntity
import com.scriptsmiths.karyakarsa.data.local.GenreCount
import com.scriptsmiths.karyakarsa.data.local.LibraryDao
import com.scriptsmiths.karyakarsa.data.local.ReadProgressEntity
import com.scriptsmiths.karyakarsa.data.local.WorkDao
import com.scriptsmiths.karyakarsa.data.local.WorkEntity
import com.scriptsmiths.karyakarsa.data.local.WorkWithProgress
import com.scriptsmiths.karyakarsa.data.model.Genre
import com.scriptsmiths.karyakarsa.data.model.WorkType
import kotlinx.coroutines.flow.Flow

/**
 * Sumber kebenaran tunggal untuk katalog karya, koleksi tersimpan, dan progres baca.
 *
 * ViewModel hanya berbicara dengan repository ini — tidak pernah langsung ke DAO —
 * sehingga aturan seperti "bookmark dicatat beserta waktunya" tinggal di satu tempat.
 */
class KaryaRepository(
    private val workDao: WorkDao,
    private val libraryDao: LibraryDao
) {

    // ----- Katalog -----

    fun featured(): Flow<List<WorkEntity>> = workDao.observeFeatured()

    fun popular(): Flow<List<WorkEntity>> = workDao.observePopular()

    fun newestNovels(): Flow<List<WorkEntity>> = workDao.observeNewestByType(WorkType.NOVEL.name)

    fun newestComics(): Flow<List<WorkEntity>> = workDao.observeNewestByType(WorkType.KOMIK.name)

    fun byGenre(genre: Genre): Flow<List<WorkEntity>> = workDao.observeByGenre(genre.name)

    fun genreCounts(): Flow<List<GenreCount>> = workDao.observeGenreCounts()

    fun work(workId: String): Flow<WorkEntity?> = workDao.observeWork(workId)

    suspend fun getWork(workId: String): WorkEntity? = workDao.getWork(workId)

    fun chapters(workId: String): Flow<List<ChapterEntity>> = workDao.observeChapters(workId)

    suspend fun getChapters(workId: String): List<ChapterEntity> = workDao.getChapters(workId)

    suspend fun getChapter(workId: String, chapterIndex: Int): ChapterEntity? =
        workDao.getChapter(workId, chapterIndex)

    suspend fun chapterCount(workId: String): Int = workDao.countChapters(workId)

    /**
     * Pencarian lintas genre.
     *
     * @param query kata kunci judul atau nama penulis (boleh kosong)
     * @param type null berarti seluruh kategori (novel maupun komik)
     * @param genre null berarti seluruh genre
     */
    fun search(query: String, type: WorkType?, genre: Genre?): Flow<List<WorkEntity>> =
        workDao.search(
            query = query.trim(),
            type = type?.name,
            genre = genre?.name
        )

    // ----- Koleksi tersimpan -----

    fun bookmarkedWorks(): Flow<List<WorkEntity>> = libraryDao.observeBookmarkedWorks()

    fun bookmarkCount(): Flow<Int> = libraryDao.observeBookmarkCount()

    fun isBookmarked(workId: String): Flow<Boolean> = libraryDao.observeIsBookmarked(workId)

    suspend fun addBookmark(workId: String, now: Long) {
        libraryDao.saveBookmark(BookmarkEntity(workId = workId, savedAt = now))
    }

    suspend fun removeBookmark(workId: String) {
        libraryDao.removeBookmark(workId)
    }

    // ----- Progres baca -----

    fun progress(workId: String): Flow<ReadProgressEntity?> = libraryDao.observeProgress(workId)

    suspend fun getProgress(workId: String): ReadProgressEntity? = libraryDao.getProgress(workId)

    fun continueReading(): Flow<List<WorkWithProgress>> = libraryDao.observeContinueReading()

    fun readWorkCount(): Flow<Int> = libraryDao.observeReadCount()

    suspend fun saveProgress(workId: String, chapterIndex: Int, now: Long) {
        libraryDao.saveProgress(
            ReadProgressEntity(
                workId = workId,
                lastChapterIndex = chapterIndex,
                updatedAt = now
            )
        )
    }

    /** Membersihkan koleksi dan progres baca (bagian dari reset data simulasi). */
    suspend fun clearUserData() {
        libraryDao.clearBookmarks()
        libraryDao.clearProgress()
    }
}
