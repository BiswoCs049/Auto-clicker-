package com.example.domain.models

enum class ActionType {
    TAP,
    LONG_PRESS,
    SWIPE
}

data class MacroAction(
    val type: ActionType,
    val startX: Float,
    val startY: Float,
    val endX: Float = startX,
    val endY: Float = startY,
    val durationMs: Long = 50L,
    val delayAfterMs: Long = 100L,
    val timestamp: Long = 0L
)

data class ClickTarget(
    val id: Long = System.currentTimeMillis(),
    var x: Float,
    var y: Float,
    var order: Int = 1,
    var type: ActionType = ActionType.TAP,
    var customInterval: Long = 0L,
    var customDuration: Long = 0L,
    // Secondary coordinate for swipe gestures
    var endX: Float = x,
    var endY: Float = y
)
