package com.portosdev.geocapturecelya.presentation.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val GeoCaptureDarkScheme = darkColorScheme(
    primary = AccentGreen,
    secondary = AccentCyan,
    background = DarkBackground,
    surface = DarkSurface,
    surfaceContainer = DarkCard,
    onPrimary = DarkBackground,
    onBackground = Color.White,
    onSurface = Color.White,
)

@Composable
fun GeoCaptureCelyaTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = GeoCaptureDarkScheme,
        typography = Typography,
        content = content,
    )
}
