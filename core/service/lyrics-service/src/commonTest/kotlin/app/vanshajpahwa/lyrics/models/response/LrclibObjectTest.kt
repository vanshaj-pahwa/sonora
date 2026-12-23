package app.vanshajpahwa.lyrics.models.response

import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class LrclibObjectTest {
    // The same settings the lyrics client decodes with.
    private val json =
        Json {
            isLenient = true
            ignoreUnknownKeys = true
            explicitNulls = false
        }

    private val response =
        """
        [
          {"id": 1, "name": "Song", "trackName": "Song", "artistName": "A", "albumName": "X",
           "duration": 200.0, "instrumental": false, "hasWordSync": false,
           "plainLyrics": "la", "syncedLyrics": "[00:01.00] la"},
          {"id": 2, "name": "Song", "trackName": "Song", "artistName": "A", "albumName": null,
           "duration": null, "instrumental": false, "plainLyrics": "la", "syncedLyrics": null}
        ]
        """.trimIndent()

    @Test
    fun responseWithNullDurationStillDecodes() {
        val entries = json.decodeFromString<List<LrclibObject>>(response)
        assertEquals(2, entries.size)
        assertNull(entries[1].duration)
    }

    @Test
    fun matchesByLengthAndSkipsEntriesWithout() {
        val entries = json.decodeFromString<List<LrclibObject>>(response)
        assertEquals(1, entries.pickMatch(205)?.id)
        assertNull(entries.pickMatch(400))
    }

    @Test
    fun unknownLengthTakesTheFirstEntry() {
        val entries = json.decodeFromString<List<LrclibObject>>(response)
        assertEquals(1, entries.pickMatch(null)?.id)
    }
}
