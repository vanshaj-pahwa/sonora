package app.vanshajpahwa.data.spotify

import app.vanshajpahwa.domain.spotify.LinkAnswer
import app.vanshajpahwa.domain.spotify.SourceList
import app.vanshajpahwa.domain.spotify.SourceSong
import app.vanshajpahwa.domain.spotify.SpotifyLibrary
import app.vanshajpahwa.domain.spotify.SpotifyLink
import app.vanshajpahwa.domain.spotify.SpotifyLink.Kind
import app.vanshajpahwa.domain.spotify.SpotifyPages
import app.vanshajpahwa.logger.Logger
import app.vanshajpahwa.spotify.Spotify
import app.vanshajpahwa.spotify.SpotifyRefused
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive

internal class SpotifyLibraryImpl(
    private val spotify: Spotify,
    private val access: SpotifyAccess,
) : SpotifyLibrary {
    override val login = access.login

    override val account = access.account

    override suspend fun read(
        link: SpotifyLink,
        likedSongs: String,
    ): LinkAnswer =
        withContext(Dispatchers.IO) {
            try {
                val target = if (link.kind == Kind.SHORT) follow(link.id) else link
                val list = target?.let { open(it, likedSongs) }
                if (list == null || list.songs.isEmpty()) LinkAnswer.NotFound else LinkAnswer.Found(list)
            } catch (e: CancellationException) {
                throw e
            } catch (_: SpotifyNeedsLogin) {
                LinkAnswer.NeedsLogin
            } catch (e: SpotifyRefused) {
                Logger.w(TAG, "Link was refused: ${e.status}, pause ${e.retryAfter}")
                when (e.status) {
                    400, 403, 404 -> LinkAnswer.NotFound
                    429 -> LinkAnswer.Busy
                    else -> LinkAnswer.NoAnswer
                }
            } catch (e: Exception) {
                Logger.w(TAG, "Link was not read: ${e::class.simpleName}")
                LinkAnswer.NoAnswer
            }
        }

    private suspend fun follow(address: String): SpotifyLink? {
        var next = address
        repeat(MAX_HOPS) {
            val target = spotify.getShortLinkTarget(next).getOrThrow()
            val link = SpotifyLink.find(target) ?: return null
            if (link.kind != Kind.SHORT) return link
            next = link.id
        }
        return null
    }

    private suspend fun open(
        link: SpotifyLink,
        likedSongs: String,
    ): SourceList? {
        val songs = mutableListOf<SourceSong>()
        var first: SpotifyPages.Page? = null
        var offset = 0
        while (true) {
            val page = page(link, offset) ?: return null
            if (first == null) first = page
            songs += page.songs
            offset += page.entries
            if (page.entries == 0 || offset >= page.total) break
            delay(BETWEEN_PAGES_MS)
        }
        return SourceList(
            id = link.id,
            title = if (link.kind == Kind.LIKED) likedSongs else first.title ?: return null,
            songs = songs,
            cover = first.cover,
            isAlbum = link.kind == Kind.ALBUM,
            by = first.by,
        )
    }

    private suspend fun page(
        link: SpotifyLink,
        offset: Int,
    ): SpotifyPages.Page? =
        access.withTokens { tokens ->
            when (link.kind) {
                Kind.LIKED -> SpotifyPages.likedSongs(spotify.ask(Question.LikedSongs, tokens, pageOf(null, offset, SMALL_PAGE)))
                Kind.ALBUM -> SpotifyPages.album(spotify.ask(Question.Album, tokens, pageOf("spotify:album:${link.id}", offset, LARGE_PAGE)))
                else -> {
                    val wanted =
                        JsonObject(
                            pageOf("spotify:playlist:${link.id}", offset, LARGE_PAGE) +
                                mapOf(
                                    "enableWatchFeedEntrypoint" to JsonPrimitive(false),
                                    "includeEpisodeContentRatingsV2" to JsonPrimitive(false),
                                ),
                        )
                    SpotifyPages.playlist(spotify.ask(Question.Playlist, tokens, wanted))
                }
            }
        }

    private companion object {
        const val TAG = "SpotifyLibrary"
        const val MAX_HOPS = 3
        const val SMALL_PAGE = 50
        const val LARGE_PAGE = 100
        const val BETWEEN_PAGES_MS = 200L
    }
}
