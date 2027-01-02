package app.vanshajpahwa.domain.mediaservice.player

import app.vanshajpahwa.domain.data.player.GenericMediaItem
import app.vanshajpahwa.domain.data.player.GenericPlaybackParameters
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

enum class PlaybackStall {
    /** Playing, or paused. */
    None,
    Loading,

    /** Nothing left to play until the connection is back. The player then goes on by itself. */
    NoConnection,
}

private val NeverStalled: StateFlow<PlaybackStall> = MutableStateFlow(PlaybackStall.None)

/**
 * Abstract interface for media player implementations
 */
interface MediaPlayerInterface {
    // Playback control
    fun play()

    fun pause()

    fun stop()

    fun seekTo(positionMs: Long)

    fun seekTo(
        mediaItemIndex: Int,
        positionMs: Long,
    )

    fun seekBack()

    fun seekForward()

    fun seekToNext()

    fun seekToPrevious()

    /**
     * Always advances to the previous media item, regardless of the current playback
     * position. This is the version used by UI affordances that should NOT exhibit
     * the "tap once to restart, tap again to go back" behaviour of [seekToPrevious]
     * (e.g. swiping the artwork pager). Implementations must skip the 3-second
     * "seek to start" threshold and go straight to the previous track.
     */
    fun seekToPreviousMediaItem()

    fun prepare()

    // Media item management
    fun setMediaItem(mediaItem: GenericMediaItem)

    fun addMediaItem(mediaItem: GenericMediaItem)

    fun addMediaItem(
        index: Int,
        mediaItem: GenericMediaItem,
    )

    fun removeMediaItem(index: Int)

    fun moveMediaItem(
        fromIndex: Int,
        toIndex: Int,
    )

    fun clearMediaItems()

    /** Empties the queue around the current song, which plays on. */
    fun keepOnlyCurrentItem() {
        for (index in mediaItemCount - 1 downTo 0) {
            if (index != currentMediaItemIndex) removeMediaItem(index)
        }
    }

    fun replaceMediaItem(
        index: Int,
        mediaItem: GenericMediaItem,
    )

    fun getMediaItemAt(index: Int): GenericMediaItem?

    fun getCurrentMediaTimeLine(): List<GenericMediaItem>

    fun getUnshuffledIndex(shuffledIndex: Int): Int

    /** Like [removeMediaItem], with the place in the order of play, which shuffle makes its own. */
    fun removeInPlayOrder(position: Int) = removeMediaItem(getUnshuffledIndex(position))

    /** Like [moveMediaItem], with places in the order of play. */
    fun moveInPlayOrder(
        from: Int,
        to: Int,
    ) = moveMediaItem(from, to)

    // Playback state properties
    val isPlaying: Boolean
    val currentPosition: Long
    val duration: Long
    val bufferedPosition: Long
    val bufferedPercentage: Int
    val currentMediaItem: GenericMediaItem?
    val currentMediaItemIndex: Int
    val mediaItemCount: Int
    val contentPosition: Long
    val playbackState: Int

    /** Why a song that should be playing makes no sound yet. */
    val stall: StateFlow<PlaybackStall>
        get() = NeverStalled

    // Navigation
    fun hasNextMediaItem(): Boolean

    fun hasPreviousMediaItem(): Boolean

    // Playback modes
    var shuffleModeEnabled: Boolean
    var repeatMode: Int
    var playWhenReady: Boolean
    var playbackParameters: GenericPlaybackParameters

    // Audio settings
    val audioSessionId: Int
    var volume: Float
    var skipSilenceEnabled: Boolean

    // Listener management
    fun addListener(listener: MediaPlayerListener)

    fun removeListener(listener: MediaPlayerListener)

    // Release resources
    fun release()
}