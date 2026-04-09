package fr.solutions.sodalite.stickerprinter.data.model

/**
 * Data Transfer Object representing a raw NFC tag as read by the platform scanner.
 * Must not be exposed outside the `data` layer.
 *
 * @property id Hexadecimal UID of the tag.
 * @property techList Technologies supported by the scanned tag.
 * @property ndefMessage Optional NDEF payload string.
 */
data class NfcTagDto(
    val id: String,
    val techList: List<String>,
    val ndefMessage: String? = null,
)
