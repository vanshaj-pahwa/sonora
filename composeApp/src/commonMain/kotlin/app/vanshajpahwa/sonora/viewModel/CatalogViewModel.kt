package app.vanshajpahwa.sonora.viewModel

import androidx.lifecycle.viewModelScope
import app.vanshajpahwa.domain.data.entities.AlbumEntity
import app.vanshajpahwa.domain.data.entities.PodcastsEntity
import app.vanshajpahwa.domain.data.model.home.Content
import app.vanshajpahwa.domain.data.model.home.HomeItem
import app.vanshajpahwa.domain.manager.DataStoreManager
import app.vanshajpahwa.domain.repository.AlbumRepository
import app.vanshajpahwa.domain.repository.HomeRepository
import app.vanshajpahwa.domain.repository.PodcastRepository
import app.vanshajpahwa.sonora.ui.navigation.destination.list.CatalogDestination
import app.vanshajpahwa.sonora.viewModel.base.BaseViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import org.koin.core.component.inject

/** Verified against the live API: both return 200 with carousel shelves parseMixedContent handles. */
private const val PODCASTS_BROWSE_ID = "FEmusic_podcasts"
private const val NEW_RELEASES_BROWSE_ID = "FEmusic_new_releases"

/**
 * Backs the Albums, Podcasts and New releases catalog pages.
 *
 * Both come back as ordinary [HomeItem] shelves, so the screen renders them with the same components
 * the feed uses and nothing new had to be parsed.
 *
 * Neither page has a separate "logged in" and "logged out" code path, deliberately. YouTube already
 * personalises these responses when a cookie is present and serves popular content when it is not,
 * so branching here would only duplicate a decision the server has already made, and would drift the
 * moment YouTube changed it.
 */
class CatalogViewModel(
    private val homeRepository: HomeRepository,
    private val dataStoreManager: DataStoreManager,
    private val albumRepository: AlbumRepository,
) : BaseViewModel() {
    // Local sections. The browse only ever returns one shelf for albums, so these are what give the
    // page more than a single row. Both are hidden entirely when empty, so a new user sees the
    // browse shelf alone rather than two empty headings.
    val savedAlbums: StateFlow<List<AlbumEntity>> =
        albumRepository
            .getLikedAlbums()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val recentAlbums: StateFlow<List<AlbumEntity>> =
        albumRepository
            .getAllAlbums(20)
            .map { albums -> albums.sortedByDescending { it.inLibrary } }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val podcastRepository: PodcastRepository by inject()

    /** The podcasts marked as favourite, newest first. Only the Podcasts page lists them. */
    val favoritePodcasts: StateFlow<List<PodcastsEntity>> =
        podcastRepository
            .getFavoritePodcasts()
            .map { podcasts -> podcasts.sortedByDescending { it.favoriteTime } }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _shelves: MutableStateFlow<List<HomeItem>> = MutableStateFlow(emptyList())
    val shelves: StateFlow<List<HomeItem>> = _shelves

    /** The new music videos shelf, kept apart from [shelves] because it is listed and sorted. */
    private val _videos: MutableStateFlow<HomeItem?> = MutableStateFlow(null)
    val videos: StateFlow<HomeItem?> = _videos

    private val _isLoading: MutableStateFlow<Boolean> = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _errorMessage: MutableStateFlow<String?> = MutableStateFlow(null)
    val errorMessage: StateFlow<String?> = _errorMessage

    private var loadedType: String? = null

    fun load(
        type: String,
        viewString: String,
        songString: String,
        newReleaseString: String,
        musicVideoString: String,
    ) {
        if (loadedType == type) return
        loadedType = type
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            val browseId =
                if (type == CatalogDestination.PODCASTS) PODCASTS_BROWSE_ID else NEW_RELEASES_BROWSE_ID
            val result = homeRepository.getBrowseShelves(browseId, viewString, songString).firstOrNull()
            val returned = result?.data.orEmpty().filter { it.contents.isNotEmpty() }
            // Recognised by what it holds rather than by its title, which arrives translated.
            val videoShelf =
                returned
                    .takeIf { type == CatalogDestination.NEW_RELEASES }
                    ?.firstOrNull { shelf -> shelf.contents.all { !it?.videoId.isNullOrEmpty() } }
            _videos.value = videoShelf
            val shelves =
                returned
                    .filter { it !== videoShelf }
                    .let { all ->
                        // The new releases page carries a music videos shelf beside the albums one,
                        // and videos are not albums. Matched on the returned wording rather than the
                        // app's own string, because this is YouTube's title, not ours.
                        if (type == CatalogDestination.ALBUMS) {
                            all.filterNot { it.title.contains("video", ignoreCase = true) }
                        } else {
                            // Podcasts are shown whole: popular shows, popular episodes and every
                            // genre carousel YouTube returns. Nothing is dropped.
                            all
                        }
                    }
            if (shelves.isEmpty() && videoShelf == null) {
                log("Catalog $type failed to load: ${result?.message}")
                _errorMessage.value = result?.message
                _shelves.value = emptyList()
                // Forget the type, so asking for it again loads it instead of returning early.
                loadedType = null
            } else {
                _shelves.value = shelves
            }
            _isLoading.value = false
        }
    }
}

/**
 * The number in a view count such as "553K views" or "1,204 views", for sorting.
 *
 * Null when the text does not start with a number: YouTube sends no count for some videos, and a
 * count written out in another language's words cannot be ranked from here.
 */
internal fun viewCountOf(text: String?): Long? {
    val trimmed = text?.trim().orEmpty()
    val end = trimmed.indexOfFirst { !it.isDigit() && it != '.' && it != ',' }.let { if (it == -1) trimmed.length else it }
    if (end == 0) return null
    val digits = trimmed.substring(0, end)
    val unit =
        when (trimmed.getOrNull(end)?.uppercaseChar()) {
            'K' -> 1_000L
            'M' -> 1_000_000L
            'B' -> 1_000_000_000L
            else -> return digits.filter { it.isDigit() }.toLongOrNull()
        }
    return digits.replace(',', '.').toDoubleOrNull()?.let { (it * unit).toLong() }
}
