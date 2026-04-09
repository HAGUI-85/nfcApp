package fr.solutions.sodalite.stickerprinter

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import fr.solutions.sodalite.stickerprinter.presentation.ui.AuthScreen
import fr.solutions.sodalite.stickerprinter.presentation.ui.NfcScreen
import fr.solutions.sodalite.stickerprinter.presentation.ui.StickerPrinterTheme

/**
 * Root composable — applies the [StickerPrinterTheme] and routes between
 * the authentication screen and the NFC scanning screen.
 */
@Composable
fun App() {
    StickerPrinterTheme {
        var isAuthenticated by remember { mutableStateOf(false) }

        if (isAuthenticated) {
            NfcScreen()
        } else {
            AuthScreen(onAuthenticated = { isAuthenticated = true })
        }
    }
}
