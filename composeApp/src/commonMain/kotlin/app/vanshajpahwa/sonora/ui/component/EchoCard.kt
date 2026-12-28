package app.vanshajpahwa.sonora.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.vanshajpahwa.domain.data.model.browse.album.Track
import app.vanshajpahwa.domain.mediaservice.alexa.AlexaMode
import app.vanshajpahwa.domain.mediaservice.alexa.EchoNext
import app.vanshajpahwa.domain.mediaservice.alexa.EchoOrder
import app.vanshajpahwa.domain.mediaservice.alexa.EchoPlaying
import app.vanshajpahwa.domain.utils.connectArtists
import app.vanshajpahwa.domain.utils.toListName
import app.vanshajpahwa.sonora.expect.ui.PlatformBackdrop
import app.vanshajpahwa.sonora.extension.formatSecondsLabel
import app.vanshajpahwa.sonora.extension.normalizeDurationLabel
import app.vanshajpahwa.sonora.resources.Res
import app.vanshajpahwa.sonora.resources.alexa_paused
import app.vanshajpahwa.sonora.resources.alexa_playing
import app.vanshajpahwa.sonora.resources.alexa_tap_to_play_next
import app.vanshajpahwa.sonora.resources.clear
import app.vanshajpahwa.sonora.resources.delete_from_queue
import app.vanshajpahwa.sonora.resources.play_next
import app.vanshajpahwa.sonora.resources.repeat_all
import app.vanshajpahwa.sonora.resources.see_all
import app.vanshajpahwa.sonora.resources.shuffle
import app.vanshajpahwa.sonora.resources.up_next
import app.vanshajpahwa.sonora.ui.icon.Close
import app.vanshajpahwa.sonora.ui.icon.DragHandle
import app.vanshajpahwa.sonora.ui.icon.Repeat
import app.vanshajpahwa.sonora.ui.icon.Shuffle
import app.vanshajpahwa.sonora.ui.icon.SonoraIcons
import app.vanshajpahwa.sonora.ui.theme.SonoraShapes
import app.vanshajpahwa.sonora.ui.theme.typo
import coil3.compose.AsyncImage
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.getKoin

/** Null in a build without Alexa mode, and on every phone that may not see it. */
@Composable
fun rememberAlexaMode(): AlexaMode? {
    val mode = rememberHiddenAlexaMode() ?: return null
    val isShown by mode.isShown.collectAsStateWithLifecycle()
    return mode.takeIf { isShown }
}

/** Also there while it is hidden, for the search of Settings, which shows it. */
@Composable
fun rememberHiddenAlexaMode(): AlexaMode? {
    val koin = getKoin()
    return remember(koin) { koin.getOrNull<AlexaMode>() }
}

/** The song on the Echo, or null while it plays nothing from this phone. */
@Composable
fun rememberEchoPlaying(): EchoPlaying? {
    val mode = rememberAlexaMode() ?: return null
    val playing by mode.playing.collectAsStateWithLifecycle()
    return playing
}

/** How much room [EchoHomeCard] takes above the mini player. */
val EchoHomeCardSpace = 68.dp

/**
 * What the Echo plays, on Home. It has no buttons, because the phone cannot control the Echo.
 *
 * @param backdrop the backdrop of a sibling source, or null when liquid glass is off.
 */
@Composable
fun EchoHomeCard(
    song: EchoPlaying,
    backdrop: PlatformBackdrop?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .heightIn(min = 60.dp)
                .glassPanelBackground(backdrop, SonoraShapes.Container, MaterialTheme.colorScheme.surfaceContainerHigh)
                .clickable(role = Role.Button, onClick = onClick)
                .semantics(mergeDescendants = true) {}
                .padding(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        EchoCover(song.cover, 44.dp)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = stringResource(if (song.isPlaying) Res.string.alexa_playing else Res.string.alexa_paused),
                style = typo().labelSmall,
                color = MaterialTheme.colorScheme.primary,
                maxLines = 1,
            )
            OneLine(song.title, isTitle = true)
            OneLine(song.artist, isTitle = false)
        }
    }
}

/** What can be done with the songs that follow on the Echo. */
class EchoQueueActions(
    val onPlayNext: (EchoNext) -> Unit,
    val onRemove: (EchoNext) -> Unit,
    val onMove: (song: EchoNext, to: EchoNext) -> Unit,
    val onShuffle: (Boolean) -> Unit,
    val onLoop: (Boolean) -> Unit,
    val onClear: () -> Unit,
)

/** The songs of a list that can be dragged into another order, and the drag that is going on. */
class EchoReorder internal constructor(
    internal val state: ReorderState,
    internal val firstRow: Int,
    internal val songs: List<EchoNext>,
)

/** [firstRow] is the row of the list that shows the first of [songs]. */
@Composable
fun rememberEchoReorder(
    list: LazyListState,
    songs: List<EchoNext>,
    firstRow: Int,
    onMove: (song: EchoNext, to: EchoNext) -> Unit,
): EchoReorder {
    // A song that ends moves the rows, which must not happen under the finger.
    val held = remember { arrayOf(songs) }
    val state =
        rememberReorderState(
            list = list,
            canLift = { row -> held[0].getOrNull(row - firstRow)?.canMove == true },
            canDrop = { _, target -> held[0].getOrNull(target - firstRow)?.canMove == true },
            onDrop = { from, to -> onMove(held[0][from - firstRow], held[0][to - firstRow]) },
        )
    val shown = if (state.isHolding) held[0] else songs
    SideEffect { if (!state.isHolding) held[0] = songs }
    LaunchedEffect(songs) { state.release() }
    return EchoReorder(state, firstRow, shown)
}

/** How many songs the page itself shows. */
const val ECHO_FIRST_SONGS = 5

/** The songs that follow on the Echo. A tap moves one to the front, because the phone cannot start it. */
fun LazyListScope.echoUpNext(
    songs: List<EchoNext>,
    reorder: EchoReorder,
    order: EchoOrder,
    actions: EchoQueueActions,
    showsAll: Boolean,
    onShowAll: (Boolean) -> Unit,
) {
    if (songs.isEmpty()) return
    item(key = "up_next") {
        Row(
            modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 4.dp, top = 8.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    text = stringResource(Res.string.up_next),
                    style = typo().titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.semantics { heading() },
                )
                Text(
                    text = stringResource(Res.string.alexa_tap_to_play_next),
                    style = typo().bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            TextLink(text = stringResource(Res.string.see_all), onClick = { onShowAll(true) })
        }
        if (showsAll) EchoQueueSheet(songs, order, actions, onDismiss = { onShowAll(false) })
    }
    upNextRows(reorder, actions)
}

@Composable
private fun EchoQueueSheet(
    songs: List<EchoNext>,
    order: EchoOrder,
    actions: EchoQueueActions,
    onDismiss: () -> Unit,
) {
    val list = rememberLazyListState()
    val reorder = rememberEchoReorder(list, songs, firstRow = 0, actions.onMove)
    SonoraSheet(
        onDismiss = onDismiss,
        modifier = Modifier.statusBarsPadding(),
        title = stringResource(Res.string.up_next),
        scrolls = false,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            OrderButton(SonoraIcons.Shuffle, stringResource(Res.string.shuffle), order.isShuffled, actions.onShuffle)
            OrderButton(SonoraIcons.Repeat, stringResource(Res.string.repeat_all), order.isLooping, actions.onLoop)
            Spacer(Modifier.weight(1f))
            TextLink(
                text = stringResource(Res.string.clear),
                onClick = actions.onClear,
                enabled = songs.any { it.canMove },
            )
        }
        LazyColumn(state = list, modifier = Modifier.fillMaxWidth().reorderGestures(reorder.state)) { upNextRows(reorder, actions) }
    }
}

@Composable
private fun OrderButton(
    icon: ImageVector,
    label: String,
    isOn: Boolean,
    onChange: (Boolean) -> Unit,
) = PlainIconButton(
    onClick = { onChange(!isOn) },
    contentDescription = label,
    modifier = Modifier.semantics { toggleableState = ToggleableState(isOn) },
) {
    Icon(
        imageVector = icon,
        contentDescription = null,
        tint = if (isOn) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.size(22.dp),
    )
}

private fun LazyListScope.upNextRows(
    reorder: EchoReorder,
    actions: EchoQueueActions,
) {
    val songs = reorder.songs
    val state = reorder.state
    val keys = rowKeys(songs.map { it.song.videoId })

    fun rowAt(place: Int) = reorderedRow(place + reorder.firstRow, state.origin, state.target) - reorder.firstRow
    items(count = songs.size, key = { "next ${keys[rowAt(it)]}" }, contentType = { "song" }) { place ->
        val next = songs[rowAt(place)]
        ReorderableRow(state, row = place + reorder.firstRow) { isLifted ->
            UpNextRow(
                next = next,
                actions = actions,
                modifier = if (isLifted) Modifier.background(MaterialTheme.colorScheme.surfaceContainerHighest) else Modifier,
            )
        }
    }
}

@Composable
private fun UpNextRow(
    next: EchoNext,
    actions: EchoQueueActions,
    modifier: Modifier = Modifier,
) {
    val controls: @Composable () -> Unit = {
        PlainIconButton(onClick = { actions.onRemove(next) }, contentDescription = stringResource(Res.string.delete_from_queue)) {
            Icon(
                imageVector = SonoraIcons.Close,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp),
            )
        }
        // The list itself reads the drag, from the last 48dp of the row.
        Icon(
            imageVector = SonoraIcons.DragHandle,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.width(48.dp).size(22.dp),
        )
    }
    EchoSongRow(
        song = next.song,
        onClick = { actions.onPlayNext(next) },
        modifier = modifier,
        enabled = next.canMove,
        clickLabel = stringResource(Res.string.play_next),
        // The song that waits on the Echo already cannot be changed any more.
        trailing = controls.takeIf { next.canMove },
    )
}

// The display string can be a bare number of seconds.
private fun Track.lengthLabel(): String? =
    durationSeconds?.takeIf { it > 0 }?.let { formatSecondsLabel(it.toLong()) }
        ?: duration?.takeIf { ':' in it }?.let(::normalizeDurationLabel)
        ?: duration?.toLongOrNull()?.takeIf { it > 0 }?.let(::formatSecondsLabel)

internal val Track.cover: String? get() = thumbnails?.lastOrNull()?.url

@Composable
internal fun EchoSongRow(
    song: Track,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    clickLabel: String? = null,
    trailing: (@Composable () -> Unit)? = null,
) {
    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .clickable(enabled = enabled, onClickLabel = clickLabel, role = Role.Button, onClick = onClick)
                .semantics(mergeDescendants = true) {}
                .padding(start = 16.dp, end = if (trailing == null) 16.dp else 0.dp, top = 6.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        EchoCover(song.cover, 48.dp)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            OneLine(song.title, isTitle = true)
            OneLine(song.artists.toListName().connectArtists(), isTitle = false)
        }
        song.lengthLabel()?.let {
            Spacer(Modifier.width(12.dp))
            Text(text = it, style = typo().bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        if (trailing != null) trailing()
    }
}

@Composable
internal fun EchoCover(
    url: String?,
    size: Dp,
    shape: Shape = SonoraShapes.Media,
) {
    AsyncImage(
        model = url,
        contentDescription = null,
        contentScale = ContentScale.Crop,
        placeholder = rememberHolderPainter(),
        error = rememberHolderPainter(),
        fallback = rememberHolderPainter(),
        modifier = Modifier.size(size).clip(shape),
    )
}

@Composable
internal fun OneLine(
    text: String,
    isTitle: Boolean,
) {
    if (text.isEmpty()) return
    Text(
        text = text,
        style = if (isTitle) typo().titleSmall else typo().bodySmall,
        color = if (isTitle) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
    )
}
