package com.wavi.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val WaviColorScheme = lightColorScheme(
    primary = MehndiGreen,
    onPrimary = Color.White,
    primaryContainer = PetalGreen,
    onPrimaryContainer = DeepForestText,
    secondary = MehndiGreenDark,
    onSecondary = Color.White,
    background = CreamBackground,
    onBackground = DeepForestText,
    surface = FrostedSurface,
    onSurface = DeepForestText,
    error = SoftError,
    onError = Color.White
)

@Composable
fun WaviTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = WaviColorScheme,
        typography = WaviTypography,
        content = content
    )
}
