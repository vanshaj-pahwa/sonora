package app.vanshajpahwa.sonora.viewModel

import androidx.lifecycle.viewModelScope
import app.vanshajpahwa.common.Config
import app.vanshajpahwa.domain.data.entities.SongEntity
import app.vanshajpahwa.domain.mediaservice.handler.OfflineIds
import app.vanshajpahwa.domain.mediaservice.handler.OfflineMusic
import app.vanshajpahwa.domain.mediaservice.handler.PlaylistType
import app.vanshajpahwa.domain.mediaservice.handler.QueueData
import app.vanshajpahwa.domain.repository.AlbumRepository
import app.vanshajpahwa.domain.repository.LocalPlaylistRepository
import app.vanshajpahwa.domain.repository.PlaylistRepository
import app.vanshajpahwa.domain.repository.SongRepository
import app.vanshajpahwa.domain.utils.toArrayListTrack
import app.vanshajpahwa.domain.utils.toTrack
import app.vanshajpahwa.sonora.resources.Res
import app.vanshajpahwa.sonora.resources.downloaded
import app.vanshajpahwa.sonora.resources.flight_played_songs
import app.vanshajpahwa.sonora.viewModel.base.BaseViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.stateIn

enum class OfflineListKind { Liked, MostPlayed, Own, Playlist, Album }

/** A list with songs that play without a connection. [songs] counts only those. */
data class OfflineList(
    val kind: OfflineListKind,
    val id: String,
    val title: String,
    val covers: List<String>,
    val songs: Int,
)

data class OfflineHome(
    val lists: List<OfflineList>,
    /** Songs kept from playing them, the last one played first. */
    val played: List<SongEntity>,
    val downloaded: List<SongEntity>,
    val ids: OfflineIds,
) {
    val isEmpty: Boolean get() = played.isEmpty() && downloaded.isEmpty()
}

/** What Home shows while there is no connection. Read from the phone only. */
@OptIn(ExperimentalCoroutinesApi::class)
class OfflineHomeViewModel(
    private val songRepository: SongRepository,
    private val localPlaylistRepository: LocalPlaylistRepository,
    private val playlistRepository: PlaylistRepository,
    private val albumRepository: AlbumRepository,
    offline: OfflineMusic,
) : BaseViewModel() {
    /** Null until the phone has been searched. */
    val home: StateFlow<OfflineHome?> =
        combine(
            offline.ids.filter { it.ready },
            songRepository.getRecentSongsAsFlow(MAX_PLAYED).distinctUntilChanged { old, new ->
                old.map { it.videoId } == new.map { it.videoId }
            },
            ::Pair,
        ).mapLatest { (ids, recent) -> read(ids, recent) }
            .flowOn(Dispatchers.IO)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    private suspend fun read(
        ids: OfflineIds,
        recent: List<SongEntity>,
    ): OfflineHome {
        fun list(
            kind: OfflineListKind,
            id: String,
            title: String,
            songs: List<SongEntity>,
        ): OfflineList? {
            val playable = songs.filter { "://" !in it.videoId && ids.canPlay(it.videoId) }.distinctBy { it.videoId }
            if (playable.isEmpty()) return null
            return OfflineList(kind, id, title, playable.mapNotNull { it.thumbnails }.distinct().take(4), playable.size)
        }

        val liked = songRepository.getLikedSongs().firstOrNull().orEmpty()
        val mostPlayed = songRepository.getMostPlayedSongs().firstOrNull().orEmpty()
        val own =
            localPlaylistRepository.getAllLocalPlaylists().firstOrNull().orEmpty().mapNotNull {
                list(OfflineListKind.Own, it.id.toString(), it.title, localPlaylistRepository.getFullPlaylistTracks(it.id))
            }
        val saved =
            playlistRepository.getLikedPlaylists().firstOrNull().orEmpty().mapNotNull {
                list(OfflineListKind.Playlist, it.id, it.title, stored(it.tracks))
            }
        val albums =
            albumRepository.getLikedAlbums().firstOrNull().orEmpty().mapNotNull {
                list(OfflineListKind.Album, it.browseId, it.title, stored(it.tracks))
            }
        return OfflineHome(
            lists =
                listOfNotNull(
                    list(OfflineListKind.Liked, "", "", liked),
                    list(OfflineListKind.MostPlayed, "", "", mostPlayed),
                ) + (own + saved + albums).sortedByDescending { it.songs },
            played = recent.filter { it.videoId in ids.played },
            downloaded = songRepository.getDownloadedSongs().firstOrNull().orEmpty().sortedByDescending { it.downloadedAt },
            ids = ids,
        )
    }

    private suspend fun stored(ids: List<String>?): List<SongEntity> =
        ids.orEmpty().chunked(QUERY_IDS).flatMap { songRepository.getSongsByListVideoId(it).firstOrNull().orEmpty() }

    /** Plays the downloads, or the songs kept from playing when nothing was downloaded. */
    fun playSaved() {
        val current = home.value ?: return
        if (current.downloaded.isNotEmpty()) {
            play(current.downloaded, current.downloaded.first(), getString(Res.string.downloaded))
        } else {
            current.played.firstOrNull()?.let(::playPlayed)
        }
    }

    fun playPlayed(song: SongEntity) = play(home.value?.played.orEmpty(), song, getString(Res.string.flight_played_songs))

    fun play(
        songs: List<SongEntity>,
        first: SongEntity,
        name: String,
    ) {
        setQueueData(
            QueueData.Data(
                listTracks = songs.toArrayListTrack(),
                firstPlayedTrack = first.toTrack(),
                playlistId = null,
                playlistName = name,
                playlistType = PlaylistType.RADIO,
                continuation = null,
            ),
        )
        loadMediaItem(first.toTrack(), Config.PLAYLIST_CLICK, songs.indexOfFirst { it.videoId == first.videoId }.coerceAtLeast(0))
    }

    private companion object {
        const val MAX_PLAYED = 5_000
        const val QUERY_IDS = 500
    }
}
