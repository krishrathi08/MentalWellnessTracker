package com.example.mentalwellnesstracker.data.repository

import com.example.mentalwellnesstracker.data.model.Habit
import com.example.mentalwellnesstracker.data.model.HabitLog
import com.example.mentalwellnesstracker.data.model.MoodLog
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import com.example.mentalwellnesstracker.data.model.SleepLog
import java.time.LocalDate
import java.time.ZoneOffset


class MentalHealthRepository(
    private val firestore: FirebaseFirestore,
    private val auth: FirebaseAuth
) {
    // Base path to the user's data collection
    private val userId: String
        get() = auth.currentUser?.uid ?: throw IllegalStateException("User not logged in.")

    private fun getMoodCollection() = firestore
        .collection("users")
        .document(userId)
        .collection("mood_logs")

    suspend fun saveMoodLog(moodLog: MoodLog) {
        getMoodCollection().add(moodLog).await()
    }

    private fun getSleepCollection() = firestore
        .collection("users")
        .document(userId)
        .collection("sleep_logs")

    suspend fun saveSleepLog(sleepLog: SleepLog) {
        getSleepCollection().add(sleepLog).await()
    }
    fun getAllMoodLogs(): Flow<List<MoodLog>> = callbackFlow {
        val listener = getMoodCollection()
            // Order logs by timestamp descending
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error) // Close flow on error
                    return@addSnapshotListener
                }

                // Map Firestore documents to MoodLog data class
                val moodLogs = snapshot?.toObjects(MoodLog::class.java) ?: emptyList()
                trySend(moodLogs)
            }

        // Must be called when the flow is closed
        awaitClose { listener.remove() }
    }

    fun getAllSleepLogs(): Flow<List<SleepLog>> = callbackFlow {
        val listener = getSleepCollection()
            .orderBy("wakeUpTimestamp", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }

                val sleepLogs = snapshot?.toObjects(SleepLog::class.java) ?: emptyList()
                trySend(sleepLogs)
            }

        awaitClose { listener.remove() }
    }

    private fun getHabitDefinitionCollection() = firestore
        .collection("users")
        .document(userId)
        .collection("habits")

    suspend fun addHabit(habit: Habit) {
        getHabitDefinitionCollection().add(habit).await()
    }

    fun getAllHabits(): Flow<List<Habit>> = callbackFlow {
        val listener = getHabitDefinitionCollection()
            .orderBy("creationTimestamp", Query.Direction.ASCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val habits = snapshot?.toObjects(Habit::class.java) ?: emptyList()
                trySend(habits)
            }
        awaitClose { listener.remove() }
    }

// --- Habit Log Operations ---

    private fun getHabitLogCollection() = firestore
        .collection("users")
        .document(userId)
        .collection("habit_logs")

    suspend fun saveHabitLog(log: HabitLog) {
        // For habit logs, we might want to check if one exists for the day/habit combination
        // and use set() instead of add() to update it. For simplicity, we use add() for now.
        getHabitLogCollection().add(log).await()
    }

    fun getHabitsForDay(date: LocalDate): Flow<List<HabitLog>> = callbackFlow {
        val startOfDay = date.atStartOfDay().toEpochSecond(ZoneOffset.UTC)
        val endOfDay = date.plusDays(1).atStartOfDay().toEpochSecond(ZoneOffset.UTC)

        val listener = getHabitLogCollection()
            .whereGreaterThanOrEqualTo("logDateTimestamp", startOfDay)
            .whereLessThan("logDateTimestamp", endOfDay)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val logs = snapshot?.toObjects(HabitLog::class.java) ?: emptyList()
                trySend(logs)
            }
        awaitClose { listener.remove() }
    }

    fun getAllHabitLogs(): Flow<List<HabitLog>> = callbackFlow {
        val listener = getHabitLogCollection()
            .orderBy("logDateTimestamp", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }

                // Map Firestore documents to HabitLog data class
                val logs = snapshot?.toObjects(HabitLog::class.java) ?: emptyList()
                trySend(logs)
            }

        awaitClose { listener.remove() }
    }
}