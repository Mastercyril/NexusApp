package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val QuantumColorScheme = darkColorScheme(
    primary = QuantumIndigo,
    onPrimary = SpaceBlack,
    primaryContainer = PanelBorder,
    onPrimaryContainer = QuantumIndigo,
    secondary = QuantumCyan,
    onSecondary = SpaceBlack,
    secondaryContainer = ChipBackground,
    onSecondaryContainer = QuantumCyan,
    tertiary = QuantumViolet,
    onTertiary = SpaceBlack,
    background = SpaceBlack,
    onBackground = TextPrimary,
    surface = PanelDark,
    onSurface = TextPrimary,
    surfaceVariant = ChipBackground,
    onSurfaceVariant = TextMuted,
    outline = PanelBorder,
    outlineVariant = PanelBorder
)

@Composable
fun MyApplicationTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = QuantumColorScheme,
        typography = Typography,
        content = content
    )
}
