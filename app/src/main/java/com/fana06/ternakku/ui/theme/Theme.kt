package com.fana06.ternakku.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = Forest,
    onPrimary = White,
    primaryContainer = Sage,
    onPrimaryContainer = ForestDeep,
    secondary = Amber,
    onSecondary = White,
    background = Cream,
    onBackground = Ink,
    surface = White,
    onSurface = Ink,
    surfaceVariant = Sage,
    onSurfaceVariant = Muted,
    outline = Border,
    error = Red,
    onError = White
)

private val DarkColors = darkColorScheme(
    primary = Leaf,
    onPrimary = ForestDeep,
    primaryContainer = ForestDeep,
    onPrimaryContainer = Sage,
    secondary = Color(0xFFE5B66F),
    background = DarkBackground,
    onBackground = White,
    surface = DarkSurface,
    onSurface = White,
    surfaceVariant = Color(0xFF2B3B32),
    onSurfaceVariant = Color(0xFFB5C5BB),
    outline = Color(0xFF46574D),
    error = Color(0xFFFFB4A9)
)

@Composable
fun TernakKUTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = TernakTypography,
        content = content
    )
}
