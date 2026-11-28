package com.melo.desktop.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

val LocalMeloDarkTheme = staticCompositionLocalOf { false }

/** Light scheme derived from the Melo launcher artwork. */
private val LightColors = lightColorScheme(
    primary = PresetDefaultSeed,
    onPrimary = Color.White,
    primaryContainer = MeloWaveAccent,
    onPrimaryContainer = Color(0xFF1B0F3C),
    secondary = Color(0xFF6A4FA3),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFEDE5FF),
    onSecondaryContainer = Color(0xFF2A2046),
    tertiary = Color(0xFFB08CFF),
    onTertiary = Color(0xFF261456),
    tertiaryContainer = Color(0xFFF0E8FF),
    onTertiaryContainer = Color(0xFF2A1B4D),
    background = MeloLightSurface,
    onBackground = Color(0xFF1B1727),
    surface = Color.White,
    onSurface = Color(0xFF1B1727),
    surfaceVariant = Color(0xFFF4EFFF),
    onSurfaceVariant = Color(0xFF57516B),
    outline = Color(0xFFCFC5E6),
    outlineVariant = Color(0xFFDCD4EE)
)

/** Dark scheme, AMOLED-friendly like the Android app. */
private val DarkColors = darkColorScheme(
    primary = Color(0xFFCBB8FF),
    onPrimary = Color(0xFF261456),
    primaryContainer = Color(0xFF3B2A6B),
    onPrimaryContainer = Color(0xFFEDE5FF),
    secondary = Color(0xFFB79BFF),
    onSecondary = Color(0xFF2A1F47),
    secondaryContainer = Color(0xFF2C2644),
    onSecondaryContainer = Color(0xFFE4DAFF),
    tertiary = Color(0xFFD4C1FF),
    onTertiary = Color(0xFF2A1B4D),
    tertiaryContainer = Color(0xFF342852),
    onTertiaryContainer = Color(0xFFEFE7FF),
    background = MeloDarkSurface,
    onBackground = Color(0xFFF4EFFF),
    surface = Color(0xFF1E1A2D),
    onSurface = Color(0xFFF2EEFF),
    surfaceVariant = Color(0xFF242036),
    onSurfaceVariant = Color(0xFFBDB4D4),
    outline = Color(0xFF4A4260),
    outlineVariant = Color(0xFF3B3452)
)

@Composable
fun MeloTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(LocalMeloDarkTheme provides darkTheme) {
        MaterialTheme(
            colorScheme = if (darkTheme) DarkColors else LightColors,
            typography = MeloTypography(),
            shapes = MeloShapes,
            content = content
        )
    }
}
