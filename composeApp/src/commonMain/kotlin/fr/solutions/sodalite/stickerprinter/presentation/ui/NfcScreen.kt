package fr.solutions.sodalite.stickerprinter.presentation.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import fr.solutions.sodalite.stickerprinter.domain.entity.NfcTag
import fr.solutions.sodalite.stickerprinter.domain.entity.TagData
import fr.solutions.sodalite.stickerprinter.presentation.viewmodel.NfcUiState
import fr.solutions.sodalite.stickerprinter.presentation.viewmodel.NfcViewModel
import org.koin.compose.viewmodel.koinViewModel

/**
 * Root composable for the NFC scanning screen.
 */
@Composable
fun NfcScreen() {
    val viewModel: NfcViewModel = koinViewModel()
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    NfcContent(state = state, onResetClick = viewModel::resetScan)
}

/**
 * Stateless NFC screen content.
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
            .background(NavyDeep),
    ) {
        when (state) {
            is NfcUiState.Idle        -> IdlePanel()
            is NfcUiState.TagDetected -> TagDetectedPanel(tag = state.tag)
            is NfcUiState.DataLoaded  -> DataLoadedPanel(
                tag = state.tag,
                tagData = state.tagData,
                onResetClick = onResetClick,
            )
            is NfcUiState.Error       -> ErrorPanel(
                message = state.message,
                tag = state.tag,
                onRetryClick = onResetClick,
            )
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Idle
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun IdlePanel() {
    val pulse = rememberInfiniteTransition(label = "pulse")
    val scale by pulse.animateFloat(
        initialValue = 0.85f,
        targetValue  = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "scale",
    )
    val alpha by pulse.animateFloat(
        initialValue = 0.4f,
        targetValue  = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "alpha",
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        // Pulsing NFC icon
        Box(contentAlignment = Alignment.Center) {
            // Outer ring
            Box(
                modifier = Modifier
                    .size(160.dp)
                    .scale(scale)
                    .alpha(alpha * 0.3f)
                    .clip(CircleShape)
                    .background(OrangeAccent.copy(alpha = 0.15f)),
            )
            // Middle ring
            Box(
                modifier = Modifier
                    .size(120.dp)
                    .scale(scale)
                    .alpha(alpha * 0.5f)
                    .clip(CircleShape)
                    .background(OrangeAccent.copy(alpha = 0.2f)),
            )
            // Core
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(listOf(OrangeAccent, OrangeDark))
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "NFC",
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 16.sp,
                )
            }
        }

        Spacer(modifier = Modifier.height(40.dp))

        Text(
            text = "Approchez un tag NFC",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = Color.White,
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Placez votre appareil près du tag pour le lire",
            style = MaterialTheme.typography.bodySmall,
            color = TextMuted,
        )
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Tag detected (WS fetch in-flight)
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun TagDetectedPanel(tag: NfcTag) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Spacer(modifier = Modifier.height(16.dp))

        // Header chip
        StatusChip(label = "Tag détecté", color = GreenOk)

        // Tag card
        NfcTagCard(tag = tag)

        // Fetching indicator
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = NavyMedium),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                CircularProgressIndicator(
                    color = OrangeAccent,
                    strokeWidth = 2.5.dp,
                    modifier = Modifier.size(20.dp),
                )
                Text(
                    text = "Récupération des données via WebSocket…",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted,
                )
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Data loaded
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun DataLoadedPanel(
    tag: NfcTag,
    tagData: TagData,
    onResetClick: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
    ) {
        // ── Dark header ───────────────────────────────────────────────────
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(listOf(NavyDark, NavyDeep))
                )
                .padding(20.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                StatusChip(label = "Données chargées", color = GreenOk)
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = tagData.productName,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                )
                Text(
                    text = "UID : ${tag.id}",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        // ── Content cards ─────────────────────────────────────────────────
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {

            // Description
            SectionCard(title = "Description") {
                Text(
                    text = tagData.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White,
                )
            }

            // Tag raw info
            SectionCard(title = "Informations NFC") {
                NfcTagRawRows(tag = tag)
            }

            // Attributes
            if (tagData.attributes.isNotEmpty()) {
                SectionCard(title = "Attributs") {
                    tagData.attributes.entries.forEachIndexed { index, (k, v) ->
                        if (index > 0) HorizontalDivider(color = NavyCard, thickness = 0.5.dp)
                        AttributeRow(label = k, value = v)
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            // CTA
            Button(
                onClick = onResetClick,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = OrangeAccent,
                    contentColor   = Color.White,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
            ) {
                Text(
                    text = "SCANNER UN AUTRE TAG",
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp,
                )
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Error
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun ErrorPanel(
    message: String,
    tag: NfcTag?,
    onRetryClick: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Spacer(modifier = Modifier.height(16.dp))

        // Show tag content even on WS error
        if (tag != null) {
            StatusChip(label = "Tag lu", color = GreenOk)
            NfcTagCard(tag = tag)
        }

        // Error card
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = RedError.copy(alpha = 0.12f)),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Erreur serveur",
                    fontWeight = FontWeight.Bold,
                    color = RedError,
                )
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted,
                )
            }
        }

        Button(
            onClick = onRetryClick,
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = OrangeAccent,
                contentColor   = Color.White,
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
        ) {
            Text(
                text = "SCANNER UN AUTRE TAG",
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp,
            )
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Reusable components
// ─────────────────────────────────────────────────────────────────────────────

/**
 * Pill-shaped status indicator with a coloured dot.
 */
@Composable
private fun StatusChip(label: String, color: Color) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color),
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = color,
            fontWeight = FontWeight.SemiBold,
        )
    }
}

/**
 * Dark card displaying raw NFC tag fields.
 *
 * @param tag The [NfcTag] whose content should be rendered.
 */
@Composable
fun NfcTagCard(tag: NfcTag, modifier: Modifier = Modifier) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = NavyMedium),
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(OrangeAccent.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Text("◈", color = OrangeAccent, fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "Tag NFC",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted,
                    )
                    Text(
                        text = tag.id,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            if (tag.techList.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                HorizontalDivider(color = NavyCard, thickness = 0.5.dp)
                Spacer(modifier = Modifier.height(8.dp))
                NfcTagRawRows(tag = tag)
            }
        }
    }
}

@Composable
private fun NfcTagRawRows(tag: NfcTag) {
    if (tag.techList.isNotEmpty()) {
        AttributeRow(
            label = "Technologies",
            value = tag.techList.joinToString(" · ") { it.substringAfterLast('.') },
        )
    }
    tag.ndefMessage?.let { payload ->
        AttributeRow(label = "Payload NDEF", value = payload)
    }
}

/**
 * Titled section card used in [DataLoadedPanel].
 */
@Composable
private fun SectionCard(
    title: String,
    content: @Composable () -> Unit,
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = NavyMedium),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                color = OrangeAccent,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 0.8.sp,
            )
            content()
        }
    }
}

/**
 * Two-column key/value row used inside [SectionCard].
 */
@Composable
fun AttributeRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = TextMuted,
            modifier = Modifier.weight(1f),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Medium,
            color = Color.White,
            modifier = Modifier.weight(1f),
        )
    }
}
