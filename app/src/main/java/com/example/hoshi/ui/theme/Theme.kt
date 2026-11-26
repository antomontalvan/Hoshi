package com.example.hoshi.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

/** Hoshi colors mapped to the Material 3 roles (primary, background, surface...). */
private val HoshiColorScheme = darkColorScheme(
    primary = HoshiLime,
    onPrimary = HoshiBlack,
    secondary = HoshiViolet,
    onSecondary = HoshiBlack,
    tertiary = HoshiPink,
    onTertiary = HoshiBlack,
    background = HoshiBlack,
    onBackground = HoshiWhite,
    surface = HoshiSurface,
    onSurface = HoshiWhite,
    onSurfaceVariant = HoshiGray
)

/**
 * Theme for the Compose part (detail screen). Always dark, like the rest of the app.
 * Every Composable inside HoshiTheme { } reads its colors from MaterialTheme.colorScheme.
 */
@Composable
fun HoshiTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = HoshiColorScheme,
        typography = Typography,
        content = content
    )
}
