package fr.solutions.sodalite.stickerprinter.data.mapper

import fr.solutions.sodalite.stickerprinter.data.model.NfcTagDto
import fr.solutions.sodalite.stickerprinter.domain.entity.NfcTag

/**
 * Maps [NfcTagDto] (data layer) to [NfcTag] (domain layer).
 *
 * This function is the single conversion point between the data and domain layers
 * for NFC tag objects.
 */
fun NfcTagDto.toDomain(): NfcTag = NfcTag(
    id = id,
    techList = techList,
    ndefMessage = ndefMessage,
)
