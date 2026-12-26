package com.example.presentation.viewmodel

import android.os.SystemClock
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.automation.engine.AutomationEngine
import com.example.data.database.entities.Macro
import com.example.data.repository.AutomationRepository
import com.example.domain.models.ActionType
import com.example.domain.models.AutomationConfig
import com.example.domain.models.AutomationMode
import com.example.domain.models.MacroAction
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MacroViewModel(
    private val repository: AutomationRepository
) : ViewModel() {

    val savedMacros: StateFlow<List<Macro>> = repository.allMacros
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _isRecording = MutableStateFlow(false)
    val isRecording: StateFlow<Boolean> = _isRecording.asStateFlow()

    private val _recordedActions = MutableStateFlow<List<MacroAction>>(emptyList())
    val recordedActions: StateFlow<List<MacroAction>> = _recordedActions.asStateFlow()

    private val _playbackSpeed = MutableStateFlow(1.0f)
    val playbackSpeed: StateFlow<Float> = _playbackSpeed.asStateFlow()

    private val _loopCount = MutableStateFlow(1)
    val loopCount: StateFlow<Int> = _loopCount.asStateFlow()

    private val _infiniteLoop = MutableStateFlow(false)
    val infiniteLoop: StateFlow<Boolean> = _infiniteLoop.asStateFlow()

    private var recordStartTime = 0L
    private var lastActionTime = 0L

    fun startRecording() {
        _isRecording.value = true
        _recordedActions.value = emptyList()
        recordStartTime = SystemClock.elapsedRealtime()
        lastActionTime = recordStartTime
    }

    fun stopRecording() {
        _isRecording.value = false
    }

    fun recordAction(type: ActionType, startX: Float, startY: Float, endX: Float = startX, endY: Float = startY, durationMs: Long = 50L) {
        if (!_isRecording.value) return
        val now = SystemClock.elapsedRealtime()
        val delaySinceLast = (now - lastActionTime).coerceAtLeast(30L)
        lastActionTime = now

        val action = MacroAction(
            type = type,
            startX = startX,
            startY = startY,
            endX = endX,
            endY = endY,
            durationMs = durationMs,
            delayAfterMs = delaySinceLast,
            timestamp = now - recordStartTime
        )
        val list = _recordedActions.value.toMutableList()
        list.add(action)
        _recordedActions.value = list
    }

    fun setPlaybackSpeed(speed: Float) {
        _playbackSpeed.value = speed
    }

    fun setLoopCount(count: Int) {
        _loopCount.value = count.coerceAtLeast(1)
    }

    fun setInfiniteLoop(infinite: Boolean) {
        _infiniteLoop.value = infinite
    }

    fun saveMacro(name: String, onSaved: (Long) -> Unit = {}) {
        viewModelScope.launch {
            val id = repository.saveMacro(
                name = name.ifBlank { "Recorded Macro #${savedMacros.value.size + 1}" },
                actions = _recordedActions.value,
                speed = _playbackSpeed.value,
                loopCount = _loopCount.value,
                infinite = _infiniteLoop.value
            )
            onSaved(id)
        }
    }

    fun deleteMacro(macro: Macro) {
        viewModelScope.launch {
            repository.deleteMacro(macro)
        }
    }

    fun playMacro(macro: Macro) {
        val actions = repository.parseMacroActions(macro.actionsJson)
        val config = AutomationConfig(
            profileName = macro.macroName,
            mode = AutomationMode.MACRO,
            repeatCount = macro.loopCount,
            isInfinite = macro.infiniteLoop,
            speedMultiplier = macro.playbackSpeed,
            macroActions = actions
        )
        AutomationEngine.shared.start(config)
    }

    fun exportMacroToJson(macro: Macro): String {
        return macro.actionsJson
    }

    fun importMacroFromJson(name: String, json: String, onImported: (Boolean) -> Unit) {
        val parsed = repository.parseMacroActions(json)
        if (parsed.isEmpty()) {
            onImported(false)
            return
        }
        viewModelScope.launch {
            repository.saveMacro(
                name = name,
                actions = parsed,
                speed = 1.0f,
                loopCount = 1,
                infinite = false
            )
            onImported(true)
        }
    }
}

class MacroViewModelFactory(
    private val repository: AutomationRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return MacroViewModel(repository) as T
    }
}
