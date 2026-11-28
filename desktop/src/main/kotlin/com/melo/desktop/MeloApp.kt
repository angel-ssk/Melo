package com.melo.desktop

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import kotlin.system.exitProcess
import com.melo.desktop.data.SettingsStore
import com.melo.desktop.ui.MeloShell
import com.melo.desktop.ui.theme.MeloTheme

fun main() = application {
    Window(
        onCloseRequest = { exitProcess(0) },
        title = "Melo — Tu música, tu Melo",
        resizable = true
    ) {
        MeloTheme {
            MeloShell(SettingsStore())
        }
    }
}
