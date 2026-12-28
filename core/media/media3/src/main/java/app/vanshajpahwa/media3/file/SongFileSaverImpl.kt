package app.vanshajpahwa.media3.file

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import android.system.ErrnoException
import android.system.OsConstants
import androidx.annotation.RequiresApi
import androidx.core.content.edit
import androidx.core.net.toUri
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.cache.Cache
import app.vanshajpahwa.domain.data.entities.SongEntity
import app.vanshajpahwa.domain.mediaservice.SongFileResult
import app.vanshajpahwa.domain.mediaservice.SongFileSaver
import app.vanshajpahwa.domain.repository.StreamRepository
import app.vanshajpahwa.logger.Logger
import app.vanshajpahwa.media3.alexa.FailureReason
import app.vanshajpahwa.media3.alexa.SongBytes
import app.vanshajpahwa.media3.alexa.SongFailure
import app.vanshajpahwa.media3.alexa.StoredBytes
import app.vanshajpahwa.media3.alexa.YouTubeBytes
import app.vanshajpahwa.media3.alexa.isAac as startsLikeAac
import app.vanshajpahwa.media3.utils.SavedCovers
import app.vanshajpahwa.media3.utils.fittedSquare
import coil3.imageLoader
import coil3.request.ImageRequest
import coil3.request.allowHardware
import coil3.toBitmap
import com.arthenica.ffmpegkit.FFmpegKit
import com.arthenica.ffmpegkit.ReturnCode
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import okhttp3.OkHttpClient
import java.io.File
import java.io.IOException

@UnstableApi
internal class SongFileSaverImpl(
    private val context: Context,
    private val streams: StreamRepository,
    private val downloadCache: Cache,
    private val playerCache: Cache,
) : SongFileSaver {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val oneAtATime = Mutex()
    private val notification = SongSavedNotification(context)
    private val http by lazy { OkHttpClient() }

    override val isSupported: Boolean = Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q

    override fun save(
        song: SongEntity,
        onDone: suspend (SongFileResult) -> Unit,
    ) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return
        scope.launch {
            val result =
                try {
                    oneAtATime.withLock { write(song) }
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    Logger.w(TAG, "not saved: $e")
                    when {
                        e.isNoSpace() -> SongFileResult.NoSpace
                        e is SongFailure && e.reason == FailureReason.Offline || !isOnline() -> SongFileResult.Offline
                        else -> SongFileResult.Failed
                    }
                }
            onDone(result)
        }
    }

    /** Wi-Fi without internet counts as offline too. */
    private fun isOnline(): Boolean {
        val manager = context.getSystemService(ConnectivityManager::class.java) ?: return true
        return manager.getNetworkCapabilities(manager.activeNetwork)?.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED) == true
    }

    @RequiresApi(Build.VERSION_CODES.Q)
    private suspend fun write(song: SongEntity): SongFileResult {
        val name = SongFileName.of(song.artistName?.firstOrNull(), song.title)
        find(song.videoId)?.let { return SongFileResult.Saved(it.toString(), isNew = false) }
        val folder = File(context.cacheDir, "song_file").apply { deleteRecursively() }
        if (!folder.mkdirs()) throw IOException("no folder to work in")
        try {
            val audio = File(folder, "audio")
            val stored = stored(song.videoId)
            (stored ?: YouTubeBytes.of(http) { streams.getAacStream(song.videoId) }).copyTo(audio)
            val finished = File(folder, "finished.m4a")
            val cover = cover(song.thumbnails, File(folder, "cover.jpg"))
            // A song without its picture is still the song.
            if (!convert(audio, cover, song, finished) && (cover == null || !convert(audio, null, song, finished))) {
                throw IOException("the file could not be made")
            }
            val address = publish(finished, name)
            saved.edit { putString(song.videoId, address.toString()) }
            runCatching { notification.show(song, address) }.onFailure { Logger.w(TAG, "no notification: ${it.message}") }
            return SongFileResult.Saved(address.toString(), isNew = true)
        } finally {
            folder.deleteRecursively()
        }
    }

    private suspend fun stored(id: String): SongBytes? =
        StoredBytes.of(downloadCache, id, onlyAac = false) ?: StoredBytes.of(playerCache, id, onlyAac = false)

    private suspend fun SongBytes.copyTo(file: File) =
        file.outputStream().use { out ->
            var done = 0L
            while (done < size) {
                val length = minOf(PIECE_BYTES, size - done).toInt()
                out.write(read(done, length))
                done += length
            }
        }

    private suspend fun cover(
        url: String?,
        file: File,
    ): File? {
        if (url == null) return null
        val large = url.replace(COVER_SIZE, "=w720-h720-l90-rj")
        val sources = listOfNotNull(large, SavedCovers.find(context, url), url).distinct()
        val bitmap =
            sources.firstNotNullOfOrNull { source ->
                val request = ImageRequest.Builder(context).data(source).allowHardware(false).build()
                context.imageLoader.execute(request).image?.toBitmap()
            } ?: return null
        file.outputStream().use { bitmap.fittedSquare(COVER_PX).compress(Bitmap.CompressFormat.JPEG, 90, it) }
        return file
    }

    /** AAC is put into an ordinary MP4 as it is. Opus is converted, because many apps cannot play it. */
    private fun convert(
        audio: File,
        cover: File?,
        song: SongEntity,
        target: File,
    ): Boolean {
        val isAac = audio.inputStream().use { startsLikeAac(it.readNBytesCompat(HEAD_BYTES)) }
        val artists = song.artistName.orEmpty().joinToString(", ")
        val arguments =
            buildList {
                add("-y")
                addAll(listOf("-i", audio.path))
                if (cover != null) addAll(listOf("-i", cover.path))
                addAll(listOf("-map", "0:a:0"))
                if (cover != null) addAll(listOf("-map", "1:v:0", "-c:v", "copy", "-disposition:v:0", "attached_pic"))
                addAll(if (isAac) listOf("-c:a", "copy") else listOf("-c:a", "aac", "-b:a", "192k"))
                addAll(listOf("-map_metadata", "-1", "-metadata", "title=${song.title}"))
                if (artists.isNotEmpty()) addAll(listOf("-metadata", "artist=$artists"))
                song.albumName?.takeIf { it.isNotBlank() }?.let { addAll(listOf("-metadata", "album=$it")) }
                addAll(listOf("-movflags", "+faststart", "-f", "ipod", target.path))
            }
        val session = FFmpegKit.executeWithArguments(arguments.toTypedArray())
        if (ReturnCode.isSuccess(session.returnCode)) return target.length() > 0
        Logger.w(TAG, "converter answered ${session.returnCode}")
        if (context.cacheDir.usableSpace < MIN_SPACE_BYTES) throw IOException(ErrnoException("write", OsConstants.ENOSPC))
        return false
    }

    @RequiresApi(Build.VERSION_CODES.Q)
    private fun publish(
        file: File,
        name: String,
    ): Uri {
        val resolver = context.contentResolver
        val values =
            ContentValues().apply {
                put(MediaStore.Audio.Media.DISPLAY_NAME, name)
                put(MediaStore.Audio.Media.MIME_TYPE, "audio/mp4")
                put(MediaStore.Audio.Media.RELATIVE_PATH, FOLDER)
                put(MediaStore.Audio.Media.IS_PENDING, 1)
            }
        val address = resolver.insert(collection, values) ?: throw IOException("no place in the Music folder")
        try {
            (resolver.openOutputStream(address) ?: throw IOException("the Music folder cannot be written")).use { out ->
                file.inputStream().use { it.copyTo(out) }
            }
            resolver.update(address, ContentValues().apply { put(MediaStore.Audio.Media.IS_PENDING, 0) }, null, null)
            return address
        } catch (e: Exception) {
            resolver.delete(address, null, null)
            throw e
        }
    }

    /** Where each song was saved. By name, two versions of one song would be taken for the same. */
    private val saved by lazy { context.getSharedPreferences("saved_song_files", Context.MODE_PRIVATE) }

    /** The file of this song, unless it was deleted since. */
    @RequiresApi(Build.VERSION_CODES.Q)
    private fun find(videoId: String): Uri? {
        val address = saved.getString(videoId, null)?.toUri() ?: return null
        val exists =
            context.contentResolver
                .query(address, arrayOf(MediaStore.Audio.Media._ID), "${MediaStore.Audio.Media.RELATIVE_PATH} = ?", arrayOf(FOLDER), null)
                ?.use { it.moveToFirst() } == true
        return address.takeIf { exists }
    }

    private val collection: Uri
        @RequiresApi(Build.VERSION_CODES.Q)
        get() = MediaStore.Audio.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)

    override fun open(address: String) {
        runCatching { context.startActivity(SongSavedNotification.openSong(address.toUri())) }.onFailure { Logger.w(TAG, "nothing opens it: ${it.message}") }
    }

    private fun Throwable.isNoSpace(): Boolean =
        generateSequence(this) { it.cause }.any { it is ErrnoException && it.errno == OsConstants.ENOSPC }

    // InputStream.readNBytes needs Android 13.
    private fun java.io.InputStream.readNBytesCompat(count: Int): ByteArray {
        val bytes = ByteArray(count)
        var done = 0
        while (done < count) {
            val read = read(bytes, done, count - done)
            if (read < 0) break
            done += read
        }
        return bytes.copyOf(done)
    }

    private companion object {
        const val TAG = "SongFileSaver"
        const val FOLDER = "Music/Sonora/"
        const val PIECE_BYTES = 512L * 1024
        const val HEAD_BYTES = 4096
        const val COVER_PX = 720
        const val MIN_SPACE_BYTES = 20L * 1024 * 1024
        val COVER_SIZE = Regex("=w\\d+-h\\d+.*$")
    }
}
