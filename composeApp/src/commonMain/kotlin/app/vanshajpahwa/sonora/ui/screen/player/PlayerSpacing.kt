package app.vanshajpahwa.sonora.ui.screen.player

import kotlin.math.abs

/**
 * How the first page of the player shares out its height, in dp, so that the Up next card at its
 * foot is whole.
 *
 * @property gap the space above the cover, and again below it.
 * @property compact whether the spaces around the title and the seek bar are the small ones.
 * @property deviceName whether the line under the buttons names the audio device or only shows its icon.
 * @property coverTrim how much shorter the place of the cover is than the square it has by default.
 */
internal data class PlayerSpacing(
    val gap: Int = MIN_COVER_GAP,
    val compact: Boolean = false,
    val deviceName: Boolean = true,
    val coverTrim: Int = 0,
)

internal const val MIN_COVER_GAP = 8

/** The part of its square a wide picture leaves empty. */
internal const val WIDE_COVER_SPARE = 7f / 16f

/** The part a round cover leaves empty under it, in dp, where its ring is open. */
internal const val RING_COVER_SPARE = 24

/**
 * The spaces give way first, then the empty part of the cover's square, then the device name, and
 * the picture itself only when all of that is not enough.
 *
 * @param cover the measured height of the cover, and [info] of everything under it, both as they are
 * with the [current] spacing.
 * @param coverSpare how much of the cover's square is empty under the picture.
 * @param coverFoot the extra space under a square cover, dropped when compact.
 * @param infoSlack what the spaces inside [info] give back when compact, and [nameSlack] what hiding
 * the device name does.
 */
internal fun playerSpacing(
    screen: Int,
    topBar: Int,
    cover: Int,
    coverSpare: Int,
    info: Int,
    coverFoot: Int,
    infoSlack: Int,
    nameSlack: Int,
    maxGap: Int,
    current: PlayerSpacing,
): PlayerSpacing {
    val fullInfo = info + (if (current.compact) infoSlack else 0) + if (current.deviceName) 0 else nameSlack
    val free = screen - topBar - (cover + current.coverTrim) - fullInfo - coverFoot
    // A little further to go back than to get here, so a rounding step cannot flip it to and fro.
    val compact = free < 2 * MIN_COVER_GAP + if (current.compact) 4 else 0
    val spaced = if (compact) free + coverFoot + infoSlack else free
    val deviceName = spaced + coverSpare >= 2 * MIN_COVER_GAP + if (current.deviceName) 0 else 4
    val room = if (deviceName) spaced else spaced + nameSlack
    // A phone on its side has no room for the whole page. It scrolls, and still needs a cover.
    val mostTrim = (cover + current.coverTrim) / 2
    val needed = if (compact) (2 * MIN_COVER_GAP - room).coerceIn(0, mostTrim) else 0
    val trim = if (abs(needed - current.coverTrim) <= 2) current.coverTrim else needed
    return PlayerSpacing(
        gap = ((room + trim) / 2).coerceIn(MIN_COVER_GAP, maxGap),
        compact = compact,
        deviceName = deviceName,
        coverTrim = trim,
    )
}
