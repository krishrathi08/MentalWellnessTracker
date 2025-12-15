package com.example.mentalwellnesstracker.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.mentalwellnesstracker.data.security.JournalCipher
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate

class JournalViewModel(application: Application) : AndroidViewModel(application) {

    // JournalCipher handles encryption/decryption using app context
    private val cipher = JournalCipher(application.applicationContext)

    private val _uiState = MutableStateFlow(JournalUiState())
    val uiState: StateFlow<JournalUiState> = _uiState

    init {
        loadJournalEntry(LocalDate.now())
    }

    fun updateContent(content: String) {
        _uiState.update { it.copy(content = content) }
    }

    fun loadJournalEntry(date: LocalDate) {
        val dateId = date.toString()
        viewModelScope.launch {
            val loadedContent = cipher.readAndDecrypt(dateId)
            _uiState.update { it.copy(currentDate = date, content = loadedContent) }
        }
    }

    fun saveJournalEntry() {
        val state = _uiState.value
        val dateId = state.currentDate.toString()

        viewModelScope.launch {
            cipher.encryptAndSave(dateId, state.content)
            _uiState.update { it.copy(isSaved = true) }
        }
    }
}

data class JournalUiState(
    val currentDate: LocalDate = LocalDate.now(),
    val content: String = "",
    val isSaved: Boolean = false
)