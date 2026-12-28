package app.vanshajpahwa.media3.file

import android.app.Activity
import android.os.Bundle
import androidx.core.app.NotificationManagerCompat
import app.vanshajpahwa.logger.Logger

/**
 * Opens a saved song from its notification, without a page of its own. Android does not let a
 * notification pass on a music file directly: only the running app may share the files it wrote.
 */
class OpenSavedSongActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val song = intent.data
        runCatching { startActivity(if (song != null) SongSavedNotification.openSong(song) else SongSavedNotification.openFolder()) }
            .onSuccess { NotificationManagerCompat.from(this).cancel(SongSavedNotification.ID) }
            .onFailure { Logger.w("OpenSavedSong", "nothing opens it: ${it.message}") }
        finish()
    }
}
