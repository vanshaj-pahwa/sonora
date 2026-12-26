package app.vanshajpahwa.sonora.viewModel

import androidx.lifecycle.viewModelScope
import app.vanshajpahwa.common.Config
import app.vanshajpahwa.common.QUALITY
import app.vanshajpahwa.domain.data.entities.AlbumEntity
import app.vanshajpahwa.domain.data.entities.NewFormatEntity
import app.vanshajpahwa.domain.data.entities.PlaylistEntity
import app.vanshajpahwa.domain.data.entities.SongEntity
import app.vanshajpahwa.domain.data.model.browse.album.Track
import app.vanshajpahwa.domain.manager.DataStoreManager
import app.vanshajpahwa.domain.mediaservice.handler.FlightHandler
import app.vanshajpahwa.domain.mediaservice.handler.FlightList
import app.vanshajpahwa.domain.mediaservice.handler.FlightSong
import app.vanshajpahwa.domain.mediaservice.handler.FlightStatus
import app.vanshajpahwa.domain.mediaservice.handler.NetworkKind
import app.vanshajpahwa.domain.mediaservice.handler.OfflineIds
import app.vanshajpahwa.domain.mediaservice.handler.OfflineMusic
import app.vanshajpahwa.domain.mediaservice.handler.PlaylistType
import app.vanshajpahwa.domain.mediaservice.handler.QueueData
import app.vanshajpahwa.domain.repository.AlbumRepository
import app.vanshajpahwa.domain.repository.LocalPlaylistRepository
import app.vanshajpahwa.domain.repository.PlaylistRepository
import app.vanshajpahwa.domain.repository.SongRepository
import app.vanshajpahwa.domain.repository.StreamRepository
import app.vanshajpahwa.domain.utils.connectArtists
import app.vanshajpahwa.domain.utils.toArrayListTrack
import app.vanshajpahwa.domain.utils.toSongEntity
import app.vanshajpahwa.domain.utils.toTrack
import app.vanshajpahwa.sonora.resources.Res
import app.vanshajpahwa.sonora.resources.flight_liked_songs
import app.vanshajpahwa.sonora.resources.flight_title
import app.vanshajpahwa.sonora.resources.most_played
import app.vanshajpahwa.sonora.viewModel.base.BaseViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.conflate
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.lastOrNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull

enum class FlightRowKind { Liked, MostPlayed, Played, Playlist }

enum class FlightRowState {
    /** The songs or their lengths are still being read. */
    Reading,

    /** There is something to download. */
    Open,

    /** Every song is saved already. */
    OnPhone,
}

data class FlightRow(
    val id: String,
    val kind: FlightRowKind,
    /** The name of a playlist or an album. The other lists are named by the page. */
    val title: String,
    val covers: List<String>,
    val songs: Int,
    val seconds: Long,
    /** The estimated size of the songs that are not on the phone. */
    val bytes: Long,
    val state: FlightRowState,
    val picked: Boolean,
)

data class FlightPick(
    /** Null until the lists have been looked up. */
    val rows: List<FlightRow>? = null,
    val songs: Int = 0,
    val seconds: Long = 0L,
    val bytes: Long = 0L,
    val reading: Boolean = false,
    val freeBytes: Long = Long.MAX_VALUE,
    val network: NetworkKind = NetworkKind.Unmetered,
    val quality: String = "",
    val wifiOnly: Boolean = true,
)

class FlightViewModel(
    private val songRepository: SongRepository,
    private val localPlaylistRepository: LocalPlaylistRepository,
    private val playlistRepository: PlaylistRepository,
    private val albumRepository: AlbumRepository,
    private val streamRepository: StreamRepository,
    private val dataStoreManager: DataStoreManager,
    private val flight: FlightHandler,
    private val offline: OfflineMusic,
) : BaseViewModel() {
    private data class Source(
        val id: String,
        val kind: FlightRowKind,
        val title: String,
        val cover: String?,
        /** Null while the songs are being read. */
        val songs: List<SongEntity>?,
    )

    private data class Settings(
        val quality: String,
        val wifiOnly: Boolean,
        val premium: Boolean,
        val network: NetworkKind,
        val freeBytes: Long,
    )

    private class Chosen(
        val song: SongEntity,
        val seconds: Int,
        val bytes: Long,
    )

    val status: StateFlow<FlightStatus?> = flight.status

    private val sources = MutableStateFlow<List<Source>?>(null)
    private val picked = MutableStateFlow(setOf(LIKED, MOST_PLAYED))
    private val freeBytes = MutableStateFlow(flight.freeBytes())

    /** Lengths that were looked up because the song had none. Zero when there is none to find. */
    private val lengths = MutableStateFlow<Map<String, Int>>(emptyMap())
    private val formats = MutableStateFlow<Map<String, NewFormatEntity>>(emptyMap())
    private val lookups = Semaphore(LOOKUPS)

    @Volatile
    private var chosen: List<Chosen> = emptyList()

    private val settings =
        combine(
            dataStoreManager.downloadQuality,
            dataStoreManager.downloadWifiOnly,
            dataStoreManager.loggedIn.map { it == DataStoreManager.TRUE },
            offline.network,
            freeBytes,
            ::Settings,
        )

    private val played =
        combine(songRepository.getRecentSongsAsFlow(MAX_PLAYED), offline.ids) { songs, ids ->
            songs.filter { it.videoId in ids.played }
        }

    val pick: StateFlow<FlightPick> =
        combine(
            combine(sources, played, ::Pair),
            picked,
            offline.ids,
            settings,
            combine(lengths, formats, ::Pair),
        ) { (sources, played), picked, ids, settings, (lengths, formats) ->
            pickOf(sources, played, picked, ids, settings, lengths, formats)
        }.conflate()
            .flowOn(Dispatchers.Default)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), FlightPick())

    init {
        viewModelScope.launch(Dispatchers.IO) { readSources() }
    }

    private fun pickOf(
        sources: List<Source>?,
        played: List<SongEntity>,
        picked: Set<String>,
        ids: OfflineIds,
        settings: Settings,
        lengths: Map<String, Int>,
        formats: Map<String, NewFormatEntity>,
    ): FlightPick {
        val qualityIndex = QUALITY.items.indexOfFirst { it.toString() == settings.quality }.coerceAtLeast(0)
        val base =
            FlightPick(
                freeBytes = settings.freeBytes,
                network = settings.network,
                quality = settings.quality,
                wifiOnly = settings.wifiOnly,
            )
        if (sources == null) return base

        fun knownSeconds(song: SongEntity): Int? =
            song.durationSeconds.takeIf { it > 0 }
                ?: formats[song.videoId]?.lengthSeconds?.takeIf { it > 0 }
                ?: lengths[song.videoId]?.takeIf { it > 0 }

        val known = sources.flatMap { it.songs.orEmpty() }.mapNotNull(::knownSeconds)
        // For a song whose length cannot be found, so that it is not counted as nothing.
        val usual = if (known.isEmpty()) USUAL_SECONDS else known.average().toInt()

        fun seconds(song: SongEntity): Int = knownSeconds(song) ?: usual

        fun bytes(song: SongEntity): Long {
            val format = formats[song.videoId]
            val exact = format?.contentLength?.takeIf { it > 0 && format.itag in ITAGS[qualityIndex] }
            // The highest quality is only served to a Premium account. Anyone else gets the one below.
            val kbps = if (qualityIndex == ITAGS.lastIndex && !settings.premium) KBPS[1] else KBPS[qualityIndex]
            return exact ?: (seconds(song) * kbps * 1000L / 8)
        }

        fun missing(source: Source) = source.songs.orEmpty().filter { it.videoId !in ids.downloaded }

        fun row(
            source: Source,
            state: FlightRowState,
        ) = FlightRow(
            id = source.id,
            kind = source.kind,
            title = source.title,
            covers = source.cover?.let(::listOf) ?: source.songs.orEmpty().mapNotNull { it.thumbnails }.distinct().take(4),
            songs = source.songs.orEmpty().size,
            seconds = source.songs.orEmpty().sumOf { seconds(it).toLong() },
            bytes = missing(source).sumOf(::bytes),
            state = state,
            picked = state != FlightRowState.OnPhone && source.id in picked,
        )

        val rows =
            sources.filter { it.songs == null || it.songs.isNotEmpty() }.map { source ->
                val missing = missing(source)
                val state =
                    when {
                        source.songs == null -> FlightRowState.Reading
                        missing.isEmpty() -> FlightRowState.OnPhone
                        missing.any { knownSeconds(it) == null && it.videoId !in lengths } -> FlightRowState.Reading
                        else -> FlightRowState.Open
                    }
                row(source, state)
            }
        val playedRow =
            played.takeIf { it.isNotEmpty() }?.let {
                row(Source(PLAYED, FlightRowKind.Played, "", null, it), FlightRowState.OnPhone)
            }
        val builtIn = rows.filter { it.kind != FlightRowKind.Playlist } + listOfNotNull(playedRow)

        val pickedIds = rows.filter { it.picked }.map { it.id }.toSet()
        val songs =
            sources
                .filter { it.id in pickedIds }
                .flatMap(::missing)
                .distinctBy { it.videoId }
                .map { Chosen(it, seconds(it), bytes(it)) }
        chosen = songs
        return base.copy(
            rows = builtIn + rows.filter { it.kind == FlightRowKind.Playlist },
            songs = songs.size,
            seconds = songs.sumOf { it.seconds.toLong() },
            bytes = songs.sumOf { it.bytes },
            reading = rows.any { it.picked && it.state == FlightRowState.Reading },
        )
    }

    private suspend fun readSources() {
        val liked = songRepository.getLikedSongs().firstOrNull().orEmpty()
        val mostPlayed = songRepository.getMostPlayedSongs().firstOrNull().orEmpty()
        val playlists = localPlaylistRepository.getAllLocalPlaylists().firstOrNull().orEmpty()
        val saved = playlistRepository.getLikedPlaylists().firstOrNull().orEmpty()
        val albums = albumRepository.getLikedAlbums().firstOrNull().orEmpty()
        val own = playlists.map { Source(OWN + it.id, FlightRowKind.Playlist, it.title, it.thumbnail, null) }
        sources.value =
            listOf(
                Source(LIKED, FlightRowKind.Liked, "", null, liked.streamed()),
                Source(MOST_PLAYED, FlightRowKind.MostPlayed, "", null, mostPlayed.streamed()),
            ) + own +
            saved.map { Source(it.id, FlightRowKind.Playlist, it.title, it.thumbnails.ifBlank { null }, null) } +
            albums.map { Source(it.browseId, FlightRowKind.Playlist, it.title, it.thumbnails, null) }
        readDetails(liked.streamed())
        readDetails(mostPlayed.streamed())
        playlists.forEach { found(OWN + it.id, localPlaylistRepository.getFullPlaylistTracks(it.id)) }
        saved.forEach { found(it.id, songsOf(it)) }
        albums.forEach { found(it.browseId, songsOf(it)) }
    }

    private suspend fun found(
        id: String,
        songs: List<SongEntity>,
    ) {
        val list = songs.streamed()
        sources.update { all -> all?.map { if (it.id == id) it.copy(songs = list) else it } }
        readDetails(list)
    }

    /** Files on the phone have nothing to download, and a song listed twice is one song. */
    private fun List<SongEntity>.streamed() = filter { "://" !in it.videoId }.distinctBy { it.videoId }

    private suspend fun songsOf(playlist: PlaylistEntity): List<SongEntity> {
        val stored = stored(playlist.tracks)
        if (stored.isNotEmpty() && stored.size >= playlist.trackCount) return stored
        return online { playlistRepository.getFullPlaylistData(playlist.id, "").lastOrNull()?.data?.tracks } ?: stored
    }

    private suspend fun songsOf(album: AlbumEntity): List<SongEntity> {
        val stored = stored(album.tracks)
        if (stored.isNotEmpty() && stored.size >= album.trackCount) return stored
        return online { albumRepository.getAlbumData(album.browseId).lastOrNull()?.data?.tracks } ?: stored
    }

    private suspend fun stored(ids: List<String>?): List<SongEntity> =
        ids.orEmpty().chunked(QUERY_IDS).flatMap { songRepository.getSongsByListVideoId(it).firstOrNull().orEmpty() }

    private suspend fun online(load: suspend () -> List<Track>?): List<SongEntity>? {
        if (offline.network.value == NetworkKind.None) return null
        return runCatching { withTimeoutOrNull(TIMEOUT_MS) { load() } }
            .getOrNull()
            ?.takeIf { it.isNotEmpty() }
            ?.map { it.toSongEntity() }
    }

    /** The exact size of songs that were played, and the length of songs stored without one. */
    private suspend fun readDetails(songs: List<SongEntity>) {
        val new = songs.filter { it.videoId !in formats.value && it.videoId !in offline.ids.value.downloaded }
        val stored = new.mapNotNull { song -> streamRepository.getNewFormat(song.videoId).firstOrNull()?.let { song.videoId to it } }
        if (stored.isNotEmpty()) formats.update { it + stored }
        val without =
            new.filter {
                it.durationSeconds <= 0 && (formats.value[it.videoId]?.lengthSeconds ?: 0) <= 0 && it.videoId !in lengths.value
            }
        without.chunked(LOOKUPS * 2).forEach { some ->
            val found = coroutineScope { some.map { async { it.videoId to lengthOf(it.videoId) } }.awaitAll() }
            lengths.update { it + found }
        }
    }

    private suspend fun lengthOf(videoId: String): Int {
        if (offline.network.value == NetworkKind.None) return 0
        val seconds =
            lookups.withPermit {
                runCatching { withTimeoutOrNull(TIMEOUT_MS) { streamRepository.getFullMetadata(videoId).lastOrNull()?.data?.durationSeconds } }
                    .getOrNull()
            } ?: 0
        if (seconds > 0) songRepository.updateDurationSeconds(seconds, videoId)
        return seconds
    }

    fun toggle(id: String) {
        picked.update { if (id in it) it - id else it + id }
        refreshFreeSpace()
    }

    fun setQuality(quality: String) {
        viewModelScope.launch { dataStoreManager.setDownloadQuality(quality) }
    }

    fun refreshFreeSpace() {
        freeBytes.value = flight.freeBytes()
    }

    fun start(useMobileData: Boolean) {
        val songs = chosen
        if (songs.isEmpty()) return
        val lists =
            pick.value.rows.orEmpty().filter { it.picked }.map { row ->
                FlightList(
                    id = row.id,
                    title =
                        when (row.kind) {
                            FlightRowKind.Liked -> getString(Res.string.flight_liked_songs)
                            FlightRowKind.MostPlayed -> getString(Res.string.most_played)
                            else -> row.title
                        },
                )
            }
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                // Songs of a playlist that was read online may not be in the library yet.
                songRepository.insertSongs(songs.map { it.song.copy(durationSeconds = it.seconds) })
            }
            flight.start(
                lists = lists,
                songs =
                    songs.map {
                        FlightSong(
                            videoId = it.song.videoId,
                            title = it.song.title,
                            artist = it.song.artistName?.connectArtists().orEmpty(),
                            thumbnail = it.song.thumbnails,
                            seconds = it.seconds,
                            bytes = it.bytes,
                        )
                    },
                useMobileData = useMobileData,
            )
        }
    }

    fun stop() = flight.stop()

    fun useMobileData() = flight.useMobileData()

    fun retryFailed() = flight.retryFailed()

    fun skipFailed() = flight.skipFailed()

    fun finish() = flight.finish()

    fun play() {
        val current = status.value ?: return
        val failed = current.failed.map { it.videoId }.toSet()
        val name = current.trip.lists.singleOrNull()?.title ?: getString(Res.string.flight_title)
        viewModelScope.launch {
            val songs = withContext(Dispatchers.IO) { stored(current.trip.songs.map { it.videoId }.filter { it !in failed }) }
            val first = songs.firstOrNull() ?: return@launch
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
            loadMediaItem(first.toTrack(), Config.PLAYLIST_CLICK, 0)
        }
    }

    private companion object {
        const val LIKED = "liked"
        const val MOST_PLAYED = "most_played"
        const val PLAYED = "played"
        const val OWN = "own:"

        const val MAX_PLAYED = 5_000
        const val LOOKUPS = 4
        const val QUERY_IDS = 500
        const val TIMEOUT_MS = 30_000L
        const val USUAL_SECONDS = 210

        /** By quality, in the order of [QUALITY]. */
        val ITAGS = listOf(setOf(250), setOf(251), setOf(774, 141))
        val KBPS = listOf(66, 129, 256)
    }
}
