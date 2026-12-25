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
            val scales = (0..10_000 step 16).map { LogoBars.scale(bar, it.toFloat()) }
            assertTrue(scales.all { it in 0.2f..1.0001f })
            assertTrue(scales.min() < 0.3f && scales.drop(100).max() > 0.95f)
        }
    }

    @Test
    fun theBarsNeverAllShrinkTogether() {
        for (millis in 0..60_000 step 16) {
            assertTrue(LogoBars.lengths.indices.maxOf { LogoBars.scale(it, millis.toFloat()) } > 0.4f, "at $millis")
        }
    }
}
