package app.vanshajpahwa.sonora.ui.component

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import app.vanshajpahwa.domain.data.model.ui.ScreenSizeInfo

/**
 * How tall the cover at the top of an album, playlist or artist page is. Held sideways a phone has
 * little height, so the cover takes more of it there and never less than its text needs.
 */
internal fun ScreenSizeInfo.detailHeaderHeight(): Dp = if (wDP < hDP) (hDP / 2).dp else (hDP * 0.6f).coerceIn(224f, 420f).dp

/** The part of the cover that fades into the page. */
internal const val DETAIL_FADE_SHARE = 0.7f
