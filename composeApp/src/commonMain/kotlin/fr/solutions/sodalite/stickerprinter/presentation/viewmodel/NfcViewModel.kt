package fr.solutions.sodalite.stickerprinter.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import fr.solutions.sodalite.stickerprinter.domain.entity.NfcTag
import fr.solutions.sodalite.stickerprinter.domain.entity.TagData
import fr.solutions.sodalite.stickerprinter.domain.usecase.FetchTagDataUseCase
import fr.solutions.sodalite.stickerprinter.domain.usecase.ReadNfcTagUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Sealed hierarchy representing the possible states of the NFC scanning screen.
 */
sealed class NfcUiState {
    /** Initial state — the reader is active and waiting for a tag. */
    data object Idle : NfcUiState()

    /** A tag has been detected; its data is being fetched from the WebSocket. */
    data class TagDetected(val tag: NfcTag) : NfcUiState()

    /** Tag data has been successfully retrieved from the server. */
    data class DataLoaded(val tag: NfcTag, val tagData: TagData) : NfcUiState()

    /**
     * An error occurred during data retrieval.
     * [tag] is kept so the UI can still display the raw NFC content.
     */
    data class Error(val message: String, val tag: NfcTag? = null) : NfcUiState()
}

/**
 * ViewModel for the NFC scanning screen.
 *
 * Orchestrates two use cases:
 * 1. [ReadNfcTagUseCase] — subscribes to the NFC tag stream.
 * 2. [FetchTagDataUseCase] — retrieves tag-related data from the WebSocket.
 *
 * @property readNfcTagUseCase Provides the NFC scan stream.
 * @property fetchTagDataUseCase Fetches remote data for a scanned tag.
 */
class NfcViewModel(
    private val readNfcTagUseCase: ReadNfcTagUseCase,
    private val fetchTagDataUseCase: FetchTagDataUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow<NfcUiState>(NfcUiState.Idle)

    /** Observed by [fr.solutions.sodalite.stickerprinter.presentation.ui.NfcScreen]. */
    val uiState: StateFlow<NfcUiState> = _uiState.asStateFlow()

    init {
        observeTags()
    }

    private fun observeTags() {
        viewModelScope.launch {
            readNfcTagUseCase().collect { tag ->
                onTagDetected(tag)
            }
        }
    }

    private fun onTagDetected(tag: NfcTag) {
        _uiState.update { NfcUiState.TagDetected(tag) }
        viewModelScope.launch {
            runCatching { fetchTagDataUseCase(tag.id) }
                .onSuccess { data -> _uiState.update { NfcUiState.DataLoaded(tag, data) } }
                .onFailure { e ->
                    _uiState.update { NfcUiState.Error(e.message ?: "Erreur lors de la récupération des données", tag) }
                }
        }
    }

    /** Resets the state back to [NfcUiState.Idle] so another tag can be scanned. */
    fun resetScan() {
        _uiState.update { NfcUiState.Idle }
    }
}
