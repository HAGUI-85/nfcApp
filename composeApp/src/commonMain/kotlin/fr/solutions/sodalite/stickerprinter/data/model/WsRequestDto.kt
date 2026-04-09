package fr.solutions.sodalite.stickerprinter.data.model

import kotlinx.serialization.Serializable

/**
 * WebSocket request payload sent to the server to retrieve tag data.
 * Must not be exposed outside the `data` layer.
 *
 * @property action The action identifier for the server to route the request.
 * @property tagId The NFC tag UID for which data should be retrieved.
 */
@Serializable
data class WsRequestDto(
    val action: String,
    val tagId: String,
)
