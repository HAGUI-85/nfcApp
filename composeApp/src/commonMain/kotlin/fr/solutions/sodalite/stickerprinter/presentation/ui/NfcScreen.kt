package fr.solutions.sodalite.stickerprinter.presentation.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import fr.solutions.sodalite.stickerprinter.domain.entity.NfcTag
import fr.solutions.sodalite.stickerprinter.domain.entity.TagData
import fr.solutions.sodalite.stickerprinter.presentation.viewmodel.NfcUiState
import fr.solutions.sodalite.stickerprinter.presentation.viewmodel.NfcViewModel
import org.koin.compose.viewmodel.koinViewModel

/**
 * Root composable for the NFC scanning screen.
 *
 * Retrieves [NfcViewModel] from Koin and delegates rendering to [NfcContent].
 */
@Composable
fun NfcScreen() {
    val viewModel: NfcViewModel = koinViewModel()
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    NfcContent(
        state = state,
        onResetClick = viewModel::resetScan,
    )
}

/**
 * Stateless NFC screen content that renders the appropriate panel
 * for each [NfcUiState] variant.
 *
 * @param state Current [NfcUiState] from the ViewModel.
 * @param onResetClick Called when the user wants to scan a new tag.
 */
@Composable
fun NfcContent(
    state: NfcUiState,
    onResetClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        contentAlignment = Alignment.Center,
    ) {
        when (state) {
            is NfcUiState.Idle -> IdlePanel()
            is NfcUiState.TagDetected -> TagDetectedPanel(tag = state.tag)
            is NfcUiState.DataLoaded -> DataLoadedPanel(
                tag = state.tag,
                tagData = state.tagData,
                onResetClick = onResetClick,
            )
            is NfcUiState.Error -> ErrorPanel(
                message = state.message,
                tag = state.tag,
                onRetryClick = onResetClick,
            )
        }
    }
}

/** Shown when waiting for a tag to be scanned. */
@Composable
private fun IdlePanel() {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = "Approchez un tag NFC",
            style = MaterialTheme.typography.headlineSmall,
        )
        Spacer(modifier = Modifier.height(24.dp))
        CircularProgressIndicator(modifier = Modifier.size(56.dp))
    }
}

/**
 * Shown immediately after a tag is detected, while the WS fetch is in-flight.
 * Displays all available raw NFC content immediately.
 */
@Composable
private fun TagDetectedPanel(tag: NfcTag) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = "Tag détecté",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
        )

        TagRawContent(tag = tag)

        HorizontalDivider()

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
            Text(
                text = "Récupération des données…",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

/**
 * Shown when both NFC scan and WebSocket fetch have succeeded.
 *
 * @param tag The scanned NFC tag.
 * @param tagData The remote data associated with the tag.
 * @param onResetClick Triggered when the user wants to scan another tag.
 */
@Composable
private fun DataLoadedPanel(
    tag: NfcTag,
    tagData: TagData,
    onResetClick: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = tagData.productName,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
        )

        TagRawContent(tag = tag)

        HorizontalDivider()

        Text(
            text = tagData.description,
            style = MaterialTheme.typography.bodyMedium,
        )

        if (tagData.attributes.isNotEmpty()) {
            Text(
                text = "Attributs",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
            )
            tagData.attributes.forEach { (key, value) ->
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                    ),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(text = key, fontWeight = FontWeight.Medium)
                        Text(text = value, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        Button(onClick = onResetClick, modifier = Modifier.fillMaxWidth()) {
            Text("Scanner un autre tag")
        }
    }
}

/**
 * Shown when an error occurred during data retrieval.
 * If a [tag] is available it is displayed so raw NFC content is never lost.
 *
 * @param message Error description.
 * @param tag The scanned tag, preserved from the detection step.
 * @param onRetryClick Triggered when the user resets to scan again.
 */
@Composable
private fun ErrorPanel(
    message: String,
    tag: NfcTag?,
    onRetryClick: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (tag != null) {
            Text(
                text = "Tag lu",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
            )
            TagRawContent(tag = tag)
            HorizontalDivider()
        }

        Text(
            text = "Erreur serveur",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.error,
        )
        Text(
            text = message,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Button(onClick = onRetryClick, modifier = Modifier.fillMaxWidth()) {
            Text("Scanner un autre tag")
        }
    }
}

/**
 * Reusable composable displaying the raw NFC tag fields (UID, technologies, NDEF payload).
 *
 * @param tag The [NfcTag] whose content should be rendered.
 */
@Composable
fun TagRawContent(tag: NfcTag, modifier: Modifier = Modifier) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
        ),
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            NfcField(label = "UID", value = tag.id)
            if (tag.techList.isNotEmpty()) {
                NfcField(label = "Technologies", value = tag.techList.joinToString(", ") {
                    it.substringAfterLast('.')
                })
            }
            tag.ndefMessage?.let { payload ->
                NfcField(label = "Payload NDEF", value = payload)
            }
        }
    }
}

@Composable
private fun NfcField(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
        )
    }
}
