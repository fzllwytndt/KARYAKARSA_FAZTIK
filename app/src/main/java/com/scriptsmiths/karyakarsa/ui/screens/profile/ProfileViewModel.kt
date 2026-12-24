package com.scriptsmiths.karyakarsa.ui.screens.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.scriptsmiths.karyakarsa.data.local.UserEntity
import com.scriptsmiths.karyakarsa.data.model.ReaderTheme
import com.scriptsmiths.karyakarsa.data.model.ThemeMode
import com.scriptsmiths.karyakarsa.data.repository.HasilSandi
import com.scriptsmiths.karyakarsa.data.repository.SinkronRepository
import com.scriptsmiths.karyakarsa.data.repository.StatusSinkron
import com.scriptsmiths.karyakarsa.data.model.UserRole
import com.scriptsmiths.karyakarsa.data.prefs.UserPreferencesRepository
import com.scriptsmiths.karyakarsa.data.repository.AccountResult
import com.scriptsmiths.karyakarsa.data.repository.AuthRepository
import com.scriptsmiths.karyakarsa.data.repository.KakoinRepository
import com.scriptsmiths.karyakarsa.data.repository.KaryaRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ProfileUiState(
    val displayName: String = UserPreferencesRepository.DEFAULT_NAME,
    val username: String = "",
    val role: UserRole = UserRole.USER,
    val kakoinBalance: Int = 0,
    val fontSize: Float = UserPreferencesRepository.DEFAULT_FONT_SIZE,
    val readerTheme: ReaderTheme = ReaderTheme.TERANG,
    val savedCount: Int = 0,
    val readCount: Int = 0,
    val unlockedCount: Int = 0,
    /** Jumlah karya yang diunggah akun ini; dipakai pintasan ke halaman "Karya Saya". */
    val uploadedCount: Int = 0,
    val themeMode: ThemeMode = ThemeMode.SISTEM,
    val sinkron: StatusSinkron = StatusSinkron()
) {
    val initial: String
        get() = displayName.trim()
            .split(" ")
            .filter { it.isNotBlank() }
            .take(2)
            .joinToString("") { it.first().uppercase() }
            .ifEmpty { "K" }
}

/**
 * ViewModel halaman Profil: identitas akun, statistik, preferensi baca, pintasan karya sendiri,
 * reset data simulasi, dan keluar dari akun.
 */
class ProfileViewModel(
    private val karyaRepository: KaryaRepository,
    private val kakoinRepository: KakoinRepository,
    private val userPreferences: UserPreferencesRepository,
    private val authRepository: AuthRepository,
    private val sinkronRepository: SinkronRepository
) : ViewModel() {

    private val events = MutableSharedFlow<String>(replay = 0, extraBufferCapacity = 3)
    val messages: SharedFlow<String> = events.asSharedFlow()

    /** Akun aktif disimpan terpisah agar aksi ubah nama tahu akun mana yang disunting. */
    private var akunAktif: UserEntity? = null

    private val statistik = combine(
        karyaRepository.bookmarkCount(),
        karyaRepository.readWorkCount(),
        kakoinRepository.unlockedCount
    ) { tersimpan, dibaca, terbuka ->
        Triple(tersimpan, dibaca, terbuka)
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    private val akunDanKarya = authRepository.sessionUser.flatMapLatest { akun ->
        akunAktif = akun
        if (akun == null) {
            flowOf(null to 0)
        } else {
            karyaRepository.workCountByOwner(akun.id).map { jumlah -> akun to jumlah }
        }
    }

    val uiState: StateFlow<ProfileUiState> = combine(
        userPreferences.preferences,
        statistik,
        akunDanKarya,
        sinkronRepository.status
    ) { prefs, (tersimpan, dibaca, terbuka), (akun, jumlahKarya), sinkron ->
        ProfileUiState(
            displayName = akun?.displayName ?: prefs.displayName,
            username = akun?.username.orEmpty(),
            role = akun?.role ?: UserRole.USER,
            kakoinBalance = prefs.kakoinBalance.coerceAtLeast(0),
            fontSize = prefs.readerFontSize,
            readerTheme = prefs.readerTheme,
            savedCount = tersimpan,
            readCount = dibaca,
            unlockedCount = terbuka,
            uploadedCount = jumlahKarya,
            themeMode = prefs.themeMode,
            sinkron = sinkron
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ProfileUiState()
    )

    /**
     * Mengubah nama tampilan.
     *
     * Nama disimpan pada akun di basis data, bukan hanya di preferensi, supaya admin melihat
     * nama yang sama pada halaman kelola pengguna.
     */
    fun setDisplayName(name: String) {
        viewModelScope.launch {
            val akun = akunAktif
            if (akun == null) {
                userPreferences.setDisplayName(name)
                events.tryEmit("Nama tampilan diperbarui")
                return@launch
            }
            val hasil = authRepository.updateDisplayName(akun.id, name)
            events.tryEmit(
                when (hasil) {
                    is AccountResult.Success -> hasil.message
                    is AccountResult.Failure -> hasil.message
                }
            )
        }
    }

    fun setFontSize(size: Float) {
        viewModelScope.launch { userPreferences.setReaderFontSize(size) }
    }

    fun setReaderTheme(theme: ReaderTheme) {
        viewModelScope.launch { userPreferences.setReaderTheme(theme) }
    }

    /** Mode tampilan aplikasi: terang, gelap, atau mengikuti sistem. */
    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { userPreferences.setThemeMode(mode) }
    }

    /** Dipanggil dialog "Ganti kata sandi"; hasilnya dipakai dialog untuk menampilkan galat/menutup diri. */
    suspend fun gantiSandi(lama: String, baru: String): HasilSandi {
        val hasil = authRepository.gantiSandi(lama, baru)
        if (hasil is HasilSandi.Berhasil) events.tryEmit("Kata sandi diganti. Perangkat lain perlu masuk ulang.")
        return hasil
    }

    /** Tombol "Sinkronkan sekarang" di kartu Sinkronisasi. */
    fun sinkronkanSekarang() {
        viewModelScope.launch {
            val berhasil = sinkronRepository.sinkronkanSekarang()
            events.tryEmit(
                if (berhasil) "Data tersinkron dengan server"
                else "Belum tersinkron: ${sinkronRepository.status.value.pesanGalat ?: "server tidak terjangkau"}"
            )
        }
    }

    /** Mengembalikan seluruh data simulasi ke kondisi awal. */
    fun resetSimulationData() {
        viewModelScope.launch {
            karyaRepository.clearUserData()
            kakoinRepository.resetSimulation(System.currentTimeMillis())
            events.tryEmit("Data simulasi dikembalikan ke kondisi awal")
        }
    }

    /** Mengakhiri sesi; navigasi akan membawa aplikasi kembali ke halaman masuk. */
    fun logout() {
        viewModelScope.launch { authRepository.logout() }
    }
}
