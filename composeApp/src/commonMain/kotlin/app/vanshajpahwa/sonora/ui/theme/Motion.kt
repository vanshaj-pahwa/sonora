package app.vanshajpahwa.sonora.ui.theme

import androidx.compose.runtime.staticCompositionLocalOf

/**
 * True while the system has animations removed. Press feedback, the play and pause crossfade and
 * the artwork move between the mini player and the player all read it and do nothing when it is
 * set.
 *
 * Static because it changes only when the user flips a system setting, and its readers are
 * modifier nodes and a handful of buttons that are cheap to recompose once.
 */
val LocalReduceMotion = staticCompositionLocalOf { false }
