package com.melo.desktop.audio

import com.sun.jna.Library
import com.sun.jna.Native
import com.sun.jna.Pointer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

/** Minimal JNA binding for libmpv (no code copied from any other project). */
interface MpvLib : Library {
    fun mpv_create(): Pointer
    fun mpv_initialize(mpv: Pointer): Int
    fun mpv_terminate_destroy(mpv: Pointer): Int
    fun mpv_set_property_string(mpv: Pointer, name: String, value: String): Int
    fun mpv_get_property_string(mpv: Pointer, name: String): Pointer?
    fun mpv_free(ptr: Pointer)
    fun mpv_command(mpv: Pointer, args: Array<String>): Int
}

/**
 * Real audio backend using libmpv. Requires mpv.dll / libmpv.so / libmpv.dylib
 * on the system library path. Falls back to SilentAudioEngine if unavailable.
 */
class MpvAudioEngine : AudioEngine {
    private val lib: MpvLib = loadLibrary()
    private val handle: Pointer = lib.mpv_create().also { lib.mpv_initialize(it) }
    private val lock = Any()

    private val _isPlaying = MutableStateFlow(false)
    private val _positionMs = MutableStateFlow(0L)
    private val _durationMs = MutableStateFlow(0L)
    override val isPlaying: StateFlow<Boolean> = _isPlaying
    override val positionMs: StateFlow<Long> = _positionMs
    override val durationMs: StateFlow<Long> = _durationMs

    private var volume = 1f
    private val scope = CoroutineScope(Dispatchers.IO + Job())
    private val pollJob: Job

    init {
        pollJob = scope.launch {
            while (true) {
                delay(200L)
                try {
                    val paused = property("pause") == "yes"
                    val pos = property("time-pos")?.toDoubleOrNull() ?: 0.0
                    val dur = property("duration")?.toDoubleOrNull() ?: 0.0
                    _isPlaying.value = !paused
                    _positionMs.value = (pos * 1000).toLong()
                    _durationMs.value = (dur * 1000).toLong()
                } catch (_: Exception) {
                    // mpv may be unavailable or busy; keep last known state
                }
            }
        }
    }

    private fun property(name: String): String? = synchronized(lock) {
        val ptr = lib.mpv_get_property_string(handle, name) ?: return@synchronized null
        try {
            ptr.getString(0)
        } finally {
            lib.mpv_free(ptr)
        }
    }

    private fun command(vararg args: String) {
        val array = arrayOf(*args)
        synchronized(lock) { lib.mpv_command(handle, array) }
    }

    private fun set(name: String, value: String) {
        synchronized(lock) { lib.mpv_set_property_string(handle, name, value) }
    }

    override fun load(path: String) {
        command("loadfile", path, "replace")
        _positionMs.value = 0L
        _durationMs.value = 0L
    }

    override fun play() = set("pause", "no")
    override fun pause() = set("pause", "yes")
    override fun seek(positionMs: Long) = command("seek", (positionMs / 1000.0).toString(), "absolute")
    override fun setVolume(volume: Float) {
        this.volume = volume.coerceIn(0f, 1f)
        set("volume", (this.volume * 100f).toInt().toString())
    }

    override fun release() {
        pollJob.cancel()
        synchronized(lock) { lib.mpv_terminate_destroy(handle) }
    }

    companion object {
        fun isAvailable(): Boolean = try {
            loadLibrary()
            true
        } catch (_: Throwable) {
            false
        }

        private fun loadLibrary(): MpvLib = try {
            Native.load("mpv", MpvLib::class.java)
        } catch (_: UnsatisfiedLinkError) {
            Native.load("mpv-2", MpvLib::class.java)
        }
    }
}
