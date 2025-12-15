package com.example.mentalwellnesstracker.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.toArgb
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.mentalwellnesstracker.data.model.MoodLog
import com.example.mentalwellnesstracker.data.model.SleepLog
import com.example.mentalwellnesstracker.data.repository.MentalHealthRepository
import com.example.mentalwellnesstracker.ui.viewmodel.InsightsViewModel
import com.example.mentalwellnesstracker.ui.viewmodel.InsightsViewModelFactory
import com.patrykandpatryk.vico.compose.axis.horizontal.rememberBottomAxis
import com.patrykandpatryk.vico.compose.axis.vertical.rememberStartAxis
import com.patrykandpatryk.vico.compose.chart.Chart
import com.patrykandpatryk.vico.compose.chart.column.columnChart
import com.patrykandpatryk.vico.compose.chart.line.lineChart
import com.patrykandpatryk.vico.compose.component.textComponent
import com.patrykandpatryk.vico.core.component.text.textComponent
import com.patrykandpatryk.vico.core.entry.ChartEntryModelProducer

@Composable
fun InsightsScreen(navController: NavController, repository: MentalHealthRepository) {
    val viewModel: InsightsViewModel = viewModel(
        factory = InsightsViewModelFactory(repository)
    )
    val moodLogs by viewModel.moodDataState.collectAsState()
    val sleepLogs by viewModel.sleepDataState.collectAsState()
    val tipText by viewModel.personalizedTip.collectAsState()
    val uiState by viewModel.uiState.collectAsState()

    // --- Loading and Error State Handling ---
    if (uiState.isLoading) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }
        return
    }

    if (uiState.error != null) {
        Text(
            text = "Error loading insights: ${uiState.error}",
            color = MaterialTheme.colorScheme.error,
            modifier = Modifier.padding(16.dp)
        )
        return
    }

    // --- Main Content ---
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                "Your Wellness Trends",
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.padding(bottom = 8.dp)
            )
        }

        item {
            // --- 1. Mood Trend Chart (Line Chart) ---
            MoodTrendChartCard(
                modelProducer = viewModel.moodChartEntryModelProducer,
                moodLogs = moodLogs,
                labelGenerator = viewModel::getMoodChartLabel
            )
        }

        item {
            // --- 2. Personalized Tip (Dynamic) ---
            InsightsCard(title = "Personalized Tip") {
                Text(
                    tipText,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }

        item {
            // --- 3. Sleep Duration Chart (Bar Chart) ---
            SleepTrendChartCard(
                modelProducer = viewModel.sleepChartEntryModelProducer,
                sleepLogs = sleepLogs,
                labelGenerator = viewModel::getSleepChartLabel
            )
        }

        item {
            // --- 4. Habit Completion Chart (Bar Chart) ---
            HabitCompletionChartCard(
                modelProducer = viewModel.habitChartEntryModelProducer,
                labelGenerator = viewModel::getHabitChartLabel
            )
        }
    }
}

// --- Helper Composables ---

@Composable
fun MoodTrendChartCard(
    modelProducer: ChartEntryModelProducer,
    moodLogs: List<MoodLog>,
    labelGenerator: (Float, List<MoodLog>) -> String
) {
    InsightsCard(title = "Mood Trends (Last 7 Logs)") {
        Chart(
            chart = lineChart(), // default line chart
            chartModelProducer = modelProducer,
            bottomAxis = rememberBottomAxis(
                // 2 parameters only: (Float, ChartValues)
                valueFormatter = { value, _ -> labelGenerator(value, moodLogs) },
                label = textComponent {
                    // expects Int
                    color = MaterialTheme.colorScheme.onSurface.toArgb()
                }
            ),
            startAxis = rememberStartAxis(
                valueFormatter = { value, _ -> value.toInt().toString() },
                title = "Rating (1-5)",
                titleComponent = textComponent {
                    color = MaterialTheme.colorScheme.onSurface.toArgb()
                }
            ),
            modifier = Modifier
                .height(200.dp)
                .fillMaxWidth()
        )
    }
}

@Composable
fun SleepTrendChartCard(
    modelProducer: ChartEntryModelProducer,
    sleepLogs: List<SleepLog>,
    labelGenerator: (Float, List<SleepLog>) -> String
) {
    InsightsCard(title = "Sleep Duration (Last 7 Days)") {
        Chart(
            chart = columnChart(), // default column/bar chart
            chartModelProducer = modelProducer,
            bottomAxis = rememberBottomAxis(
                valueFormatter = { value, _ -> labelGenerator(value, sleepLogs) },
                label = textComponent {
                    color = MaterialTheme.colorScheme.onSurface.toArgb()
                }
            ),
            startAxis = rememberStartAxis(
                valueFormatter = { value, _ -> String.format("%.1f", value) },
                title = "Duration (Hours)",
                titleComponent = textComponent {
                    color = MaterialTheme.colorScheme.onSurface.toArgb()
                }
            ),
            modifier = Modifier
                .height(200.dp)
                .fillMaxWidth()
        )
    }
}

@Composable
fun HabitCompletionChartCard(
    modelProducer: ChartEntryModelProducer,
    labelGenerator: (Float) -> String
) {
    InsightsCard(title = "Habits Completed (Last 7 Days)") {
        Chart(
            chart = columnChart(), // default column/bar chart
            chartModelProducer = modelProducer,
            bottomAxis = rememberBottomAxis(
                valueFormatter = { value, _ -> labelGenerator(value) },
                label = textComponent {
                    color = MaterialTheme.colorScheme.onSurface.toArgb()
                }
            ),
            startAxis = rememberStartAxis(
                valueFormatter = { value, _ -> value.toInt().toString() },
                title = "Habits Completed",
                titleComponent = textComponent {
                    color = MaterialTheme.colorScheme.onSurface.toArgb()
                }
            ),
            modifier = Modifier
                .height(200.dp)
                .fillMaxWidth()
        )
    }
}

@Composable
fun InsightsCard(title: String, content: @Composable () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Divider(Modifier.padding(vertical = 8.dp))
            content()
        }
    }
}
