package ru.solarsolaroff.maxik

import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import ru.solarsolaroff.maxik.ai.DesktopSecretVault
import ru.solarsolaroff.maxik.data.Prefs
import ru.solarsolaroff.maxik.net.MaxClient
import ru.solarsolaroff.maxik.ui.App
import ru.solarsolaroff.maxik.ui.AppViewModel

/**
 * Desktop entry point. Reuses the same shared [App] composable and [AppViewModel]
 * as Android — only the storage backend and window host differ.
 */
fun main() =
    application {
        val prefs = Prefs(DesktopStorage())
        val viewModel = AppViewModel(prefs, MaxClient(), secrets = DesktopSecretVault())

        Window(
            onCloseRequest = ::exitApplication,
            title = "Maxik",
            state = rememberWindowState(width = 420.dp, height = 720.dp),
        ) {
            App(viewModel)
        }
    }
