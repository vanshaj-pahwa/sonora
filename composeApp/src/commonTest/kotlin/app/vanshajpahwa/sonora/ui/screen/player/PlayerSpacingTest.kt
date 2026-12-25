package app.vanshajpahwa.sonora.ui.screen.player

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class PlayerSpacingTest {
    private val slack = 30
    private val nameSlack = 20

    /** Runs the measuring and spacing in turn until it rests, as the screen does. */
    private fun settle(
        screen: Int,
        width: Int,
        info: Int,
        coverFoot: Int = 20,
        coverSpare: Int = 0,
    ): PlayerSpacing {
        val fullCover = width - 32
        var spacing = PlayerSpacing()
        repeat(6) {
            spacing =
                playerSpacing(
                    screen = screen,
                    topBar = 88,
                    cover = fullCover - spacing.coverTrim,
                    coverSpare = coverSpare,
                    info = info - given(spacing),
                    coverFoot = coverFoot,
                    infoSlack = slack,
                    nameSlack = nameSlack,
                    maxGap = 20,
                    current = spacing,
                )
        }
        return spacing
    }

    private fun given(spacing: PlayerSpacing) = (if (spacing.compact) slack else 0) + if (spacing.deviceName) 0 else nameSlack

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
        assertTrue(spacing.deviceName)
        assertEquals(0, spacing.coverTrim)
        assertTrue(used(spacing, 384, 390) <= 832)
    }

    @Test
    fun theDeviceNameGoesAfterTheSpacesAndBeforeTheCover() {
        val spacing = settle(screen = 806, width = 384, info = 390)
        assertTrue(spacing.compact)
        assertFalse(spacing.deviceName)
        assertEquals(0, spacing.coverTrim)
        assertTrue(used(spacing, 384, 390) <= 806)
    }

    @Test
    fun aWidePictureGivesItsEmptySpaceBeforeTheDeviceName() {
        val spacing = settle(screen = 780, width = 360, info = 432, coverSpare = 328 * 7 / 16)
        assertTrue(spacing.compact)
        assertTrue(spacing.deviceName)
        assertTrue(spacing.coverTrim in 1..(328 * 7 / 16))
        assertTrue(used(spacing, 360, 432) <= 780 + 2)
    }

    @Test
    fun aRoundCoverGivesTheOpenPartOfItsRingBeforeTheDeviceName() {
        val square = settle(screen = 780, width = 360, info = 398, coverFoot = 0)
        assertFalse(square.deviceName)
        val ring = settle(screen = 780, width = 360, info = 398, coverFoot = 0, coverSpare = RING_COVER_SPARE)
        assertTrue(ring.deviceName)
        assertTrue(ring.coverTrim in 1..RING_COVER_SPARE)
        assertTrue(88 + ring.gap * 2 + 328 - ring.coverTrim + 398 - given(ring) <= 780 + 2)
    }

    @Test
    fun aSquareCoverIsTrimmedLast() {
        val spacing = settle(screen = 780, width = 360, info = 432)
        assertFalse(spacing.deviceName)
        assertTrue(spacing.coverTrim > 0)
        assertTrue(used(spacing, 360, 432) <= 780 + 2)
    }

    @Test
    fun aShortScreenTrimsTheCover() {
        val spacing = settle(screen = 640, width = 360, info = 390)
        assertTrue(spacing.coverTrim > 0)
        assertFalse(spacing.deviceName)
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
                    screen, 88, 352 - spacing.coverTrim, 0, 390 - given(spacing), 20, slack, nameSlack, 20, spacing,
                )
            assertEquals(spacing, next, "at $screen")
        }
    }
}
