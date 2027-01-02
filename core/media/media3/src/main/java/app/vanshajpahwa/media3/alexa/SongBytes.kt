package app.vanshajpahwa.media3.alexa

import android.net.Uri
import android.os.SystemClock
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DataSpec
import androidx.media3.datasource.DataSourceUtil
import androidx.media3.datasource.cache.Cache
import androidx.media3.datasource.cache.CacheDataSource
import androidx.media3.datasource.cache.ContentMetadata
import app.vanshajpahwa.domain.data.model.streams.AacStream
import app.vanshajpahwa.logger.Logger
import app.vanshajpahwa.media3.extension.isFullyCached
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.runInterruptible
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.IOException

/** The AAC file of one song, wherever it comes from. */
internal interface SongBytes {
    val size: Long

    suspend fun read(
        start: Long,
        length: Int,
    ): ByteArray
}

/** A song that was downloaded, or kept in full from playing it. */
@UnstableApi
internal class StoredBytes private constructor(
    private val cache: Cache,
    private val id: String,
    override val size: Long,
) : SongBytes {
    override suspend fun read(
        start: Long,
        length: Int,
    ): ByteArray = runInterruptible(Dispatchers.IO) { readNow(start, length) }

    private fun readNow(
        start: Long,
        length: Int,
    ): ByteArray {
        // Without a source to fall back on, a missing piece is an error and never a request.
        val source = CacheDataSource.Factory().setCache(cache).setCacheWriteDataSinkFactory(null).createDataSource()
        try {
            source.open(DataSpec.Builder().setUri(Uri.parse(id)).setKey(id).setPosition(start).setLength(length.toLong()).build())
            val bytes = ByteArray(length)
            var done = 0
            while (done < length) {
                val read = source.read(bytes, done, length - done)
                if (read < 0) throw IOException("stored copy ended at ${start + done}")
                done += read
            }
            return bytes
        } finally {
            DataSourceUtil.closeQuietly(source)
        }
    }

    companion object {
        private const val HEAD_BYTES = 4096

        /** The full copy in [cache], or null when there is none or it is not AAC, which an Echo needs. */
        suspend fun of(
            cache: Cache,
            id: String,
            onlyAac: Boolean = true,
        ): StoredBytes? {
            if (!cache.isFullyCached(id, 0)) return null
            val stored = StoredBytes(cache, id, ContentMetadata.getContentLength(cache.getContentMetadata(id)))
            return try {
                stored.takeIf { !onlyAac || isAac(it.read(0, minOf(HEAD_BYTES.toLong(), it.size).toInt())) }
            } catch (e: IOException) {
                Logger.w(TAG, "stored copy unreadable: ${e.message}")
                null
            }
        }
    }
}

/**
 * Whether a file starts like an MP4 with AAC in it. The saved format of a song can be about another
 * copy than the one on the disk, so the bytes decide.
 */
internal fun isAac(head: ByteArray): Boolean {
    val text = String(head, Charsets.ISO_8859_1)
    return text.startsWith("ftyp", startIndex = 4) && "mp4a" in text
}

/** A song read from YouTube in pieces, with the address renewed when it stops working. */
internal class YouTubeBytes private constructor(
    private val http: OkHttpClient,
    private var url: String,
    override val size: Long,
    private val clock: () -> Long,
    private val renew: suspend () -> AacStream,
) : SongBytes {
    private val renewing = Mutex()
    private var renewedAt = 0L

    /** New addresses in a row that were refused as well. */
    @Volatile
    private var renewals = 0

    override suspend fun read(
        start: Long,
        length: Int,
    ): ByteArray {
        var waited = 0L
        var wait = FIRST_WAIT_MS
        while (true) {
            val usedUrl = url
            try {
                return http.piece(usedUrl, start, length).bytes.also { if (usedUrl == url) renewals = 0 }
            } catch (e: RefusedException) {
                // Several pieces are refused at the same time, and only the first one gets a new address.
                renewing.withLock {
                    if (usedUrl == url) {
                        if (clock() - renewedAt >= REST_MS) renewals = 0
                        if (renewals >= MAX_RENEWALS) throw SongFailure(FailureReason.Unavailable)
                        Logger.w(TAG, "address refused, getting a new one: ${e.message}")
                        renewals++
                        renewedAt = clock()
                        val fresh = renew().urlOrThrow()
                        if (fresh.size != null && fresh.size != size) throw SongFailure(FailureReason.Failed)
                        url = fresh.url
                    }
                }
            } catch (e: IOException) {
                // Long enough for the phone to move from Wi-Fi to mobile data.
                if (waited >= MAX_WAIT_MS) throw SongFailure(FailureReason.Offline)
                delay(wait)
                waited += wait
                wait = (wait * 2).coerceAtMost(4_000)
            }
        }
    }

    companion object {
        private const val MAX_RENEWALS = 2

        /** How long a song that was given up is left alone. */
        private const val REST_MS = 30_000L
        private const val FIRST_WAIT_MS = 500L
        private const val MAX_WAIT_MS = 20_000L

        suspend fun of(
            http: OkHttpClient,
            clock: () -> Long = SystemClock::elapsedRealtime,
            address: suspend () -> AacStream,
        ): YouTubeBytes {
            repeat(MAX_RENEWALS + 1) {
                val found = address().urlOrThrow()
                try {
                    val size = found.size ?: http.piece(found.url, 0, 1).total
                    return YouTubeBytes(http, found.url, size, clock, address)
                } catch (e: RefusedException) {
                    Logger.w(TAG, "address refused before the start: ${e.message}")
                } catch (e: IOException) {
                    throw SongFailure(FailureReason.Failed)
                }
            }
            throw SongFailure(FailureReason.Unavailable)
        }
    }
}

private class RefusedException(
    code: Int,
) : IOException("answered $code")

private class Piece(
    val bytes: ByteArray,
    val total: Long,
)

private suspend fun OkHttpClient.piece(
    url: String,
    start: Long,
    length: Int,
): Piece =
    runInterruptible(Dispatchers.IO) {
        val request = Request.Builder().url(url).header("Range", "bytes=$start-${start + length - 1}").build()
        newCall(request).execute().use { response ->
            if (response.code in 400..499) throw RefusedException(response.code)
            if (response.code != 206) throw IOException("answered ${response.code}")
            val bytes = response.body.bytes()
            val total = response.header("Content-Range")?.substringAfterLast('/')?.toLongOrNull()
            if (bytes.size != length || total == null) throw IOException("got ${bytes.size} of $length bytes")
            Piece(bytes, total)
        }
    }

private fun AacStream.urlOrThrow(): AacStream.Found =
    when (this) {
        is AacStream.Found -> this
        AacStream.BotCheck -> throw SongFailure(FailureReason.BotCheck)
        AacStream.Unavailable -> throw SongFailure(FailureReason.Unavailable)
        AacStream.Failed -> throw SongFailure(FailureReason.Failed)
    }

internal const val TAG = "AlexaMode"
