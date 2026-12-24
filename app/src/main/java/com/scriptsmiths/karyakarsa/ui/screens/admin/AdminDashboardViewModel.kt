package com.scriptsmiths.karyakarsa.ui.screens.admin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.scriptsmiths.karyakarsa.data.local.AdminStats
import com.scriptsmiths.karyakarsa.data.repository.AuthRepository
import com.scriptsmiths.karyakarsa.data.repository.KaryaRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * ViewModel dasbor admin.
 *
 * Angka karya dibaca dari [KaryaRepository] dan angka akun dari [AuthRepository], lalu
 * digabungkan menjadi satu ringkasan agar dasbor hanya perlu memantau satu aliran data.
 */
class AdminDashboardViewModel(
    karyaRepository: KaryaRepository,
    authRepository: AuthRepository
) : ViewModel() {

    init {
        viewModelScope.launch {
            authRepository.refreshUsers()
            karyaRepository.syncCatalog()
        }
    }

    val uiState: StateFlow<AdminStats> = combine(
        karyaRepository.catalogStats,
        authRepository.readerCount,
        authRepository.adminCount
    ) { katalog, pembaca, admin ->
        katalog.copy(totalUsers = pembaca, totalAdmins = admin)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = AdminStats()
    )
}
