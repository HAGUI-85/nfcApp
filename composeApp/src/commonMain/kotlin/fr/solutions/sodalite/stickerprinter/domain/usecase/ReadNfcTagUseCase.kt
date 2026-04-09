package fr.solutions.sodalite.stickerprinter.domain.usecase

import fr.solutions.sodalite.stickerprinter.domain.entity.NfcTag
import fr.solutions.sodalite.stickerprinter.domain.repository.NfcRepository
import kotlinx.coroutines.flow.Flow

/**
 * Observes the NFC reader and emits each discovered [NfcTag].
 *
 * Single responsibility: exposes the NFC scan stream from [NfcRepository]
 * without any framework or IO dependency.
 *
 * @property nfcRepository The repository providing NFC scan events.
 */
class ReadNfcTagUseCase(private val nfcRepository: NfcRepository) {

    /**
     * Returns a cold [Flow] that emits every [NfcTag] detected by the reader.
     * The caller is responsible for collecting within an appropriate coroutine scope.
     */
    operator fun invoke(): Flow<NfcTag> = nfcRepository.observeTag()
}
