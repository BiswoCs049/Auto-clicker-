package com.example.presentation.navigation

sealed class Screen(val route: String, val title: String) {
    object Dashboard : Screen("dashboard", "Dashboard")
    object Config : Screen("config", "Config")
    object Targets : Screen("targets", "Multi-Target")
    object Swipe : Screen("swipe", "Auto Swipe")
    object Macros : Screen("macros", "Macros")
    object Statistics : Screen("statistics", "Stats")
    object Settings : Screen("settings", "Settings")
}
