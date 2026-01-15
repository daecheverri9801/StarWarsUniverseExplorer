package com.example.starwarsuniverseexplorer.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val DarkColorScheme = darkColorScheme(
    primary = SwYellow,
    onPrimary = SwBlack,

    secondary = SwYellowSoft,
    onSecondary = SwBlack,

    background = SwBlack,
    onBackground = SwText,

    surface = SwSurface,
    onSurface = SwText,

    surfaceVariant = SwSurfaceVariant,
    onSurfaceVariant = SwTextMuted,

    error = SwError,
    onError = SwBlack
)

@Composable
fun StarWarsUniverseExplorerTheme(
    darkTheme: Boolean = isSystemInDarkTheme(), // normalmente true
    content: @Composable () -> Unit
) {
    // Solo definimos dark scheme para mantener identidad visual consistente.
    MaterialTheme(
        colorScheme = DarkColorScheme,
        typography = Typography,
        content = content
    )
}
