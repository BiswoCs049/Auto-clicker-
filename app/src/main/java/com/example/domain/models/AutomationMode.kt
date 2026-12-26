package com.example.domain.models

enum class AutomationMode(val displayName: String, val description: String) {
    SINGLE("Single Target", "Tap a single selected position repeatedly with configurable interval and duration."),
    MULTI("Multi Target", "Execute a sequential series of numbered touch targets with custom delays."),
    SWIPE("Auto Swipe", "Automate smooth upward, downward, left, or right scrolling and swipe gestures."),
    LONG_PRESS("Long Press", "Automate extended continuous touch presses at chosen coordinates."),
    MACRO("Macro Recorder", "Record and replay precise sequences of taps, long presses, and swipes.")
}
