package fr.chronopost.nfc

import android.app.Activity
import android.content.Context
import android.nfc.NfcAdapter
import android.nfc.NfcManager
import android.nfc.Tag
import android.os.Bundle
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import timber.log.Timber

/**
 * Manages NFC interactions for the Chronopost application.
 *
 * This class simplifies the process of enabling and disabling NFC reader mode,
 * handling the lifecycle of NFC operations in alignment with the activity's lifecycle.
 * It is designed to be used as a lifecycle observer, automatically managing
 * the NFC reader mode based on the activity's onResume and onPause events.
 *
 * @property activity The activity that hosts the NFC functionality.
 * @property onTagDiscovered A callback function that is invoked when an NFC tag is discovered.
 *                           The discovered tag is passed as a parameter to this function.
 */
class ChronoNFCManager(
    private val activity: Activity,
    private val onTagDiscovered: (Tag) -> Unit
) : DefaultLifecycleObserver {
    private val manager: NfcManager? by lazy {
        activity.getSystemService(Context.NFC_SERVICE) as? NfcManager
    }
    private val adapter: NfcAdapter? by lazy { if (!isNfcSupported()) null else manager?.defaultAdapter }

    private val readerCallback = NfcAdapter.ReaderCallback { tag ->
        // This runs on a Binder thread
        if (activity.isDestroyed || activity.isFinishing) return@ReaderCallback

        Timber.d("NfcAdapter.ReaderCallback | onTagDiscovered() | Tag discovered : $tag")
        onTagDiscovered.invoke(tag)
    }


    //////////////////////////////////////////////////////
    //
    // OVERRIDE METHODS
    //
    //////////////////////////////////////////////////////
    override fun onPause(owner: LifecycleOwner) {
        Timber.e("onPause(owner) | owner: $owner")
        disableReaderMode()
    }

    override fun onResume(owner: LifecycleOwner) {
        Timber.d("onResume(owner) | owner: $owner")
        enableReaderMode()
    }


    //////////////////////////////////////////////////////
    //
    // CLASS METHODS
    //
    //////////////////////////////////////////////////////
    /**
     * Checks if the device supports NFC.
     *
     * @return `true` if NFC is supported, `false` otherwise.
     */
    fun isNfcSupported() = null != manager

    /**
     * Enables the NFC reader mode for the provided activity.
     * It configures the adapter to scan for NFC-A tags and disables platform sounds.
     */
    fun enableReaderMode() {
        adapter?.let { adapter ->
            Timber.d("enableReaderMode()")

            val options = Bundle()

            // Work around for some broken Nfc firmware implementations that poll the card too fast
            options.putInt(NfcAdapter.EXTRA_READER_PRESENCE_CHECK_DELAY, 250)

            // Enable ReaderMode for all types of card and disable platform sounds
            // the option NfcAdapter.FLAG_READER_SKIP_NDEF_CHECK is NOT set
            // to get the data of the tag afer reading
            adapter.enableReaderMode(
                activity,
                readerCallback,
                NfcAdapter.FLAG_READER_NFC_A or
                        NfcAdapter.FLAG_READER_SKIP_NDEF_CHECK or
                        NfcAdapter.FLAG_READER_NO_PLATFORM_SOUNDS,
                options
            )
        } ?: run {
            Timber.e("enableReaderMode() | NFCAdapter is null")
        }
    }

    /**
     * Disables the NFC reader mode for the provided activity.
     */
    fun disableReaderMode() {
        Timber.e("disableReaderMode()")
        adapter?.disableReaderMode(activity) ?: run {
            Timber.e("disableReaderMode() | NFCAdapter is null")
        }
    }
}
