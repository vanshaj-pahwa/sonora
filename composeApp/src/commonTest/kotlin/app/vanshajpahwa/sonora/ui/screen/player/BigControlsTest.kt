package app.vanshajpahwa.sonora.ui.screen.player

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import app.vanshajpahwa.domain.mediaservice.player.PlaybackStall
import app.vanshajpahwa.sonora.viewModel.BigControlsPhase
import app.vanshajpahwa.sonora.viewModel.bigControlsPhase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class BigControlsTest {
    private val covers =
        listOf(Color.White, Color.Yellow, Color.Cyan, Color.Red, Color.Blue, Color.Green, Color(0xFFFFE0B2), Color(0xFF7A2318))

    @Test
    fun whiteIsReadableOnEveryCoverColour() {
        covers.forEach { cover ->
            val contrast = 1.05f / (bigPanelColor(cover).luminance() + 0.05f)
            assertTrue(contrast >= 7f, "$cover gives $contrast")
        }
    }

    @Test
    fun aBlackCoverStillShowsOnTheBlackPage() {
        assertTrue(bigPanelColor(Color.Black).luminance() >= 0.02f)
    }

    @Test
    fun everyColourEndsBetweenTheTwoLimits() {
        val steps = listOf(0, 1, 4, 9, 13, 20, 60, 128, 200, 230, 255)
        for (red in steps) for (green in steps) for (blue in steps) {
            val luminance = bigPanelColor(Color(red, green, blue)).luminance()
            assertTrue(luminance in 0.03f..0.1f, "$red $green $blue gives $luminance")
        }
    }

    @Test
    fun aVeryDarkColourKeepsItsHue() {
        val panel = bigPanelColor(Color(0xFF200804))
        assertTrue(panel.red > panel.green * 2.5f, "$panel looks grey")
    }

    @Test
    fun aDarkColourIsLeftAsItIs() {
        assertEquals(Color(0xFF7A2318), bigPanelColor(Color(0xFF7A2318)))
    }

    private fun phase(
        hasSong: Boolean = true,
        isPlaying: Boolean = false,
        isStarting: Boolean = false,
        stall: PlaybackStall = PlaybackStall.None,
        isSlow: Boolean = false,
    ) = bigControlsPhase(hasSong, isPlaying, isStarting, stall, isSlow)

    @Test
    fun aShortLoadBetweenSongsLooksLikePlaying() {
        assertEquals(BigControlsPhase.Playing, phase(stall = PlaybackStall.Loading))
        assertEquals(BigControlsPhase.Loading, phase(stall = PlaybackStall.Loading, isSlow = true))
    }

    @Test
    fun noConnectionShowsOnlyWhenTheSongIsStuck() {
        assertEquals(BigControlsPhase.NoConnection, phase(stall = PlaybackStall.NoConnection))
        assertEquals(BigControlsPhase.Playing, phase(isPlaying = true))
        assertEquals(BigControlsPhase.Paused, phase())
    }

    @Test
    fun aStartButtonShowsLoadingUntilTheSongPlays() {
        assertEquals(BigControlsPhase.Nothing, phase(hasSong = false))
        assertEquals(BigControlsPhase.Loading, phase(hasSong = false, isStarting = true))
        assertEquals(BigControlsPhase.Loading, phase(isStarting = true))
    }
}
