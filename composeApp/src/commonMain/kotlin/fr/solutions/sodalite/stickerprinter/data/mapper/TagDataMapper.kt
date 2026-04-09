package fr.solutions.sodalite.stickerprinter.data.mapper

import fr.solutions.sodalite.stickerprinter.data.model.TagDataDto
import fr.solutions.sodalite.stickerprinter.domain.entity.TagData

/**
 * Maps [TagDataDto] (data layer) to [TagData] (domain layer).
 *
 * This function is the single conversion point between the data and domain layers
 * for tag-related remote data.
 */
fun TagDataDto.toDomain(): TagData = TagData(
    tagId = tagId,
    productName = productName,
    description = description,
    attributes = attributes,
)
