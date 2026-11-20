package com.scriptsmiths.karyakarsa.data.prefs

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.scriptsmiths.karyakarsa.data.model.ReaderTheme
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

/** Preferensi pengguna yang disimpan di luar basis data. */
data class UserPreferences(
    val displayName: String,
    val readerFontSize: Float,
    val readerTheme: ReaderTheme,
    val kakoinBalance: Int,
    val onboarded: Boolean
)

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "pengaturan_pengguna")

/**
 * Menyimpan preferensi pengguna memakai DataStore Preferences.
 *
 * Saldo Kakoin ikut di sini karena berupa satu nilai yang sering dibaca di banyak halaman,
 * sementara riwayat transaksinya disimpan sebagai baris-baris di Room.
 */
class UserPreferencesRepository(private val context: Context) {

    private object Keys {
        val NAMA = stringPreferencesKey("nama_tampilan")
        val UKURAN_TEKS = floatPreferencesKey("ukuran_teks_reader")
        val TEMA_BACA = stringPreferencesKey("tema_baca")
        val SALDO = intPreferencesKey("saldo_kakoin")
        val ONBOARDED = booleanPreferencesKey("sudah_dibuka")
    }

    val preferences: Flow<UserPreferences> = context.dataStore.data.map { prefs ->
        UserPreferences(
            displayName = prefs[Keys.NAMA] ?: DEFAULT_NAME,
            readerFontSize = prefs[Keys.UKURAN_TEKS] ?: DEFAULT_FONT_SIZE,
            readerTheme = ReaderTheme.fromName(prefs[Keys.TEMA_BACA]),
            kakoinBalance = prefs[Keys.SALDO] ?: UNINITIALIZED_BALANCE,
            onboarded = prefs[Keys.ONBOARDED] ?: false
        )
    }

    val kakoinBalance: Flow<Int> = preferences.map { it.kakoinBalance.coerceAtLeast(0) }

    suspend fun currentBalance(): Int = preferences.first().kakoinBalance.coerceAtLeast(0)

    /** Nilai saldo apa adanya; bernilai [UNINITIALIZED_BALANCE] bila belum pernah diisi. */
    suspend fun rawBalance(): Int = preferences.first().kakoinBalance

    suspend fun setDisplayName(name: String) {
        context.dataStore.edit { it[Keys.NAMA] = name.trim().ifEmpty { DEFAULT_NAME } }
    }

    suspend fun setReaderFontSize(size: Float) {
        context.dataStore.edit { it[Keys.UKURAN_TEKS] = size.coerceIn(MIN_FONT_SIZE, MAX_FONT_SIZE) }
    }

    suspend fun setReaderTheme(theme: ReaderTheme) {
        context.dataStore.edit { it[Keys.TEMA_BACA] = theme.name }
    }

    /** Menambah saldo (nilai positif) atau menguranginya (nilai negatif). */
    suspend fun changeBalance(delta: Int) {
        context.dataStore.edit { prefs ->
            val sekarang = prefs[Keys.SALDO] ?: UNINITIALIZED_BALANCE
            prefs[Keys.SALDO] = (sekarang + delta).coerceAtLeast(0)
        }
    }

    suspend fun setBalance(value: Int) {
        context.dataStore.edit { it[Keys.SALDO] = value.coerceAtLeast(0) }
    }

    suspend fun markOnboarded() {
        context.dataStore.edit { it[Keys.ONBOARDED] = true }
    }

    /** Mengembalikan preferensi ke kondisi awal (dipakai tombol reset di halaman Profil). */
    suspend fun resetToDefault(saldoAwal: Int) {
        context.dataStore.edit { prefs ->
            prefs[Keys.NAMA] = DEFAULT_NAME
            prefs[Keys.UKURAN_TEKS] = DEFAULT_FONT_SIZE
            prefs[Keys.TEMA_BACA] = ReaderTheme.TERANG.name
            prefs[Keys.SALDO] = saldoAwal
            prefs[Keys.ONBOARDED] = true
        }
    }

    companion object {
        /** Nama akun bawaan: nama lengkap pemilik proyek. */
        const val DEFAULT_NAME = "Faizal Wiyatnodito"
        const val DEFAULT_FONT_SIZE = 17f
        const val MIN_FONT_SIZE = 14f
        const val MAX_FONT_SIZE = 26f

        /** Penanda bahwa saldo belum pernah diisi; diisi saat seeding pertama. */
        const val UNINITIALIZED_BALANCE = -1
    }
}
