package app.vanshajpahwa.sonora.ui.component

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import app.vanshajpahwa.sonora.extension.getColorFromPalette
import app.vanshajpahwa.sonora.extension.toImmersiveBackground
import app.vanshajpahwa.sonora.expect.ui.toImageBitmap
import coil3.SingletonImageLoader
import coil3.compose.LocalPlatformContext
import coil3.request.ImageRequest
import coil3.request.SuccessResult
import com.kmpalette.rememberPaletteState

private const val COLOR_COVER_PX = 256

/** What a page takes from its cover: [page] for a plain page, [glow] for the artwork glow. */
internal class CoverColors(
    val page: Color,
    val glow: Color,
)

/** The colours of the last cover stay until those of the new one are known. */
@Composable
internal fun rememberCoverColors(url: String?): CoverColors? {
    val context = LocalPlatformContext.current
    val palette = rememberPaletteState()
    var colors by remember { mutableStateOf<CoverColors?>(null) }
    LaunchedEffect(url) {
        if (url == null) {
            colors = null
            return@LaunchedEffect
        }
        val request =
            ImageRequest
                .Builder(context)
                .data(url)
                .diskCacheKey(url)
                .size(COLOR_COVER_PX)
                .build()
        (SingletonImageLoader.get(context).execute(request) as? SuccessResult)?.let {
            palette.generate(it.image.toImageBitmap())
            colors = CoverColors(palette.palette.toImmersiveBackground(), palette.palette.getColorFromPalette())
        }
    }
    return colors
}
