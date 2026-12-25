package app.vanshajpahwa.media3.exoplayer

import android.os.Handler
import android.os.Looper
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.DeviceInfo
import androidx.media3.common.ForwardingPlayer
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Metadata
import androidx.media3.common.PlaybackException
import androidx.media3.common.PlaybackParameters
import androidx.media3.common.Player
import androidx.media3.common.Timeline
import androidx.media3.common.TrackSelectionParameters
import androidx.media3.common.Tracks
import androidx.media3.common.VideoSize
import androidx.media3.common.text.CueGroup
import androidx.media3.common.util.UnstableApi
import androidx.media3.common.util.Util
import app.vanshajpahwa.domain.data.player.GenericMediaItem
import app.vanshajpahwa.domain.mediaservice.player.MediaPlayerInterface
import app.vanshajpahwa.domain.mediaservice.player.MediaPlayerListener
import app.vanshajpahwa.logger.Logger
import app.vanshajpahwa.media3.utils.asCarArtwork

/**
 * The player the media session sees: the real player, with the real queue for a timeline.
 *
 * Playback runs one ExoPlayer per song, so the player underneath only ever reports a single item
 * and a session built on it has no queue to offer. This reads the queue from [queue], in the order
 * it will play, and reports it as the timeline with the playing song as the current item. Seeking
 * to another item plays that song through [queue], which is the same path the app's own queue
 * screen takes. Everything else passes straight through.
 *
 * The timeline and the current index always change together and are announced in the same call,
 * because the session rejects a current index that its last timeline does not hold.
 */
@UnstableApi
internal class SessionQueuePlayer(
    player: Player,
    private val queue: MediaPlayerInterface,
) : ForwardingPlayer(player) {
    private class Snapshot(
        val source: List<GenericMediaItem>,
        val items: List<MediaItem>,
        // Where the first item sits in the whole play order; a long queue is shown as a window.
        val offset: Int,
        val index: Int,
        val durationUs: Long,
    ) {
        val timeline: Timeline = QueueTimeline(items, index, durationUs)
    }

    private val mainHandler = Handler(Looper.getMainLooper())
    private val listeners = LinkedHashMap<Player.Listener, QueueListener>()
    private var snapshot: Snapshot? = null

    /**
     * While a car is connected its screen draws the session's picture, and it only has room for a
     * square one. The picture is asked for as a square then, and as it is at any other time.
     */
    var squareArtwork = false
        set(value) {
            if (field == value) return
            field = value
            listeners.values.toList().forEach { it.target.onMediaMetadataChanged(mediaMetadata) }
        }

    @Volatile
    private var refreshPending = false
    private val refreshRunnable =
        Runnable {
            refreshPending = false
            refresh(announceItem = true)
        }

    init {
        queue.addListener(
            object : MediaPlayerListener {
                // A queue is filled a song at a time, so its changes are gathered before the
                // session is told; a change of song is passed on at once.
                override fun onTimelineChanged(
                    list: List<GenericMediaItem>,
                    reason: String,
                ) = scheduleRefresh(QUEUE_SETTLE_MS)

                override fun onMediaItemTransition(
                    mediaItem: GenericMediaItem?,
                    reason: Int,
                ) = scheduleRefresh(0L)

                override fun onShuffleModeEnabledChanged(
                    shuffleModeEnabled: Boolean,
                    list: List<GenericMediaItem>,
                ) = scheduleRefresh(0L)
            },
        )
        // A queue restored before the session exists is there from its first read.
        refresh(announceItem = false)
    }

    private fun scheduleRefresh(delayMs: Long) {
        if (delayMs == 0L) {
            mainHandler.removeCallbacks(refreshRunnable)
            refreshPending = true
            mainHandler.post(refreshRunnable)
        } else if (!refreshPending) {
            refreshPending = true
            mainHandler.postDelayed(refreshRunnable, delayMs)
        }
    }

    /**
     * Reads the queue again and, when it or the playing song differs, publishes it and tells every
     * listener. [announceItem] also reports the change of song, for when the player underneath
     * will not report it itself.
     */
    private fun refresh(announceItem: Boolean) {
        val previous = snapshot
        val next =
            try {
                buildSnapshot(previous)
            } catch (e: Exception) {
                Logger.e(TAG, "reading the queue failed: ${e.message}")
                return
            }
        if (next === previous) return
        snapshot = next
        val targets = listeners.values.toList()
        val timeline = next?.timeline ?: super.getCurrentTimeline()
        targets.forEach { it.target.onTimelineChanged(timeline, Player.TIMELINE_CHANGE_REASON_PLAYLIST_CHANGED) }
        val songChanged = previous != null && next != null && previous.offset + previous.index != next.offset + next.index
        if (announceItem && songChanged) {
            val item = next?.let { it.items.getOrNull(it.index) }
            targets.forEach {
                it.target.onMediaItemTransition(item, Player.MEDIA_ITEM_TRANSITION_REASON_PLAYLIST_CHANGED)
            }
        }
    }

    /** The queue as it stands, or [previous] itself when nothing about it has changed. */
    private fun buildSnapshot(previous: Snapshot?): Snapshot? {
        val order = queue.getCurrentMediaTimeLine()
        if (order.isEmpty()) return null
        val current = queue.currentMediaItem
        var position = order.indexOfFirst { it === current }
        if (position < 0 && current != null) position = order.indexOfFirst { it.mediaId == current.mediaId }
        if (position < 0) position = 0
        val start = if (order.size <= MAX_ITEMS) 0 else (position - ITEMS_BEFORE).coerceIn(0, order.size - MAX_ITEMS)
        val source = order.subList(start, minOf(order.size, start + MAX_ITEMS)).toList()
        val index = position - start
        val durationMs = super.getDuration()
        val durationUs = if (durationMs == C.TIME_UNSET || durationMs <= 0) C.TIME_UNSET else Util.msToUs(durationMs)
        val sameSongs =
            previous != null &&
                previous.source.size == source.size &&
                previous.source.indices.all { previous.source[it] === source[it] }
        if (previous != null && sameSongs && previous.offset == start && previous.index == index && previous.durationUs == durationUs) {
            return previous
        }
        val items = if (previous != null && sameSongs) previous.items else source.map { it.toMedia3MediaItem() }
        return Snapshot(source, items, start, index, durationUs)
    }

    override fun addListener(listener: Player.Listener) {
        if (listeners.containsKey(listener)) return
        val wrapped = QueueListener(listener)
        listeners[listener] = wrapped
        super.addListener(wrapped)
    }

    override fun removeListener(listener: Player.Listener) {
        listeners.remove(listener)?.let { super.removeListener(it) }
    }

    override fun getMediaMetadata(): MediaMetadata = forSurface(super.getMediaMetadata())

    private fun forSurface(metadata: MediaMetadata): MediaMetadata {
        val artwork = metadata.artworkUri
        if (!squareArtwork || artwork == null) return metadata
        return metadata.buildUpon().setArtworkUri(artwork.asCarArtwork()).build()
    }

    override fun getCurrentTimeline(): Timeline = snapshot?.timeline ?: super.getCurrentTimeline()

    override fun getCurrentMediaItemIndex(): Int = snapshot?.index ?: super.getCurrentMediaItemIndex()

    override fun getCurrentPeriodIndex(): Int = snapshot?.index ?: super.getCurrentPeriodIndex()

    override fun getMediaItemCount(): Int = snapshot?.items?.size ?: super.getMediaItemCount()

    override fun getMediaItemAt(index: Int): MediaItem = snapshot?.items?.get(index) ?: super.getMediaItemAt(index)

    override fun getNextMediaItemIndex(): Int {
        val current = snapshot ?: return super.getNextMediaItemIndex()
        return if (current.index + 1 < current.items.size) current.index + 1 else C.INDEX_UNSET
    }

    override fun getPreviousMediaItemIndex(): Int {
        val current = snapshot ?: return super.getPreviousMediaItemIndex()
        return if (current.index > 0) current.index - 1 else C.INDEX_UNSET
    }

    override fun seekToDefaultPosition(mediaItemIndex: Int) = seekToItem(mediaItemIndex, C.TIME_UNSET)

    override fun seekTo(
        mediaItemIndex: Int,
        positionMs: Long,
    ) = seekToItem(mediaItemIndex, positionMs)

    private fun seekToItem(
        index: Int,
        positionMs: Long,
    ) {
        val current = snapshot
        when {
            current == null -> {
                if (positionMs == C.TIME_UNSET) super.seekToDefaultPosition(index) else super.seekTo(index, positionMs)
            }

            index == current.index -> {
                if (positionMs == C.TIME_UNSET) super.seekToDefaultPosition() else super.seekTo(positionMs)
            }

            index in current.items.indices -> {
                val target = queue.getUnshuffledIndex(current.offset + index)
                if (target < 0) return
                queue.seekTo(target, if (positionMs == C.TIME_UNSET) 0L else positionMs.coerceAtLeast(0L))
                queue.prepare()
                queue.playWhenReady = true
            }
        }
    }

    // The session callback starts playback itself and hands the session an empty list. Passing
    // that on would empty the player that has just been told what to play.
    override fun setMediaItems(mediaItems: MutableList<MediaItem>) {
        if (mediaItems.isNotEmpty()) super.setMediaItems(mediaItems)
    }

    override fun setMediaItems(
        mediaItems: MutableList<MediaItem>,
        resetPosition: Boolean,
    ) {
        if (mediaItems.isNotEmpty()) super.setMediaItems(mediaItems, resetPosition)
    }

    override fun setMediaItems(
        mediaItems: MutableList<MediaItem>,
        startIndex: Int,
        startPositionMs: Long,
    ) {
        if (mediaItems.isNotEmpty()) super.setMediaItems(mediaItems, startIndex, startPositionMs)
    }

    override fun addMediaItems(mediaItems: MutableList<MediaItem>) {
        if (mediaItems.isNotEmpty()) super.addMediaItems(mediaItems)
    }

    override fun addMediaItems(
        index: Int,
        mediaItems: MutableList<MediaItem>,
    ) {
        if (mediaItems.isNotEmpty()) super.addMediaItems(index, mediaItems)
    }

    /**
     * Passes the player's events on, with the queue in place of the single item timeline and this
     * player in place of the one underneath.
     */
    private inner class QueueListener(
        val target: Player.Listener,
    ) : Player.Listener {
        override fun onEvents(
            player: Player,
            events: Player.Events,
        ) = target.onEvents(this@SessionQueuePlayer, events)

        override fun onTimelineChanged(
            timeline: Timeline,
            reason: Int,
        ) {
            refresh(announceItem = false)
            if (snapshot == null) target.onTimelineChanged(timeline, reason)
        }

        override fun onMediaItemTransition(
            mediaItem: MediaItem?,
            reason: Int,
        ) {
            refresh(announceItem = false)
            target.onMediaItemTransition(mediaItem, reason)
        }

        override fun onPositionDiscontinuity(
            oldPosition: Player.PositionInfo,
            newPosition: Player.PositionInfo,
            reason: Int,
        ) {
            val index = snapshot?.index
            if (index == null) {
                target.onPositionDiscontinuity(oldPosition, newPosition, reason)
            } else {
                target.onPositionDiscontinuity(oldPosition.at(index), newPosition.at(index), reason)
            }
        }

        private fun Player.PositionInfo.at(index: Int) =
            Player.PositionInfo(
                windowUid,
                index,
                mediaItem,
                periodUid,
                index,
                positionMs,
                contentPositionMs,
                adGroupIndex,
                adIndexInAdGroup,
            )

        override fun onTracksChanged(tracks: Tracks) = target.onTracksChanged(tracks)

        override fun onMediaMetadataChanged(mediaMetadata: MediaMetadata) = target.onMediaMetadataChanged(forSurface(mediaMetadata))

        override fun onPlaylistMetadataChanged(mediaMetadata: MediaMetadata) = target.onPlaylistMetadataChanged(mediaMetadata)

        override fun onIsLoadingChanged(isLoading: Boolean) = target.onIsLoadingChanged(isLoading)

        override fun onAvailableCommandsChanged(availableCommands: Player.Commands) =
            target.onAvailableCommandsChanged(availableCommands)

        override fun onTrackSelectionParametersChanged(parameters: TrackSelectionParameters) =
            target.onTrackSelectionParametersChanged(parameters)

        override fun onPlaybackStateChanged(playbackState: Int) = target.onPlaybackStateChanged(playbackState)

        override fun onPlayWhenReadyChanged(
            playWhenReady: Boolean,
            reason: Int,
        ) = target.onPlayWhenReadyChanged(playWhenReady, reason)

        override fun onPlaybackSuppressionReasonChanged(playbackSuppressionReason: Int) =
            target.onPlaybackSuppressionReasonChanged(playbackSuppressionReason)

        override fun onIsPlayingChanged(isPlaying: Boolean) = target.onIsPlayingChanged(isPlaying)

        override fun onRepeatModeChanged(repeatMode: Int) = target.onRepeatModeChanged(repeatMode)

        override fun onShuffleModeEnabledChanged(shuffleModeEnabled: Boolean) =
            target.onShuffleModeEnabledChanged(shuffleModeEnabled)

        override fun onPlayerError(error: PlaybackException) = target.onPlayerError(error)

        override fun onPlayerErrorChanged(error: PlaybackException?) = target.onPlayerErrorChanged(error)

        override fun onPlaybackParametersChanged(playbackParameters: PlaybackParameters) =
            target.onPlaybackParametersChanged(playbackParameters)

        override fun onSeekBackIncrementChanged(seekBackIncrementMs: Long) =
            target.onSeekBackIncrementChanged(seekBackIncrementMs)

        override fun onSeekForwardIncrementChanged(seekForwardIncrementMs: Long) =
            target.onSeekForwardIncrementChanged(seekForwardIncrementMs)

        override fun onMaxSeekToPreviousPositionChanged(maxSeekToPreviousPositionMs: Long) =
            target.onMaxSeekToPreviousPositionChanged(maxSeekToPreviousPositionMs)

        override fun onAudioSessionIdChanged(audioSessionId: Int) = target.onAudioSessionIdChanged(audioSessionId)

        override fun onAudioAttributesChanged(audioAttributes: AudioAttributes) =
            target.onAudioAttributesChanged(audioAttributes)

        override fun onVolumeChanged(volume: Float) = target.onVolumeChanged(volume)

        override fun onSkipSilenceEnabledChanged(skipSilenceEnabled: Boolean) =
            target.onSkipSilenceEnabledChanged(skipSilenceEnabled)

        override fun onDeviceInfoChanged(deviceInfo: DeviceInfo) = target.onDeviceInfoChanged(deviceInfo)

        override fun onDeviceVolumeChanged(
            volume: Int,
            muted: Boolean,
        ) = target.onDeviceVolumeChanged(volume, muted)

        override fun onVideoSizeChanged(videoSize: VideoSize) = target.onVideoSizeChanged(videoSize)

        override fun onSurfaceSizeChanged(
            width: Int,
            height: Int,
        ) = target.onSurfaceSizeChanged(width, height)

        override fun onRenderedFirstFrame() = target.onRenderedFirstFrame()

        override fun onCues(cueGroup: CueGroup) = target.onCues(cueGroup)

        override fun onMetadata(metadata: Metadata) = target.onMetadata(metadata)
    }

    /** One window and one period for each queued song; only the playing one knows its length. */
    private class QueueTimeline(
        private val items: List<MediaItem>,
        private val currentIndex: Int,
        private val currentDurationUs: Long,
    ) : Timeline() {
        override fun getWindowCount(): Int = items.size

        override fun getWindow(
            windowIndex: Int,
            window: Timeline.Window,
            defaultPositionProjectionUs: Long,
        ): Timeline.Window =
            window.set(
                windowIndex,
                items[windowIndex],
                null,
                C.TIME_UNSET,
                C.TIME_UNSET,
                C.TIME_UNSET,
                true,
                false,
                null,
                0L,
                if (windowIndex == currentIndex) currentDurationUs else C.TIME_UNSET,
                windowIndex,
                windowIndex,
                0L,
            )

        override fun getPeriodCount(): Int = items.size

        override fun getPeriod(
            periodIndex: Int,
            period: Timeline.Period,
            setIds: Boolean,
        ): Timeline.Period =
            period.set(
                if (setIds) periodIndex else null,
                if (setIds) periodIndex else null,
                periodIndex,
                if (periodIndex == currentIndex) currentDurationUs else C.TIME_UNSET,
                0L,
            )

        override fun getIndexOfPeriod(uid: Any): Int = (uid as? Int)?.takeIf { it in items.indices } ?: C.INDEX_UNSET

        override fun getUidOfPeriod(periodIndex: Int): Any = periodIndex
    }

    private companion object {
        const val TAG = "SessionQueuePlayer"
        const val QUEUE_SETTLE_MS = 300L

        /** The most songs reported at once, and how many of them come before the playing one. */
        const val MAX_ITEMS = 200
        const val ITEMS_BEFORE = 20
    }
}
