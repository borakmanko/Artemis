package com.example.monthlyevaluation.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = RosePrimary,
    onPrimary = Color.White,
    secondary = RoseAccent,
    tertiary = PlumSoft,
    background = WhiteRose,
    onBackground = TextPrimary,
    surface = Color.White,
    onSurface = TextPrimary,
    surfaceVariant = BlushSurface,
    onSurfaceVariant = TextPrimary,
    outline = BlushBorder
)

private val DarkColors = darkColorScheme(
    primary = RoseAccent,
    secondary = PlumSoft,
    tertiary = RosePrimary
)

@Composable
fun ArtemisTheme(
    darkTheme: Boolean,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = ArtemisTypography,
        content = content
    )
}
