package com.scriptsmiths.karyakarsa.ui.screens.mywork

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.scriptsmiths.karyakarsa.data.model.WorkType
import com.scriptsmiths.karyakarsa.data.repository.ChapterDraft
import com.scriptsmiths.karyakarsa.data.repository.KaryaRepository
import com.scriptsmiths.karyakarsa.data.repository.KaryaResult
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ChapterEditorUiState(
    val draft: ChapterDraft = ChapterDraft(),
    val nomorBab: Int = 1,
    val babBaru: Boolean = true,
    val jenisKarya: WorkType = WorkType.NOVEL,
    val judulKarya: String = "",
    val memuat: Boolean = true,
    val menyimpan: Boolean = false,
    val bolehKelola: Boolean = true,
    val pesanGalat: String? = null
) {
    val judulHalaman: String get() = if (babBaru) "Tambah Bab $nomorBab" else "Ubah Bab $nomorBab"

    /** Panduan isi menyesuaikan jenis karya: novel berisi prosa, komik berisi keterangan panel. */
    val panduanIsi: String
        get() = if (jenisKarya == WorkType.KOMIK) {
            "Tulis satu keterangan panel per baris. Setiap baris akan dirender " +
                "sebagai satu panel komik."
        } else {
            "Tulis isi bab seperti biasa. Pisahkan paragraf dengan satu baris kosong."
        }
}

sealed interface ChapterEditorEvent {
    data class Tersimpan(val pesan: String) : ChapterEditorEvent
}

/**
 * ViewModel formulir bab.
 *
 * Bab baru selalu ditambahkan di urutan terakhir sehingga nomor bab tidak pernah bertabrakan;
 * nomor yang ditampilkan di judul halaman dihitung dari jumlah bab yang sudah ada.
 */
class ChapterEditorViewModel(
    private val workId: String,
    private val chapterIndex: Int,
    private val isAdmin: Boolean,
    private val requesterId: String?,
    private val karyaRepository: KaryaRepository
) : ViewModel() {

    private val babBaru = chapterIndex <= 0

    private val _uiState = MutableStateFlow(ChapterEditorUiState(babBaru = babBaru))
    val uiState: StateFlow<ChapterEditorUiState> = _uiState.asStateFlow()

    private val events = MutableSharedFlow<ChapterEditorEvent>(replay = 0, extraBufferCapacity = 3)
    val uiEvents: SharedFlow<ChapterEditorEvent> = events.asSharedFlow()

    init {
        viewModelScope.launch { muat() }
    }

    private suspend fun muat() {
        val karya = karyaRepository.getWork(workId)
        if (karya == null) {
            _uiState.update {
                it.copy(memuat = false, bolehKelola = false, pesanGalat = "Karya tidak ditemukan")
            }
            return
        }
        if (!karyaRepository.dapatDikelola(karya, requesterId, isAdmin)) {
            _uiState.update {
                it.copy(
                    memuat = false,
                    bolehKelola = false,
                    pesanGalat = "Bab karya ini tidak dapat kamu kelola"
                )
            }
            return
        }

        if (babBaru) {
            _uiState.update {
                it.copy(
                    nomorBab = karyaRepository.chapterCount(workId) + 1,
                    jenisKarya = karya.type,
                    judulKarya = karya.title,
                    memuat = false
                )
            }
            return
        }

        val bab = karyaRepository.getChapter(workId, chapterIndex)
        if (bab == null) {
            _uiState.update {
                it.copy(memuat = false, bolehKelola = false, pesanGalat = "Bab tidak ditemukan")
            }
            return
        }
        _uiState.update {
            it.copy(
                draft = ChapterDraft(
                    title = bab.title,
                    body = bab.body,
                    isPremium = bab.isPremium,
                    priceKakoin = bab.priceKakoin
                ),
                nomorBab = bab.chapterIndex,
                jenisKarya = karya.type,
                judulKarya = karya.title,
                memuat = false
            )
        }
    }

    fun ubahJudul(nilai: String) = perbarui { it.copy(title = nilai) }

    fun ubahIsi(nilai: String) = perbarui { it.copy(body = nilai) }

    fun ubahPremium(nilai: Boolean) = perbarui { draft ->
        draft.copy(
            isPremium = nilai,
            // Harga bawaan 15 Kakoin mengikuti pola bab premium pada katalog bawaan.
            priceKakoin = if (nilai) draft.priceKakoin.takeIf { it > 0 } ?: 15 else 0
        )
    }

    fun ubahHarga(nilai: String) = perbarui {
        it.copy(priceKakoin = nilai.filter { huruf -> huruf.isDigit() }.toIntOrNull() ?: 0)
    }

    fun simpan() {
        val keadaan = _uiState.value
        if (keadaan.menyimpan || !keadaan.bolehKelola) return

        _uiState.update { it.copy(menyimpan = true, pesanGalat = null) }
        viewModelScope.launch {
            val hasil = if (babBaru) {
                karyaRepository.addChapter(
                    workId = workId,
                    draft = keadaan.draft,
                    requesterId = requesterId,
                    isAdmin = isAdmin
                )
            } else {
                karyaRepository.updateChapter(
                    workId = workId,
                    chapterIndex = chapterIndex,
                    draft = keadaan.draft,
                    requesterId = requesterId,
                    isAdmin = isAdmin
                )
            }

            when (hasil) {
                is KaryaResult.Success -> {
                    _uiState.update { it.copy(menyimpan = false) }
                    events.tryEmit(ChapterEditorEvent.Tersimpan(hasil.message))
                }

                is KaryaResult.Failure -> {
                    _uiState.update { it.copy(menyimpan = false, pesanGalat = hasil.message) }
                }
            }
        }
    }

    private fun perbarui(ubah: (ChapterDraft) -> ChapterDraft) {
        _uiState.update { it.copy(draft = ubah(it.draft), pesanGalat = null) }
    }
}
