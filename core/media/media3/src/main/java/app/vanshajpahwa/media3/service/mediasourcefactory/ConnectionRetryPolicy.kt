package app.vanshajpahwa.media3.service.mediasourcefactory

import androidx.media3.common.C
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.HttpDataSource
import androidx.media3.exoplayer.upstream.DefaultLoadErrorHandlingPolicy
import androidx.media3.exoplayer.upstream.LoadErrorHandlingPolicy
import java.io.IOException

/** The stream address could not be looked up because there is no internet, not because of the song. */
internal class NoConnectionException(
    videoId: String,
) : IOException("No connection to look up $videoId")

/**
 * Keeps trying while the connection is gone. The player then stays in its buffering state with the
 * song, the position and the pause state intact, where an error would have ended playback.
 */
@UnstableApi
internal class ConnectionRetryPolicy : DefaultLoadErrorHandlingPolicy() {
    override fun getRetryDelayMsFor(loadErrorInfo: LoadErrorHandlingPolicy.LoadErrorInfo): Long =
        if (isConnectionLost(loadErrorInfo.exception)) {
            retryDelayMs(loadErrorInfo.errorCount)
        } else if (loadErrorInfo.errorCount > super.getMinimumLoadableRetryCount(loadErrorInfo.mediaLoadData.dataType)) {
            C.TIME_UNSET
        } else {
            super.getRetryDelayMsFor(loadErrorInfo)
        }

    // The loader reports an error after this many tries, whatever delay it was given, so the limit
    // for each kind of error is kept above instead.
    override fun getMinimumLoadableRetryCount(dataType: Int): Int = Int.MAX_VALUE

    companion object {
        /** Quick at first for a short gap, then every five seconds until about half an hour is over. */
        fun retryDelayMs(errorCount: Int): Long =
            when {
                errorCount <= 3 -> 1_000L
                errorCount <= MAX_TRIES -> 5_000L
                else -> C.TIME_UNSET
            }

        fun isConnectionLost(error: Throwable?): Boolean =
            generateSequence(error) { it.cause }.take(8).any {
                it is NoConnectionException ||
                    (it is HttpDataSource.HttpDataSourceException && it !is HttpDataSource.InvalidResponseCodeException &&
                        it !is HttpDataSource.InvalidContentTypeException && it !is HttpDataSource.CleartextNotPermittedException)
            }

        private const val MAX_TRIES = 360
    }
}
