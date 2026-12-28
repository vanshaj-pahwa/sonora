package app.vanshajpahwa.sonora

import app.vanshajpahwa.sonora.ui.component.rowKeys
import kotlin.test.Test
import kotlin.test.assertEquals

class RowKeysTest {
    @Test
    fun aRemovedRowLeavesTheOtherKeysAlone() {
        assertEquals(rowKeys(listOf("a", "b", "c")) - "a", rowKeys(listOf("b", "c")))
    }

    @Test
    fun aRepeatedSongGetsItsOwnKeys() {
        val keys = rowKeys(listOf("a", "b", "a", "a"))
        assertEquals(4, keys.toSet().size)
        assertEquals("a", keys.first())
    }
}
