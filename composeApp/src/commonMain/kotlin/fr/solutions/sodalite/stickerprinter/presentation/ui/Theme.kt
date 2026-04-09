package fr.solutions.sodalite.stickerprinter.presentation.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// ── Palette ──────────────────────────────────────────────────────────────────

val NavyDeep     = Color(0xFF111827)
val NavyDark     = Color(0xFF1C2540)
val NavyMedium   = Color(0xFF243055)
val NavyCard     = Color(0xFF2A3563)
val OrangeAccent = Color(0xFFF5A623)
val OrangeDark   = Color(0xFFD48A10)
val OffWhite     = Color(0xFFF5F7FA)
val TextMuted    = Color(0xFF8E9BB5)
val GreenOk      = Color(0xFF4CAF50)
val RedError     = Color(0xFFEF5350)

// ── Color scheme ─────────────────────────────────────────────────────────────

private val AppColorScheme = darkColorScheme(
    primary          = OrangeAccent,
    onPrimary        = Color.White,
    primaryContainer = NavyCard,
    onPrimaryContainer = Color.White,
    secondary        = TextMuted,
    onSecondary      = Color.White,
    background       = NavyDeep,
    onBackground     = Color.White,
    surface          = NavyDark,
    onSurface        = Color.White,
    surfaceVariant   = NavyMedium,
    onSurfaceVariant = TextMuted,
    error            = RedError,
    onError          = Color.White,
)

/**
 * Application-wide Material3 theme built around the navy + orange design system.
 */
@Composable
fun StickerPrinterTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = AppColorScheme,
        content = content,
    )
}
