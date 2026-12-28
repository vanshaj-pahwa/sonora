package app.vanshajpahwa.domain.mediaservice.alexa

/** The song on the Echo, as it was at [heardAt], in milliseconds of the wall clock. */
data class EchoPlaying(
    val title: String,
    val artist: String,
    val cover: String?,
    val lengthMs: Long?,
    val positionMs: Long,
    val isPlaying: Boolean,
    val heardAt: Long,
    /** The name of its [EchoQueue] and the place in it. */
    val queue: String? = null,
    val index: Int = 0,
) {
    /** The Echo tells only when it starts and stops, so the place in between is counted here. */
    fun positionAt(now: Long): Long {
        val moved = if (isPlaying) (now - heardAt).coerceAtLeast(0) else 0
        return (positionMs + moved).coerceIn(0, lengthMs ?: Long.MAX_VALUE)
    }

    /** How long it can still be true. The word that a song is over can get lost. */
    fun trustedFor(now: Long): Long =
        if (isPlaying) {
            (lengthMs ?: LONG_SONG) - positionMs + GRACE - (now - heardAt)
        } else {
            PAUSE_SHOWN - (now - heardAt)
        }

    private companion object {
        const val GRACE = 60_000L
        const val LONG_SONG = 60 * 60_000L
        const val PAUSE_SHOWN = 30 * 60_000L
    }
}
