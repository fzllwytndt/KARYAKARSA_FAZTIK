package com.scriptsmiths.karyakarsa.ui.screens.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.scriptsmiths.karyakarsa.data.model.UserRole
import com.scriptsmiths.karyakarsa.data.repository.AuthRepository
import com.scriptsmiths.karyakarsa.data.repository.HalamanUlasan
import com.scriptsmiths.karyakarsa.data.repository.HasilSosial
import com.scriptsmiths.karyakarsa.data.repository.HasilUlasan
import com.scriptsmiths.karyakarsa.data.repository.KaryaRepository
import com.scriptsmiths.karyakarsa.data.repository.RingkasanUlasan
import com.scriptsmiths.karyakarsa.data.repository.SosialRepository
import com.scriptsmiths.karyakarsa.data.repository.Ulasan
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

/** Data ulasan yang diambil dari server (terpisah dari siapa yang sedang melihatnya). */
data class DataUlasan(
    val memuat: Boolean = true,
    val memuatLagi: Boolean = false,
    val galat: String? = null,
    val ringkasan: RingkasanUlasan = RingkasanUlasan(),
    val milikku: Ulasan? = null,
    val daftar: List<Ulasan> = emptyList(),
    val adaLagi: Boolean = false
)

data class UlasanUiState(
    val data: DataUlasan = DataUlasan(),
    val userId: String? = null,
    val isAdmin: Boolean = false,
    /** True bila pembaca yang sedang masuk adalah pemilik karya: penulis tak boleh menilai karyanya. */
    val pemilikKarya: Boolean = false
) {
    val bolehMenulis: Boolean get() = userId != null && !pemilikKarya

    /** Ulasan orang lain; ulasan milik sendiri ditampilkan terpisah di atas daftar. */
    val ulasanLain: List<Ulasan> get() = data.daftar.filter { it.id != data.milikku?.id }
}

/**
 * ViewModel bagian "Ulasan Pembaca" di halaman Detail.
 *
 * Ulasan diambil dari server per halaman; ulasan milik pengguna yang sedang masuk dikirim server
 * terpisah (`mine`) supaya selalu tampil di atas walau tidak termasuk halaman pertama.
 */
class UlasanViewModel(
    private val workId: String,
    private val sosialRepository: SosialRepository,
    karyaRepository: KaryaRepository,
    authRepository: AuthRepository
) : ViewModel() {

    private val data = MutableStateFlow(DataUlasan())

    private val pesan = MutableSharedFlow<String>(replay = 0, extraBufferCapacity = 3)
    val pesanUntukLayar: SharedFlow<String> = pesan.asSharedFlow()

    val uiState: StateFlow<UlasanUiState> = combine(
        data,
        authRepository.sessionUser,
        karyaRepository.work(workId)
    ) { data, akun, karya ->
        UlasanUiState(
            data = data,
            userId = akun?.id,
            isAdmin = akun?.role == UserRole.ADMIN,
            pemilikKarya = akun != null && karya?.ownerId == akun.id
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UlasanUiState())

    init {
        muat()
    }

    fun muat() {
        data.update { it.copy(memuat = true, galat = null) }
        viewModelScope.launch {
            when (val hasil = sosialRepository.muatUlasan(workId, offset = 0)) {
                is HasilSosial.Berhasil -> terapkanHalamanPertama(hasil.data)
                is HasilSosial.Gagal -> data.update {
                    it.copy(memuat = false, galat = hasil.pesan)
                }
            }
        }
    }

    fun muatLagi() {
        val sekarang = data.value
        if (sekarang.memuatLagi || !sekarang.adaLagi) return
        data.update { it.copy(memuatLagi = true) }
        viewModelScope.launch {
            when (val hasil = sosialRepository.muatUlasan(workId, offset = sekarang.daftar.size)) {
                is HasilSosial.Berhasil -> data.update {
                    it.copy(
                        memuatLagi = false,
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

    /** Dipanggil dialog; dialog sendiri menampilkan galat dan menutup diri bila berhasil. */
    suspend fun kirim(rating: Int, isi: String): HasilSosial<HasilUlasan> {
        val hasil = sosialRepository.kirimUlasan(workId, rating, isi)
        if (hasil is HasilSosial.Berhasil) {
            val baru = hasil.data.ulasanBaru
            data.update { lama ->
                lama.copy(
                    ringkasan = hasil.data.ringkasan,
                    milikku = baru,
                    daftar = if (baru == null) lama.daftar
                    else listOf(baru) + lama.daftar.filter { it.id != baru.id }
                )
            }
            pesan.tryEmit("Ulasanmu tersimpan")
        }
        return hasil
    }

    fun hapusMilikku() {
        viewModelScope.launch {
            when (val hasil = sosialRepository.hapusUlasanku(workId)) {
                is HasilSosial.Berhasil -> {
                    data.update { lama ->
                        lama.copy(
                            ringkasan = hasil.data.ringkasan,
                            milikku = null,
                            daftar = lama.daftar.filter { it.id != lama.milikku?.id }
                        )
                    }
                    pesan.tryEmit("Ulasanmu dihapus")
                }
                is HasilSosial.Gagal -> pesan.tryEmit(hasil.pesan)
            }
        }
    }

    /** Moderasi admin: menghapus ulasan siapa pun. */
    fun hapusUlasan(ulasan: Ulasan) {
        viewModelScope.launch {
            when (val hasil = sosialRepository.hapusUlasan(workId, ulasan.id)) {
                is HasilSosial.Berhasil -> {
                    data.update { lama ->
                        lama.copy(
                            ringkasan = hasil.data.ringkasan,
                            milikku = lama.milikku?.takeIf { it.id != ulasan.id },
                            daftar = lama.daftar.filter { it.id != ulasan.id }
                        )
                    }
                    pesan.tryEmit("Ulasan dihapus")
                }
                is HasilSosial.Gagal -> pesan.tryEmit(hasil.pesan)
            }
        }
    }

    private fun terapkanHalamanPertama(halaman: HalamanUlasan) {
        data.value = DataUlasan(
            memuat = false,
            ringkasan = halaman.ringkasan,
            milikku = halaman.milikku,
            daftar = halaman.daftar,
            adaLagi = halaman.adaLagi
        )
    }
}
