package com.kayoi.pixelplayerdesktop.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.platform.Font
import androidx.compose.ui.unit.sp

private const val NunitoPath = "font/nunito_variable.ttf"

@OptIn(ExperimentalTextApi::class)
val Nunito = FontFamily(
    Font(NunitoPath, weight = FontWeight.Light, variationSettings = FontVariation.Settings(FontVariation.weight(300))),
    Font(NunitoPath, weight = FontWeight.Normal, variationSettings = FontVariation.Settings(FontVariation.weight(400))),
    Font(NunitoPath, weight = FontWeight.Medium, variationSettings = FontVariation.Settings(FontVariation.weight(500))),
    Font(NunitoPath, weight = FontWeight.SemiBold, variationSettings = FontVariation.Settings(FontVariation.weight(600))),
    Font(NunitoPath, weight = FontWeight.Bold, variationSettings = FontVariation.Settings(FontVariation.weight(700))),
    Font(NunitoPath, weight = FontWeight.ExtraBold, variationSettings = FontVariation.Settings(FontVariation.weight(800))),
    Font(NunitoPath, weight = FontWeight.Black, variationSettings = FontVariation.Settings(FontVariation.weight(900)))
)

/** Alias kept so existing screens keep compiling while the identity moves to Melo. */
val GoogleSansFlex = Nunito
val RoundedSans = Nunito

/** Melo's extra-rounded display family, derived from Nunito's weight axis. */
val SquashedYourMixFontFamily: FontFamily by lazy {
    try {
        val stream = Thread.currentThread().contextClassLoader.getResourceAsStream(NunitoPath)
        if (stream != null) {
            val bytes = stream.readBytes()
            val data = org.jetbrains.skia.Data.makeFromBytes(bytes)
            val baseTypeface = org.jetbrains.skia.FontMgr.default.makeFromData(data)
            if (baseTypeface != null) {
                val cloned = baseTypeface.makeClone(
                    arrayOf(org.jetbrains.skia.FontVariation("wght", 800f)),
                    0
                )
                return@lazy FontFamily(androidx.compose.ui.text.platform.Typeface(cloned))
            }
        }
    } catch (e: Exception) {
        e.printStackTrace()
    }
    Nunito
}

val Typography = Typography(
    displayLarge = TextStyle(fontFamily = RoundedSans, fontWeight = FontWeight.Bold, fontSize = 48.sp, lineHeight = 56.sp, letterSpacing = 0.sp),
    displayMedium = TextStyle(fontFamily = RoundedSans, fontWeight = FontWeight.Bold, fontSize = 36.sp, lineHeight = 44.sp, letterSpacing = 0.sp),
    displaySmall = TextStyle(fontFamily = RoundedSans, fontWeight = FontWeight.Normal, fontSize = 30.sp, lineHeight = 38.sp, letterSpacing = 0.sp),
    headlineLarge = TextStyle(fontFamily = RoundedSans, fontWeight = FontWeight.SemiBold, fontSize = 32.sp, lineHeight = 40.sp, letterSpacing = 0.sp),
    headlineMedium = TextStyle(fontFamily = RoundedSans, fontWeight = FontWeight.SemiBold, fontSize = 28.sp, lineHeight = 36.sp, letterSpacing = 0.sp),
    headlineSmall = TextStyle(fontFamily = RoundedSans, fontWeight = FontWeight.SemiBold, fontSize = 24.sp, lineHeight = 32.sp, letterSpacing = 0.sp),
    titleLarge = TextStyle(fontFamily = RoundedSans, fontWeight = FontWeight.Normal, fontSize = 22.sp, lineHeight = 28.sp, letterSpacing = 0.sp),
    titleMedium = TextStyle(fontFamily = RoundedSans, fontWeight = FontWeight.Medium, fontSize = 18.sp, lineHeight = 24.sp, letterSpacing = 0.15f.sp),
    titleSmall = TextStyle(fontFamily = RoundedSans, fontWeight = FontWeight.Medium, fontSize = 14.sp, lineHeight = 20.sp, letterSpacing = 0.1f.sp),
    bodyLarge = TextStyle(fontFamily = RoundedSans, fontWeight = FontWeight.Normal, fontSize = 16.sp, lineHeight = 24.sp, letterSpacing = 0.5f.sp),
    bodyMedium = TextStyle(fontFamily = RoundedSans, fontWeight = FontWeight.Normal, fontSize = 14.sp, lineHeight = 20.sp, letterSpacing = 0.25f.sp),
    bodySmall = TextStyle(fontFamily = RoundedSans, fontWeight = FontWeight.Normal, fontSize = 12.sp, lineHeight = 16.sp, letterSpacing = 0.4f.sp),
    labelLarge = TextStyle(fontFamily = RoundedSans, fontWeight = FontWeight.Medium, fontSize = 16.sp, lineHeight = 20.sp, letterSpacing = 0.1f.sp),
    labelMedium = TextStyle(fontFamily = RoundedSans, fontWeight = FontWeight.Medium, fontSize = 14.sp, lineHeight = 16.sp, letterSpacing = 0.5f.sp),
    labelSmall = TextStyle(fontFamily = RoundedSans, fontWeight = FontWeight.Medium, fontSize = 11.sp, lineHeight = 16.sp, letterSpacing = 0.5f.sp)
)
