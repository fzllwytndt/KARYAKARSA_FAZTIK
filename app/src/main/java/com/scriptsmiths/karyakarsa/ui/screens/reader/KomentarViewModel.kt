package com.scriptsmiths.karyakarsa.ui.screens.reader

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.scriptsmiths.karyakarsa.data.model.UserRole
import com.scriptsmiths.karyakarsa.data.repository.AuthRepository
import com.scriptsmiths.karyakarsa.data.repository.HasilSosial
import com.scriptsmiths.karyakarsa.data.repository.Komentar
import com.scriptsmiths.karyakarsa.data.repository.KaryaRepository
import com.scriptsmiths.karyakarsa.data.repository.SosialRepository
import com.scriptsmiths.karyakarsa.data.repository.ValidasiSosial
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class DataKomentar(
    val memuat: Boolean = true,
    val memuatLagi: Boolean = false,
    val galat: String? = null,
    val total: Int = 0,
    val daftar: List<Komentar> = emptyList(),
    val adaLagi: Boolean = false,
    val isian: String = "",
    val mengirim: Boolean = false,
    val galatKirim: String? = null
)

data class KomentarUiState(
    val data: DataKomentar = DataKomentar(),
    val userId: String? = null,
    val isAdmin: Boolean = false,
    /** True bila pengguna yang sedang masuk adalah pemilik karya (boleh memoderasi komentarnya). */
    val pemilikKarya: Boolean = false
) {
    fun bolehHapus(komentar: Komentar): Boolean =
        userId != null && (komentar.userId == userId || pemilikKarya || isAdmin)

    val bolehKirim: Boolean
        get() = userId != null && !data.mengirim && data.isian.trim().isNotEmpty() &&
            data.isian.trim().length <= ValidasiSosial.MAKS_ISI
}

/**
 * ViewModel komentar satu bab. Daftar diambil dari server (terbaru dulu) per 20 komentar;
 * komentar yang baru dikirim langsung muncul di paling atas tanpa menunggu muat ulang.
 */
class KomentarViewModel(
    private val workId: String,
    private val chapterIndex: Int,
    private val sosialRepository: SosialRepository,
    karyaRepository: KaryaRepository,
    authRepository: AuthRepository
) : ViewModel() {

    private val data = MutableStateFlow(DataKomentar())

    private val pesan = MutableSharedFlow<String>(replay = 0, extraBufferCapacity = 3)
    val pesanUntukLayar: SharedFlow<String> = pesan.asSharedFlow()

    val uiState: StateFlow<KomentarUiState> = combine(
        data,
        authRepository.sessionUser,
        karyaRepository.work(workId)
    ) { data, akun, karya ->
        KomentarUiState(
            data = data,
            userId = akun?.id,
            isAdmin = akun?.role == UserRole.ADMIN,
            pemilikKarya = akun != null && karya?.ownerId == akun.id
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), KomentarUiState())

    init {
        muat()
    }

    fun muat() {
        data.update { it.copy(memuat = true, galat = null) }
        viewModelScope.launch {
            when (val hasil = sosialRepository.muatKomentar(workId, chapterIndex, sebelum = null)) {
                is HasilSosial.Berhasil -> data.update {
                    it.copy(
                        memuat = false,
                        total = hasil.data.total,
                        daftar = hasil.data.daftar,
                        adaLagi = hasil.data.adaLagi
                    )
                }
                is HasilSosial.Gagal -> data.update { it.copy(memuat = false, galat = hasil.pesan) }
            }
        }
    }

    fun muatLagi() {
        val sekarang = data.value
        val terlama = sekarang.daftar.lastOrNull() ?: return
        if (sekarang.memuatLagi || !sekarang.adaLagi) return
        data.update { it.copy(memuatLagi = true) }
        viewModelScope.launch {
            when (val hasil = sosialRepository.muatKomentar(workId, chapterIndex, sebelum = terlama.id)) {
                is HasilSosial.Berhasil -> data.update {
                    it.copy(
                        memuatLagi = false,
                        total = hasil.data.total,
                        daftar = it.daftar + hasil.data.daftar.filter { baru -> it.daftar.none { lama -> lama.id == baru.id } },
                        adaLagi = hasil.data.adaLagi
                    )
                }
                is HasilSosial.Gagal -> {
                    data.update { it.copy(memuatLagi = false) }
                    pesan.tryEmit(hasil.pesan)
                }
            }
        }
    }

    fun ubahIsian(teks: String) {
        if (teks.length <= ValidasiSosial.MAKS_ISI) {
            data.update { it.copy(isian = teks, galatKirim = null) }
        }
    }

    fun kirim() {
        val isian = data.value.isian
        if (data.value.mengirim) return
        data.update { it.copy(mengirim = true, galatKirim = null) }
        viewModelScope.launch {
            when (val hasil = sosialRepository.kirimKomentar(workId, chapterIndex, isian)) {
                is HasilSosial.Berhasil -> {
                    val (komentar, total) = hasil.data
                    data.update {
                        it.copy(
                            mengirim = false,
                            isian = "",
                            total = total,
                            daftar = listOf(komentar) + it.daftar.filter { lama -> lama.id != komentar.id }
                        )
                    }
                }
                is HasilSosial.Gagal -> data.update {
                    it.copy(mengirim = false, galatKirim = hasil.pesan)
                }
            }
        }
    }

    fun hapus(komentar: Komentar) {
        viewModelScope.launch {
            when (val hasil = sosialRepository.hapusKomentar(komentar.id)) {
                is HasilSosial.Berhasil -> data.update {
                    it.copy(total = hasil.data, daftar = it.daftar.filter { k -> k.id != komentar.id })
                }
                is HasilSosial.Gagal -> pesan.tryEmit(hasil.pesan)
            }
        }
    }
}
