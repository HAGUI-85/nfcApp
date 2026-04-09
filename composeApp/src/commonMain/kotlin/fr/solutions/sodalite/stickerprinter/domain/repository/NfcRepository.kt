package fr.solutions.sodalite.stickerprinter.domain.repository

import fr.solutions.sodalite.stickerprinter.domain.entity.NfcTag
import kotlinx.coroutines.flow.Flow

/**
 * Contract for observing NFC tag scan events.
 *
 * Implementations must not import Koin, DTOs, or any IO/HTTP/SQL code.
 */
interface NfcRepository {

    /**
     * Returns a [Flow] that emits each [NfcTag] detected by the NFC reader.
     * The flow remains active as long as the reader is enabled.
     */
    fun observeTag(): Flow<NfcTag>
}
