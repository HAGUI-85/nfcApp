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
 *
 * Observes [NfcViewModel] state and delegates rendering to the stateless [NfcContent].
 */
@Composable
fun NfcScreen() {
    val viewModel: NfcViewModel = koinViewModel()
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    NfcContent(state = state, onResetClick = viewModel::resetScan)
}

/**
 * Stateless NFC screen content styled with the deep-navy + cyan design system.
 *
 * @param state        Current [NfcUiState] to render.
 * @param onResetClick Called when the user requests a new scan.
 * @param modifier     Optional [Modifier].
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
            .background(
                Brush.verticalGradient(
                    colors = listOf(ColorBackground, ColorBackgroundEnd),
                )
            ),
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
            .padding(Spacing.xxl),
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
                    .clip(AppShape.full)
                    .background(ColorPrimary.copy(alpha = 0.12f)),
            )
            // Middle ring
            Box(
                modifier = Modifier
                    .size(120.dp)
                    .scale(scale)
                    .alpha(alpha * 0.5f)
                    .clip(AppShape.full)
                    .background(ColorPrimary.copy(alpha = 0.18f)),
            )
            // Core
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .clip(AppShape.full)
                    .background(
                        Brush.radialGradient(listOf(ColorPrimary, ColorPrimaryDark))
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "NFC",
                    color = ColorOnPrimary,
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
            color = ColorOnBackground,
        )
        Spacer(modifier = Modifier.height(Spacing.sm))
        Text(
            text = "Placez votre appareil près du tag pour le lire",
            style = MaterialTheme.typography.bodySmall,
            color = ColorMuted,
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
            .padding(Spacing.xl)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(Spacing.lg),
    ) {
        Spacer(modifier = Modifier.height(Spacing.lg))

        StatusChip(label = "Tag détecté", color = ColorSuccess)
        NfcTagCard(tag = tag)

        // Fetching indicator
        Card(
            shape = AppShape.xl,
            colors = CardDefaults.cardColors(containerColor = ColorSurfaceElevated),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier.padding(Spacing.lg),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Spacing.md),
            ) {
                CircularProgressIndicator(
                    color = ColorPrimary,
                    strokeWidth = 2.5.dp,
                    modifier = Modifier.size(20.dp),
                )
                Text(
                    text = "Récupération des données via WebSocket…",
                    style = MaterialTheme.typography.bodySmall,
                    color = ColorMuted,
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
                    Brush.verticalGradient(listOf(ColorBackgroundEnd, ColorBackground))
                )
                .padding(Spacing.xl),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                StatusChip(label = "Données chargées", color = ColorSuccess)
                Spacer(modifier = Modifier.height(Spacing.sm))
                Text(
                    text = tagData.productName,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = ColorOnBackground,
                )
                Text(
                    text = "UID : ${tag.id}",
                    style = MaterialTheme.typography.labelSmall,
                    color = ColorMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        // ── Content cards ─────────────────────────────────────────────────
        Column(
            modifier = Modifier.padding(Spacing.xl),
            verticalArrangement = Arrangement.spacedBy(Spacing.md),
        ) {

            SectionCard(title = "Description") {
                Text(
                    text = tagData.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = ColorOnSurface,
                )
            }

            SectionCard(title = "Informations NFC") {
                NfcTagRawRows(tag = tag)
            }

            if (tagData.attributes.isNotEmpty()) {
                SectionCard(title = "Attributs") {
                    tagData.attributes.entries.forEachIndexed { index, (k, v) ->
                        if (index > 0) HorizontalDivider(color = ColorSurface, thickness = 0.5.dp)
                        AttributeRow(label = k, value = v)
                    }
                }
            }

            Spacer(modifier = Modifier.height(Spacing.xs))

            Button(
                onClick = onResetClick,
                shape = AppShape.lg,
                colors = ButtonDefaults.buttonColors(
                    containerColor = ColorPrimary,
                    contentColor   = ColorOnPrimary,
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
            .padding(Spacing.xl)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(Spacing.lg),
    ) {
        Spacer(modifier = Modifier.height(Spacing.lg))

        if (tag != null) {
            StatusChip(label = "Tag lu", color = ColorSuccess)
            NfcTagCard(tag = tag)
        }

        Card(
            shape = AppShape.xl,
            colors = CardDefaults.cardColors(containerColor = ColorError.copy(alpha = 0.12f)),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(Spacing.lg),
                verticalArrangement = Arrangement.spacedBy(Spacing.xs + 2.dp),
            ) {
                Text(
                    text = "Erreur serveur",
                    fontWeight = FontWeight.Bold,
                    color = ColorError,
                )
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodySmall,
                    color = ColorMuted,
                )
            }
        }

        Button(
            onClick = onRetryClick,
            shape = AppShape.lg,
            colors = ButtonDefaults.buttonColors(
                containerColor = ColorPrimary,
                contentColor   = ColorOnPrimary,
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
 * Pill-shaped status indicator with a coloured dot and a label.
 *
 * @param label Text to display next to the dot.
 * @param color Dot and text colour (use [ColorSuccess] or [ColorError]).
 */
@Composable
private fun StatusChip(label: String, color: androidx.compose.ui.graphics.Color) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Spacing.xs + 2.dp),
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(AppShape.full)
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
 * @param tag      The [NfcTag] whose content should be rendered.
 * @param modifier Optional [Modifier].
 */
@Composable
fun NfcTagCard(tag: NfcTag, modifier: Modifier = Modifier) {
    Card(
        shape = AppShape.xl,
        colors = CardDefaults.cardColors(containerColor = ColorSurfaceElevated),
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(Spacing.lg),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(AppShape.full)
                        .background(ColorPrimary.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Text("◈", color = ColorPrimary, fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.width(Spacing.md))
                Column {
                    Text(
                        text = "Tag NFC",
                        style = MaterialTheme.typography.labelSmall,
                        color = ColorMuted,
                    )
                    Text(
                        text = tag.id,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = ColorOnSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            if (tag.techList.isNotEmpty()) {
                Spacer(modifier = Modifier.height(Spacing.sm))
                HorizontalDivider(color = ColorSurface, thickness = 0.5.dp)
                Spacer(modifier = Modifier.height(Spacing.sm))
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
 *
 * @param title   Section header displayed in [ColorPrimary].
 * @param content Composable content rendered inside the card.
 */
@Composable
private fun SectionCard(
    title: String,
    content: @Composable () -> Unit,
) {
    Card(
        shape = AppShape.xl,
        colors = CardDefaults.cardColors(containerColor = ColorSurfaceElevated),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(Spacing.lg),
            verticalArrangement = Arrangement.spacedBy(Spacing.sm + 2.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                color = ColorPrimary,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 0.8.sp,
            )
            content()
        }
    }
}

/**
 * Two-column key / value row used inside [SectionCard].
 *
 * @param label Left-column key text (rendered in [ColorMuted]).
 * @param value Right-column value text (rendered in [ColorOnSurface]).
 */
@Composable
fun AttributeRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = Spacing.xs + 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = ColorMuted,
            modifier = Modifier.weight(1f),
        )
        Spacer(modifier = Modifier.width(Spacing.sm))
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Medium,
            color = ColorOnSurface,
            modifier = Modifier.weight(1f),
        )
    }
}
