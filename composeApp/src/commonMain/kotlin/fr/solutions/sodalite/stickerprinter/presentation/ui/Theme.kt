package fr.solutions.sodalite.stickerprinter.presentation.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

// ── Color scheme ─────────────────────────────────────────────────────────────

private val AppColorScheme = darkColorScheme(
    primary               = ColorPrimary,
    onPrimary             = ColorOnPrimary,
    primaryContainer      = ColorSurfaceContainer,
    onPrimaryContainer    = ColorOnSurface,
    secondary             = ColorMuted,
    onSecondary           = ColorOnSurface,
    background            = ColorBackground,
    onBackground          = ColorOnBackground,
    surface               = ColorSurface,
    onSurface             = ColorOnSurface,
    surfaceVariant        = ColorSurfaceElevated,
    onSurfaceVariant      = ColorMuted,
    error                 = ColorError,
    onError               = ColorOnSurface,
)

/**
 * Application-wide Material3 theme built on the deep-navy + cyan design system.
 *
 * All color, spacing, and shape tokens are defined in [Color], [Spacing], and [AppShape].
 */
@Composable
fun StickerPrinterTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = AppColorScheme,
        content = content,
    )
}
