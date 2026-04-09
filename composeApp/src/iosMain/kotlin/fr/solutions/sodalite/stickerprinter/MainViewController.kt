package fr.solutions.sodalite.stickerprinter

import androidx.compose.ui.window.ComposeUIViewController
import fr.solutions.sodalite.stickerprinter.di.appModules
import org.koin.core.context.startKoin

private var koinInitialised = false

/**
 * iOS entry point for the Compose Multiplatform application.
 *
 * Initialises Koin once on first call, then returns the root [ComposeUIViewController]
 * that hosts the [App] composable.
 */
fun MainViewController() = ComposeUIViewController {
    if (!koinInitialised) {
        koinInitialised = true
        startKoin { modules(appModules) }
    }
    App()
}
