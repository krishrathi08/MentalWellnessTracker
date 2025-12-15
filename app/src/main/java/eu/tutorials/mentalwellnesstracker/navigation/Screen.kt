package com.example.mentalwellnesstracker.ui.navigation

sealed class Screen(val route: String) {
    data object Home : Screen("home")
    data object LogMood : Screen("log_mood")
    data object LogSleep : Screen("log_sleep")
    data object Insights : Screen("insights")
    data object Journal : Screen("journal")
    data object Settings : Screen("settings")
    data object Login : Screen("login")
    data object SignUp : Screen("sign_up")
    data object HabitTracker : Screen("habit_tracker")
}