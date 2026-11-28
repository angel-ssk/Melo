package com.kayoi.pixelplayerdesktop.presentation.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp

/**
 * Fondo del reproductor extendido: carátula muy difuminada teñida con los colores
 * de Melo y dos "orbes" de gradiente que flotan y rotan.
 *
 * Traducido de Melo Android (AlbumDetailScreen / FullScreenLyricsView): el fondo
 * se desactiva en modo ligero para equipos de gama baja.
 */
@Composable
fun MeloAnimatedBackdrop(
    artworkUri: String?,
    animate: Boolean = true,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val transition = rememberInfiniteTransition(label = "meloBackdrop")

    val driftX by transition.animateFloat(
        initialValue = -60f, targetValue = 60f,
        animationSpec = infiniteRepeatable(tween(7000, easing = LinearEasing), RepeatMode.Reverse),
        label = "meloDriftX"
    )
    val driftY by transition.animateFloat(
        initialValue = -40f, targetValue = 40f,
        animationSpec = infiniteRepeatable(tween(9000, easing = LinearEasing), RepeatMode.Reverse),
        label = "meloDriftY"
    )
    val pulse1 by transition.animateFloat(
        initialValue = 0.92f, targetValue = 1.08f,
        animationSpec = infiniteRepeatable(tween(5000, easing = LinearEasing), RepeatMode.Reverse),
        label = "meloPulse1"
    )
    val pulse2 by transition.animateFloat(
        initialValue = 1.05f, targetValue = 0.95f,
        animationSpec = infiniteRepeatable(tween(6500, easing = LinearEasing), RepeatMode.Reverse),
        label = "meloPulse2"
    )
    val rotation by transition.animateFloat(
        initialValue = 0f, targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(20000, easing = LinearEasing), RepeatMode.Restart),
        label = "meloRotation"
    )

    Box(modifier = modifier.fillMaxSize().background(Color(0xFF0B0D14))) {
        // Carátula difuminada y ampliada: el tinte sale de la propia imagen.
        Box(
            Modifier
                .fillMaxSize()
                .scale(1.35f)
                .blur(72.dp)
                .alpha(0.55f)
        ) {
            AsyncArtworkImage(
                artworkUri = artworkUri,
                targetSize = ArtworkSize.LARGE,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
                containerColor = Color(0xFF171A2B),
                contentDescription = null
            )
        }

        // Orbes animados de Melo (se detienen en modo ligero).
        if (animate) {
            Box(
                Modifier
                    .size(360.dp)
                    .align(Alignment.TopStart)
                    .offset(x = if (driftX > 0) driftX.dp else (-driftX).dp, y = driftY.dp)
                    .scale(pulse1)
                    .background(
                        Brush.radialGradient(
                            listOf(colors.primaryContainer.copy(alpha = 0.42f), Color.Transparent)
                        )
                    )
            )
            Box(
                Modifier
                    .size(440.dp)
                    .align(Alignment.BottomEnd)
                    .offset(x = -driftX.dp * 0.8f, y = -driftY.dp * 0.9f)
                    .scale(pulse2)
                    .background(
                        Brush.radialGradient(
                            listOf(colors.tertiaryContainer.copy(alpha = 0.38f), Color.Transparent)
                        )
                    )
            )
        }

        // Velo oscuro para que los textos y controles sigan siendo legibles.
        Box(
            Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color(0xFF0B0D14).copy(alpha = 0.30f),
                            Color(0xFF0B0D14).copy(alpha = 0.62f)
                        )
                    )
                )
        )
    }
}
