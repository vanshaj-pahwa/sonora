package app.vanshajpahwa.sonora.viewModel

import androidx.lifecycle.viewModelScope
import app.vanshajpahwa.domain.data.entities.ArtistEntity
import app.vanshajpahwa.domain.data.entities.NotificationEntity
import app.vanshajpahwa.domain.manager.DataStoreManager
import app.vanshajpahwa.domain.repository.ArtistRepository
import app.vanshajpahwa.domain.repository.CommonRepository
import app.vanshajpahwa.domain.repository.SongRepository
import app.vanshajpahwa.sonora.utils.ReleaseCheck
import app.vanshajpahwa.sonora.viewModel.base.BaseViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDate
import org.koin.core.component.inject

private const val SIGN_IN_OFFER_HIDDEN_KEY = "whats_new_sign_in_offer_hidden"

/** One row of the What's new page. [key] is unique down the whole list. */
sealed interface WhatsNewEntry {
    val key: String
}

data class WhatsNewRelease(
    override val key: String,
    val browseId: String,
    val title: String,
    val thumbnail: String?,
    val isAlbum: Boolean,
    val artistName: String,
    val artistChannelId: String,
    val artistThumbnail: String?,
) : WhatsNewEntry

data class WhatsNewBlogPost(
    override val key: String,
    val notification: NotificationEntity,
) : WhatsNewEntry

/** Everything found on one calendar day, newest first. */
data class WhatsNewDay(
    val date: LocalDate,
    val entries: List<WhatsNewEntry>,
)

class NotificationViewModel(
    commonRepository: CommonRepository,
) : BaseViewModel() {
    private val artistRepository: ArtistRepository by inject()
    private val songRepository: SongRepository by inject()
    private val dataStoreManager: DataStoreManager by inject()

    /** Null until the first read. Collected from the table, so a release found meanwhile appears. */
    val days: StateFlow<List<WhatsNewDay>?> =
        commonRepository
            .observeNotifications()
            .map { notifications -> notifications.toDays() }
            .stateIn<List<WhatsNewDay>?>(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    private val _followsNobody = MutableStateFlow(false)
    val followsNobody: StateFlow<Boolean> = _followsNobody

    val releaseAlertsEnabled: StateFlow<Boolean> =
        dataStoreManager.releaseAlertsEnabled
            .map { it == DataStoreManager.TRUE }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), false)

    /**
     * Whether the page ends with the offer to sign in: only for someone signed out who has not
     * hidden it. False until both have been read, so it never shows and then goes.
     */
    val signInOfferVisible: StateFlow<Boolean> =
        combine(
            dataStoreManager.loggedIn,
            dataStoreManager.getString(SIGN_IN_OFFER_HIDDEN_KEY),
        ) { loggedIn, hidden ->
            loggedIn != DataStoreManager.TRUE && hidden != "true"
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), false)

    fun hideSignInOffer() {
        viewModelScope.launch { dataStoreManager.putString(SIGN_IN_OFFER_HIDDEN_KEY, "true") }
    }

    /** True while the followed artists are being asked for new releases. */
    val checking: StateFlow<Boolean> = ReleaseCheck.running

    /**
     * The most played artists, offered to follow when the page opens with nobody followed. Empty
     * when someone is, and when there is no listening history to rank.
     */
    private val _suggestedArtists = MutableStateFlow<List<ArtistEntity>>(emptyList())
    val suggestedArtists: StateFlow<List<ArtistEntity>> = _suggestedArtists

    /** Channel ids of the [suggestedArtists] followed from this page. */
    private val _followedSuggestions = MutableStateFlow<Set<String>>(emptySet())
    val followedSuggestions: StateFlow<Set<String>> = _followedSuggestions

    init {
        // Opening the page asks for a check. Whether one is due is decided there.
        ReleaseCheck.requestIfDue()
        viewModelScope.launch {
            val nobody = artistRepository.getFollowedArtists().firstOrNull().isNullOrEmpty()
            _followsNobody.value = nobody
            if (nobody) _suggestedArtists.value = topArtistsFromHistory()
        }
    }

    /**
     * The same ranking as Home's top artists row, read from the database only. An artist with no
     * stored row yet is shown by name, without a photo.
     */
    private suspend fun topArtistsFromHistory(): List<ArtistEntity> {
        val played = songRepository.getMostPlayedSongs().firstOrNull().orEmpty()
        return tallyTopArtists(played)
            .map { tally ->
                val stored = tally.ids.mapNotNull { artistRepository.getArtistById(it).firstOrNull() }
                stored.firstOrNull { !it.thumbnails.isNullOrBlank() }
                    ?: stored.firstOrNull()
                    ?: ArtistEntity(channelId = tally.ids.first(), name = tally.name, thumbnails = null)
            }.distinctBy { it.channelId }
    }

    /** Follows or unfollows one of [suggestedArtists] with the call the artist page uses. */
    fun setSuggestionFollowed(
        artist: ArtistEntity,
        followed: Boolean,
    ) {
        viewModelScope.launch {
            _followedSuggestions.update { if (followed) it + artist.channelId else it - artist.channelId }
            // Following updates a stored row, and an artist known only from song credits has none.
            if (followed) artistRepository.insertArtist(artist)
            artistRepository.updateFollowedStatus(artist.channelId, if (followed) 1 else 0)
        }
    }

    fun setReleaseAlertsEnabled(enabled: Boolean) {
        viewModelScope.launch { dataStoreManager.setReleaseAlertsEnabled(enabled) }
    }
}

private fun List<NotificationEntity>.toDays(): List<WhatsNewDay> {
    // A release can be stored twice if a check was interrupted between its two writes. Walking
    // newest first and remembering ids keeps the most recent copy only.
    val seen = mutableSetOf<String>()
    return sortedByDescending { it.time }
        .groupBy { it.time.date }
        .map { (date, notifications) ->
            WhatsNewDay(date = date, entries = notifications.flatMap { it.toEntries(seen) })
        }.filter { it.entries.isNotEmpty() }
}

private fun NotificationEntity.toEntries(seen: MutableSet<String>): List<WhatsNewEntry> {
    if (type == NotificationEntity.TYPE_BLOG) {
        return listOf(WhatsNewBlogPost(key = "blog-$id", notification = this))
    }
    return single.mapNotNull { it.toRelease(this, isAlbum = false, seen) } +
        album.mapNotNull { it.toRelease(this, isAlbum = true, seen) }
}

private fun Map<String, String>.toRelease(
    source: NotificationEntity,
    isAlbum: Boolean,
    seen: MutableSet<String>,
): WhatsNewRelease? {
    val browseId = this["browseId"].orEmpty()
    if (browseId.isBlank() || !seen.add(browseId)) return null
    return WhatsNewRelease(
        key = "release-${source.id}-$browseId",
        browseId = browseId,
        title = this["title"].orEmpty(),
        thumbnail = this["thumbnails"]?.takeIf { it.isNotBlank() },
        isAlbum = isAlbum,
        artistName = source.name,
        artistChannelId = source.channelId,
        artistThumbnail = source.thumbnail,
    )
}
