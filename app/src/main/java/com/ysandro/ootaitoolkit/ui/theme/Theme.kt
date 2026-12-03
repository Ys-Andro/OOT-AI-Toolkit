package com.ysandro.ootaitoolkit.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val ToolkitColorScheme = darkColorScheme(
    primary = AccentBlue,
    onPrimary = Midnight,
    secondary = AccentCyan,
    background = Midnight,
    onBackground = TextPrimary,
    surface = MidnightSurface,
    onSurface = TextPrimary,
    surfaceVariant = NavySurface,
    onSurfaceVariant = TextMuted,
    outline = BorderBlue
)

@Composable
fun OotAiToolkitTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = ToolkitColorScheme,
        content = content
    )
}
