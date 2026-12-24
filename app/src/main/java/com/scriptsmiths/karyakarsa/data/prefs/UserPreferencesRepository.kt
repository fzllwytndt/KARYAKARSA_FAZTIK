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
import com.scriptsmiths.karyakarsa.data.repository.PenyimpanSaldo
import com.scriptsmiths.karyakarsa.data.model.ThemeMode
import androidx.datastore.preferences.core.longPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

/** Preferensi pengguna yang disimpan di luar basis data. */
data class UserPreferences(
    /** Id akun yang sedang masuk; null berarti belum ada sesi (tampilkan halaman masuk). */
    val activeUserId: String?,
    val displayName: String,
    val readerFontSize: Float,
    val readerTheme: ReaderTheme,
    val kakoinBalance: Int,
    val onboarded: Boolean,
    /** Mode tampilan aplikasi (terang / gelap / ikuti sistem). */
    val themeMode: ThemeMode = ThemeMode.SISTEM
)

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "pengaturan_pengguna")

/**
 * Menyimpan preferensi pengguna memakai DataStore Preferences.
 *
 * Saldo Kakoin ikut di sini karena berupa satu nilai yang sering dibaca di banyak halaman,
 * sementara riwayat transaksinya disimpan sebagai baris-baris di Room.
 */
class UserPreferencesRepository(private val context: Context) : PenyimpanSaldo {

    private object Keys {
        val NAMA = stringPreferencesKey("nama_tampilan")
        val UKURAN_TEKS = floatPreferencesKey("ukuran_teks_reader")
        val TEMA_BACA = stringPreferencesKey("tema_baca")
        val SALDO = intPreferencesKey("saldo_kakoin")
        val ONBOARDED = booleanPreferencesKey("sudah_dibuka")
        val AKUN_AKTIF = stringPreferencesKey("id_akun_aktif")
        val TOKEN = stringPreferencesKey("token_sesi")
        val MODE_TEMA = stringPreferencesKey("mode_tema")

        // Sinkronisasi data pembaca dengan server.
        /** Id akun pemilik data koleksi/saldo/riwayat yang kini ada di perangkat. */
        val PEMILIK_DATA = stringPreferencesKey("sinkron_pemilik_data")
        /** True bila ada perubahan lokal yang belum berhasil dikirim ke server. */
        val SINKRON_KOTOR = booleanPreferencesKey("sinkron_kotor")
        val SINKRON_TERAKHIR = longPreferencesKey("sinkron_terakhir")
    }

    val preferences: Flow<UserPreferences> = context.dataStore.data.map { prefs ->
        UserPreferences(
            activeUserId = prefs[Keys.AKUN_AKTIF]?.takeIf { it.isNotBlank() },
            displayName = prefs[Keys.NAMA] ?: DEFAULT_NAME,
            readerFontSize = prefs[Keys.UKURAN_TEKS] ?: DEFAULT_FONT_SIZE,
            readerTheme = ReaderTheme.fromName(prefs[Keys.TEMA_BACA]),
            kakoinBalance = prefs[Keys.SALDO] ?: UNINITIALIZED_BALANCE,
            onboarded = prefs[Keys.ONBOARDED] ?: false,
            themeMode = ThemeMode.fromName(prefs[Keys.MODE_TEMA])
        )
    }

    override val kakoinBalance: Flow<Int> = preferences.map { it.kakoinBalance.coerceAtLeast(0) }

    /** Id akun yang sedang masuk; dipantau halaman splash untuk memilih halaman tujuan. */
    val activeUserId: Flow<String?> = preferences.map { it.activeUserId }

    override suspend fun currentBalance(): Int = preferences.first().kakoinBalance.coerceAtLeast(0)

    /** Nilai saldo apa adanya; bernilai [UNINITIALIZED_BALANCE] bila belum pernah diisi. */
    suspend fun rawBalance(): Int = preferences.first().kakoinBalance

    suspend fun setDisplayName(name: String) {
        context.dataStore.edit { it[Keys.NAMA] = name.trim().ifEmpty { DEFAULT_NAME } }
    }

    suspend fun setReaderFontSize(size: Float) {
        context.dataStore.edit { it[Keys.UKURAN_TEKS] = size.coerceIn(MIN_FONT_SIZE, MAX_FONT_SIZE) }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.dataStore.edit { it[Keys.MODE_TEMA] = mode.name }
    }

    // ----- Sinkronisasi -----

    suspend fun pemilikData(): String? =
        context.dataStore.data.first()[Keys.PEMILIK_DATA]?.takeIf { it.isNotBlank() }

    suspend fun setPemilikData(userId: String?) {
        context.dataStore.edit { prefs ->
            if (userId == null) prefs.remove(Keys.PEMILIK_DATA) else prefs[Keys.PEMILIK_DATA] = userId
        }
    }

    val sinkronKotor: Flow<Boolean> = context.dataStore.data.map { it[Keys.SINKRON_KOTOR] ?: false }

    suspend fun isSinkronKotor(): Boolean = context.dataStore.data.first()[Keys.SINKRON_KOTOR] ?: false

    suspend fun setSinkronKotor(kotor: Boolean) {
        context.dataStore.edit { it[Keys.SINKRON_KOTOR] = kotor }
    }

    val sinkronTerakhir: Flow<Long> = context.dataStore.data.map { it[Keys.SINKRON_TERAKHIR] ?: 0L }

    suspend fun sinkronTerakhirSekarang(): Long = sinkronTerakhir.first()

    suspend fun setSinkronTerakhir(waktu: Long) {
        context.dataStore.edit { it[Keys.SINKRON_TERAKHIR] = waktu }
    }

    suspend fun setReaderTheme(theme: ReaderTheme) {
        context.dataStore.edit { it[Keys.TEMA_BACA] = theme.name }
    }

    /** Menambah saldo (nilai positif) atau menguranginya (nilai negatif). */
    override suspend fun changeBalance(delta: Int) {
        context.dataStore.edit { prefs ->
            val sekarang = prefs[Keys.SALDO] ?: UNINITIALIZED_BALANCE
            prefs[Keys.SALDO] = (sekarang + delta).coerceAtLeast(0)
        }
    }

    override suspend fun setBalance(value: Int) {
        context.dataStore.edit { it[Keys.SALDO] = value.coerceAtLeast(0) }
    }

    /** Menandai satu akun sebagai sesi aktif setelah berhasil masuk. */
    suspend fun setActiveUser(userId: String, displayName: String) {
        context.dataStore.edit { prefs ->
            prefs[Keys.AKUN_AKTIF] = userId
            prefs[Keys.NAMA] = displayName.trim().ifEmpty { DEFAULT_NAME }
        }
    }

    /** Menyimpan sesi dari server: id akun aktif beserta token yang dipakai memanggil API. */
    suspend fun setSession(userId: String, displayName: String, token: String) {
        context.dataStore.edit { prefs ->
            prefs[Keys.AKUN_AKTIF] = userId
            prefs[Keys.NAMA] = displayName.trim().ifEmpty { DEFAULT_NAME }
            prefs[Keys.TOKEN] = token
        }
    }

    /** Token sesi untuk header Authorization; null bila belum masuk. */
    suspend fun token(): String? =
        context.dataStore.data.first()[Keys.TOKEN]?.takeIf { it.isNotBlank() }

    /** Mengakhiri sesi (keluar). Preferensi baca dan saldo simulasi tetap tersimpan. */
    suspend fun clearActiveUser() {
        context.dataStore.edit { prefs ->
            prefs.remove(Keys.AKUN_AKTIF)
            prefs.remove(Keys.TOKEN)
        }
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
