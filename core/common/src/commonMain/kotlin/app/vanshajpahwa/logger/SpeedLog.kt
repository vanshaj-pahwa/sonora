package app.vanshajpahwa.logger

import app.vanshajpahwa.common.MERGING_DATA_TYPE
import kotlin.time.TimeSource

/**
 * Timing lines for the path from a tap on a song to its first sound, all under one logcat tag.
 *
 * Off unless [enabled] is set, which the app does for debuggable builds only. Every entry point
 * returns on that check before it reads a clock or builds a string, so a release build pays one
 * field read per call site.
 *
 * Each line is `t=<ms> seq=<n> id=<videoId> ev=<event> key=value ...`. `seq` numbers the taps
 * since the process started; work for any other track (precache, prefetch, auto advance) is
 * printed with `seq=0`, so it can be seen beside the tap it competes with and filtered out.
 */
object SpeedLog {
    const val TAG = "SonoraSpeed"

    /** A touch older than this belongs to some earlier gesture, not to the tap being opened. */
    private const val TOUCH_WINDOW_MS = 500L

    /** Playout start is reported as a wall clock time, so a clock change could make this absurd. */
    private const val MAX_LAG_MS = 2_000L

    @Volatile
    var enabled: Boolean = false

    private val origin = TimeSource.Monotonic.markNow()

    /** Milliseconds on a monotonic clock. The app swaps in the platform's own at start. */
    @Volatile
    var clock: () -> Long = { origin.elapsedNow().inWholeMilliseconds }

    @Volatile
    var networkType: () -> String = { "unknown" }

    /** A second destination for summary lines, which have to outlive the logcat buffer. */
    @Volatile
    var sink: ((String) -> Unit)? = null

    @Volatile
    private var seq = 0

    @Volatile
    private var open = false

    @Volatile
    private var tapId = ""

    @Volatile
    private var net = "unknown"

    @Volatile
    private var tTouch = 0L

    @Volatile
    private var tTap = 0L

    @Volatile
    private var tLookupStart = 0L

    @Volatile
    private var tLookupEnd = 0L

    @Volatile
    private var tFirstByte = 0L

    @Volatile
    private var tReady = 0L

    @Volatile
    private var src = "-"

    @Volatile
    private var extractor = "-"

    @Volatile
    private var attempts = 0

    @Volatile
    private var lookups = 0

    @Volatile
    private var retries = 0

    /** For timing a span at a call site. Zero when off, and the span is then never printed. */
    fun now(): Long = if (enabled) clock() else 0L

    /** Finger up on a song row. Only the time is known here; [tap] names the song. */
    fun touch() {
        if (!enabled) return
        tTouch = clock()
    }

    fun tap(
        videoId: String,
        type: String,
    ) {
        if (!enabled) return
        val reached = clock()
        val touched = tTouch
        val start = if (touched != 0L && reached - touched in 0L..TOUCH_WINDOW_MS) touched else reached
        tTouch = 0L
        seq += 1
        tapId = bare(videoId)
        net = networkType()
        tTap = start
        tLookupStart = 0L
        tLookupEnd = 0L
        tFirstByte = 0L
        tReady = 0L
        src = "-"
        extractor = "-"
        attempts = 0
        lookups = 0
        retries = 0
        open = true
        Logger.d(TAG, "t=$start seq=$seq id=${shown(tapId)} ev=tap type=$type net=$net handler_ms=${reached - start}")
    }

    /**
     * One event line. [extra] is only evaluated when logging is on, so a call site may build
     * its `key=value` text there without cost in a release build.
     */
    inline fun mark(
        ev: String,
        mediaId: String?,
        extra: () -> String = { "" },
    ) {
        if (!enabled) return
        write(ev, mediaId, extra())
    }

    @PublishedApi
    internal fun write(
        ev: String,
        mediaId: String?,
        extra: String,
    ) {
        val t = clock()
        val isVideo = mediaId?.startsWith(MERGING_DATA_TYPE.VIDEO) == true
        val id = bare(mediaId)
        // An event with no id of its own (a teardown) is work done for whichever tap is open.
        val mine = open && (id.isEmpty() || id == tapId)
        // The buckets describe the audio stream. A merged video source runs a second lookup under
        // the prefixed id, which is printed but kept out of the tap's marks.
        if (mine && id.isNotEmpty() && !isVideo) record(ev, t, extra)
        val kind = if (isVideo) " kind=video" else ""
        val tail = if (extra.isNotEmpty()) " $extra" else ""
        Logger.d(TAG, "t=$t seq=${if (mine) seq else 0} id=${shown(id)} ev=$ev$kind$tail")
    }

    /**
     * The audio position has started to move. [playoutLagMs] is how long ago playout began, as the
     * player reports it, and the line is dated back by that much. Closes the open tap and prints
     * its summary; with no tap open for this id it prints the event alone.
     */
    fun sound(
        mediaId: String?,
        playoutLagMs: Long,
    ) {
        if (!enabled) return
        val now = clock()
        val lag = playoutLagMs.coerceIn(0L, MAX_LAG_MS)
        val id = bare(mediaId)
        val mine = open && id.isNotEmpty() && id == tapId
        if (!mine) {
            Logger.d(TAG, "t=${now - lag} seq=0 id=${shown(id)} ev=sound lag=$lag")
            return
        }
        open = false
        val ready = tReady
        // Sound cannot precede the player being ready; the two callbacks can land out of order.
        val heard = if (ready != 0L && now - lag < ready) ready else now - lag
        Logger.d(TAG, "t=$heard seq=$seq id=${shown(id)} ev=sound lag=$lag")

        val lookupEnd = tLookupEnd
        val lookupStart = if (tLookupStart != 0L) tLookupStart else lookupEnd
        val firstByte = tFirstByte
        val total = heard - tTap
        val lookup = if (lookupStart != 0L && lookupEnd != 0L) lookupEnd - lookupStart else 0L
        val network = if (firstByte != 0L && lookupEnd != 0L && firstByte >= lookupEnd) firstByte - lookupEnd else 0L
        val pre = if (lookupStart != 0L) lookupStart - tTap else -1L
        val decodeFrom = if (network > 0L) firstByte else lookupEnd
        val decode = if (ready != 0L && decodeFrom != 0L) ready - decodeFrom else -1L
        val out = if (ready != 0L) heard - ready else -1L
        val summary =
            "t=$heard seq=$seq id=${shown(id)} ev=summary net=$net total=$total lookup=$lookup " +
                "network=$network player=${total - lookup - network} pre=$pre decode=$decode out=$out " +
                "src=$src extractor=$extractor attempts=$attempts lookups=$lookups retries=$retries " +
                "lag=$lag first=${if (seq == 1) 1 else 0}"
        Logger.d(TAG, summary)
        sink?.invoke(summary)
    }

    private fun record(
        ev: String,
        t: Long,
        extra: String,
    ) {
        when (ev) {
            "lookup_start" -> {
                lookups += 1
                if (tLookupStart == 0L) tLookupStart = t
            }

            "lookup_end" -> {
                if (tLookupEnd == 0L) {
                    // A song served whole from disk has no start line: the lookup took no time.
                    if (tLookupStart == 0L) {
                        lookups += 1
                        tLookupStart = t
                    }
                    tLookupEnd = t
                    src = value(extra, "src")
                }
            }

            "net_first_byte" -> {
                if (tFirstByte == 0L) tFirstByte = t
            }

            "state_ready" -> {
                if (tReady == 0L) tReady = t
            }

            "pipepipe" -> {
                attempts += 1
                if (value(extra, "result") == "ok") extractor = "pipepipe"
            }

            "bravepipe" -> {
                attempts += 1
                if (value(extra, "ok") == "1") extractor = "bravepipe"
            }

            "error" -> {
                retries += 1
            }
        }
    }

    private fun bare(mediaId: String?): String = mediaId?.removePrefix(MERGING_DATA_TYPE.VIDEO) ?: ""

    private fun shown(id: String): String = id.ifEmpty { "-" }

    private fun value(
        extra: String,
        key: String,
    ): String {
        val from = extra.indexOf("$key=")
        if (from < 0) return "-"
        val start = from + key.length + 1
        val end = extra.indexOf(' ', start)
        return if (end < 0) extra.substring(start) else extra.substring(start, end)
    }
}
