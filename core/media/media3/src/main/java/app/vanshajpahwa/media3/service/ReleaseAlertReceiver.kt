package app.vanshajpahwa.media3.service

import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.annotation.OptIn
import androidx.core.app.NotificationManagerCompat
import androidx.media3.common.util.UnstableApi
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import app.vanshajpahwa.common.Config
import app.vanshajpahwa.domain.data.model.browse.album.Track
import app.vanshajpahwa.domain.mediaservice.handler.MediaPlayerHandler
import app.vanshajpahwa.domain.mediaservice.handler.PlaylistType
import app.vanshajpahwa.domain.mediaservice.handler.QueueData
import app.vanshajpahwa.domain.repository.AlbumRepository
import app.vanshajpahwa.domain.utils.Resource
import app.vanshajpahwa.logger.Logger
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.guava.await
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

/**
 * The Play and Add to queue buttons of the new release alert. They work without opening the app,
 * also after it was closed. The alert stays when nothing could be loaded, so the press can be
 * repeated.
 */
@OptIn(UnstableApi::class)
class ReleaseAlertReceiver :
    BroadcastReceiver(),
    KoinComponent {
    private val handler: MediaPlayerHandler by inject()
    private val albumRepository: AlbumRepository by inject()

    override fun onReceive(
        context: Context,
        intent: Intent,
    ) {
        val app = context.applicationContext
        val albums = intent.getStringArrayExtra(EXTRA_ALBUMS)?.toList().orEmpty()
        val result = goAsync()
        CoroutineScope(Dispatchers.Main).launch {
            try {
                val done =
                    withTimeoutOrNull(TIME_LIMIT_MS) {
                        withSession(app) { controller ->
                            val tracks = tracksOf(albums)
                            when {
                                tracks.isEmpty() -> false
                                intent.action == ACTION_QUEUE && handler.queueData.value?.data?.listTracks?.isNotEmpty() == true -> {
                                    queue(tracks, controller)
                                    intent.getStringExtra(EXTRA_QUEUED_TEXT)?.let { Toast.makeText(app, it, Toast.LENGTH_SHORT).show() }
                                    true
                                }
                                else -> {
                                    play(tracks, albums, intent.getStringExtra(EXTRA_NAME).orEmpty(), controller)
                                    true
                                }
                            }
                        }
                    }
                if (done == true) NotificationManagerCompat.from(app).cancel(intent.getIntExtra(EXTRA_NOTIFICATION_ID, 0))
            } catch (e: Exception) {
                Logger.e(TAG, "Release alert button failed: ${e.message}")
            } finally {
                result.finish()
            }
        }
    }

    /** Runs [block] while connected to the music service, which starts it and restores the last queue. */
    private suspend fun <T> withSession(
        app: Context,
        block: suspend (MediaController) -> T,
    ): T {
        val controller = MediaController.Builder(app, SessionToken(app, ComponentName(app, SimpleMediaService::class.java))).buildAsync().await()
        try {
            withTimeoutOrNull(RESTORE_WAIT_MS) { handler.awaitRestoredQueue() }
            return block(controller)
        } finally {
            controller.release()
        }
    }

    private suspend fun tracksOf(albums: List<String>): List<Track> =
        coroutineScope {
            albums
                .take(MAX_ALBUMS)
                .map { id ->
                    async(Dispatchers.IO) {
                        albumRepository.getAlbumData(id).firstOrNull { it is Resource.Success || it is Resource.Error }?.data?.tracks.orEmpty()
                    }
                }.awaitAll()
                .flatten()
        }

    private suspend fun play(
        tracks: List<Track>,
        albums: List<String>,
        name: String,
        controller: MediaController,
    ) {
        val first = tracks.first()
        handler.setQueueData(
            QueueData.Data(
                listTracks = tracks.toCollection(ArrayList()),
                firstPlayedTrack = first,
                playlistId = albums.singleOrNull(),
                playlistName = name,
                sourceName = name,
                playlistType = PlaylistType.PLAYLIST,
                continuation = null,
            ),
        )
        handler.loadMediaItem(first, Config.ALBUM_CLICK, 0)
        // The connection keeps the service alive until playback does that by itself.
        while (!controller.isPlaying) delay(100)
    }

    private suspend fun queue(
        tracks: List<Track>,
        controller: MediaController,
    ) {
        handler.loadMoreCatalog(tracks.toCollection(ArrayList()), isAddToQueue = true)
        // Without music playing the service ends with this connection, and the queue with it.
        if (!controller.isPlaying) handler.mayBeSaveRecentSong(runBlocking = true)
    }

    companion object {
        private const val TAG = "ReleaseAlertReceiver"
        private const val ACTION_PLAY = "app.vanshajpahwa.sonora.release.PLAY"
        private const val ACTION_QUEUE = "app.vanshajpahwa.sonora.release.QUEUE"
        private const val EXTRA_ALBUMS = "albums"
        private const val EXTRA_NAME = "name"
        private const val EXTRA_QUEUED_TEXT = "queued_text"
        private const val EXTRA_NOTIFICATION_ID = "notification_id"
        private const val MAX_ALBUMS = 6
        private const val RESTORE_WAIT_MS = 2_000L

        /** Android stops a receiver that takes ten seconds. */
        private const val TIME_LIMIT_MS = 9_000L

        fun play(
            context: Context,
            notificationId: Int,
            albums: List<String>,
            name: String,
        ): PendingIntent = button(context, ACTION_PLAY, notificationId, albums, name, null)

        /** [queuedText] is shown once the songs are in the queue. */
        fun addToQueue(
            context: Context,
            notificationId: Int,
            albums: List<String>,
            name: String,
            queuedText: String,
        ): PendingIntent = button(context, ACTION_QUEUE, notificationId, albums, name, queuedText)

        private fun button(
            context: Context,
            action: String,
            notificationId: Int,
            albums: List<String>,
            name: String,
            queuedText: String?,
        ): PendingIntent =
            PendingIntent.getBroadcast(
                context,
                0,
                Intent(context, ReleaseAlertReceiver::class.java)
                    .setAction(action)
                    .addFlags(Intent.FLAG_RECEIVER_FOREGROUND)
                    .putExtra(EXTRA_ALBUMS, albums.toTypedArray())
                    .putExtra(EXTRA_NAME, name)
                    .putExtra(EXTRA_QUEUED_TEXT, queuedText)
                    .putExtra(EXTRA_NOTIFICATION_ID, notificationId),
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
            )
    }
}
