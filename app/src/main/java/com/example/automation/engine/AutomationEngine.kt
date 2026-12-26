package com.example.automation.engine

import android.os.SystemClock
import android.util.Log
import com.example.automation.accessibility.AutoClickAccessibilityService
import com.example.domain.models.ActionType
import com.example.domain.models.AutomationConfig
import com.example.domain.models.AutomationMode
import com.example.domain.models.AutomationStats
import com.example.domain.models.AutomationStatus
import com.example.domain.models.ClickTarget
import com.example.domain.models.MacroAction
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

class AutomationEngine(
    private val scope: CoroutineScope = CoroutineScope(Dispatchers.Default),
    private val onActionTriggered: ((Float, Float, ActionType) -> Unit)? = null
) {
    companion object {
        private const val TAG = "AutomationEngine"

        // Singleton instance accessible across services and UI
        val shared = AutomationEngine()
    }

    private val _status = MutableStateFlow<AutomationStatus>(AutomationStatus.Idle)
    val status: StateFlow<AutomationStatus> = _status.asStateFlow()

    private val _stats = MutableStateFlow(AutomationStats())
    val stats: StateFlow<AutomationStats> = _stats.asStateFlow()

    // Events emitted for UI visualizers, ripples, sound, and haptics
    private val _clickEvents = MutableSharedFlow<ClickTarget>(extraBufferCapacity = 64)
    val clickEvents: SharedFlow<ClickTarget> = _clickEvents.asSharedFlow()

    private var executionJob: Job? = null
    private var currentConfig: AutomationConfig = AutomationConfig()
    private var isPaused = false

    private var sessionStartTime = 0L
    private var sessionPauseTime = 0L
    private var totalPausedDuration = 0L
    private var totalActionsPerformed = 0L

    // For calculating real-time CPS (Clicks Per Second)
    private val recentClicksTimestamps = ArrayDeque<Long>()

    fun start(config: AutomationConfig) {
        if (_status.value is AutomationStatus.Running || _status.value is AutomationStatus.Countdown) {
            Log.w(TAG, "Automation is already running or counting down")
            return
        }

        currentConfig = config
        isPaused = false
        totalActionsPerformed = 0L
        recentClicksTimestamps.clear()
        totalPausedDuration = 0L

        executionJob?.cancel()
        executionJob = scope.launch {
            try {
                // Initial start delay countdown if configured
                if (config.startDelaySeconds > 0) {
                    for (sec in config.startDelaySeconds downTo 1) {
                        _status.value = AutomationStatus.Countdown(sec)
                        delay(1000L)
                    }
                }

                sessionStartTime = SystemClock.elapsedRealtime()
                _status.value = AutomationStatus.Running

                val autoStopDeadline = if (config.autoStopTimerMinutes > 0) {
                    sessionStartTime + (config.autoStopTimerMinutes * 60 * 1000L)
                } else null

                when (config.mode) {
                    AutomationMode.SINGLE -> runSingleTargetLoop(config, autoStopDeadline)
                    AutomationMode.MULTI -> runMultiTargetLoop(config, autoStopDeadline)
                    AutomationMode.SWIPE -> runSwipeLoop(config, autoStopDeadline)
                    AutomationMode.LONG_PRESS -> runLongPressLoop(config, autoStopDeadline)
                    AutomationMode.MACRO -> runMacroLoop(config, autoStopDeadline)
                }

                val finalDuration = SystemClock.elapsedRealtime() - sessionStartTime - totalPausedDuration
                _status.value = AutomationStatus.Completed(totalActionsPerformed, finalDuration)
            } catch (e: CancellationException) {
                val finalDuration = SystemClock.elapsedRealtime() - sessionStartTime - totalPausedDuration
                _status.value = AutomationStatus.Completed(totalActionsPerformed, finalDuration)
            } catch (e: Exception) {
                Log.e(TAG, "Error in automation loop", e)
                _status.value = AutomationStatus.Error(e.message ?: "Unknown execution error")
            } finally {
                updateStats(0)
            }
        }
    }

    fun pause() {
        if (_status.value is AutomationStatus.Running) {
            isPaused = true
            sessionPauseTime = SystemClock.elapsedRealtime()
            _status.value = AutomationStatus.Paused
        }
    }

    fun resume() {
        if (_status.value is AutomationStatus.Paused) {
            if (sessionPauseTime > 0) {
                totalPausedDuration += (SystemClock.elapsedRealtime() - sessionPauseTime)
            }
            isPaused = false
            _status.value = AutomationStatus.Running
        }
    }

    fun stop() {
        executionJob?.cancel()
        executionJob = null
        isPaused = false
        val finalDuration = if (sessionStartTime > 0) {
            SystemClock.elapsedRealtime() - sessionStartTime - totalPausedDuration
        } else 0L
        _status.value = AutomationStatus.Idle
        _stats.value = _stats.value.copy(clicksPerSecond = 0f)
    }

    private suspend fun waitWhilePaused() {
        while (isPaused) {
            delay(50L)
        }
    }

    private fun checkAutoStop(deadline: Long?): Boolean {
        if (deadline != null && SystemClock.elapsedRealtime() >= deadline) {
            return true
        }
        return false
    }

    // 1. Single Target Execution
    private suspend fun runSingleTargetLoop(config: AutomationConfig, deadline: Long?) {
        val target = config.targets.firstOrNull() ?: ClickTarget(
            x = 540f,
            y = 1100f,
            type = ActionType.TAP
        )

        var iteration = 0
        while (scope.isActive && (config.isInfinite || iteration < config.repeatCount)) {
            waitWhilePaused()
            if (checkAutoStop(deadline)) break

            val effectivePoint = applyRandomization(target.x, target.y, config.randomRadiusPx)
            val duration = if (target.customDuration > 0) target.customDuration else config.clickDurationMs

            executeTap(effectivePoint.first, effectivePoint.second, duration, ActionType.TAP)
            iteration++
            totalActionsPerformed++
            updateStats(0)

            val baseInterval = if (target.customInterval > 0) target.customInterval else config.clickIntervalMs
            val effectiveInterval = computeIntervalWithJitter(baseInterval, config.randomInterval, config.speedMultiplier)
            delay(effectiveInterval)
        }
    }

    // 2. Multi Target Execution
    private suspend fun runMultiTargetLoop(config: AutomationConfig, deadline: Long?) {
        val targets = if (config.targets.isNotEmpty()) config.targets else listOf(
            ClickTarget(x = 400f, y = 800f, order = 1),
            ClickTarget(x = 680f, y = 1200f, order = 2)
        )

        var cycle = 0
        while (scope.isActive && (config.isInfinite || cycle < config.repeatCount)) {
            for (index in targets.indices) {
                waitWhilePaused()
                if (checkAutoStop(deadline)) return

                val target = targets[index]
                val effectivePoint = applyRandomization(target.x, target.y, config.randomRadiusPx)
                val duration = if (target.customDuration > 0) target.customDuration else config.clickDurationMs

                executeTap(effectivePoint.first, effectivePoint.second, duration, target.type)
                totalActionsPerformed++
                updateStats(index)

                val baseInterval = if (target.customInterval > 0) target.customInterval else config.clickIntervalMs
                val effectiveInterval = computeIntervalWithJitter(baseInterval, config.randomInterval, config.speedMultiplier)
                delay(effectiveInterval)
            }
            cycle++
        }
    }

    // 3. Swipe Execution
    private suspend fun runSwipeLoop(config: AutomationConfig, deadline: Long?) {
        val startTarget = config.targets.getOrNull(0) ?: ClickTarget(x = 540f, y = 1400f)
        val endTarget = config.targets.getOrNull(1) ?: ClickTarget(x = 540f, y = 600f)

        var cycle = 0
        while (scope.isActive && (config.isInfinite || cycle < config.repeatCount)) {
            waitWhilePaused()
            if (checkAutoStop(deadline)) break

            val duration = (config.clickDurationMs * 2).coerceIn(200L, 2000L)
            executeSwipe(startTarget.x, startTarget.y, endTarget.x, endTarget.y, duration)
            totalActionsPerformed++
            cycle++
            updateStats(0)

            val effectiveInterval = computeIntervalWithJitter(config.clickIntervalMs, config.randomInterval, config.speedMultiplier)
            delay(effectiveInterval)
        }
    }

    // 4. Long Press Execution
    private suspend fun runLongPressLoop(config: AutomationConfig, deadline: Long?) {
        val target = config.targets.firstOrNull() ?: ClickTarget(x = 540f, y = 1000f)
        val pressDuration = config.clickDurationMs.coerceAtLeast(800L)

        var cycle = 0
        while (scope.isActive && (config.isInfinite || cycle < config.repeatCount)) {
            waitWhilePaused()
            if (checkAutoStop(deadline)) break

            val effectivePoint = applyRandomization(target.x, target.y, config.randomRadiusPx)
            executeTap(effectivePoint.first, effectivePoint.second, pressDuration, ActionType.LONG_PRESS)
            totalActionsPerformed++
            cycle++
            updateStats(0)

            val effectiveInterval = computeIntervalWithJitter(config.clickIntervalMs, config.randomInterval, config.speedMultiplier)
            delay(effectiveInterval)
        }
    }

    // 5. Macro Playback Loop
    private suspend fun runMacroLoop(config: AutomationConfig, deadline: Long?) {
        val actions = config.macroActions
        if (actions.isEmpty()) return

        var cycle = 0
        while (scope.isActive && (config.isInfinite || cycle < config.repeatCount)) {
            for (index in actions.indices) {
                waitWhilePaused()
                if (checkAutoStop(deadline)) return

                val action = actions[index]
                val scaledDuration = (action.durationMs / config.speedMultiplier).toLong().coerceAtLeast(15L)

                when (action.type) {
                    ActionType.TAP, ActionType.LONG_PRESS -> {
                        executeTap(action.startX, action.startY, scaledDuration, action.type)
                    }
                    ActionType.SWIPE -> {
                        executeSwipe(action.startX, action.startY, action.endX, action.endY, scaledDuration)
                    }
                }
                totalActionsPerformed++
                updateStats(index)

                val scaledDelay = (action.delayAfterMs / config.speedMultiplier).toLong().coerceAtLeast(20L)
                delay(scaledDelay)
            }
            cycle++
        }
    }

    private suspend fun executeTap(x: Float, y: Float, durationMs: Long, type: ActionType) {
        val service = AutoClickAccessibilityService.instance
        if (service != null) {
            service.dispatchTap(x, y, durationMs)
        }
        // Notify listeners (UI ripples, test canvas, sound/vibration)
        onActionTriggered?.invoke(x, y, type)
        _clickEvents.tryEmit(ClickTarget(x = x, y = y, type = type))
        recordClickTimestamp()
    }

    private suspend fun executeSwipe(
        startX: Float,
        startY: Float,
        endX: Float,
        endY: Float,
        durationMs: Long
    ) {
        val service = AutoClickAccessibilityService.instance
        if (service != null) {
            service.dispatchSwipe(startX, startY, endX, endY, durationMs)
        }
        onActionTriggered?.invoke(startX, startY, ActionType.SWIPE)
        _clickEvents.tryEmit(ClickTarget(x = startX, y = startY, type = ActionType.SWIPE, endX = endX, endY = endY))
        recordClickTimestamp()
    }

    private fun recordClickTimestamp() {
        val now = SystemClock.elapsedRealtime()
        recentClicksTimestamps.addLast(now)
        // Clean timestamps older than 1 second
        while (recentClicksTimestamps.isNotEmpty() && now - recentClicksTimestamps.first() > 1000L) {
            recentClicksTimestamps.removeFirst()
        }
    }

    private fun updateStats(currentIndex: Int) {
        val now = SystemClock.elapsedRealtime()
        val elapsed = if (sessionStartTime > 0) now - sessionStartTime - totalPausedDuration else 0L
        val cps = recentClicksTimestamps.size.toFloat()

        val targetLimit = if (currentConfig.isInfinite) 0L else {
            when (currentConfig.mode) {
                AutomationMode.MULTI -> (currentConfig.repeatCount * currentConfig.targets.size.coerceAtLeast(1)).toLong()
                AutomationMode.MACRO -> (currentConfig.repeatCount * currentConfig.macroActions.size.coerceAtLeast(1)).toLong()
                else -> currentConfig.repeatCount.toLong()
            }
        }

        _stats.value = AutomationStats(
            currentClicks = totalActionsPerformed,
            targetLimit = targetLimit,
            clicksPerSecond = cps,
            elapsedTimeMs = elapsed,
            currentTargetIndex = currentIndex
        )
    }

    private fun applyRandomization(x: Float, y: Float, radius: Int): Pair<Float, Float> {
        if (radius <= 0) return Pair(x, y)
        val r = Random.nextDouble(0.0, radius.toDouble())
        val angle = Random.nextDouble(0.0, 2 * Math.PI)
        val offsetX = (r * cos(angle)).toFloat()
        val offsetY = (r * sin(angle)).toFloat()
        return Pair(x + offsetX, y + offsetY)
    }

    private fun computeIntervalWithJitter(baseMs: Long, randomize: Boolean, speedMultiplier: Float): Long {
        val adjustedBase = (baseMs / speedMultiplier).toLong().coerceAtLeast(10L)
        if (!randomize) return adjustedBase
        // +/- up to 25% jitter
        val jitterRange = (adjustedBase * 0.25).toLong().coerceAtLeast(5L)
        val jitter = Random.nextLong(-jitterRange, jitterRange + 1)
        return (adjustedBase + jitter).coerceAtLeast(10L)
    }
}
