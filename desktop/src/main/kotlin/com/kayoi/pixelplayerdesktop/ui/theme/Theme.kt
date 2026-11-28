package com.kayoi.pixelplayerdesktop.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

val LocalMeloDarkTheme = staticCompositionLocalOf { false }

val DarkColorScheme = darkColorScheme(
    primary = MeloPurplePrimary,
    secondary = MeloPink,
    tertiary = MeloOrange,
    background = MeloPurpleDark,
    surface = MeloSurface,
    surfaceVariant = Color(0xFF382A54),
    onPrimary = Color(0xFF2A0054),
    onSecondary = Color(0xFF4A0025),
    onTertiary = Color(0xFF4E1600),
    onBackground = MeloWhite,
    onSurface = MeloLightPurple,
    onSurfaceVariant = Color(0xFFCBC4D8),
    error = Color(0xFFFF5252),
    onError = MeloWhite
)

val LightColorScheme = lightColorScheme(
    primary = LightPrimary,
    onPrimary = MeloWhite,
    primaryContainer = LightPrimaryContainer,
    onPrimaryContainer = LightOnPrimaryContainer,
    secondary = MeloPink,
    onSecondary = MeloWhite,
    secondaryContainer = MeloPink.copy(alpha = 0.15f),
    onSecondaryContainer = MeloPink.copy(alpha = 0.85f),
    tertiary = MeloOrange,
    onTertiary = MeloBlack,
    background = LightBackground,
    onBackground = LightOnSurface,
    surface = LightSurface,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightOnSurfaceVariant,
    outline = LightOutline,
    outlineVariant = LightOutline.copy(alpha = 0.6f),
    surfaceTint = LightPrimary,
    error = Color(0xFFD32F2F),
    onError = MeloWhite
)

@Composable
fun MeloTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    colorSchemeOverride: ColorScheme? = null,
    content: @Composable () -> Unit
) {
    val finalColorScheme = colorSchemeOverride ?: if (darkTheme) DarkColorScheme else LightColorScheme

    CompositionLocalProvider(LocalMeloDarkTheme provides darkTheme) {
        MaterialTheme(
            colorScheme = finalColorScheme,
            typography = Typography,
            shapes = Shapes,
            content = content
        )
    }
}
