package fr.solutions.sodalite.stickerprinter.data.model

import kotlinx.serialization.Serializable

/**
 * Data Transfer Object for tag-related data received from the WebSocket server.
 * Must not be exposed outside the `data` layer.
 *
 * @property tagId Identifier matching the scanned NFC tag.
 * @property productName Name of the product associated with the tag.
 * @property description Product description.
 * @property attributes Arbitrary key-value metadata.
 */
@Serializable
data class TagDataDto(
    val tagId: String,
    val productName: String,
    val description: String,
    val attributes: Map<String, String> = emptyMap(),
)
