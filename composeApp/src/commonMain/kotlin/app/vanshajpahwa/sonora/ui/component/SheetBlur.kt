package app.vanshajpahwa.sonora.ui.component

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.BlurEffect
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.findRootCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import app.vanshajpahwa.sonora.ui.theme.LocalReduceMotion
import kotlin.math.max
import kotlin.math.min

// A sheet is a dialog in a window of its own and cannot blur the screen it opens over. The screen
// can blur itself, though: it provides a SheetBlurHost, every glass sheet composed under it reports
// how far it is on screen, and the screen draws through a blur of that strength. A sheet with
// another sheet over it blurs itself the same way, so whatever is behind the top sheet is blurred.

/** Wide enough that a title, the waveform and a transport button all lose their shape. */
private val SheetBlurRadius = 40.dp

/** The share of the window's height a sheet has to show for the blur to be at full strength. */
private const val SHEET_FULL_COVER = 0.4f

/** How far one glass sheet is on screen, 0 to 1. Written while laying out, read while drawing. */
@Stable
class SheetCover internal constructor() {
    internal var onScreen by mutableFloatStateOf(0f)
}

/** Collects the glass sheets open over one screen, oldest first. */
@Stable
class SheetBlurHost {
    private val sheets = mutableStateListOf<SheetCover>()

    /**
     * True while the screen shows something a blur cannot reach, such as a video drawn on a surface
     * of its own. Sheets then tint as if nothing behind them were blurred.
     */
    var hasUnblurredSurface by mutableStateOf(false)

    internal fun add(sheet: SheetCover) {
        sheets.add(sheet)
    }

    internal fun remove(sheet: SheetCover) {
        sheets.remove(sheet)
    }

    /** Whether any sheet is open over [below], or over the screen itself when it is null. */
    internal fun hasSheetsOver(below: SheetCover?): Boolean {
        if (below == null) return sheets.isNotEmpty()
        val index = sheets.indexOf(below)
        return index >= 0 && index < sheets.lastIndex
    }

    /** The largest cover among the sheets open over [below], or over the screen when it is null. */
    internal fun coverOver(below: SheetCover?): Float {
        val first = if (below == null) 0 else sheets.indexOf(below) + 1
        if (below != null && first == 0) return 0f
        var cover = 0f
        for (i in first until sheets.size) cover = max(cover, sheets[i].onScreen)
        return cover
    }
}

/** The host of the screen a sheet opens over. Null where the screen behind does not blur itself. */
val LocalSheetBlurHost = staticCompositionLocalOf<SheetBlurHost?> { null }

/** Registers a sheet with [host] for as long as the caller is composed. */
@Composable
internal fun rememberSheetCover(host: SheetBlurHost?): SheetCover? {
    if (host == null) return null
    val cover = remember(host) { SheetCover() }
    DisposableEffect(host, cover) {
        host.add(cover)
        onDispose { host.remove(cover) }
    }
    return cover
}

/** Put on a sheet's card. Follows the sheet as it slides or is dragged, with no animation of its own. */
internal fun Modifier.reportSheetCover(cover: SheetCover?): Modifier =
    if (cover == null) {
        this
    } else {
        onGloballyPositioned { coordinates ->
            val height = coordinates.size.height
            if (height <= 0) return@onGloballyPositioned
            val windowHeight = coordinates.findRootCoordinates().size.height
            // A sheet resting half open, or a short one, still counts as fully on screen.
            val full = min(height.toFloat(), windowHeight * SHEET_FULL_COVER)
            val shown = windowHeight - coordinates.positionInWindow().y
            cover.onScreen = (shown / full).coerceIn(0f, 1f)
        }
    }

/**
 * Blurs this element while glass sheets are open over it: every sheet of [host] for a screen, or
 * only the ones opened after [below] for a sheet. With none open it adds nothing, not even a layer.
 */
@Composable
fun Modifier.blurredUnderSheets(
    host: SheetBlurHost?,
    below: SheetCover? = null,
): Modifier {
    if (host == null || !host.hasSheetsOver(below)) return this
    val reduceMotion = LocalReduceMotion.current
    val fullRadius = with(LocalDensity.current) { SheetBlurRadius.toPx() }
    return graphicsLayer {
        val radius = fullRadius * if (reduceMotion) 1f else host.coverOver(below)
        renderEffect = if (radius >= 1f) BlurEffect(radius, radius, TileMode.Clamp) else null
        clip = true
    }
}
