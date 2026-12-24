package com.scriptsmiths.karyakarsa.data.repository

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

/** Aturan nama akun, kata sandi, dan nama tampilan pada halaman masuk/daftar. */
class ValidasiAkunTest {

    // ----- Nama akun -----

    @Test
    fun username_valid_diterima() {
        assertNull(ValidasiAkun.periksaUsername("faztik"))
        assertNull(ValidasiAkun.periksaUsername("rico.adi_01"))
    }

    @Test
    fun username_kosongAtauSpasi_ditolak() {
        assertEquals("Nama akun belum diisi", ValidasiAkun.periksaUsername(""))
        assertEquals("Nama akun belum diisi", ValidasiAkun.periksaUsername("   "))
    }

    @Test
    fun username_batasPanjang() {
        assertNotNull(ValidasiAkun.periksaUsername("abc"))                  // 3 < 4
        assertNull(ValidasiAkun.periksaUsername("abcd"))                    // pas 4
        assertNull(ValidasiAkun.periksaUsername("a".repeat(16)))            // pas 16
        assertNotNull(ValidasiAkun.periksaUsername("a".repeat(17)))         // 17 > 16
    }

    @Test
    fun username_karakterTerlarang_ditolak() {
        assertNotNull(ValidasiAkun.periksaUsername("user name"))
        assertNotNull(ValidasiAkun.periksaUsername("user-name"))
        assertNotNull(ValidasiAkun.periksaUsername("user@name"))
    }

    @Test
    fun username_huruf_besarDiubahKeKecilSebelumDiperiksa() {
        assertNull(ValidasiAkun.periksaUsername("  FazTik  "))
    }

    // ----- Kata sandi -----

    @Test
    fun sandi_valid_diterima() {
        assertNull(ValidasiAkun.periksaSandi("rahasia1"))
        assertNull(ValidasiAkun.periksaSandi("abcdef")) // pas 6
    }

    @Test
    fun sandi_kosong_ditolak() {
        assertEquals("Kata sandi belum diisi", ValidasiAkun.periksaSandi(""))
    }

    @Test
    fun sandi_kurangDariEnam_ditolak() {
        assertNotNull(ValidasiAkun.periksaSandi("abcde"))
    }

    @Test
    fun sandi_mengandungSpasi_ditolak() {
        assertNotNull(ValidasiAkun.periksaSandi("abc def"))
    }

    // ----- Nama tampilan -----

    @Test
    fun nama_valid_diterima() {
        assertNull(ValidasiAkun.periksaNama("Rico"))
    }

    @Test
    fun nama_kosongAtauTerlaluPendek_ditolak() {
        assertNotNull(ValidasiAkun.periksaNama(""))
        assertNotNull(ValidasiAkun.periksaNama("   "))
        assertNotNull(ValidasiAkun.periksaNama("Ab"))
    }

    @Test
    fun nama_spasiPinggirTidakDihitung() {
        assertNotNull(ValidasiAkun.periksaNama(" Ab "))
        assertNull(ValidasiAkun.periksaNama(" Abc "))
    }
}
