package app.vanshajpahwa.sonora.viewModel

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class ViewCountTest {
    @Test
    fun shortenedCountsAreScaled() {
        assertEquals(553_000L, viewCountOf("553K views"))
        assertEquals(1_200_000L, viewCountOf("1.2M views"))
        assertEquals(3_000_000_000L, viewCountOf("3B views"))
    }

    @Test
    fun plainCountsKeepTheirValue() {
        assertEquals(1_204L, viewCountOf("1,204 views"))
        assertEquals(87L, viewCountOf("87 views"))
    }

    @Test
    fun textWithNoLeadingNumberHasNoCount() {
        assertNull(viewCountOf("Phoebe Bridgers"))
        assertNull(viewCountOf(""))
        assertNull(viewCountOf(null))
    }
}
