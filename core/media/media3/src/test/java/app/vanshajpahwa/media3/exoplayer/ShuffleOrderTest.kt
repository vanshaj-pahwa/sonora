package app.vanshajpahwa.media3.exoplayer

import org.junit.Assert.assertEquals
import org.junit.Test

class ShuffleOrderTest {
    @Test
    fun `the rest keeps its order and points at the shifted list`() {
        val songs = mutableListOf("a", "b", "c", "d", "e")
        val order = listOf(2, 0, 4, 1, 3)

        songs.removeAt(order[2])
        val left = orderWithout(order, 4)

        assertEquals(listOf("c", "a", "b", "d"), left.map { songs[it] })
    }

    @Test
    fun `clearing from the end keeps what is before`() {
        val songs = mutableListOf("a", "b", "c", "d", "e")
        var order = listOf(2, 0, 4, 1, 3)
        for (position in order.lastIndex downTo 2) {
            val index = order[position]
            songs.removeAt(index)
            order = orderWithout(order, index)
        }

        assertEquals(listOf("c", "a"), order.map { songs[it] })
    }
}
