package com.example.mentalwellnesstracker.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.mentalwellnesstracker.data.repository.MentalHealthRepository
import com.example.mentalwellnesstracker.ui.components.BottomNavBar
import com.example.mentalwellnesstracker.ui.screens.*

private val mainDashboardRoutes = listOf(
    Screen.Home.route,
    Screen.Insights.route,
    Screen.Journal.route,
    Screen.Settings.route
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppNavigation(repository: MentalHealthRepository, startDestination: String) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val title = when (currentRoute) {
        Screen.Home.route -> "Dashboard"
        Screen.Insights.route -> "Your Insights"
        Screen.Journal.route -> "Daily Journal"
        Screen.Settings.route -> "App Settings"
        Screen.LogMood.route -> "Log Mood"
        Screen.LogSleep.route -> "Log Sleep"
        Screen.HabitTracker.route -> "Track Habits"
        else -> "Mental Wellness Tracker"
    }

    val showBottomBar = currentRoute in mainDashboardRoutes

    Scaffold(
        topBar = { TopAppBar(title = { Text(title) }) },
        bottomBar = { if (showBottomBar) BottomNavBar(navController = navController) }
    ) { padding ->

        NavHost(
            navController = navController,
            startDestination = startDestination,
            modifier = Modifier.padding(padding)
        ) {
            composable(Screen.Login.route) {
                LoginScreen(navController = navController)
            }
            composable(Screen.SignUp.route) {
                SignUpScreen(navController = navController)
            }

            composable(Screen.Home.route) {
                HomeScreen(navController = navController, repository = repository)
            }
            composable(Screen.Insights.route) {
                InsightsScreen(navController = navController, repository = repository)
            }
            composable(Screen.Journal.route) {
                JournalScreen(navController = navController, repository = repository)
            }
            composable(Screen.Settings.route) {
                SettingsScreen(navController = navController)
            }

            composable(Screen.LogMood.route) {
                LogMoodScreen(navController = navController, repository = repository)
            }
            composable(Screen.LogSleep.route) {
                LogSleepScreen(navController = navController, repository = repository)
            }
            composable(Screen.HabitTracker.route) {
                HabitTrackerScreen(navController = navController, repository = repository)
            }
        }
    }
}