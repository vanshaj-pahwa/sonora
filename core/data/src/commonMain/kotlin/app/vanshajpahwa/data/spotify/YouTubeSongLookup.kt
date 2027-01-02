package app.vanshajpahwa.data.spotify

import app.vanshajpahwa.domain.data.entities.DownloadState
import app.vanshajpahwa.domain.data.model.browse.album.Track
import app.vanshajpahwa.domain.manager.DataStoreManager
import app.vanshajpahwa.domain.mediaservice.handler.DownloadHandler
import app.vanshajpahwa.domain.repository.AlbumRepository
import app.vanshajpahwa.domain.repository.SearchRepository
import app.vanshajpahwa.domain.repository.SongRepository
import app.vanshajpahwa.domain.spotify.Recording
import app.vanshajpahwa.domain.spotify.SongLookup
import app.vanshajpahwa.domain.spotify.SourceList
import app.vanshajpahwa.domain.spotify.findIn
import app.vanshajpahwa.domain.utils.Resource
import app.vanshajpahwa.domain.utils.downloadMissing
import app.vanshajpahwa.domain.utils.downloadsSavedAlbums
import app.vanshajpahwa.domain.utils.toAlbumEntity
import app.vanshajpahwa.domain.utils.toSongEntity
import app.vanshajpahwa.domain.utils.toTrack
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlin.math.abs

internal class YouTubeSongLookup(
    private val search: SearchRepository,
    private val albums: AlbumRepository,
    private val songs: SongRepository,
    private val settings: DataStoreManager,
    private val downloads: () -> DownloadHandler,
) : SongLookup {
    override suspend fun songs(query: String): Result<List<Track>> =
        search.getSearchDataSong(query, morePages = 0, withLogin = false).answer().map { list -> list.map { it.toTrack() } }

    override suspend fun videos(query: String): Result<List<Track>> =
        search.getSearchDataVideo(query).answer().map { list -> list.map { it.toTrack() } }

    override suspend fun saveAlbum(album: SourceList): Result<String?> =
        runCatching {
            val wanted = Recording(album.title, listOfNotNull(album.by))
            val found =
                search
                    .getSearchDataAlbum(listOfNotNull(album.title, album.by).joinToString(" "), morePages = 0)
                    .answer()
                    .getOrThrow()
                    .toMutableList()
            // Reissues share a title, so the number of songs has to fit as well.
            repeat(EDITIONS_TO_TRY) {
                val at = wanted.findIn(found.map { Recording(it.title, it.artists.map { by -> by.name }) }) ?: return@runCatching null
                val id = found.removeAt(at).browseId
                if (save(id, album.songs.size)) return@runCatching id
            }
            null
        }

    private suspend fun save(
        id: String,
        songCount: Int,
    ): Boolean {
        val album = albums.getAlbumData(id).firstOrNull()?.data ?: return false
        if (abs(album.tracks.size - songCount) > SONGS_APART) return false
        if (albums.getAlbum(id).firstOrNull() == null) albums.insertAlbum(album.toAlbumEntity(id)).firstOrNull()
        songs.insertSongs(album.tracks.map { it.toSongEntity() })
        albums.updateAlbumLiked(id, 1)
        if (settings.downloadsSavedAlbums()) {
            albums.updateAlbumDownloadState(id, DownloadState.STATE_DOWNLOADING)
            downloads().downloadMissing(album.tracks.map { it.videoId }, songs)
        }
        return true
    }

    private suspend fun <T> Flow<Resource<ArrayList<T>>>.answer(): Result<List<T>> =
        when (val answer = firstOrNull()) {
            // A result page that cannot be read ends without an answer. Asking again would not help.
            null -> Result.success(emptyList())
            is Resource.Success -> Result.success(answer.data.orEmpty())
            is Resource.Error -> Result.failure(Exception(answer.message))
        }

    private companion object {
        const val EDITIONS_TO_TRY = 3
        const val SONGS_APART = 1
    }
}
