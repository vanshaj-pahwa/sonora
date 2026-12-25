package app.vanshajpahwa.sonora.extension

import androidx.compose.runtime.Composable
import app.vanshajpahwa.domain.data.model.ui.ScreenSizeInfo
import kotlinx.coroutines.runBlocking
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.getString

// Platform hooks and one-off helpers with no better home.
// The themed, gradient, scroll and palette helpers that used to live here now sit in files
// named after what they do.

@Composable
expect fun getScreenSizeInfo(): ScreenSizeInfo

@Composable
expect fun KeepScreenOn()

@Composable
expect fun rememberIsInPipMode(): Boolean

fun getStringBlocking(res: StringResource): String =
    runBlocking {
        getString(res)
    }
