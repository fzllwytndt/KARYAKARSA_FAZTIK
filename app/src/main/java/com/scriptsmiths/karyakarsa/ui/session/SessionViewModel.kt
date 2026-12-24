package com.scriptsmiths.karyakarsa.ui.session

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.scriptsmiths.karyakarsa.data.local.UserEntity
import com.scriptsmiths.karyakarsa.data.model.UserRole
import com.scriptsmiths.karyakarsa.data.repository.AuthRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** Keadaan sesi aplikasi: siapa yang sedang masuk dan dengan peran apa. */
data class SessionUiState(
    /** True selama sesi belum selesai dibaca dari penyimpanan. */
    val memuat: Boolean = true,
    val user: UserEntity? = null
) {
    val isAdmin: Boolean get() = user?.role == UserRole.ADMIN

    val userId: String? get() = user?.id

    /** Halaman tujuan setelah splash, sesuai peran akun yang tersimpan. */
    val ruteAwal: String
        get() = when {
            user == null -> com.scriptsmiths.karyakarsa.navigation.Rute.MASUK
            isAdmin -> com.scriptsmiths.karyakarsa.navigation.Rute.ADMIN_DASBOR
            else -> com.scriptsmiths.karyakarsa.navigation.Rute.BERANDA
        }
}

/**
 * ViewModel sesi, dipakai di tingkat navigasi.
 *
 * Satu-satunya tempat yang mengetahui akun aktif sehingga seluruh halaman tinggal menerima
 * id dan peran pengguna. Bila akun aktif dihapus atau dinonaktifkan admin, aliran ini
 * berubah menjadi null dan navigasi otomatis mengembalikan aplikasi ke halaman masuk.
 */
class SessionViewModel(private val authRepository: AuthRepository) : ViewModel() {

    val uiState: StateFlow<SessionUiState> = authRepository.sessionUser
        // Akun nonaktif diperlakukan sama seperti tanpa sesi: aplikasi kembali ke halaman masuk.
        .map { akun -> SessionUiState(memuat = false, user = akun?.takeIf { it.isActive }) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = SessionUiState()
        )

    init {
        // Pastikan token tersimpan masih diterima server (akun belum dihapus/dinonaktifkan).
        viewModelScope.launch { authRepository.validasiSesi() }
    }

    fun logout() {
        viewModelScope.launch { authRepository.logout() }
    }
}
