package com.example.mentalwellnesstracker.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.mentalwellnesstracker.data.repository.MentalHealthRepository
import com.example.mentalwellnesstracker.ui.viewmodel.LogMoodViewModel

// We use a custom factory to inject the repository into the ViewModel
class LogMoodViewModelFactory(private val repository: MentalHealthRepository) :
    androidx.lifecycle.ViewModelProvider.Factory {
    override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(LogMoodViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return LogMoodViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LogMoodScreen(navController: NavController, repository: MentalHealthRepository) {
    // Instantiate ViewModel using the custom Factory
    val viewModel: LogMoodViewModel = viewModel(
        factory = LogMoodViewModelFactory(repository)
    )
    val snackbarHostState = remember { SnackbarHostState() }
    val state by viewModel.uiState.collectAsState()

    // Effect to navigate back after saving the log
    LaunchedEffect(state.isSaved) {
        if (state.isSaved) {
            snackbarHostState.showSnackbar("Mood log saved successfully!")
            navController.popBackStack()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("How are you feeling?") }) },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // --- 1. Mood Rating Selection ---
            Text("Select your mood:", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(16.dp))

            MoodRatingSelector(
                selectedRating = state.selectedRating,
                onRatingSelected = viewModel::updateRating
            )

            Spacer(modifier = Modifier.height(32.dp))

            // --- 2. Reflection Input ---
            OutlinedTextField(
                value = state.reflectionText,
                onValueChange = viewModel::updateReflection,
                label = { Text("Optional: Write a reflection") },
                placeholder = { Text("What happened today?") },
                modifier = Modifier.fillMaxWidth().height(150.dp)
            )

            Spacer(modifier = Modifier.weight(1f)) // Pushes button to bottom

            // --- 3. Save Button ---
            Button(
                onClick = viewModel::saveMoodLog,
                enabled = state.selectedRating != null,
                modifier = Modifier.fillMaxWidth().height(50.dp)
            ) {
                Text("Save Mood Log")
            }
        }
    }
}

// Helper Composable for Mood Rating selection (using emojis for simplicity)
@Composable
fun MoodRatingSelector(selectedRating: Int?, onRatingSelected: (Int) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        val moods = mapOf(
            1 to "😔 Awful",
            2 to "😞 Bad",
            3 to "😐 Neutral",
            4 to "🙂 Good",
            5 to "😄 Excellent"
        )

        moods.forEach { (rating, emoji) ->
            // Use a clickable box or IconButton for better tap targets
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                IconButton(
                    onClick = { onRatingSelected(rating) },
                    modifier = Modifier.size(64.dp)
                ) {
                    Text(
                        text = emoji.substring(0, 2), // Just the emoji
                        style = MaterialTheme.typography.headlineLarge,
                        color = if (selectedRating == rating) MaterialTheme.colorScheme.primary else LocalContentColor.current
                    )
                }
                Text(
                    text = emoji.substring(3), // Just the label
                    style = MaterialTheme.typography.bodySmall,
                    color = if (selectedRating == rating) MaterialTheme.colorScheme.primary else LocalContentColor.current
                )
            }
        }
    }
}