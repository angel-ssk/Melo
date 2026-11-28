package com.melo.desktop.ui.theme

import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/** Standard Material scale, kept so Material3 widgets look native. */
val MeloShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(40.dp)
)

/** Squircle used by cards, artwork and buttons. */
val SquircleShape = GenericShape { size, _ ->
    val radius = size.minDimension * 0.28f
    addRoundRect(RoundRect(0f, 0f, size.width, size.height, radius, radius))
}

/** 9-piece cookie — the Melo search identity. */
val Cookie9Shape = GenericShape { size, _ ->
    val cx = size.width / 2f
    val cy = size.height / 2f
    val base = size.minDimension / 2f * 0.86f
    val wave = size.minDimension / 2f * 0.14f
    val steps = 72
    for (i in 0..steps) {
        val angle = (i.toFloat() / steps) * 2f * PI.toFloat()
        val radius = base + wave * cos(9f * angle)
        val x = cx + radius * cos(angle)
        val y = cy + radius * sin(angle)
        if (i == 0) moveTo(x, y) else lineTo(x, y)
    }
    close()
}

/** Pentagon used by the Inicio navigation item. */
val PentagonShape = GenericShape { size, _ ->
    val cx = size.width / 2f
    val cy = size.height / 2f
    val radius = size.minDimension / 2f
    for (i in 0 until 5) {
        val angle = -PI.toFloat() / 2f + (i * 2f * PI.toFloat() / 5f)
        val x = cx + radius * cos(angle)
        val y = cy + radius * sin(angle)
        if (i == 0) moveTo(x, y) else lineTo(x, y)
    }
    close()
}

/** Soft blob used behind the player/hero. */
val MeloWaveShape = GenericShape { size, _ ->
    val w = size.width
    val h = size.height
    moveTo(w * 0.12f, h * 0.18f)
    cubicTo(w * 0.42f, -h * 0.08f, w * 0.86f, h * 0.10f, w * 0.94f, h * 0.44f)
    cubicTo(w * 1.04f, h * 0.78f, w * 0.72f, h * 1.06f, w * 0.40f, h * 0.94f)
    cubicTo(w * 0.08f, h * 0.84f, -h * 0.01f, h * 0.40f, w * 0.12f, h * 0.18f)
    close()
}
