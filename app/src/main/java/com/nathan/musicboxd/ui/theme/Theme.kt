package com.nathan.musicboxd.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val MusicboxdColors = darkColorScheme(
    primary = SpotifyGreen,
    onPrimary = PureBlack,
    primaryContainer = DeepGreen,
    onPrimaryContainer = TextPrimary,
    secondary = BrightGreen,
    onSecondary = PureBlack,
    background = PureBlack,
    onBackground = TextPrimary,
    surface = Surface1,
    onSurface = TextPrimary,
    surfaceContainer = Surface2,
    surfaceContainerHigh = Surface3,
    surfaceVariant = Surface3,
    onSurfaceVariant = TextMuted,
    outline = TextMuted
)

val Typography = Typography()

@Composable
fun MusicboxdTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = MusicboxdColors,
        typography = Typography,
        content = content
    )
}