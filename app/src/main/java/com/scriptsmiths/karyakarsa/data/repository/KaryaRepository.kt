package com.scriptsmiths.karyakarsa.data.repository

import org.json.JSONObject
import org.json.JSONArray
import com.scriptsmiths.karyakarsa.data.remote.ApiException
import com.scriptsmiths.karyakarsa.data.remote.ApiClient
import com.scriptsmiths.karyakarsa.data.local.AdminStats
import com.scriptsmiths.karyakarsa.data.local.BookmarkEntity
import com.scriptsmiths.karyakarsa.data.local.ChapterEntity
import com.scriptsmiths.karyakarsa.data.local.GenreCount
import com.scriptsmiths.karyakarsa.data.local.KakoinDao
import com.scriptsmiths.karyakarsa.data.local.LibraryDao
import com.scriptsmiths.karyakarsa.data.local.ReadProgressEntity
import com.scriptsmiths.karyakarsa.data.local.WorkDao
import com.scriptsmiths.karyakarsa.data.local.WorkEntity
import com.scriptsmiths.karyakarsa.data.local.WorkWithChapterCount
import com.scriptsmiths.karyakarsa.data.local.WorkWithProgress
import com.scriptsmiths.karyakarsa.data.model.Genre
import com.scriptsmiths.karyakarsa.data.model.WorkType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import java.util.UUID

/**
 * Sumber kebenaran tunggal untuk katalog karya, koleksi tersimpan, dan progres baca.
 *
 * ViewModel hanya berbicara dengan repository ini — tidak pernah langsung ke DAO —
 * sehingga aturan seperti "bookmark dicatat beserta waktunya" tinggal di satu tempat.
 */
class KaryaRepository(
    private val workDao: WorkDao,
    private val libraryDao: LibraryDao,
    private val kakoinDao: KakoinDao,
    private val api: ApiClient
) {

    // ----- Sinkronisasi dengan server -----

    /**
     * Menyelaraskan cache katalog di Room dengan database MySQL di server.
     *
     * Server adalah sumber kebenaran: karya yang sudah tidak ada di server dihapus dari cache
     * (koleksi dan progres baca karya itu ikut hilang lewat CASCADE). Mengembalikan false bila
     * server tidak terjangkau — cache lama tetap dipakai, jadi aplikasi bisa dibuka tanpa internet.
     */
    suspend fun syncCatalog(): Boolean = try {
        val larik = api.get("/api/catalog").getJSONArray("data")
        val karya = ArrayList<WorkEntity>(larik.length())
        val bab = HashMap<String, List<ChapterEntity>>()
        for (i in 0 until larik.length()) {
            val o = larik.getJSONObject(i)
            val w = o.keKarya()
            karya += w
            bab[w.id] = o.getJSONArray("chapters").keDaftarBab(w.id)
        }
        workDao.upsertWorks(karya)
        bab.forEach { (id, daftar) -> workDao.replaceChapters(id, daftar) }

        val idServer = karya.map { it.id }.toSet()
        workDao.allWorkIds().filter { it !in idServer }.forEach { hilang ->
            kakoinDao.clearUnlockedOfWork(hilang)
            workDao.deleteWorkById(hilang)
        }
        true
    } catch (e: ApiException) {
        false
    }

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

    // ----- Pengelolaan karya (CRUD oleh pengguna dan admin) -----

    /** Karya milik satu akun; isi halaman "Karya Saya". */
    fun worksByOwner(ownerId: String): Flow<List<WorkWithChapterCount>> =
        workDao.observeWorksByOwner(ownerId)

    fun workCountByOwner(ownerId: String): Flow<Int> = workDao.observeWorkCountByOwner(ownerId)

    /** Seluruh karya beserta pencarian, untuk halaman kelola karya milik admin. */
    fun allWorks(query: String): Flow<List<WorkWithChapterCount>> =
        workDao.observeAllWorks(query.trim())

    /**
     * Ringkasan jumlah data katalog untuk dasbor admin.
     *
     * Bagian jumlah akun dibiarkan nol di sini karena data akun berada di [AuthRepository];
     * dasbor menggabungkan keduanya.
     */
    val catalogStats: Flow<AdminStats> = combine(
        workDao.observeWorkTotal(),
        workDao.observeWorkTotalByType(WorkType.NOVEL.name),
        workDao.observeWorkTotalByType(WorkType.KOMIK.name),
        workDao.observeChapterTotal(),
        workDao.observeUploadedTotal()
    ) { total, novel, komik, bab, unggahan ->
        AdminStats(
            totalWorks = total,
            totalNovels = novel,
            totalComics = komik,
            totalChapters = bab,
            totalUploaded = unggahan
        )
    }

    /**
     * Menyimpan karya baru.
     *
     * [ownerId] null hanya dipakai admin ketika menambah karya sebagai katalog resmi
     * aplikasi; karya hasil unggahan pengguna selalu membawa id pemiliknya.
     */
    suspend fun createWork(draft: WorkDraft, ownerId: String?, now: Long): KaryaResult {
        ValidasiKarya.periksaKarya(draft)?.let { return KaryaResult.Failure(it) }
        val badan = draft.keJson().put("official", ownerId == null)
        return panggil {
            val data = api.post("/api/works", badan).getJSONObject("data")
            val karya = data.keKarya()
            workDao.upsertWork(karya)
            KaryaResult.Success(karya.id, "Karya ${karya.title} tersimpan")
        }
    }

    /** Menyunting karya. Pengguna hanya boleh menyunting karyanya sendiri. */
    suspend fun updateWork(
        workId: String,
        draft: WorkDraft,
        requesterId: String?,
        isAdmin: Boolean
    ): KaryaResult {
        val asal = workDao.getWork(workId)
            ?: return KaryaResult.Failure("Karya tidak ditemukan")
        if (!dapatDikelola(asal, requesterId, isAdmin)) {
            return KaryaResult.Failure(PESAN_BUKAN_MILIK)
        }
        ValidasiKarya.periksaKarya(draft)?.let { return KaryaResult.Failure(it) }

        return panggil {
            // Rating yang tampil di aplikasi sudah campuran dengan ulasan pembaca. Bila admin tidak
            // mengubahnya, jangan dikirim balik — server akan menjadikannya rating dasar dan
            // ulasan terhitung dua kali.
            val badan = draft.keJson().also { if (draft.rating == asal.rating) it.remove("rating") }
            val data = api.put("/api/works/$workId", badan).getJSONObject("data")
            val baru = data.keKarya()
            workDao.upsertWork(baru)
            KaryaResult.Success(workId, "Perubahan pada ${baru.title} tersimpan")
        }
    }

    /**
     * Menghapus karya beserta seluruh babnya.
     *
     * Bab, koleksi, dan progres baca ikut terhapus lewat ON DELETE CASCADE. Tabel bab terbuka
     * tidak memakai foreign key sehingga dibersihkan lebih dahulu secara manual.
     */
    suspend fun deleteWork(
        workId: String,
        requesterId: String?,
        isAdmin: Boolean
    ): KaryaResult {
        val karya = workDao.getWork(workId)
            ?: return KaryaResult.Failure("Karya tidak ditemukan")
        if (!dapatDikelola(karya, requesterId, isAdmin)) {
            return KaryaResult.Failure(PESAN_BUKAN_MILIK)
        }

        return panggil {
            api.delete("/api/works/$workId")
            kakoinDao.clearUnlockedOfWork(workId)
            workDao.deleteWorkById(workId)
            KaryaResult.Success(workId, "Karya ${karya.title} dihapus")
        }
    }

    // ----- Pengelolaan bab -----

    /** Menambah satu bab di urutan terakhir. */
    suspend fun addChapter(
        workId: String,
        draft: ChapterDraft,
        requesterId: String?,
        isAdmin: Boolean
    ): KaryaResult {
        val karya = workDao.getWork(workId)
            ?: return KaryaResult.Failure("Karya tidak ditemukan")
        if (!dapatDikelola(karya, requesterId, isAdmin)) {
            return KaryaResult.Failure(PESAN_BUKAN_MILIK)
        }
        ValidasiKarya.periksaBab(draft)?.let { return KaryaResult.Failure(it) }

        return panggil {
            val daftar = api.post("/api/works/$workId/chapters", draft.keJson())
                .getJSONArray("data").keDaftarBab(workId)
            workDao.replaceChapters(workId, daftar)
            KaryaResult.Success(workId, "Bab ${daftar.size} ditambahkan")
        }
    }

    suspend fun updateChapter(
        workId: String,
        chapterIndex: Int,
        draft: ChapterDraft,
        requesterId: String?,
        isAdmin: Boolean
    ): KaryaResult {
        val karya = workDao.getWork(workId)
            ?: return KaryaResult.Failure("Karya tidak ditemukan")
        if (!dapatDikelola(karya, requesterId, isAdmin)) {
            return KaryaResult.Failure(PESAN_BUKAN_MILIK)
        }
        workDao.getChapter(workId, chapterIndex)
            ?: return KaryaResult.Failure("Bab tidak ditemukan")
        ValidasiKarya.periksaBab(draft)?.let { return KaryaResult.Failure(it) }

        return panggil {
            val daftar = api.put("/api/works/$workId/chapters/$chapterIndex", draft.keJson())
                .getJSONArray("data").keDaftarBab(workId)
            workDao.replaceChapters(workId, daftar)
            KaryaResult.Success(workId, "Bab $chapterIndex diperbarui")
        }
    }

    /**
     * Menghapus satu bab.
     *
     * Bab sesudahnya dinomori ulang agar nomor bab tetap berurutan. Karena nomornya bergeser,
     * tanda "bab terbuka" mulai dari nomor tersebut dilepas supaya tidak salah menunjuk bab.
     */
    suspend fun deleteChapter(
        workId: String,
        chapterIndex: Int,
        requesterId: String?,
        isAdmin: Boolean
    ): KaryaResult {
        val karya = workDao.getWork(workId)
            ?: return KaryaResult.Failure("Karya tidak ditemukan")
        if (!dapatDikelola(karya, requesterId, isAdmin)) {
            return KaryaResult.Failure(PESAN_BUKAN_MILIK)
        }
        workDao.getChapter(workId, chapterIndex)
            ?: return KaryaResult.Failure("Bab tidak ditemukan")

        return panggil {
            val daftar = api.delete("/api/works/$workId/chapters/$chapterIndex")
                .getJSONArray("data").keDaftarBab(workId)
            workDao.replaceChapters(workId, daftar)
            kakoinDao.clearUnlockedFrom(workId, chapterIndex)
            KaryaResult.Success(workId, "Bab $chapterIndex dihapus")
        }
    }

    /** Hak kelola: admin boleh mengelola apa pun, pengguna hanya karya dengan id miliknya. */
    fun dapatDikelola(work: WorkEntity, requesterId: String?, isAdmin: Boolean): Boolean =
        isAdmin || (requesterId != null && work.ownerId == requesterId)

    /** Menjalankan operasi ke server dan mengubah galat jaringan/server menjadi pesan untuk layar. */
    private suspend fun panggil(aksi: suspend () -> KaryaResult): KaryaResult = try {
        aksi()
    } catch (e: ApiException) {
        if (e.sesiBerakhir) KaryaResult.Failure("Sesi berakhir. Silakan masuk lagi.")
        else KaryaResult.Failure(e.message)
    }

    private fun WorkDraft.keJson(): JSONObject = JSONObject()
        .put("title", title.trim())
        .put("author", author.trim())
        .put("type", type.name)
        .put("genre", genre.name)
        .put("tagline", tagline.trim())
        .put("synopsis", synopsis.trim())
        .put("rating", rating)
        .put("readerCount", readerCount)
        .put("isFeatured", isFeatured)

    private fun ChapterDraft.keJson(): JSONObject = JSONObject()
        .put("title", title.trim())
        .put("body", body.trim())
        .put("isPremium", isPremium)
        .put("priceKakoin", if (isPremium) priceKakoin else 0)

    private fun JSONObject.keKarya(): WorkEntity = WorkEntity(
        id = getString("id"),
        title = getString("title"),
        author = getString("author"),
        type = WorkType.fromName(getString("type")) ?: WorkType.NOVEL,
        genre = Genre.fromName(getString("genre")) ?: Genre.ROMANCE,
        tagline = getString("tagline"),
        synopsis = getString("synopsis"),
        rating = getDouble("rating"),
        readerCount = getInt("readerCount"),
        releaseOrder = getInt("releaseOrder"),
        coverSeed = getInt("coverSeed"),
        isFeatured = getBoolean("isFeatured"),
        ownerId = if (isNull("ownerId")) null else getString("ownerId"),
        createdAt = getLong("createdAt")
    )

    private fun JSONArray.keDaftarBab(workId: String): List<ChapterEntity> =
        List(length()) { i ->
            val o = getJSONObject(i)
            ChapterEntity(
                workId = workId,
                chapterIndex = o.getInt("chapterIndex"),
                title = o.getString("title"),
                body = o.getString("body"),
                isPremium = o.getBoolean("isPremium"),
                priceKakoin = o.getInt("priceKakoin")
            )
        }

    private companion object {
        const val PESAN_BUKAN_MILIK = "Karya ini bukan milikmu, jadi tidak dapat diubah"
    }
}
