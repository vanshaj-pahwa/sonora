package app.vanshajpahwa.sonora.expect.ui

import androidx.compose.runtime.Composable

@Composable
actual fun rememberGoogleAccountPicker(onResult: (email: String?) -> Unit): () -> Unit = { onResult(null) }
