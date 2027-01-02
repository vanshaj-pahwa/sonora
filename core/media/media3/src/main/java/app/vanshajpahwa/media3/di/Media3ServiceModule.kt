package app.vanshajpahwa.media3.di

import app.vanshajpahwa.media3.service.download.SpotifyImportRunner
import app.vanshajpahwa.domain.mediaservice.handler.NetworkKind
import app.vanshajpahwa.media3.utils.SongCacheEvictor
import app.vanshajpahwa.media3.utils.OfflineMusicImpl
import app.vanshajpahwa.media3.utils.NetworkWatcher
import app.vanshajpahwa.media3.service.download.SongExtras
import app.vanshajpahwa.media3.service.download.FlightHandlerImpl
import app.vanshajpahwa.domain.mediaservice.handler.OfflineMusic
import app.vanshajpahwa.domain.mediaservice.handler.FlightHandler
import android.app.Activity
import android.content.Context
import android.content.Context.BIND_AUTO_CREATE
import android.content.Intent
import android.content.ServiceConnection
import android.os.IBinder
import androidx.annotation.OptIn
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.Player
import androidx.media3.common.audio.SonicAudioProcessor
import androidx.media3.common.util.UnstableApi
import androidx.media3.database.DatabaseProvider
import androidx.media3.database.StandaloneDatabaseProvider
import androidx.media3.datasource.DataSource
import androidx.media3.datasource.DataSpec
import androidx.media3.datasource.DefaultDataSource
import androidx.media3.datasource.ResolvingDataSource
import androidx.media3.datasource.TransferListener
import androidx.media3.datasource.cache.CacheDataSource
import androidx.media3.datasource.cache.NoOpCacheEvictor
import androidx.media3.datasource.cache.SimpleCache
import androidx.media3.datasource.okhttp.OkHttpDataSource
import androidx.media3.exoplayer.DefaultLoadControl
import androidx.media3.exoplayer.DefaultLoadControl.DEFAULT_MAX_BUFFER_MS
import androidx.media3.exoplayer.DefaultLoadControl.DEFAULT_MIN_BUFFER_MS
import androidx.media3.exoplayer.DefaultRenderersFactory
import androidx.media3.exoplayer.LoadControl
import androidx.media3.exoplayer.audio.AudioSink
import androidx.media3.exoplayer.audio.DefaultAudioSink
import androidx.media3.exoplayer.audio.SilenceSkippingAudioProcessor
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.extractor.ExtractorsFactory
import androidx.media3.extractor.flac.FlacExtractor
import androidx.media3.extractor.mkv.MatroskaExtractor
import androidx.media3.extractor.mp4.FragmentedMp4Extractor
import androidx.media3.extractor.mp4.Mp4Extractor
import androidx.media3.extractor.text.DefaultSubtitleParserFactory
import androidx.media3.session.MediaLibraryService.MediaLibrarySession
import app.vanshajpahwa.common.Config.CANVAS_CACHE
import app.vanshajpahwa.common.Config.DOWNLOAD_CACHE
import app.vanshajpahwa.common.Config.MAIN_PLAYER
import app.vanshajpahwa.common.Config.PLAYER_CACHE
import app.vanshajpahwa.common.Config.SERVICE_SCOPE
import app.vanshajpahwa.common.MERGING_DATA_TYPE
import app.vanshajpahwa.domain.extension.now
import app.vanshajpahwa.domain.manager.DataStoreManager
import app.vanshajpahwa.domain.mediaservice.handler.DownloadHandler
import app.vanshajpahwa.domain.mediaservice.handler.MediaPlayerHandler
import app.vanshajpahwa.domain.mediaservice.player.MediaPlayerInterface
import app.vanshajpahwa.domain.repository.AlbumRepository
import app.vanshajpahwa.domain.repository.ArtistRepository
import app.vanshajpahwa.domain.repository.CacheRepository
import app.vanshajpahwa.domain.repository.HomeRepository
import app.vanshajpahwa.domain.repository.LocalPlaylistRepository
import app.vanshajpahwa.domain.repository.PlaylistRepository
import app.vanshajpahwa.domain.repository.SearchRepository
import app.vanshajpahwa.domain.repository.SongRepository
import app.vanshajpahwa.domain.repository.StreamRepository
import app.vanshajpahwa.logger.Logger
import app.vanshajpahwa.logger.SpeedLog
import app.vanshajpahwa.media3.BuildConfig
import app.vanshajpahwa.domain.mediaservice.SongFileSaver
import app.vanshajpahwa.media3.alexa.alexaModule
import app.vanshajpahwa.media3.file.SongFileSaverImpl
import app.vanshajpahwa.media3.cast.CastHandoffManager
import app.vanshajpahwa.media3.cast.CastStreamResolver
import app.vanshajpahwa.media3.exoplayer.CrossfadeExoPlayerAdapter
import app.vanshajpahwa.media3.exoplayer.SessionQueuePlayer
import app.vanshajpahwa.media3.extension.isFullyCached
import app.vanshajpahwa.media3.repository.CacheRepositoryImpl
import app.vanshajpahwa.media3.service.SimpleMediaService
import app.vanshajpahwa.media3.service.callback.SimpleMediaSessionCallback
import app.vanshajpahwa.media3.service.download.DownloadUtils
import app.vanshajpahwa.media3.service.mediasourcefactory.ConnectionRetryPolicy
import app.vanshajpahwa.media3.service.mediasourcefactory.MergingMediaSourceFactory
import app.vanshajpahwa.media3.service.mediasourcefactory.NoConnectionException
import app.vanshajpahwa.media3.utils.CoilBitmapLoader
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.lastOrNull
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import org.koin.android.ext.koin.androidApplication
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.loadKoinModules
import org.koin.core.qualifier.named
import org.koin.dsl.module
import app.vanshajpahwa.cast.initCast
import app.vanshajpahwa.cast.wrapWithCastPlayer
import java.net.Proxy
import kotlin.time.Duration.Companion.seconds

/**
 * Required repository first initialization
 */
@UnstableApi
private val mediaServiceModule =
    module {
        // Service
        // CoroutineScope for service
        single<CoroutineScope>(
            createdAtStart = true,
            qualifier = named(SERVICE_SCOPE),
        ) {
            CoroutineScope(Dispatchers.Main + SupervisorJob())
        }
        single<SongFileSaver> {
            SongFileSaverImpl(
                context = androidContext(),
                streams = get(),
                downloadCache = get<SimpleCache>(named(DOWNLOAD_CACHE)),
                playerCache = get<SimpleCache>(named(PLAYER_CACHE)),
            )
        }
        // Cache
        single<DatabaseProvider>(
            createdAtStart = true,
        ) {
            provideDatabaseProvider(androidContext())
        }
        // Player Cache
        single<SongCacheEvictor> {
            val limitMb =
                runBlocking {
                    val dataStoreManager = get<DataStoreManager>()
                    dataStoreManager.settleSongCacheLimit(isNewInstall(androidContext()))
                    dataStoreManager.maxSongCacheSize.first()
                }
            SongCacheEvictor(maxBytes = if (limitMb == -1) null else limitMb * 1024 * 1024L)
        }
        single<SimpleCache>(qualifier = named(PLAYER_CACHE), createdAtStart = true) {
            SimpleCache(androidContext().filesDir.resolve(PLAYER_CACHE_FOLDER), get<SongCacheEvictor>(), get<DatabaseProvider>())
        }
        // Download Cache
        single<SimpleCache>(qualifier = named(DOWNLOAD_CACHE), createdAtStart = true) {
            provideSimpleCache(
                context = androidContext(),
                cacheName = "download",
                databaseProvider = get<DatabaseProvider>(),
            )
        }
        // Spotify Canvas Cache
        single<SimpleCache>(qualifier = named(CANVAS_CACHE), createdAtStart = true) {
            provideSimpleCache(
                context = androidContext(),
                cacheName = "spotifyCanvas",
                databaseProvider = get<DatabaseProvider>(),
            )
        }
        single<NetworkWatcher>(createdAtStart = true) { NetworkWatcher(androidContext()) }
        single<SongExtras> {
            SongExtras(
                context = androidContext(),
                scope = CoroutineScope(Dispatchers.IO + SupervisorJob()),
                songs = get(),
                lyrics = get(),
                settings = get(),
                network = get(),
            )
        }
        // DownloadUtils
        single<DownloadHandler>(createdAtStart = true) {
            DownloadUtils(
                context = androidContext(),
                playerCache = get(named(PLAYER_CACHE)),
                downloadCache = get(named(DOWNLOAD_CACHE)),
                dataStoreManager = get(),
                databaseProvider = get(),
                streamRepository = get(),
                songRepository = get(),
                network = get(),
                extras = get(),
            )
        }
        single<FlightHandler>(createdAtStart = true) {
            FlightHandlerImpl(
                context = androidContext(),
                downloads = get<DownloadHandler>() as DownloadUtils,
                extras = get(),
                settings = get(),
                network = get(),
            )
        }
        // Main, so that it first runs once the app has started and WorkManager is ready.
        single(createdAtStart = true) { SpotifyImportRunner(androidContext(), get(), CoroutineScope(Dispatchers.Main + SupervisorJob())) }
        single<OfflineMusic>(createdAtStart = true) {
            OfflineMusicImpl(
                playerCache = get(named(PLAYER_CACHE)),
                evictor = get(),
                downloads = get(),
                networkWatcher = get(),
            )
        }

        // AudioAttributes
        single<AudioAttributes>(createdAtStart = true) {
            provideAudioAttributes()
        }

        single<MergingMediaSourceFactory>(createdAtStart = true) {
            provideMergingMediaSource(
                androidContext(),
                get(named(DOWNLOAD_CACHE)),
                get(named(PLAYER_CACHE)),
                get(),
                get(named(SERVICE_SCOPE)),
                get(),
                get(),
            )
        }

        single<DefaultRenderersFactory>(createdAtStart = true) {
            provideRendererFactory(androidContext())
        }

        // Player exposed for MediaSession + UI (video rendering via PlayerView/PlayerSurface).
        // The adapter's ForwardingPlayer (delegating to the active ExoPlayer) is wrapped with
        // app.vanshajpahwa.cast no-ops back to the same instance, so this is the
        // stable session-level player.
        single<Player>(qualifier = named(MAIN_PLAYER)) {
            val adapter = get<MediaPlayerInterface>() as CrossfadeExoPlayerAdapter
            initCast(androidContext())
            wrapWithCastPlayer(androidContext(), adapter.forwardingPlayer)
        }

        // CoilBitmapLoader
        single<CoilBitmapLoader>(createdAtStart = true) {
            provideCoilBitmapLoader(androidContext(), get(named(SERVICE_SCOPE)))
        }

        single<MediaPlayerInterface>(createdAtStart = true) {
            CrossfadeExoPlayerAdapter(
                context = androidContext(),
                coroutineScope = get(named(SERVICE_SCOPE)),
                dataStoreManager = get(),
                mediaSourceFactory = get(),
                audioAttributes = get(),
                streamRepository = get(),
                offlineMusic = get(),
            )
        }

        // Local ↔ Cast receiver handoff. No-op when wrapWithCastPlayer returned the plain
        // ForwardingPlayer (FOSS build or no GMS on the device).
        single<CastHandoffManager>(createdAtStart = true) {
            CastHandoffManager(
                adapter = get<MediaPlayerInterface>() as CrossfadeExoPlayerAdapter,
                sessionPlayer = get(qualifier = named(MAIN_PLAYER)),
                resolver = CastStreamResolver(get(), get()),
                coroutineScope = get(qualifier = named(SERVICE_SCOPE)),
            ).also { it.start() }
        }

        // The player the media session is built on: the main player, reporting the real queue.
        single<SessionQueuePlayer> {
            SessionQueuePlayer(get<Player>(named(MAIN_PLAYER)), get<MediaPlayerInterface>())
        }

        // MediaSession Callback for main player
        single<MediaLibrarySession.Callback>(createdAtStart = true) {
            SimpleMediaSessionCallback(
                androidApplication(),
                get<CoroutineScope>(named(SERVICE_SCOPE)),
                get<MediaPlayerHandler>(),
                get<SearchRepository>(),
                get<SongRepository>(),
                get<LocalPlaylistRepository>(),
                get<PlaylistRepository>(),
                get<HomeRepository>(),
                get<StreamRepository>(),
                get<AlbumRepository>(),
                get<ArtistRepository>(),
                get<DataStoreManager>(),
                get<SimpleCache>(named(PLAYER_CACHE)),
            )
        }

        single<CacheRepository>(createdAtStart = true) {
            CacheRepositoryImpl(
                playerCache = get(named(PLAYER_CACHE)),
                downloadCache = get(named(DOWNLOAD_CACHE)),
                canvasCache = get(named(CANVAS_CACHE)),
            )
        }
    }

@UnstableApi
private fun provideResolvingDataSourceFactory(
    cacheDataSourceFactory: CacheDataSource.Factory,
    downloadCache: SimpleCache,
    playerCache: SimpleCache,
    dataStoreManager: DataStoreManager,
    streamRepository: StreamRepository,
    coroutineScope: CoroutineScope,
    hasConnection: () -> Boolean,
): DataSource.Factory {
    val chunkLength = 10 * 512 * 1024L
    return ResolvingDataSource.Factory(cacheDataSourceFactory) { dataSpec ->
        // Files already on the device resolve to nothing: the URI is the stream. Every other item
        // here is a YouTube id that has to be exchanged for a playable URL, and running one of these
        // through that path would either throw on the missing id or rewrite a perfectly good
        // content:// URI into a googlevideo one. Caching is skipped too, since the bytes are local.
        val scheme = dataSpec.uri.scheme
        if (scheme == "content" || scheme == "file") {
            return@Factory dataSpec
        }
        val mediaId = dataSpec.key ?: error("No media id")
        Logger.w("Stream", mediaId)
        Logger.w("Stream", mediaId.startsWith(MERGING_DATA_TYPE.VIDEO).toString())
        if (downloadCache.isFullyCached(mediaId, dataSpec.position)) {
            // Only on the first chunk: the subrange below makes the resolver run once per
            // chunk, and updateFormat is a fire-and-forget youTube.player() call with no
            // in-flight dedup, so leaving it ungated would fan out one request per 5 MiB.
            if (dataSpec.position == 0L) {
                coroutineScope.launch(Dispatchers.IO) {
                    streamRepository.updateFormat(
                        if (mediaId.contains(MERGING_DATA_TYPE.VIDEO)) {
                            mediaId.removePrefix(MERGING_DATA_TYPE.VIDEO)
                        } else {
                            mediaId
                        },
                    )
                }
            }
            Logger.w("Stream", "Downloaded $mediaId")
            SpeedLog.mark("lookup_end", mediaId) { "src=download_cache pos=${dataSpec.position}" }
            return@Factory dataSpec.subrange(dataSpec.uriPositionOffset, chunkLength)
        }
        if (playerCache.isFullyCached(mediaId, dataSpec.position)) {
            // See the note above: once per track, not once per chunk.
            if (dataSpec.position == 0L) {
                coroutineScope.launch(Dispatchers.IO) {
                    streamRepository.updateFormat(
                        if (mediaId.contains(MERGING_DATA_TYPE.VIDEO)) {
                            mediaId.removePrefix(MERGING_DATA_TYPE.VIDEO)
                        } else {
                            mediaId
                        },
                    )
                }
            }
            Logger.w("Stream", "Cached $mediaId")
            // Every byte is on disk right now, so CacheDataSource can serve this chunk
            // without ever reaching upstream, and the bare media id is safe as the URI.
            //
            // It is only safe for ONE chunk though. A bare id has no scheme, so
            // DefaultDataSource routes it to FileDataSource, not to OkHttp — the failure
            // is FileNotFoundException (ERROR_CODE_IO_FILE_NOT_FOUND), which Media3 lists
            // as non-retriable and which CrossfadeExoPlayerAdapter does not recover from
            // either. Meanwhile CacheDataSource.read() walks span to span inside a single
            // open() without consulting this resolver again, so an unbounded DataSpec
            // would stake the whole remaining track on a snapshot taken here: one LRU
            // eviction (precache and downloads write to playerCache concurrently) or one
            // "clear cache" tap mid-song and playback dies with no way back.
            // Capping to chunkLength forces a re-check at every chunk boundary, so a
            // cache that shrinks under us falls back to resolving a real URL.
            SpeedLog.mark("lookup_end", mediaId) { "src=player_cache pos=${dataSpec.position}" }
            return@Factory dataSpec.subrange(dataSpec.uriPositionOffset, chunkLength)
        }
        var dataSpecReturn: DataSpec = dataSpec
        var resolved = false
        val speedStart = SpeedLog.now()
        SpeedLog.mark("lookup_start", mediaId) { "pos=${dataSpec.position}" }
        runBlocking(Dispatchers.IO) {
            if (mediaId.contains(MERGING_DATA_TYPE.VIDEO)) {
                val id = mediaId.removePrefix(MERGING_DATA_TYPE.VIDEO)
                streamRepository.getNewFormat(id).lastOrNull().also { stored ->
                    SpeedLog.mark("lookup_db", mediaId) {
                        "ms=${SpeedLog.now() - speedStart} stored=${if (stored?.videoUrl != null) 1 else 0} " +
                            "valid=${if (stored != null && stored.expiredTime > now()) 1 else 0}"
                    }
                }?.let {
                    val videoUrl = it.videoUrl
                    if (videoUrl != null && it.expiredTime > now()) {
                        Logger.d("Stream", videoUrl)
                        Logger.w("Stream", "Video from format")
                        val speedProbeStart = SpeedLog.now()
                        val is403Url = streamRepository.is403Url(videoUrl).firstOrNull() != false
                        SpeedLog.mark("lookup_probe", mediaId) { "ms=${SpeedLog.now() - speedProbeStart} ok=${if (is403Url) 0 else 1}" }
                        Logger.d("Stream", "is 403 $is403Url")
                        if (!is403Url) {
                            dataSpecReturn = dataSpec.withUri(videoUrl.toUri()).subrange(dataSpec.uriPositionOffset, chunkLength)
                            resolved = true
                            SpeedLog.mark("lookup_end", mediaId) {
                                "src=stored_url ms=${SpeedLog.now() - speedStart} pos=${dataSpec.position}"
                            }
                            return@runBlocking
                        }
                    }
                }
                streamRepository
                    .getStream(
                        dataStoreManager,
                        id,
                        isDownloading = false,
                        isVideo = true,
                    ).lastOrNull()
                    ?.let {
                        Logger.d("Stream", it)
                        Logger.w("Stream", "Video")
                        dataSpecReturn = dataSpec.withUri(it.toUri()).subrange(dataSpec.uriPositionOffset, chunkLength)
                        resolved = true
                        SpeedLog.mark("lookup_end", mediaId) { "src=fresh ms=${SpeedLog.now() - speedStart} pos=${dataSpec.position}" }
                    }
            } else {
                streamRepository.getNewFormat(mediaId).lastOrNull().also { stored ->
                    SpeedLog.mark("lookup_db", mediaId) {
                        "ms=${SpeedLog.now() - speedStart} stored=${if (stored?.audioUrl != null) 1 else 0} " +
                            "valid=${if (stored != null && stored.expiredTime > now()) 1 else 0}"
                    }
                }?.let {
                    val audioUrl = it.audioUrl
                    if (audioUrl != null && it.expiredTime > now()) {
                        Logger.d("Stream", audioUrl)
                        Logger.w("Stream", "Audio from format")
                        val speedProbeStart = SpeedLog.now()
                        val is403Url = streamRepository.is403Url(audioUrl).firstOrNull() != false
                        SpeedLog.mark("lookup_probe", mediaId) { "ms=${SpeedLog.now() - speedProbeStart} ok=${if (is403Url) 0 else 1}" }
                        Logger.d("Stream", "is 403 $is403Url")
                        if (!is403Url) {
                            dataSpecReturn = dataSpec.withUri(audioUrl.toUri()).subrange(dataSpec.uriPositionOffset, chunkLength)
                            resolved = true
                            SpeedLog.mark("lookup_end", mediaId) {
                                "src=stored_url ms=${SpeedLog.now() - speedStart} pos=${dataSpec.position}"
                            }
                            return@runBlocking
                        }
                    }
                }
                streamRepository
                    .getStream(
                        dataStoreManager,
                        mediaId,
                        isDownloading = false,
                        isVideo = false,
                    ).lastOrNull()
                    ?.let {
                        Logger.d("Stream", it)
                        Logger.w("Stream", "Audio")
                        dataSpecReturn = dataSpec.withUri(it.toUri()).subrange(dataSpec.uriPositionOffset, chunkLength)
                        resolved = true
                        SpeedLog.mark("lookup_end", mediaId) { "src=fresh ms=${SpeedLog.now() - speedStart} pos=${dataSpec.position}" }
                    }
            }
        }
        if (!resolved) {
            SpeedLog.mark("lookup_end", mediaId) { "src=fail ms=${SpeedLog.now() - speedStart} pos=${dataSpec.position}" }
            Logger.e("Stream", "Failed to resolve stream URL for $mediaId")
            if (!hasConnection()) throw NoConnectionException(mediaId)
            throw java.io.IOException("Failed to resolve stream URL for $mediaId")
        }
        return@Factory dataSpecReturn
    }
}

@UnstableApi
private fun provideExtractorFactory(): ExtractorsFactory =
    ExtractorsFactory {
        arrayOf(
            FlacExtractor(
                FlacExtractor.FLAG_DISABLE_ID3_METADATA,
            ),
            MatroskaExtractor(
                DefaultSubtitleParserFactory(),
            ),
            FragmentedMp4Extractor(
                DefaultSubtitleParserFactory(),
            ),
            Mp4Extractor(
                DefaultSubtitleParserFactory(),
            ),
        )
    }

@UnstableApi
private fun provideMediaSourceFactory(
    context: Context,
    downloadCache: SimpleCache,
    playerCache: SimpleCache,
    streamRepository: StreamRepository,
    dataStoreManager: DataStoreManager,
    coroutineScope: CoroutineScope,
    networkWatcher: NetworkWatcher,
): DefaultMediaSourceFactory =
    DefaultMediaSourceFactory(
        provideResolvingDataSourceFactory(
            provideCacheDataSource(
                downloadCache,
                playerCache,
                context,
                dataStoreManager.getJVMProxy()?.let {
                    Proxy(
                        when (it.type) {
                            DataStoreManager.ProxyType.PROXY_TYPE_HTTP -> Proxy.Type.HTTP
                            DataStoreManager.ProxyType.PROXY_TYPE_SOCKS -> Proxy.Type.SOCKS
                        },
                        java.net.InetSocketAddress(it.host, it.port),
                    )
                },
            ),
            downloadCache,
            playerCache,
            dataStoreManager,
            streamRepository,
            coroutineScope,
            // Behind a proxy a direct probe says nothing, so only the phone's own state counts.
            hasConnection = {
                if (dataStoreManager.getJVMProxy() != null) {
                    networkWatcher.kind.value != NetworkKind.None
                } else {
                    networkWatcher.isInternetReachable()
                }
            },
        ),
        provideExtractorFactory(),
    ).setLoadErrorHandlingPolicy(ConnectionRetryPolicy())

@OptIn(UnstableApi::class)
private fun provideMergingMediaSource(
    context: Context,
    downloadCache: SimpleCache,
    playerCache: SimpleCache,
    streamRepository: StreamRepository,
    coroutineScope: CoroutineScope,
    dataStoreManager: DataStoreManager,
    networkWatcher: NetworkWatcher,
): MergingMediaSourceFactory =
    MergingMediaSourceFactory(
        provideMediaSourceFactory(
            context,
            downloadCache,
            playerCache,
            streamRepository,
            dataStoreManager,
            coroutineScope,
            networkWatcher,
        ),
        dataStoreManager,
        coroutineScope,
        canLoadVideo = { videoId ->
            val key = MERGING_DATA_TYPE.VIDEO + videoId
            networkWatcher.kind.value != NetworkKind.None || downloadCache.isFullyCached(key, 0) || playerCache.isFullyCached(key, 0)
        },
    )

@UnstableApi
private fun provideRendererFactory(context: Context): DefaultRenderersFactory =
    object : DefaultRenderersFactory(context) {
        override fun buildAudioSink(
            context: Context,
            enableFloatOutput: Boolean,
            enableAudioTrackPlaybackParams: Boolean,
        ): AudioSink =
            DefaultAudioSink
                .Builder(context)
                .setEnableFloatOutput(enableFloatOutput)
                .setEnableAudioTrackPlaybackParams(enableAudioTrackPlaybackParams)
                .setAudioProcessorChain(
                    DefaultAudioSink.DefaultAudioProcessorChain(
                        emptyArray(),
                        SilenceSkippingAudioProcessor(
                            2_000_000,
                            (20_000 / 2_000_000).toFloat(),
                            2_000_000,
                            0,
                            256,
                        ),
                        SonicAudioProcessor(),
                    ),
                ).build()
    }

@UnstableApi
private fun provideCacheDataSource(
    downloadCache: SimpleCache,
    playerCache: SimpleCache,
    context: Context,
    proxy: Proxy? = null,
): CacheDataSource.Factory =
    CacheDataSource
        .Factory()
        .setCache(downloadCache)
        .setUpstreamDataSourceFactory(
            CacheDataSource
                .Factory()
                .setCache(playerCache)
                .setUpstreamDataSourceFactory(
                    DefaultDataSource
                        .Factory(
                            context,
                            OkHttpDataSource.Factory(
                                OkHttpClient
                                    .Builder()
                                    .connectTimeout(30.seconds)
                                    .readTimeout(30.seconds)
                                    .proxy(
                                        proxy,
                                    ).addInterceptor(
                                        HttpLoggingInterceptor()
                                            .apply {
                                                level = HttpLoggingInterceptor.Level.HEADERS
                                            },
                                    ).build(),
                            ).apply { if (SpeedLog.enabled) setTransferListener(SpeedTransferListener) },
                        ),
                ),
        ).setCacheWriteDataSinkFactory(null)
        .setFlags(CacheDataSource.FLAG_IGNORE_CACHE_ON_ERROR)

/**
 * Marks when the media request is sent and when its response arrives, for the tap to sound timing
 * log. Silent per read on purpose: bytes arrive in a loop that runs for the whole song.
 */
@UnstableApi
private object SpeedTransferListener : TransferListener {
    override fun onTransferInitializing(
        source: DataSource,
        dataSpec: DataSpec,
        isNetwork: Boolean,
    ) {
        SpeedLog.mark("net_open", dataSpec.key) { "pos=${dataSpec.position}" }
    }

    override fun onTransferStart(
        source: DataSource,
        dataSpec: DataSpec,
        isNetwork: Boolean,
    ) {
        SpeedLog.mark("net_first_byte", dataSpec.key) { "pos=${dataSpec.position}" }
    }

    override fun onBytesTransferred(
        source: DataSource,
        dataSpec: DataSpec,
        isNetwork: Boolean,
        bytesTransferred: Int,
    ) = Unit

    override fun onTransferEnd(
        source: DataSource,
        dataSpec: DataSpec,
        isNetwork: Boolean,
    ) = Unit
}

@UnstableApi
private fun provideLoadControl(): LoadControl =
    DefaultLoadControl
        .Builder()
        .setBufferDurationsMs(
            DEFAULT_MIN_BUFFER_MS * 4,
            DEFAULT_MAX_BUFFER_MS * 4,
            // bufferForPlaybackMs=
            0,
            // bufferForPlaybackAfterRebufferMs=
            0,
        ).build()

@UnstableApi
private fun provideAudioAttributes(): AudioAttributes =
    AudioAttributes
        .Builder()
        .setContentType(C.AUDIO_CONTENT_TYPE_MUSIC)
        .setUsage(C.USAGE_MEDIA)
        .build()

@UnstableApi
private fun provideDatabaseProvider(context: Context) = StandaloneDatabaseProvider(context)

private const val PLAYER_CACHE_FOLDER = "exoplayer"

/**
 * True only on the first start of a fresh install: the package has never been updated and the
 * played songs folder does not exist yet. Anything unclear counts as an existing user, whose
 * settings must stay as they are.
 */
private fun isNewInstall(context: Context): Boolean =
    runCatching {
        val info = context.packageManager.getPackageInfo(context.packageName, 0)
        info.firstInstallTime == info.lastUpdateTime && !context.filesDir.resolve(PLAYER_CACHE_FOLDER).exists()
    }.getOrDefault(false)

@UnstableApi
private fun provideSimpleCache(
    context: Context,
    cacheName: String,
    databaseProvider: DatabaseProvider,
) = SimpleCache(context.filesDir.resolve(cacheName), NoOpCacheEvictor(), databaseProvider)

@UnstableApi
private fun provideCoilBitmapLoader(
    context: Context,
    coroutineScope: CoroutineScope,
): CoilBitmapLoader = CoilBitmapLoader(context, coroutineScope)

@OptIn(UnstableApi::class)
fun loadMediaService() {
    loadKoinModules(if (BuildConfig.ALEXA_MODE) listOf(mediaServiceModule, alexaModule) else listOf(mediaServiceModule))
}

@OptIn(UnstableApi::class)
fun startService(
    context: Context,
    serviceConnection: ServiceConnection,
) {
    val intent = Intent(context, SimpleMediaService::class.java)
    try {
        context.startService(intent)
    } catch (e: IllegalStateException) {
        // BackgroundServiceStartNotAllowedException (Android 12+)
        ContextCompat.startForegroundService(context, intent)
    }
    context.bindService(intent, serviceConnection, BIND_AUTO_CREATE)
    Logger.d("Service", "Service started")
}

@OptIn(UnstableApi::class)
fun stopService(context: Context) {
    context.stopService(Intent(context, SimpleMediaService::class.java))
}

@OptIn(UnstableApi::class)
fun setServiceActivitySession(
    context: Context,
    cls: Class<out Activity>,
    musicService: IBinder?,
) {
    (musicService as? SimpleMediaService.MusicBinder)?.setActivitySession(context, cls)
}