package fr.solutions.sodalite.stickerprinter.domain.repository

import fr.solutions.sodalite.stickerprinter.domain.entity.TagData

/**
 * Contract for fetching remote data associated with a scanned NFC tag.
 *
 * Implementations must not import Koin, DTOs, or any IO/HTTP/SQL code.
 */
interface TagDataRepository {

    /**
     * Fetches [TagData] from the remote WebSocket server for the given [tagId].
     *
     * @param tagId The unique identifier of the scanned NFC tag.
     * @return The [TagData] associated with [tagId].
     * @throws Exception if the connection or data retrieval fails.
     */
    suspend fun fetchTagData(tagId: String): TagData
}
