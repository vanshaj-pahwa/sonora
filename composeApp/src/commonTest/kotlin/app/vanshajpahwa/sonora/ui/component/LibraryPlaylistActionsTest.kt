package app.vanshajpahwa.sonora.ui.component

import kotlin.test.Test
import kotlin.test.assertEquals

class LibraryPlaylistActionsTest {
    @Test
    fun theSecondButtonFillsTheLineOnAPhone() {
        assertEquals(ButtonPairLayout(130, 188, stacked = false), layoutButtonPair(130, 180, 10, 328, wide = false))
    }

    @Test
    fun buttonsThatDoNotFitGoBelowEachOtherAtFullWidth() {
        assertEquals(ButtonPairLayout(328, 328, stacked = true), layoutButtonPair(140, 179, 10, 328, wide = false))
    }

    @Test
    fun buttonsKeepTheirSizeOnABigScreen() {
        assertEquals(ButtonPairLayout(130, 180, stacked = false), layoutButtonPair(130, 180, 10, 700, wide = true))
        assertEquals(ButtonPairLayout(400, 400, stacked = true), layoutButtonPair(300, 400, 10, 700, wide = true))
    }
}
