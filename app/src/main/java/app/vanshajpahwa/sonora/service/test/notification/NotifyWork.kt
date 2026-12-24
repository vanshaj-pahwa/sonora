package app.vanshajpahwa.sonora.service.test.notification

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import app.vanshajpahwa.domain.data.entities.ArtistEntity
import app.vanshajpahwa.domain.data.entities.FollowedArtistSingleAndAlbum
import app.vanshajpahwa.domain.data.entities.NotificationEntity
import app.vanshajpahwa.domain.data.model.searchResult.albums.AlbumsResult
import app.vanshajpahwa.domain.extension.now
import app.vanshajpahwa.domain.manager.DataStoreManager
import app.vanshajpahwa.domain.repository.AlbumRepository
import app.vanshajpahwa.domain.repository.ArtistRepository
import app.vanshajpahwa.domain.repository.CommonRepository
import app.vanshajpahwa.logger.Logger
import app.vanshajpahwa.sonora.utils.ReleaseAlertItem
import app.vanshajpahwa.sonora.utils.buildReleaseAlertText
import app.vanshajpahwa.sonora.viewModel.MoreAlbumsViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.withContext
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import java.time.LocalDate

/**
 * Checks every followed artist for albums and singles that were not there on the previous check.
 *
 * What it finds is written to the notification table, which the What's new page reads. A system
 * notification is posted only when release alerts are turned on, and at most once a day.
 */
class NotifyWork(
    context: Context,
    params: WorkerParameters,
) : CoroutineWorker(context, params),
    KoinComponent {
    private val albumRepository: AlbumRepository by inject()
    private val artistRepository: ArtistRepository by inject()
    private val commonRepository: CommonRepository by inject()
    private val dataStoreManager: DataStoreManager by inject()

    override suspend fun doWork(): Result =
        withContext(Dispatchers.IO) {
            val artists = artistRepository.getFollowedArtists().firstOrNull().orEmpty()
            val baselines = albumRepository.getAllFollowedArtistSingleAndAlbums().firstOrNull().orEmpty()
            Logger.w(TAG, "doWork: ${artists.size} followed artists, ${baselines.size} baselines")

            // An artist followed again later has to start from a fresh baseline. With the old one
            // kept, everything released while they were unfollowed would be reported as new.
            val followedIds = artists.map { it.channelId }.toSet()
            baselines
                .filter { it.channelId !in followedIds }
                .forEach { albumRepository.deleteFollowedArtistSingleAndAlbum(it.channelId) }

            val found =
                artists.mapNotNull { artist ->
                    checkArtist(artist, baselines.find { it.channelId == artist.channelId })
                }
            Logger.w(TAG, "doWork: new releases from ${found.size} artists")
            if (found.isNotEmpty()) postAlertIfWanted(found)
            Result.success()
        }

    /**
     * Compares one artist's current releases with the stored baseline, records what is new and
     * extends the baseline. Returns the new releases, or null when there is nothing to report.
     */
    private suspend fun checkArtist(
        artist: ArtistEntity,
        baseline: FollowedArtistSingleAndAlbum?,
    ): NotificationModel? {
        val albums = fetchReleases(artist.channelId, MoreAlbumsViewModel.ALBUM_PARAM)
        val singles = fetchReleases(artist.channelId, MoreAlbumsViewModel.SINGLE_PARAM)
        // Both requests failed or came back empty: the baseline stays and nothing is reported.
        if (albums.isEmpty() && singles.isEmpty()) return null

        if (baseline == null) {
            // First check for this artist. There is nothing to compare with, so only remember.
            albumRepository.insertFollowedArtistSingleAndAlbum(
                FollowedArtistSingleAndAlbum(
                    channelId = artist.channelId,
                    name = artist.name,
                    single = singles.toBaseline(),
                    album = albums.toBaseline(),
                ),
            )
            return null
        }

        // A release that moves between the two lists is known, not new, so both count here.
        val knownIds = (baseline.album + baseline.single).mapNotNull { it["browseId"] }.toSet()
        val newAlbums = newReleases(albums, baseline.album, knownIds)
        val newAlbumIds = newAlbums.map { it.browseId }.toSet()
        val newSingles = newReleases(singles, baseline.single, knownIds).filter { it.browseId !in newAlbumIds }
        val hasNew = newAlbums.isNotEmpty() || newSingles.isNotEmpty()

        if (hasNew) {
            commonRepository.insertNotification(
                NotificationEntity(
                    channelId = artist.channelId,
                    thumbnail = artist.thumbnails,
                    name = artist.name,
                    single = newSingles.toBaseline(),
                    album = newAlbums.toBaseline(),
                    time = now(),
                ),
            )
        }

        val mergedAlbums = merged(albums, baseline.album)
        val mergedSingles = merged(singles, baseline.single)
        if (mergedAlbums != baseline.album || mergedSingles != baseline.single) {
            albumRepository.insertFollowedArtistSingleAndAlbum(
                baseline.copy(name = artist.name, single = mergedSingles, album = mergedAlbums),
            )
        }

        return if (hasNew) {
            NotificationModel(
                name = artist.name,
                channelId = artist.channelId,
                single = newSingles,
                album = newAlbums,
            )
        } else {
            null
        }
    }

    /** One artist's albums or singles, or an empty list when the request failed. */
    private suspend fun fetchReleases(
        channelId: String,
        params: String,
    ): List<AlbumsResult> =
        try {
            albumRepository
                .getAlbumMore("MPAD$channelId", params)
                .firstOrNull()
                ?.second
                .orEmpty()
                .filter { it.browseId.isNotBlank() }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Logger.e(TAG, "fetchReleases failed: ${e.message}")
            emptyList()
        }

    /**
     * Releases in [fetched] that the baseline has never held.
     *
     * A fetch that shares nothing with its own stored list gives nothing to measure against:
     * either that list has no baseline yet or its ids were reissued. It becomes the baseline and
     * reports nothing, because calling a whole discography new is worse than missing one release.
     */
    private fun newReleases(
        fetched: List<AlbumsResult>,
        storedForType: List<Map<String, String>>,
        knownIds: Set<String>,
    ): List<AlbumsResult> {
        val typeIds = storedForType.mapNotNull { it["browseId"] }.toSet()
        if (fetched.none { it.browseId in typeIds }) return emptyList()
        return fetched.filter { it.browseId !in knownIds }.distinctBy { it.browseId }
    }

    /**
     * [stored] with anything new from [fetched] added in front. The baseline only grows: a release
     * missing from one fetch and back in the next would otherwise be reported the second time.
     */
    private fun merged(
        fetched: List<AlbumsResult>,
        stored: List<Map<String, String>>,
    ): List<Map<String, String>> {
        val storedIds = stored.mapNotNull { it["browseId"] }.toSet()
        return fetched.filter { it.browseId !in storedIds }.distinctBy { it.browseId }.toBaseline() + stored
    }

    /** Posts one notification for everything this check found, if alerts are on and none went out today. */
    private suspend fun postAlertIfWanted(found: List<NotificationModel>) {
        if (dataStoreManager.releaseAlertsEnabled.first() != DataStoreManager.TRUE) return
        val today = LocalDate.now().toString()
        if (dataStoreManager.getString(LAST_ALERT_DAY_KEY).first() == today) return

        val releases = found.flatMap { model -> (model.single + model.album).map { model.name to it } }
        val words =
            buildReleaseAlertText(
                releases.map { (artist, release) -> ReleaseAlertItem(artist = artist, title = release.title) },
            ) ?: return
        NotificationHandler.createNotificationChannel(applicationContext)
        val posted =
            NotificationHandler.createReleaseSummaryNotification(
                context = applicationContext,
                title = words.title,
                text = words.text,
                lines = words.lines,
                artworkUrl =
                    releases
                        .firstOrNull()
                        ?.second
                        ?.thumbnails
                        ?.lastOrNull()
                        ?.url,
            )
        if (posted) dataStoreManager.putString(LAST_ALERT_DAY_KEY, today)
    }

    private companion object {
        const val TAG = "NotifyWork"
        const val LAST_ALERT_DAY_KEY = "release_alert_last_day"
    }
}

private fun List<AlbumsResult>.toBaseline(): List<Map<String, String>> =
    map { release ->
        mapOf(
            "browseId" to release.browseId,
            "title" to release.title,
            "thumbnails" to (release.thumbnails.lastOrNull()?.url ?: ""),
        )
    }

data class NotificationModel(
    val name: String,
    val channelId: String,
    val single: List<AlbumsResult>,
    val album: List<AlbumsResult>,
)
