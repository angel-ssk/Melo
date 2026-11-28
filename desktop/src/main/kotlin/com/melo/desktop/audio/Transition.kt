package com.melo.desktop.audio

/** Ported from Melo Android: shared/data/model/Transition.kt (pure Kotlin). */
enum class TransitionMode { NONE, OVERLAP }

enum class Curve { LINEAR, EXP, LOG, S_CURVE, EQUAL_POWER }

data class TransitionSettings(
    val mode: TransitionMode = TransitionMode.OVERLAP,
    val durationMs: Long = 1200L,
    val curveIn: Curve = Curve.EQUAL_POWER,
    val curveOut: Curve = Curve.EQUAL_POWER,
    val isManualSkip: Boolean = false,
    val isSkipPrevious: Boolean = false
)
