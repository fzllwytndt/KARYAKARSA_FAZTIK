package com.scriptsmiths.karyakarsa.data.repository

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

/** Aturan ulasan dan komentar harus sama persis dengan validasi di backend (features.php). */
class ValidasiSosialTest {

    @Test
    fun ulasan_ratingDiLuar1Sampai5_ditolak() {
        assertNotNull(ValidasiSosial.periksaUlasan(0, "bagus"))
        assertNotNull(ValidasiSosial.periksaUlasan(6, "bagus"))
        assertNotNull(ValidasiSosial.periksaUlasan(-1, ""))
    }

    @Test
    fun ulasan_ratingValidTanpaTeks_diterima() {
        for (bintang in 1..5) assertNull(ValidasiSosial.periksaUlasan(bintang, ""))
    }

    @Test
    fun ulasan_teksBatas500Karakter() {
        assertNull(ValidasiSosial.periksaUlasan(5, "a".repeat(500)))
        assertNotNull(ValidasiSosial.periksaUlasan(5, "a".repeat(501)))
    }

    @Test
    fun ulasan_spasiDiAwalAkhirTidakDihitung() {
        assertNull(ValidasiSosial.periksaUlasan(4, "  " + "a".repeat(500) + "  "))
    }

    @Test
    fun komentar_kosongAtauHanyaSpasi_ditolak() {
        assertEquals("Komentar belum ditulis", ValidasiSosial.periksaKomentar(""))
        assertEquals("Komentar belum ditulis", ValidasiSosial.periksaKomentar("   "))
    }

    @Test
    fun komentar_batas500Karakter() {
        assertNull(ValidasiSosial.periksaKomentar("a".repeat(500)))
        assertNotNull(ValidasiSosial.periksaKomentar("a".repeat(501)))
    }
}
