package app.vanshajpahwa.sonora.viewModel

import androidx.lifecycle.viewModelScope
import app.vanshajpahwa.domain.data.entities.NotificationEntity
import app.vanshajpahwa.domain.manager.DataStoreManager
import app.vanshajpahwa.domain.repository.ArtistRepository
import app.vanshajpahwa.domain.repository.CommonRepository
import app.vanshajpahwa.sonora.viewModel.base.BaseViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDate
import org.koin.core.component.inject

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

    init {
        viewModelScope.launch {
            _followsNobody.value = artistRepository.getFollowedArtists().firstOrNull().isNullOrEmpty()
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
