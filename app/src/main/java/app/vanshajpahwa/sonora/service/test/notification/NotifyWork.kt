package app.vanshajpahwa.sonora.service.test.notification

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import app.vanshajpahwa.domain.manager.DataStoreManager
import app.vanshajpahwa.sonora.utils.ArtistNewReleases
import app.vanshajpahwa.sonora.utils.ReleaseAlertItem
import app.vanshajpahwa.sonora.utils.ReleaseCheck
import app.vanshajpahwa.sonora.utils.buildReleaseAlertText
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import java.time.LocalDate

/**
 * Runs the followed-artist release check in the background, once a day.
 *
 * The check itself is [ReleaseCheck], which writes what it finds to the notification table. This
 * worker adds the system notification, posted only when release alerts are turned on, and at most
 * once a day.
 */
class NotifyWork(
    context: Context,
    params: WorkerParameters,
) : CoroutineWorker(context, params),
    KoinComponent {
    private val dataStoreManager: DataStoreManager by inject()

    override suspend fun doWork(): Result =
        withContext(Dispatchers.IO) {
            val found = ReleaseCheck.checkNow()
            if (found.isNotEmpty()) postAlertIfWanted(found)
            Result.success()
        }

    /** Posts one notification for everything this check found, if alerts are on and none went out today. */
    private suspend fun postAlertIfWanted(found: List<ArtistNewReleases>) {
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
                albums = releases.map { it.second.browseId },
            )
        if (posted) dataStoreManager.putString(LAST_ALERT_DAY_KEY, today)
    }

    private companion object {
        const val LAST_ALERT_DAY_KEY = "release_alert_last_day"
    }
}

/** One artist's new releases, as [NotificationHandler.createReminderNotification] names them. */
typealias NotificationModel = ArtistNewReleases
