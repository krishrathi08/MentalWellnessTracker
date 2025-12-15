package com.example.mentalwellnesstracker.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mentalwellnesstracker.data.model.MoodLog
import com.example.mentalwellnesstracker.data.repository.MentalHealthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDateTime
import java.time.ZoneOffset

// ViewModel that requires the Repository instance
class LogMoodViewModel(private val repository: MentalHealthRepository) : ViewModel() {

    // UI State for the Mood Logging screen
    private val _uiState = MutableStateFlow(MoodLogUiState())
    val uiState: StateFlow<MoodLogUiState> = _uiState

    fun updateRating(rating: Int) {
        _uiState.update { it.copy(selectedRating = rating) }
    }

    fun updateReflection(text: String) {
        _uiState.update { it.copy(reflectionText = text) }
    }

    fun saveMoodLog() {
        // Ensure a rating is selected before saving
        val rating = _uiState.value.selectedRating ?: return

        val newMoodLog = MoodLog(
            timestamp = LocalDateTime.now().toEpochSecond(ZoneOffset.UTC),
            rating = rating,
            reflection = _uiState.value.reflectionText.ifBlank { null }
        )

        viewModelScope.launch {
            repository.saveMoodLog(newMoodLog)
            // Reset state after successful save
            _uiState.update { MoodLogUiState(isSaved = true) }
        }
    }
}

// Data class to hold the current state of the UI components
data class MoodLogUiState(
    val selectedRating: Int? = null,
    val reflectionText: String = "",
    val isSaved: Boolean = false // Flag to know when to dismiss the screen
)