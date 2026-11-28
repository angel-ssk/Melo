package com.melo.desktop.audio

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/**
 * Placeholder backend so the UI and crossfade state machine work before the
 * libVLC/mpv engine lands. It never emits sound.
 */
class SilentAudioEngine : AudioEngine {
    private val _isPlaying = MutableStateFlow(false)
    private val _positionMs = MutableStateFlow(0L)
    private val _durationMs = MutableStateFlow(0L)
    override val isPlaying: StateFlow<Boolean> = _isPlaying
    override val positionMs: StateFlow<Long> = _positionMs
    override val durationMs: StateFlow<Long> = _durationMs

    override fun load(path: String) {
        _positionMs.value = 0L
        _durationMs.value = 0L
    }

    override fun play() { _isPlaying.value = true }
    override fun pause() { _isPlaying.value = false }
    override fun seek(positionMs: Long) { _positionMs.value = positionMs }
    override fun setVolume(volume: Float) { /* no audio in demo backend */ }
    override fun release() { _isPlaying.value = false }
}
