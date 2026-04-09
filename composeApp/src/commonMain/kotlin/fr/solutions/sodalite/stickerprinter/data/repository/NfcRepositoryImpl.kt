package fr.solutions.sodalite.stickerprinter.data.repository

import fr.solutions.sodalite.stickerprinter.data.datasource.nfc.NfcDataSource
import fr.solutions.sodalite.stickerprinter.data.mapper.toDomain
import fr.solutions.sodalite.stickerprinter.domain.entity.NfcTag
import fr.solutions.sodalite.stickerprinter.domain.repository.NfcRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Concrete implementation of [NfcRepository].
 *
 * Bridges the platform-specific [NfcDataSource] to the domain layer by mapping
 * each emitted [fr.solutions.sodalite.stickerprinter.data.model.NfcTagDto] to a [NfcTag].
 *
 * @property nfcDataSource The platform NFC scanner data source.
 */
class NfcRepositoryImpl(private val nfcDataSource: NfcDataSource) : NfcRepository {

    override fun observeTag(): Flow<NfcTag> =
        nfcDataSource.tagFlow.map { it.toDomain() }
}
