package app.vanshajpahwa.media3.service.callback

import android.content.Context
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.cache.Cache
import app.vanshajpahwa.common.Config
import app.vanshajpahwa.common.LOCAL_PLAYLIST_ID_SAVED_QUEUE
import app.vanshajpahwa.common.MERGING_DATA_TYPE
import app.vanshajpahwa.domain.data.entities.DownloadState
import app.vanshajpahwa.domain.data.model.browse.album.Track
import app.vanshajpahwa.domain.manager.DataStoreManager
import app.vanshajpahwa.domain.mediaservice.handler.MediaPlayerHandler
import app.vanshajpahwa.domain.mediaservice.handler.PlaylistType
import app.vanshajpahwa.domain.mediaservice.handler.QueueData
import app.vanshajpahwa.domain.repository.SongRepository
import app.vanshajpahwa.domain.repository.StreamRepository
import app.vanshajpahwa.domain.utils.toTrack
import app.vanshajpahwa.media3.R
import app.vanshajpahwa.media3.extension.isFullyCached
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.lastOrNull
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull

/** The song Resume would play. [live] is true when it is already loaded in the player. */
internal data class CarResumeTarget(
    val videoId: String,
    val title: String,
    val live: Boolean,
)

/**
 * Starts playback for the car: a tapped song with its list as the queue, a whole list in order or
 * shuffled, or the last thing that was playing.
 */
@UnstableApi
internal class CarPlayback(
    private val context: Context,
    private val handler: MediaPlayerHandler,
    private val library: CarLibrary,
    private val dataStoreManager: DataStoreManager,
    private val songRepository: SongRepository,
    private val streamRepository: StreamRepository,
    private val playerCache: Cache,
) {
    /** Plays whatever [mediaId] stands for. False when there was nothing to start. */
    suspend fun playMediaId(mediaId: String): Boolean {
        if (CarMediaIds.isAction(mediaId)) {
            val (kind, listId) = CarMediaIds.parseAction(mediaId)
            return when (kind) {
                CarMediaIds.ACTION_RESUME -> resume() || shuffleSomething()
                CarMediaIds.ACTION_SHUFFLE -> playWhole(listId, shuffle = true)
                CarMediaIds.ACTION_PLAY -> playInOrder(listId)
                else -> false
            }
        }
        val videoId = CarMediaIds.videoOf(mediaId)
        val listId = CarMediaIds.listOf(mediaId)
        val list = if (listId.isBlank()) null else library.songList(listId)
        val index = list?.tracks?.indexOfFirst { it.videoId == videoId } ?: -1
        // A row the list no longer holds still plays the song that was tapped, on its own.
        if (list == null || index < 0) return playSingle(videoId)
        start(list, list.tracks, index)
        return true
    }

    private suspend fun playInOrder(listId: String): Boolean {
        val list = library.songList(listId)?.takeIf { it.tracks.isNotEmpty() } ?: return false
        switchShuffle(on = false)
        return playTracks(list, shuffle = false)
    }

    suspend fun playWhole(
        listId: String,
        shuffle: Boolean,
    ): Boolean {
        val list = library.songList(listId) ?: return false
        return playTracks(list, shuffle)
    }

    /**
     * Plays [list] from [startIndex], or in a random order from any of its songs.
     *
     * Shuffling turns the player's own shuffle on, so the shuffle button shows what is happening
     * and switching it off brings the list back into its order. Explicit songs are dropped when the
     * app is set to refuse them, because the player would stop on the first one instead of
     * skipping it.
     */
    suspend fun playTracks(
        list: CarSongList,
        shuffle: Boolean,
        startIndex: Int = 0,
    ): Boolean {
        val wanted = list.tracks.getOrNull(startIndex)
        val allowed = allowed(list.tracks)
        if (allowed.isEmpty()) return false
        if (shuffle) {
            switchShuffle(on = true)
            start(list, allowed, allowed.indices.random())
        } else {
            start(list, allowed, if (wanted == null) 0 else allowed.indexOf(wanted).coerceAtLeast(0))
        }
        return true
    }

    /** One song with a radio queue built from it. */
    suspend fun playSingle(videoId: String?): Boolean {
        if (videoId.isNullOrBlank()) return false
        val track =
            songRepository.getSongById(videoId).first()?.toTrack()
                ?: library.searchResults.firstOrNull { it.videoId == videoId }
                ?: withTimeoutOrNull(NETWORK_WAIT_MS) { streamRepository.getFullMetadata(videoId).lastOrNull()?.data }
                ?: return false
        withContext(Dispatchers.Main) {
            handler.setQueueData(
                QueueData.Data(
                    listTracks = arrayListOf(track),
                    firstPlayedTrack = track,
                    playlistId = "RDAMVM$videoId",
                    playlistName = context.getString(R.string.car_radio_queue, track.title),
                    playlistType = PlaylistType.RADIO,
                    continuation = null,
                ),
            )
            handler.loadMediaItem(track, Config.SONG_CLICK, 0)
        }
        return true
    }

    /**
     * What Resume would play: the song loaded in the player, else the song the app saved on its way
     * out, else the newest song in the history.
     */
    suspend fun resumeTarget(): CarResumeTarget? {
        val current = withContext(Dispatchers.Main) { handler.player.currentMediaItem }
        if (current != null && current.mediaId.isNotBlank()) {
            return CarResumeTarget(
                videoId = current.mediaId.removePrefix(MERGING_DATA_TYPE.VIDEO),
                title = current.metadata.title.orEmpty(),
                live = true,
            )
        }
        val saved = savedTrack() ?: library.recents().firstOrNull()?.toTrack() ?: return null
        return CarResumeTarget(saved.videoId, saved.title, live = false)
    }

    /**
     * Carries on with the loaded song when there is one. With the app set to save its queue that is
     * the song, queue and position it restored at start. Otherwise the saved song starts again
     * with its saved queue, or the newest played song with the history behind it.
     */
    suspend fun resume(): Boolean {
        val live =
            withContext(Dispatchers.Main) {
                val player = handler.player
                if (player.currentMediaItem == null) {
                    false
                } else {
                    if (!player.isPlaying) player.play()
                    true
                }
            }
        if (live) return true
        val saved = savedTrack()
        if (saved != null) {
            val queue =
                songRepository
                    .getSavedQueue()
                    .firstOrNull()
                    ?.firstOrNull()
                    ?.listTrack
                    .orEmpty()
            val tracks = if (queue.any { it.videoId == saved.videoId }) queue else listOf(saved) + queue
            val list =
                CarSongList(
                    tracks = tracks,
                    name = dataStoreManager.playlistFromSaved.first(),
                    playlistId = LOCAL_PLAYLIST_ID_SAVED_QUEUE,
                    type = PlaylistType.PLAYLIST,
                )
            start(list, tracks, tracks.indexOfFirst { it.videoId == saved.videoId })
            return true
        }
        return playWhole(CarMediaIds.RECENTLY_PLAYED, shuffle = false)
    }

    /** Favourites, then Most played, then Downloaded, shuffled: the first that has songs. */
    suspend fun shuffleSomething(): Boolean =
        playWhole(CarMediaIds.FAVORITE, shuffle = true) ||
            playWhole(CarMediaIds.MOST_PLAYED, shuffle = true) ||
            playWhole(CarMediaIds.DOWNLOADED, shuffle = true)

    /** True when [videoId] is downloaded, or wholly in the player's cache. */
    suspend fun playsOffline(videoId: String): Boolean {
        val song = songRepository.getSongById(videoId).first()
        if (song?.downloadState == DownloadState.STATE_DOWNLOADED) return true
        return runCatching { playerCache.isFullyCached(videoId, 0L) }.getOrDefault(false)
    }

    private suspend fun savedTrack(): Track? {
        if (dataStoreManager.saveRecentSongAndQueue.first() != DataStoreManager.Values.TRUE) return null
        val id = dataStoreManager.recentMediaId.first()
        if (id.isBlank()) return null
        return songRepository.getSongById(id).first()?.toTrack()
    }

    private suspend fun allowed(tracks: List<Track>): List<Track> =
        if (dataStoreManager.explicitContentEnabled.first() == DataStoreManager.Values.FALSE) {
            tracks.filterNot { it.isExplicit }
        } else {
            tracks
        }

    private suspend fun switchShuffle(on: Boolean) =
        withContext(Dispatchers.Main) {
            if (handler.player.shuffleModeEnabled != on) handler.player.shuffleModeEnabled = on
        }

    private suspend fun start(
        list: CarSongList,
        tracks: List<Track>,
        index: Int,
    ) {
        val first = tracks[index]
        // The handler and the player behind it are only ever driven from the main thread.
        withContext(Dispatchers.Main) {
            handler.setQueueData(
                QueueData.Data(
                    listTracks = ArrayList(tracks),
                    firstPlayedTrack = first,
                    playlistId = list.playlistId,
                    playlistName = list.name,
                    playlistType = list.type,
                    continuation = null,
                ),
            )
            handler.loadMediaItem(first, Config.PLAYLIST_CLICK, index)
        }
    }

    private companion object {
        const val NETWORK_WAIT_MS = 4_000L
    }
}
