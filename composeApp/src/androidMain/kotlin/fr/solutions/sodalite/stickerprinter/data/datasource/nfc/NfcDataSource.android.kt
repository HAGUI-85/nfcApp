package fr.solutions.sodalite.stickerprinter.data.datasource.nfc

import android.app.Activity
import android.nfc.NfcAdapter
import fr.solutions.sodalite.stickerprinter.data.model.NfcTagDto
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow

/**
 * Android implementation of [NfcDataSource].
 *
 * Uses [NfcAdapter.ReaderCallback] to receive raw [android.nfc.Tag] objects
 * from the Android NFC framework. The discovered tag UID is hex-encoded and
 * emitted to [tagFlow].
 *
 * Lifecycle management is the responsibility of the host Activity:
 * - Call [enableReaderMode] in `onResume`
 * - Call [disableReaderMode] in `onPause`
 */
actual class NfcDataSource actual constructor() {

    private val _tagFlow = MutableSharedFlow<NfcTagDto>(extraBufferCapacity = 1)

    /** Hot stream emitting one [NfcTagDto] per detected NFC tag. */
    actual val tagFlow: SharedFlow<NfcTagDto> = _tagFlow.asSharedFlow()

    private var nfcAdapter: NfcAdapter? = null

    private val readerCallback = NfcAdapter.ReaderCallback { tag ->
        val id = tag.id.joinToString("") { byte -> "%02X".format(byte) }
        val dto = NfcTagDto(
            id = id,
            techList = tag.techList?.toList() ?: emptyList(),
        )
        _tagFlow.tryEmit(dto)
    }

    /**
     * Registers the NFC reader callback with the given [activity].
     * Must be called from `Activity.onResume`.
     *
     * @param activity The foreground Activity hosting the NFC reader.
     */
    fun enableReaderMode(activity: Activity) {
        nfcAdapter = NfcAdapter.getDefaultAdapter(activity)
        nfcAdapter?.enableReaderMode(
            activity,
            readerCallback,
            NfcAdapter.FLAG_READER_NFC_A or
                NfcAdapter.FLAG_READER_NFC_B or
                NfcAdapter.FLAG_READER_NFC_F or
                NfcAdapter.FLAG_READER_NFC_V or
                NfcAdapter.FLAG_READER_NO_PLATFORM_SOUNDS,
            null,
        )
    }

    /**
     * Unregisters the NFC reader callback from the given [activity].
     * Must be called from `Activity.onPause`.
     *
     * @param activity The foreground Activity that previously enabled reader mode.
     */
    fun disableReaderMode(activity: Activity) {
        nfcAdapter?.disableReaderMode(activity)
        nfcAdapter = null
    }
}
