package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "auto_tap_settings")

class PreferencesManager(private val context: Context) {

    companion object {
        val KEY_THEME = stringPreferencesKey("app_theme")
        val KEY_FONT = stringPreferencesKey("app_font")
        val KEY_OVERLAY_SIZE = stringPreferencesKey("overlay_size")
        val KEY_CLICK_SOUND = booleanPreferencesKey("click_sound")
        val KEY_VIBRATION = booleanPreferencesKey("vibration")
        val KEY_DEFAULT_INTERVAL = longPreferencesKey("default_interval")
        val KEY_DEFAULT_DURATION = longPreferencesKey("default_duration")
        val KEY_SHOW_COORDINATES = booleanPreferencesKey("show_coordinates")
        val KEY_PANEL_ALPHA = floatPreferencesKey("panel_alpha")
        val KEY_HAS_SEEN_ONBOARDING = booleanPreferencesKey("has_seen_onboarding")
    }

    val userPreferencesFlow: Flow<UserPreferences> = context.dataStore.data.map { prefs ->
        UserPreferences(
            theme = try {
                ThemeOption.valueOf(prefs[KEY_THEME] ?: ThemeOption.DARK.name)
            } catch (e: Exception) {
                ThemeOption.DARK
            },
            font = try {
                FontOption.valueOf(prefs[KEY_FONT] ?: FontOption.DEFAULT.name)
            } catch (e: Exception) {
                FontOption.DEFAULT
            },
            overlaySize = try {
                OverlaySize.valueOf(prefs[KEY_OVERLAY_SIZE] ?: OverlaySize.STANDARD.name)
            } catch (e: Exception) {
                OverlaySize.STANDARD
            },
            clickSoundEnabled = prefs[KEY_CLICK_SOUND] ?: false,
            vibrationEnabled = prefs[KEY_VIBRATION] ?: true,
            defaultClickInterval = prefs[KEY_DEFAULT_INTERVAL] ?: 100L,
            defaultClickDuration = prefs[KEY_DEFAULT_DURATION] ?: 50L,
            showCoordinates = prefs[KEY_SHOW_COORDINATES] ?: true,
            floatingPanelAlpha = prefs[KEY_PANEL_ALPHA] ?: 0.92f,
            hasSeenOnboarding = prefs[KEY_HAS_SEEN_ONBOARDING] ?: false
        )
    }

    suspend fun updateTheme(theme: ThemeOption) {
        context.dataStore.edit { it[KEY_THEME] = theme.name }
    }

    suspend fun updateFont(font: FontOption) {
        context.dataStore.edit { it[KEY_FONT] = font.name }
    }

    suspend fun updateOverlaySize(size: OverlaySize) {
        context.dataStore.edit { it[KEY_OVERLAY_SIZE] = size.name }
    }

    suspend fun updateClickSound(enabled: Boolean) {
        context.dataStore.edit { it[KEY_CLICK_SOUND] = enabled }
    }

    suspend fun updateVibration(enabled: Boolean) {
        context.dataStore.edit { it[KEY_VIBRATION] = enabled }
    }

    suspend fun updateDefaultInterval(intervalMs: Long) {
        context.dataStore.edit { it[KEY_DEFAULT_INTERVAL] = intervalMs }
    }

    suspend fun updateDefaultDuration(durationMs: Long) {
        context.dataStore.edit { it[KEY_DEFAULT_DURATION] = durationMs }
    }

    suspend fun updateShowCoordinates(show: Boolean) {
        context.dataStore.edit { it[KEY_SHOW_COORDINATES] = show }
    }

    suspend fun updatePanelAlpha(alpha: Float) {
        context.dataStore.edit { it[KEY_PANEL_ALPHA] = alpha }
    }

    suspend fun setOnboardingSeen(seen: Boolean) {
        context.dataStore.edit { it[KEY_HAS_SEEN_ONBOARDING] = seen }
    }
}
