package com.scriptsmiths.karyakarsa.ui.screens.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.scriptsmiths.karyakarsa.data.repository.AuthRepository
import com.scriptsmiths.karyakarsa.data.repository.HasilMintaKode
import com.scriptsmiths.karyakarsa.data.repository.HasilSandi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Tiga langkah pada alur lupa kata sandi. */
enum class LangkahLupaSandi { MINTA_KODE, ATUR_ULANG, SELESAI }

data class LupaSandiUiState(
    val langkah: LangkahLupaSandi = LangkahLupaSandi.MINTA_KODE,
    val username: String = "",
    val kode: String = "",
    val sandiBaru: String = "",
    val sandiUlang: String = "",
    val sandiTerlihat: Boolean = false,
    /** Kode simulasi dari server; null bila server tidak berada dalam mode simulasi. */
    val kodeDemo: String? = null,
    val berlakuMenit: Int = 10,
    val pesanGalat: String? = null,
    val sedangProses: Boolean = false
)

/**
 * ViewModel alur lupa kata sandi: (1) minta kode untuk nama akun, (2) masukkan kode dan
 * kata sandi baru, (3) selesai lalu kembali ke halaman masuk.
 */
class LupaSandiViewModel(private val authRepository: AuthRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(LupaSandiUiState())
    val uiState: StateFlow<LupaSandiUiState> = _uiState.asStateFlow()

    fun ubahUsername(nilai: String) =
        _uiState.update { it.copy(username = nilai.trim().lowercase(), pesanGalat = null) }

    fun ubahKode(nilai: String) =
        _uiState.update { it.copy(kode = nilai.filter(Char::isDigit).take(6), pesanGalat = null) }

    fun ubahSandiBaru(nilai: String) = _uiState.update { it.copy(sandiBaru = nilai, pesanGalat = null) }

    fun ubahSandiUlang(nilai: String) = _uiState.update { it.copy(sandiUlang = nilai, pesanGalat = null) }

    fun toggleSandiTerlihat() = _uiState.update { it.copy(sandiTerlihat = !it.sandiTerlihat) }

    /** Kembali ke langkah pertama, mis. untuk meminta kode baru atau salah mengetik nama akun. */
    fun mintaKodeBaru() = _uiState.update {
        it.copy(langkah = LangkahLupaSandi.MINTA_KODE, kode = "", pesanGalat = null)
    }

    fun mintaKode() {
        val keadaan = _uiState.value
        if (keadaan.sedangProses) return
        _uiState.update { it.copy(sedangProses = true, pesanGalat = null) }
        viewModelScope.launch {
            when (val hasil = authRepository.mintaKodeReset(keadaan.username)) {
                is HasilMintaKode.Berhasil -> _uiState.update {
                    it.copy(
                        sedangProses = false,
                        langkah = LangkahLupaSandi.ATUR_ULANG,
                        kodeDemo = hasil.kodeDemo,
                        berlakuMenit = (hasil.berlakuDetik / 60).coerceAtLeast(1)
                    )
                }
                is HasilMintaKode.Gagal -> _uiState.update {
                    it.copy(sedangProses = false, pesanGalat = hasil.pesan)
                }
            }
        }
    }

    fun aturUlang() {
        val keadaan = _uiState.value
        if (keadaan.sedangProses) return
        if (keadaan.sandiBaru != keadaan.sandiUlang) {
            _uiState.update { it.copy(pesanGalat = "Kata sandi baru dan konfirmasinya tidak sama") }
            return
        }
        _uiState.update { it.copy(sedangProses = true, pesanGalat = null) }
        viewModelScope.launch {
            when (val hasil = authRepository.aturUlangSandi(keadaan.username, keadaan.kode, keadaan.sandiBaru)) {
                HasilSandi.Berhasil -> _uiState.update {
                    it.copy(
                        sedangProses = false,
                        langkah = LangkahLupaSandi.SELESAI,
                        kode = "", sandiBaru = "", sandiUlang = "", kodeDemo = null
                    )
                }
                is HasilSandi.Gagal -> _uiState.update {
                    it.copy(sedangProses = false, pesanGalat = hasil.pesan)
                }
            }
        }
    }
}
