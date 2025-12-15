package com.example.mentalwellnesstracker.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mentalwellnesstracker.data.model.SleepLog
import com.example.mentalwellnesstracker.data.repository.MentalHealthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId

class LogSleepViewModel(private val repository: MentalHealthRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(SleepLogUiState())
    val uiState: StateFlow<SleepLogUiState> = _uiState

    fun updateBedtime(time: LocalTime) {
        _uiState.update { it.copy(bedtime = time) }
    }

    fun updateWakeUpTime(time: LocalTime) {
        _uiState.update { it.copy(wakeUpTime = time) }
    }

    fun updateQuality(quality: Int) {
        _uiState.update { it.copy(selectedQuality = quality) }
    }

    fun saveSleepLog() {
        val state = _uiState.value
        val wakeUpTime = state.wakeUpTime ?: return
        val bedtime = state.bedtime ?: return
        val quality = state.selectedQuality ?: return

        // Convert LocalTime to Long timestamp for Firestore
        val bedtimeMillis = bedtime.atDate(LocalDate.now()).atZone(ZoneId.systemDefault()).toEpochSecond()
        val wakeUpMillis = wakeUpTime.atDate(LocalDate.now()).atZone(ZoneId.systemDefault()).toEpochSecond()

        val newSleepLog = SleepLog(
            // We'll use the wake-up date as the log's primary date
            dateTimestamp = wakeUpTime.atDate(LocalDate.now()).atZone(ZoneId.systemDefault()).toLocalDate().atStartOfDay().atZone(ZoneId.systemDefault()).toEpochSecond(),
            bedtimeTimestamp = bedtimeMillis,
            wakeUpTimestamp = wakeUpMillis,
            quality = quality
        )

        viewModelScope.launch {
            repository.saveSleepLog(newSleepLog)
            _uiState.update { SleepLogUiState(isSaved = true) }
        }
    }
}

data class SleepLogUiState(
    val bedtime: LocalTime? = null,
    val wakeUpTime: LocalTime? = null,
    val selectedQuality: Int? = null,
    val isSaved: Boolean = false
)

class LogSleepViewModelFactory(private val repository: MentalHealthRepository) :
    androidx.lifecycle.ViewModelProvider.Factory {
    override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(LogSleepViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return LogSleepViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}