package fr.solutions.sodalite.stickerprinter.data.datasource.nfc

import fr.solutions.sodalite.stickerprinter.data.model.NfcTagDto
import kotlinx.coroutines.flow.SharedFlow

/**
 * Platform-agnostic NFC data source contract.
 *
 * Each platform provides its own `actual` implementation:
 * - Android: uses [NfcAdapter.ReaderCallback] via [android.nfc.NfcAdapter]
 * - iOS: uses [platform.CoreNFC.NFCTagReaderSession]
 *
 * The [tagFlow] hot stream emits one [NfcTagDto] per detected tag.
 */
expect class NfcDataSource() {
    /** Hot stream that emits a [NfcTagDto] each time a tag is detected. */
    val tagFlow: SharedFlow<NfcTagDto>
}
