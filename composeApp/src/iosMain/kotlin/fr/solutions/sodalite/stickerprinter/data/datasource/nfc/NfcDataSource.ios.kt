package fr.solutions.sodalite.stickerprinter.data.datasource.nfc

import fr.solutions.sodalite.stickerprinter.data.model.NfcTagDto
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import platform.CoreNFC.NFCNDEFMessage
import platform.CoreNFC.NFCNDEFReaderSession
import platform.CoreNFC.NFCNDEFReaderSessionDelegateProtocol
import platform.Foundation.NSError
import platform.darwin.NSObject

/**
 * iOS implementation of [NfcDataSource].
 *
 * Uses [NFCNDEFReaderSession] (CoreNFC) to scan NDEF tags. The payload of the
 * first NDEF record is base64-encoded and used as the tag identifier.
 *
 * **iOS project requirements:**
 * - Add `NFCReaderUsageDescription` key to `Info.plist`
 * - Enable the Near Field Communication Tag Reading entitlement
 * - Link `CoreNFC.framework` (Xcode → Build Phases → Link Binary With Libraries)
 */
actual class NfcDataSource actual constructor() :
    NSObject(),
    NFCNDEFReaderSessionDelegateProtocol {

    private val _tagFlow = MutableSharedFlow<NfcTagDto>(extraBufferCapacity = 1)

    /** Hot stream emitting one [NfcTagDto] per detected NFC tag. */
    actual val tagFlow: SharedFlow<NfcTagDto> = _tagFlow.asSharedFlow()

    private var session: NFCNDEFReaderSession? = null

    /** Starts a new CoreNFC scanning session. Safe to call multiple times. */
    fun startScanning() {
        session = NFCNDEFReaderSession(
            delegate = this,
            queue = null,
            invalidateAfterFirstRead = false,
        ).also {
            it.alertMessage = "Approchez le tag NFC"
            it.begin()
        }
    }

    /** Invalidates the active CoreNFC session. */
    fun stopScanning() {
        session?.invalidateSession()
        session = null
    }

    // region NFCNDEFReaderSessionDelegateProtocol

    override fun readerSession(
        session: NFCNDEFReaderSession,
        didDetectNDEFs: List<*>,
    ) {
        val messages = didDetectNDEFs.filterIsInstance<NFCNDEFMessage>()
        val firstRecord = messages.firstOrNull()?.records?.firstOrNull()
        val payloadId = firstRecord?.payload
            ?.base64EncodedStringWithOptions(0u)
            ?: return

        _tagFlow.tryEmit(
            NfcTagDto(
                id = payloadId,
                techList = listOf("NDEF"),
                ndefMessage = payloadId,
            ),
        )
    }

    override fun readerSession(
        session: NFCNDEFReaderSession,
        didInvalidateWithError: NSError,
    ) {
        // Session ended (either completed or error). No-op for now.
    }

    // endregion
}
