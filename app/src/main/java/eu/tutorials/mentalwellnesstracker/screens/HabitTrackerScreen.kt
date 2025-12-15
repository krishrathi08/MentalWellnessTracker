package com.example.mentalwellnesstracker.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.mentalwellnesstracker.data.model.Habit
import com.example.mentalwellnesstracker.data.repository.MentalHealthRepository
import com.example.mentalwellnesstracker.ui.viewmodel.HabitProgressItem
import com.example.mentalwellnesstracker.ui.viewmodel.HabitTrackerViewModel
import com.example.mentalwellnesstracker.ui.viewmodel.HabitTrackerViewModelFactory

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HabitTrackerScreen(navController: NavController, repository: MentalHealthRepository) {

    val viewModel: HabitTrackerViewModel = viewModel(
        factory = HabitTrackerViewModelFactory(repository)
    )
    val habitProgressList by viewModel.habitTrackerState.collectAsState()

    var showAddDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Daily Habit Tracker") }) },
        floatingActionButton = {
            FloatingActionButton(onClick = { showAddDialog = true }) {
                Icon(Icons.Filled.Add, contentDescription = "Add Habit")
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (habitProgressList.isEmpty()) {
                item {
                    EmptyHabitList(onAddHabit = { showAddDialog = true })
                }
            }

            items(habitProgressList) { item ->
                HabitItem(
                    progressItem = item,
                    onToggle = {
                        viewModel.updateHabitProgress(
                            item.habit,
                            if (item.isCompleted) 0 else item.habit.targetValue
                        )
                    },
                    onQuantityUpdate = { newValue ->
                        viewModel.updateHabitProgress(item.habit, newValue)
                    }
                )
            }
        }
    }

    if (showAddDialog) {
        AddHabitDialog(
            onDismiss = { showAddDialog = false },
            onAdd = { name ->
                viewModel.addNewHabit(name)
                showAddDialog = false
            }
        )
    }
}

@Composable
fun HabitItem(
    progressItem: HabitProgressItem,
    onToggle: () -> Unit,
    onQuantityUpdate: (Int) -> Unit
) {
    val habit: Habit = progressItem.habit
    val isBinary = habit.type == "binary"

    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = habit.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = if (progressItem.isCompleted)
                        MaterialTheme.colorScheme.primary
                    else
                        LocalContentColor.current
                )

                if (isBinary) {
                    // Checkbox handles the toggle
                    Checkbox(
                        checked = progressItem.isCompleted,
                        onCheckedChange = { onToggle() }
                    )
                }
            }

            if (!isBinary) {
                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    "Target: ${habit.targetValue} units",
                    style = MaterialTheme.typography.bodySmall
                )

                LinearProgressIndicator(
                    progress = (progressItem.currentValue.toFloat() /
                            habit.targetValue.toFloat()).coerceIn(0f, 1f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    color = if (progressItem.isCompleted)
                        MaterialTheme.colorScheme.primary
                    else
                        MaterialTheme.colorScheme.secondary
                )

                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        "Logged: ${progressItem.currentValue}",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text(
                        if (progressItem.isCompleted) "Goal Met!" else "Keep Going",
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Button(
                    onClick = { onQuantityUpdate(progressItem.currentValue + 1) },
                    enabled = progressItem.currentValue < habit.targetValue
                ) {
                    Text("Add Unit")
                }
            }
        }
    }
}

@Composable
fun AddHabitDialog(
    onDismiss: () -> Unit,
    onAdd: (String) -> Unit
) {
    var habitName by remember { mutableStateOf("") }
    var targetValue by remember { mutableStateOf("1") }
    var habitType by remember { mutableStateOf("binary") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add New Habit") },
        text = {
            Column {
                OutlinedTextField(
                    value = habitName,
                    onValueChange = { habitName = it },
                    label = { Text("Habit Name") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(Modifier.height(8.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Type:", modifier = Modifier.padding(end = 8.dp))
                    RadioButton(
                        selected = habitType == "binary",
                        onClick = {
                            habitType = "binary"
                            targetValue = "1"
                        }
                    )
                    Text("Binary")
                    Spacer(Modifier.width(16.dp))
                    RadioButton(
                        selected = habitType == "quantity",
                        onClick = { habitType = "quantity" }
                    )
                    Text("Quantity")
                }

                if (habitType == "quantity") {
                    OutlinedTextField(
                        value = targetValue,
                        onValueChange = { value ->
                            targetValue = value.filter { it.isDigit() }
                        },
                        label = { Text("Target Quantity (e.g., 8, 30)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp)
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onAdd(habitName) },
                enabled = habitName.isNotBlank() &&
                        (habitType == "binary" || (targetValue.toIntOrNull() ?: 0) > 0)
            ) {
                Text("Add")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
fun EmptyHabitList(onAddHabit: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("No habits tracked yet!", style = MaterialTheme.typography.titleLarge)
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            "Define your first habit to start improving your wellness.",
            style = MaterialTheme.typography.bodyMedium
        )
        Spacer(modifier = Modifier.height(16.dp))
        Button(onClick = onAddHabit) {
            Text("Create Habit")
        }
    }
}

