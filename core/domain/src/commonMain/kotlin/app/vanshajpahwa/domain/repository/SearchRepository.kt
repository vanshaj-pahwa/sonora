package app.vanshajpahwa.domain.repository

import app.vanshajpahwa.domain.data.entities.SearchHistory
import app.vanshajpahwa.domain.data.model.searchResult.SearchSuggestions
import app.vanshajpahwa.domain.data.model.searchResult.albums.AlbumsResult
import app.vanshajpahwa.domain.data.model.searchResult.artists.ArtistsResult
import app.vanshajpahwa.domain.data.model.searchResult.playlists.PlaylistsResult
import app.vanshajpahwa.domain.data.model.searchResult.songs.SongsResult
import app.vanshajpahwa.domain.data.model.searchResult.videos.VideosResult
import app.vanshajpahwa.domain.utils.Resource
import kotlinx.coroutines.flow.Flow

interface SearchRepository {
    fun getSearchHistory(): Flow<List<SearchHistory>>

    fun insertSearchHistory(searchHistory: SearchHistory): Flow<Long>

    suspend fun deleteSearchHistory()

    /** Removes a single past query, for the delete control on its row. */
    suspend fun deleteSearchHistoryItem(query: String)

    /** YouTube's "Did you mean" correction for [query], or null. */
    fun getSearchCorrection(query: String): Flow<String?>

    /** The song YouTube Music puts above all other results, or null. */
    suspend fun getTopSong(query: String): SongsResult?

    /**
     * Each of the [morePages] after the first one takes a request of its own.
     * With a login YouTube may leave official songs out; [withLogin] false asks as a visitor.
     */
    fun getSearchDataSong(
        query: String,
        morePages: Int = 2,
        withLogin: Boolean = true,
    ): Flow<Resource<ArrayList<SongsResult>>>

    fun getSearchDataVideo(query: String): Flow<Resource<ArrayList<VideosResult>>>

    fun getSearchDataPodcast(query: String): Flow<Resource<ArrayList<PlaylistsResult>>>

    fun getSearchDataFeaturedPlaylist(
        query: String,
        morePages: Int = 2,
    ): Flow<Resource<ArrayList<PlaylistsResult>>>

    fun getSearchDataArtist(
        query: String,
        morePages: Int = 2,
    ): Flow<Resource<ArrayList<ArtistsResult>>>

    fun getSearchDataAlbum(
        query: String,
        morePages: Int = 2,
    ): Flow<Resource<ArrayList<AlbumsResult>>>

    fun getSearchDataPlaylist(
        query: String,
        morePages: Int = 2,
    ): Flow<Resource<ArrayList<PlaylistsResult>>>

    fun getSuggestQuery(query: String): Flow<Resource<SearchSuggestions>>
}