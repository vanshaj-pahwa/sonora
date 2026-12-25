package app.vanshajpahwa.sonora.expect.ui

import androidx.compose.runtime.Composable

/**
 * Opens the system's own list of the Google accounts on the device.
 *
 * The app never reads that list: it is told the one address that was tapped and nothing else.
 *
 * @param onResult the address of the tapped account, or null when the list was closed, could not be
 * opened or does not exist on this platform.
 */
@Composable
expect fun rememberGoogleAccountPicker(onResult: (email: String?) -> Unit): () -> Unit
