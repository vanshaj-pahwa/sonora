package app.vanshajpahwa.media3.file

import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.net.toUri
import androidx.core.os.bundleOf
import app.vanshajpahwa.domain.data.entities.SongEntity
import app.vanshajpahwa.media3.R

/** Says which songs were saved as files, with a button to open them. Songs saved in a row share it. */
internal class SongSavedNotification(
    private val context: Context,
) {
    @SuppressLint("MissingPermission")
    fun show(
        song: SongEntity,
        address: Uri,
    ) {
        val notifications = NotificationManagerCompat.from(context)
        if (!notifications.areNotificationsEnabled()) return
        notifications.createNotificationChannel(
            NotificationChannel(CHANNEL, context.getString(R.string.saved_songs), NotificationManager.IMPORTANCE_LOW),
        )
        // The count lives in the notification itself, so swiping it away starts again at one.
        val before =
            notifications.activeNotifications
                .firstOrNull { it.id == ID }
                ?.notification
                ?.extras
                ?.getInt(COUNT) ?: 0
        val count = before + 1
        val open =
            PendingIntent.getActivity(
                context,
                ID,
                // Without an address it opens the folder with all of them.
                Intent(context, OpenSavedSongActivity::class.java)
                    .setData(address.takeIf { count == 1 })
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )
        val names = listOfNotNull(song.title, song.artistName?.firstOrNull()?.takeIf { it.isNotBlank() })
        notifications.notify(
            ID,
            NotificationCompat
                .Builder(context, CHANNEL)
                .setSmallIcon(R.drawable.mono)
                .setContentTitle(context.resources.getQuantityString(R.plurals.songs_saved_to_device, count, count))
                .setContentText(if (count == 1) names.joinToString(", ") else context.getString(R.string.saved_songs_place))
                .setContentIntent(open)
                .addAction(0, context.getString(R.string.saved_songs_open), open)
                .setAutoCancel(true)
                .addExtras(bundleOf(COUNT to count))
                .build(),
        )
    }

    companion object {
        private const val CHANNEL = "saved_songs"
        const val ID = 7303
        private const val COUNT = "saved_count"
        private const val FOLDER = "content://com.android.externalstorage.documents/document/primary%3AMusic%2FSonora"

        fun openSong(address: Uri): Intent =
            Intent
                .createChooser(
                    Intent(Intent.ACTION_VIEW)
                        .setDataAndType(address, "audio/mp4")
                        .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION),
                    null,
                ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

        fun openFolder(): Intent =
            Intent(Intent.ACTION_VIEW)
                .setDataAndType(FOLDER.toUri(), "vnd.android.document/directory")
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
}
