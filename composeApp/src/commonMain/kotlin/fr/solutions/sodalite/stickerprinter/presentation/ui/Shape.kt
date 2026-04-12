package fr.solutions.sodalite.stickerprinter.presentation.ui

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp

/**
 * Shape scale — corner radii used across the design system.
 *
 * All composables must reference these tokens instead of hardcoding [RoundedCornerShape] values.
 */
object AppShape {
    /** 6 dp — small chips, badges */
    val sm   = RoundedCornerShape(6.dp)
    /** 10 dp — compact cards */
    val md   = RoundedCornerShape(10.dp)
    /** 14 dp — text fields, buttons */
    val lg   = RoundedCornerShape(14.dp)
    /** 18 dp — hero cards, large containers */
    val xl   = RoundedCornerShape(18.dp)
    /** Pill / full circle */
    val full = CircleShape
}
