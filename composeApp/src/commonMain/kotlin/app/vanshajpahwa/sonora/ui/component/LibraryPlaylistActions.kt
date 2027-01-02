package app.vanshajpahwa.sonora.ui.component

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import app.vanshajpahwa.sonora.resources.Res
import app.vanshajpahwa.sonora.resources.new_playlist
import app.vanshajpahwa.sonora.resources.spotify_import
import app.vanshajpahwa.sonora.ui.icon.Add
import app.vanshajpahwa.sonora.ui.icon.Download
import app.vanshajpahwa.sonora.ui.icon.SonoraIcons
import org.jetbrains.compose.resources.stringResource

private val ButtonPadding = 12.dp

/** From this width on, the buttons keep their own size. No phone held upright is this wide. */
private val WideList = 500.dp

/** Where the two buttons go: their widths, and whether the second one is below the first. */
internal data class ButtonPairLayout(
    val first: Int,
    val second: Int,
    val stacked: Boolean,
)

/** [first] and [second] are the widths the buttons need to show their text on one line. */
internal fun layoutButtonPair(
    first: Int,
    second: Int,
    gap: Int,
    available: Int,
    wide: Boolean,
): ButtonPairLayout {
    val fits = first + gap + second <= available
    return when {
        fits && wide -> ButtonPairLayout(first, second, stacked = false)
        fits -> ButtonPairLayout(first, available - first - gap, stacked = false)
        wide -> maxOf(first, second).coerceAtMost(available).let { ButtonPairLayout(it, it, stacked = true) }
        else -> ButtonPairLayout(available, available, stacked = true)
    }
}

/** The buttons above the Library playlists: a new playlist, and the import from Spotify. */
@Composable
fun LibraryPlaylistActions(
    onNewPlaylist: () -> Unit,
    onImport: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Layout(
        content = {
            QuietButton(
                text = stringResource(Res.string.new_playlist),
                onClick = onNewPlaylist,
                icon = SonoraIcons.Add,
                horizontalPadding = ButtonPadding,
                keepText = true,
            )
            QuietButton(
                text = stringResource(Res.string.spotify_import),
                onClick = onImport,
                icon = SonoraIcons.Download,
                horizontalPadding = ButtonPadding,
                keepText = true,
            )
        },
        modifier = modifier,
    ) { measurables, constraints ->
        val gap = SonoraButtonGap.roundToPx()
        val widths = measurables.map { it.maxIntrinsicWidth(Constraints.Infinity) }
        val pair = layoutButtonPair(widths[0], widths[1], gap, constraints.maxWidth, constraints.maxWidth >= WideList.roundToPx())
        val first = measurables[0].measure(Constraints(minWidth = pair.first, maxWidth = pair.first))
        val second = measurables[1].measure(Constraints(minWidth = pair.second, maxWidth = pair.second))
        val height = if (pair.stacked) first.height + gap + second.height else maxOf(first.height, second.height)
        layout(constraints.maxWidth, height) {
            first.placeRelative(0, 0)
            if (pair.stacked) second.placeRelative(0, first.height + gap) else second.placeRelative(first.width + gap, 0)
        }
    }
}
