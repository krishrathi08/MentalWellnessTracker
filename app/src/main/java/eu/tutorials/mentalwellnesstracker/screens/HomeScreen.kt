package com.example.mentalwellnesstracker.ui.screens

import android.R.attr.padding
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.material.icons.filled.List
import androidx.navigation.NavController
import com.example.mentalwellnesstracker.data.repository.MentalHealthRepository
import com.example.mentalwellnesstracker.ui.navigation.Screen
import com.example.mentalwellnesstracker.ui.viewmodel.HomeViewModel
import com.example.mentalwellnesstracker.ui.viewmodel.HomeViewModelFactory
import java.time.format.DateTimeFormatter
import java.time.Instant
import java.time.ZoneId

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(navController: NavController, repository: MentalHealthRepository) {
    val viewModel: HomeViewModel = viewModel(
        factory = HomeViewModelFactory(repository)
    )
    val todayMoodLog by viewModel.todayMoodLog.collectAsState()
    val dateFormatter = DateTimeFormatter.ofPattern("EEEE, MMM d")

    Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            // --- Date and Welcome ---
            Text(
                "Hello!",
                style = MaterialTheme.typography.headlineMedium
            )
            Text(
                "Today is ${dateFormatter.format(java.time.LocalDate.now())}",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(24.dp))

            MoodSummaryCard(todayMoodLog = todayMoodLog) {
                navController.navigate(Screen.LogMood.route)
            }

            Spacer(modifier = Modifier.height(24.dp))

            // --- Quick Log Buttons ---
            Text("Quick Actions", style = MaterialTheme.typography.titleLarge)
            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Button for Mood Log
                ActionCard(
                    title = "Log Mood",
                    icon = Icons.Default.Add,
                    onClick = { navController.navigate(Screen.LogMood.route) },
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(16.dp))
                // Placeholder for Sleep/Habit Log
                ActionCard(
                    title = "Log Sleep",
                    icon = Icons.Filled.List,
                    onClick = { navController.navigate(Screen.LogSleep.route) }, // <-- Now navigates
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(16.dp))

                ActionCard(
                    title = "Track Habits",
                    icon = Icons.Default.Checklist, // Use Icons.Default.Checklist or another available icon
                    onClick = { navController.navigate(Screen.HabitTracker.route) },
                    modifier = Modifier.weight(1f)
                )
            }
    }
}

@Composable
fun MoodSummaryCard(todayMoodLog: com.example.mentalwellnesstracker.data.model.MoodLog?, onLogClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Your Mood Today", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(8.dp))

            if (todayMoodLog != null) {
                // Conversion from Long timestamp to formatted time string
                val localDateTime = Instant.ofEpochSecond(todayMoodLog.timestamp)
                    .atZone(ZoneId.systemDefault())
                    .toLocalDateTime()

                val formattedTime = localDateTime.format(DateTimeFormatter.ofPattern("h:mm a"))

                val emojiMap = mapOf(
                    1 to "😔",
                    2 to "😞",
                    3 to "😐",
                    4 to "🙂",
                    5 to "😄"
                )
                val moodText = emojiMap[todayMoodLog.rating] ?: "—"

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = moodText, style = MaterialTheme.typography.headlineLarge)
                    Spacer(modifier = Modifier.width(16.dp))
                    Text(
                        text = "Logged at $formattedTime", // Use the converted time
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
                // ... (rest of the card content remains the same)

            } else {
                Text("You haven't logged your mood yet.", style = MaterialTheme.typography.bodyMedium)
                Spacer(modifier = Modifier.height(8.dp))
                Button(onClick = onLogClick) {
                    Text("Log Now")
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ActionCard(title: String, icon: androidx.compose.ui.graphics.vector.ImageVector, onClick: () -> Unit, modifier: Modifier = Modifier) {
    OutlinedCard(
        onClick = onClick,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(16.dp).fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(32.dp))
            Spacer(modifier = Modifier.height(8.dp))
            Text(title, style = MaterialTheme.typography.titleSmall)
        }
    }
}