package com.melo.desktop.audio

/** Creates two engines for the crossfade mixer; falls back to silent demo mode. */
object AudioEngineFactory {
    fun createPair(): Pair<AudioEngine, AudioEngine> = try {
        if (MpvAudioEngine.isAvailable()) {
            MpvAudioEngine() to MpvAudioEngine()
        } else {
            SilentAudioEngine() to SilentAudioEngine()
        }
    } catch (_: Throwable) {
        SilentAudioEngine() to SilentAudioEngine()
    }

    fun backendName(): String = if (MpvAudioEngine.isAvailable()) "mpv" else "demo silencioso"
}
