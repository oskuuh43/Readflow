package com.oskuuh43.readflow.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColorScheme = lightColorScheme(
    primary = Purple40,
    secondary = PurpleGrey40,
    tertiary = Pink40,
    background = LightBackground,
    surface = LightSurface,
    onBackground = LightOnBackground,
    onSurface = LightOnSurface
)

private val DarkColorScheme = darkColorScheme(
    primary = Purple80,
    secondary = PurpleGrey80,
    tertiary = Pink80,
    background = DarkBackground,
    surface = DarkSurface,
    onBackground = DarkOnBackground,
    onSurface = DarkOnSurface
)

private val SepiaColorScheme = lightColorScheme(
    primary = Color(0xFF795C38),
    secondary = Color(0xFF8C7657),
    tertiary = Color(0xFF9A654F),
    background = SepiaBackground,
    surface = SepiaSurface,
    onBackground = SepiaOnBackground,
    onSurface = SepiaOnSurface
)

@Composable
fun ReadflowTheme(
    theme: String = "System",
    content: @Composable () -> Unit
) {
    val colorScheme = when (theme) {
        "Light" -> LightColorScheme
        "Dark" -> DarkColorScheme
        "Sepia" -> SepiaColorScheme
        else -> {
            // Follow Android's system theme.
            if (androidx.compose.foundation.isSystemInDarkTheme()) {
                DarkColorScheme
            } else {
                LightColorScheme
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}