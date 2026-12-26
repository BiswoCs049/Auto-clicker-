package com.example.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.preferences.FontOption
import com.example.data.preferences.OverlaySize
import com.example.data.preferences.PreferencesManager
import com.example.data.preferences.ThemeOption
import com.example.data.preferences.UserPreferences
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel(
    private val preferencesManager: PreferencesManager
) : ViewModel() {

    val preferences: StateFlow<UserPreferences> = preferencesManager.userPreferencesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UserPreferences())

    fun selectTheme(theme: ThemeOption) {
        viewModelScope.launch {
            preferencesManager.updateTheme(theme)
        }
    }

    fun selectFont(font: FontOption) {
        viewModelScope.launch {
            preferencesManager.updateFont(font)
        }
    }

    fun selectOverlaySize(size: OverlaySize) {
        viewModelScope.launch {
            preferencesManager.updateOverlaySize(size)
        }
    }

    fun toggleClickSound(enabled: Boolean) {
        viewModelScope.launch {
            preferencesManager.updateClickSound(enabled)
        }
    }

    fun toggleVibration(enabled: Boolean) {
        viewModelScope.launch {
            preferencesManager.updateVibration(enabled)
        }
    }

    fun setDefaultInterval(interval: Long) {
        viewModelScope.launch {
            preferencesManager.updateDefaultInterval(interval)
        }
    }

    fun setDefaultDuration(duration: Long) {
        viewModelScope.launch {
            preferencesManager.updateDefaultDuration(duration)
        }
    }

    fun toggleShowCoordinates(show: Boolean) {
        viewModelScope.launch {
            preferencesManager.updateShowCoordinates(show)
        }
    }

    fun setPanelAlpha(alpha: Float) {
        viewModelScope.launch {
            preferencesManager.updatePanelAlpha(alpha)
        }
    }
}

class SettingsViewModelFactory(
    private val preferencesManager: PreferencesManager
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return SettingsViewModel(preferencesManager) as T
    }
}
