package com.melo.desktop.data

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File

/** Desktop JSON settings — mirrors the useful keys of Melo Android, no bloat. */
@Serializable
data class MeloSettingsData(
    val darkTheme: Boolean = false,
    val basicMode: Boolean = false,
    val crossfade: Boolean = true,
    val crossfadeDurationMs: Long = 1200L,
    val crossfadeOnSkip: Boolean = true,
    val repeatOne: Boolean = false,
    val shuffle: Boolean = false,
    val libraryFolders: List<String> = emptyList(),
    val showLyrics: Boolean = true,
    val uiScale: Float = 1f // 0.85 compacto · 1 normal · 1.15 grande
)

class SettingsStore(private val file: File = File(System.getProperty("user.home"), ".melo/desktop-settings.json")) {
    private val json = Json { prettyPrint = true; ignoreUnknownKeys = true }
    private val _settings = MutableStateFlow(load())
    val settings: StateFlow<MeloSettingsData> = _settings.asStateFlow()

    private fun load(): MeloSettingsData = try {
        if (file.exists()) json.decodeFromString<MeloSettingsData>(file.readText()) else MeloSettingsData()
    } catch (_: Exception) {
        MeloSettingsData()
    }

    private fun save() {
        file.parentFile?.mkdirs()
        file.writeText(json.encodeToString(_settings.value))
    }

    fun update(block: (MeloSettingsData) -> MeloSettingsData) {
        _settings.value = block(_settings.value)
        save()
    }
}
