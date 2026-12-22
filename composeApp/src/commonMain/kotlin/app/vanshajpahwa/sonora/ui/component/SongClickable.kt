package app.vanshajpahwa.sonora.ui.component

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback

/**
 * Tap to play, press and hold to open the song menu, with a haptic tick on the hold.
 *
 * Every song row and card goes through this so the hold behaves the same everywhere. Pass a null
 * [onLongClick] where the hold already means something else, such as dragging to reorder.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun Modifier.songClickable(
    onClick: () -> Unit,
    onLongClick: (() -> Unit)?,
): Modifier {
    val haptic = LocalHapticFeedback.current
    return combinedClickable(
        onClick = onClick,
        onLongClick =
            onLongClick?.let { action ->
                {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    action()
                }
            },
    )
}
