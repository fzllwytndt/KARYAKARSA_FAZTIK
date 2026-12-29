package com.scriptsmiths.karyakarsa.ui.screens.admin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.scriptsmiths.karyakarsa.data.local.UserEntity
import com.scriptsmiths.karyakarsa.data.local.UserWithWorkCount
import com.scriptsmiths.karyakarsa.data.model.UserRole
import com.scriptsmiths.karyakarsa.data.repository.AccountResult
import com.scriptsmiths.karyakarsa.data.repository.AuthRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class AdminUsersUiState(
    val users: List<UserWithWorkCount> = emptyList(),
    val memuat: Boolean = true
) {
    val jumlahAdmin: Int get() = users.count { it.role == UserRole.ADMIN }
    val jumlahNonaktif: Int get() = users.count { !it.isActive }
}

/**
 * ViewModel halaman kelola pengguna.
 *
 * Seluruh aturan penolakan (nama akun ganda, admin terakhir, menghapus akun sendiri) berada
 * di [AuthRepository]; ViewModel ini hanya meneruskan pesan hasilnya ke tampilan.
 */
class AdminUsersViewModel(
    private val authRepository: AuthRepository,
    private val currentUserId: String?
) : ViewModel() {

    private val _kueri = MutableStateFlow("")
    val kueri: StateFlow<String> = _kueri.asStateFlow()

    private val events = MutableSharedFlow<String>(replay = 0, extraBufferCapacity = 3)
    val messages: SharedFlow<String> = events.asSharedFlow()

    @OptIn(ExperimentalCoroutinesApi::class)
    val uiState: StateFlow<AdminUsersUiState> = _kueri
        .flatMapLatest { kata ->
            authRepository.usersWithWorkCount(kata).map { daftar ->
                AdminUsersUiState(users = daftar, memuat = false)
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = AdminUsersUiState()
        )

    init {
        // Ambil data akun terbaru dari database MySQL setiap halaman ini dibuka.
        viewModelScope.launch { authRepository.refreshUsers() }
    }

    fun ubahKueri(nilai: String) {
        _kueri.value = nilai
    }

    /** True untuk akun admin yang sedang masuk; tampilan memakainya sebagai penanda. */
    fun akunSendiri(userId: String): Boolean = userId == currentUserId

    /**
     * Menambah akun. Keberhasilan dilaporkan lewat snackbar; penolakan dikembalikan ke pemanggil
     * (dialog formulir) agar dialog tetap terbuka dan isiannya tidak hilang.
     */
    suspend fun tambahAkun(
        username: String,
        password: String,
        displayName: String,
        role: UserRole
    ): AccountResult = laporkanBerhasil(
        authRepository.createUser(
            username = username,
            password = password,
            displayName = displayName,
            role = role,
            now = System.currentTimeMillis()
        )
    )

    /** Mengubah akun; perilaku pelaporan hasil sama seperti [tambahAkun]. */
    suspend fun ubahAkun(
        asal: UserEntity,
        username: String,
        password: String,
        displayName: String,
        role: UserRole,
        isActive: Boolean
    ): AccountResult = laporkanBerhasil(
        authRepository.updateUser(
            asal = asal,
            username = username,
            password = password,
            displayName = displayName,
            role = role,
            isActive = isActive
        )
    )

    private fun laporkanBerhasil(hasil: AccountResult): AccountResult {
        if (hasil is AccountResult.Success) laporkan(hasil)
        return hasil
    }

    fun hapusAkun(target: UserEntity) {
        viewModelScope.launch {
            laporkan(authRepository.deleteUser(target, currentUserId))
        }
    }

    private fun laporkan(hasil: AccountResult) {
        events.tryEmit(
            when (hasil) {
                is AccountResult.Success -> hasil.message
                is AccountResult.Failure -> hasil.message
            }
        )
    }
}
