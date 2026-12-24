package com.scriptsmiths.karyakarsa.ui.screens.mywork

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.scriptsmiths.karyakarsa.data.model.Genre
import com.scriptsmiths.karyakarsa.data.model.WorkType
import com.scriptsmiths.karyakarsa.data.repository.KaryaRepository
import com.scriptsmiths.karyakarsa.data.repository.KaryaResult
import com.scriptsmiths.karyakarsa.data.repository.WorkDraft
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class WorkEditorUiState(
    val draft: WorkDraft = WorkDraft(),
    /**
     * Isian rating dan jumlah pembaca disimpan sebagai teks apa adanya.
     *
     * Bila angkanya langsung diurai setiap ketikan, teks "4.5" sempat melewati bentuk
     * setengah jadi ("4." lalu "4.0.") yang gagal diurai dan membuat isian melompat —
     * jadi pengubahan ke angka baru dilakukan ketika disimpan.
     */
    val ratingText: String = "",
    val pembacaText: String = "",
    val memuat: Boolean = true,
    val menyimpan: Boolean = false,
    val pesanGalat: String? = null,
    /** True bila formulir sedang membuat karya baru, false bila menyunting karya yang ada. */
    val karyaBaru: Boolean = true,
    val isAdmin: Boolean = false,
    /** False bila karya ternyata bukan milik pengguna ini — formulir dikunci. */
    val bolehKelola: Boolean = true,
    val jumlahBab: Int = 0
) {
    val judulHalaman: String get() = if (karyaBaru) "Unggah Karya" else "Ubah Karya"

    val labelSimpan: String get() = if (karyaBaru) "Unggah Karya" else "Simpan Perubahan"
}

/** Kejadian satu kali dari formulir karya. */
sealed interface WorkEditorEvent {
    /** [lanjutKeBab] true setelah karya baru dibuat, agar pengguna langsung mengisi babnya. */
    data class Tersimpan(
        val workId: String,
        val pesan: String,
        val lanjutKeBab: Boolean
    ) : WorkEditorEvent

    data class Pesan(val pesan: String) : WorkEditorEvent
}

/**
 * ViewModel formulir karya, dipakai dua peran sekaligus.
 *
 * Perbedaan hak akses diurus lewat [isAdmin]: hanya admin yang boleh mengisi rating, jumlah
 * pembaca, dan status sorotan. Pengguna biasa mengunggah karya yang selalu dimulai dari angka
 * nol, dan karya yang dibuat admin menjadi katalog aplikasi (tanpa pemilik).
 */
class WorkEditorViewModel(
    private val workId: String?,
    private val isAdmin: Boolean,
    private val requesterId: String?,
    private val defaultAuthor: String,
    private val karyaRepository: KaryaRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        WorkEditorUiState(karyaBaru = workId == null, isAdmin = isAdmin)
    )
    val uiState: StateFlow<WorkEditorUiState> = _uiState.asStateFlow()

    private val events = MutableSharedFlow<WorkEditorEvent>(replay = 0, extraBufferCapacity = 3)
    val uiEvents: SharedFlow<WorkEditorEvent> = events.asSharedFlow()

    init {
        viewModelScope.launch { muat() }
    }

    private suspend fun muat() {
        if (workId == null) {
            _uiState.update {
                it.copy(
                    draft = WorkDraft(author = defaultAuthor),
                    memuat = false
                )
            }
            return
        }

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
                    pesanGalat = "Karya ini bukan milikmu, jadi tidak dapat diubah"
                )
            }
            return
        }

        _uiState.update {
            it.copy(
                draft = WorkDraft(
                    title = karya.title,
                    author = karya.author,
                    type = karya.type,
                    genre = karya.genre,
                    tagline = karya.tagline,
                    synopsis = karya.synopsis,
                    rating = karya.rating,
                    readerCount = karya.readerCount,
                    isFeatured = karya.isFeatured
                ),
                ratingText = if (karya.rating == 0.0) "" else karya.rating.toString(),
                pembacaText = if (karya.readerCount == 0) "" else karya.readerCount.toString(),
                memuat = false,
                jumlahBab = karyaRepository.chapterCount(workId)
            )
        }
    }

    fun ubahJudul(nilai: String) = perbarui { it.copy(title = nilai) }

    fun ubahPenulis(nilai: String) = perbarui { it.copy(author = nilai) }

    fun ubahJenis(nilai: WorkType) = perbarui { it.copy(type = nilai) }

    fun ubahGenre(nilai: Genre) = perbarui { it.copy(genre = nilai) }

    fun ubahTagline(nilai: String) = perbarui { it.copy(tagline = nilai) }

    fun ubahSinopsis(nilai: String) = perbarui { it.copy(synopsis = nilai) }

    fun ubahRating(nilai: String) {
        val bersih = nilai.filter { huruf -> huruf.isDigit() || huruf == '.' || huruf == ',' }
        _uiState.update { it.copy(ratingText = bersih.take(4), pesanGalat = null) }
    }

    fun ubahJumlahPembaca(nilai: String) {
        val bersih = nilai.filter { huruf -> huruf.isDigit() }
        _uiState.update { it.copy(pembacaText = bersih.take(9), pesanGalat = null) }
    }

    fun ubahSorotan(nilai: Boolean) = perbarui { it.copy(isFeatured = nilai) }

    fun simpan() {
        val keadaan = _uiState.value
        if (keadaan.menyimpan || !keadaan.bolehKelola) return

        val teksRating = keadaan.ratingText.replace(',', '.').trim()
        val rating = if (teksRating.isEmpty()) 0.0 else teksRating.toDoubleOrNull()
        if (rating == null) {
            _uiState.update {
                it.copy(pesanGalat = "Rating harus berupa angka, misalnya 4.5")
            }
            return
        }
        val draft = keadaan.draft.copy(
            rating = rating,
            readerCount = keadaan.pembacaText.trim().toIntOrNull() ?: 0
        )

        _uiState.update { it.copy(menyimpan = true, pesanGalat = null) }
        viewModelScope.launch {
            val hasil = if (workId == null) {
                karyaRepository.createWork(
                    draft = draft,
                    // Karya buatan admin menjadi katalog aplikasi; karya pengguna dimiliki dirinya.
                    ownerId = if (isAdmin) null else requesterId,
                    now = System.currentTimeMillis()
                )
            } else {
                karyaRepository.updateWork(
                    workId = workId,
                    draft = draft,
                    requesterId = requesterId,
                    isAdmin = isAdmin
                )
            }

            when (hasil) {
                is KaryaResult.Success -> {
                    _uiState.update { it.copy(menyimpan = false) }
                    events.tryEmit(
                        WorkEditorEvent.Tersimpan(
                            workId = hasil.workId,
                            pesan = hasil.message,
                            lanjutKeBab = workId == null
                        )
                    )
                }

                is KaryaResult.Failure -> {
                    _uiState.update { it.copy(menyimpan = false, pesanGalat = hasil.message) }
                }
            }
        }
    }

    private fun perbarui(ubah: (WorkDraft) -> WorkDraft) {
        _uiState.update { it.copy(draft = ubah(it.draft), pesanGalat = null) }
    }
}
