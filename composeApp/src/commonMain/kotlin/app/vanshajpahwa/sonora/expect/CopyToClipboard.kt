package app.vanshajpahwa.sonora.expect

import androidx.compose.runtime.Composable

expect fun copyToClipboard(
    label: String,
    text: String,
)

/** The text on the clipboard, or null when there is none. */
expect fun textFromClipboard(): String?
