package app.vanshajpahwa.media3.service.download

import android.app.Notification
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.core.net.toUri
import androidx.media3.common.util.NotificationUtil
import androidx.media3.common.util.UnstableApi
import app.vanshajpahwa.domain.mediaservice.handler.FlightPhase
import app.vanshajpahwa.domain.mediaservice.handler.FlightStatus
import app.vanshajpahwa.media3.R
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

/**
 * The flight's one notification. The download service shows it while it runs. In every other state
 * there is no service to hold it, so it is posted here.
 */
@UnstableApi
internal class FlightNotification(
    private val context: Context,
    status: StateFlow<FlightStatus?>,
    scope: CoroutineScope,
) {
    init {
        scope.launch {
            combine(
                status.map { it?.let { s -> Shown(s.phase, s.done, s.total, s.failed.size) } }.distinctUntilChanged(),
                MusicDownloadService.running,
                ::Pair,
            ).distinctUntilChanged().collect { (shown, serviceRuns) ->
                val current = status.value
                if (shown == null || current == null || (serviceRuns && shown.phase == FlightPhase.Downloading)) {
                    NotificationUtil.setNotification(context, ID, null)
                } else {
                    NotificationUtil.createNotificationChannel(
                        context,
                        MusicDownloadService.CHANNEL_ID,
                        R.string.download,
                        0,
                        NotificationUtil.IMPORTANCE_LOW,
                    )
                    NotificationUtil.setNotification(context, ID, build(context, current))
                }
            }
        }
    }

    private data class Shown(
        val phase: FlightPhase,
        val done: Int,
        val total: Int,
        val failed: Int,
    )

    companion object {
        private const val ID = 999
        private const val LINK = "sonora://flight"

        fun build(
            context: Context,
            status: FlightStatus,
        ): Notification {
            val saved = context.getString(R.string.flight_saved, status.done, status.total)
            val songs = context.resources.getQuantityString(R.plurals.n_song, status.total, status.total)
            val (title, text) =
                when (status.phase) {
                    FlightPhase.Downloading -> context.getString(R.string.flight_getting_ready, status.done, status.total) to status.saving?.title
                    FlightPhase.WaitingForWifi -> context.getString(R.string.flight_waiting_wifi) to saved
                    FlightPhase.WaitingForConnection -> context.getString(R.string.flight_waiting_connection) to saved
                    FlightPhase.PhoneFull -> context.getString(R.string.flight_phone_full) to saved
                    FlightPhase.SomeFailed ->
                        context.getString(R.string.flight_some_ready, status.done, status.total) to
                            context.getString(R.string.flight_failed, status.failed.size)
                    FlightPhase.Ready -> context.getString(R.string.flight_ready) to songs
                }
            return NotificationCompat
                .Builder(context, MusicDownloadService.CHANNEL_ID)
                .setSmallIcon(R.drawable.mono)
                .setContentTitle(title)
                .setContentText(text)
                .setOnlyAlertOnce(true)
                .setOngoing(status.running)
                .setShowWhen(false)
                .setAutoCancel(!status.running)
                .setContentIntent(openPage(context))
                .setForegroundServiceBehavior(NotificationCompat.FOREGROUND_SERVICE_IMMEDIATE)
                .apply { if (status.running) setProgress(status.total, status.done, false) }
                .build()
        }

        private fun openPage(context: Context): PendingIntent? {
            val open = context.packageManager.getLaunchIntentForPackage(context.packageName) ?: return null
            open.action = Intent.ACTION_VIEW
            open.data = LINK.toUri()
            return PendingIntent.getActivity(context, ID, open, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        }
    }
}
