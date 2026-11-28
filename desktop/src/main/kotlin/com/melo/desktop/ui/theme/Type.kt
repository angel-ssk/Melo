package com.melo.desktop.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import com.melo.desktop.melo_desktop.generated.resources.Res
import com.melo.desktop.melo_desktop.generated.resources.nunito_variable
import org.jetbrains.compose.resources.Font
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/**
 * Nunito is the single typeface of Melo Desktop.
 * The variable TTF is the same one shipped by Melo Android (SIL OFL).
 */
@Composable
@OptIn(ExperimentalTextApi::class)
fun meloNunito(): FontFamily = FontFamily(
    Font(
        Res.font.nunito_variable,
        weight = FontWeight.Light,
        variationSettings = FontVariation.Settings(FontVariation.weight(FontWeight.Light.weight))
    ),
    Font(
        Res.font.nunito_variable,
        weight = FontWeight.Normal,
        variationSettings = FontVariation.Settings(FontVariation.weight(FontWeight.Normal.weight))
    ),
    Font(
        Res.font.nunito_variable,
        weight = FontWeight.Medium,
        variationSettings = FontVariation.Settings(FontVariation.weight(FontWeight.Medium.weight))
    ),
    Font(
        Res.font.nunito_variable,
        weight = FontWeight.SemiBold,
        variationSettings = FontVariation.Settings(FontVariation.weight(FontWeight.SemiBold.weight))
    ),
    Font(
        Res.font.nunito_variable,
        weight = FontWeight.Bold,
        variationSettings = FontVariation.Settings(FontVariation.weight(FontWeight.Bold.weight))
    ),
    Font(
        Res.font.nunito_variable,
        weight = FontWeight.ExtraBold,
        variationSettings = FontVariation.Settings(FontVariation.weight(FontWeight.ExtraBold.weight))
    ),
    Font(
        Res.font.nunito_variable,
        weight = FontWeight.Black,
        variationSettings = FontVariation.Settings(FontVariation.weight(FontWeight.Black.weight))
    )
)

@Composable
private fun style(weight: FontWeight, size: Int, line: Int, spacing: Float = 0f) = TextStyle(
    fontFamily = meloNunito(),
    fontWeight = weight,
    fontSize = size.sp,
    lineHeight = line.sp,
    letterSpacing = spacing.sp
)

@Composable
fun MeloTypography(): Typography = Typography(
    displayLarge = style(FontWeight.ExtraBold, 57, 64, -0.02f),
    displayMedium = style(FontWeight.ExtraBold, 45, 52, -0.02f),
    displaySmall = style(FontWeight.Bold, 36, 44, -0.01f),
    headlineLarge = style(FontWeight.Bold, 32, 40),
    headlineMedium = style(FontWeight.Bold, 28, 36),
    headlineSmall = style(FontWeight.SemiBold, 24, 32),
    titleLarge = style(FontWeight.Bold, 22, 28),
    titleMedium = style(FontWeight.SemiBold, 16, 24, 0.01f),
    titleSmall = style(FontWeight.SemiBold, 14, 20, 0.01f),
    bodyLarge = style(FontWeight.Normal, 16, 24, 0.01f),
    bodyMedium = style(FontWeight.Normal, 14, 20, 0.01f),
    bodySmall = style(FontWeight.Normal, 12, 16, 0.01f),
    labelLarge = style(FontWeight.Bold, 14, 20, 0.01f),
    labelMedium = style(FontWeight.SemiBold, 12, 16, 0.01f),
    labelSmall = style(FontWeight.Medium, 11, 16, 0.01f)
)
