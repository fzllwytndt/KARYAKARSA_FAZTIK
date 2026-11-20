package com.scriptsmiths.karyakarsa.ui.screens.kakoin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.scriptsmiths.karyakarsa.data.local.TransactionEntity
import com.scriptsmiths.karyakarsa.data.repository.KakoinPackage
import com.scriptsmiths.karyakarsa.data.repository.KakoinRepository
import com.scriptsmiths.karyakarsa.data.repository.TransactionResult
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class KakoinUiState(
    val balance: Int = 0,
    val transactions: List<TransactionEntity> = emptyList(),
    val unlockedChapters: Int = 0
) {
    val packages: List<KakoinPackage> get() = KakoinRepository.PACKAGES

    val totalTopUp: Int get() = transactions.filter { it.amount > 0 }.sumOf { it.amount }
    val totalSpend: Int get() = transactions.filter { it.amount < 0 }.sumOf { -it.amount }
}

/** ViewModel halaman Kakoin: saldo, paket pembelian (simulasi), dan riwayat transaksi. */
class KakoinViewModel(
    private val kakoinRepository: KakoinRepository
) : ViewModel() {

    /** Paket yang sedang dikonfirmasi; null berarti dialog tertutup. */
    private val pendingPackage = MutableStateFlow<KakoinPackage?>(null)
    val packagePendingConfirm: StateFlow<KakoinPackage?> = pendingPackage.asStateFlow()

    private val events = MutableSharedFlow<String>(
        replay = 0,
        extraBufferCapacity = 4,
        onBufferOverflow = BufferOverflow.DROP_OLDEST
    )
    val messages: SharedFlow<String> = events.asSharedFlow()

    val uiState: StateFlow<KakoinUiState> = combine(
        kakoinRepository.balance,
        kakoinRepository.transactions,
        kakoinRepository.unlockedCount
    ) { saldo, transaksi, terbuka ->
        KakoinUiState(balance = saldo, transactions = transaksi, unlockedChapters = terbuka)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = KakoinUiState()
    )

    fun askBuy(paket: KakoinPackage) {
        pendingPackage.value = paket
    }

    fun cancelBuy() {
        pendingPackage.value = null
    }

    /** Menjalankan pembelian paket setelah dikonfirmasi pengguna. */
    fun confirmBuy() {
        val paket = pendingPackage.value ?: return
        viewModelScope.launch {
            val hasil = kakoinRepository.buyPackage(paket, System.currentTimeMillis())
            pendingPackage.value = null
            if (hasil is TransactionResult.Success) {
                events.tryEmit(hasil.message)
            }
        }
    }
}
