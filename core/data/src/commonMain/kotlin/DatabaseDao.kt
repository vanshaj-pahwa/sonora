import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.OnConflictStrategy.Companion.REPLACE
import androidx.room.Query
import androidx.room.RawQuery
import androidx.room.RoomRawQuery
import androidx.room.Transaction
import androidx.room.Update
import app.vanshajpahwa.domain.data.entities.AlbumEntity
import app.vanshajpahwa.domain.data.entities.ArtistEntity
import app.vanshajpahwa.domain.data.entities.EpisodeEntity
import app.vanshajpahwa.domain.data.entities.FollowedArtistSingleAndAlbum
import app.vanshajpahwa.domain.data.entities.GoogleAccountEntity
import app.vanshajpahwa.domain.data.entities.LocalPlaylistEntity
import app.vanshajpahwa.domain.data.entities.LyricsEntity
import app.vanshajpahwa.domain.data.entities.NewFormatEntity
import app.vanshajpahwa.domain.data.entities.NotificationEntity
import app.vanshajpahwa.domain.data.entities.PairSongLocalPlaylist
import app.vanshajpahwa.domain.data.entities.PlaylistEntity
import app.vanshajpahwa.domain.data.entities.PodcastWithEpisodes
import app.vanshajpahwa.domain.data.entities.PodcastsEntity
import app.vanshajpahwa.domain.data.entities.QueueEntity
import app.vanshajpahwa.domain.data.entities.SearchHistory
import app.vanshajpahwa.domain.data.entities.SetVideoIdEntity
import app.vanshajpahwa.domain.data.entities.SongEntity
import app.vanshajpahwa.domain.data.entities.SongInfoEntity
import app.vanshajpahwa.domain.data.entities.TranslatedLyricsEntity
import app.vanshajpahwa.domain.data.entities.YourYouTubePlaylistList
import app.vanshajpahwa.domain.data.entities.analytics.EventArtistEntity
import app.vanshajpahwa.domain.data.entities.analytics.PlaybackEventEntity
import app.vanshajpahwa.domain.data.entities.analytics.query.TopPlayedAlbum
import app.vanshajpahwa.domain.data.entities.analytics.query.TopPlayedArtist
import app.vanshajpahwa.domain.data.entities.analytics.query.TopPlayedTracks
import app.vanshajpahwa.domain.data.type.PlaylistType
import app.vanshajpahwa.domain.data.type.RecentlyType
import app.vanshajpahwa.domain.extension.now
import kotlinx.coroutines.flow.Flow
import kotlinx.datetime.LocalDateTime

/**
 * The album name older builds stored when they could not find a real one.
 *
 * Kept in step with the copy in [app.vanshajpahwa.data.db.datasource.LocalDataSource] and with the
 * literal baked into [DatabaseDao.refreshAlbumIfPlaceholder]'s WHERE clause.
 */
private const val PLACEHOLDER_ALBUM_NAME = "Album"

@Dao
interface DatabaseDao {
    /** The newest date anything was opened or played, across everything the recent list draws from. */
    @Query(
        "SELECT MAX(latest) FROM (" +
            "SELECT MAX(inLibrary) AS latest FROM song WHERE totalPlayTime > 0 " +
            "UNION ALL SELECT MAX(inLibrary) FROM artist " +
            "UNION ALL SELECT MAX(inLibrary) FROM album " +
            "UNION ALL SELECT MAX(inLibrary) FROM playlist " +
            "UNION ALL SELECT MAX(inLibrary) FROM podcast_table)",
    )
    fun observeLatestRecentDate(): Flow<Long?>

    /** Emits again whenever a playlist, its songs or a downloaded collection changes. */
    @Query(
        "SELECT (SELECT COUNT(*) FROM local_playlist) + (SELECT COUNT(*) FROM pair_song_local_playlist) + " +
            "(SELECT COUNT(*) FROM album WHERE downloadState = 3) + (SELECT COUNT(*) FROM playlist WHERE downloadState = 3)",
    )
    fun observePlaylistChanges(): Flow<Int>

    @Query("SELECT COUNT(*) FROM song WHERE downloadState = 3")
    fun observeDownloadedSongCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM song WHERE liked = 1")
    fun observeLikedSongCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM artist WHERE followed = 1")
    fun observeFollowedArtistCount(): Flow<Int>

    // Transaction request with multiple queries
    @Transaction
    suspend fun getAllRecentData(): List<RecentlyType> {
        val a = mutableListOf<RecentlyType>()
        a.addAll(getRecentlyPlayedSongs(30))
        a.addAll(getAllArtists(30))
        a.addAll(getAllAlbums(30))
        a.addAll(getAllPlaylists(30))
        a.addAll(getAllPodcasts(30))
        val sortedList =
            a.sortedWith<RecentlyType>(
                Comparator { p0, p1 ->
                    val timeP0: LocalDateTime? =
                        when (p0) {
                            is SongEntity -> p0.inLibrary
                            is ArtistEntity -> p0.inLibrary
                            is AlbumEntity -> p0.inLibrary
                            is PlaylistEntity -> p0.inLibrary
                            is PodcastsEntity -> p0.inLibrary
                            else -> null
                        }
                    val timeP1: LocalDateTime? =
                        when (p1) {
                            is SongEntity -> p1.inLibrary
                            is ArtistEntity -> p1.inLibrary
                            is AlbumEntity -> p1.inLibrary
                            is PlaylistEntity -> p1.inLibrary
                            is PodcastsEntity -> p1.inLibrary
                            else -> null
                        }
                    if (timeP0 == null || timeP1 == null) {
                        // Undated entries sort last so they never displace a real one.
                        return@Comparator if (timeP0 == null && timeP1 == null) {
                            0
                        } else if (timeP0 == null) {
                            1
                        } else {
                            -1
                        }
                    }
                    // Newest first. This used to compare p0 to p1, which is ascending, and the
                    // caller then took the first 8 of the result: the oldest entries in the window
                    // rather than the newest, which is why this list looked like it held things
                    // nobody had touched recently.
                    timeP1.compareTo(timeP0)
                },
            )
        return sortedList.take(30)
    }

    @Transaction
    suspend fun getAllDownloadedPlaylist(): List<PlaylistType> {
        val a = mutableListOf<PlaylistType>()
        var shouldContinue = true to 0
        while (shouldContinue.first) {
            val fetched =
                getDownloadedAlbums(
                    limit = 100,
                    offset = shouldContinue.second,
                )
            a.addAll(
                fetched,
            )
            shouldContinue =
                if (fetched.size < 100) {
                    false to 0
                } else {
                    true to shouldContinue.second + 100
                }
        }
        var shouldContinuePlaylist = true to 0
        while (shouldContinuePlaylist.first) {
            val fetched =
                getDownloadedPlaylists(
                    limit = 100,
                    offset = shouldContinue.second,
                )
            a.addAll(
                fetched,
            )
            shouldContinuePlaylist =
                if (fetched.size < 100) {
                    false to 0
                } else {
                    true to shouldContinuePlaylist.second + 100
                }
        }
        val sortedList =
            a.sortedWith<PlaylistType>(
                Comparator { p0, p1 ->
                    val timeP0: LocalDateTime? =
                        when (p0) {
                            is AlbumEntity -> p0.downloadedAt ?: p0.inLibrary
                            is PlaylistEntity -> p0.downloadedAt ?: p0.inLibrary
                            else -> null
                        }
                    val timeP1: LocalDateTime? =
                        when (p1) {
                            is AlbumEntity -> p1.downloadedAt ?: p1.inLibrary
                            is PlaylistEntity -> p1.downloadedAt ?: p1.inLibrary
                            else -> null
                        }
                    if (timeP0 == null || timeP1 == null) {
                        return@Comparator if (timeP0 == null && timeP1 == null) {
                            0
                        } else if (timeP0 == null) {
                            -1
                        } else {
                            1
                        }
                    }
                    timeP0.compareTo(timeP1) // Sort in descending order by inLibrary time
                },
            )
        return sortedList
    }

    @Transaction
    suspend fun getAllDownloadingPlaylist(): List<PlaylistType> {
        val a = mutableListOf<PlaylistType>()
        var shouldContinue = true to 0
        while (shouldContinue.first) {
            val fetched =
                getDownloadingAlbums(
                    limit = 100,
                    offset = shouldContinue.second,
                )
            a.addAll(
                fetched,
            )
            shouldContinue =
                if (fetched.size < 100) {
                    false to 0
                } else {
                    true to shouldContinue.second + 100
                }
        }
        var shouldContinuePlaylist = true to 0
        while (shouldContinuePlaylist.first) {
            val fetched =
                getDownloadingPlaylists(
                    limit = 100,
                    offset = shouldContinue.second,
                )
            a.addAll(
                fetched,
            )
            shouldContinuePlaylist =
                if (fetched.size < 100) {
                    false to 0
                } else {
                    true to shouldContinuePlaylist.second + 100
                }
        }
        return a
    }

    // Get search history
    @Query("SELECT * FROM search_history")
    suspend fun getSearchHistory(): List<SearchHistory>

    @Query("DELETE FROM search_history")
    suspend fun deleteSearchHistory()

    @Query("DELETE FROM search_history WHERE query = :query")
    suspend fun deleteSearchHistoryItem(query: String)

    @Insert(onConflict = OnConflictStrategy.Companion.REPLACE)
    suspend fun insertSearchHistory(searchHistory: SearchHistory): Long

    // Song
    /**
     * Songs actually played, newest first, paged.
     *
     * The totalPlayTime filter is what separates played from stored. Opening an album writes every
     * one of its tracks into this table, so without it a single album turns into a page of songs
     * that were never heard.
     */
    @Query("SELECT * FROM song WHERE totalPlayTime > 0 ORDER BY inLibrary DESC LIMIT :limit OFFSET :offset")
    suspend fun getRecentSongs(
        limit: Int,
        offset: Int,
    ): List<SongEntity>

    /**
     * Songs the user played, liked, downloaded or put in a playlist of their own. The table also
     * holds every track of each album that was opened, and those are not theirs.
     */
    @Query(
        "SELECT * FROM song WHERE totalPlayTime > 0 OR liked = 1 OR downloadState = 3 " +
            "OR videoId IN (SELECT songId FROM pair_song_local_playlist) ORDER BY totalPlayTime DESC, inLibrary DESC",
    )
    fun getLibrarySongs(): Flow<List<SongEntity>>

    @Query("SELECT * FROM song ORDER BY inLibrary DESC LIMIT :limit OFFSET 0")
    suspend fun getAllSongs(limit: Int): List<SongEntity>

    /**
     * Everything in the library, newest first, as a live flow.
     *
     * The suspend getAllSongs above emits once and never again, so a Home tile built on it froze at
     * whatever was newest when the screen first composed. This is also deliberately unfiltered: the
     * Recently added tile counts what has been added, which is what the screen behind it lists.
     */
    @Query("SELECT * FROM song ORDER BY inLibrary DESC LIMIT :limit OFFSET 0")
    fun getAllSongsAsFlow(limit: Int): Flow<List<SongEntity>>

    /**
     * Songs the user has actually played, newest first.
     *
     * The totalPlayTime filter is what separates played from merely stored. The song table holds
     * every track of every playlist ever opened, so "the newest rows" is not the same question as
     * "what did I listen to", and only this one has a play behind it. It also quietly excludes rows
     * left over from when the entity defaulted its timestamp to now(), so no migration is needed to
     * stop showing them.
     *
     * A song lands here once it has played 20% of its length, or 30 seconds where the length is
     * unknown, and then been moved away from. Both columns are written at that moment by
     * mayBeRecordPlay, so opening, queueing or skipping past a song adds nothing.
     */
    @Query("SELECT * FROM song WHERE totalPlayTime > 0 ORDER BY inLibrary DESC LIMIT :limit OFFSET 0")
    suspend fun getRecentlyPlayedSongs(limit: Int): List<SongEntity>

    /**
     * Same ordering as [getAllSongs], but observed.
     *
     * The suspend variant can only ever return a snapshot, so anything built on it freezes at the
     * moment it was first read. Home needs this to follow playback.
     */
    @Query("SELECT * FROM song WHERE totalPlayTime > 0 ORDER BY inLibrary DESC LIMIT :limit OFFSET 0")
    fun getRecentSongsAsFlow(limit: Int): Flow<List<SongEntity>>

    @Query("SELECT * FROM song WHERE liked = 1 ORDER BY favoriteAt DESC")
    fun getLikedSongs(): Flow<List<SongEntity>>

    @Query("SELECT * FROM song WHERE videoId = :videoId")
    suspend fun getSong(videoId: String): SongEntity?

    @Query("SELECT * FROM song WHERE videoId = :videoId")
    fun getSongAsFlow(videoId: String): Flow<SongEntity?>

    @Query("UPDATE song SET totalPlayTime = totalPlayTime + 1 WHERE videoId = :videoId")
    suspend fun updateTotalPlayTime(videoId: String)

    @Query("UPDATE song SET totalPlayTime = 0 WHERE videoId = :videoId")
    suspend fun resetTotalPlayTime(videoId: String)

    @Query("UPDATE song SET inLibrary = :inLibrary WHERE videoId = :videoId")
    suspend fun updateSongInLibrary(
        inLibrary: LocalDateTime,
        videoId: String,
    ): Int

    @Query("UPDATE song SET liked = :liked, favoriteAt = :favoriteAt WHERE videoId = :videoId")
    suspend fun updateLiked(
        liked: Int,
        videoId: String,
        favoriteAt: LocalDateTime? = if (liked == 1) now() else null,
    )

    @Insert(onConflict = OnConflictStrategy.Companion.IGNORE)
    suspend fun insertSong(song: SongEntity): Long

    /**
     * Stores a batch of tracks in one transaction.
     *
     * Every other path inserts one song at a time through
     * [app.vanshajpahwa.data.db.datasource.LocalDataSource.insertSong], which is right when a track
     * arrives on its own but costs a commit each time. An import writes thousands in a row, so the
     * batch collapses them into a handful of commits instead.
     *
     * The per-row semantics are deliberately identical to that single-song path: the insert is
     * IGNORE, and a row that was dropped because it already exists (rowId -1) gets the same two
     * self-repair passes — see [refreshAlbumIfPlaceholder] and [refreshArtists] for why they exist
     * and why their WHERE clauses are what keep good data from being overwritten.
     */
    @Transaction
    suspend fun insertSongs(songs: List<SongEntity>) {
        songs.forEach { song ->
            val rowId = insertSong(song)
            if (rowId == -1L) {
                val albumName = song.albumName
                if (!albumName.isNullOrBlank() && albumName != PLACEHOLDER_ALBUM_NAME) {
                    refreshAlbumIfPlaceholder(
                        videoId = song.videoId,
                        albumName = albumName,
                        albumId = song.albumId,
                    )
                }
                val artistName = song.artistName
                if (!artistName.isNullOrEmpty()) {
                    refreshArtists(
                        videoId = song.videoId,
                        artistName = artistName,
                        artistId = song.artistId,
                    )
                }
            }
        }
    }

    /**
     * Fills in an album name that an older parse never had.
     *
     * Rows written before the playlist parser read the album column carry the literal string
     * "Album" — a placeholder invented because the old code took the album's browse id from the
     * context menu, which has an id but no name. Those rows are never refreshed on their own:
     * [insertSong] is IGNORE, so every later encounter with the same track is discarded.
     *
     * The WHERE clause is the safety catch, not just a filter. A row that already holds a real
     * album name is untouched no matter who calls this, so a caller holding a sparser entity —
     * the playback path, say — cannot overwrite good data with worse.
     */
    @Query(
        "UPDATE song SET albumName = :albumName, albumId = :albumId " +
            "WHERE videoId = :videoId AND (albumName IS NULL OR albumName = '' OR albumName = 'Album')",
    )
    suspend fun refreshAlbumIfPlaceholder(
        videoId: String,
        albumName: String,
        albumId: String?,
    )

    /**
     * Replaces an artist list that an older parse polluted with the row's trailing metadata.
     *
     * The parser used to split the subtitle column on " • " and keep every group, so a row could
     * be stored as `["JENNIE", "13M plays"]` — the view count read as a second artist. It now
     * keeps only the first group, but [insertSong] is IGNORE, so a row already in the database
     * never learns the corrected list on its own.
     *
     * The WHERE clause is the safety catch, exactly as in [refreshAlbumIfPlaceholder]: the update
     * only lands when the stored list actually differs from the fresh one, so repeatedly seeing
     * the same track costs nothing and a caller cannot rewrite a row with what it already holds.
     */
    @Query(
        "UPDATE song SET artistName = :artistName, artistId = :artistId " +
            "WHERE videoId = :videoId AND artistName IS NOT :artistName",
    )
    suspend fun refreshArtists(
        videoId: String,
        artistName: List<String>,
        artistId: List<String>?,
    )

    @Query("UPDATE song SET canvasUrl = :canvasUrl WHERE videoId = :videoId")
    suspend fun updateCanvasUrl(
        videoId: String,
        canvasUrl: String,
    )

    @Query("UPDATE song SET canvasThumbUrl = :canvasThumbUrl WHERE videoId = :videoId")
    suspend fun updateCanvasThumbUrl(
        videoId: String,
        canvasThumbUrl: String,
    )

    @Query("UPDATE song SET thumbnails = :thumbnails WHERE videoId = :videoId")
    suspend fun updateThumbnailsSongEntity(
        thumbnails: String,
        videoId: String,
    ): Int

    /**
     * Songs the user has actually played, most played first.
     *
     * The threshold is > 0, meaning one play counts. totalPlayTime is a play counter, incremented
     * by one per play, not a duration, so the old > 1 quietly meant "the same song at least twice".
     * Someone who had played three different tracks once each matched nothing here, and because
     * this list seeds both the Play it again row and the More like shelves, their Home showed no
     * trace of anything they had listened to. Recently played used > 0 and did appear, which is
     * what made the feed look arbitrarily half empty rather than simply new.
     *
     * Same rule as [getRecentSongsAsFlow]. The counter rises once per qualifying listen, so this
     * ranks by how often a song was played through rather than how often it appeared in a queue.
     */
    @Query("SELECT * FROM song WHERE totalPlayTime > 0 ORDER BY totalPlayTime DESC LIMIT 50")
    fun getMostPlayedSongs(): Flow<List<SongEntity>>

    /**
     * Songs already on the device whose title or artist contains [query].
     *
     * Search only ever asked YouTube, so a song downloaded a minute ago could not be found without
     * a round trip, and with no connection search returned nothing at all. This runs first and
     * costs no network.
     *
     * artistName is stored as a single converted string, so LIKE matches across the whole list
     * rather than a single name. Ordered by play count so the version of a track the user actually
     * listens to surfaces above a duplicate they imported once.
     */
    @Query(
        "SELECT * FROM song WHERE title LIKE '%' || :query || '%' " +
            "OR artistName LIKE '%' || :query || '%' " +
            "ORDER BY totalPlayTime DESC LIMIT :limit",
    )
    fun searchLocalSongs(
        query: String,
        limit: Int,
    ): Flow<List<SongEntity>>

    @Query("UPDATE song SET downloadState = :downloadState, downloadedAt = :downloadedAt WHERE videoId = :videoId")
    suspend fun updateDownloadState(
        downloadState: Int,
        videoId: String,
        downloadedAt: LocalDateTime? = if (downloadState == 3) now() else null,
    )

    @Query("UPDATE song SET durationSeconds = :durationSeconds WHERE videoId = :videoId")
    suspend fun updateDurationSeconds(
        durationSeconds: Int,
        videoId: String,
    )

    @Query("SELECT * FROM song WHERE downloadState = 3")
    fun getDownloadedSongs(): Flow<List<SongEntity>>

    @Query("SELECT * FROM song WHERE downloadState = 1 OR downloadState = 2 LIMIT :limit OFFSET :offset")
    suspend fun getDownloadingSongs(
        limit: Int,
        offset: Int,
    ): List<SongEntity>

    @Query("SELECT * FROM song WHERE videoId IN (:primaryKeyList) LIMIT 1000")
    suspend fun getSongByListVideoIdFull(primaryKeyList: List<String>): List<SongEntity>

    @Query("SELECT * FROM song WHERE videoId IN (:primaryKeyList) LIMIT 50 OFFSET :offset")
    suspend fun getSongByListVideoId(
        primaryKeyList: List<String>,
        offset: Int,
    ): List<SongEntity>

    @Query("SELECT * FROM song WHERE canvasThumbUrl IS NOT NULL ORDER BY totalPlayTime DESC LIMIT :max")
    suspend fun getCanvasSong(max: Int): List<SongEntity>

    @Query("SELECT videoId FROM song WHERE videoId IN (:primaryKeyList) AND downloadState = 3")
    fun getDownloadedVideoIdByListVideoId(primaryKeyList: List<String>): Flow<List<String>>

    // Artist
    @Query("SELECT * FROM artist ORDER BY inLibrary DESC LIMIT :limit OFFSET 0")
    suspend fun getAllArtists(limit: Int): List<ArtistEntity>

    @Query("SELECT * FROM artist WHERE channelId = :channelId")
    suspend fun getArtist(channelId: String): ArtistEntity?

    /**
     * An artist by display name, for when the channel id does not match.
     *
     * YouTube hands out more than one channel for the same artist: the id on a playlist's author
     * differs from the one stored when their artist page was browsed, so a lookup by id alone
     * misses an artist the device already has a picture for.
     */
    @Query("SELECT * FROM artist WHERE name = :name LIMIT 1")
    suspend fun getArtistByName(name: String): ArtistEntity?

    @Query("SELECT * FROM artist WHERE followed = 1 ORDER BY followedAt DESC")
    fun getFollowedArtists(): Flow<List<ArtistEntity>>

    @Insert(onConflict = OnConflictStrategy.Companion.IGNORE)
    suspend fun insertArtist(artist: ArtistEntity)

    @Query("UPDATE artist SET thumbnails = :thumbnails WHERE channelId = :channelId")
    suspend fun updateArtistImage(
        channelId: String,
        thumbnails: String,
    )

    @Query("UPDATE artist SET nameLogoUrl = :nameLogoUrl, nameLogoColor = :nameLogoColor WHERE channelId = :channelId")
    suspend fun updateArtistNameLogo(
        channelId: String,
        nameLogoUrl: String?,
        nameLogoColor: String?,
    )

    @Query("UPDATE artist SET followed = :followed, followedAt = :followedAt WHERE channelId = :channelId")
    suspend fun updateFollowed(
        followed: Int,
        channelId: String,
        followedAt: LocalDateTime? = if (followed == 1) now() else null,
    )

    @Query("UPDATE artist SET inLibrary = :inLibrary WHERE channelId = :channelId")
    suspend fun updateArtistInLibrary(
        inLibrary: LocalDateTime,
        channelId: String,
    )

    // Album
    @Query("SELECT * FROM album ORDER BY inLibrary DESC LIMIT :limit OFFSET 0")
    suspend fun getAllAlbums(limit: Int): List<AlbumEntity>

    @Query("SELECT * FROM album WHERE browseId = :browseId")
    suspend fun getAlbum(browseId: String): AlbumEntity?

    @Query("SELECT * FROM album WHERE browseId = :browseId")
    fun getAlbumAsFlow(browseId: String): Flow<AlbumEntity?>

    @Query("SELECT * FROM album WHERE liked = 1 ORDER BY favoriteAt DESC LIMIT :limit OFFSET :offset")
    suspend fun getLikedAlbums(
        limit: Int,
        offset: Int,
    ): List<AlbumEntity>

    // Observed, not fetched once. A favourite made on an album page has to reach a Library screen
    // that is already composed, and a suspend query cannot tell it anything after it returns.
    @Query("SELECT * FROM album WHERE liked = 1 ORDER BY favoriteAt DESC")
    fun getLikedAlbumsAsFlow(): Flow<List<AlbumEntity>>

    @Insert(onConflict = OnConflictStrategy.Companion.IGNORE)
    suspend fun insertAlbum(album: AlbumEntity): Long

    @Query("UPDATE album SET liked = :liked, favoriteAt = :favoriteAt  WHERE browseId = :browseId")
    suspend fun updateAlbumLiked(
        liked: Int,
        browseId: String,
        favoriteAt: LocalDateTime? = if (liked == 1) now() else null,
    )

    @Query("UPDATE album SET inLibrary = :inLibrary WHERE browseId = :browseId")
    suspend fun updateAlbumInLibrary(
        inLibrary: LocalDateTime,
        browseId: String,
    )

    @Query("UPDATE album SET downloadState = :downloadState, downloadedAt = :downloadedAt WHERE browseId = :browseId")
    suspend fun updateAlbumDownloadState(
        downloadState: Int,
        browseId: String,
        downloadedAt: LocalDateTime? = if (downloadState == 3) now() else null,
    )

    @Query("SELECT * FROM album WHERE downloadState = 3 ORDER BY downloadedAt DESC LIMIT :limit OFFSET :offset")
    suspend fun getDownloadedAlbums(
        limit: Int,
        offset: Int,
    ): List<AlbumEntity>

    @Query("SELECT * FROM album WHERE downloadState = 2 OR downloadState = 1 LIMIT :limit OFFSET :offset")
    suspend fun getDownloadingAlbums(
        limit: Int,
        offset: Int,
    ): List<AlbumEntity>

    // Playlist
    @Query("SELECT * FROM playlist ORDER BY inLibrary DESC LIMIT :limit OFFSET 0")
    suspend fun getAllPlaylists(limit: Int): List<PlaylistEntity>

    @Query("SELECT * FROM playlist WHERE id = :playlistId")
    suspend fun getPlaylist(playlistId: String): PlaylistEntity?

    @Query("SELECT * FROM playlist WHERE liked = 1 ORDER BY favoriteAt DESC LIMIT :limit OFFSET :offset")
    suspend fun getLikedPlaylists(
        limit: Int,
        offset: Int,
    ): List<PlaylistEntity>

    @Query("SELECT * FROM playlist WHERE liked = 1 ORDER BY favoriteAt DESC")
    fun getLikedPlaylistsAsFlow(): Flow<List<PlaylistEntity>>

    @Insert(onConflict = OnConflictStrategy.Companion.IGNORE)
    suspend fun insertPlaylist(playlist: PlaylistEntity)

    @Insert(onConflict = OnConflictStrategy.Companion.REPLACE)
    suspend fun insertAndReplacePlaylist(playlist: PlaylistEntity)

    @Insert(onConflict = OnConflictStrategy.Companion.REPLACE)
    suspend fun insertRadioPlaylist(playlist: PlaylistEntity)

    @Query("UPDATE playlist SET liked = :liked, favoriteAt = :favoriteAt WHERE id = :playlistId")
    suspend fun updatePlaylistLiked(
        liked: Int,
        playlistId: String,
        favoriteAt: LocalDateTime? = if (liked == 1) now() else null,
    )

    @Query("UPDATE playlist SET inLibrary = :inLibrary WHERE id = :playlistId")
    suspend fun updatePlaylistInLibrary(
        inLibrary: LocalDateTime,
        playlistId: String,
    )

    @Query("UPDATE playlist SET downloadState = :downloadState, downloadedAt = :downloadedAt WHERE id = :playlistId")
    suspend fun updatePlaylistDownloadState(
        downloadState: Int,
        playlistId: String,
        downloadedAt: LocalDateTime? = if (downloadState == 3) now() else null,
    )

    @Query("SELECT * FROM playlist WHERE downloadState = 3 ORDER BY downloadedAt DESC LIMIT :limit OFFSET :offset")
    suspend fun getDownloadedPlaylists(
        limit: Int,
        offset: Int,
    ): List<PlaylistEntity>

    @Query("SELECT * FROM playlist WHERE downloadState = 1 OR downloadState = 2 LIMIT :limit OFFSET :offset")
    suspend fun getDownloadingPlaylists(
        limit: Int,
        offset: Int,
    ): List<PlaylistEntity>

    // Local Playlist
    @Query("SELECT * FROM local_playlist ORDER BY inLibrary DESC LIMIT :limit OFFSET :offset")
    suspend fun getAllLocalPlaylists(
        limit: Int,
        offset: Int,
    ): List<LocalPlaylistEntity>

    @Query("SELECT * FROM local_playlist WHERE downloadState = 1 OR downloadState = 2 LIMIT :limit OFFSET :offset")
    suspend fun getAllDownloadingLocalPlaylists(
        limit: Int,
        offset: Int,
    ): List<LocalPlaylistEntity>

    @Query("SELECT * FROM local_playlist WHERE id = :id")
    suspend fun getLocalPlaylist(id: Long): LocalPlaylistEntity?

    /**
     * Returns the generated `local_playlist.id`, or -1 when IGNORE dropped the row.
     *
     * `id` is the autoGenerate primary key, so the rowId Room hands back *is* the playlist id.
     * Callers that only create a playlist can keep ignoring the value.
     */
    @Insert(onConflict = OnConflictStrategy.Companion.IGNORE)
    suspend fun insertLocalPlaylist(localPlaylist: LocalPlaylistEntity): Long

    /**
     * Creates a playlist and its `pair_song_local_playlist` rows in one transaction.
     *
     * [videoIds] must already be filtered down to ids that have a `song` row — the pair table has a
     * foreign key to `song.videoId` and the insert fails otherwise. Position is the index in
     * [videoIds], so the caller is responsible for handing over a contiguous list.
     *
     * @return the new playlist id, or -1 when the playlist row was not written.
     */
    @Transaction
    suspend fun insertLocalPlaylistWithTracks(
        localPlaylist: LocalPlaylistEntity,
        videoIds: List<String>,
    ): Long {
        val playlistId = insertLocalPlaylist(localPlaylist)
        if (playlistId == -1L) return -1L
        val addedAt = now()
        videoIds.forEachIndexed { index, videoId ->
            insertPairSongLocalPlaylist(
                PairSongLocalPlaylist(
                    playlistId = playlistId,
                    songId = videoId,
                    position = index,
                    inPlaylist = addedAt,
                ),
            )
        }
        return playlistId
    }

    @Query("DELETE FROM local_playlist WHERE id = :id")
    suspend fun deleteLocalPlaylist(id: Long)

    @Query("UPDATE local_playlist SET title = :title WHERE id = :id")
    suspend fun updateLocalPlaylistTitle(
        title: String,
        id: Long,
    )

    @Query("UPDATE local_playlist SET tracks = :tracks WHERE id = :id")
    suspend fun updateLocalPlaylistTracks(
        tracks: List<String>,
        id: Long,
    )

    @Query("UPDATE local_playlist SET thumbnail = :thumbnail WHERE id = :id")
    suspend fun updateLocalPlaylistThumbnail(
        thumbnail: String,
        id: Long,
    )

    @Query("UPDATE local_playlist SET inLibrary = :inLibrary WHERE id = :id")
    suspend fun updateLocalPlaylistInLibrary(
        inLibrary: LocalDateTime,
        id: Long,
    )

    @Query("UPDATE local_playlist SET downloadState = :downloadState, downloadedAt = :downloadedAt WHERE id = :id")
    suspend fun updateLocalPlaylistDownloadState(
        downloadState: Int,
        id: Long,
        downloadedAt: LocalDateTime? = if (downloadState == 3) now() else null,
    )

    @Query("SELECT * FROM local_playlist WHERE downloadState = 3 ORDER BY downloadedAt DESC LIMIT :limit OFFSET :offset")
    suspend fun getDownloadedLocalPlaylists(
        limit: Int,
        offset: Int,
    ): List<LocalPlaylistEntity>

    @Query("UPDATE local_playlist SET youtubePlaylistId = :youtubePlaylistId WHERE id = :id")
    suspend fun updateLocalPlaylistYouTubePlaylistId(
        id: Long,
        youtubePlaylistId: String?,
    )

    @Query("UPDATE local_playlist SET youtube_sync_state = :state WHERE id = :id")
    suspend fun updateLocalPlaylistYouTubePlaylistSyncState(
        id: Long,
        state: Int,
    )

    @Query("UPDATE local_playlist SET youtube_sync_state = 0, youtubePlaylistId = NULL WHERE id = :id")
    suspend fun unsyncLocalPlaylist(id: Long)

    @Query("SELECT downloadState FROM local_playlist WHERE id = :id")
    fun getDownloadStateFlowOfLocalPlaylist(id: Long): Flow<Int>

    @Query("SELECT tracks FROM local_playlist WHERE id = :id")
    fun getListTracksFlowOfLocalPlaylist(id: Long): Flow<List<String>>

    @Insert(onConflict = OnConflictStrategy.Companion.REPLACE)
    suspend fun insertLyrics(lyrics: LyricsEntity)

    @Query("SELECT * FROM lyrics WHERE videoId = :videoId")
    suspend fun getLyrics(videoId: String): LyricsEntity?

    @RawQuery
    suspend fun raw(supportSQLiteQuery: RoomRawQuery): Int

    suspend fun checkpoint() {
        raw(RoomRawQuery("pragma wal_checkpoint(full)"))
    }

    @Query("SELECT * FROM song WHERE downloadState = 1 OR downloadState = 2 ORDER BY downloadedAt ASC LIMIT :limit OFFSET :offset")
    suspend fun getPreparingSongs(
        limit: Int,
        offset: Int,
    ): List<SongEntity>

    @Insert(onConflict = OnConflictStrategy.Companion.REPLACE)
    suspend fun insertNewFormat(format: NewFormatEntity)

    @Update
    suspend fun updateNewFormat(format: NewFormatEntity)

    @Query("SELECT * FROM new_format WHERE videoId = :videoId")
    suspend fun getNewFormat(videoId: String): NewFormatEntity?

    @Query("SELECT * FROM new_format WHERE videoId = :videoId")
    fun getNewFormatAsFlow(videoId: String): Flow<NewFormatEntity?>

    @Insert(onConflict = OnConflictStrategy.Companion.REPLACE)
    suspend fun insertSongInfo(songInfo: SongInfoEntity)

    @Query("SELECT * FROM song_info WHERE videoId = :videoId")
    suspend fun getSongInfo(videoId: String): SongInfoEntity?

    @Insert(onConflict = OnConflictStrategy.Companion.REPLACE)
    suspend fun recoverQueue(queue: QueueEntity)

    @Query("DELETE FROM queue")
    suspend fun deleteQueue()

    @Query("SELECT * FROM queue LIMIT 1 OFFSET 0")
    suspend fun getQueue(): List<QueueEntity>

    @Query("SELECT * FROM local_playlist WHERE youtubePlaylistId = :youtubePlaylistId")
    suspend fun getLocalPlaylistByYoutubePlaylistId(youtubePlaylistId: String): LocalPlaylistEntity?

    @Insert(onConflict = OnConflictStrategy.Companion.REPLACE)
    suspend fun insertSetVideoId(setVideoIdEntity: SetVideoIdEntity)

    @Query("SELECT * FROM set_video_id WHERE videoId = :videoId")
    suspend fun getSetVideoId(videoId: String): SetVideoIdEntity?

    // PairSongLocalPlaylist
    @Insert(onConflict = OnConflictStrategy.Companion.REPLACE)
    suspend fun insertPairSongLocalPlaylist(pairSongLocalPlaylist: PairSongLocalPlaylist)

    @Query("SELECT * FROM pair_song_local_playlist WHERE songId = :videoId AND playlistId = :localPlaylistId LIMIT 1")
    suspend fun getPlaylistPairOfSong(
        videoId: String,
        localPlaylistId: Long,
    ): PairSongLocalPlaylist

    @Query("SELECT * FROM pair_song_local_playlist WHERE playlistId = :playlistId ORDER BY position ASC LIMIT :limit OFFSET :offset")
    suspend fun getPlaylistPairSong(
        playlistId: Long,
        limit: Int,
        offset: Int,
    ): List<PairSongLocalPlaylist>

    @Query("SELECT * FROM pair_song_local_playlist WHERE playlistId = :playlistId AND position in (:positionList)")
    suspend fun getPlaylistPairSongByListPosition(
        playlistId: Long,
        positionList: List<Int>,
    ): List<PairSongLocalPlaylist>

    @Query(
        "SELECT * FROM pair_song_local_playlist WHERE playlistId = :playlistId ORDER BY position " +
            "ASC LIMIT 50 OFFSET :offset",
    )
    suspend fun getPlaylistPairSongByOffset(
        playlistId: Long,
        offset: Int,
    ): List<PairSongLocalPlaylist>

    // Songs added together share a time, so a page runs on to the last song of its latest time.
    @Query(
        "SELECT * FROM pair_song_local_playlist WHERE playlistId = :playlistId AND inPlaylist > :cutPoint AND inPlaylist <= " +
            "(SELECT MAX(inPlaylist) FROM (SELECT inPlaylist FROM pair_song_local_playlist WHERE playlistId = :playlistId " +
            "AND inPlaylist > :cutPoint ORDER BY inPlaylist ASC LIMIT 50)) ORDER BY inPlaylist ASC, id ASC",
    )
    suspend fun getPlaylistPairSongByOlderFirst(
        playlistId: Long,
        cutPoint: LocalDateTime,
    ): List<PairSongLocalPlaylist>

    @Query(
        "SELECT * FROM pair_song_local_playlist WHERE playlistId = :playlistId AND inPlaylist < :cutPoint AND inPlaylist >= " +
            "(SELECT MIN(inPlaylist) FROM (SELECT inPlaylist FROM pair_song_local_playlist WHERE playlistId = :playlistId " +
            "AND inPlaylist < :cutPoint ORDER BY inPlaylist DESC LIMIT 50)) ORDER BY inPlaylist DESC, id DESC",
    )
    suspend fun getPlaylistPairSongByNewerFirst(
        playlistId: Long,
        cutPoint: LocalDateTime,
    ): List<PairSongLocalPlaylist>

    @Query(
        "SELECT * FROM pair_song_local_playlist WHERE playlistId = :playlistId ORDER BY inPlaylist DESC, id DESC LIMIT 1",
    )
    suspend fun getNewestPlaylistPairSong(playlistId: Long): PairSongLocalPlaylist?

    @Query(
        "UPDATE pair_song_local_playlist SET position = :newPosition WHERE playlistId = :playlistId AND songId = :videoId",
    )
    suspend fun editPositionOfSongInPlaylist(
        playlistId: Long,
        videoId: String,
        newPosition: Int,
    )

    @Query(
        "SELECT * FROM pair_song_local_playlist WHERE playlistId = :playlistId ORDER BY position ASC",
    )
    suspend fun getAllPlaylistPairSongByPosition(playlistId: Long): List<PairSongLocalPlaylist>

    @Query("UPDATE pair_song_local_playlist SET position = :position WHERE id = :id")
    suspend fun setPlaylistPairPosition(
        id: Int,
        position: Int,
    )

    /**
     * Moves one row of a playlist to the place another one holds, and the rows between them by one.
     * Positions are rewritten from 0 where they differ, which also closes gaps left by removed songs.
     */
    @Transaction
    suspend fun movePlaylistPair(
        playlistId: Long,
        movedId: Int,
        targetId: Int,
    ) {
        val pairs = getAllPlaylistPairSongByPosition(playlistId).toMutableList()
        val from = pairs.indexOfFirst { it.id == movedId }
        val to = pairs.indexOfFirst { it.id == targetId }
        if (from < 0 || to < 0 || from == to) return
        pairs.add(to, pairs.removeAt(from))
        pairs.forEachIndexed { index, pair ->
            if (pair.position != index) setPlaylistPairPosition(pair.id, index)
        }
    }

    @Query(
        "UPDATE pair_song_local_playlist SET position = position + 1 WHERE playlistId = :playlistId AND position >= :from AND position < :to",
    )
    suspend fun shiftPositionsForward(
        playlistId: Long,
        from: Int,
        to: Int,
    )

    @Query(
        "UPDATE pair_song_local_playlist SET position = position - 1 WHERE playlistId = :playlistId AND position > :from AND position <= :to",
    )
    suspend fun shiftPositionsBackward(
        playlistId: Long,
        from: Int,
        to: Int,
    )

    @Query(
        "SELECT * FROM pair_song_local_playlist WHERE playlistId = :playlistId AND position >= :from AND position < :to ORDER BY position " +
            "LIMIT 50",
    )
    suspend fun getPlaylistPairSongByFromToDesc(
        playlistId: Long,
        from: Int,
        to: Int,
    ): List<PairSongLocalPlaylist>

    @Query(
        "SELECT p.* FROM pair_song_local_playlist p JOIN song s ON p.songId = s.videoId WHERE" +
            " p.playlistId = :playlistId ORDER BY s.title ASC LIMIT 50 OFFSET :offset",
    )
    suspend fun getPlaylistPairSongByTitle(
        playlistId: Long,
        offset: Int,
    ): List<PairSongLocalPlaylist>

    /**
     * The first [limit] different song covers of a playlist, in playlist order. Grouping on the
     * cover keeps an album added whole from filling every slot with the same picture.
     */
    @Query(
        "SELECT s.thumbnails FROM pair_song_local_playlist p JOIN song s ON p.songId = s.videoId WHERE" +
            " p.playlistId = :playlistId AND s.thumbnails IS NOT NULL AND s.thumbnails != ''" +
            " GROUP BY s.thumbnails ORDER BY MIN(p.position) ASC LIMIT :limit",
    )
    suspend fun getPlaylistCoverThumbnails(
        playlistId: Long,
        limit: Int,
    ): List<String>

    @Query(
        "DELETE FROM pair_song_local_playlist WHERE songId = :videoId AND playlistId = :playlistId",
    )
    suspend fun deletePairSongLocalPlaylist(
        playlistId: Long,
        videoId: String,
    )

    // GoogleAccountEntity
    @Insert(onConflict = OnConflictStrategy.Companion.REPLACE)
    suspend fun insertGoogleAccount(googleAccountEntity: GoogleAccountEntity): Long

    @Query("SELECT * FROM googleaccountentity")
    suspend fun getAllGoogleAccount(): List<GoogleAccountEntity>

    @Query("SELECT * FROM googleaccountentity WHERE isUsed = 1")
    suspend fun getUsedGoogleAccount(): GoogleAccountEntity?

    @Query("UPDATE googleaccountentity SET isUsed = :isUsed WHERE email = :email")
    suspend fun updateGoogleAccountUsed(
        isUsed: Boolean,
        email: String,
    ): Int

    @Query("DELETE FROM googleaccountentity WHERE email = :email")
    suspend fun deleteGoogleAccount(email: String)

    @Query("UPDATE song SET inLibrary = :inLibrary WHERE videoId = :videoId")
    suspend fun setInLibrary(
        videoId: String,
        inLibrary: LocalDateTime,
    )

    @Insert(onConflict = OnConflictStrategy.Companion.REPLACE)
    suspend fun insertFollowedArtistSingleAndAlbum(followedArtistSingleAndAlbum: FollowedArtistSingleAndAlbum)

    @Query("SELECT * FROM followed_artist_single_and_album WHERE channelId = :channelId")
    suspend fun getFollowedArtistSingleAndAlbum(channelId: String): FollowedArtistSingleAndAlbum?

    @Query("DELETE FROM followed_artist_single_and_album WHERE channelId = :channelId")
    suspend fun deleteFollowedArtistSingleAndAlbum(channelId: String)

    @Query("SELECT * FROM followed_artist_single_and_album LIMIT :limit OFFSET :offset")
    suspend fun getAllFollowedArtistSingleAndAlbum(
        limit: Int,
        offset: Int,
    ): List<FollowedArtistSingleAndAlbum>

    @Insert
    suspend fun insertNotification(notificationEntity: NotificationEntity)

    @Query("SELECT * FROM notification ORDER BY time DESC LIMIT 100")
    suspend fun getAllNotification(): List<NotificationEntity>

    @Query("SELECT * FROM notification ORDER BY time DESC LIMIT 100")
    fun observeAllNotification(): Flow<List<NotificationEntity>>

    @Query("SELECT COUNT(*) FROM notification WHERE link = :link")
    suspend fun countNotificationByLink(link: String): Int

    @Query("DELETE FROM notification WHERE id = :id")
    suspend fun deleteNotification(id: Long)

    @Insert(onConflict = OnConflictStrategy.Companion.REPLACE)
    suspend fun insertTranslatedLyrics(translatedLyricsEntity: TranslatedLyricsEntity)

    @Query("SELECT * FROM translated_lyrics WHERE videoId = :videoId AND language = :language")
    suspend fun getTranslatedLyrics(
        videoId: String,
        language: String = "en",
    ): TranslatedLyricsEntity?

    @Query("DELETE FROM translated_lyrics WHERE videoId = :videoId AND language = :language")
    suspend fun removeTranslatedLyrics(
        videoId: String,
        language: String,
    )

    // Insert methods
    @Insert(onConflict = OnConflictStrategy.Companion.REPLACE)
    suspend fun insertPodcast(podcast: PodcastsEntity): Long

    @Insert(onConflict = OnConflictStrategy.Companion.REPLACE)
    suspend fun insertEpisodes(episodes: List<EpisodeEntity>): List<Long>

    // Get methods
    @Transaction
    @Query("SELECT * FROM podcast_table WHERE podcastId = :podcastId")
    suspend fun getPodcastWithEpisodes(podcastId: String): PodcastWithEpisodes?

    @Transaction
    @Query("SELECT * FROM podcast_table ORDER BY inLibrary DESC LIMIT :limit OFFSET :offset")
    suspend fun getAllPodcastWithEpisodes(
        limit: Int,
        offset: Int,
    ): List<PodcastWithEpisodes>

    @Query("SELECT * FROM podcast_table ORDER BY inLibrary DESC LIMIT :limit OFFSET 0")
    suspend fun getAllPodcasts(limit: Int): List<PodcastsEntity>

    @Query("SELECT * FROM podcast_table WHERE podcastId = :podcastId")
    suspend fun getPodcast(podcastId: String): PodcastsEntity?

    @Query("SELECT * FROM podcast_episode_table WHERE podcastId = :podcastId LIMIT :limit OFFSET :offset")
    suspend fun getPodcastEpisodes(
        podcastId: String,
        limit: Int,
        offset: Int,
    ): List<EpisodeEntity>

    @Query("SELECT * FROM podcast_episode_table WHERE videoId = :videoId")
    suspend fun getEpisode(videoId: String): EpisodeEntity?

    @Query("SELECT * FROM podcast_table WHERE isFavorite = 1 ORDER BY favoriteTime DESC LIMIT :limit OFFSET :offset")
    suspend fun getFavoritePodcasts(
        limit: Int,
        offset: Int,
    ): List<PodcastsEntity>

    @Query("UPDATE podcast_table SET inLibrary = :inLibrary WHERE podcastId = :id")
    suspend fun updatePodcastInLibrary(
        id: String,
        inLibrary: LocalDateTime,
    ): Int

    // Delete methods
    @Query("DELETE FROM podcast_table WHERE podcastId = :podcastId")
    suspend fun deletePodcast(podcastId: String): Int

    // Your YouTube Playlist list
    @Insert(onConflict = REPLACE)
    suspend fun insertYourYouTubePlaylist(yourYouTubePlaylist: YourYouTubePlaylistList)

    @Query("SELECT * FROM your_youtube_playlist_list WHERE emailPageId = :emailPageId LIMIT 1")
    suspend fun getYourYouTubePlaylistList(emailPageId: String): YourYouTubePlaylistList?

    @Query("DELETE FROM your_youtube_playlist_list")
    suspend fun deleteAllYourYouTubePlaylist()

    // Playback Event
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertPlaybackEvent(playbackEventEntity: PlaybackEventEntity): Long

    @Insert
    suspend fun insertEventArtist(eventArtist: EventArtistEntity)

    @Transaction
    suspend fun insertPlaybackWithArtists(
        videoId: String,
        channelIds: List<String>,
        albumBrowseId: String?,
        durationSecond: Long,
        listenedSecond: Long,
    ): Long {
        val timestamp = now()

        val eventId =
            insertPlaybackEvent(
                PlaybackEventEntity(
                    timestamp = timestamp,
                    videoId = videoId,
                    albumBrowseId = albumBrowseId,
                    durationSecond = durationSecond,
                    listenedSecond = listenedSecond,
                ),
            )

        channelIds.forEach { channelId ->
            insertEventArtist(
                EventArtistEntity(
                    eventId = eventId,
                    channelId = channelId,
                    timestamp = timestamp,
                ),
            )
        }
        return eventId
    }

    @Query("SELECT * FROM playback_event ORDER BY timestamp DESC LIMIT :limit OFFSET :offset")
    suspend fun getPlaybackEventsByOffset(
        offset: Int,
        limit: Int,
    ): List<PlaybackEventEntity>

    @Query("SELECT * FROM playback_event WHERE timestamp > :cutoffTimestamp ORDER BY timestamp DESC LIMIT :limit OFFSET :offset")
    suspend fun getPlaybackEventsByOffsetAndTimestamp(
        offset: Int,
        limit: Int,
        cutoffTimestamp: LocalDateTime,
    ): List<PlaybackEventEntity>

    @Query("DELETE FROM playback_event WHERE timestamp < :cutoffTimestamp")
    suspend fun deleteOldPlaybackEvents(cutoffTimestamp: LocalDateTime)

    // Query event
    @Query(
        "SELECT \n" +
            "  videoId,\n" +
            "  COUNT(*) AS playCount,\n" +
            "  SUM(listenedSecond) AS totalListeningTime\n" +
            "FROM playback_event\n" +
            "WHERE timestamp BETWEEN :startTimestamp AND :endTimestamp\n" +
            "GROUP BY videoId\n" +
            "ORDER BY playCount DESC\n" +
            "LIMIT 100",
    )
    suspend fun queryTopPlayedSongsInRange(
        startTimestamp: LocalDateTime,
        endTimestamp: LocalDateTime,
    ): List<TopPlayedTracks>

    @Query(
        "SELECT channelId, COUNT(*) AS playCount FROM event_artist" +
            " WHERE timestamp BETWEEN :startTimestamp AND :endTimestamp" +
            " GROUP BY channelId" + " ORDER BY playCount DESC" +
            " LIMIT 100",
    )
    suspend fun queryTopArtistsInRange(
        startTimestamp: LocalDateTime,
        endTimestamp: LocalDateTime,
    ): List<TopPlayedArtist>

    @Query(
        "SELECT \n" +
            "  albumBrowseId,\n" +
            "  COUNT(*) AS playCount\n" +
            "FROM playback_event\n" +
            "WHERE timestamp BETWEEN :startTimestamp AND :endTimestamp\n" +
            "AND albumBrowseId IS NOT NULL " +
            "GROUP BY albumBrowseId\n" +
            "ORDER BY playCount DESC\n" +
            "LIMIT 100",
    )
    suspend fun queryTopAlbumsInRange(
        startTimestamp: LocalDateTime,
        endTimestamp: LocalDateTime,
    ): List<TopPlayedAlbum>

    @Query("SELECT COUNT(DISTINCT videoId) FROM playback_event")
    suspend fun getDistinctPlayedSongCount(): Long

    // event_artist holds one row per artist per play, so artists are counted by id, not by row.
    @Query("SELECT COUNT(DISTINCT channelId) FROM event_artist")
    suspend fun getDistinctPlayedArtistCount(): Long

    @Query("SELECT SUM(listenedSecond) FROM playback_event")
    suspend fun getTotalListeningTimeInSeconds(): Long

    @Query("SELECT COUNT(*) FROM playback_event WHERE timestamp BETWEEN :startTimestamp AND :endTimestamp")
    suspend fun getPlaybackEventCountInRange(
        startTimestamp: LocalDateTime,
        endTimestamp: LocalDateTime,
    ): Long
}