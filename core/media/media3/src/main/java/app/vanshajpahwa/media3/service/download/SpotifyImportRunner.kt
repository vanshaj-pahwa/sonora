package app.vanshajpahwa.media3.service.download

import android.app.Notification
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.core.net.toUri
import androidx.media3.common.util.NotificationUtil
import androidx.media3.common.util.UnstableApi
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import app.vanshajpahwa.domain.mediaservice.handler.NetworkKind
import app.vanshajpahwa.domain.spotify.ImportStatus
import app.vanshajpahwa.domain.spotify.ImportStatus.Phase
import app.vanshajpahwa.domain.spotify.SpotifyImporter
import app.vanshajpahwa.media3.R
import app.vanshajpahwa.media3.utils.NetworkWatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import java.util.concurrent.TimeUnit

/** Shows an import from Spotify in a notification, and keeps it going once the app is closed. */
@UnstableApi
internal class SpotifyImportRunner(
    private val context: Context,
    importer: SpotifyImporter,
    scope: CoroutineScope,
) {
    init {
        scope.launch {
            // An import that ended before the app was opened has had its notification already.
            var ran = false
            importer.status.collect { status ->
                when {
                    status == null -> {
                        ImportWorker.cancel(context)
                        NotificationUtil.setNotification(context, ID, null)
                    }

                    status.phase == Phase.Running -> {
                        if (!ran) ImportWorker.schedule(context)
                        ran = true
                        show(status)
                    }

                    ran -> {
                        ran = false
                        // The worker decides for itself whether to try again after a stop.
                        if (status.phase != Phase.Stopped) ImportWorker.cancel(context)
                        show(status)
                    }
                }
            }
        }
    }

    private fun show(status: ImportStatus) {
        NotificationUtil.createNotificationChannel(context, CHANNEL_ID, R.string.import_channel, 0, NotificationUtil.IMPORTANCE_LOW)
        NotificationUtil.setNotification(context, ID, build(status))
    }

    private fun build(status: ImportStatus): Notification {
        val running = status.phase == Phase.Running
        val text =
            when (status.phase) {
                Phase.Running -> context.getString(R.string.import_running, status.done, status.total)
                Phase.Finished -> context.getString(R.string.import_found, status.found, status.total)
                Phase.Paused -> context.getString(R.string.import_paused, status.done, status.total)
                Phase.Stopped -> context.getString(R.string.import_stopped, status.done, status.total)
            }
        return NotificationCompat
            .Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.mono)
            .setContentTitle(status.title)
            .setContentText(text)
            .setOnlyAlertOnce(true)
            .setOngoing(running)
            .setShowWhen(false)
            .setAutoCancel(!running)
            .setContentIntent(openPage())
            .apply { if (running) setProgress(status.total, status.done, false) }
            .build()
    }

    private fun openPage(): PendingIntent? {
        val open = context.packageManager.getLaunchIntentForPackage(context.packageName) ?: return null
        open.action = Intent.ACTION_VIEW
        open.data = LINK.toUri()
        return PendingIntent.getActivity(context, ID, open, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
    }

    private companion object {
        const val ID = 997
        const val CHANNEL_ID = "import_channel"
        const val LINK = "sonora://spotify"
    }
}

/** Android gives a job ten minutes, so a long import asks for another turn. */
@UnstableApi
internal class ImportWorker(
    context: Context,
    params: WorkerParameters,
) : CoroutineWorker(context, params),
    KoinComponent {
    private val importer: SpotifyImporter by inject()
    private val network: NetworkWatcher by inject()

    override suspend fun doWork(): Result {
        val ended = withTimeoutOrNull(TURN_MS) { importer.finish() } != null
        val lostConnection = importer.status.value?.phase == Phase.Stopped && network.kind.value == NetworkKind.None
        return if (ended && !lostConnection) Result.success() else Result.retry()
    }

    companion object {
        private const val NAME = "spotify_import"
        private const val TURN_MS = 9 * 60_000L

        fun schedule(context: Context) {
            val request =
                OneTimeWorkRequestBuilder<ImportWorker>()
                    .setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build())
                    .setBackoffCriteria(BackoffPolicy.LINEAR, 30, TimeUnit.SECONDS)
                    .build()
            WorkManager.getInstance(context).enqueueUniqueWork(NAME, ExistingWorkPolicy.KEEP, request)
        }

        fun cancel(context: Context) {
            WorkManager.getInstance(context).cancelUniqueWork(NAME)
        }
    }
}
