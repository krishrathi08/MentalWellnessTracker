package com.example.mentalwellnesstracker.ui.screens

import android.app.TimePickerDialog
import android.content.Context
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.mentalwellnesstracker.data.repository.MentalHealthRepository
import com.example.mentalwellnesstracker.ui.viewmodel.LogSleepViewModel
import com.example.mentalwellnesstracker.ui.viewmodel.LogSleepViewModelFactory
import java.time.LocalTime
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LogSleepScreen(navController: NavController, repository: MentalHealthRepository) {
    val viewModel: LogSleepViewModel = viewModel(
        factory = LogSleepViewModelFactory(repository)
    )
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val timeFormatter = remember { DateTimeFormatter.ofPattern("h:mm a") }

    LaunchedEffect(state.isSaved) {
        if (state.isSaved) {
            navController.popBackStack()
        }
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Log Your Sleep") }) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // --- Bedtime Selector (Simulated) ---
            Text("When did you go to bed?", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(8.dp))
            TimeInputButton(
                context = context,
                selectedTime = state.bedtime,
                label = "Select Bedtime"
            ) { newTime ->
                viewModel.updateBedtime(newTime)
            }

            Spacer(modifier = Modifier.height(24.dp))

            // --- Wake Up Time Selector (Simulated) ---
            Text("When did you wake up?", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(8.dp))
            TimeInputButton(
                context = context,
                selectedTime = state.wakeUpTime,
                label = "Select Wake Up Time"
            ) { newTime ->
                viewModel.updateWakeUpTime(newTime)
            }

            Spacer(modifier = Modifier.height(24.dp))

            // --- Sleep Quality Selector ---
            Text("How would you rate the quality?", style = MaterialTheme.typography.titleMedium)
            SleepQualitySelector(
                selectedQuality = state.selectedQuality,
                onQualitySelected = viewModel::updateQuality
            )

            Spacer(modifier = Modifier.weight(1f))

            // --- Save Button ---
            Button(
                onClick = viewModel::saveSleepLog,
                enabled = state.bedtime != null && state.wakeUpTime != null && state.selectedQuality != null,
                modifier = Modifier.fillMaxWidth().height(50.dp)
            ) {
                Text("Save Sleep Log")
            }
        }
    }
}

@Composable
fun TimeInputButton(
    context: Context,
    selectedTime: LocalTime?,
    label: String,
    onTimeSelected: (LocalTime) -> Unit
) {
    val timeFormatter = remember { DateTimeFormatter.ofPattern("h:mm a") }

    // Default to current time for picker if no time is selected
    val initialTime = selectedTime ?: LocalTime.now()

    val timePickerDialog = TimePickerDialog(
        context,
        { _, hour: Int, minute: Int ->
            onTimeSelected(LocalTime.of(hour, minute))
        },
        initialTime.hour,
        initialTime.minute,
        false // Use 12-hour format
    )

    Button(onClick = { timePickerDialog.show() }) {
        Text(selectedTime?.format(timeFormatter) ?: label)
    }
}

// Reusable quality selector (similar to Mood)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SleepQualitySelector(selectedQuality: Int?, onQualitySelected: (Int) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        val qualities = mapOf(
            1 to "😴 Low",
            3 to "😐 Fair",
            5 to "✨ High"
        )

        qualities.forEach { (rating, label) ->
            FilterChip(
                selected = selectedQuality == rating,
                onClick = { onQualitySelected(rating) },
                label = { Text(label) }
            )
        }
    }
}