package app.vanshajpahwa.sonora.expect.ui

import androidx.compose.runtime.Composable

/** Runs [onBack] for the system back action, unless something further in on the page takes it. */
@Composable
expect fun TabBackHandler(
    enabled: Boolean,
    onBack: () -> Unit,
)
