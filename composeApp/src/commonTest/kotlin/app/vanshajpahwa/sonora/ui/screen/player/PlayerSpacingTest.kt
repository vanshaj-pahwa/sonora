package app.vanshajpahwa.sonora.ui.screen.player

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class PlayerSpacingTest {
    private val slack = 30

    /** Runs the measuring and spacing in turn until it rests, as the screen does. */
    private fun settle(
        screen: Int,
        width: Int,
        info: Int,
        coverFoot: Int = 20,
    ): PlayerSpacing {
        val fullCover = width - 32
        var spacing = PlayerSpacing()
        repeat(6) {
            spacing =
                playerSpacing(
                    screen = screen,
                    topBar = 88,
                    cover = fullCover - spacing.coverTrim,
                    info = info - given(spacing),
                    coverFoot = coverFoot,
                    infoSlack = slack,
                    maxGap = 20,
                    current = spacing,
                )
        }
        return spacing
    }

    private fun given(spacing: PlayerSpacing) = if (spacing.compact) slack else 0

    private fun used(
        spacing: PlayerSpacing,
        width: Int,
        info: Int,
    ) = 88 + spacing.gap * 2 + (width - 32 - spacing.coverTrim) +
        info - given(spacing) + if (spacing.compact) 0 else 20

    @Test
    fun aTallScreenKeepsItsSpaces() {
        val spacing = settle(screen = 915, width = 411, info = 380)
        assertFalse(spacing.compact)
        assertEquals(0, spacing.coverTrim)
        assertTrue(used(spacing, 411, 380) <= 915)
    }

    @Test
    fun aScreenThatIsTightTakesItFromTheSpacesOnly() {
        val spacing = settle(screen = 832, width = 384, info = 390)
        assertTrue(spacing.compact)
        assertEquals(0, spacing.coverTrim)
        assertTrue(used(spacing, 384, 390) <= 832)
    }

    @Test
    fun aSquareCoverIsTrimmedLast() {
        val spacing = settle(screen = 780, width = 360, info = 432)
        assertTrue(spacing.coverTrim > 0)
        assertTrue(used(spacing, 360, 432) <= 780 + 2)
    }

    @Test
    fun aShortScreenTrimsTheCover() {
        val spacing = settle(screen = 640, width = 360, info = 390)
        assertTrue(spacing.coverTrim > 0)
        assertTrue(used(spacing, 360, 390) <= 640 + 2)
    }

    @Test
    fun aPhoneOnItsSideKeepsHalfTheCover() {
        val spacing = settle(screen = 360, width = 221, info = 390)
        assertEquals((221 - 32) / 2, spacing.coverTrim)
    }

    @Test
    fun itRests() {
        for (screen in 600..940 step 7) {
            val spacing = settle(screen, 384, 390)
            val next =
                playerSpacing(
                    screen, 88, 352 - spacing.coverTrim, 390 - given(spacing), 20, slack, 20, spacing,
                )
            assertEquals(spacing, next, "at $screen")
        }
    }
}
