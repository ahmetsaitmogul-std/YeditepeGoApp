package com.yeditepe.go.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

const val DARK_THEME_READY = false

private val LightColors = lightColorScheme(
    primary = Pink,
    onPrimary = White,
    secondary = Blue,
    onSecondary = White,
    tertiary = Matcha,
    background = Background,
    onBackground = Charcoal,
    surface = White,
    onSurface = Charcoal,
    onSurfaceVariant = GreyText,
)

private val DarkColors = darkColorScheme(
    primary = Pink,
    onPrimary = White,
    secondary = Blue,
    onSecondary = White,
    tertiary = Matcha,
    background = Charcoal,
    onBackground = Background,
    surface = CameraBackground,
    onSurface = White,
    onSurfaceVariant = GreyTextLocked,
)

@Composable
fun YeditepeGoTheme(
    darkTheme: Boolean = DARK_THEME_READY && isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        content = content,
    )
}
