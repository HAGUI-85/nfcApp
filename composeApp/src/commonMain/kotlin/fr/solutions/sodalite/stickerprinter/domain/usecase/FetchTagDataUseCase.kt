package fr.solutions.sodalite.stickerprinter.domain.usecase

import fr.solutions.sodalite.stickerprinter.domain.entity.TagData
import fr.solutions.sodalite.stickerprinter.domain.repository.TagDataRepository

/**
 * Fetches remote data associated with a scanned NFC tag via the WebSocket channel.
 *
 * Single responsibility: retrieves [TagData] from [TagDataRepository] for a given tag ID.
 * No framework or IO dependency is allowed in this class.
 *
 * @property tagDataRepository The repository handling remote tag data retrieval.
 */
class FetchTagDataUseCase(private val tagDataRepository: TagDataRepository) {

    /**
     * Executes the fetch for the given [tagId].
     *
     * @param tagId Unique identifier of the scanned NFC tag.
     * @return [TagData] linked to the tag.
     * @throws Exception if the WebSocket request fails.
     */
    suspend operator fun invoke(tagId: String): TagData =
        tagDataRepository.fetchTagData(tagId)
}
