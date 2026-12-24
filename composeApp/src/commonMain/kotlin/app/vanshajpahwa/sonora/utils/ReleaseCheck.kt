package app.vanshajpahwa.sonora.utils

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
import app.vanshajpahwa.sonora.viewModel.MoreAlbumsViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

/** The albums and singles one check found to be new for one artist. */
data class ArtistNewReleases(
    val name: String,
    val channelId: String,
    val single: List<AlbumsResult>,
    val album: List<AlbumsResult>,
)

/**
 * Checks every followed artist for albums and singles that were not there on the previous check.
 *
 * What it finds is written to the notification table, which the What's new page reads. The daily
 * worker and the What's new page both run it, and only one check runs at a time.
 */
object ReleaseCheck : KoinComponent {
    private val albumRepository: AlbumRepository by inject()
    private val artistRepository: ArtistRepository by inject()
    private val commonRepository: CommonRepository by inject()
    private val dataStoreManager: DataStoreManager by inject()

    // Not tied to a screen, so a check asked for by a page finishes after that page is left.
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val lock = Mutex()

    private val _running = MutableStateFlow(false)

    /** True while artists are being asked for their releases, whoever started the check. */
    val running: StateFlow<Boolean> = _running

    /**
     * Runs a check and returns what is new, one entry per artist with something new. Waits for a
     * check that is already under way instead of running beside it.
     */
    suspend fun checkNow(): List<ArtistNewReleases> = lock.withLock { runCheck() }

    /**
     * Starts a check in the background, unless one is under way or the last one that got an
     * answer is less than [MIN_INTERVAL_MS] old. Returns at once; what the check finds lands in
     * the notification table.
     */
    fun requestIfDue() {
        scope.launch {
            if (!lock.tryLock()) return@launch
            try {
                val sinceLast = System.currentTimeMillis() - dataStoreManager.releaseCheckLastTime.first()
                // A negative gap means the clock was set back, and the stored time says nothing then.
                if (sinceLast in 0 until MIN_INTERVAL_MS) return@launch
                runCheck()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Logger.e(TAG, "requestIfDue failed: ${e.message}")
            } finally {
                lock.unlock()
            }
        }
    }

    private suspend fun runCheck(): List<ArtistNewReleases> =
        withContext(Dispatchers.IO) {
            val artists = artistRepository.getFollowedArtists().firstOrNull().orEmpty()
            val baselines = albumRepository.getAllFollowedArtistSingleAndAlbums().firstOrNull().orEmpty()
            Logger.w(TAG, "check: ${artists.size} followed artists, ${baselines.size} baselines")

            // An artist followed again later has to start from a fresh baseline. With the old one
            // kept, everything released while they were unfollowed would be reported as new.
            val followedIds = artists.map { it.channelId }.toSet()
            baselines
                .filter { it.channelId !in followedIds }
                .forEach { albumRepository.deleteFollowedArtistSingleAndAlbum(it.channelId) }
            if (artists.isEmpty()) return@withContext emptyList<ArtistNewReleases>()

            _running.value = true
            try {
                var answered = false
                val found =
                    artists.mapNotNull { artist ->
                        val albums = fetchReleases(artist.channelId, MoreAlbumsViewModel.ALBUM_PARAM)
                        val singles = fetchReleases(artist.channelId, MoreAlbumsViewModel.SINGLE_PARAM)
                        // Both requests failed or came back empty: the baseline stays and
                        // nothing is reported.
                        if (albums.isEmpty() && singles.isEmpty()) return@mapNotNull null
                        answered = true
                        compareWithBaseline(
                            artist = artist,
                            baseline = baselines.find { it.channelId == artist.channelId },
                            albums = albums,
                            singles = singles,
                        )
                    }
                Logger.w(TAG, "check: new releases from ${found.size} artists")
                // A check no artist answered, with no network for instance, is not counted, so the
                // next request is not held back by it.
                if (answered) dataStoreManager.setReleaseCheckLastTime(System.currentTimeMillis())
                found
            } finally {
                _running.value = false
            }
        }

    /**
     * Compares one artist's current releases with the stored baseline, records what is new and
     * extends the baseline. Returns the new releases, or null when there is nothing to report.
     */
    private suspend fun compareWithBaseline(
        artist: ArtistEntity,
        baseline: FollowedArtistSingleAndAlbum?,
        albums: List<AlbumsResult>,
        singles: List<AlbumsResult>,
    ): ArtistNewReleases? {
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
            ArtistNewReleases(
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

    private const val TAG = "ReleaseCheck"

    /** The shortest gap between two checks asked for with [requestIfDue]: three hours. */
    private const val MIN_INTERVAL_MS = 3 * 60 * 60 * 1000L
}

private fun List<AlbumsResult>.toBaseline(): List<Map<String, String>> =
    map { release ->
        mapOf(
            "browseId" to release.browseId,
            "title" to release.title,
            "thumbnails" to (release.thumbnails.lastOrNull()?.url ?: ""),
        )
    }
