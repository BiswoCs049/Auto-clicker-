package com.example.presentation.viewmodel

import android.content.Context
import android.content.Intent
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.automation.engine.AutomationEngine
import com.example.data.database.entities.AutomationProfile
import com.example.data.repository.AutomationRepository
import com.example.domain.models.ActionType
import com.example.domain.models.AutomationConfig
import com.example.domain.models.AutomationMode
import com.example.domain.models.AutomationStats
import com.example.domain.models.AutomationStatus
import com.example.domain.models.ClickTarget
import com.example.services.FloatingOverlayService
import com.example.utils.AudioHapticHelper
import com.example.utils.PermissionHelper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AutomationViewModel(
    private val repository: AutomationRepository,
    private val context: Context
) : ViewModel() {

    private val engine = AutomationEngine.shared
    private val audioHapticHelper = AudioHapticHelper(context)

    val automationStatus: StateFlow<AutomationStatus> = engine.status
    val automationStats: StateFlow<AutomationStats> = engine.stats
    val clickEvents = engine.clickEvents

    val savedProfiles: StateFlow<List<AutomationProfile>> = repository.allProfiles
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Active configuration state
    private val _currentMode = MutableStateFlow(AutomationMode.SINGLE)
    val currentMode: StateFlow<AutomationMode> = _currentMode.asStateFlow()

    private val _clickIntervalMs = MutableStateFlow(100L)
    val clickIntervalMs: StateFlow<Long> = _clickIntervalMs.asStateFlow()

    private val _clickDurationMs = MutableStateFlow(50L)
    val clickDurationMs: StateFlow<Long> = _clickDurationMs.asStateFlow()

    private val _repeatCount = MutableStateFlow(10)
    val repeatCount: StateFlow<Int> = _repeatCount.asStateFlow()

    private val _isInfinite = MutableStateFlow(true)
    val isInfinite: StateFlow<Boolean> = _isInfinite.asStateFlow()

    private val _randomInterval = MutableStateFlow(false)
    val randomInterval: StateFlow<Boolean> = _randomInterval.asStateFlow()

    private val _randomRadiusPx = MutableStateFlow(0)
    val randomRadiusPx: StateFlow<Int> = _randomRadiusPx.asStateFlow()

    private val _startDelaySeconds = MutableStateFlow(0)
    val startDelaySeconds: StateFlow<Int> = _startDelaySeconds.asStateFlow()

    private val _autoStopMinutes = MutableStateFlow(0)
    val autoStopMinutes: StateFlow<Int> = _autoStopMinutes.asStateFlow()

    private val _speedMultiplier = MutableStateFlow(1.0f)
    val speedMultiplier: StateFlow<Float> = _speedMultiplier.asStateFlow()

    // Targets list
    private val _targets = MutableStateFlow<List<ClickTarget>>(
        listOf(ClickTarget(x = 540f, y = 1100f, order = 1))
    )
    val targets: StateFlow<List<ClickTarget>> = _targets.asStateFlow()

    // Permission checks
    private val _accessibilityGranted = MutableStateFlow(PermissionHelper.isAccessibilityEnabled(context))
    val accessibilityGranted: StateFlow<Boolean> = _accessibilityGranted.asStateFlow()

    private val _overlayGranted = MutableStateFlow(PermissionHelper.canDrawOverlays(context))
    val overlayGranted: StateFlow<Boolean> = _overlayGranted.asStateFlow()

    init {
        // Listen to click events to record session and play audio/haptics
        viewModelScope.launch {
            clickEvents.collect {
                audioHapticHelper.triggerVibration(10)
            }
        }

        viewModelScope.launch {
            automationStatus.collect { status ->
                if (status is AutomationStatus.Completed) {
                    repository.recordSession(
                        profileName = "${_currentMode.value.displayName} Session",
                        mode = _currentMode.value.name,
                        startTime = System.currentTimeMillis() - status.totalDurationMs,
                        endTime = System.currentTimeMillis(),
                        totalClicks = status.totalClicks,
                        totalDurationMs = status.totalDurationMs,
                        status = "COMPLETED"
                    )
                }
            }
        }
    }

    fun refreshPermissions() {
        _accessibilityGranted.value = PermissionHelper.isAccessibilityEnabled(context)
        _overlayGranted.value = PermissionHelper.canDrawOverlays(context)
    }

    fun setMode(mode: AutomationMode) {
        _currentMode.value = mode
        when (mode) {
            AutomationMode.SINGLE, AutomationMode.LONG_PRESS -> {
                _targets.value = listOf(ClickTarget(x = 540f, y = 1100f, order = 1))
            }
            AutomationMode.MULTI -> {
                _targets.value = listOf(
                    ClickTarget(x = 380f, y = 900f, order = 1),
                    ClickTarget(x = 700f, y = 1250f, order = 2)
                )
            }
            AutomationMode.SWIPE -> {
                _targets.value = listOf(
                    ClickTarget(x = 540f, y = 1400f, order = 1, type = ActionType.SWIPE),
                    ClickTarget(x = 540f, y = 600f, order = 2, type = ActionType.SWIPE)
                )
            }
            AutomationMode.MACRO -> {
                _targets.value = emptyList()
            }
        }
    }

    fun setClickInterval(interval: Long) {
        _clickIntervalMs.value = interval.coerceAtLeast(10L)
    }

    fun setClickDuration(duration: Long) {
        _clickDurationMs.value = duration.coerceIn(10L, 5000L)
    }

    fun setRepeatCount(count: Int) {
        _repeatCount.value = count.coerceAtLeast(1)
    }

    fun setInfinite(infinite: Boolean) {
        _isInfinite.value = infinite
    }

    fun setRandomInterval(random: Boolean) {
        _randomInterval.value = random
    }

    fun setRandomRadius(radiusPx: Int) {
        _randomRadiusPx.value = radiusPx.coerceAtLeast(0)
    }

    fun setStartDelay(seconds: Int) {
        _startDelaySeconds.value = seconds.coerceAtLeast(0)
    }

    fun setAutoStopMinutes(minutes: Int) {
        _autoStopMinutes.value = minutes.coerceAtLeast(0)
    }

    fun setSpeedMultiplier(multiplier: Float) {
        _speedMultiplier.value = multiplier.coerceIn(0.25f, 5.0f)
    }

    fun addTarget(x: Float = 540f, y: Float = 1100f) {
        val list = _targets.value.toMutableList()
        val nextOrder = list.size + 1
        list.add(ClickTarget(x = x, y = y, order = nextOrder))
        _targets.value = list
    }

    fun removeTarget(index: Int) {
        val list = _targets.value.toMutableList()
        if (index in list.indices) {
            list.removeAt(index)
            // Re-order
            val reordered = list.mapIndexed { idx, target ->
                target.copy(order = idx + 1)
            }
            _targets.value = reordered
        }
    }

    fun updateTargetPosition(index: Int, x: Float, y: Float) {
        val list = _targets.value.toMutableList()
        if (index in list.indices) {
            list[index] = list[index].copy(x = x, y = y)
            _targets.value = list
        }
    }

    fun updateTargetDetails(index: Int, interval: Long, duration: Long, type: ActionType) {
        val list = _targets.value.toMutableList()
        if (index in list.indices) {
            list[index] = list[index].copy(
                customInterval = interval,
                customDuration = duration,
                type = type
            )
            _targets.value = list
        }
    }

    fun startInAppSimulation() {
        val config = getCurrentConfig()
        engine.start(config)
    }

    fun pauseAutomation() {
        engine.pause()
    }

    fun resumeAutomation() {
        engine.resume()
    }

    fun stopAutomation() {
        engine.stop()
    }

    fun launchFloatingOverlay() {
        val intent = Intent(context, FloatingOverlayService::class.java).apply {
            action = FloatingOverlayService.ACTION_START_OVERLAY
            putExtra(FloatingOverlayService.EXTRA_MODE, _currentMode.value.name)
            putExtra(FloatingOverlayService.EXTRA_INTERVAL, _clickIntervalMs.value)
            putExtra(FloatingOverlayService.EXTRA_DURATION, _clickDurationMs.value)
            putExtra(FloatingOverlayService.EXTRA_REPEAT, _repeatCount.value)
            putExtra(FloatingOverlayService.EXTRA_INFINITE, _isInfinite.value)
            putExtra(FloatingOverlayService.EXTRA_RANDOM_INTERVAL, _randomInterval.value)
            putExtra(FloatingOverlayService.EXTRA_RANDOM_RADIUS, _randomRadiusPx.value)
            putExtra(FloatingOverlayService.EXTRA_SPEED, _speedMultiplier.value)
        }
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            context.startForegroundService(intent)
        } else {
            context.startService(intent)
        }
    }

    fun stopFloatingOverlay() {
        val intent = Intent(context, FloatingOverlayService::class.java).apply {
            action = FloatingOverlayService.ACTION_STOP_OVERLAY
        }
        context.startService(intent)
    }

    fun saveCurrentProfile(name: String, onSaved: (Long) -> Unit = {}) {
        viewModelScope.launch {
            val config = getCurrentConfig().copy(profileName = name)
            val id = repository.saveProfileWithTargets(config)
            onSaved(id)
        }
    }

    fun loadProfile(profile: AutomationProfile) {
        viewModelScope.launch {
            _currentMode.value = try {
                AutomationMode.valueOf(profile.mode)
            } catch (e: Exception) {
                AutomationMode.SINGLE
            }
            _clickIntervalMs.value = profile.clickInterval
            _clickDurationMs.value = profile.clickDuration
            _repeatCount.value = profile.repeatCount
            _isInfinite.value = profile.infiniteMode
            _randomInterval.value = profile.randomInterval
            _randomRadiusPx.value = profile.randomRadius
            _startDelaySeconds.value = (profile.startDelay / 1000L).toInt()

            val targetsFromDb = repository.getTargetsForProfile(profile.id)
            if (targetsFromDb.isNotEmpty()) {
                _targets.value = targetsFromDb
            }
        }
    }

    fun deleteProfile(profile: AutomationProfile) {
        viewModelScope.launch {
            repository.deleteProfile(profile)
        }
    }

    private fun getCurrentConfig(): AutomationConfig {
        return AutomationConfig(
            mode = _currentMode.value,
            clickIntervalMs = _clickIntervalMs.value,
            clickDurationMs = _clickDurationMs.value,
            repeatCount = _repeatCount.value,
            isInfinite = _isInfinite.value,
            randomInterval = _randomInterval.value,
            randomRadiusPx = _randomRadiusPx.value,
            startDelaySeconds = _startDelaySeconds.value,
            autoStopTimerMinutes = _autoStopMinutes.value,
            speedMultiplier = _speedMultiplier.value,
            targets = _targets.value
        )
    }

    override fun onCleared() {
        super.onCleared()
        audioHapticHelper.release()
    }
}

class AutomationViewModelFactory(
    private val repository: AutomationRepository,
    private val context: Context
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return AutomationViewModel(repository, context) as T
    }
}
