package com.scriptsmiths.karyakarsa.ui.screens.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.scriptsmiths.karyakarsa.data.model.ReaderTheme
import com.scriptsmiths.karyakarsa.data.prefs.UserPreferencesRepository
import com.scriptsmiths.karyakarsa.data.repository.KakoinRepository
import com.scriptsmiths.karyakarsa.data.repository.KaryaRepository
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ProfileUiState(
    val displayName: String = UserPreferencesRepository.DEFAULT_NAME,
    val kakoinBalance: Int = 0,
    val fontSize: Float = UserPreferencesRepository.DEFAULT_FONT_SIZE,
    val readerTheme: ReaderTheme = ReaderTheme.TERANG,
    val savedCount: Int = 0,
    val readCount: Int = 0,
    val unlockedCount: Int = 0
) {
    val initial: String
        get() = displayName.trim()
            .split(" ")
            .filter { it.isNotBlank() }
            .take(2)
            .joinToString("") { it.first().uppercase() }
            .ifEmpty { "K" }
}

/** ViewModel halaman Profil: identitas, statistik, preferensi baca, dan reset data simulasi. */
class ProfileViewModel(
    private val karyaRepository: KaryaRepository,
    private val kakoinRepository: KakoinRepository,
    private val userPreferences: UserPreferencesRepository
) : ViewModel() {

    private val events = MutableSharedFlow<String>(replay = 0, extraBufferCapacity = 3)
    val messages: SharedFlow<String> = events.asSharedFlow()

    private val statistik = combine(
        karyaRepository.bookmarkCount(),
        karyaRepository.readWorkCount(),
        kakoinRepository.unlockedCount
    ) { tersimpan, dibaca, terbuka ->
        Triple(tersimpan, dibaca, terbuka)
    }

    val uiState: StateFlow<ProfileUiState> = combine(
        userPreferences.preferences,
        statistik
    ) { prefs, (tersimpan, dibaca, terbuka) ->
        ProfileUiState(
            displayName = prefs.displayName,
            kakoinBalance = prefs.kakoinBalance.coerceAtLeast(0),
            fontSize = prefs.readerFontSize,
            readerTheme = prefs.readerTheme,
            savedCount = tersimpan,
            readCount = dibaca,
            unlockedCount = terbuka
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ProfileUiState()
    )

    fun setDisplayName(name: String) {
        viewModelScope.launch {
            userPreferences.setDisplayName(name)
            events.tryEmit("Nama tampilan diperbarui")
        }
    }

    fun setFontSize(size: Float) {
        viewModelScope.launch { userPreferences.setReaderFontSize(size) }
    }

    fun setReaderTheme(theme: ReaderTheme) {
        viewModelScope.launch { userPreferences.setReaderTheme(theme) }
    }

    /** Mengembalikan seluruh data simulasi ke kondisi awal. */
    fun resetSimulationData() {
        viewModelScope.launch {
            karyaRepository.clearUserData()
            kakoinRepository.resetSimulation(System.currentTimeMillis())
            events.tryEmit("Data simulasi dikembalikan ke kondisi awal")
        }
    }
}
