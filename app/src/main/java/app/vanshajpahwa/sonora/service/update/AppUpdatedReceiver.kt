package app.vanshajpahwa.sonora.service.update

import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import app.vanshajpahwa.sonora.MainActivity
import app.vanshajpahwa.sonora.R
import app.vanshajpahwa.sonora.expect.ui.PendingUpdate
import app.vanshajpahwa.sonora.utils.ComposeResUtils
import app.vanshajpahwa.sonora.utils.ComposeResUtils.StringType
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * Android closes the app when it installs its own update and does not let it open itself again, so
 * this offers the way back.
 */
class AppUpdatedReceiver : BroadcastReceiver() {
    override fun onReceive(
        context: Context,
        intent: Intent,
    ) {
        if (intent.action != Intent.ACTION_MY_PACKAGE_REPLACED || !PendingUpdate.takeFinished(context)) return
        val result = goAsync()
        CoroutineScope(Dispatchers.Default).launch {
            try {
                notifyUpdated(context)
            } finally {
                result.finish()
            }
        }
    }

    @SuppressLint("MissingPermission")
    private suspend fun notifyUpdated(context: Context) {
        val notifications = NotificationManagerCompat.from(context)
        if (!notifications.areNotificationsEnabled()) return
        notifications.createNotificationChannel(
            NotificationChannel(
                CHANNEL_ID,
                ComposeResUtils.getResString(StringType.UPDATES),
                NotificationManager.IMPORTANCE_HIGH,
            ),
        )
        val open =
            PendingIntent.getActivity(
                context,
                0,
                Intent(context, MainActivity::class.java)
                    .setAction(Intent.ACTION_MAIN)
                    .addCategory(Intent.CATEGORY_LAUNCHER)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                PendingIntent.FLAG_IMMUTABLE,
            )
        val notification =
            NotificationCompat
                .Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.mono)
                .setContentTitle(ComposeResUtils.getResString(StringType.UPDATE_DONE_TITLE))
                .setContentText(ComposeResUtils.getResString(StringType.UPDATE_DONE_TEXT))
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setContentIntent(open)
                .setAutoCancel(true)
                .build()
        notifications.notify(NOTIFICATION_ID, notification)
    }

    private companion object {
        const val CHANNEL_ID = "app_update_channel"
        const val NOTIFICATION_ID = 7302
    }
}
