package app.vanshajpahwa.media3.carapp

import androidx.car.app.CarContext
import androidx.car.app.Screen
import androidx.car.app.model.Action
import androidx.car.app.model.CarIcon
import androidx.car.app.model.Header
import androidx.car.app.model.ItemList
import androidx.car.app.model.ListTemplate
import androidx.car.app.model.Row
import androidx.car.app.model.Template
import androidx.core.net.toUri
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.media3.common.util.UnstableApi
import app.vanshajpahwa.common.MERGING_DATA_TYPE
import app.vanshajpahwa.domain.data.player.GenericMediaItem
import app.vanshajpahwa.domain.mediaservice.handler.MediaPlayerHandler
import app.vanshajpahwa.media3.R
import app.vanshajpahwa.media3.utils.CoilBitmapLoader
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

/**
 * The queue, drawn from the player's own list in the order it will play.
 *
 * A row's place in that list is the index the player is asked to jump to, so the song that starts
 * is always the one that was tapped. The queue the handler publishes cannot stand in for it: while
 * a queue is still being filled it leaves the playing song out, which shifts every row by one.
 */
@UnstableApi
internal class QueueCarScreen(
    carContext: CarContext,
) : Screen(carContext),
    KoinComponent {
    private val handler: MediaPlayerHandler by inject()
    private val screenScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val bitmapLoader = CoilBitmapLoader(carContext, screenScope)
    private val covers = mutableMapOf<String, CarIcon>()
    private val requestedCovers = mutableSetOf<String>()
    private var invalidatePending = false

    init {
        lifecycle.addObserver(
            object : DefaultLifecycleObserver {
                override fun onDestroy(owner: LifecycleOwner) {
                    screenScope.cancel()
                }
            },
        )
        screenScope.launch {
            handler.queueData.collect { invalidate() }
        }
        screenScope.launch {
            handler.nowPlaying.collect { invalidate() }
        }
        screenScope.launch {
            handler.controlState.map { it.isShuffle }.distinctUntilChanged().collect { invalidate() }
        }
    }

    /** Loads the covers not asked for yet; those that arrive together go to the host together. */
    private fun loadCovers(songs: List<GenericMediaItem>) {
        songs.forEach { song ->
            if (!requestedCovers.add(song.mediaId)) return@forEach
            screenScope.launch {
                val videoId = song.mediaId.removePrefix(MERGING_DATA_TYPE.VIDEO)
                covers[song.mediaId] =
                    bitmapLoader.loadCarCover(song.metadata.artworkUri?.toUri(), videoId, ROW_ARTWORK_PX) ?: return@launch
                if (invalidatePending) return@launch
                invalidatePending = true
                delay(COVER_BATCH_MS)
                invalidatePending = false
                invalidate()
            }
        }
    }

    override fun onGetTemplate(): Template {
        val player = handler.player
        val order = player.getCurrentMediaTimeLine()
        val current = player.currentMediaItem
        val currentIndex =
            order
                .indexOfFirst { it === current }
                .takeIf { it >= 0 }
                ?: order.indexOfFirst { it.mediaId == current?.mediaId }
        val maxRows = carContext.listContentLimit()

        // Window the list around the playing track when the queue exceeds the host row limit
        val start = if (order.size <= maxRows) 0 else minOf(currentIndex.coerceAtLeast(0), order.size - maxRows)
        val visible = order.subList(start, minOf(order.size, start + maxRows))

        loadCovers(visible)

        val itemListBuilder =
            ItemList
                .Builder()
                .setNoItemsMessage(carContext.getString(R.string.car_queue_empty))
        visible.forEachIndexed { offset, item ->
            val index = start + offset
            itemListBuilder.addItem(
                Row
                    .Builder()
                    .setTitle(item.metadata.title?.takeIf { it.isNotBlank() } ?: item.mediaId)
                    .apply {
                        val artist = item.metadata.artist.orEmpty()
                        if (index == currentIndex) {
                            addText(carContext.nowPlayingText(artist))
                        } else if (artist.isNotBlank()) {
                            addText(artist)
                        }
                    }.setImage(covers[item.mediaId] ?: carContext.coverPlaceholder(), Row.IMAGE_TYPE_LARGE)
                    .setOnClickListener {
                        handler.playMediaItemInMediaSource(index)
                    }.build(),
            )
        }

        val queueName = carContext.carQueueTitle(handler.queueData.value?.data, handler.playingVideoId())
        return ListTemplate
            .Builder()
            // Standard identity so the host draws the equalizer panel;
            // navigating on tap is the app's job via the listener
            .addAction(
                Action
                    .Builder(Action.MEDIA_PLAYBACK)
                    .setOnClickListener {
                        // The queue is always pushed from the playback screen
                        screenManager.pop()
                    }.build(),
            ).setHeader(
                Header
                    .Builder()
                    .setStartHeaderAction(Action.BACK)
                    .setTitle(queueName)
                    .build(),
            ).setSingleList(itemListBuilder.build())
            .build()
    }

    private companion object {
        const val COVER_BATCH_MS = 300L
    }
}
