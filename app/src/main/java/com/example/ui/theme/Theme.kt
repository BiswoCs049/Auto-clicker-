package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import com.example.data.preferences.FontOption
import com.example.data.preferences.ThemeOption

private val CyberDarkColorScheme = darkColorScheme(
    primary = CyberDarkPrimary,
    onPrimary = CyberDarkOnPrimary,
    primaryContainer = CyberDarkPrimaryContainer,
    onPrimaryContainer = CyberDarkOnPrimaryContainer,
    secondary = CyberDarkSecondary,
    onSecondary = CyberDarkOnSecondary,
    secondaryContainer = CyberDarkSecondaryContainer,
    onSecondaryContainer = CyberDarkOnSecondaryContainer,
    tertiary = CyberDarkTertiary,
    background = CyberDarkBackground,
    surface = CyberDarkSurface,
    surfaceVariant = CyberDarkSurfaceVariant,
    outline = CyberDarkOutline,
    onBackground = Color(0xFFF3F4F6),
    onSurface = Color(0xFFF3F4F6),
    onSurfaceVariant = Color(0xFF9CA3AF)
)

private val CleanLightColorScheme = lightColorScheme(
    primary = LightPrimary,
    onPrimary = LightOnPrimary,
    primaryContainer = LightPrimaryContainer,
    onPrimaryContainer = LightOnPrimaryContainer,
    secondary = LightSecondary,
    onSecondary = LightOnSecondary,
    background = LightBackground,
    surface = LightSurface,
    surfaceVariant = LightSurfaceVariant,
    outline = LightOutline,
    onBackground = Color(0xFF0F172A),
    onSurface = Color(0xFF0F172A),
    onSurfaceVariant = Color(0xFF475569)
)

private val CyberpunkColorScheme = darkColorScheme(
    primary = CyberpunkPrimary,
    onPrimary = Color.White,
    secondary = CyberpunkSecondary,
    onSecondary = Color.Black,
    tertiary = CyberpunkTertiary,
    background = CyberpunkBackground,
    surface = CyberpunkSurface,
    surfaceVariant = Color(0xFF28114F),
    outline = Color(0xFF5A2594),
    onBackground = Color(0xFFFDF4FF),
    onSurface = Color(0xFFFDF4FF)
)

private val ForestColorScheme = darkColorScheme(
    primary = ForestPrimary,
    onPrimary = Color.White,
    secondary = ForestSecondary,
    onSecondary = Color.Black,
    background = ForestBackground,
    surface = ForestSurface,
    surfaceVariant = Color(0xFF244234),
    outline = Color(0xFF3B6B54),
    onBackground = Color(0xFFE8F5E9),
    onSurface = Color(0xFFE8F5E9)
)

private val AmberColorScheme = darkColorScheme(
    primary = AmberPrimary,
    onPrimary = Color.White,
    secondary = AmberSecondary,
    onSecondary = Color.Black,
    background = AmberBackground,
    surface = AmberSurface,
    surfaceVariant = Color(0xFF3E3835),
    outline = Color(0xFF574E4A),
    onBackground = Color(0xFFFEF3C7),
    onSurface = Color(0xFFFEF3C7)
)

@Composable
fun AutoTapProTheme(
    themeOption: ThemeOption = ThemeOption.DARK,
    fontOption: FontOption = FontOption.DEFAULT,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val isSystemDark = isSystemInDarkTheme()

    val colorScheme = when (themeOption) {
        ThemeOption.SYSTEM -> {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                if (isSystemDark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
            } else {
                if (isSystemDark) CyberDarkColorScheme else CleanLightColorScheme
            }
        }
        ThemeOption.DARK, ThemeOption.EMERALD -> CyberDarkColorScheme
        ThemeOption.LIGHT -> CleanLightColorScheme
        ThemeOption.CYBERPUNK -> CyberpunkColorScheme
        ThemeOption.FOREST -> ForestColorScheme
        ThemeOption.AMBER -> AmberColorScheme
    }

    val typography = getTypographyForFont(fontOption)

    MaterialTheme(
        colorScheme = colorScheme,
        typography = typography,
        content = content
    )
}
