package app.vanshajpahwa.media3.utils

import androidx.media3.common.C
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.cache.Cache
import androidx.media3.datasource.cache.CacheEvictor
import androidx.media3.datasource.cache.CacheSpan
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow

/**
 * Makes room by removing whole songs, the one played longest ago first. Removing single pieces
 * would leave songs behind that take up space and can no longer play offline.
 *
 * A null [maxBytes] never removes anything.
 */
@UnstableApi
internal class SongCacheEvictor(
    private val maxBytes: Long?,
) : CacheEvictor {
    private val lastTouched = HashMap<String, Long>()
    private var size = 0L
    private var ready = false

    private val _changes = MutableSharedFlow<Unit>(extraBufferCapacity = 1, onBufferOverflow = BufferOverflow.DROP_OLDEST)

    /** Emits after the stored songs changed. */
    val changes: SharedFlow<Unit> = _changes

    override fun requiresCacheSpanTouches(): Boolean = maxBytes != null

    /** Until every stored song is known, the oldest one is not either. */
    override fun onCacheInitialized() {
        ready = true
    }

    override fun onStartFile(
        cache: Cache,
        key: String,
        position: Long,
        length: Long,
    ) {
        if (length != C.LENGTH_UNSET.toLong()) makeRoom(cache, key, length)
    }

    override fun onSpanAdded(
        cache: Cache,
        span: CacheSpan,
    ) {
        touch(span)
        size += span.length
        makeRoom(cache, span.key, 0)
        _changes.tryEmit(Unit)
    }

    override fun onSpanRemoved(
        cache: Cache,
        span: CacheSpan,
    ) {
        size -= span.length
        if (cache.getCachedSpans(span.key).isEmpty()) lastTouched.remove(span.key)
        _changes.tryEmit(Unit)
    }

    override fun onSpanTouched(
        cache: Cache,
        oldSpan: CacheSpan,
        newSpan: CacheSpan,
    ) = touch(newSpan)

    private fun touch(span: CacheSpan) {
        lastTouched[span.key] = maxOf(lastTouched[span.key] ?: 0L, span.lastTouchTimestamp)
    }

    private fun makeRoom(
        cache: Cache,
        writing: String,
        needed: Long,
    ) {
        val limit = maxBytes ?: return
        if (!ready) return
        while (size + needed > limit) {
            val oldest = lastTouched.filterKeys { it != writing }.minByOrNull { it.value }?.key ?: return
            val before = size
            cache.getCachedSpans(oldest).toList().forEach { cache.removeSpan(it) }
            lastTouched.remove(oldest)
            if (size >= before) return
        }
    }
}
