package com.scriptsmiths.karyakarsa.data.local

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.scriptsmiths.karyakarsa.data.model.Genre
import com.scriptsmiths.karyakarsa.data.model.WorkType
import com.scriptsmiths.karyakarsa.data.seed.SeedCatalog
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Menguji kueri Room yang sebenarnya (pencarian, koleksi, bab terbuka) pada basis data
 * dalam memori yang diisi katalog bawaan. Dijalankan di emulator/perangkat.
 */
@RunWith(AndroidJUnit4::class)
class DaoInstrumentedTest {

    private lateinit var db: AppDatabase

    @Before
    fun siapkan() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).build()
        db.workDao().insertWorks(SeedCatalog.works)
        db.workDao().insertChapters(SeedCatalog.chapters)
    }

    @After
    fun bersihkan() {
        db.close()
    }

    private suspend fun cari(q: String, type: WorkType? = null, genre: Genre? = null) =
        db.workDao().search(q, type?.name, genre?.name).first()

    // ----- Pencarian -----

    @Test
    fun cari_berdasarkanJudul() = runBlocking {
        val hasil = cari("Senja di Ujung")
        assertEquals(listOf("Senja di Ujung Tangga"), hasil.map { it.title })
    }

    @Test
    fun cari_berdasarkanNamaPenulis() = runBlocking {
        val hasil = cari("Rasendriya")
        assertTrue(hasil.any { it.title == "Detektif Kampus" })
        assertTrue(hasil.all { it.author.contains("Rasendriya", ignoreCase = true) })
    }

    @Test
    fun cari_tidakPeduliHurufBesarKecil() = runBlocking {
        assertEquals(cari("senja di ujung").map { it.id }, cari("SENJA DI UJUNG").map { it.id })
    }

    @Test
    fun cari_kataTidakAda_hasilKosong() = runBlocking {
        assertTrue(cari("zzzxxyy").isEmpty())
    }

    @Test
    fun cari_kosong_mengembalikanSeluruhKatalog() = runBlocking {
        assertEquals(SeedCatalog.works.size, cari("").size)
    }

    @Test
    fun cari_filterKategori_hanyaJenisItu() = runBlocking {
        val novel = cari("", type = WorkType.NOVEL)
        val komik = cari("", type = WorkType.KOMIK)
        assertEquals(7, novel.size)
        assertEquals(7, komik.size)
        assertTrue(novel.all { it.type == WorkType.NOVEL })
    }

    @Test
    fun cari_filterGenre_hanyaGenreItu_untukSetiapGenre() = runBlocking {
        Genre.entries.forEach { genre ->
            val diharapkan = SeedCatalog.works.filter { it.genre == genre }.map { it.id }.toSet()
            val hasil = cari("", genre = genre).map { it.id }.toSet()
            assertEquals("Genre ${genre.label}", diharapkan, hasil)
            assertTrue("Genre ${genre.label} tidak boleh kosong", hasil.isNotEmpty())
        }
    }

    @Test
    fun cari_kombinasiKataKunciKategoriDanGenre() = runBlocking {
        val sasaran = SeedCatalog.works.first { it.type == WorkType.KOMIK }
        val hasil = cari(sasaran.title.take(5), type = WorkType.KOMIK, genre = sasaran.genre)
        assertTrue(hasil.any { it.id == sasaran.id })
        assertTrue(hasil.all { it.type == WorkType.KOMIK && it.genre == sasaran.genre })
    }

    @Test
    fun cari_kategoriSalah_untukJudulYangAda_hasilKosong() = runBlocking {
        // "Senja di Ujung Tangga" adalah novel, jadi tidak muncul di filter Komik.
        assertTrue(cari("Senja di Ujung", type = WorkType.KOMIK).isEmpty())
    }

    @Test
    fun cari_judulYangDiawaliKataKunciDiurutkanDuluan() = runBlocking {
        val hasil = cari("a")
        val awalan = hasil.takeWhile { it.title.startsWith("a", ignoreCase = true) }
        assertTrue(hasil.drop(awalan.size).none { it.title.startsWith("a", ignoreCase = true) })
    }

    // ----- Koleksi (bookmark) -----

    @Test
    fun koleksi_simpanDanHapus() = runBlocking {
        val id = SeedCatalog.works.first().id
        val dao = db.libraryDao()
        assertFalse(dao.observeIsBookmarked(id).first())

        dao.saveBookmark(BookmarkEntity(workId = id, savedAt = 1L))
        assertTrue(dao.observeIsBookmarked(id).first())
        assertEquals(1, dao.observeBookmarkCount().first())
        assertEquals(listOf(id), dao.observeBookmarkedWorks().first().map { it.id })

        dao.removeBookmark(id)
        assertFalse(dao.observeIsBookmarked(id).first())
        assertEquals(0, dao.observeBookmarkCount().first())
    }

    @Test
    fun koleksi_menyimpanKaryaSamaDuaKali_tidakGanda() = runBlocking {
        val id = SeedCatalog.works.first().id
        db.libraryDao().saveBookmark(BookmarkEntity(workId = id, savedAt = 1L))
        db.libraryDao().saveBookmark(BookmarkEntity(workId = id, savedAt = 2L))
        assertEquals(1, db.libraryDao().observeBookmarkCount().first())
    }

    // ----- Bab terbuka -----

    @Test
    fun babTerbuka_tersimpanDanDapatDiperiksa() = runBlocking {
        val bab = SeedCatalog.chapters.first { it.isPremium }
        val dao = db.kakoinDao()
        assertFalse(dao.isUnlocked(bab.chapterKey))

        dao.insertUnlocked(
            UnlockedChapterEntity(bab.chapterKey, bab.workId, bab.chapterIndex, unlockedAt = 1L)
        )
        assertTrue(dao.isUnlocked(bab.chapterKey))
        assertEquals(listOf(bab.chapterKey), dao.observeUnlockedKeys(bab.workId).first())
    }

    @Test
    fun hapusKarya_membuatBabIkutTerhapus() = runBlocking {
        val karya = SeedCatalog.works.first()
        assertEquals(4, db.workDao().countChapters(karya.id))
        db.workDao().deleteWorkById(karya.id)
        assertEquals(0, db.workDao().countChapters(karya.id))
    }
}
