package com.example.presentation.navigation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.FiberManualRecord
import androidx.compose.material.icons.filled.Gesture
import androidx.compose.material.icons.filled.PlaylistAddCheck
import androidx.compose.material.icons.filled.RadioButtonChecked
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.domain.models.AutomationMode
import com.example.presentation.screens.AutoSwipeScreen
import com.example.presentation.screens.DashboardScreen
import com.example.presentation.screens.MacroManagerScreen
import com.example.presentation.screens.MultiTargetScreen
import com.example.presentation.screens.SettingsScreen
import com.example.presentation.screens.SingleTargetScreen
import com.example.presentation.screens.StatisticsScreen
import com.example.presentation.viewmodel.AutomationViewModel
import com.example.presentation.viewmodel.MacroViewModel
import com.example.presentation.viewmodel.SettingsViewModel
import com.example.presentation.viewmodel.StatisticsViewModel

data class BottomNavItem(
    val screen: Screen,
    val icon: ImageVector,
    val label: String
)

@Composable
fun AppNavigation(
    automationViewModel: AutomationViewModel,
    macroViewModel: MacroViewModel,
    statisticsViewModel: StatisticsViewModel,
    settingsViewModel: SettingsViewModel,
    navController: NavHostController = rememberNavController(),
    modifier: Modifier = Modifier
) {
    val navItems = listOf(
        BottomNavItem(Screen.Dashboard, Icons.Default.Dashboard, "Home"),
        BottomNavItem(Screen.Config, Icons.Default.RadioButtonChecked, "Single"),
        BottomNavItem(Screen.Targets, Icons.Default.PlaylistAddCheck, "Multi"),
        BottomNavItem(Screen.Swipe, Icons.Default.Gesture, "Swipe"),
        BottomNavItem(Screen.Macros, Icons.Default.FiberManualRecord, "Macro"),
        BottomNavItem(Screen.Statistics, Icons.Default.Speed, "Stats"),
        BottomNavItem(Screen.Settings, Icons.Default.Settings, "Settings")
    )

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    Scaffold(
        modifier = modifier.fillMaxSize(),
        bottomBar = {
            NavigationBar(
                modifier = Modifier.navigationBarsPadding(),
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 4.dp
            ) {
                navItems.forEach { item ->
                    val selected = currentRoute == item.screen.route
                    NavigationBarItem(
                        selected = selected,
                        onClick = {
                            if (currentRoute != item.screen.route) {
                                navController.navigate(item.screen.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        },
                        icon = {
                            Icon(
                                imageVector = item.icon,
                                contentDescription = item.label
                            )
                        },
                        label = {
                            Text(
                                text = item.label,
                                fontSize = 10.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.primary,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Dashboard.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Dashboard.route) {
                DashboardScreen(
                    viewModel = automationViewModel,
                    onNavigateToMode = { mode ->
                        automationViewModel.setMode(mode)
                        when (mode) {
                            AutomationMode.SINGLE, AutomationMode.LONG_PRESS -> navController.navigate(Screen.Config.route)
                            AutomationMode.MULTI -> navController.navigate(Screen.Targets.route)
                            AutomationMode.SWIPE -> navController.navigate(Screen.Swipe.route)
                            AutomationMode.MACRO -> navController.navigate(Screen.Macros.route)
                        }
                    }
                )
            }

            composable(Screen.Config.route) {
                SingleTargetScreen(viewModel = automationViewModel)
            }

            composable(Screen.Targets.route) {
                MultiTargetScreen(viewModel = automationViewModel)
            }

            composable(Screen.Swipe.route) {
                AutoSwipeScreen(viewModel = automationViewModel)
            }

            composable(Screen.Macros.route) {
                MacroManagerScreen(viewModel = macroViewModel)
            }

            composable(Screen.Statistics.route) {
                StatisticsScreen(viewModel = statisticsViewModel)
            }

            composable(Screen.Settings.route) {
                SettingsScreen(viewModel = settingsViewModel)
            }
        }
    }
}
