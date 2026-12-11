package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val NeonCyberpunkColorScheme = darkColorScheme(
    primary = NeonCyan,
    onPrimary = VoidBlack,
    primaryContainer = CyberSurfaceElevated,
    onPrimaryContainer = NeonCyan,
    secondary = NeonPurple,
    onSecondary = VoidBlack,
    secondaryContainer = CyberSurface,
    onSecondaryContainer = NeonPurple,
    tertiary = NeonMagenta,
    onTertiary = VoidBlack,
    background = VoidBlack,
    onBackground = TextPrimary,
    surface = DeepSpace,
    onSurface = TextPrimary,
    surfaceVariant = CyberSurface,
    onSurfaceVariant = TextSecondary,
    outline = CyberOutline,
    error = NeonCrimson,
    onError = TextPrimary
)

private val NeonShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun NeonDodgeTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = NeonCyberpunkColorScheme,
        typography = NeonDodgeTypography,
        shapes = NeonShapes,
        content = content
    )
}
