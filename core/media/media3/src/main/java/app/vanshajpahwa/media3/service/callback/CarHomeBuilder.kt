package app.vanshajpahwa.media3.service.callback

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.os.SystemClock
import androidx.core.net.toUri
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.util.UnstableApi
import app.vanshajpahwa.common.CHART_SUPPORTED_COUNTRY
import app.vanshajpahwa.domain.data.entities.AlbumEntity
import app.vanshajpahwa.domain.data.entities.PlaylistEntity
import app.vanshajpahwa.domain.data.entities.SongEntity
import app.vanshajpahwa.domain.data.model.browse.album.Track
import app.vanshajpahwa.domain.data.model.home.HomeItem
import app.vanshajpahwa.domain.manager.DataStoreManager
import app.vanshajpahwa.domain.repository.HomeRepository
import app.vanshajpahwa.domain.repository.PlaylistRepository
import app.vanshajpahwa.domain.repository.SongRepository
import app.vanshajpahwa.logger.Logger
import app.vanshajpahwa.media3.R
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.lastOrNull
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Builds the Home list of the car.
 *
 * Everything returned comes from the database and the saved copy of the online sections, so the
 * list is ready at once with or without a connection. The online sections are fetched afterwards,
 * off the request, and [onChanged] reports when the list would come out differently.
 */
@UnstableApi
internal class CarHomeBuilder(
    private val context: Context,
    private val scope: CoroutineScope,
    private val items: CarMediaItems,
    private val library: CarLibrary,
    private val playback: CarPlayback,
    private val store: CarHomeStore,
    private val dataStoreManager: DataStoreManager,
    private val songRepository: SongRepository,
    private val homeRepository: HomeRepository,
    private val playlistRepository: PlaylistRepository,
) {
    var onChanged: () -> Unit = {}

    private val connectivity = context.getSystemService(ConnectivityManager::class.java)
    private val refreshing = AtomicBoolean(false)

    @Volatile
    private var lastAttemptAt = 0L

    @Volatile
    private var lastAttemptFailed = false

    @Volatile
    private var wasOnline = true
    private val watchingConnection = AtomicBoolean(false)

    /** Starts on the first Home request, so a phone that never meets a car registers nothing. */
    private fun watchConnection() {
        if (!watchingConnection.compareAndSet(false, true)) return
        wasOnline = isOnline()
        runCatching {
            connectivity?.registerDefaultNetworkCallback(
                object : ConnectivityManager.NetworkCallback() {
                    override fun onCapabilitiesChanged(
                        network: Network,
                        networkCapabilities: NetworkCapabilities,
                    ) = connectionChanged()

                    override fun onLost(network: Network) = connectionChanged()
                },
            )
        }.onFailure { Logger.e(TAG, "watching the connection failed: ${it.message}") }
    }

    suspend fun children(): List<MediaItem> {
        watchConnection()
        val offline = !isOnline() || lastAttemptFailed
        refreshIfDue()
        val online = store.read()
        val head = if (offline) downloadedFirst() else startPlaying()
        return head + jumpBackIn() + suggestions(online) + chart(online) + playlists(online)
    }

    /** Four tiles. One with nothing to play gives its place to All songs, then to Recently played. */
    private suspend fun startPlaying(): List<MediaItem> {
        val group = context.getString(R.string.car_start_playing)
        val shuffle = context.getString(R.string.shuffle)
        val tiles = listOfNotNull(
            playback.resumeTarget()?.let { resumeTile(it, group) },
            shuffleTile(CarMediaIds.FAVORITE, library.liked(), R.string.favorites, shuffle, R.drawable.ic_car_tile_favourites, group),
            shuffleTile(
                CarMediaIds.MOST_PLAYED,
                library.mostPlayed(),
                R.string.most_played,
                shuffle,
                R.drawable.ic_car_tile_most_played,
                group,
            ),
            downloadedTile(library.downloaded(), group),
        )
        if (tiles.size >= START_TILES) return tiles
        val spare =
            listOfNotNull(
                shuffleTile(CarMediaIds.SONG, library.allSongs(), R.string.car_all_songs, shuffle, R.drawable.ic_car_tile_all_songs, group),
                shuffleTile(
                    CarMediaIds.RECENTLY_PLAYED,
                    library.recents(),
                    R.string.car_recently_played,
                    shuffle,
                    R.drawable.ic_car_tile_recent,
                    group,
                ),
            )
        return tiles + spare.take(START_TILES - tiles.size)
    }

    /**
     * The head of Home without a connection: what plays with no signal, under one "Downloaded"
     * title. Favourites and Most played are left out because their songs may need the network.
     */
    private suspend fun downloadedFirst(): List<MediaItem> {
        val group = context.getString(R.string.downloaded)
        val downloaded = library.downloaded()
        val resume = playback.resumeTarget()?.takeIf { playback.playsOffline(it.videoId) }
        return listOfNotNull(
            downloadedTile(downloaded, group),
            resume?.let { resumeTile(it, group) },
        ) + downloaded.take(OFFLINE_SONGS).map { items.song(CarMediaIds.DOWNLOADED, it, group) }
    }

    private fun resumeTile(
        target: CarResumeTarget,
        group: String,
    ) = items.action(
        id = CarMediaIds.RESUME,
        title = context.getString(R.string.car_resume),
        subtitle = target.title.takeIf { it.isNotBlank() },
        icon = R.drawable.ic_car_tile_resume,
        group = group,
        grid = true,
    )

    private fun downloadedTile(
        downloaded: List<SongEntity>,
        group: String,
    ) = shuffleTile(
        CarMediaIds.DOWNLOADED,
        downloaded,
        R.string.downloaded,
        context.getString(R.string.car_offline),
        R.drawable.ic_car_tile_downloaded,
        group,
    )

    private fun shuffleTile(
        listId: String,
        songs: List<SongEntity>,
        titleRes: Int,
        subtitle: String,
        icon: Int,
        group: String,
    ): MediaItem? =
        if (songs.isEmpty()) {
            null
        } else {
            items.action(
                id = CarMediaIds.action(CarMediaIds.ACTION_SHUFFLE, listId),
                title = context.getString(titleRes),
                subtitle = subtitle,
                icon = icon,
                group = group,
                grid = true,
            )
        }

    /**
     * The newest songs, albums and YouTube playlists, one tile each.
     *
     * A song counts as last used when it last played. An album or a playlist only records when it
     * was last opened in the app, so a song whose album is known is shown as that album, at the
     * song's place in the order: the album then sits where its last play was, and never beside one
     * of its own songs.
     */
    private suspend fun jumpBackIn(): List<MediaItem> {
        val group = context.getString(R.string.car_jump_back_in)
        val albums = library.recentAlbums().associateBy { it.browseId }
        val recent =
            library.recents().map { it.inLibrary.toString() to songOrAlbumTile(it, albums, group) } +
                albums.values.map { it.inLibrary.toString() to albumTile(it, group) } +
                library.recentPlaylists().map { it.inLibrary.toString() to playlistTile(it, group) }
        return recent
            .sortedByDescending { it.first }
            .map { it.second }
            .distinctBy { it.mediaId }
            .take(JUMP_BACK_IN_TILES)
    }

    private fun songOrAlbumTile(
        song: SongEntity,
        albums: Map<String, AlbumEntity>,
        group: String,
    ): MediaItem =
        song.albumId
            ?.let { albums[it] }
            ?.let { albumTile(it, group) }
            ?: items.song(CarMediaIds.RECENTLY_PLAYED, song, group, grid = true)

    private fun albumTile(
        album: AlbumEntity,
        group: String,
    ) = items.folder(
        id = CarMediaIds.child(CarMediaIds.ALBUM, album.browseId),
        title = album.title,
        subtitle = album.artistName?.joinToString(", "),
        art = album.thumbnails?.toUri(),
        mediaType = MediaMetadata.MEDIA_TYPE_ALBUM,
        group = group,
    )

    private fun playlistTile(
        playlist: PlaylistEntity,
        group: String,
    ) = items.folder(
        id = CarMediaIds.child(CarMediaIds.ONLINE_PLAYLIST, playlist.id),
        title = playlist.title,
        subtitle = playlist.author,
        art = playlist.thumbnails.takeIf { it.isNotBlank() }?.toUri(),
        mediaType = MediaMetadata.MEDIA_TYPE_PLAYLIST,
        group = group,
    )

    private fun suggestions(online: CarHomeOnline): List<MediaItem> =
        online.suggestions.flatMap { suggestion ->
            val group = context.getString(R.string.car_more_like, suggestion.seedTitle)
            val listId = CarMediaIds.child(CarMediaIds.SUGGESTION, suggestion.seedId)
            suggestion.tracks.take(SUGGESTION_ROWS).map { items.song(listId, it, group) }
        }

    private fun chart(online: CarHomeOnline): List<MediaItem> {
        val group = library.chartTitle(online.chartRegion)
        return online.chartTracks.take(CHART_ROWS).map { items.song(CarMediaIds.CHART, it, group) }
    }

    private fun playlists(online: CarHomeOnline): List<MediaItem> =
        online.playlists.map {
            items.folder(
                id = CarMediaIds.child(CarMediaIds.ONLINE_PLAYLIST, it.id),
                title = it.title,
                subtitle = it.subtitle,
                art = it.art?.toUri(),
                mediaType = MediaMetadata.MEDIA_TYPE_PLAYLIST,
                group = it.shelf.ifBlank { context.getString(R.string.playlists) },
            )
        }

    private fun isOnline(): Boolean {
        val manager = connectivity ?: return true
        val capabilities = manager.getNetworkCapabilities(manager.activeNetwork) ?: return false
        return capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
            capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
    }

    private fun connectionChanged() {
        val online = isOnline()
        if (online == wasOnline) return
        wasOnline = online
        if (online) {
            // A connection that has just come back is worth one fetch straight away.
            lastAttemptAt = 0L
            lastAttemptFailed = false
        }
        onChanged()
    }

    private fun refreshIfDue() {
        val now = SystemClock.elapsedRealtime()
        val wait = if (lastAttemptFailed || store.read().isEmpty) RETRY_AFTER_MS else REFRESH_AFTER_MS
        if (lastAttemptAt != 0L && now - lastAttemptAt < wait) return
        if (!isOnline() || !refreshing.compareAndSet(false, true)) return
        lastAttemptAt = now
        scope.launch(Dispatchers.IO) {
            try {
                refresh()
            } finally {
                refreshing.set(false)
            }
        }
    }

    private suspend fun refresh() {
        val before = store.read()
        val suggestions = attempt { fetchSuggestions() }
        val chart = attempt { fetchChart() }
        val playlists = attempt { fetchPlaylists() }
        val failed = suggestions == null && chart == null && playlists == null
        val after =
            before.copy(
                suggestions = suggestions ?: before.suggestions,
                chartRegion = chart?.first ?: before.chartRegion,
                chartTracks = chart?.second ?: before.chartTracks,
                playlists = playlists ?: before.playlists,
            )
        val layoutChanged = failed != lastAttemptFailed
        lastAttemptFailed = failed
        if (after != before) store.write(after)
        if (after != before || layoutChanged) onChanged()
    }

    /** Null when the fetch failed or ran out of time, which keeps the saved copy of that part. */
    private suspend fun <T> attempt(fetch: suspend () -> T?): T? =
        try {
            withTimeoutOrNull(FETCH_TIMEOUT_MS) { fetch() }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Logger.e(TAG, "refreshing Home failed: ${e.message}")
            null
        }

    /** Songs related to the ones played most, the same source the app's own Home draws on. */
    private suspend fun fetchSuggestions(): List<CarSuggestion>? {
        val seeds =
            (library.mostPlayed().take(SUGGESTION_SEEDS) + library.liked().take(SUGGESTION_SEEDS))
                .distinctBy { it.videoId }
                .take(SUGGESTION_SEEDS)
        if (seeds.isEmpty()) return emptyList()
        return seeds
            .mapNotNull { seed ->
                val tracks: List<Track>? =
                    songRepository
                        .getRelatedData(seed.videoId)
                        .lastOrNull()
                        ?.data
                        ?.first
                tracks?.takeIf { it.isNotEmpty() }?.let {
                    CarSuggestion(seed.videoId, seed.title, it.take(SUGGESTION_TRACKS))
                }
            }.ifEmpty { null }
    }

    /** The first playlist of the chart for the listener's region, or of the global chart. */
    private suspend fun fetchChart(): Pair<String, List<Track>>? {
        val location = dataStoreManager.location.first()
        val region = if (location in CHART_SUPPORTED_COUNTRY.items) location else CarLibrary.GLOBAL_REGION
        val chart = homeRepository.getChartData(region).lastOrNull()?.data ?: return null
        val playlistId =
            chart.listChartItem
                .firstOrNull { it.playlists.isNotEmpty() }
                ?.playlists
                ?.firstOrNull()
                ?.id ?: return null
        val tracks =
            playlistRepository
                .getPlaylistData(playlistId, context.getString(R.string.view_count))
                .lastOrNull()
                ?.data
                ?.first
                ?.tracks
        return tracks?.takeIf { it.isNotEmpty() }?.let { region to it.take(CHART_TRACKS) }
    }

    /** Playlist tiles from the YouTube home feed, reading further pages only until there are enough. */
    private suspend fun fetchPlaylists(): List<CarHomePlaylist>? {
        val viewString = context.getString(R.string.view_count)
        val songString = context.getString(R.string.song)
        val feed =
            homeRepository
                .getHomeData(viewString = viewString, songString = songString)
                .lastOrNull()
                ?.data ?: return null
        val shelves = feed.second.toMutableList()
        var next = feed.first
        var pages = 0
        while (next != null && pages < HOME_FEED_PAGES && tiles(shelves).size < HOME_PLAYLIST_TILES) {
            pages++
            val page = homeRepository.getHomeDataContinue(next, viewString, songString).lastOrNull()?.data
            shelves.addAll(page?.second.orEmpty())
            next = page?.first
        }
        return tiles(shelves).take(HOME_PLAYLIST_TILES)
    }

    private fun tiles(shelves: List<HomeItem>): List<CarHomePlaylist> =
        shelves
            .flatMap { shelf ->
                shelf.contents.filterNotNull().mapNotNull { content ->
                    val id = content.playlistId ?: return@mapNotNull null
                    val art = content.thumbnails.lastOrNull()?.url ?: return@mapNotNull null
                    CarHomePlaylist(id, content.title, content.description, art, shelf.title)
                }
            }.distinctBy { it.id }

    private companion object {
        const val TAG = "CarHomeBuilder"
        const val START_TILES = 4
        const val JUMP_BACK_IN_TILES = 8
        const val OFFLINE_SONGS = 20
        const val SUGGESTION_SEEDS = 2
        const val SUGGESTION_TRACKS = 20
        const val SUGGESTION_ROWS = 5
        const val CHART_TRACKS = 30
        const val CHART_ROWS = 10
        const val HOME_PLAYLIST_TILES = 12
        const val HOME_FEED_PAGES = 3
        const val FETCH_TIMEOUT_MS = 12_000L
        const val REFRESH_AFTER_MS = 10 * 60_000L
        const val RETRY_AFTER_MS = 60_000L
    }
}
