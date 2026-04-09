package fr.solutions.sodalite.stickerprinter.data.datasource.remote

import fr.solutions.sodalite.stickerprinter.data.model.TagDataDto
import fr.solutions.sodalite.stickerprinter.data.model.WsRequestDto
import io.ktor.client.HttpClient
import io.ktor.client.plugins.websocket.webSocket
import io.ktor.websocket.Frame
import io.ktor.websocket.readText
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

/**
 * Remote data source that retrieves tag-related data via a WebSocket connection.
 *
 * Opens a short-lived WebSocket session: sends a [WsRequestDto] for the given tag ID,
 * waits for the response frame, then closes the session.
 *
 * @property httpClient The Ktor [HttpClient] configured with the WebSocket plugin.
 * @property wsBaseUrl The base WebSocket URL, e.g. `ws://your-api.com/ws/tags`.
 */
class WebSocketDataSource(
    private val httpClient: HttpClient,
    private val wsBaseUrl: String = "ws://your-api.com/ws/tags",
) {
    private val json = Json { ignoreUnknownKeys = true }

    /**
     * Opens a WebSocket session, sends the tag query, and returns the parsed [TagDataDto].
     *
     * @param tagId The UID of the scanned NFC tag.
     * @return [TagDataDto] returned by the server.
     * @throws Exception if the WebSocket connection or JSON parsing fails.
     */
    suspend fun fetchTagData(tagId: String): TagDataDto {
        var result: TagDataDto? = null
        httpClient.webSocket(wsBaseUrl) {
            val request = WsRequestDto(action = "get_tag_data", tagId = tagId)
            send(Frame.Text(json.encodeToString(request)))
            for (frame in incoming) {
                if (frame is Frame.Text) {
                    result = json.decodeFromString<TagDataDto>(frame.readText())
                    break
                }
            }
        }
        return result ?: throw IllegalStateException("No response received from WebSocket for tagId=$tagId")
    }
}
