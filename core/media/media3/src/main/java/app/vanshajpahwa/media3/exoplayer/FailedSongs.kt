package app.vanshajpahwa.media3.exoplayer

/**
 * Decides whether a song that cannot be played is passed over. Several in a row point at something
 * other than the songs, and going on would run through the whole queue, so it stops there.
 */
internal class FailedSongs {
    private var inARow = 0

    fun shouldSkip(
        wantsToPlay: Boolean,
        hasNext: Boolean,
        repeatsOne: Boolean,
        connectionLost: Boolean,
    ): Boolean {
        inARow++
        val skip = wantsToPlay && hasNext && !repeatsOne && !connectionLost && inARow < STOP_AFTER
        if (!skip) inARow = 0
        return skip
    }

    fun onPlayed() {
        inARow = 0
    }

    private companion object {
        const val STOP_AFTER = 3
    }
}
