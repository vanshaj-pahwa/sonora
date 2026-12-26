package app.vanshajpahwa.media3.utils

import android.net.Uri
import androidx.annotation.OptIn
import androidx.media3.common.C
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DataSource
import androidx.media3.datasource.DataSpec
import androidx.media3.datasource.HttpUtil
import androidx.media3.datasource.TransferListener

/**
 * Asks for a file in pieces. YouTube slows one long request down to about listening speed, and
 * serves short ones as fast as the connection allows.
 */
@OptIn(UnstableApi::class)
internal class PieceDataSource(
    private val http: DataSource,
) : DataSource {
    private var spec: DataSpec? = null
    private var total = 0L
    private var done = 0L
    private var pieceLeft = 0L

    /** Set when the server does not say how long the file is, so it is read in one go. */
    private var whole = false

    override fun addTransferListener(transferListener: TransferListener) = http.addTransferListener(transferListener)

    override fun open(dataSpec: DataSpec): Long {
        spec = dataSpec
        done = 0
        whole = false
        val asked = dataSpec.length != C.LENGTH_UNSET.toLong()
        val first = if (asked) minOf(PIECE_BYTES, dataSpec.length) else PIECE_BYTES
        http.open(dataSpec.subrange(0, first))
        val range =
            http.responseHeaders.entries
                .firstOrNull { it.key.equals("Content-Range", ignoreCase = true) }
                ?.value
                ?.firstOrNull()
        val fileSize = HttpUtil.getDocumentSize(range)
        if (fileSize == C.LENGTH_UNSET.toLong()) {
            http.close()
            whole = true
            return http.open(dataSpec)
        }
        val rest = (fileSize - dataSpec.position).coerceAtLeast(0)
        total = if (asked) minOf(dataSpec.length, rest) else rest
        pieceLeft = minOf(first, total)
        return total
    }

    override fun read(
        buffer: ByteArray,
        offset: Int,
        length: Int,
    ): Int {
        if (whole) return http.read(buffer, offset, length)
        if (length == 0) return 0
        if (done >= total) return C.RESULT_END_OF_INPUT
        if (pieceLeft == 0L) {
            http.close()
            pieceLeft = minOf(PIECE_BYTES, total - done)
            http.open(checkNotNull(spec).subrange(done, pieceLeft))
        }
        val read = http.read(buffer, offset, minOf(length.toLong(), pieceLeft).toInt())
        if (read > 0) {
            done += read
            pieceLeft -= read
        }
        return read
    }

    override fun getUri(): Uri? = http.uri

    override fun getResponseHeaders(): Map<String, List<String>> = http.responseHeaders

    override fun close() = http.close()

    private companion object {
        const val PIECE_BYTES = 5L * 1024 * 1024
    }
}
