package fr.solutions.sodalite.stickerprinter.data.repository

import fr.solutions.sodalite.stickerprinter.data.datasource.remote.WebSocketDataSource
import fr.solutions.sodalite.stickerprinter.data.mapper.toDomain
import fr.solutions.sodalite.stickerprinter.domain.entity.TagData
import fr.solutions.sodalite.stickerprinter.domain.repository.TagDataRepository

/**
 * Concrete implementation of [TagDataRepository].
 *
 * Delegates WebSocket requests to [WebSocketDataSource] and maps the response
 * DTO to the domain entity via [toDomain].
 *
 * @property webSocketDataSource The remote data source for WebSocket communication.
 */
class TagDataRepositoryImpl(
    private val webSocketDataSource: WebSocketDataSource,
) : TagDataRepository {

    override suspend fun fetchTagData(tagId: String): TagData =
        webSocketDataSource.fetchTagData(tagId).toDomain()
}
