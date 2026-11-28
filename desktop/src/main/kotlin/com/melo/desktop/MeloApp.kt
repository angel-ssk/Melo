package com.melo.desktop

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import com.melo.desktop.data.SettingsStore
import com.melo.desktop.ui.MeloShell
import com.melo.desktop.ui.theme.MeloTheme
import kotlin.system.exitProcess

fun main() = application {
    val settingsStore = SettingsStore()
    Window(
        onCloseRequest = { exitProcess(0) },
        title = "Melo — Tu música, tu Melo",
        resizable = true
    ) {
        val settings by settingsStore.settings.collectAsState()
        val density = LocalDensity.current
        androidx.compose.runtime.CompositionLocalProvider(
            LocalDensity provides Density(
                density.density * settings.uiScale,
                density.fontScale * settings.uiScale
            )
        ) {
            MeloTheme {
                MeloShell(settingsStore)
            }
        }
    }
}
