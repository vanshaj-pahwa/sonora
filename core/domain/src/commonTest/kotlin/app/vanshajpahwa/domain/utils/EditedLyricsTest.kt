package app.vanshajpahwa.domain.utils

import app.vanshajpahwa.domain.data.model.metadata.Line
import app.vanshajpahwa.domain.data.model.metadata.Lyrics
import kotlin.test.Test
import kotlin.test.assertEquals

class EditedLyricsTest {
    private fun line(
        start: Int,
        end: Int,
        words: String,
    ) = Line(startTimeMs = "$start", endTimeMs = "$end", words = words)

    private val synced =
        Lyrics(lines = listOf(line(0, 1000, "one"), line(1000, 2000, "two"), line(2000, 4000, "three")), syncType = "LINE_SYNCED")

    private fun Lyrics.short() = lines.orEmpty().map { "${it.startTimeMs}-${it.endTimeMs} ${it.words}" }

    @Test
    fun aFixedWordKeepsTheTimeOfItsLine() {
        assertEquals(listOf("0-1000 one", "1000-2000 too", "2000-4000 three"), synced.withText("one\ntoo\nthree").short())
    }

    @Test
    fun unchangedTextChangesNothing() {
        assertEquals(synced, synced.withText(synced.editableText()))
    }

    @Test
    fun anAddedLineSharesTheTimeBeforeTheNext() {
        assertEquals(
            listOf("0-1000 one", "1000-1500 two", "1500-2000 new", "2000-4000 three"),
            synced.withText("one\ntwo\nnew\nthree").short(),
        )
    }

    @Test
    fun aRemovedLineLeavesTheOthersInPlace() {
        assertEquals(listOf("0-1000 one", "2000-4000 three"), synced.withText("one\nthree").short())
    }

    @Test
    fun oneLineSplitInTwoSharesItsTime() {
        assertEquals(
            listOf("0-1000 one", "1000-2000 two", "2000-3000 th", "3000-4000 ree"),
            synced.withText("one\ntwo\nth\nree").short(),
        )
    }

    @Test
    fun wordTimesStayOnLinesThatDidNotChange() {
        val words =
            Lyrics(
                lines = listOf(line(0, 1000, "<00:00.10> good <00:00.50> day"), line(1000, 2000, "<00:01.10> god <00:01.50> night")),
                syncType = "RICH_SYNCED",
            )
        assertEquals("good day\ngod night", words.editableText())
        assertEquals(
            listOf("0-1000 <00:00.10> good <00:00.50> day", "1000-2000 good night"),
            words.withText("good day\ngood night").short(),
        )
    }

    @Test
    fun lyricsWithoutTimesAndNewLyricsArePlainText() {
        val plain = Lyrics(lines = null, syncType = null).withText("first\nsecond\n")
        assertEquals("UNSYNCED", plain.syncType)
        assertEquals(listOf("first", "second"), plain.lines?.map { it.words })
    }
}
