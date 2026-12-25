package app.vanshajpahwa.sonora.expect.ui

import androidx.compose.runtime.Composable

actual fun hasNotificationPermission(): Boolean = true

@Composable
actual fun rememberNotificationPermissionRequest(onResult: (granted: Boolean) -> Unit): () -> Unit = { onResult(true) }
