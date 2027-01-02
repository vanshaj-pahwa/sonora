package app.vanshajpahwa.sonora.viewModel

import androidx.lifecycle.viewModelScope
import app.vanshajpahwa.common.Config
import app.vanshajpahwa.common.SELECTED_LANGUAGE
import app.vanshajpahwa.common.SUPPORTED_LANGUAGE
import app.vanshajpahwa.domain.data.entities.ArtistEntity
import app.vanshajpahwa.domain.data.entities.SongEntity
import app.vanshajpahwa.domain.data.player.GenericMediaItem
import app.vanshajpahwa.domain.data.model.browse.album.Track
import app.vanshajpahwa.domain.extension.now
import app.vanshajpahwa.domain.data.model.home.HomeItem
import app.vanshajpahwa.domain.data.model.mood.Mood
import app.vanshajpahwa.domain.manager.DataStoreManager
import app.vanshajpahwa.domain.manager.DataStoreManager.Values.TRUE
import app.vanshajpahwa.domain.manager.YouTubeSession
import app.vanshajpahwa.domain.mediaservice.handler.PlayerEvent
import app.vanshajpahwa.domain.mediaservice.handler.PlaylistType
import app.vanshajpahwa.domain.mediaservice.handler.QueueData
import app.vanshajpahwa.domain.repository.AccountHistoryRepository
import app.vanshajpahwa.domain.repository.ArtistRepository
import app.vanshajpahwa.domain.repository.HomeRepository
import app.vanshajpahwa.domain.repository.PlaylistRepository
import app.vanshajpahwa.domain.repository.SongRepository
import app.vanshajpahwa.domain.utils.fillSpeedDial
import app.vanshajpahwa.domain.utils.toArrayListTrack
import app.vanshajpahwa.domain.utils.toTrack
import app.vanshajpahwa.domain.utils.Resource
import app.vanshajpahwa.logger.Logger
import app.vanshajpahwa.sonora.viewModel.base.BaseViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.lastOrNull
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlin.time.Clock
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Instant
import app.vanshajpahwa.sonora.resources.Res
import app.vanshajpahwa.sonora.resources.music_video
import app.vanshajpahwa.sonora.resources.new_release
import app.vanshajpahwa.sonora.resources.song
import app.vanshajpahwa.sonora.resources.view_count
import org.koin.core.component.inject

private const val TAG = "HomeViewModel"

/**
 * How long each recommendation shelf stays on screen before the next one takes its place.
 *
 * Ten seconds rather than five: a row that swaps every five is still moving while the user is
 * reading the three titles on it, and worse, it can change under a finger already on its way to a
 * card.
 */
private const val SHELF_ROTATION_MS = 10_000L

@OptIn(FlowPreview::class)
/** Three pages of the 3x3 Speed dial grid. */
private const val SPEED_DIAL_COUNT = 27

private const val ACCOUNT_HISTORY_WAIT_MS = 1_500L

private const val TOP_ARTIST_LIMIT = 10

// Share of a play credited to a featured (not first listed) artist.
private const val FEATURED_ARTIST_WEIGHT = 0.25

/** With fewer Speed dial songs than this, Home shows its starter layout under Speed dial. */
const val SPEED_DIAL_MIN_SONGS = 3

/** A 2x2 collage. */
private const val DOWNLOADED_COVER_COUNT = 4

private const val HISTORY_MOST_PLAYED = 1
private const val HISTORY_LIKED = 2
private const val HISTORY_RECENT = 4
private const val HISTORY_ALL = HISTORY_MOST_PLAYED or HISTORY_LIKED or HISTORY_RECENT

/** How old the feed on Home may get before coming back to it reads a newer one. */
private val FEED_MAX_AGE = 30.minutes

class HomeViewModel(
    private val dataStoreManager: DataStoreManager,
    private val homeRepository: HomeRepository,
    private val songRepository: SongRepository,
    private val artistRepository: ArtistRepository,
    private val moodArtworkStore: MoodArtworkStore,
    private val remoteFeedHealth: RemoteFeedHealth,
    private val accountHistory: AccountHistoryRepository,
) : BaseViewModel() {
    // Same store Search uses, so the mood and genre tiles here are already warm if Search was open.
    val moodArtwork: StateFlow<Map<String, String>> get() = moodArtworkStore.artwork

    fun loadMoodArtwork(params: String) = moodArtworkStore.load(params)

    /**
     * Artists to show on Home: the ones the user follows, topped up from everything else in the
     * library so the row is not empty for someone who has never pressed follow.
     */
    private val _topArtists: MutableStateFlow<List<ArtistEntity>> = MutableStateFlow(emptyList())
    val topArtists: StateFlow<List<ArtistEntity>> = _topArtists

    // Plays per top artist, keyed by channel id, for the line under each name.
    private val _topArtistPlays = MutableStateFlow<Map<String, Int>>(emptyMap())
    val topArtistPlays: StateFlow<Map<String, Int>> = _topArtistPlays
    // Local listening data. All three queries already existed end to end and were only ever read by
    // a Library sub page, so Home showed nothing the user had actually listened to. These are what
    // let the first screen render instantly and work with no network.
    private val _mostPlayed: MutableStateFlow<List<SongEntity>> = MutableStateFlow(emptyList())
    val mostPlayed: StateFlow<List<SongEntity>> = _mostPlayed

    /**
     * The songs behind Speed dial, most played and recently played taken in turn.
     *
     * The order is fixed once chosen and only re-picked when a song drops out of the pool or the pool
     * grows into an unfilled slot. Play time ticks while a song plays, so ordering live by it would
     * shuffle tiles under the user's finger mid-listen.
     *
     * Places this phone's songs leave empty hold songs from the account's listening history.
     */
    private val _speedDial: MutableStateFlow<List<SongEntity>> = MutableStateFlow(emptyList())
    val speedDial: StateFlow<List<SongEntity>> = _speedDial
    private var speedDialIds: List<String> = emptyList()

    // Speed dial songs that come from this phone. The rest of Home goes by these alone.
    private val ownSpeedDialCount = MutableStateFlow(0)
    val hasOwnSpeedDial: StateFlow<Boolean> =
        ownSpeedDialCount
            .map { it >= SPEED_DIAL_MIN_SONGS }
            .stateIn(viewModelScope, SharingStarted.Eagerly, false)

    /** The account's songs on Speed dial. They show without a connection too. */
    private val _accountSpeedDialIds = MutableStateFlow<Set<String>>(emptySet())
    val accountSpeedDialIds: StateFlow<Set<String>> = _accountSpeedDialIds

    private fun refreshSpeedDial(
        pool: List<SongEntity>,
        account: List<Track>,
    ) {
        val unique = pool.distinctBy { it.videoId }
        // The count is part of the validity test, not just whether the ids still resolve. The source
        // flows start empty and fill one by one, and a pick taken from an early, short pool would
        // otherwise stay short for the whole visit.
        val wanted = minOf(SPEED_DIAL_COUNT, unique.size)
        val stillValid =
            speedDialIds.size == wanted && speedDialIds.all { id -> unique.any { it.videoId == id } }
        if (!stillValid) {
            speedDialIds = unique.take(wanted).map { it.videoId }
        }
        val own = speedDialIds.mapNotNull { id -> unique.firstOrNull { it.videoId == id } }
        val filled = fillSpeedDial(own, account, SPEED_DIAL_COUNT)
        ownSpeedDialCount.value = own.size
        _accountSpeedDialIds.value = filled.drop(own.size).mapTo(mutableSetOf()) { it.videoId }
        _speedDial.value = filled
    }

    private var accountHistoryJob: Job? = null

    /** Reads the account's history when this phone's songs leave places on Speed dial empty. */
    private fun loadAccountHistory() {
        accountHistoryJob?.cancel()
        accountHistoryJob =
            viewModelScope.launch {
                // Starting the app and signing in each ask for Home several times in a row.
                delay(ACCOUNT_HISTORY_WAIT_MS)
                historyAnswered.first { it == HISTORY_ALL }
                if (ownSpeedDialCount.value < SPEED_DIAL_COUNT) accountHistory.refresh()
            }
    }

    private val _liked: MutableStateFlow<List<SongEntity>> = MutableStateFlow(emptyList())
    val liked: StateFlow<List<SongEntity>> = _liked

    private val _downloaded: MutableStateFlow<List<SongEntity>> = MutableStateFlow(emptyList())
    val downloaded: StateFlow<List<SongEntity>> = _downloaded

    /**
     * Covers of the newest downloads, newest first, for the Downloaded tile's collage.
     *
     * Each cover once: an album downloaded whole puts the same cover on every one of its songs, and
     * four copies of it would make a collage of one picture.
     */
    val downloadedCovers: StateFlow<List<String>> =
        _downloaded
            .map { songs ->
                songs
                    .sortedByDescending { it.downloadedAt ?: Config.REMOVED_SONG_DATE_TIME }
                    .mapNotNull { song -> song.thumbnails?.takeIf { it.isNotBlank() } }
                    .distinct()
                    .take(DOWNLOADED_COVER_COUNT)
            }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    /**
     * Recently added songs, newest first (the DAO orders getAllSongs by inLibrary DESC).
     *
     * Capped at 50 because this only feeds a count on a shortcut tile and the head of the list for
     * the resume card. The screen behind the tile does its own, unbounded query.
     */
    private val _recent: MutableStateFlow<List<SongEntity>> = MutableStateFlow(emptyList())
    val recent: StateFlow<List<SongEntity>> = _recent

    // One bit per history query, set when it first answers, so an empty library can be told from
    // one that has not been read yet.
    private val historyAnswered = MutableStateFlow(0)

    /**
     * True once the library has been read and holds fewer than [SPEED_DIAL_MIN_SONGS] songs for
     * Speed dial.
     *
     * Home then shows its starter layout: shortcut tiles in place of the Recently played row and
     * the Downloaded card, and the top of the region's chart so there is music to tap while the
     * history is this short.
     */
    private val _lowHistory = MutableStateFlow(false)
    val lowHistory: StateFlow<Boolean> = _lowHistory

    /** The sections for the artists picked on first run, offered while [lowHistory] holds. */
    val picks =
        HomePicksController(
            host = this,
            dataStoreManager = dataStoreManager,
            artistRepository = artistRepository,
            songRepository = songRepository,
            retries = remoteFeedHealth.retries,
            lowHistory = lowHistory,
        )

    private val playlistRepository: PlaylistRepository by inject()

    // The region's main chart for the starter layout. Null until it has loaded, and after a
    // request that failed or came back empty.
    private val _topChart: MutableStateFlow<ChartTopTracks?> = MutableStateFlow(null)
    val topChart: StateFlow<ChartTopTracks?> = _topChart
    private var topChartJob: Job? = null

    private fun loadTopChart(region: String) {
        if (_topChart.value?.region == region) return
        topChartJob?.cancel()
        topChartJob =
            viewModelScope.launch {
                _topChart.value =
                    loadChartTopTracks(
                        homeRepository = homeRepository,
                        playlistRepository = playlistRepository,
                        region = region,
                        viewString = getString(Res.string.view_count),
                    )
            }
    }

    /** Plays the starter layout's chart from [index], with the rest of the chart queued behind it. */
    fun playTopChart(index: Int) {
        val chart = _topChart.value ?: return
        playChartTracks(chart, index)
    }

    private fun observeTopChart() {
        viewModelScope.launch {
            combine(_lowHistory, dataStoreManager.location) { low, location ->
                if (low) supportedChartRegion(location) else null
            }.distinctUntilChanged()
                .collect { region -> if (region != null) loadTopChart(region) }
        }
    }

    /**
     * The track the resume card offers.
     *
     * Driven by the saved playback position, not by the library list. Two things were wrong with
     * reading the head of [recent]: `getAllSongs` is a suspend DAO query the repository wraps in
     * `flow { emit(...) }`, so it emits once and never again, leaving the card frozen on whatever was
     * newest when Home first composed; and "newest row in the library" is not the same idea as "what
     * you were listening to", so it could name a track the user never actually played last.
     *
     * `recentMediaId` is written by the player as playback moves, and `getSongAsFlow` is a real Room
     * Flow, so this now tracks reality and updates live.
     */
    @OptIn(ExperimentalCoroutinesApi::class)
    val resumeSong: StateFlow<SongEntity?> =
        combine(
            dataStoreManager.recentMediaId,
            songRepository.getRecentSongsAsFlow(1),
        ) { savedId, newest ->
            // recentMediaId is only ever written when the "save recent song and queue" setting is on,
            // and that setting is off by default. Reading it alone therefore gave a card that could
            // never appear on a default install, which is exactly what happened. The newest track in
            // the library is the honest fallback: it is what the user last played, just without an
            // exact position to resume from.
            savedId.takeIf { it.isNotBlank() } ?: newest.firstOrNull()?.videoId
        }.distinctUntilChanged()
            .flatMapLatest { id ->
                if (id.isNullOrBlank()) flowOf(null) else songRepository.getSongAsFlow(id)
            }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    /**
     * A "More like X" shelf.
     *
     * Seeded from local listening rather than the remote feed, so the shelves follow what the user
     * actually plays. [seedChannelId] is set only on the artist shelf, and it is what lets the full
     * list screen re-run the same artist radio instead of a song's related list.
     */
    data class HomeRecommendation(
        val seedName: String,
        val seedVideoId: String,
        val seedChannelId: String? = null,
        val tracks: List<Track> = emptyList(),
    )

    private val _recommendations: MutableStateFlow<List<HomeRecommendation>> = MutableStateFlow(emptyList())
    val recommendations: StateFlow<List<HomeRecommendation>> = _recommendations

    private val _shelfIndex: MutableStateFlow<Int> = MutableStateFlow(0)

    /**
     * The one recommendation shelf on screen right now.
     *
     * Four stacked "More like" rows pushed the actual feed off the bottom of Home and read as
     * repetition, since they share a card style and differ only by heading. Showing one and cycling
     * keeps every seed reachable without spending four screens on them.
     *
     * The modulo is against the current list size rather than a stored maximum, so the index stays
     * valid when shelves finish loading at different times and the list grows underneath it.
     */
    val visibleShelf: StateFlow<HomeRecommendation?> =
        combine(_recommendations, _shelfIndex) { shelves, index ->
            if (shelves.isEmpty()) null else shelves[index % shelves.size]
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    private fun rotateShelves() {
        viewModelScope.launch {
            while (true) {
                delay(SHELF_ROTATION_MS)
                // Nothing to rotate through with one shelf, and advancing the index anyway would
                // restart its animation for no visible change.
                if (_recommendations.value.size > 1) {
                    _shelfIndex.update { it + 1 }
                }
            }
        }
    }

    /** How many song shelves to build. Each one costs a network round trip on Home. */
    private val songShelfCount = 3

    /**
     * Rebuilds every shelf from the current library.
     *
     * The artist shelf uses the artist's own radio, not the related list of one of their songs. That
     * distinction is the whole reason it can coexist with the song shelves: seeding it from a track
     * the user already has would return a list nearly identical to that track's own shelf.
     *
     * Every shelf is fetched in its own coroutine and its own runCatching. That is not defensive
     * habit, it is the fix for a real failure: these repository flows are written as
     * `flow { runCatching { api().onSuccess { emit() }.onFailure { emit() } } }`, so when the call
     * itself throws rather than returning a failed Result, the flow completes having emitted
     * nothing. `first()` on an empty flow throws, and because the shelves were built in one
     * sequential loop that exception killed the coroutine and every shelf still queued behind it.
     * One bad response left a single shelf on screen and no error anywhere.
     */
    private suspend fun buildRecommendations() = coroutineScope {
                val library = (_mostPlayed.value + _liked.value).distinctBy { it.videoId }
                if (library.isEmpty()) return@coroutineScope
                val topArtist = _topArtists.value.firstOrNull()

                val artistShelf =
                    async {
                        runCatching {
                            val artist = topArtist ?: return@runCatching null
                            val radio =
                                artistRepository
                                    .getArtistData(artist.channelId)
                                    .firstOrNull()
                                    ?.data
                                    ?.radioId ?: return@runCatching null
                            val tracks =
                                songRepository
                                    .getRadioFromEndpoint(radio)
                                    .firstOrNull()
                                    ?.data
                                    ?.first
                                    .orEmpty()
                            if (tracks.isEmpty()) {
                                null
                            } else {
                                HomeRecommendation(
                                    seedName = artist.name,
                                    seedVideoId = tracks.first().videoId,
                                    seedChannelId = artist.channelId,
                                    tracks = tracks,
                                )
                            }
                        }.onFailure { Logger.w(TAG, "Artist shelf failed: ${it.message}") }
                            .getOrNull()
                    }

                val songShelves =
                    library.take(songShelfCount).map { song ->
                        async {
                            runCatching {
                                val tracks =
                                    songRepository
                                        .getRelatedData(song.videoId)
                                        .firstOrNull()
                                        ?.data
                                        ?.first
                                        .orEmpty()
                                if (tracks.isEmpty()) {
                                    null
                                } else {
                                    HomeRecommendation(
                                        seedName = song.title,
                                        seedVideoId = song.videoId,
                                        tracks = tracks,
                                    )
                                }
                            }.onFailure { Logger.w(TAG, "Shelf for ${song.title} failed: ${it.message}") }
                                .getOrNull()
                        }
                    }

                // Artist first, then songs in library order, so the row order is stable between
                // launches instead of following whichever request happened to answer first.
                _recommendations.value =
                    (listOf(artistShelf) + songShelves)
                        .awaitAll()
                        .filterNotNull()
    }

    /** Plays a track from one of the recommendation shelves, queueing that whole shelf behind it. */
    fun playRecommendation(
        videoId: String,
        shelf: List<Track>,
    ) {
        val track = shelf.find { it.videoId == videoId } ?: return
        setQueueData(
            QueueData.Data(
                listTracks = ArrayList(shelf),
                firstPlayedTrack = track,
                playlistId = null,
                playlistName = "More like ${track.title}",
                playlistType = PlaylistType.RADIO,
                continuation = null,
            ),
        )
        loadMediaItem(
            track,
            Config.PLAYLIST_CLICK,
            shelf.indexOf(track).coerceAtLeast(0),
        )
    }

    /**
     * Saved playback position for [resumeSong], in milliseconds.
     *
     * Same source the player itself restores from, so the card, the time it shows and the point it
     * resumes at can never disagree with each other.
     */
    val resumePositionMs: StateFlow<Long> =
        dataStoreManager.recentPosition
            .map { it.toLongOrNull() ?: 0L }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0L)

    /**
     * True once the user has actually started playing something in this run of the app.
     *
     * This is the resume card's visibility switch, and it is deliberately NOT "is a track loaded".
     * That was the first attempt and it made the card unreachable: with save-and-restore enabled the
     * app rebuilds the previous queue at launch, so an item is loaded from the first frame and the
     * card hid itself permanently.
     *
     * Latching on the first play instead gives the behaviour the card is named after. Reopen the app
     * cold and it is there, offering the track you left and the time remaining. Press play on
     * anything and it retires for the session. It never toggles back on a pause, so it cannot flicker
     * against a mini player that is still on screen.
     */
    private val _hasPlayedThisSession: MutableStateFlow<Boolean> = MutableStateFlow(false)
    val hasPlayedThisSession: StateFlow<Boolean> = _hasPlayedThisSession

    private fun observePlaybackStart() {
        viewModelScope.launch {
            mediaPlayerHandler.controlState.collect { state ->
                if (state.isPlaying) _hasPlayedThisSession.value = true
            }
        }
        // A loaded track retires the card too, not only a playing one.
        //
        // The mini player appears as soon as a track is loaded, playing or not. Keying the card
        // purely on "has played" meant a restored-but-paused session showed both at once: the card
        // offering to resume the very track the mini player was already sitting on, saying the same
        // thing twice in one screen.
        //
        // Still monotonic, so the original flicker concern does not return: this only ever moves
        // from false to true, and a pause can never bring the card back mid session.
        viewModelScope.launch {
            mediaPlayerHandler.nowPlaying.collect { item ->
                if (item != null) _hasPlayedThisSession.value = true
            }
        }
    }

    /**
     * Resumes the card's track.
     *
     * Starts it directly rather than through `mayBeRestoreQueue()`. That restore loads the song
     * paused, and does nothing at all when the saved song is missing from the database, so a tap on a
     * card whose whole job is to start music could leave the app silent.
     */
    fun resumePlayback() {
        viewModelScope.launch {
            val song = resumeSong.value ?: return@launch
            when (
                resumeAction(
                    resumeVideoId = song.videoId,
                    loadedMediaId = mediaPlayerHandler.nowPlaying.value?.mediaId,
                    isPlaying = mediaPlayerHandler.controlState.value.isPlaying,
                )
            ) {
                ResumeAction.Play -> mediaPlayerHandler.onPlayerEvent(PlayerEvent.PlayPause)
                ResumeAction.Nothing -> Unit
                ResumeAction.Load -> playLocal(song.videoId, HomeLocalSection.Resume)
            }
        }
    }

    private fun observeLocalLibrary() {
        rotateShelves()
        observePlaybackStart()
        observeTopChart()
        viewModelScope.launch {
            songRepository.getMostPlayedSongs().collectLatest { songs ->
                _mostPlayed.value = songs.sortedByDescending { it.totalPlayTime }
                historyAnswered.update { it or HISTORY_MOST_PLAYED }
            }
        }
        viewModelScope.launch {
            songRepository.getLikedSongs().collectLatest { songs ->
                _liked.value = songs
                historyAnswered.update { it or HISTORY_LIKED }
            }
        }
        viewModelScope.launch {
            songRepository.getDownloadedSongs().collectLatest { songs ->
                _downloaded.value = songs ?: emptyList()
            }
        }
        viewModelScope.launch {
            // Plays, not stored rows. Opening an album writes all of its tracks to the song table,
            // so counting rows here reported an album browsed once as songs recently listened to.
            songRepository.getRecentSongsAsFlow(50).collectLatest { songs ->
                _recent.value = songs
                historyAnswered.update { it or HISTORY_RECENT }
            }
        }
        viewModelScope.launch {
            // Waits for real content before asking YouTube for anything: on a fresh install both
            // lists are empty and there is nothing to be "more like".
            combine(_mostPlayed, _recent, _liked, historyAnswered, accountHistory.songs) { played, recent, liked, answered, account ->
                // Alternating keeps both the long term favourites and what was on yesterday near the
                // top. Liked songs top it up on a fresh install where little has been played yet.
                Triple(interleave(played, recent) + liked, answered == HISTORY_ALL, account)
            }.collect { (pool, answered, account) ->
                // Not before the phone's own songs are known, which would move the tiles around.
                refreshSpeedDial(pool, if (answered) account else emptyList())
                _lowHistory.value = answered && ownSpeedDialCount.value < SPEED_DIAL_MIN_SONGS
            }
        }
        viewModelScope.launch {
            combine(_mostPlayed, _liked, _topArtists) { played, liked, artists ->
                // Keyed on the seeds themselves, not just the first one. The old key was the first
                // video id, so it stopped changing after the very first song arrived and later
                // emissions still restarted the fetch without ever being recognised as different.
                val songSeeds =
                    (played + liked)
                        .distinctBy { it.videoId }
                        .take(songShelfCount)
                        .map { it.videoId }
                songSeeds to artists.firstOrNull()?.channelId
            }.distinctUntilChanged()
                // The database and the artist query each emit several times while they settle after
                // launch. Without this the build was cancelled and restarted on every one of those
                // emissions, and the only result that ever reached the screen came from an early run
                // that finished while the library still held a single song and no artists at all.
                .debounce(700)
                .collectLatest { (songSeeds, _) ->
                    if (songSeeds.isNotEmpty()) buildRecommendations()
                }
        }
        viewModelScope.launch {
            combine(_mostPlayed, artistRepository.getFollowedArtists()) { played, followed -> played to followed }
                .debounce(500)
                .collectLatest { (played, followed) ->
                    val ranked = rankTopArtists(played, followed)
                    _topArtists.value = ranked.map { it.first }
                    _topArtistPlays.value = ranked.associate { it.first.channelId to it.second }
                }
        }
    }

    /**
     * Artists ranked by what was actually played, up to [TOP_ARTIST_LIMIT]: the [tallyTopArtists]
     * ranking with each artist resolved to a stored row. Followed artists only fill the row when
     * plays name too few.
     *
     * Returns each artist with the number of plays of songs they lead.
     */
    private suspend fun rankTopArtists(
        played: List<SongEntity>,
        followed: List<ArtistEntity>,
    ): List<Pair<ArtistEntity, Int>> {
        val ranked =
            tallyTopArtists(played)
                .map { tally -> resolveArtist(tally.name, tally.ids) to tally.leadPlays }
        if (ranked.size >= TOP_ARTIST_LIMIT) return ranked
        val names = ranked.map { it.first.name.trim().lowercase() }.toMutableSet()
        val fill =
            followed
                .filter { names.add(it.name.trim().lowercase()) }
                .take(TOP_ARTIST_LIMIT - ranked.size)
                .map { it to 0 }
        return ranked + fill
    }

    /**
     * The stored row for one of [ids] with a photo, else the artist page fetched once and stored, so
     * later launches read the photo from the database and the row does not change after it appears.
     */
    private suspend fun resolveArtist(
        name: String,
        ids: List<String>,
    ): ArtistEntity {
        val stored = ids.mapNotNull { artistRepository.getArtistById(it).lastOrNull() }
        stored.firstOrNull { !it.thumbnails.isNullOrBlank() }?.let { return it }
        val id = stored.firstOrNull()?.channelId ?: ids.first()
        val fetched =
            artistRepository
                .getArtistData(id)
                .lastOrNull()
                ?.takeIf { it is Resource.Success }
                ?.data
        val entity =
            ArtistEntity(
                channelId = id,
                name = name,
                thumbnails = fetched?.thumbnails?.lastOrNull()?.url,
                followed = stored.firstOrNull()?.followed ?: false,
                followedAt = stored.firstOrNull()?.followedAt,
                // Stored for the photo, not opened by anyone.
                inLibrary = stored.firstOrNull()?.inLibrary ?: Config.REMOVED_SONG_DATE_TIME,
            )
        if (fetched != null) artistRepository.insertArtist(entity)
        return entity
    }

    /**
     * Play [videoId] from one of the local Home sections, queueing the whole section behind it.
     *
     * Same shape as the Library screens use: publish the queue first, then hand the player the track
     * and its index, so next/previous walk the list the user was looking at rather than a radio.
     */
    fun playLocal(
        videoId: String,
        source: HomeLocalSection,
    ) {
        val list =
            when (source) {
                HomeLocalSection.SpeedDial -> speedDial.value
                HomeLocalSection.Liked -> liked.value
                HomeLocalSection.Downloaded -> downloaded.value
                HomeLocalSection.Recent -> recent.value
                // The song to resume, then everything else recently played behind it. A queue of
                // one ends the moment that song does, so resuming used to buy a single track and
                // silence. The endless queue would rescue it, but only after a round trip, and
                // there is no reason to ask the network for something the library already has.
                HomeLocalSection.Resume ->
                    (listOfNotNull(resumeSong.value) + recent.value)
                        .distinctBy { it.videoId }
            }
        val track = list.find { it.videoId == videoId } ?: return
        playQueue(list, track, source.label)
    }

    /** The Speed dial dice: every Speed dial song, in a new random order each roll. */
    fun shuffleSpeedDial() {
        val list = speedDial.value.shuffled()
        val track = list.firstOrNull() ?: return
        playQueue(list, track, HomeLocalSection.SpeedDial.label)
    }

    private fun playQueue(
        list: List<SongEntity>,
        track: SongEntity,
        label: String,
    ) {
        setQueueData(
            QueueData.Data(
                listTracks = list.toArrayListTrack(),
                firstPlayedTrack = track.toTrack(),
                playlistId = null,
                playlistName = label,
                playlistType = PlaylistType.RADIO,
                continuation = null,
            ),
        )
        loadMediaItem(
            track.toTrack(),
            Config.PLAYLIST_CLICK,
            list.indexOf(track).coerceAtLeast(0),
        )
    }

    private val _homeItemList: MutableStateFlow<List<HomeItem>> =
        MutableStateFlow(arrayListOf())
    val homeItemList: StateFlow<List<HomeItem>> = _homeItemList

    private var _homeListState = MutableStateFlow<ListState>(ListState.IDLE)
    val homeListState: StateFlow<ListState> = _homeListState

    private var _continuation = MutableStateFlow<String?>(null)
    val continuation: StateFlow<String?> = _continuation

    private val _exploreMoodItem: MutableStateFlow<Mood?> = MutableStateFlow(null)
    val exploreMoodItem: StateFlow<Mood?> = _exploreMoodItem
    private val _accountInfo: MutableStateFlow<Pair<String?, String?>?> = MutableStateFlow(null)
    val accountInfo: StateFlow<Pair<String?, String?>?> = _accountInfo

    private var homeJob: Job? = null

    val showSnackBarErrorState = MutableSharedFlow<String>()

    private val _newRelease: MutableStateFlow<List<HomeItem>> = MutableStateFlow(arrayListOf())
    val newRelease: StateFlow<List<HomeItem>> = _newRelease

    val loading = MutableStateFlow<Boolean>(true)
    private var regionCode: String = ""
    private var language: String = ""

    private val _songEntity: MutableStateFlow<SongEntity?> = MutableStateFlow(null)
    val songEntity: StateFlow<SongEntity?> = _songEntity

    private var _params: MutableStateFlow<String?> = MutableStateFlow(null)
    val params: StateFlow<String?> = _params

    // For showing alert that should log in to YouTube
    private val _showLogInAlert: MutableStateFlow<Boolean> = MutableStateFlow(false)
    val showLogInAlert: StateFlow<Boolean> = _showLogInAlert

    /** The account on this device is one YouTube no longer accepts. */
    val signInExpired: StateFlow<Boolean> =
        combine(dataStoreManager.loggedIn, YouTubeSession.expired) { loggedIn, expired -> loggedIn == TRUE && expired }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), false)

    val dataSyncId =
        dataStoreManager
            .dataSyncId
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), "")

    private val _mainHomeThumbnail: MutableStateFlow<String?> = MutableStateFlow(null)
    val mainHomeThumbnail: StateFlow<String?> = _mainHomeThumbnail

    /** A feed read in the background, held until it can be shown without moving the page. */
    private class WaitingFeed(
        val home: Pair<String?, List<HomeItem>>,
        val moods: Mood?,
        val newRelease: List<HomeItem>?,
    )

    private var waitingFeed: WaitingFeed? = null
    private val _feedWaiting = MutableStateFlow(false)
    val feedWaiting: StateFlow<Boolean> = _feedWaiting.asStateFlow()
    private var feedReadAt: Instant? = null
    private var staleRefreshJob: Job? = null

    // Keep this below every property: the first load can run before the constructor returns, and a
    // property declared further down is still null then.
    init {
        if (runBlocking { dataStoreManager.cookie.first() }.isEmpty() &&
            runBlocking {
                dataStoreManager.shouldShowLogInRequiredAlert.first() == TRUE
            }
        ) {
            _showLogInAlert.update { true }
        }
        // The card has nothing left to offer once an account is signed in, wherever that happens.
        viewModelScope.launch {
            dataStoreManager.loggedIn.first { it == TRUE }
            _showLogInAlert.update { false }
        }
        homeJob = Job()
        observeLocalLibrary()
        // Two channels of one Google account share a cookie, so a switch between them shows only here.
        viewModelScope.launch {
            dataStoreManager.pageId.distinctUntilChanged().collect { loadAccountHistory() }
        }
        // Retry from the app wide offline bar, which sits outside this screen's composition.
        viewModelScope.launch {
            remoteFeedHealth.retries.collect { getHomeItemList(params.value) }
        }
        viewModelScope.launch {
            language = dataStoreManager.getString(SELECTED_LANGUAGE).first()
                ?: SUPPORTED_LANGUAGE.codes.first()
            //  refresh when region change
            val job1 =
                launch {
                    dataStoreManager.location.distinctUntilChanged().collect {
                        regionCode = it
                        getHomeItemList(params.value)
                    }
                }
            //  refresh when language change
            val job2 =
                launch {
                    dataStoreManager.language.distinctUntilChanged().collect {
                        language = it
                        getHomeItemList(params.value)
                    }
                }
            val job3 =
                launch {
                    dataStoreManager.cookie.distinctUntilChanged().collect {
                        getHomeItemList(params.value)
                        _accountInfo.emit(
                            Pair(
                                dataStoreManager.getString("AccountName").first(),
                                dataStoreManager.getString("AccountThumbUrl").first(),
                            ),
                        )
                    }
                }
            val job4 =
                launch {
                    params.collectLatest {
                        getHomeItemList(it)
                    }
                }
            val job5 =
                launch {
                    dataStoreManager
                        .cookie
                        .distinctUntilChanged()
                        .collectLatest {
                            if (it.isNotEmpty()) {
                                Logger.w(tag, "Cookie changed, refreshing home")
                                loading.value = true
                                delay(1000) // To wait for the cookie to be saved properly
                                getHomeItemList(params.value)
                            }
                        }
                }
            val job6 =
                launch {
                    homeItemList.collectLatest { list ->
                        _mainHomeThumbnail.value =
                            list
                                .firstOrNull()
                                ?.contents
                                ?.firstOrNull()
                                ?.thumbnails
                                ?.lastOrNull()
                                ?.url
                    }
                }
            job1.join()
            job2.join()
            job3.join()
            job4.join()
            job5.join()
            job6.join()
        }
    }

    fun doneShowLogInAlert(neverShowAgain: Boolean = false) {
        viewModelScope.launch {
            _showLogInAlert.update { false }
            if (neverShowAgain) {
                dataStoreManager.setShouldShowLogInRequiredAlert(false)
            }
        }
    }

    /** Reads the feed again in the background when the one on the page is old. */
    fun refreshIfStale() {
        val readAt = feedReadAt ?: return
        if (loading.value || _feedWaiting.value || staleRefreshJob?.isActive == true) return
        if (Clock.System.now() - readAt < FEED_MAX_AGE) return
        val mood = params.value
        staleRefreshJob =
            viewModelScope.launch {
                combine(
                    homeRepository.getHomeData(mood, getString(Res.string.view_count), getString(Res.string.song)),
                    homeRepository.getMoodAndMomentsData(),
                    homeRepository.getNewRelease(getString(Res.string.new_release), getString(Res.string.music_video)),
                ) { home, moods, newRelease -> Triple(home, moods, newRelease) }
                    .collect { (home, moods, newRelease) ->
                        val items = (home as? Resource.Success)?.data?.second.orEmpty()
                        // A failed read leaves the page, and its age, as they are.
                        if (items.isEmpty()) return@collect
                        waitingFeed =
                            WaitingFeed(
                                home = home.data?.first to items,
                                moods = (moods as? Resource.Success)?.data,
                                newRelease = (newRelease as? Resource.Success)?.data,
                            )
                        _feedWaiting.value = true
                    }
            }
    }

    fun showWaitingFeed() {
        val feed = waitingFeed ?: return
        loadAccountHistory()
        waitingFeed = null
        _feedWaiting.value = false
        feedReadAt = Clock.System.now()
        _continuation.value = feed.home.first
        _homeItemList.value = feed.home.second
        _homeListState.value = if (feed.home.first.isNullOrEmpty()) ListState.PAGINATION_EXHAUST else ListState.IDLE
        feed.moods?.let { _exploreMoodItem.value = it }
        feed.newRelease?.let { _newRelease.value = it }
    }

    fun getHomeItemList(params: String? = null) {
        loadAccountHistory()
        loading.value = true
        _homeListState.value = ListState.LOADING
        staleRefreshJob?.cancel()
        waitingFeed = null
        _feedWaiting.value = false
        homeJob?.cancel()
        homeJob =
            viewModelScope.launch {
                language = dataStoreManager.getString(SELECTED_LANGUAGE).first() ?: SUPPORTED_LANGUAGE.codes.first()
                regionCode = dataStoreManager.location.first()
                // A refresh is also the retry for a chart row that failed to load.
                if (_lowHistory.value) loadTopChart(supportedChartRegion(regionCode))
                combine(
                    homeRepository.getHomeData(
                        params,
                        getString(Res.string.view_count),
                        getString(Res.string.song),
                    ),
                    homeRepository.getMoodAndMomentsData(),
                    homeRepository.getNewRelease(
                        getString(Res.string.new_release),
                        getString(Res.string.music_video),
                    ),
                ) { home, exploreMood, newRelease ->
                    Triple(home, exploreMood, newRelease)
                }.collect { result ->
                    val home = result.first
                    Logger.d("home size", "${home.data?.second?.size}")
                    val exploreMoodItem = result.second
                    val newRelease = result.third
                    when (home) {
                        is Resource.Success -> {
                            _continuation.value = home.data?.first
                            _homeItemList.value = home.data?.second ?: listOf()
                            feedReadAt = Clock.System.now()
                        }

                        // A failed refresh must not erase a good feed.
                        //
                        // Any non-Success used to blank this list, and Home reads an empty list as
                        // being offline, so one transient error (a 403, a rate limit, a parse miss
                        // on a single shelf) replaced a screen full of content with "Can't connect"
                        // while the network was perfectly healthy. Nothing here ever checked the
                        // network, so that message was always an assumption rather than a finding.
                        // Keeping the last good shelves makes a failure cost freshness instead of
                        // the whole screen.
                        else -> {
                            _continuation.value = null
                        }
                    }
                    if (continuation.value.isNullOrEmpty()) {
                        _homeListState.value = ListState.PAGINATION_EXHAUST
                    } else {
                        _homeListState.value = ListState.IDLE
                    }
                    when (newRelease) {
                        is Resource.Success -> {
                            _newRelease.value = newRelease.data ?: arrayListOf()
                        }

                        else -> {
                            // Keep the last good releases, as above.
                        }
                    }
                    when (exploreMoodItem) {
                        is Resource.Success -> {
                            _exploreMoodItem.value = exploreMoodItem.data
                        }

                        else -> {
                            // Keep the last good moods, as above.
                        }
                    }
                    // Every network-only feed failing, which is as close to "offline" as anything
                    // here can honestly get.
                    //
                    // Mood is deliberately excluded. getMoodAndMomentsData emits its DataStore cache
                    // before it touches the network, so it reports Success with no connection at
                    // all. Including it made a total failure impossible once that cache existed,
                    // and the bar never appeared. The other two have no cache and only succeed
                    // when a request actually returned.
                    remoteFeedHealth.report(
                        home !is Resource.Success &&
                            newRelease !is Resource.Success,
                    )
                    Logger.d("HomeViewModel", "getHomeItemList: $result")
                    dataStoreManager.cookie.first().let {
                        if (it != "") {
                            _accountInfo.emit(
                                Pair(
                                    dataStoreManager.getString("AccountName").first(),
                                    dataStoreManager.getString("AccountThumbUrl").first(),
                                ),
                            )
                        }
                    }
                    when {
                        home is Resource.Error -> home.message
                        exploreMoodItem is Resource.Error -> exploreMoodItem.message
                        else -> null
                    }?.let {
                        showSnackBarErrorState.emit(it)
                        Logger.w("Error", "getHomeItemList: ${home.message}")
                        Logger.w("Error", "getHomeItemList: ${exploreMoodItem.message}")
                    }
                    loading.value = false
                }
            }
    }

    fun getContinueHomeItem(continuation: String?) {
        viewModelScope.launch {
            if (continuation.isNullOrEmpty()) {
                _homeListState.value = ListState.PAGINATION_EXHAUST
                return@launch
            } else {
                log("Get more home item with continuation: $continuation")
                _homeListState.value = ListState.PAGINATING
                homeRepository
                    .getHomeDataContinue(
                        continuation,
                        getString(Res.string.view_count),
                        getString(Res.string.song),
                    ).collect { home ->
                        when (home) {
                            is Resource.Success -> {
                                _continuation.value = home.data?.first
                                val newItems = home.data?.second ?: listOf()
                                _homeItemList.update { it + newItems }
                                if (home.data?.first.isNullOrEmpty()) {
                                    _homeListState.value = ListState.PAGINATION_EXHAUST
                                } else {
                                    _homeListState.value = ListState.IDLE
                                }
                            }

                            is Resource.Error -> {
                                _continuation.value = null
                                Logger.w(tag, "getContinueHomeItem: ${home.message}")
                                showSnackBarErrorState.emit(home.message ?: "Unknown error")
                                _homeListState.value = ListState.PAGINATION_EXHAUST
                            }
                        }
                    }
            }
        }
    }

    fun setParams(params: String?) {
        _params.value = params
    }

    override fun onCleared() {
        super.onCleared()
        homeJob?.cancel()
    }

    companion object {
        // Home params
        const val HOME_PARAMS_RELAX = "ggM8SgQIBxADSgQIBRABSgQICRABSgQIChABSgQIDRABSgQICBABSgQIBBABSgQIDhABSgQIAxABSgQIBhAB"
        const val HOME_PARAMS_SLEEP = "ggM8SgQIBxABSgQIBRADSgQICRABSgQIChABSgQIDRABSgQICBABSgQIBBABSgQIDhABSgQIAxABSgQIBhAB"
        const val HOME_PARAMS_ENERGIZE = "ggM8SgQIBxABSgQIBRABSgQICRADSgQIChABSgQIDRABSgQICBABSgQIBBABSgQIDhABSgQIAxABSgQIBhAB"
        const val HOME_PARAMS_SAD = "ggM8SgQIBxABSgQIBRABSgQICRABSgQIChADSgQIDRABSgQICBABSgQIBBABSgQIDhABSgQIAxABSgQIBhAB"
        const val HOME_PARAMS_ROMANCE = "ggM8SgQIBxABSgQIBRABSgQICRABSgQIChABSgQIDRADSgQICBABSgQIBBABSgQIDhABSgQIAxABSgQIBhAB"
        const val HOME_PARAMS_FEEL_GOOD = "ggM8SgQIBxABSgQIBRABSgQICRABSgQIChABSgQIDRABSgQICBADSgQIBBABSgQIDhABSgQIAxABSgQIBhAB"
        const val HOME_PARAMS_WORKOUT = "ggM8SgQIBxABSgQIBRABSgQICRABSgQIChABSgQIDRABSgQICBABSgQIBBADSgQIDhABSgQIAxABSgQIBhAB"
        const val HOME_PARAMS_PARTY = "ggM8SgQIBxABSgQIBRABSgQICRABSgQIChABSgQIDRABSgQICBABSgQIBBABSgQIDhADSgQIAxABSgQIBhAB"
        const val HOME_PARAMS_COMMUTE = "ggM8SgQIBxABSgQIBRABSgQICRABSgQIChABSgQIDRABSgQICBABSgQIBBABSgQIDhABSgQIAxADSgQIBhAB"
        const val HOME_PARAMS_FOCUS = "ggM8SgQIBxABSgQIBRABSgQICRABSgQIChABSgQIDRABSgQICBABSgQIBBABSgQIDhABSgQIAxABSgQIBhAD"
    }
}

/** Which local Home section a play request came from, so the right list gets queued. */
enum class HomeLocalSection(
    val label: String,
) {
    Resume("Continue"),
    SpeedDial("Speed dial"),
    Liked("Liked"),
    Downloaded("Offline"),
    Recent("Recently played"),
}

/** One artist in the listening history: every channel id seen under [name], and the plays of songs they lead. */
data class TopArtistTally(
    val name: String,
    val ids: List<String>,
    val leadPlays: Int,
)

/**
 * The most played artists in [played], best first, up to [TOP_ARTIST_LIMIT]. Works from the songs
 * alone, so it costs no request.
 *
 * Each play credits the song's main (first listed) artist in full and featured artists at a
 * quarter, so a guest verse or a composer credit cannot outrank the artist the song belongs to.
 * YouTube publishes an artist channel and an auto generated "Topic" channel for the same person,
 * so credits are merged by name.
 */
fun tallyTopArtists(played: List<SongEntity>): List<TopArtistTally> {
    class Tally(
        val name: String,
        val ids: MutableList<String>,
        var score: Double,
        var leadPlays: Int,
    )
    val tallies = LinkedHashMap<String, Tally>()
    played.filter { it.totalPlayTime > 0 }.forEach { song ->
        val names = song.artistName.orEmpty()
        val ids = song.artistId.orEmpty()
        names.forEachIndexed { index, rawName ->
            val name = rawName.trim()
            val id = ids.getOrNull(index)?.takeIf { it.isNotBlank() } ?: return@forEachIndexed
            if (name.isEmpty()) return@forEachIndexed
            val tally = tallies.getOrPut(name.lowercase()) { Tally(name, mutableListOf(), 0.0, 0) }
            if (id !in tally.ids) tally.ids += id
            val plays = song.totalPlayTime.toInt()
            if (index == 0) {
                tally.score += plays
                tally.leadPlays += plays
            } else {
                tally.score += plays * FEATURED_ARTIST_WEIGHT
            }
        }
    }
    return tallies.values
        .filter { it.leadPlays > 0 }
        .sortedByDescending { it.score }
        .take(TOP_ARTIST_LIMIT)
        .map { TopArtistTally(name = it.name, ids = it.ids, leadPlays = it.leadPlays) }
}

private fun <T> interleave(
    first: List<T>,
    second: List<T>,
): List<T> =
    buildList {
        for (i in 0 until maxOf(first.size, second.size)) {
            first.getOrNull(i)?.let(::add)
            second.getOrNull(i)?.let(::add)
        }
    }
