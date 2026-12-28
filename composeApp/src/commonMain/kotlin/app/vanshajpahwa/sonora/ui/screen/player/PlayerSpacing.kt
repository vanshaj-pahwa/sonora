package app.vanshajpahwa.sonora.ui.screen.player

import kotlin.math.abs

/**
 * How the first page of the player shares out its height, in dp, so that the Up next card at its
 * foot is whole.
 *
 * @property gap the space above the cover, and again below it.
 * @property compact whether the spaces around the title and the seek bar are the small ones.
 * @property coverTrim how much shorter the place of the cover is than the square it has by default.
 */
internal data class PlayerSpacing(
    val gap: Int = MIN_COVER_GAP,
    val compact: Boolean = false,
    val coverTrim: Int = 0,
)

internal const val MIN_COVER_GAP = 8

/** The part a round cover leaves empty under it, in dp, where its ring is open. */
internal const val RING_COVER_SPARE = 24

/**
 * The spaces give way first, and the cover only when they are not enough.
 *
 * @param cover the measured height of the cover, and [info] of everything under it, both as they are
 * with the [current] spacing.
 * @param coverFoot the extra space under a square cover, dropped when compact.
 * @param infoSlack what the spaces inside [info] give back when compact.
 */
internal fun playerSpacing(
    screen: Int,
    topBar: Int,
    cover: Int,
    info: Int,
    coverFoot: Int,
    infoSlack: Int,
    maxGap: Int,
    current: PlayerSpacing,
): PlayerSpacing {
    val fullInfo = info + if (current.compact) infoSlack else 0
    val free = screen - topBar - (cover + current.coverTrim) - fullInfo - coverFoot
    // A little further to go back than to get here, so a rounding step cannot flip it to and fro.
    val compact = free < 2 * MIN_COVER_GAP + if (current.compact) 4 else 0
    val room = if (compact) free + coverFoot + infoSlack else free
    // A phone on its side has no room for the whole page. It scrolls, and still needs a cover.
    val mostTrim = (cover + current.coverTrim) / 2
    val needed = if (compact) (2 * MIN_COVER_GAP - room).coerceIn(0, mostTrim) else 0
    val trim = if (abs(needed - current.coverTrim) <= 2) current.coverTrim else needed
    return PlayerSpacing(
        gap = ((room + trim) / 2).coerceIn(MIN_COVER_GAP, maxGap),
        compact = compact,
        coverTrim = trim,
    )
}
