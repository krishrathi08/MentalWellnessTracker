package com.example.mentalwellnesstracker.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mentalwellnesstracker.data.model.HabitLog
import com.example.mentalwellnesstracker.data.model.MoodLog
import com.example.mentalwellnesstracker.data.model.SleepLog
import com.example.mentalwellnesstracker.data.repository.MentalHealthRepository
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.*
import java.time.format.DateTimeFormatter
import com.patrykandpatryk.vico.core.entry.ChartEntryModelProducer
import com.patrykandpatryk.vico.core.entry.entryOf

class InsightsViewModel(private val repository: MentalHealthRepository) : ViewModel() {

    private val dateFormatter = DateTimeFormatter.ofPattern("EEE")

    // --- UI State for General Feedback ---
    private val _uiState = MutableStateFlow(InsightsUiState())
    val uiState: StateFlow<InsightsUiState> = _uiState

    // --- Chart Producers ---
    val moodChartEntryModelProducer = ChartEntryModelProducer()
    val sleepChartEntryModelProducer = ChartEntryModelProducer()
    val habitChartEntryModelProducer = ChartEntryModelProducer()

    // --- 1. MOOD DATA Flow ---
    val moodDataState: StateFlow<List<MoodLog>> = repository.getAllMoodLogs()
        .map { logs ->
            // Error handling: Catch exceptions that might occur during Firebase streaming
            if (logs.isEmpty()) {
                _uiState.update { it.copy(isLoading = false, error = "No mood data found.") }
            }
            logs.sortedByDescending { it.timestamp }
                .distinctBy {
                    Instant.ofEpochSecond(it.timestamp).atZone(ZoneId.systemDefault()).toLocalDate()
                }
                .take(7)
                .reversed()
        }.catch { e ->
            // Catch any upstream Firebase streaming errors
            if (e is FirebaseFirestoreException) {
                _uiState.update { it.copy(error = "Database Error: ${e.message}") }
            } else {
                _uiState.update { it.copy(error = "An unknown error occurred.") }
            }
            emit(emptyList())
        }
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            emptyList()
        )

    // --- 2. SLEEP DATA Flow ---
    val sleepDataState: StateFlow<List<SleepLog>> = repository.getAllSleepLogs()
        .map { logs ->
            logs.sortedByDescending { it.dateTimestamp }
                .distinctBy {
                    Instant.ofEpochSecond(it.dateTimestamp).atZone(ZoneId.systemDefault()).toLocalDate()
                }
                .take(7)
                .reversed()
        }.catch { e ->
            if (e is FirebaseFirestoreException) {
                _uiState.update { it.copy(error = "Sleep Data Error: ${e.message}") }
            }
            emit(emptyList())
        }
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            emptyList()
        )

    // --- 3. HABIT DATA Flow ---
    private val dailyHabitCompletionCount: StateFlow<Map<LocalDate, Int>> = repository.getAllHabitLogs()
        .map { logs ->
            val last7Days = (0..6).map { LocalDate.now().minusDays(it.toLong()) }.toSet()

            logs
                .filter {
                    val logDate = Instant.ofEpochSecond(it.logDateTimestamp)
                        .atZone(ZoneId.systemDefault())
                        .toLocalDate()
                    logDate in last7Days && it.loggedValue >= 1
                }
                .groupBy {
                    Instant.ofEpochSecond(it.logDateTimestamp)
                        .atZone(ZoneId.systemDefault())
                        .toLocalDate()
                }
                .mapValues { (_, dailyLogs) ->
                    dailyLogs.distinctBy { it.habitId }.count()
                }
        }.catch { e ->
            if (e is FirebaseFirestoreException) {
                _uiState.update { it.copy(error = "Habit Data Error: ${e.message}") }
            }
            emit(emptyMap())
        }
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            emptyMap()
        )


    // --- 4. PERSONALIZED TIP Logic (Now uses combined data) ---
    val personalizedTip: StateFlow<String> = combine(moodDataState, sleepDataState) { moodLogs, sleepLogs ->
        if (moodLogs.size < 3 || sleepLogs.size < 3) {
            "Keep logging your mood and sleep! More data leads to better insights."
        } else {
            val averageMood = moodLogs.map { it.rating }.average()
            val averageSleepQuality = sleepLogs.map { it.quality }.average()
            val averageSleepDuration = sleepLogs.map { calculateDurationInHours(it) }.average()

            when {
                averageMood > 4.0 && averageSleepQuality > 4.0 -> "Your wellness metrics are outstanding! Maintain this positive momentum."
                averageMood < 3.0 -> "Your average mood is low. Focus on increasing your sleep to ${String.format("%.1f", 7.5)} hours or more."
                averageSleepDuration < 6.5 -> "You are averaging less than 6.5 hours of sleep. Prioritize consistent bedtime for better energy."
                else -> "A stable week! Look at your habit tracker for opportunities to introduce a new positive routine."
            }
        }
    }
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            "Loading your personalized insights..."
        )

    // --- Initialization and Chart Update ---
    init {
        // Mood Chart Update
        viewModelScope.launch {
            moodDataState.collect { logs ->
                val entries = logs.mapIndexed { index, log -> entryOf(index, log.rating) }
                moodChartEntryModelProducer.setEntries(entries)
            }
        }

        // Sleep Chart Update
        viewModelScope.launch {
            sleepDataState.collect { logs ->
                val entries = logs.mapIndexed { index, log -> entryOf(index, calculateDurationInHours(log)) }
                sleepChartEntryModelProducer.setEntries(entries)
            }
        }

        // Habit Chart Update
        viewModelScope.launch {
            dailyHabitCompletionCount.collect { dailyCounts ->
                val last7Days = (0..6).map { LocalDate.now().minusDays(it.toLong()) }.reversed()
                val entries = last7Days.mapIndexed { index, date ->
                    val count = dailyCounts[date] ?: 0
                    entryOf(index, count)
                }
                habitChartEntryModelProducer.setEntries(entries)
                _uiState.update { it.copy(isLoading = false) } // Data loaded successfully
            }
        }
    }

    // Helper to calculate sleep duration in hours (same as previous step)
    private fun calculateDurationInHours(log: SleepLog): Float {
        val bed = Instant.ofEpochSecond(log.bedtimeTimestamp).atZone(ZoneId.systemDefault()).toLocalTime()
        val wake = Instant.ofEpochSecond(log.wakeUpTimestamp).atZone(ZoneId.systemDefault()).toLocalTime()

        val bedMinutes = bed.hour * 60 + bed.minute
        val wakeMinutes = wake.hour * 60 + wake.minute

        val durationMinutes = if (wakeMinutes > bedMinutes) {
            wakeMinutes - bedMinutes
        } else {
            (24 * 60 - bedMinutes) + wakeMinutes
        }

        return durationMinutes / 60f
    }

    // Function to generate chart labels (remains the same)
    fun getMoodChartLabel(index: Float, logs: List<MoodLog>): String {
        val logIndex = index.toInt()
        if (logIndex < 0 || logIndex >= logs.size) return ""
        return Instant.ofEpochSecond(logs[logIndex].timestamp)
            .atZone(ZoneId.systemDefault())
            .format(dateFormatter)
    }

    fun getSleepChartLabel(index: Float, logs: List<SleepLog>): String {
        val logIndex = index.toInt()
        if (logIndex < 0 || logIndex >= logs.size) return ""
        return Instant.ofEpochSecond(logs[logIndex].dateTimestamp)
            .atZone(ZoneId.systemDefault())
            .format(dateFormatter)
    }

    fun getHabitChartLabel(index: Float): String {
        val last7Days = (0..6).map { LocalDate.now().minusDays(it.toLong()) }.reversed()
        val logIndex = index.toInt()
        if (logIndex < 0 || logIndex >= last7Days.size) return ""
        return last7Days[logIndex].format(dateFormatter)
    }
}

data class InsightsUiState(
    val isLoading: Boolean = true,
    val error: String? = null
)

// ViewModel Factory (remains the same)
class InsightsViewModelFactory(private val repository: MentalHealthRepository) :
    androidx.lifecycle.ViewModelProvider.Factory {
    // ... existing implementation ...
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(InsightsViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return InsightsViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}