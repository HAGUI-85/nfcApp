package fr.solutions.sodalite.stickerprinter.domain.entity

/**
 * Domain data associated with a specific NFC tag, retrieved from the remote WebSocket server.
 *
 * @property tagId The identifier of the NFC tag this data belongs to.
 * @property productName Human-readable product name linked to the tag.
 * @property description Detailed description of the item linked to the tag.
 * @property attributes Arbitrary key-value metadata associated with the tag.
 */
data class TagData(
    val tagId: String,
    val productName: String,
    val description: String,
    val attributes: Map<String, String>,
)
