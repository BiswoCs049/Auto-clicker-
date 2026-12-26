package com.example.data.preferences

enum class ThemeOption(val displayName: String) {
    SYSTEM("System Default"),
    DARK("Dark Cyber"),
    LIGHT("Clean Minimal"),
    EMERALD("Neon Emerald"),
    CYBERPUNK("Cyberpunk"),
    FOREST("Forest Sage"),
    AMBER("Harvest Amber")
}

enum class FontOption(val displayName: String) {
    DEFAULT("Modern System"),
    MONOSPACE("Developer Mono"),
    SERIF("Classic Serif"),
    SANS_SERIF("Geometric Sans")
}

enum class OverlaySize(val sizeDp: Int, val displayName: String) {
    COMPACT(44, "Compact (44dp)"),
    STANDARD(52, "Standard (52dp)"),
    LARGE(60, "Large (60dp)")
}

data class UserPreferences(
    val theme: ThemeOption = ThemeOption.DARK,
    val font: FontOption = FontOption.DEFAULT,
    val overlaySize: OverlaySize = OverlaySize.STANDARD,
    val clickSoundEnabled: Boolean = false,
    val vibrationEnabled: Boolean = true,
    val defaultClickInterval: Long = 100L,
    val defaultClickDuration: Long = 50L,
    val showCoordinates: Boolean = true,
    val floatingPanelAlpha: Float = 0.92f,
    val hasSeenOnboarding: Boolean = false
)
