package com.marvellist.core.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColors = lightColorScheme(
    primary = DarkRed,
    onPrimary = White,
    secondary = MediumGrey,
    onSecondary = White,
    background = White,
    onBackground = Black,
    surface = White,
    onSurface = Black,
    surfaceVariant = LightGrey,
    onSurfaceVariant = MediumGrey,
    surfaceContainerHighest = LightGrey
)

private val DarkColors = darkColorScheme(
    primary = MarvelRed,
    onPrimary = White,
    secondary = LightGrey,
    onSecondary = Black,
    background = Black,
    onBackground = White,
    surface = Black,
    onSurface = White,
    surfaceVariant = MediumGrey,
    onSurfaceVariant = LightGrey,
    surfaceContainerHighest = MediumGrey
)

@Composable
fun MarvelListTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        content = content
    )
}
