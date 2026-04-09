package fr.solutions.sodalite.stickerprinter

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import fr.solutions.sodalite.stickerprinter.presentation.ui.AuthScreen
import fr.solutions.sodalite.stickerprinter.presentation.ui.NfcScreen

/**
 * Root composable of the StickerPrinter application.
 *
 * Manages top-level navigation between the authentication screen and the NFC scanning
 * screen. Uses simple boolean state instead of a navigation library to keep the
 * dependency surface minimal.
 */
@Composable
fun App() {
    MaterialTheme {
        var isAuthenticated by remember { mutableStateOf(false) }

        if (isAuthenticated) {
            NfcScreen()
        } else {
            AuthScreen(onAuthenticated = { isAuthenticated = true })
        }
    }
}
