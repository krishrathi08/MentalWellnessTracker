package com.example.mentalwellnesstracker.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mentalwellnesstracker.data.model.MoodLog
import com.example.mentalwellnesstracker.data.repository.MentalHealthRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

class HomeViewModel(repository: MentalHealthRepository) : ViewModel() {

    // Flow to hold the most recent mood log for the dashboard
    val todayMoodLog: StateFlow<MoodLog?> = repository.getAllMoodLogs()
        .map { logs ->
            // Get today's date based on the system default time zone
            val today = LocalDate.now()

            // Find the most recent log that matches today's date
            logs.firstOrNull { log ->
                // Convert Firestore timestamp (Long, seconds since epoch) to LocalDate
                val logDate = Instant.ofEpochSecond(log.timestamp)
                    .atZone(ZoneId.systemDefault())
                    .toLocalDate()

                logDate == today
            }
        }
        .stateIn(
            scope = viewModelScope,
            // Keep collecting data while the user is on the app (5 seconds grace period)
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )
}


class HomeViewModelFactory(private val repository: MentalHealthRepository) :
    androidx.lifecycle.ViewModelProvider.Factory {
    override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(HomeViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return HomeViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}