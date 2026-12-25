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

    override suspend fun load(params: LoadParams<Long>): LoadResult<Long, Pair<SongEntity, PairSongLocalPlaylist>> {
        return try {
            val currentPage = params.key ?: 0L
            val timestamp =
                if (currentPage == 0L && filter == FilterState.NewerFirst) {
                    val newestPair =
                        localDataSource.getNewestPlaylistPairSong(playlistId = playlistId)
                    newestPair?.inPlaylist
                } else {
                    converter.fromTimestamp(currentPage)
                }
            val pairs =
                localDataSource
                    .getPlaylistPairSongByTime(
                        playlistId = playlistId,
                        filterState = filter,
                        localDateTime = timestamp ?: throw Exception("Invalid timestamp"),
                    ).let {
                        if (currentPage == 0L && filter == FilterState.NewerFirst) {
                            val newestPair =
                                listOfNotNull(
                                    localDataSource.getNewestPlaylistPairSong(playlistId = playlistId),
                                )
                            newestPair + (it ?: emptyList())
                        } else {
                            it
                        }
                    }
            Logger.d("LocalPlaylistPagingSource", "load: $pairs")
            val songs =
                localDataSource
                    .getSongByListVideoIdFull(
                        pairs?.map { it.songId } ?: emptyList(),
                    )
            val idValue = songs.associateBy { it.videoId }
            val sorted =
                (pairs ?: mutableListOf<PairSongLocalPlaylist>()).mapNotNull {
                    idValue[it.songId]?.let { songEntity ->
                        Pair(songEntity, it)
                    }
                }
            Logger.d("LocalPlaylistPagingSource", "load: $songs")
            val nextKey =
                pairs?.lastOrNull()?.inPlaylist.let {
                    converter.dateToTimestamp(it)
                }
            return LoadResult.Page(
                data = sorted,
                prevKey = null,
                nextKey =
                    if (songs.isEmpty()) {
                        null
                    } else if (nextKey == currentPage) {
                        null
                    } else {
                        nextKey
                    },
            )
        } catch (e: Exception) {
            Logger.e("LocalPlaylistPagingSource", "load: ${e.printStackTrace()}")
            LoadResult.Error(e)
        }
    }
}