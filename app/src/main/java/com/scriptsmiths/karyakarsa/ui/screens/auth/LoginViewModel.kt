package com.scriptsmiths.karyakarsa.ui.screens.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.scriptsmiths.karyakarsa.data.model.UserRole
import com.scriptsmiths.karyakarsa.data.repository.AccountResult
import com.scriptsmiths.karyakarsa.data.repository.AuthRepository
import com.scriptsmiths.karyakarsa.data.repository.LoginResult
import com.scriptsmiths.karyakarsa.data.repository.ValidasiAkun
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Dua mode pada halaman masuk: memakai akun yang sudah ada, atau mendaftar akun pembaca baru. */
enum class ModeMasuk(val label: String) {
    MASUK("Masuk"),
    DAFTAR("Daftar")
}

data class LoginUiState(
    val role: UserRole = UserRole.USER,
    val mode: ModeMasuk = ModeMasuk.MASUK,
    val username: String = "",
    val password: String = "",
    val displayName: String = "",
    val sandiTerlihat: Boolean = false,
    val pesanGalat: String? = null,
    val sedangProses: Boolean = false
) {
    /** Pendaftaran hanya tersedia untuk peran pembaca; akun admin dibuat oleh admin. */
    val bolehDaftar: Boolean get() = role == UserRole.USER

    val labelTombol: String
        get() = if (mode == ModeMasuk.DAFTAR) "Daftar & Masuk" else "Masuk sebagai ${role.label}"
}

/** Kejadian satu kali dari halaman masuk ke lapisan navigasi. */
sealed interface LoginEvent {
    /** Berhasil masuk; [isAdmin] menentukan halaman tujuan. */
    data class Berhasil(val isAdmin: Boolean, val pesan: String) : LoginEvent
}

/**
 * ViewModel halaman masuk.
 *
 * Peran yang dipilih pengguna dikirim apa adanya ke [AuthRepository] dan diperiksa di sana,
 * sehingga tidak ada jalan masuk ke halaman admin tanpa akun berperan admin.
 */
class LoginViewModel(private val authRepository: AuthRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    private val events = MutableSharedFlow<LoginEvent>(replay = 0, extraBufferCapacity = 2)
    val uiEvents: SharedFlow<LoginEvent> = events.asSharedFlow()

    fun pilihRole(role: UserRole) {
        _uiState.update { keadaan ->
            keadaan.copy(
                role = role,
                // Peran admin tidak punya mode daftar, jadi mode dikembalikan ke "Masuk".
                mode = if (role == UserRole.ADMIN) ModeMasuk.MASUK else keadaan.mode,
                pesanGalat = null
            )
        }
    }

    fun pilihMode(mode: ModeMasuk) {
        _uiState.update { it.copy(mode = mode, pesanGalat = null) }
    }

    fun ubahUsername(nilai: String) {
        _uiState.update { it.copy(username = nilai.trim().lowercase(), pesanGalat = null) }
    }

    fun ubahSandi(nilai: String) {
        _uiState.update { it.copy(password = nilai, pesanGalat = null) }
    }

    fun ubahNama(nilai: String) {
        _uiState.update { it.copy(displayName = nilai, pesanGalat = null) }
    }

    fun toggleSandiTerlihat() {
        _uiState.update { it.copy(sandiTerlihat = !it.sandiTerlihat) }
    }

    /** Mengisi kredensial contoh sesuai peran yang dipilih, agar pengujian tidak perlu menghafal. */
    fun isiContoh() {
        _uiState.update { keadaan ->
            val contoh = if (keadaan.role == UserRole.ADMIN) {
                "admin" to "admin123"
            } else {
                "faztik" to "faztik123"
            }
            keadaan.copy(
                mode = ModeMasuk.MASUK,
                username = contoh.first,
                password = contoh.second,
                pesanGalat = null
            )
        }
    }

    fun kirim() {
        val keadaan = _uiState.value
        if (keadaan.sedangProses) return

        val galatAwal = if (keadaan.mode == ModeMasuk.DAFTAR) {
            ValidasiAkun.periksaNama(keadaan.displayName)
                ?: ValidasiAkun.periksaUsername(keadaan.username)
                ?: ValidasiAkun.periksaSandi(keadaan.password)
        } else {
            when {
                keadaan.username.isBlank() -> "Nama akun belum diisi"
                keadaan.password.isBlank() -> "Kata sandi belum diisi"
                else -> null
            }
        }
        if (galatAwal != null) {
            _uiState.update { it.copy(pesanGalat = galatAwal) }
            return
        }

        _uiState.update { it.copy(sedangProses = true, pesanGalat = null) }
        viewModelScope.launch {
            if (keadaan.mode == ModeMasuk.DAFTAR) {
                daftar(keadaan)
            } else {
                masuk(keadaan)
            }
        }
    }

    private suspend fun masuk(keadaan: LoginUiState) {
        val hasil = authRepository.login(
            username = keadaan.username,
            password = keadaan.password,
            role = keadaan.role
        )
        when (hasil) {
            is LoginResult.Success -> {
                _uiState.update { it.copy(sedangProses = false, password = "") }
                events.tryEmit(
                    LoginEvent.Berhasil(
                        isAdmin = hasil.user.role == UserRole.ADMIN,
                        pesan = "Selamat datang, ${hasil.user.displayName}"
                    )
                )
            }

            LoginResult.NotFound -> galat("Nama akun tidak terdaftar")

            LoginResult.WrongPassword -> galat("Kata sandi salah")

            is LoginResult.WrongRole -> galat(
                "Akun ini terdaftar sebagai ${hasil.actual.label}. " +
                    "Pilih peran ${hasil.actual.label} untuk masuk."
            )

            LoginResult.Inactive -> galat("Akun ini dinonaktifkan oleh admin")

            is LoginResult.Failure -> galat(hasil.message)
        }
    }

    private suspend fun daftar(keadaan: LoginUiState) {
        val hasil = authRepository.register(
            username = keadaan.username,
            password = keadaan.password,
            displayName = keadaan.displayName,
            now = System.currentTimeMillis()
        )
        when (hasil) {
            is AccountResult.Success -> {
                _uiState.update { it.copy(sedangProses = false, password = "") }
                events.tryEmit(
                    LoginEvent.Berhasil(
                        isAdmin = false,
                        pesan = "Akun dibuat. Selamat membaca, ${hasil.user.displayName}"
                    )
                )
            }

            is AccountResult.Failure -> galat(hasil.message)
        }
    }

    private fun galat(pesan: String) {
        _uiState.update { it.copy(sedangProses = false, pesanGalat = pesan) }
    }
}
