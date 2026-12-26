package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.presentation.navigation.AppNavigation
import com.example.presentation.viewmodel.AutomationViewModel
import com.example.presentation.viewmodel.AutomationViewModelFactory
import com.example.presentation.viewmodel.MacroViewModel
import com.example.presentation.viewmodel.MacroViewModelFactory
import com.example.presentation.viewmodel.SettingsViewModel
import com.example.presentation.viewmodel.SettingsViewModelFactory
import com.example.presentation.viewmodel.StatisticsViewModel
import com.example.presentation.viewmodel.StatisticsViewModelFactory
import com.example.ui.theme.AutoTapProTheme

class MainActivity : ComponentActivity() {

    private val automationViewModel: AutomationViewModel by viewModels {
        val app = application as AutoTapApplication
        AutomationViewModelFactory(app.repository, this)
    }

    private val macroViewModel: MacroViewModel by viewModels {
        val app = application as AutoTapApplication
        MacroViewModelFactory(app.repository)
    }

    private val statisticsViewModel: StatisticsViewModel by viewModels {
        val app = application as AutoTapApplication
        StatisticsViewModelFactory(app.repository)
    }

    private val settingsViewModel: SettingsViewModel by viewModels {
        val app = application as AutoTapApplication
        SettingsViewModelFactory(app.preferencesManager)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val userPrefs by settingsViewModel.preferences.collectAsStateWithLifecycle()

            AutoTapProTheme(
                themeOption = userPrefs.theme,
                fontOption = userPrefs.font
            ) {
                Surface(modifier = Modifier.fillMaxSize()) {
                    AppNavigation(
                        automationViewModel = automationViewModel,
                        macroViewModel = macroViewModel,
                        statisticsViewModel = statisticsViewModel,
                        settingsViewModel = settingsViewModel
                    )
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        automationViewModel.refreshPermissions()
    }
}
