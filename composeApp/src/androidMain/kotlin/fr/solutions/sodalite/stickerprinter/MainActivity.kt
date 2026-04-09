package fr.solutions.sodalite.stickerprinter

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import fr.solutions.sodalite.stickerprinter.data.datasource.nfc.NfcDataSource
import org.koin.android.ext.android.inject

/**
 * Single Activity host for the Compose Multiplatform application.
 *
 * Manages the NFC reader lifecycle by enabling/disabling the [NfcDataSource]
 * reader mode in sync with the Activity's foreground state (`onResume`/`onPause`).
 */
class MainActivity : ComponentActivity() {

    private val nfcDataSource: NfcDataSource by inject()

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            App()
        }
    }

    override fun onResume() {
        super.onResume()
        nfcDataSource.enableReaderMode(this)
    }

    override fun onPause() {
        super.onPause()
        nfcDataSource.disableReaderMode(this)
    }
}
