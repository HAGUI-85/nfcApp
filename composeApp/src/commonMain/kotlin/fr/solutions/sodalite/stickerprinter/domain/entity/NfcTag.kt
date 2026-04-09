package fr.solutions.sodalite.stickerprinter.domain.entity

/**
 * Represents a physical NFC tag that has been scanned by the device.
 *
 * @property id The unique hexadecimal identifier of the tag (UID).
 * @property techList The list of NFC technology types supported by the tag.
 * @property ndefMessage Optional raw NDEF message payload extracted from the tag.
 */
data class NfcTag(
    val id: String,
    val techList: List<String>,
    val ndefMessage: String? = null,
)
