package app.vanshajpahwa.media3.alexa

import android.content.Context
import android.os.SystemClock
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.cache.Cache
import app.vanshajpahwa.domain.data.entities.SongEntity
import app.vanshajpahwa.domain.data.model.browse.album.Track
import app.vanshajpahwa.domain.data.model.searchResult.playlists.PlaylistsResult
import app.vanshajpahwa.domain.mediaservice.handler.MediaPlayerHandler
import app.vanshajpahwa.domain.mediaservice.handler.NetworkKind
import app.vanshajpahwa.domain.mediaservice.handler.OfflineMusic
import app.vanshajpahwa.domain.repository.AlbumRepository
import app.vanshajpahwa.domain.repository.ArtistRepository
import app.vanshajpahwa.domain.repository.LocalPlaylistRepository
import app.vanshajpahwa.domain.repository.PlaylistRepository
import app.vanshajpahwa.domain.repository.SearchRepository
import app.vanshajpahwa.domain.repository.SongRepository
import app.vanshajpahwa.domain.repository.StreamRepository
import app.vanshajpahwa.domain.utils.Resource
import app.vanshajpahwa.domain.utils.isRadioPlaylistId
import app.vanshajpahwa.domain.utils.toTrack
import app.vanshajpahwa.logger.Logger
import app.vanshajpahwa.media3.R
import app.vanshajpahwa.media3.utils.NetworkWatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.lastOrNull
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import okhttp3.OkHttpClient

/**
 * Finds what was asked for and its audio: first among the downloads, then among the songs kept in
 * full from playing them, and only then at YouTube Music.
 */
@UnstableApi
internal class SongFinder(
    private val context: Context,
    private val songs: SongRepository,
    private val search: SearchRepository,
    private val artists: ArtistRepository,
    private val albums: AlbumRepository,
    private val playlists: PlaylistRepository,
    private val ownPlaylists: LocalPlaylistRepository,
    private val streams: StreamRepository,
    private val offline: OfflineMusic,
    private val downloadCache: Cache,
    private val playerCache: Cache,
    private val network: NetworkWatcher,
    private val http: OkHttpClient,
    private val player: () -> MediaPlayerHandler,
) {
    suspend fun find(
        kind: String,
        query: String,
    ): EchoStart =
        when (kind) {
            "artist" -> byArtist(query)
            "album" -> album(query)
            "playlist" -> playlist(query)
            "queue" -> phoneQueue()
            else -> EchoStart(listOf(song(query)))
        }

    private suspend fun song(query: String): Track = (onPhone(query) ?: online(query)).track ?: throw SongFailure(FailureReason.NotFound)

    private suspend fun onPhone(query: String): SongMatch.Song? =
        withContext(Dispatchers.IO) {
            SongMatch.find(query, downloads().toSongs())?.also { Logger.d(TAG, "found among the downloads") }
                ?: SongMatch
                    .find(query, playedSongs().toSongs())
                    ?.also { Logger.d(TAG, "found among the played songs") }
        }

    private suspend fun downloads(): List<SongEntity> = songs.getDownloadedSongs().first().orEmpty()

    private suspend fun playedSongs(): List<SongEntity> =
        offline.ids.value.played
            .chunked(IDS_PER_QUERY)
            .flatMap { songs.getSongsByListVideoId(it).first() }

    private suspend fun online(query: String): SongMatch.Song =
        coroutineScope {
            stopWhileBlocked()
            val top = async { search.getTopSong(query) }
            val found =
                results(search.getSearchDataSong(query, morePages = 0))
                    .filter { YOUTUBE_ID.matches(it.videoId) }
                    .take(RESULTS_COMPARED)
                    .map { it.toTrack().toSong() }
            // Only an improvement, so it must not cost Alexa the answer.
            val best = withTimeoutOrNull(TOP_WAIT_MS) { top.await() }?.takeIf { YOUTUBE_ID.matches(it.videoId) }
            top.cancel()
            SongMatch.choose(query, found, best?.toTrack()?.toSong()) ?: throw SongFailure(FailureReason.NotFound)
        }

    private suspend fun byArtist(query: String): EchoStart {
        val saved = downloads().filter { song -> SongMatch.closest(query, song.artistName.orEmpty()) { it } != null }.map { it.toTrack() }
        return onlineOr(saved, query) {
            val found = results(search.getSearchDataArtist(query, morePages = 0)).take(RESULTS_COMPARED)
            val names = found.map { SongMatch.Song(it.browseId, it.artist, emptyList()) }
            val artist = firstOf(query, names) ?: throw SongFailure(FailureReason.NotFound)
            val page = page(artists.getArtistData(artist.id))
            val top =
                page.songs
                    ?.results
                    .orEmpty()
                    .map { it.toTrack() }
            // The page names five songs and points to the list with all of them.
            val all = page.songs?.browseId
            EchoStart(top, from = page.name, rest = all?.let { { page(playlists.getPlaylistData(it, viewCount)).first.tracks } })
        }
    }

    private suspend fun album(query: String): EchoStart {
        val saved = downloads().filter { it.albumName != null }.groupBy { it.albumName.orEmpty() }
        val savedAlbum = SongMatch.closest(query, saved.keys.toList()) { it }
        return onlineOr(saved[savedAlbum].orEmpty().map { it.toTrack() }, savedAlbum) {
            val found = results(search.getSearchDataAlbum(query, morePages = 0)).take(RESULTS_COMPARED)
            val names = found.map { album -> SongMatch.Song(album.browseId, album.title, album.artists.map { it.name }) }
            val album = firstOf(query, names) ?: throw SongFailure(FailureReason.NotFound)
            val page = page(albums.getAlbumData(album.id))
            // The songs of an album come without a picture of their own.
            EchoStart(page.tracks.map { it.copy(thumbnails = it.thumbnails ?: page.thumbnails) }, from = page.title)
        }
    }

    private suspend fun playlist(query: String): EchoStart {
        if (FAVOURITES.matches(query.trim())) {
            val liked = songs.getLikedSongs().first().map { it.toTrack() }
            if (liked.isNotEmpty()) return EchoStart(liked, from = context.getString(R.string.favorites))
        }
        SongMatch.closest(query, ownPlaylists.getAllLocalPlaylists().first()) { it.title }?.let { own ->
            val tracks = ownPlaylists.getFullPlaylistTracks(own.id).map { it.toTrack() }
            if (tracks.isNotEmpty()) return EchoStart(tracks, from = own.title)
        }
        val saved = playlists.getAllPlaylists(PLAYLISTS_COMPARED).first().filter { !it.id.isRadioPlaylistId() }
        val known = SongMatch.closest(query, saved) { it.title }
        val id = known?.id ?: onlinePlaylist(query)
        val page = page(playlists.getPlaylistData(id, viewCount)).first
        return EchoStart(page.tracks, from = page.title)
    }

    /** The lists YouTube Music makes itself come before those of other people. */
    private suspend fun onlinePlaylist(query: String): String =
        coroutineScope {
            val official = async { results(search.getSearchDataFeaturedPlaylist(query, morePages = 0)).toSongs() }
            val shared = results(search.getSearchDataPlaylist(query, morePages = 0)).toSongs()
            val made = official.await()
            val best =
                SongMatch.named(query.replace(LIST_WORDS, " "), made).minByOrNull { it.title.length }
                    ?: SongMatch.named(query, shared).firstOrNull()
                    ?: made.firstOrNull()
                    ?: shared.firstOrNull()
            best?.id ?: throw SongFailure(FailureReason.NotFound)
        }

    @JvmName("playlistsToSongs")
    private fun List<PlaylistsResult>.toSongs() =
        filter { it.resultType != "Podcast" && !it.browseId.isRadioPlaylistId() }
            .take(RESULTS_COMPARED)
            .map { SongMatch.Song(it.browseId, it.title, emptyList()) }

    // YouTube Music puts the best known one first, ahead of others with exactly the same name.
    private fun firstOf(
        query: String,
        results: List<SongMatch.Song>,
    ) = SongMatch.named(query, results).firstOrNull() ?: SongMatch.choose(query, results)

    /** What the phone plays, from the same second. The phone stops, so it is not heard twice. */
    private suspend fun phoneQueue(): EchoStart =
        withContext(Dispatchers.Main) {
            val handler = player()
            handler.awaitRestoredQueue()
            val tracks = handler.queueData.value?.data?.listTracks.orEmpty()
            val known = tracks.associateBy { it.videoId }
            // The player has them in the order they are played, also while shuffled.
            val order = handler.player.getCurrentMediaTimeLine().mapNotNull { known[it.mediaId.removePrefix(VIDEO_PREFIX)] }
            val now = handler.player.currentMediaItem?.mediaId?.removePrefix(VIDEO_PREFIX)
            val current = known[now] ?: handler.nowPlayingState.value.track ?: throw SongFailure(FailureReason.NotFound)
            val coming = order.dropWhile { it.videoId != current.videoId }.ifEmpty { listOf(current) }
            val place = handler.getProgress().coerceAtLeast(0)
            if (handler.player.isPlaying) handler.player.pause()
            EchoStart(coming, positionMs = place)
        }

    /** What YouTube Music plays after a song. */
    suspend fun similar(to: Track): List<Track> = page(songs.getRelatedData(to.videoId)).first

    private val viewCount: String get() = context.getString(R.string.view_count)

    private suspend fun onlineOr(
        saved: List<Track>,
        name: String?,
        ask: suspend () -> EchoStart,
    ): EchoStart =
        try {
            ask()
        } catch (e: SongFailure) {
            if (saved.isEmpty() || e.reason == FailureReason.BotCheck) throw e
            EchoStart(saved, from = name)
        }

    private suspend fun <T> results(answer: Flow<Resource<ArrayList<T>>>): List<T> = page(answer)

    private suspend fun <T> page(answer: Flow<Resource<T>>): T {
        stopWhileBlocked()
        val page = answer.lastOrNull()
        if (page?.message.orEmpty().contains(BOT_CHECK_PAGE)) throw blocked()
        return page?.data ?: throw networkFailure()
    }

    // Asking again and again only makes a bot check last longer.
    @Volatile
    private var blockedUntil = 0L

    private fun stopWhileBlocked() {
        if (SystemClock.elapsedRealtime() < blockedUntil) throw SongFailure(FailureReason.BotCheck)
    }

    private fun blocked(): SongFailure {
        blockedUntil = SystemClock.elapsedRealtime() + BLOCKED_MS
        return SongFailure(FailureReason.BotCheck)
    }

    private fun Track.toSong() = SongMatch.Song(videoId, title, artists.orEmpty().map { it.name }, album?.name, this)

    suspend fun audio(id: String): SongBytes {
        if (!YOUTUBE_ID.matches(id)) throw SongFailure(FailureReason.NotFound)
        for ((name, cache) in listOf("download" to downloadCache, "played song" to playerCache)) {
            StoredBytes.of(cache, id)?.let {
                Logger.d(TAG, "audio from the $name")
                return it
            }
        }
        stopWhileBlocked()
        Logger.d(TAG, "audio from YouTube")
        return try {
            YouTubeBytes.of(http) { streams.getAacStream(id) }
        } catch (e: SongFailure) {
            throw when (e.reason) {
                FailureReason.Failed -> networkFailure()
                FailureReason.BotCheck -> blocked()
                else -> e
            }
        }
    }

    private fun networkFailure() =
        SongFailure(if (network.kind.value == NetworkKind.None) FailureReason.Offline else FailureReason.Failed)

    private fun List<SongEntity>.toSongs() = map { it.toTrack().toSong() }

    companion object {
        const val RESULTS_COMPARED = 10
        const val PLAYLISTS_COMPARED = 200
        const val TOP_WAIT_MS = 800L
        const val IDS_PER_QUERY = 500
        const val BLOCKED_MS = 10 * 60_000L
        const val BOT_CHECK_PAGE = "<title>Sorry...</title>"
        const val VIDEO_PREFIX = "Video"
        val YOUTUBE_ID = Regex("[A-Za-z0-9_-]{11}")
        // "Party songs" and "Bollywood Party" are the same wish.
        val LIST_WORDS = Regex("""\b(?:songs?|music|playlist|tracks)\b""", RegexOption.IGNORE_CASE)
        val FAVOURITES = Regex("""(?:my )?(?:favou?rites?|liked)(?: songs?| music)?""", RegexOption.IGNORE_CASE)
    }
}
