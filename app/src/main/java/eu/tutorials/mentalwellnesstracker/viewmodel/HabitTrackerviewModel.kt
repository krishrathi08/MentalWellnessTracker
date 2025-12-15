package com.example.mentalwellnesstracker.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mentalwellnesstracker.data.model.Habit
import com.example.mentalwellnesstracker.data.model.HabitLog
import com.example.mentalwellnesstracker.data.repository.MentalHealthRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.ZoneOffset

class HabitTrackerViewModel(private val repository: MentalHealthRepository) : ViewModel() {

    // 1. All habits
    val allHabits: StateFlow<List<Habit>> = repository.getAllHabits().stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )

    // 2. Today's logs
    val todayHabitLogs: StateFlow<List<HabitLog>> =
        repository.getHabitsForDay(LocalDate.now()).stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            emptyList()
        )

    val habitTrackerState: StateFlow<List<HabitProgressItem>> =
        combine(allHabits, todayHabitLogs) { habits, logs ->
            habits.map { habit ->
                val logForHabit = logs.find { it.habitId == habit.id }
                val currentValue = logForHabit?.loggedValue ?: 0
                val isCompleted = currentValue >= habit.targetValue

                HabitProgressItem(
                    habit = habit,
                    isCompleted = isCompleted,
                    currentValue = currentValue
                )
            }
        }.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            emptyList()
        )

    // Saves or updates a habit log when the user completes / updates a habit
    fun updateHabitProgress(habit: Habit, newValue: Int) {
        viewModelScope.launch {
            val log = HabitLog(
                habitId = habit.id,
                logDateTimestamp = LocalDate.now()
                    .atStartOfDay()
                    .toEpochSecond(ZoneOffset.UTC),
                loggedValue = newValue
            )
            repository.saveHabitLog(log)
        }
    }

    fun toggleHabitCompletion(habit: Habit, isCompleted: Boolean) {
        val value = if (isCompleted) habit.targetValue else 0
        updateHabitProgress(habit, value)
    }

    // Placeholder function to add a new habit
    fun addNewHabit(name: String) {
        viewModelScope.launch {
            val newHabit = Habit(
                name = name,
                creationTimestamp = System.currentTimeMillis() / 1000
            )
            repository.addHabit(newHabit)
        }
    }
}

// Data class for the UI to easily display progress
data class HabitProgressItem(
    val habit: Habit,
    val isCompleted: Boolean,
    val currentValue: Int = 0
)

// ViewModel Factory (required for passing the repository dependency)
class HabitTrackerViewModelFactory(private val repository: MentalHealthRepository) :
    androidx.lifecycle.ViewModelProvider.Factory {
    override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(HabitTrackerViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return HabitTrackerViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
