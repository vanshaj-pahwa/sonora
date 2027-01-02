package app.vanshajpahwa.sonora.viewModel

import app.vanshajpahwa.sonora.resources.playing_next
import app.vanshajpahwa.sonora.resources.undo
import app.vanshajpahwa.sonora.ui.component.AppSnackbarMessage
import app.vanshajpahwa.sonora.ui.component.AppSnackbar
import app.vanshajpahwa.logger.Logger
import androidx.lifecycle.viewModelScope
import app.vanshajpahwa.common.Config
import app.vanshajpahwa.domain.data.entities.DownloadState
import app.vanshajpahwa.domain.data.entities.LocalPlaylistEntity
import app.vanshajpahwa.domain.data.entities.SongEntity
import app.vanshajpahwa.domain.data.model.searchResult.playlists.PlaylistsResult
import app.vanshajpahwa.domain.data.model.searchResult.songs.Album
import app.vanshajpahwa.domain.data.model.searchResult.songs.Artist
import app.vanshajpahwa.domain.data.model.streams.YouTubeWatchEndpoint
import app.vanshajpahwa.domain.manager.DataStoreManager
import app.vanshajpahwa.domain.manager.DataStoreManager.Values.BETTER_LYRICS
import app.vanshajpahwa.domain.manager.DataStoreManager.Values.LRCLIB
import app.vanshajpahwa.domain.manager.DataStoreManager.Values.SONORA
import app.vanshajpahwa.domain.manager.DataStoreManager.Values.YOUTUBE
import app.vanshajpahwa.domain.mediaservice.SongFileResult
import app.vanshajpahwa.domain.mediaservice.SongFileSaver
import app.vanshajpahwa.domain.mediaservice.handler.DownloadHandler
import app.vanshajpahwa.domain.mediaservice.handler.PlaylistType
import app.vanshajpahwa.domain.mediaservice.handler.QueueData
import app.vanshajpahwa.domain.mediaservice.handler.SleepTimerState
import app.vanshajpahwa.domain.repository.LocalPlaylistRepository
import app.vanshajpahwa.domain.repository.PlaylistRepository
import app.vanshajpahwa.domain.repository.SongRepository
import app.vanshajpahwa.domain.utils.Resource
import app.vanshajpahwa.domain.utils.collectLatestResource
import app.vanshajpahwa.domain.utils.collectResource
import app.vanshajpahwa.domain.utils.toTrack
import app.vanshajpahwa.logger.LogLevel
import app.vanshajpahwa.sonora.expect.shareUrl
import app.vanshajpahwa.sonora.viewModel.base.BaseViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.lastOrNull
import kotlinx.coroutines.flow.singleOrNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.koin.core.component.inject
import app.vanshajpahwa.sonora.resources.Res
import app.vanshajpahwa.sonora.resources.added_local_playlist
import app.vanshajpahwa.sonora.resources.added_to_playlist
import app.vanshajpahwa.sonora.resources.added_to_queue
import app.vanshajpahwa.sonora.resources.added_to_youtube_playlist
import app.vanshajpahwa.sonora.resources.delete_song_from_playlist
import app.vanshajpahwa.sonora.resources.downloading
import app.vanshajpahwa.sonora.resources.error
import app.vanshajpahwa.sonora.resources.state_error_title
import app.vanshajpahwa.sonora.resources.error_occurred
import app.vanshajpahwa.sonora.resources.removed_download
import app.vanshajpahwa.sonora.resources.removed_from_YouTube_playlist
import app.vanshajpahwa.sonora.resources.save_to_device_already
import app.vanshajpahwa.sonora.resources.save_to_device_done
import app.vanshajpahwa.sonora.resources.save_to_device_failed
import app.vanshajpahwa.sonora.resources.save_to_device_no_space
import app.vanshajpahwa.sonora.resources.save_to_device_offline
import app.vanshajpahwa.sonora.resources.save_to_device_open
import app.vanshajpahwa.sonora.resources.save_to_device_running
import app.vanshajpahwa.sonora.resources.share_url
import app.vanshajpahwa.sonora.resources.sleep_timer_off_done

class NowPlayingBottomSheetViewModel(
    private val dataStoreManager: DataStoreManager,
    private val localPlaylistRepository: LocalPlaylistRepository,
    private val playlistRepository: PlaylistRepository,
    private val songRepository: SongRepository,
) : BaseViewModel() {
    private val downloadUtils: DownloadHandler by inject()
    private val songFiles: SongFileSaver? = getKoin().getOrNull()

    val canSaveToDevice: Boolean = songFiles?.isSupported == true
    private val _uiState: MutableStateFlow<NowPlayingBottomSheetUIState> =
        MutableStateFlow(
            NowPlayingBottomSheetUIState(
                listLocalPlaylist = emptyList(),
                listYouTubePlaylist = emptyList(),
                mainLyricsProvider = SONORA,
                sleepTimer =
                    SleepTimerState(
                        false,
                        0,
                    ),
            ),
        )
    val uiState: StateFlow<NowPlayingBottomSheetUIState> get() = _uiState.asStateFlow()

    private var getSongAsFlow: Job? = null

    init {
        viewModelScope.launch {
            val sleepTimerJob =
                launch {
                    mediaPlayerHandler.sleepTimerState.collectLatest { sl ->
                        _uiState.update { it.copy(sleepTimer = sl) }
                    }
                }
            val listLocalPlaylistJob =
                launch {
                    localPlaylistRepository.getAllLocalPlaylists().collectLatest { list ->
                        _uiState.update { it.copy(listLocalPlaylist = list) }
                    }
                }
            val listYouTubePlaylistJob =
                launch {
                    playlistRepository.getLibraryPlaylist().collect { data ->
                        _uiState.update { state ->
                            state.copy(
                                listYouTubePlaylist =
                                    data?.filter {
                                        it.browseId != "VLLM"
                                    } ?: emptyList(),
                            )
                        }
                    }
                }
            val mainLyricsProviderJob =
                launch {
                    dataStoreManager.lyricsProvider.collectLatest { lyricsProvider ->
                        when (lyricsProvider) {
                            SONORA -> {
                                _uiState.update { it.copy(mainLyricsProvider = SONORA) }
                            }

                            YOUTUBE -> {
                                _uiState.update { it.copy(mainLyricsProvider = YOUTUBE) }
                            }

                            LRCLIB -> {
                                _uiState.update { it.copy(mainLyricsProvider = LRCLIB) }
                            }

                            BETTER_LYRICS -> {
                                _uiState.update { it.copy(mainLyricsProvider = BETTER_LYRICS) }
                            }

                            else -> {
                                log("Unknown lyrics provider", LogLevel.ERROR)
                            }
                        }
                    }
                }
            sleepTimerJob.join()
            listLocalPlaylistJob.join()
            listYouTubePlaylistJob.join()
            mainLyricsProviderJob.join()
        }
    }

    fun resetPlaylists() {
        viewModelScope.launch {
            localPlaylistRepository.getAllLocalPlaylists().collectLatest { list ->
                _uiState.update { it.copy(listLocalPlaylist = list) }
            }
        }
        viewModelScope.launch {
            playlistRepository.getLibraryPlaylist().collect { data ->
                _uiState.update { state ->
                    state.copy(
                        listYouTubePlaylist =
                            data?.filter {
                                it.browseId != "VLLM"
                            } ?: emptyList(),
                    )
                }
            }
        }
    }

    fun setSongEntity(songEntity: SongEntity?) {
        val songOrNowPlaying = songEntity ?: (mediaPlayerHandler.nowPlayingState.value.songEntity ?: return)
        viewModelScope.launch {
            songOrNowPlaying.videoId.let {
                _uiState.update { state ->
                    state.copy(
                        songUIState =
                            state.songUIState.copy(
                                isAddedToYouTubeLiked = false,
                            ),
                    )
                }
                songRepository.getSongById(it).lastOrNull().let { song ->
                    if (song != null) {
                        getSongEntityFlow(videoId = song.videoId)
                    } else {
                        songRepository.insertSong(songOrNowPlaying).singleOrNull()?.let {
                            getSongEntityFlow(videoId = songOrNowPlaying.videoId)
                        }
                    }
                }
            }
        }
    }

    private fun getSongEntityFlow(videoId: String) {
        getSongAsFlow?.cancel()
        if (videoId.isEmpty()) return
        getSongAsFlow =
            viewModelScope.launch {
                songRepository.getSongAsFlow(videoId).collectLatest { song ->
                    log("getSongEntityFlow: $song", LogLevel.WARN)
                    if (song != null) {
                        _uiState.update { state ->
                            state.copy(
                                songUIState =
                                    NowPlayingBottomSheetUIState.SongUIState(
                                        videoId = song.videoId,
                                        title = song.title,
                                        listArtists =
                                            song.artistName?.mapIndexed { i, name ->
                                                Artist(name = name, id = song.artistId?.getOrNull(i) ?: "")
                                            } ?: emptyList(),
                                        thumbnails = song.thumbnails,
                                        liked = song.liked,
                                        downloadState = song.downloadState,
                                        album =
                                            song.albumName?.takeIf { it.isNotEmpty() }?.let { name ->
                                                Album(name = name, id = song.albumId ?: "")
                                            },
                                    ),
                            )
                        }
                    }
                }
            }
    }

    fun onUIEvent(ev: NowPlayingBottomSheetUIEvent) {
        val songUIState = uiState.value.songUIState
        if (songUIState.videoId.isEmpty()) return
        viewModelScope.launch {
            when (ev) {
                is NowPlayingBottomSheetUIEvent.DeleteFromPlaylist -> {
                    localPlaylistRepository
                        .removeTrackFromLocalPlaylist(
                            id = ev.playlistId,
                            song =
                                songRepository.getSongById(ev.videoId).lastOrNull() ?: run {
                                    makeToast(getString(Res.string.error_occurred))
                                    return@launch
                                },
                            successMessage = getString(Res.string.delete_song_from_playlist),
                            updatedYtMessage = getString(Res.string.removed_from_YouTube_playlist),
                            errorMessage = getString(Res.string.error_occurred),
                        ).collectResource(
                            onSuccess = {
                                makeToast(it ?: getString(Res.string.delete_song_from_playlist))
                            },
                            onError = {
                                makeToast(it)
                            },
                        )
                }

                is NowPlayingBottomSheetUIEvent.AddToYouTubePlaylist -> {
                    localPlaylistRepository
                        .addYouTubePlaylistItem(
                            youtubePlaylistId = ev.browseId,
                            videoId = songUIState.videoId,
                        ).collectLatestResource(
                            onSuccess = {
                                makeToast(it)
                            },
                            onError = {
                                makeToast(it)
                            },
                        )
                }

                is NowPlayingBottomSheetUIEvent.ToggleLike -> {
                    songRepository.updateLikeStatus(
                        songUIState.videoId,
                        if (songUIState.liked) 0 else 1,
                    )
                }

                is NowPlayingBottomSheetUIEvent.Download -> {
                    when (songUIState.downloadState) {
                        DownloadState.STATE_NOT_DOWNLOADED -> {
                            songRepository.updateDownloadState(
                                videoId = songUIState.videoId,
                                downloadState = DownloadState.STATE_PREPARING,
                            )
                            downloadUtils.downloadTrack(
                                videoId = songUIState.videoId,
                                title = songUIState.title,
                                thumbnail = songUIState.thumbnails ?: "",
                            )
                            makeToast(getString(Res.string.downloading))
                        }

                        DownloadState.STATE_PREPARING, DownloadState.STATE_DOWNLOADING -> {
                            downloadUtils.removeDownload(songUIState.videoId)
                            songRepository.updateDownloadState(
                                songUIState.videoId,
                                DownloadState.STATE_NOT_DOWNLOADED,
                            )
                            makeToast(getString(Res.string.removed_download))
                        }

                        DownloadState.STATE_DOWNLOADED -> {
                            downloadUtils.removeDownload(songUIState.videoId)
                            songRepository.updateDownloadState(
                                songUIState.videoId,
                                DownloadState.STATE_NOT_DOWNLOADED,
                            )
                            makeToast(getString(Res.string.removed_download))
                        }
                    }
                }

                is NowPlayingBottomSheetUIEvent.SaveToDevice -> {
                    val files = songFiles ?: return@launch
                    val song = songRepository.getSongById(songUIState.videoId).lastOrNull() ?: return@launch
                    makeToast(getString(Res.string.save_to_device_running))
                    files.save(song) { AppSnackbar.show(it.toMessage(files)) }
                }

                is NowPlayingBottomSheetUIEvent.AddToPlaylist -> {
                    val targetPlaylist = uiState.value.listLocalPlaylist.find { it.id == ev.playlistId } ?: return@launch
                    addSongToLocalPlaylist(targetPlaylist, songUIState.videoId)
                }

                is NowPlayingBottomSheetUIEvent.CreatePlaylistAndAdd -> {
                    val title = ev.title.trim()
                    if (title.isEmpty()) return@launch
                    localPlaylistRepository
                        .insertLocalPlaylist(LocalPlaylistEntity(title = title), getString(Res.string.added_local_playlist))
                        .lastOrNull()
                    // The insert reports a message rather than the new row id, so the playlist is
                    // found again by title; the highest id is the one just created.
                    val created =
                        localPlaylistRepository
                            .getAllLocalPlaylists()
                            .first()
                            .filter { it.title == title }
                            .maxByOrNull { it.id } ?: return@launch
                    addSongToLocalPlaylist(created, songUIState.videoId)
                }

                is NowPlayingBottomSheetUIEvent.PlayNext -> {
                    val songEntity = songRepository.getSongById(songUIState.videoId).singleOrNull() ?: return@launch
                    mediaPlayerHandler.playNext(songEntity.toTrack())
                    offerQueueUndo(getString(Res.string.playing_next), songEntity.videoId, insertedAtEnd = false)
                }

                is NowPlayingBottomSheetUIEvent.AddToQueue -> {
                    val songEntity = songRepository.getSongById(songUIState.videoId).singleOrNull() ?: return@launch
                    mediaPlayerHandler.loadMoreCatalog(arrayListOf(songEntity.toTrack()), isAddToQueue = true)
                    offerQueueUndo(getString(Res.string.added_to_queue), songEntity.videoId, insertedAtEnd = true)
                }

                is NowPlayingBottomSheetUIEvent.ChangeLyricsProvider -> {
                    if (listOf(SONORA, YOUTUBE, LRCLIB, BETTER_LYRICS).contains(ev.lyricsProvider)) {
                        dataStoreManager.setLyricsProvider(ev.lyricsProvider)
                    } else {
                        return@launch
                    }
                }

                is NowPlayingBottomSheetUIEvent.SetSleepTimer -> {
                    if (ev.cancel) {
                        mediaPlayerHandler.sleepStop()
                        makeToast(getString(Res.string.sleep_timer_off_done))
                    } else if (ev.minutes > 0) {
                        mediaPlayerHandler.sleepStart(ev.minutes)
                    }
                }

                is NowPlayingBottomSheetUIEvent.ChangePlaybackSpeedPitch -> {
                    dataStoreManager.setPlaybackSpeed(ev.speed)
                    dataStoreManager.setPitch(ev.pitch)
                }

                is NowPlayingBottomSheetUIEvent.Share -> {
                    val url = "https://music.youtube.com/watch?v=${songUIState.videoId}"
                    shareUrl(
                        title = getString(Res.string.share_url),
                        url,
                    )
                }

                is NowPlayingBottomSheetUIEvent.StartRadio -> {
                    songRepository
                        .getRadioFromEndpoint(
                            YouTubeWatchEndpoint(
                                videoId = ev.videoId,
                                playlistId = "RDAMVM${ev.videoId}",
                            ),
                        ).collectLatest { res ->
                            val data = res.data
                            when (res) {
                                is Resource.Success if (data != null && data.first.isNotEmpty()) -> {
                                    val radio =
                                        QueueData.Data(
                                            listTracks = data.first,
                                            firstPlayedTrack = data.first.first(),
                                            playlistId = "RDAMVM${ev.videoId}",
                                            playlistName = ev.name,
                                            playlistType = PlaylistType.RADIO,
                                            continuation = data.second,
                                        )
                                    if (!mediaPlayerHandler.continueWith(radio)) {
                                        setQueueData(radio)
                                        loadMediaItem(
                                            data.first.first(),
                                            Config.PLAYLIST_CLICK,
                                            0,
                                        )
                                    }
                                }

                                else -> {
                                    Logger.w("NowPlayingBottomSheet", "Radio did not load: ${res.message}")
                                    makeToast(getString(Res.string.state_error_title))
                                }
                            }
                        }
                }
            }
        }
    }

    private fun SongFileResult.toMessage(files: SongFileSaver): AppSnackbarMessage =
        when (this) {
            is SongFileResult.Saved ->
                AppSnackbarMessage(
                    message = getString(if (isNew) Res.string.save_to_device_done else Res.string.save_to_device_already),
                    actionLabel = getString(Res.string.save_to_device_open),
                ) { files.open(address) }
            SongFileResult.Offline -> AppSnackbarMessage(getString(Res.string.save_to_device_offline))
            SongFileResult.NoSpace -> AppSnackbarMessage(getString(Res.string.save_to_device_no_space))
            SongFileResult.Failed -> AppSnackbarMessage(getString(Res.string.save_to_device_failed))
        }

    /**
     * Undo looks the song up again when tapped rather than remembering an index, because the
     * queue can grow or the current song can change while the snackbar is showing. The current
     * song is never removed.
     */
    private fun offerQueueUndo(
        message: String,
        videoId: String,
        insertedAtEnd: Boolean,
    ) {
        AppSnackbar.show(
            AppSnackbarMessage(message = message, actionLabel = getString(Res.string.undo)) {
                val tracks = mediaPlayerHandler.queueData.value?.data?.listTracks ?: return@AppSnackbarMessage
                val current = mediaPlayerHandler.currentOrderIndex()
                val ahead = (current + 1)..(current + mediaPlayerHandler.userQueuedAhead()).coerceAtMost(tracks.lastIndex)
                val index =
                    if (insertedAtEnd) {
                        // Add to queue joins the end of the user-queued run, ahead of the radio.
                        ahead.lastOrNull { tracks[it].videoId == videoId }
                            ?: tracks.indexOfLast { it.videoId == videoId }
                    } else {
                        tracks.indices.firstOrNull { it > current && tracks[it].videoId == videoId } ?: -1
                    }
                if (index > current) mediaPlayerHandler.removeMediaItem(index)
            },
        )
    }

    private suspend fun addSongToLocalPlaylist(
        playlist: LocalPlaylistEntity,
        videoId: String,
    ) {
        if (playlist.tracks?.contains(videoId) == true) return
        val songEntity = songRepository.getSongById(videoId).singleOrNull() ?: return
        localPlaylistRepository
            .addTrackToLocalPlaylist(
                id = playlist.id,
                song = songEntity,
                successMessage = getString(Res.string.added_to_playlist),
                updatedYtMessage = getString(Res.string.added_to_youtube_playlist),
                errorMessage = getString(Res.string.error),
            ).collectLatestResource(
                onSuccess = {
                    makeToast(it ?: getString(Res.string.added_to_playlist))
                },
                onError = {
                    makeToast(it)
                },
            )
    }
}

data class NowPlayingBottomSheetUIState(
    val songUIState: SongUIState = SongUIState(),
    val listLocalPlaylist: List<LocalPlaylistEntity>,
    val listYouTubePlaylist: List<PlaylistsResult>,
    val mainLyricsProvider: String,
    val sleepTimer: SleepTimerState,
) {
    data class SongUIState(
        val videoId: String = "",
        val title: String = "",
        val listArtists: List<Artist> = emptyList(),
        val thumbnails: String? = null,
        val liked: Boolean = false,
        val isAddedToYouTubeLiked: Boolean = false,
        val downloadState: Int = DownloadState.STATE_NOT_DOWNLOADED,
        val album: Album? = null,
    )
}

sealed class NowPlayingBottomSheetUIEvent {
    data class DeleteFromPlaylist(
        val videoId: String,
        val playlistId: Long,
    ) : NowPlayingBottomSheetUIEvent()

    data object ToggleLike : NowPlayingBottomSheetUIEvent()

    data object Download : NowPlayingBottomSheetUIEvent()

    data object SaveToDevice : NowPlayingBottomSheetUIEvent()

    data class AddToPlaylist(
        val playlistId: Long,
    ) : NowPlayingBottomSheetUIEvent()

    data class CreatePlaylistAndAdd(
        val title: String,
    ) : NowPlayingBottomSheetUIEvent()

    data class AddToYouTubePlaylist(
        val browseId: String,
    ) : NowPlayingBottomSheetUIEvent()

    data object PlayNext : NowPlayingBottomSheetUIEvent()

    data object AddToQueue : NowPlayingBottomSheetUIEvent()

    data class ChangeLyricsProvider(
        val lyricsProvider: String,
    ) : NowPlayingBottomSheetUIEvent()

    data class SetSleepTimer(
        val cancel: Boolean = false,
        val minutes: Int = 0,
    ) : NowPlayingBottomSheetUIEvent()

    data class ChangePlaybackSpeedPitch(
        val speed: Float,
        val pitch: Int,
    ) : NowPlayingBottomSheetUIEvent()

    data class StartRadio(
        val videoId: String,
        val name: String,
    ) : NowPlayingBottomSheetUIEvent()

    data object Share : NowPlayingBottomSheetUIEvent()
}