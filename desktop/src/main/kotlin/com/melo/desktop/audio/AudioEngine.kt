package com.melo.desktop.audio

import kotlinx.coroutines.flow.StateFlow

/** Minimal contract for a desktop audio backend (mpv will implement it). */
interface AudioEngine {
    val isPlaying: StateFlow<Boolean>
    val positionMs: StateFlow<Long>
    val durationMs: StateFlow<Long>

    fun load(path: String)
    fun play()
    fun pause()
    fun seek(positionMs: Long)
    fun setVolume(volume: Float)
    fun release()
}
