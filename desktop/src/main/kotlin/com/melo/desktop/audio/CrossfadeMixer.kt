package com.melo.desktop.audio

import kotlinx.coroutines.delay

/**
 * Two-player crossfade, ported from Melo Android's MeloPlayerEngine +
 * MediaPlaybackService rules. No Android or media3 dependency.
 */
class CrossfadeMixer(
    first: AudioEngine,
    second: AudioEngine,
    private val onSwapped: (AudioEngine, AudioEngine) -> Unit = { _, _ -> }
) {
    private var active: AudioEngine = first
    private var standby: AudioEngine = second
    private var userVolume: Float = 1f

    val current: AudioEngine get() = active
    val isCrossfading: Boolean get() = transitioning
    private var transitioning = false

    fun setVolume(volume: Float) {
        userVolume = volume.coerceIn(0f, 1f)
        active.setVolume(userVolume)
    }

    fun play() = active.play()
    fun pause() = active.pause()
    fun seek(ms: Long) = active.seek(ms)

    suspend fun crossfadeTo(path: String, settings: TransitionSettings) {
        if (settings.mode == TransitionMode.NONE) {
            active.load(path)
            active.setVolume(userVolume)
            active.play()
            return
        }

        if (transitioning) return
        transitioning = true
        try {
            // Manual skips are capped exactly like Android (500–1200 ms).
            val duration = if (settings.isManualSkip) {
                settings.durationMs.coerceIn(500L, 1200L)
            } else {
                settings.durationMs.coerceAtLeast(500L)
            }

            standby.load(path)
            standby.setVolume(0f)
            standby.play()

            val steps = (duration / 16L).coerceAtLeast(1L)
            for (step in 0..steps) {
                val progress = step.toFloat() / steps.toFloat()
                active.setVolume(userVolume * calculateVolumeOut(progress, settings.curveOut))
                standby.setVolume(userVolume * calculateVolumeIn(progress, settings.curveIn))
                delay(16L)
            }

            val old = active
            active = standby
            standby = old
            active.setVolume(userVolume)
            standby.pause()
            standby.setVolume(0f)
            onSwapped(active, standby)
        } finally {
            transitioning = false
        }
    }

    fun release() {
        active.release()
        standby.release()
    }
}
