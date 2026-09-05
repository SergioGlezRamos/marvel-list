package com.marvellist.core.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColors = lightColorScheme(
    primary = ComicRed,
    onPrimary = White,
    secondary = ComicYellow,
    onSecondary = Ink,
    background = Paper,
    onBackground = Ink,
    surface = White,
    onSurface = Ink,
    surfaceVariant = PaperShade,
    onSurfaceVariant = Ink,
    outline = Ink
)

private val DarkColors = darkColorScheme(
    primary = ComicRed,
    onPrimary = White,
    secondary = ComicYellow,
    onSecondary = Ink,
    background = Night,
    onBackground = Paper,
    surface = NightPanel,
    onSurface = Paper,
    surfaceVariant = NightTrack,
    onSurfaceVariant = Paper,
    outline = Ink
)

@Composable
fun MarvelListTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = ComicTypography,
        content = content
    )
}
