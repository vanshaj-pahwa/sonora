package app.vanshajpahwa.media3.service.callback

import android.content.Context
import androidx.media3.common.util.UnstableApi
import app.vanshajpahwa.domain.data.entities.DownloadState
import app.vanshajpahwa.domain.data.entities.SongEntity
import app.vanshajpahwa.domain.data.model.browse.album.Track
import app.vanshajpahwa.domain.repository.AlbumRepository
import app.vanshajpahwa.domain.repository.ArtistRepository
import app.vanshajpahwa.domain.repository.PlaylistRepository
import app.vanshajpahwa.domain.repository.SearchRepository
import app.vanshajpahwa.domain.repository.SongRepository
import app.vanshajpahwa.domain.utils.isRadioPlaylistId
import app.vanshajpahwa.domain.utils.toListTrack
import app.vanshajpahwa.domain.utils.toTrack
import app.vanshajpahwa.logger.Logger
import app.vanshajpahwa.media3.R
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.lastOrNull
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull

/**
 * Turns a spoken request into playback.
 *
 * A request always ends in something playing while the library or the network has anything at
 * all: the best search result, else the closest saved song, else the last thing played, else a
 * shuffle of what the listener keeps.
 */
@UnstableApi
internal class CarVoiceResolver(
    private val context: Context,
    private val playback: CarPlayback,
    private val library: CarLibrary,
    private val searchRepository: SearchRepository,
    private val songRepository: SongRepository,
    private val artistRepository: ArtistRepository,
    private val albumRepository: AlbumRepository,
    private val playlistRepository: PlaylistRepository,
) {
    suspend fun play(spoken: String?): Boolean {
        val query = clean(spoken.orEmpty())
        Logger.d(TAG, "voice request, ${query.length} characters")
        return when {
            query.isBlank() -> {
                playSomething()
            }

            FAVOURITES.matches(query) -> {
                playback.playWhole(CarMediaIds.FAVORITE, shuffle = true) || playSomething()
            }

            else -> {
                attempt { playFromSearch(query) } || attempt { playFromSaved(query) } || playSomething()
            }
        }
    }

    private suspend fun playSomething(): Boolean = playback.resume() || playback.shuffleSomething()

    /** A step that throws counts as one that found nothing, so the next step still runs. */
    private suspend fun attempt(step: suspend () -> Boolean): Boolean =
        try {
            step()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Logger.e(TAG, "voice step failed: ${e.message}")
            false
        }

    /**
     * Searches every type at once and plays the result the request most likely meant.
     *
     * The search ranks within a type and never across types, so the head of each list is scored
     * against the request: how much of it the title and credits account for, how much of the
     * title it names, a little for the search's own order, and a little against the types that
     * are named after something else. "karan aujla" lands on the artist, whose name is the whole
     * request, and "you karan aujla" on the song.
     */
    private suspend fun playFromSearch(query: String): Boolean =
        coroutineScope {
            val songSearch = async(Dispatchers.IO) { online { searchRepository.getSearchDataSong(query).lastOrNull()?.data } }
            val artistSearch = async(Dispatchers.IO) { online { searchRepository.getSearchDataArtist(query).lastOrNull()?.data } }
            val albumSearch = async(Dispatchers.IO) { online { searchRepository.getSearchDataAlbum(query).lastOrNull()?.data } }
            val playlistSearch = async(Dispatchers.IO) { online { searchRepository.getSearchDataPlaylist(query).lastOrNull()?.data } }
            val songs = songSearch.await()?.toListTrack().orEmpty()
            val artists = artistSearch.await().orEmpty()
            val albums = albumSearch.await().orEmpty()
            val playlists =
                playlistSearch.await().orEmpty().filter { it.resultType != "Podcast" && !it.browseId.isRadioPlaylistId() }
            if (songs.isNotEmpty()) library.searchResults = songs

            val candidates =
                songs.take(SONG_CANDIDATES).mapIndexed { rank, song ->
                    Candidate(song.title, song.artists.orEmpty().map { it.name }, rank, 0.0) {
                        playback.playTracks(CarSongList(songs, query), shuffle = false, startIndex = rank)
                    }
                } +
                    artists.take(OTHER_CANDIDATES).mapIndexed { rank, artist ->
                        Candidate(artist.artist, emptyList(), rank, 0.0) {
                            playList(artist.artist, null) {
                                artistRepository
                                    .getArtistData(artist.browseId)
                                    .lastOrNull()
                                    ?.data
                                    ?.songs
                                    ?.results
                                    ?.map { it.toTrack() }
                            }
                        }
                    } +
                    albums.take(OTHER_CANDIDATES).mapIndexed { rank, album ->
                        Candidate(album.title, album.artists.map { it.name }, rank, ALBUM_BIAS) {
                            playList(album.title, album.browseId) {
                                albumRepository.getAlbumData(album.browseId).lastOrNull()?.data?.tracks
                            }
                        }
                    } +
                    playlists.take(OTHER_CANDIDATES).mapIndexed { rank, playlist ->
                        Candidate(playlist.title, emptyList(), rank, PLAYLIST_BIAS) {
                            playList(playlist.title, playlist.browseId) {
                                playlistRepository
                                    .getPlaylistData(playlist.browseId, context.getString(R.string.view_count))
                                    .lastOrNull()
                                    ?.data
                                    ?.first
                                    ?.tracks
                            }
                        }
                    }
            val queryTokens = tokens(query).toSet()
            val best =
                if (queryTokens.isEmpty()) {
                    candidates.firstOrNull()
                } else {
                    candidates.maxByOrNull { it.score(queryTokens) }
                }
            when {
                best == null -> false
                best.play() -> true
                // The artist, album or playlist could not be opened: the song results still can.
                else -> songs.isNotEmpty() && playback.playTracks(CarSongList(songs, query), shuffle = false)
            }
        }

    private suspend fun playList(
        name: String,
        playlistId: String?,
        load: suspend () -> List<Track>?,
    ): Boolean {
        val tracks = online(load).orEmpty()
        return tracks.isNotEmpty() && playback.playTracks(CarSongList(tracks, name, playlistId), shuffle = false)
    }

    /**
     * The saved songs closest to the request, best first, for when the search found nothing or
     * could not run. A downloaded song is preferred between equals because it will play with no
     * connection.
     */
    private suspend fun playFromSaved(query: String): Boolean {
        val queryTokens = tokens(query)
        if (queryTokens.isEmpty()) return false
        val pool =
            (
                songRepository.searchLocalSongs(query, SAVED_MATCHES).first() +
                    library.liked() +
                    library.downloaded() +
                    library.allSongs()
            ).distinctBy { it.videoId }
        val matches =
            withContext(Dispatchers.Default) {
                pool
                    .map { it to closeness(queryTokens, it) }
                    .filter { it.second > 0.0 }
                    .sortedByDescending { it.second }
                    .take(SAVED_MATCHES)
                    .map { it.first.toTrack() }
            }
        return matches.isNotEmpty() && playback.playTracks(CarSongList(matches, query), shuffle = false)
    }

    private fun closeness(
        query: List<String>,
        song: SongEntity,
    ): Double {
        val name = tokens(song.title) + song.artistName.orEmpty().flatMap(::tokens)
        if (name.isEmpty()) return 0.0
        val heard = query.count { word -> name.any { alike(word, it) } }
        if (heard == 0) return 0.0
        val named = name.count { word -> query.any { alike(it, word) } }
        val downloaded = if (song.downloadState == DownloadState.STATE_DOWNLOADED) DOWNLOADED_BONUS else 0.0
        return heard.toDouble() / query.size + 0.5 * named / name.size + downloaded
    }

    /** The same word, the start of it, or a slip of a letter or two in a word long enough to tell. */
    private fun alike(
        a: String,
        b: String,
    ): Boolean {
        if (a == b) return true
        val shorter = minOf(a.length, b.length)
        if (shorter >= 3 && (a.startsWith(b) || b.startsWith(a))) return true
        if (shorter < 4) return false
        return editDistance(a, b) <= if (shorter >= 7) 2 else 1
    }

    private fun editDistance(
        a: String,
        b: String,
    ): Int {
        var previous = IntArray(b.length + 1) { it }
        for (i in 1..a.length) {
            val current = IntArray(b.length + 1)
            current[0] = i
            for (j in 1..b.length) {
                val swap = previous[j - 1] + if (a[i - 1] == b[j - 1]) 0 else 1
                current[j] = minOf(swap, previous[j] + 1, current[j - 1] + 1)
            }
            previous = current
        }
        return previous[b.length]
    }

    private suspend fun <T> online(load: suspend () -> T?): T? =
        try {
            withTimeoutOrNull(SEARCH_WAIT_MS) { load() }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Logger.e(TAG, "voice lookup failed: ${e.message}")
            null
        }

    private fun clean(spoken: String): String =
        spoken
            .lowercase()
            .trim()
            .removePrefix("play ")
            .removeSuffix(" on sonora")
            .removeSuffix(" in sonora")
            .replace(SPACES, " ")
            .trim()

    private fun tokens(text: String): List<String> =
        text
            .lowercase()
            .replace(BRACKETED, " ")
            .split(SEPARATORS)
            .filter { it.isNotBlank() && it !in FILLER }

    private class Candidate(
        val name: String,
        val credits: List<String>,
        val rank: Int,
        val typeBias: Double,
        val play: suspend () -> Boolean,
    )

    private fun Candidate.score(query: Set<String>): Double {
        val nameTokens = tokens(name)
        if (nameTokens.isEmpty()) return Double.NEGATIVE_INFINITY
        val creditTokens = credits.flatMap(::tokens).toSet()
        val coverage = query.count { it in nameTokens || it in creditTokens }.toDouble() / query.size
        val precision = nameTokens.count { it in query }.toDouble() / nameTokens.size
        return coverage + 0.5 * precision - RANK_COST * rank + typeBias
    }

    private companion object {
        const val TAG = "CarVoice"
        const val SEARCH_WAIT_MS = 4_000L
        const val SONG_CANDIDATES = 5
        const val OTHER_CANDIDATES = 2
        const val SAVED_MATCHES = 20
        const val RANK_COST = 0.05
        const val ALBUM_BIAS = -0.05
        const val PLAYLIST_BIAS = -0.15
        const val DOWNLOADED_BONUS = 0.1

        /** "my favourites", "favorites", "liked songs", "my likes" and the like, with nothing else. */
        val FAVOURITES =
            Regex("""^(?:my |the )?(?:favou?rites?(?: songs?| music| tracks?)?|liked(?: songs?| music| tracks?)|likes)$""")
        val SPACES = Regex("""\s+""")

        // Asides in brackets and joining words say nothing about which result was meant.
        val BRACKETED = Regex("""\(.*?\)|\[.*?]""")
        val SEPARATORS = Regex("""[^\p{L}\p{N}]+""")
        val FILLER = setOf("by", "the", "a", "ft", "feat", "official", "video", "audio", "lyrics", "song")
    }
}
