package app.vanshajpahwa.media3.service.callback

import android.content.Context
import android.os.Bundle
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player.COMMAND_GET_TIMELINE
import androidx.media3.common.Player.COMMAND_SEEK_TO_NEXT
import androidx.media3.common.Player.COMMAND_SEEK_TO_PREVIOUS
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.cache.Cache
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.session.LibraryResult
import androidx.media3.session.MediaLibraryService
import androidx.media3.session.MediaLibraryService.MediaLibrarySession
import androidx.media3.session.MediaSession
import androidx.media3.session.SessionCommand
import androidx.media3.session.SessionError
import androidx.media3.session.SessionResult
import com.google.common.collect.ImmutableList
import com.google.common.util.concurrent.Futures
import com.google.common.util.concurrent.ListenableFuture
import app.vanshajpahwa.common.MEDIA_CUSTOM_COMMAND
import app.vanshajpahwa.domain.manager.DataStoreManager
import app.vanshajpahwa.domain.mediaservice.handler.MediaPlayerHandler
import app.vanshajpahwa.domain.mediaservice.handler.PlayerEvent
import app.vanshajpahwa.domain.repository.AlbumRepository
import app.vanshajpahwa.domain.repository.ArtistRepository
import app.vanshajpahwa.domain.repository.HomeRepository
import app.vanshajpahwa.domain.repository.LocalPlaylistRepository
import app.vanshajpahwa.domain.repository.PlaylistRepository
import app.vanshajpahwa.domain.repository.SearchRepository
import app.vanshajpahwa.domain.repository.SongRepository
import app.vanshajpahwa.domain.repository.StreamRepository
import app.vanshajpahwa.domain.utils.toListTrack
import app.vanshajpahwa.domain.utils.toTrack
import app.vanshajpahwa.logger.Logger
import app.vanshajpahwa.media3.extension.toMediaItem
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.lastOrNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.guava.future
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import java.util.concurrent.atomic.AtomicInteger

private const val TAG = "AndroidAuto"

/** The parent ids whose lists have changed, for the car screens that have them on show. */
internal object CarBrowseChanges {
    private val changed = MutableSharedFlow<String>(extraBufferCapacity = 16)
    val parents: SharedFlow<String> = changed

    fun notify(parentId: String) {
        changed.tryEmit(parentId)
    }
}

@UnstableApi
internal class SimpleMediaSessionCallback(
    private val context: Context,
    private val scope: CoroutineScope,
    private val mediaPlayerHandler: MediaPlayerHandler,
    private val searchRepository: SearchRepository,
    private val songRepository: SongRepository,
    localPlaylistRepository: LocalPlaylistRepository,
    playlistRepository: PlaylistRepository,
    homeRepository: HomeRepository,
    private val streamRepository: StreamRepository,
    albumRepository: AlbumRepository,
    artistRepository: ArtistRepository,
    dataStoreManager: DataStoreManager,
    playerCache: Cache,
) : MediaLibrarySession.Callback {
    var toggleLike: () -> Unit = {
        mediaPlayerHandler.toggleLike()
    }
    var toggleRadio: () -> Unit = {
        mediaPlayerHandler.toggleRadio()
    }

    private val items = CarMediaItems(context)
    private val homeStore = CarHomeStore(context)
    private val library =
        CarLibrary(
            context,
            scope,
            songRepository,
            localPlaylistRepository,
            playlistRepository,
            albumRepository,
            homeStore,
        )
    private val playback =
        CarPlayback(
            context,
            mediaPlayerHandler,
            library,
            dataStoreManager,
            songRepository,
            streamRepository,
            playerCache,
        )
    private val home =
        CarHomeBuilder(
            context,
            scope,
            items,
            library,
            playback,
            homeStore,
            dataStoreManager,
            songRepository,
            homeRepository,
            playlistRepository,
        )
    private val tree = CarBrowseTree(context, items, library, home)
    private val voice =
        CarVoiceResolver(
            context,
            playback,
            library,
            searchRepository,
            songRepository,
            artistRepository,
            albumRepository,
            playlistRepository,
        )

    @Volatile
    private var librarySession: MediaLibrarySession? = null

    init {
        home.onChanged = { childrenChanged(CarMediaIds.HOME) }
        library.onListLoaded = { childrenChanged(it) }
        scope.launch(Dispatchers.IO) {
            // Only which songs are liked matters here: playing one rewrites its row as well.
            songRepository
                .getLikedSongs()
                .map { songs -> songs.map { it.videoId } }
                .distinctUntilChanged()
                .drop(1)
                .collect { childrenChanged(CarMediaIds.FAVORITE) }
        }
        scope.launch(Dispatchers.IO) {
            songRepository
                .getDownloadedSongs()
                .map { songs -> songs.orEmpty().map { it.videoId } }
                .distinctUntilChanged()
                .drop(1)
                .collect { childrenChanged(CarMediaIds.DOWNLOADED) }
        }
    }

    /** Tells both car surfaces that the list under [parentId] should be read again. */
    private fun childrenChanged(parentId: String) {
        CarBrowseChanges.notify(parentId)
        val session = librarySession ?: return
        scope.launch {
            runCatching { session.notifyChildrenChanged(parentId, Int.MAX_VALUE, null) }
                .onFailure { Logger.e(TAG, "notifyChildrenChanged($parentId) failed: ${it.message}") }
        }
    }

    override fun onConnect(
        session: MediaSession,
        controller: MediaSession.ControllerInfo,
    ): MediaSession.ConnectionResult {
        Logger.w(TAG, "onConnect: ${controller.packageName}")
        val sessionCommands =
            MediaSession.ConnectionResult.DEFAULT_SESSION_AND_LIBRARY_COMMANDS
                .buildUpon()
                // Add custom commands
                .add(SessionCommand(MEDIA_CUSTOM_COMMAND.LIKE, Bundle()))
                .add(SessionCommand(MEDIA_CUSTOM_COMMAND.REPEAT, Bundle()))
                .add(SessionCommand(MEDIA_CUSTOM_COMMAND.RADIO, Bundle()))
                .add(SessionCommand(MEDIA_CUSTOM_COMMAND.SHUFFLE, Bundle()))
                .add(SessionCommand(MEDIA_CUSTOM_COMMAND.GET_PLATFORM_TOKEN, Bundle()))
                .build()
        // Every player command stays available, the timeline among them: the queue a host shows
        // and the song it marks as playing both come from it.
        return MediaSession.ConnectionResult
            .AcceptedResultBuilder(session)
            .setAvailableSessionCommands(sessionCommands)
            .build()
    }

    override fun onPlayerCommandRequest(
        session: MediaSession,
        controller: MediaSession.ControllerInfo,
        playerCommand: Int,
    ): Int {
        Logger.w(TAG, "Player Command $playerCommand")
        scope.launch {
            when (playerCommand) {
                COMMAND_SEEK_TO_NEXT -> {
                    mediaPlayerHandler.onPlayerEvent(PlayerEvent.Next)
                }
                COMMAND_SEEK_TO_PREVIOUS -> {
                    mediaPlayerHandler.onPlayerEvent(PlayerEvent.Previous)
                }
                COMMAND_GET_TIMELINE -> {
                }
            }
        }
        return super.onPlayerCommandRequest(session, controller, playerCommand)
    }

    @UnstableApi
    override fun onCustomCommand(
        session: MediaSession,
        controller: MediaSession.ControllerInfo,
        customCommand: SessionCommand,
        args: Bundle,
    ): ListenableFuture<SessionResult> {
        when (customCommand.customAction) {
            MEDIA_CUSTOM_COMMAND.LIKE -> {
                toggleLike()
            }

            MEDIA_CUSTOM_COMMAND.REPEAT -> {
                session.player.repeatMode =
                    when (session.player.repeatMode) {
                        ExoPlayer.REPEAT_MODE_OFF -> ExoPlayer.REPEAT_MODE_ONE
                        ExoPlayer.REPEAT_MODE_ONE -> ExoPlayer.REPEAT_MODE_ALL
                        ExoPlayer.REPEAT_MODE_ALL -> ExoPlayer.REPEAT_MODE_OFF
                        else -> ExoPlayer.REPEAT_MODE_OFF
                    }
            }

            MEDIA_CUSTOM_COMMAND.RADIO -> {
                toggleRadio()
            }

            MEDIA_CUSTOM_COMMAND.SHUFFLE -> {
                scope.launch {
                    mediaPlayerHandler.onPlayerEvent(PlayerEvent.Shuffle)
                }
            }

            MEDIA_CUSTOM_COMMAND.GET_PLATFORM_TOKEN -> {
                return Futures.immediateFuture(
                    SessionResult(
                        SessionResult.RESULT_SUCCESS,
                        Bundle().apply {
                            putParcelable(MEDIA_CUSTOM_COMMAND.KEY_PLATFORM_TOKEN, session.platformToken)
                        },
                    ),
                )
            }
        }
        return Futures.immediateFuture(SessionResult(SessionResult.RESULT_SUCCESS))
    }

    /**
     * Root hints. Android Auto reads these from the root only; the same keys on a children result
     * are ignored.
     *
     * The two content style hints are the defaults for grid against list: a folder is a tile and a
     * song is a row. Every item also carries its own style, which is what lets Home put playable
     * tiles and song rows in one list.
     */
    private fun rootHints() =
        Bundle().apply {
            putBoolean(MEDIA_SEARCH_SUPPORTED, true)
            putBoolean(CONTENT_STYLE_SUPPORTED, true)
            putInt(CONTENT_STYLE_BROWSABLE_HINT, CONTENT_STYLE_GRID_ITEM)
            putInt(CONTENT_STYLE_PLAYABLE_HINT, CONTENT_STYLE_LIST_ITEM)
        }

    override fun onGetLibraryRoot(
        session: MediaLibrarySession,
        browser: MediaSession.ControllerInfo,
        params: MediaLibraryService.LibraryParams?,
    ): ListenableFuture<LibraryResult<MediaItem>> {
        librarySession = session
        return Futures.immediateFuture(
            LibraryResult.ofItem(
                MediaItem
                    .Builder()
                    .setMediaId(CarMediaIds.ROOT)
                    .setMediaMetadata(
                        MediaMetadata
                            .Builder()
                            .setIsPlayable(false)
                            .setIsBrowsable(false)
                            .setMediaType(MediaMetadata.MEDIA_TYPE_FOLDER_MIXED)
                            .build(),
                    ).build(),
                MediaLibraryService.LibraryParams
                    .Builder()
                    .setExtras(rootHints())
                    .build(),
            ),
        )
    }

    /**
     * Accepts a subscription to any parent id.
     *
     * The stock check looks the id up as a single item, which only ever finds songs here, so it
     * turned every folder away and [childrenChanged] then had nobody to tell.
     */
    override fun onSubscribe(
        session: MediaLibrarySession,
        browser: MediaSession.ControllerInfo,
        parentId: String,
        params: MediaLibraryService.LibraryParams?,
    ): ListenableFuture<LibraryResult<Void>> {
        librarySession = session
        // A legacy browser is sent its list by the platform service; any other waits for this.
        if (browser.controllerVersion != MediaSession.ControllerInfo.LEGACY_CONTROLLER_VERSION) {
            session.notifyChildrenChanged(browser, parentId, Int.MAX_VALUE, params)
        }
        return Futures.immediateFuture(LibraryResult.ofVoid())
    }

    private val searchTurn = AtomicInteger()

    /** Searches online, and in the saved library when that finds nothing or cannot be reached. */
    override fun onSearch(
        session: MediaLibrarySession,
        browser: MediaSession.ControllerInfo,
        query: String,
        params: MediaLibraryService.LibraryParams?,
    ): ListenableFuture<LibraryResult<Void>> {
        // The car asks again for every letter typed. Only the text left standing is searched for,
        // and an answer that arrives after a newer question is dropped.
        val turn = searchTurn.incrementAndGet()
        return scope.future(Dispatchers.IO) {
            delay(TYPING_PAUSE_MS)
            if (turn != searchTurn.get()) return@future LibraryResult.ofVoid()
            val online =
                try {
                    withTimeoutOrNull(SEARCH_WAIT_MS) { searchRepository.getSearchDataSong(query).lastOrNull() }
                        ?.data
                        ?.toListTrack()
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    Logger.e(TAG, "search failed: ${e.message}")
                    null
                }
            val results =
                online?.takeIf { it.isNotEmpty() }
                    ?: songRepository.searchLocalSongs(query, SAVED_RESULTS).first().map { it.toTrack() }
            if (turn == searchTurn.get()) {
                library.searchResults = results
                session.notifySearchResultChanged(browser, query, results.size, params)
            }
            LibraryResult.ofVoid()
        }
    }

    @UnstableApi
    override fun onGetSearchResult(
        session: MediaLibrarySession,
        browser: MediaSession.ControllerInfo,
        query: String,
        page: Int,
        pageSize: Int,
        params: MediaLibraryService.LibraryParams?,
    ): ListenableFuture<LibraryResult<ImmutableList<MediaItem>>> =
        scope.future(Dispatchers.IO) {
            LibraryResult.ofItemList(
                library.searchResults.map { items.song(CarMediaIds.SEARCH, it) }.page(page, pageSize),
                params,
            )
        }

    @UnstableApi
    override fun onGetChildren(
        session: MediaLibrarySession,
        browser: MediaSession.ControllerInfo,
        parentId: String,
        page: Int,
        pageSize: Int,
        params: MediaLibraryService.LibraryParams?,
    ): ListenableFuture<LibraryResult<ImmutableList<MediaItem>>> =
        scope.future(Dispatchers.IO) {
            librarySession = session
            val children =
                try {
                    tree.children(parentId)
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    // A list that cannot be read is an empty list, never a request left hanging.
                    Logger.e(TAG, "onGetChildren($parentId) failed: ${e.message}")
                    emptyList()
                }
            LibraryResult.ofItemList(children.page(page, pageSize), params)
        }

    @UnstableApi
    override fun onGetItem(
        session: MediaLibrarySession,
        browser: MediaSession.ControllerInfo,
        mediaId: String,
    ): ListenableFuture<LibraryResult<MediaItem>> =
        scope.future(Dispatchers.IO) {
            val videoId = CarMediaIds.videoOf(mediaId)
            songRepository.getSongById(videoId).first()?.let {
                LibraryResult.ofItem(it.toMediaItem(), null)
            } ?: withTimeoutOrNull(ITEM_WAIT_MS) { streamRepository.getFullMetadata(videoId).lastOrNull()?.data }?.let {
                LibraryResult.ofItem(it.toMediaItem(), null)
            } ?: LibraryResult.ofError(SessionError.ERROR_UNKNOWN)
        }

    /**
     * Starts whatever was asked for and hands the session an empty list.
     *
     * Playback goes through [MediaPlayerHandler], which owns the queue, so there is nothing for
     * the session to load. The request is a tapped row or tile, or a spoken one: a search query,
     * or no id at all for a bare "play".
     */
    @UnstableApi
    override fun onSetMediaItems(
        mediaSession: MediaSession,
        controller: MediaSession.ControllerInfo,
        mediaItems: MutableList<MediaItem>,
        startIndex: Int,
        startPositionMs: Long,
    ): ListenableFuture<MediaSession.MediaItemsWithStartPosition> =
        scope.future {
            mediaItems.firstOrNull()?.let { start(it) }
            MediaSession.MediaItemsWithStartPosition(emptyList(), startIndex, startPositionMs)
        }

    /**
     * Play pressed with nothing loaded, as when headphones start the app after it was closed.
     *
     * Carries on with the saved song and queue, and hands the session an empty list for the same
     * reason as [onSetMediaItems]. The system also asks for the last song without playing it, to
     * offer it in its own media controls, and that is refused.
     */
    @UnstableApi
    override fun onPlaybackResumption(
        mediaSession: MediaSession,
        controller: MediaSession.ControllerInfo,
        isForPlayback: Boolean,
    ): ListenableFuture<MediaSession.MediaItemsWithStartPosition> {
        if (!isForPlayback) return Futures.immediateFailedFuture(UnsupportedOperationException())
        return scope.future {
            // The service has to be playing within seconds of being started, so neither step waits
            // on anything for long.
            withTimeoutOrNull(RESTORE_WAIT_MS) { mediaPlayerHandler.awaitRestoredQueue() }
            start(MediaItem.Builder().setMediaId(CarMediaIds.RESUME).build())
            MediaSession.MediaItemsWithStartPosition(emptyList(), 0, 0L)
        }
    }

    /** A spoken request arriving as an addition is played like any other; the rest is untouched. */
    @UnstableApi
    override fun onAddMediaItems(
        mediaSession: MediaSession,
        controller: MediaSession.ControllerInfo,
        mediaItems: MutableList<MediaItem>,
    ): ListenableFuture<MutableList<MediaItem>> {
        val spoken = mediaItems.firstOrNull { it.requestMetadata.searchQuery != null }
        if (spoken == null) return super.onAddMediaItems(mediaSession, controller, mediaItems)
        return scope.future {
            start(spoken)
            mutableListOf<MediaItem>()
        }
    }

    private suspend fun start(item: MediaItem) {
        val query = item.requestMetadata.searchQuery
        try {
            val started =
                when {
                    query != null -> voice.play(query)
                    item.mediaId.isBlank() -> voice.play(null)
                    else -> playback.playMediaId(item.mediaId)
                }
            if (!started) Logger.w(TAG, "nothing to play for the request")
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Logger.e(TAG, "starting playback failed: ${e.message}")
        }
    }

    /** Media3 rejects a result longer than the page it asked for. */
    private fun List<MediaItem>.page(
        page: Int,
        pageSize: Int,
    ): List<MediaItem> {
        if (pageSize <= 0 || pageSize == Int.MAX_VALUE) return this
        val from = page.toLong() * pageSize
        return if (from >= size) emptyList() else drop(from.toInt()).take(pageSize)
    }

    companion object {
        private const val SEARCH_WAIT_MS = 4_000L
        private const val TYPING_PAUSE_MS = 500L
        private const val RESTORE_WAIT_MS = 2_500L
        private const val ITEM_WAIT_MS = 2_000L
        private const val SAVED_RESULTS = 20

        const val MEDIA_SEARCH_SUPPORTED = "android.media.browse.SEARCH_SUPPORTED"

        // Android Auto content style. These keys are part of the media browse contract rather than
        // a media3 API, so they are spelled out here instead of imported.
        const val CONTENT_STYLE_SUPPORTED = "android.media.browse.CONTENT_STYLE_SUPPORTED"
        const val CONTENT_STYLE_BROWSABLE_HINT = "android.media.browse.CONTENT_STYLE_BROWSABLE_HINT"
        const val CONTENT_STYLE_PLAYABLE_HINT = "android.media.browse.CONTENT_STYLE_PLAYABLE_HINT"
        const val CONTENT_STYLE_LIST_ITEM = 1
        const val CONTENT_STYLE_GRID_ITEM = 2
    }
}
