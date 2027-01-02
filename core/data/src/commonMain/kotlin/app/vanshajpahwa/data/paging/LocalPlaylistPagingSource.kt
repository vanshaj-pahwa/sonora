package app.vanshajpahwa.data.paging

import androidx.paging.PagingSource
import androidx.paging.PagingState
import app.vanshajpahwa.data.db.Converters
import app.vanshajpahwa.data.db.datasource.LocalDataSource
import app.vanshajpahwa.domain.data.entities.PairSongLocalPlaylist
import app.vanshajpahwa.domain.data.entities.SongEntity
import app.vanshajpahwa.domain.utils.FilterState
import app.vanshajpahwa.logger.Logger

/** Rows in one page of getPlaylistPairSongByOffset. */
private const val PAGE_ROWS = 50

/** Ids per song lookup, below the bound variable limit of older SQLite versions. */
private const val SONG_QUERY_LIMIT = 500

internal class LocalPlaylistPagingSource(
    private val playlistId: Long,
    private val filter: FilterState,
    private val localDataSource: LocalDataSource,
) : PagingSource<Int, Pair<SongEntity, PairSongLocalPlaylist>>() {
    // Keys are page numbers and the anchor is a row number.
    override fun getRefreshKey(state: PagingState<Int, Pair<SongEntity, PairSongLocalPlaylist>>): Int? =
        state.anchorPosition?.let { it / PAGE_ROWS }

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, Pair<SongEntity, PairSongLocalPlaylist>> {
        return try {
            val currentPage = params.key ?: 0
            // A refresh loads everything down to the page on screen, so the list keeps its place.
            val firstPage = if (params is LoadParams.Refresh) 0 else currentPage
            val pairs =
                (firstPage..currentPage).flatMap { page ->
                    localDataSource
                        .getPlaylistPairSongByOffset(
                            playlistId = playlistId,
                            filterState = filter,
                            offset = page,
                        ).orEmpty()
                }
            Logger.d("LocalPlaylistPagingSource", "load: $pairs")
            val songs =
                pairs
                    .map { it.songId }
                    .chunked(SONG_QUERY_LIMIT)
                    .flatMap { localDataSource.getSongByListVideoIdFull(it) }
            val idValue = songs.associateBy { it.videoId }
            val sorted =
                pairs.mapNotNull {
                    idValue[it.songId]?.let { songEntity ->
                        Pair(songEntity, it)
                    }
                }
            Logger.d("LocalPlaylistPagingSource", "load: $songs")
            return LoadResult.Page(
                data = sorted,
                prevKey = if (firstPage == 0) null else firstPage - 1,
                nextKey = if (songs.isEmpty()) null else currentPage + 1,
            )
        } catch (e: Exception) {
            Logger.e("LocalPlaylistPagingSource", "load: ${e.printStackTrace()}")
            LoadResult.Error(e)
        }
    }
}

internal class LocalPlaylistTimeBasedPagingSource(
    private val playlistId: Long,
    private val filter: FilterState,
    private val localDataSource: LocalDataSource,
) : PagingSource<Long, Pair<SongEntity, PairSongLocalPlaylist>>() {
    val converter = Converters()

    override fun getRefreshKey(state: PagingState<Long, Pair<SongEntity, PairSongLocalPlaylist>>): Long? =
        state.anchorPosition?.let { anchor ->
            state.closestItemToPosition(anchor)?.let { (_, pair) ->
                converter.dateToTimestamp(pair.inPlaylist)
            }
        }

    /** The time before the first song. The query leaves out the time it is given. */
    private suspend fun start(): Long =
        if (filter == FilterState.NewerFirst) {
            converter.dateToTimestamp(localDataSource.getNewestPlaylistPairSong(playlistId)?.inPlaylist)?.plus(1) ?: 0L
        } else {
            0L
        }

    private suspend fun page(after: Long): List<PairSongLocalPlaylist> =
        localDataSource
            .getPlaylistPairSongByTime(
                playlistId = playlistId,
                filterState = filter,
                localDateTime = converter.fromTimestamp(after) ?: throw Exception("Invalid timestamp"),
            ).orEmpty()

    private fun List<PairSongLocalPlaylist>.lastTime(): Long? = converter.dateToTimestamp(lastOrNull()?.inPlaylist)

    private fun isAtOrPast(
        time: Long,
        place: Long,
    ) = if (filter == FilterState.NewerFirst) time <= place else time >= place

    override suspend fun load(params: LoadParams<Long>): LoadResult<Long, Pair<SongEntity, PairSongLocalPlaylist>> {
        return try {
            val key = params.key
            val pairs = mutableListOf<PairSongLocalPlaylist>()
            if (params is LoadParams.Refresh || key == null) {
                // A refresh loads everything down to the song on screen, so none above it is missing.
                var after = start()
                do {
                    val page = page(after)
                    pairs += page
                    after = page.lastTime() ?: break
                } while (key != null && !isAtOrPast(after, key))
            } else {
                pairs += page(key)
            }
            val idValue =
                pairs
                    .map { it.songId }
                    .chunked(SONG_QUERY_LIMIT)
                    .flatMap { localDataSource.getSongByListVideoIdFull(it) }
                    .associateBy { it.videoId }
            val nextKey = pairs.lastTime()
            return LoadResult.Page(
                data = pairs.mapNotNull { pair -> idValue[pair.songId]?.let { it to pair } },
                prevKey = null,
                nextKey = nextKey?.takeIf { it != key || params is LoadParams.Refresh },
            )
        } catch (e: Exception) {
            Logger.e("LocalPlaylistPagingSource", "load: ${e.printStackTrace()}")
            LoadResult.Error(e)
        }
    }
}