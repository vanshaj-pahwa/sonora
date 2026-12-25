package app.vanshajpahwa.media3.service.callback

import android.content.Context
import app.vanshajpahwa.common.CHART_SUPPORTED_COUNTRY
import app.vanshajpahwa.domain.data.entities.AlbumEntity
import app.vanshajpahwa.domain.data.entities.LocalPlaylistEntity
import app.vanshajpahwa.domain.data.entities.PlaylistEntity
import app.vanshajpahwa.domain.data.entities.SongEntity
import app.vanshajpahwa.domain.data.model.browse.album.Track
import app.vanshajpahwa.domain.mediaservice.handler.PlaylistType
import app.vanshajpahwa.domain.repository.AlbumRepository
import app.vanshajpahwa.domain.repository.LocalPlaylistRepository
import app.vanshajpahwa.domain.repository.PlaylistRepository
import app.vanshajpahwa.domain.repository.SongRepository
import app.vanshajpahwa.domain.utils.toTrack
import app.vanshajpahwa.logger.Logger
import app.vanshajpahwa.media3.R
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.lastOrNull
import kotlinx.coroutines.withTimeoutOrNull
import java.util.concurrent.ConcurrentHashMap

/** A list of songs as the player takes it: the tracks in order and how to label the queue. */
internal data class CarSongList(
    val tracks: List<Track>,
    val name: String,
    val playlistId: String? = null,
    val type: PlaylistType = PlaylistType.LOCAL_PLAYLIST,
)

/**
 * Every song list the car can show or play, by list id.
 *
 * Lists the library owns come from the database. An album or a YouTube playlist is read from the
 * database when the app has it, and otherwise fetched once and kept in memory, never written back.
 */
internal class CarLibrary(
    private val context: Context,
    private val scope: CoroutineScope,
    private val songRepository: SongRepository,
    private val localPlaylistRepository: LocalPlaylistRepository,
    private val playlistRepository: PlaylistRepository,
    private val albumRepository: AlbumRepository,
    private val homeStore: CarHomeStore,
) {
    /** Called with a list id when a list that was still loading has arrived. */
    var onListLoaded: (String) -> Unit = {}

    @Volatile
    var searchResults: List<Track> = emptyList()

    private val fetched = ConcurrentHashMap<String, CarSongList>()
    private val fetching = ConcurrentHashMap<String, Deferred<CarSongList?>>()

    suspend fun liked(): List<SongEntity> = songRepository.getLikedSongs().first()

    suspend fun downloaded(): List<SongEntity> = songRepository.getDownloadedSongs().first().orEmpty()

    suspend fun mostPlayed(): List<SongEntity> =
        songRepository.getMostPlayedSongs().first().sortedByDescending { it.totalPlayTime }

    suspend fun recents(): List<SongEntity> = songRepository.getRecentSongsAsFlow(RECENTS_LIMIT).first()

    suspend fun allSongs(): List<SongEntity> =
        songRepository.getAllSongs(ALL_SONGS_LIMIT).first().sortedByDescending { it.inLibrary }

    suspend fun localPlaylists(): List<LocalPlaylistEntity> = localPlaylistRepository.getAllLocalPlaylists().first()

    suspend fun recentAlbums(): List<AlbumEntity> = albumRepository.getAllAlbums(RECENT_FOLDERS_LIMIT).first()

    suspend fun recentPlaylists(): List<PlaylistEntity> = playlistRepository.getAllPlaylists(RECENT_FOLDERS_LIMIT).first()

    /**
     * The songs of [listId], or null when the id names no list or the list could not be read.
     *
     * A list that needs the network waits at most [waitMs] for it. When that runs out the fetch
     * carries on and [onListLoaded] reports the list once it is in.
     */
    suspend fun songList(
        listId: String,
        waitMs: Long = LIST_WAIT_MS,
    ): CarSongList? =
        when (listId) {
            CarMediaIds.FAVORITE -> local(liked(), R.string.favorites)
            CarMediaIds.DOWNLOADED -> local(downloaded(), R.string.downloaded)
            CarMediaIds.MOST_PLAYED -> local(mostPlayed(), R.string.most_played)
            CarMediaIds.RECENTLY_PLAYED -> local(recents(), R.string.car_jump_back_in)
            CarMediaIds.SONG -> local(allSongs(), R.string.car_all_songs)
            CarMediaIds.SEARCH -> CarSongList(searchResults, context.getString(R.string.search))
            CarMediaIds.CHART -> chart()
            else -> keyedList(listId, waitMs)
        }

    private suspend fun keyedList(
        listId: String,
        waitMs: Long,
    ): CarSongList? {
        CarMediaIds.keyOf(listId, CarMediaIds.PLAYLIST)?.let { return localPlaylist(it) }
        CarMediaIds.keyOf(listId, CarMediaIds.SUGGESTION)?.let { seed ->
            return homeStore.read().suggestions.firstOrNull { it.seedId == seed }?.let {
                CarSongList(it.tracks, context.getString(R.string.car_more_like, it.seedTitle))
            }
        }
        fetched[listId]?.let { return it }
        CarMediaIds.keyOf(listId, CarMediaIds.ALBUM)?.let { id ->
            return savedAlbum(id) ?: fetch(listId, waitMs) { loadAlbum(id) }
        }
        CarMediaIds.keyOf(listId, CarMediaIds.ONLINE_PLAYLIST)?.let { id ->
            return savedPlaylist(id) ?: fetch(listId, waitMs) { loadPlaylist(id) }
        }
        return null
    }

    private fun local(
        songs: List<SongEntity>,
        nameRes: Int,
    ) = CarSongList(songs.map { it.toTrack() }, context.getString(nameRes))

    private fun chart(): CarSongList {
        val online = homeStore.read()
        return CarSongList(online.chartTracks, chartTitle(online.chartRegion))
    }

    /** "Top in India", or the worldwide wording for the global chart and an unknown region. */
    fun chartTitle(region: String?): String {
        val index = CHART_SUPPORTED_COUNTRY.items.indexOf(region)
        val country =
            CHART_SUPPORTED_COUNTRY.itemsData.getOrNull(index)
        return if (region == GLOBAL_REGION || country.isNullOrBlank()) {
            context.getString(R.string.car_top_worldwide)
        } else {
            context.getString(R.string.car_top_in, country)
        }
    }

    private suspend fun localPlaylist(key: String): CarSongList? {
        val id = key.toLongOrNull() ?: return null
        val playlist = localPlaylistRepository.getLocalPlaylist(id).lastOrNull()?.data ?: return null
        val ids = playlist.tracks.orEmpty()
        val songs = if (ids.isEmpty()) emptyList() else songRepository.getSongsByListVideoId(ids).first()
        return CarSongList(
            tracks = songs.map { it.toTrack() },
            name = "${context.getString(R.string.playlists)} \"${playlist.title}\"",
            playlistId = key,
        )
    }

    /** An album the app has opened before, when every one of its songs is still in the database. */
    private suspend fun savedAlbum(id: String): CarSongList? {
        val album = albumRepository.getAlbum(id).first() ?: return null
        val songs = savedSongs(album.tracks) ?: return null
        return CarSongList(songs, album.title, id)
    }

    private suspend fun savedPlaylist(id: String): CarSongList? {
        val playlist = playlistRepository.getPlaylist(id).first() ?: return null
        val songs = savedSongs(playlist.tracks) ?: return null
        return CarSongList(songs, playlist.title, id)
    }

    private suspend fun savedSongs(ids: List<String>?): List<Track>? {
        if (ids.isNullOrEmpty()) return null
        val songs = songRepository.getSongsByListVideoId(ids).first()
        return songs.takeIf { it.size == ids.size }?.map { it.toTrack() }
    }

    private suspend fun loadAlbum(id: String): CarSongList? {
        val album = albumRepository.getAlbumData(id).lastOrNull()?.data ?: return null
        return album.tracks.takeIf { it.isNotEmpty() }?.let { CarSongList(it, album.title, id) }
    }

    private suspend fun loadPlaylist(id: String): CarSongList? {
        val playlist =
            playlistRepository
                .getPlaylistData(id, context.getString(R.string.view_count))
                .lastOrNull()
                ?.data
                ?.first ?: return null
        return playlist.tracks.takeIf { it.isNotEmpty() }?.let { CarSongList(it, playlist.title, id) }
    }

    private suspend fun fetch(
        listId: String,
        waitMs: Long,
        load: suspend () -> CarSongList?,
    ): CarSongList? {
        val job =
            fetching.getOrPut(listId) {
                scope.async(Dispatchers.IO) {
                    try {
                        withTimeoutOrNull(FETCH_TIMEOUT_MS) { load() }?.also { fetched[listId] = it }
                    } catch (e: CancellationException) {
                        throw e
                    } catch (e: Exception) {
                        Logger.e(TAG, "loading $listId failed: ${e.message}")
                        null
                    } finally {
                        fetching.remove(listId)
                    }
                }
            }
        val result = withTimeoutOrNull(waitMs) { job.await() }
        if (result == null && job.isActive) {
            job.invokeOnCompletion { if (fetched.containsKey(listId)) onListLoaded(listId) }
        }
        return result
    }

    companion object {
        private const val TAG = "CarLibrary"
        const val GLOBAL_REGION = "ZZ"
        const val RECENTS_LIMIT = 50
        private const val ALL_SONGS_LIMIT = 1000
        private const val RECENT_FOLDERS_LIMIT = 20

        /** How long a browse or play request waits for a list that has to be fetched. */
        const val LIST_WAIT_MS = 2_000L
        private const val FETCH_TIMEOUT_MS = 15_000L
    }
}
