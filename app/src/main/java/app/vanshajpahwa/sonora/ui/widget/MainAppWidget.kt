package app.vanshajpahwa.sonora.ui.widget

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Bitmap
import android.os.SystemClock
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.provideContent
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.fillMaxSize
import app.vanshajpahwa.domain.manager.DataStoreManager
import app.vanshajpahwa.domain.mediaservice.handler.MediaPlayerHandler
import app.vanshajpahwa.domain.mediaservice.handler.PlaylistType
import app.vanshajpahwa.domain.utils.connectArtists
import app.vanshajpahwa.domain.utils.toListName
import app.vanshajpahwa.sonora.MainActivity
import app.vanshajpahwa.sonora.R
import app.vanshajpahwa.sonora.viewModel.SharedViewModel
import app.vanshajpahwa.sonora.viewModel.UIEvent
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withTimeoutOrNull
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

private const val COVER_WAIT_MS = 2_000L

/** The three home screen widgets. Each one is its own entry in the launcher's picker. */
enum class WidgetKind {
    STRIP,
    CARD,
    PANEL,
}

/** 4x1. Widgets already on a home screen reach this class through AppWidgetReceiver. */
class MainAppWidget : PlayerWidget(WidgetKind.STRIP)

/** 4x2. */
class CardAppWidget : PlayerWidget(WidgetKind.CARD)

/** 4x4. */
class PanelAppWidget : PlayerWidget(WidgetKind.PANEL)

/**
 * What the three widgets share: the player state they observe, the cover, and the composition
 * that hands both to the layout for [kind].
 */
abstract class PlayerWidget(
    private val kind: WidgetKind,
) : GlanceAppWidget(),
    KoinComponent {
    // The size the launcher actually gave the widget, which the layouts fit themselves to.
    override val sizeMode: SizeMode = SizeMode.Exact

    private val sharedViewModel by inject<SharedViewModel>()
    private val mediaPlayerHandler by inject<MediaPlayerHandler>()
    private val dataStoreManager by inject<DataStoreManager>()

    @SuppressLint("RestrictedApi")
    override suspend fun provideGlance(
        context: Context,
        id: GlanceId,
    ) {
        WidgetUpdater.start(context)

        // Nothing in here calls update(). update() runs provideGlance again, so a collector that
        // called it would start another collector on every emission, and each rebuild replaces
        // the RemoteViews: the widget blanks on a skip and comes back seconds later.
        // collectAsState below recomposes in place instead.

        val glassAtStart =
            runCatching { dataStoreManager.enableLiquidGlass.first() == DataStoreManager.TRUE }
                .getOrDefault(false)
        val placeholder = WidgetArtwork.placeholder(context)
        // Loaded before the first frame so a fresh composition opens on the cover. Bounded,
        // because the first frame must not wait on a slow network.
        withTimeoutOrNull(COVER_WAIT_MS) {
            WidgetArtwork.cover(context, sharedViewModel.nowPlayingScreenData.value.thumbnailURL)
        }

        provideContent {
            val control by sharedViewModel.controllerState.collectAsState()
            val screen by sharedViewModel.nowPlayingScreenData.collectAsState()
            val glassFlow =
                remember { dataStoreManager.enableLiquidGlass.map { it == DataStoreManager.TRUE } }
            val glass by glassFlow.collectAsState(initial = glassAtStart)

            val thumbUrl = screen.thumbnailURL
            // Not reset when the url changes: the previous cover and its tint stay until the next
            // cover has loaded, so a skip does not flash the placeholder in between.
            var art by remember { mutableStateOf(WidgetArtwork.cachedCover(thumbUrl)) }
            LaunchedEffect(thumbUrl) {
                art = WidgetArtwork.cover(context, thumbUrl)
            }
            val shown = art ?: placeholder

            // The timeline moves ten times a second, and collecting it would push new RemoteViews
            // at that rate. The playhead is read when the track, the play state or the reported
            // duration changes, and whenever a fresh composition starts, so the progress line
            // stands still in between.
            val totalFlow =
                remember { sharedViewModel.timeline.map { it.total }.distinctUntilChanged() }
            val reportedTotal by totalFlow.collectAsState(initial = sharedViewModel.timeline.value.total)
            val trackKey = "${screen.nowPlayingTitle}\n${screen.artistName}"
            val playhead = remember(trackKey, control.isPlaying, reportedTotal) { readPlayhead() }
            val progressLine = remember(playhead) { progressLineBitmap(playhead.fraction) }

            val upNext =
                if (kind == WidgetKind.PANEL) {
                    rememberUpNext(context, control.isShuffle, placeholder.tile)
                } else {
                    emptyList()
                }

            val content =
                WidgetContent(
                    title = screen.nowPlayingTitle.ifBlank { context.getString(R.string.app_name) },
                    artist = screen.artistName,
                    source = sourceLine(context, screen.playlistName, screen.playlistType),
                    cover = if (kind == WidgetKind.STRIP) shown.circle else shown.tile,
                    // Tinted from the cover, with the brightness capped so white text reads on
                    // any artwork. Without a cover it is the app's own dark surface.
                    surface = shown.tint,
                    glass = glass,
                    playhead = playhead,
                    progressLine = progressLine,
                    control = control,
                    upNext = upNext,
                )
            val onEvent: (UIEvent) -> Unit = { sharedViewModel.onUIEvent(it) }

            Box(
                modifier = GlanceModifier.fillMaxSize().clickable(actionStartActivity<MainActivity>()),
                contentAlignment = Alignment.Center,
            ) {
                when (kind) {
                    WidgetKind.STRIP -> StripLayout(content, onEvent)
                    WidgetKind.CARD -> CardLayout(content, onEvent)
                    WidgetKind.PANEL -> PanelLayout(content, onEvent) { playQueued(it) }
                }
            }
        }
    }

    /** The two songs after the current one, in the order they will play. */
    @Composable
    private fun rememberUpNext(
        context: Context,
        isShuffle: Boolean,
        fallbackThumb: Bitmap,
    ): List<UpNextItem> {
        val queue by mediaPlayerHandler.queueData.collectAsState()
        val nowPlaying by mediaPlayerHandler.nowPlaying.collectAsState()
        val tracks = queue?.data?.listTracks.orEmpty()
        val next =
            remember(tracks, nowPlaying?.mediaId, isShuffle) {
                // currentOrderIndex already accounts for shuffle, where a song's place in the
                // list is not its place in the play order.
                val order =
                    runCatching { mediaPlayerHandler.currentOrderIndex() }
                        .getOrDefault(-1)
                        .coerceAtLeast(0)
                (order + 1..order + 2).mapNotNull { index ->
                    tracks.getOrNull(index)?.let { index to it }
                }
            }
        val urls = next.map { (_, track) -> track.thumbnails?.lastOrNull()?.url }
        var thumbs by remember { mutableStateOf(emptyMap<String, Bitmap>()) }
        LaunchedEffect(urls) {
            thumbs =
                urls
                    .filterNotNull()
                    .mapNotNull { url -> WidgetArtwork.thumb(context, url)?.let { url to it } }
                    .toMap()
        }
        return next.mapIndexed { slot, (index, track) ->
            val url = urls[slot]
            UpNextItem(
                index = index,
                videoId = track.videoId,
                title = track.title,
                artist = track.artists.toListName().connectArtists(),
                thumb = url?.let { thumbs[it] ?: WidgetArtwork.cachedThumb(it) } ?: fallbackThumb,
            )
        }
    }

    // Read from the player itself. The view model's timeline keeps the previous track's position
    // for a moment after a skip, and that moment is exactly when this is called.
    private fun readPlayhead(): Playhead {
        val position = runCatching { mediaPlayerHandler.getProgress() }.getOrDefault(0L)
        val reported = runCatching { mediaPlayerHandler.getPlayerDuration() }.getOrDefault(0L)
        val total =
            if (reported > 0L) {
                reported
            } else {
                // The player has no duration until the stream is prepared.
                val state = mediaPlayerHandler.nowPlayingState.value
                (state.songEntity?.durationSeconds ?: state.track?.durationSeconds ?: 0) * 1000L
            }
        return Playhead(position.coerceAtLeast(0L), total, SystemClock.elapsedRealtime())
    }

    private fun sourceLine(
        context: Context,
        name: String,
        type: PlaylistType?,
    ): String? {
        if (name.isBlank()) return null
        // A radio is named after the song it grew from, so it is labelled as a radio, the way the
        // player's header labels it.
        val format =
            if (type == PlaylistType.RADIO) R.string.widget_source_radio else R.string.widget_source
        return context.getString(format, name)
    }

    private fun playQueued(item: UpNextItem) {
        val tracks = mediaPlayerHandler.queueData.value?.data?.listTracks.orEmpty()
        // The queue can change between drawing a row and the tap on it, so the place is checked
        // against the song before it is used.
        val index =
            if (tracks.getOrNull(item.index)?.videoId == item.videoId) {
                item.index
            } else {
                tracks.indexOfFirst { it.videoId == item.videoId }
            }
        if (index >= 0) mediaPlayerHandler.playMediaItemInMediaSource(index)
    }
}
