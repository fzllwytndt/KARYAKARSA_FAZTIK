package com.scriptsmiths.karyakarsa.data.seed

import com.scriptsmiths.karyakarsa.data.model.Genre
import com.scriptsmiths.karyakarsa.data.model.WorkType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Katalog bawaan harus utuh: jumlah, cakupan genre, dan aturan harga bab premium. */
class SeedCatalogTest {

    private val karya = SeedCatalog.works
    private val bab = SeedCatalog.chapters

    @Test
    fun katalog_berisiEmpatBelasKarya_tujuhNovelTujuhKomik() {
        assertEquals(14, karya.size)
        assertEquals(7, karya.count { it.type == WorkType.NOVEL })
        assertEquals(7, karya.count { it.type == WorkType.KOMIK })
    }

    @Test
    fun katalog_berisiLimaPuluhEnamBab_empatPerKarya() {
        assertEquals(56, bab.size)
        karya.forEach { k ->
            assertEquals("Jumlah bab ${k.title}", 4, bab.count { it.workId == k.id })
        }
    }

    @Test
    fun katalog_mencakupDelapanGenre() {
        assertEquals(Genre.entries.toSet(), karya.map { it.genre }.toSet())
    }

    @Test
    fun idKarya_unik() {
        assertEquals(karya.size, karya.map { it.id }.toSet().size)
    }

    @Test
    fun setiapBab_menunjukKeKaryaYangAda() {
        val idKarya = karya.map { it.id }.toSet()
        assertTrue(bab.all { it.workId in idKarya })
    }

    @Test
    fun nomorBab_berurutDariSatuPadaSetiapKarya() {
        karya.forEach { k ->
            val nomor = bab.filter { it.workId == k.id }.map { it.chapterIndex }.sorted()
            assertEquals("Nomor bab ${k.title}", listOf(1, 2, 3, 4), nomor)
        }
    }

    @Test
    fun novel_duaBabPertamaGratis_duaBabTerakhirPremium20Kakoin() {
        val idNovel = karya.filter { it.type == WorkType.NOVEL }.map { it.id }.toSet()
        bab.filter { it.workId in idNovel }.forEach {
            if (it.chapterIndex <= 2) {
                assertEquals(false, it.isPremium)
                assertEquals(0, it.priceKakoin)
            } else {
                assertEquals(true, it.isPremium)
                assertEquals(20, it.priceKakoin)
            }
        }
    }

    @Test
    fun komik_hanyaBabTerakhirPremium15Kakoin() {
        val idKomik = karya.filter { it.type == WorkType.KOMIK }.map { it.id }.toSet()
        bab.filter { it.workId in idKomik }.forEach {
            if (it.chapterIndex < 4) {
                assertEquals(false, it.isPremium)
                assertEquals(0, it.priceKakoin)
            } else {
                assertEquals(true, it.isPremium)
                assertEquals(15, it.priceKakoin)
            }
        }
    }

    @Test
    fun babPremium_selaluBerhargaPositif_babGratisBerhargaNol() {
        assertTrue(bab.all { if (it.isPremium) it.priceKakoin > 0 else it.priceKakoin == 0 })
    }

    @Test
    fun setiapBab_punyaIsiDanJudul() {
        assertTrue(bab.all { it.title.isNotBlank() && it.body.isNotBlank() })
    }

    @Test
    fun ratingKarya_diAntaraNolDanLima() {
        assertTrue(karya.all { it.rating in 0.0..5.0 })
    }

    @Test
    fun dummyTransaksi_empatBaris_urutanWaktuMenaik() {
        val baris = SeedCatalog.dummyTransactions(now = 1_000_000_000L)
        assertEquals(4, baris.size)
        assertEquals(baris.map { it.createdAt }.sorted(), baris.map { it.createdAt })
    }

    @Test
    fun saldoAwal_satuJutaKakoin() {
        assertEquals(1_000_000, SeedCatalog.SALDO_AWAL)
    }
}
