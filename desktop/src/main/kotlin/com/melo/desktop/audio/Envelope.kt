package com.melo.desktop.audio

import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin

/** Ported from Melo Android: util/Envelope.kt (pure Kotlin). */
fun envelope(progress: Float, curve: Curve): Float {
    val p = progress.coerceIn(0f, 1f)
    return when (curve) {
        Curve.LINEAR -> p
        Curve.EXP -> p.pow(2f)
        Curve.LOG -> 1f - (1f - p).pow(2f)
        Curve.S_CURVE -> p * p * (3f - 2f * p)
        Curve.EQUAL_POWER -> sin(p * Math.PI.toFloat() / 2f)
    }
}

fun calculateVolumeIn(progress: Float, curve: Curve): Float = envelope(progress, curve)

fun calculateVolumeOut(progress: Float, curve: Curve): Float {
    // Equal-power keeps cos²+sin² = 1 so there is no loudness dip.
    return when (curve) {
        Curve.EQUAL_POWER -> cos(progress.coerceIn(0f, 1f) * Math.PI.toFloat() / 2f)
        else -> 1f - envelope(progress, curve)
    }
}
