package fr.solutions.sodalite.stickerprinter.presentation.ui

import androidx.compose.ui.graphics.Color

// ── Background ────────────────────────────────────────────────────────────────

/** Deepest background — vertical gradient start (top). */
val ColorBackground       = Color(0xFF0B1739)

/** Gradient end (bottom) — slightly lighter indigo-navy. */
val ColorBackgroundEnd    = Color(0xFF0D2358)

// ── Surfaces ──────────────────────────────────────────────────────────────────

/** Default card / container surface. */
val ColorSurface          = Color(0xFF152245)

/** Elevated card surface (data cards, product cards). */
val ColorSurfaceElevated  = Color(0xFF1E3272)

/** Container for nav bar, inactive chips, dividers. */
val ColorSurfaceContainer = Color(0xFF0E2150)

// ── Primary (cyan) ────────────────────────────────────────────────────────────

/** Cyan accent — CTAs, active nav, active chip, focus rings. */
val ColorPrimary          = Color(0xFF00C4EE)

/** Darker cyan — pressed / disabled button state. */
val ColorPrimaryDark      = Color(0xFF0099BB)

/** Text / icon rendered on top of primary-coloured surfaces. */
val ColorOnPrimary        = Color(0xFF001820)

// ── Text ──────────────────────────────────────────────────────────────────────

/** Primary text on dark backgrounds. */
val ColorOnBackground     = Color(0xFFFFFFFF)

/** Text / icon on card surfaces. */
val ColorOnSurface        = Color(0xFFFFFFFF)

/** Muted / secondary text (labels, captions, placeholders). */
val ColorMuted            = Color(0xFF7B93BE)

// ── Status ────────────────────────────────────────────────────────────────────

/** Success / OK status indicator. */
val ColorSuccess          = Color(0xFF4CAF50)

/** Error / warning status indicator. */
val ColorError            = Color(0xFFEF5350)
