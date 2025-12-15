package com.example.mentalwellnesstracker.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.mentalwellnesstracker.data.repository.MentalHealthRepository
import com.example.mentalwellnesstracker.ui.viewmodel.JournalViewModel
import java.time.format.DateTimeFormatter
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun JournalScreen(navController: NavController, repository: MentalHealthRepository) {
    // Get the application context for the AndroidViewModel
    val viewModel: JournalViewModel = viewModel()
    val state by viewModel.uiState.collectAsState()

    // Show feedback after saving
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.isSaved) {
        if (state.isSaved) {
            snackbarHostState.showSnackbar("Journal entry saved and encrypted.")
            // Reset the save state
            viewModel.updateContent(state.content)
        }
    }

    // Since we removed the Scaffold in Step 14, we need to wrap the content in a main container
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = state.currentDate.format(DateTimeFormatter.ofPattern("EEEE, MMMM d, yyyy")),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = state.content,
            onValueChange = viewModel::updateContent,
            label = { Text("What's on your mind today?") },
            placeholder = { Text("Start writing here...") },
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            shape = MaterialTheme.shapes.medium
        )

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = viewModel::saveJournalEntry,
            enabled = state.content.isNotBlank(),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
        ) {
            Text("Save Entry & Encrypt")
        }
    }
}