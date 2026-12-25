package app.vanshajpahwa.sonora.ui.component

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class LogoBarsTest {
    @Test
    fun theBarsRestAtTheShapeOfTheLogo() {
        LogoBars.lengths.indices.forEach { assertEquals(1f, LogoBars.scale(it, 0f)) }
    }

    @Test
    fun eachBarStaysWithinTheLogoAndHasItsOwnPace() {
        assertEquals(LogoBars.lengths.size, LogoBars.moves.toSet().size)
        LogoBars.lengths.indices.forEach { bar ->
            for (millis in 0..10_000 step 16) assertTrue(LogoBars.scale(bar, millis.toFloat()) in 0f..1.0001f)
            assertTrue(LogoBars.scale(bar, LogoBars.moves[bar]) < 0.1f)
        }
    }
}
