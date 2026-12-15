package com.fitnotesbetter.app.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color

/**
 * Flat, high-contrast palette in the spirit of the original FitNotes: light grey page,
 * strong blue action bar, flat-UI accent colours. Dark theme is charcoal.
 */
object FnColors {
    val Blue = Color(0xFF3498DB)
    val BlueDark = Color(0xFF2980B9)
    val Holo = Color(0xFF33B5E5)
    val Green = Color(0xFF2ECC71)
    val GreenDark = Color(0xFF27AE60)
    val Red = Color(0xFFE74C3C)
    val RedDark = Color(0xFFC0392B)
    val Turquoise = Color(0xFF1ABC9C)
    val Gold = Color(0xFFFBC02D)

    val LightBackground = Color(0xFFF3F3F3)
    val LightSurface = Color(0xFFFFFFFF)
    val LightDivider = Color(0xFFDDDDDD)
    val LightText = Color(0xFF333333)
    val LightTextSecondary = Color(0xFF777777)

    val DarkBackground = Color(0xFF222222)
    val DarkSurface = Color(0xFF333333)
    val DarkDivider = Color(0xFF555555)
    val DarkText = Color(0xFFEEEEEE)
    val DarkTextSecondary = Color(0xFF999999)

    /** Category colours, assigned by index when a category has no colour of its own. */
    val Category = listOf(
        Color(0xFFE74C3C), Color(0xFFE67E22), Color(0xFFF1C40F), Color(0xFF2ECC71),
        Color(0xFF1ABC9C), Color(0xFF3498DB), Color(0xFF9B59B6), Color(0xFF95A5A6),
    )
}

private val LightScheme = lightColorScheme(
    primary = FnColors.Blue, onPrimary = Color.White,
    primaryContainer = Color(0xFFD6EAF8), onPrimaryContainer = FnColors.BlueDark,
    secondary = FnColors.Turquoise, onSecondary = Color.White,
    tertiary = FnColors.Green, error = FnColors.Red,
    background = FnColors.LightBackground, onBackground = FnColors.LightText,
    surface = FnColors.LightSurface, onSurface = FnColors.LightText,
    surfaceVariant = Color(0xFFEAEAEA), onSurfaceVariant = FnColors.LightTextSecondary,
    outline = FnColors.LightDivider, outlineVariant = FnColors.LightDivider,
    surfaceContainer = FnColors.LightSurface, surfaceContainerHigh = FnColors.LightSurface,
    surfaceContainerLow = FnColors.LightSurface, surfaceContainerHighest = Color(0xFFEAEAEA),
)

private val DarkScheme = darkColorScheme(
    primary = FnColors.Blue, onPrimary = Color.White,
    primaryContainer = Color(0xFF1F4E6E), onPrimaryContainer = Color(0xFFD6EAF8),
    secondary = FnColors.Turquoise, onSecondary = Color.White,
    tertiary = FnColors.Green, error = FnColors.Red,
    background = FnColors.DarkBackground, onBackground = FnColors.DarkText,
    surface = FnColors.DarkSurface, onSurface = FnColors.DarkText,
    surfaceVariant = Color(0xFF444444), onSurfaceVariant = FnColors.DarkTextSecondary,
    outline = FnColors.DarkDivider, outlineVariant = FnColors.DarkDivider,
    surfaceContainer = FnColors.DarkSurface, surfaceContainerHigh = FnColors.DarkSurface,
    surfaceContainerLow = FnColors.DarkSurface, surfaceContainerHighest = Color(0xFF444444),
)

/** Fixed colours (no dynamic colour) so screenshots and devices render the same. */
@Composable
fun FitNotesTheme(darkTheme: Boolean = false, content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = if (darkTheme) DarkScheme else LightScheme) {
        Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) { content() }
    }
}
