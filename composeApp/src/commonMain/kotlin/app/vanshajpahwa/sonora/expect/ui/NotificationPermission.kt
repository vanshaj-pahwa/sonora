package app.vanshajpahwa.sonora.expect.ui

import androidx.compose.runtime.Composable

/** True when the app may post system notifications. Always true where no permission is required. */
expect fun hasNotificationPermission(): Boolean

/**
 * Returns a callback that asks the user to allow notifications, reporting the outcome to [onResult].
 *
 * Composable because the Android side has to register an activity result launcher during
 * composition. Where the permission is already held, or none exists, the callback fires [onResult]
 * with true without showing anything.
 */
@Composable
expect fun rememberNotificationPermissionRequest(onResult: (granted: Boolean) -> Unit): () -> Unit
