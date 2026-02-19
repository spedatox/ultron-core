package com.spedatox.ultroncore.presentation.theme

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.wear.compose.material.MaterialTheme
import androidx.wear.compose.material.Colors

private val DarkColorPalette = Colors(
    // Primary - Vibrant teal for AMOLED pop
    primary = Color(0xFF00BFA5),
    primaryVariant = Color(0xFF1DE9B6),

    // Secondary - Cool slate
    secondary = Color(0xFF546E7A),
    secondaryVariant = Color(0xFF78909C),

    // Background - Pure black for OLED
    background = Color(0xFF000000),

    // Surface - Subtle elevation
    surface = Color(0xFF121212),

    // Error
    error = Color(0xFFCF6679),

    // On colors
    onPrimary = Color(0xFF003731),
    onSecondary = Color(0xFFFFFFFF),
    onBackground = Color(0xFFE8E8E8),
    onSurface = Color(0xFFE8E8E8),
    onError = Color(0xFF000000)
)

object UltronColors {
    // Primary accent
    val accent = Color(0xFF00BFA5)
    val accentLight = Color(0xFF1DE9B6)

    // Status colors
    val activeGreen = Color(0xFF00E676)
    val upcomingBlue = Color(0xFF40C4FF)
    val freeTimePurple = Color(0xFFB388FF)

    // Card surfaces
    val cardSurface = Color(0xFF1A1A1A)
    val cardSurfaceElevated = Color(0xFF222222)

    // Surface variants
    val surfaceVariant = Color(0xFF2A2A2A)
    val surfaceContainerHigh = Color(0xFF1E1E1E)
    val surfaceContainerLow = Color(0xFF161616)

    // Outline
    val outline = Color(0xFF3A3A3A)
    val outlineVariant = Color(0xFF2C2C2C)

    // Tertiary
    val tertiary = Color(0xFFFFAB40)
    val onTertiary = Color(0xFF000000)

    // Text hierarchy — slightly warm for AMOLED comfort
    val textPrimary = Color(0xFFF0F0F0)
    val textSecondary = Color(0xFFB0B0B0)
    val textTertiary = Color(0xFF707070)

    // Status chip backgrounds
    val chipActive = Color(0xFF00E676).copy(alpha = 0.15f)
    val chipNext = Color(0xFF40C4FF).copy(alpha = 0.15f)
}

@Composable
fun UltronCoreTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colors = DarkColorPalette,
        content = content
    )
}