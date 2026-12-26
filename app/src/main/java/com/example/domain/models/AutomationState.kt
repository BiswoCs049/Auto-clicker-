package com.example.domain.models

sealed class AutomationStatus {
    object Idle : AutomationStatus()
    data class Countdown(val secondsRemaining: Int) : AutomationStatus()
    object Running : AutomationStatus()
    object Paused : AutomationStatus()
    data class Completed(val totalClicks: Long, val totalDurationMs: Long) : AutomationStatus()
    data class Error(val message: String) : AutomationStatus()
}

data class AutomationStats(
    val currentClicks: Long = 0L,
    val targetLimit: Long = 0L,
    val clicksPerSecond: Float = 0f,
    val elapsedTimeMs: Long = 0L,
    val currentTargetIndex: Int = 0
)

data class AutomationConfig(
    val profileId: Long = 0L,
    val profileName: String = "Default Profile",
    val mode: AutomationMode = AutomationMode.SINGLE,
    val clickIntervalMs: Long = 100L,
    val clickDurationMs: Long = 50L,
    val repeatCount: Int = 10,
    val isInfinite: Boolean = true,
    val randomInterval: Boolean = false,
    val randomRadiusPx: Int = 0,
    val startDelaySeconds: Int = 0,
    val autoStopTimerMinutes: Int = 0, // 0 = disabled
    val speedMultiplier: Float = 1.0f,
    val targets: List<ClickTarget> = emptyList(),
    val macroActions: List<MacroAction> = emptyList()
)
