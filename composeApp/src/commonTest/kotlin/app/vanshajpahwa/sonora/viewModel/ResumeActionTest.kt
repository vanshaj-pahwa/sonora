package app.vanshajpahwa.sonora.viewModel

import kotlin.test.Test
import kotlin.test.assertEquals

class ResumeActionTest {
    @Test
    fun restoredPausedSongStarts() {
        assertEquals(ResumeAction.Play, resumeAction("a", loadedMediaId = "a", isPlaying = false))
    }

    @Test
    fun playingSongIsLeftAlone() {
        assertEquals(ResumeAction.Nothing, resumeAction("a", loadedMediaId = "a", isPlaying = true))
    }

    @Test
    fun otherSongLoadedLoadsTheResumeSong() {
        assertEquals(ResumeAction.Load, resumeAction("a", loadedMediaId = "b", isPlaying = true))
    }

    @Test
    fun emptyPlayerLoadsTheResumeSong() {
        assertEquals(ResumeAction.Load, resumeAction("a", loadedMediaId = null, isPlaying = false))
    }
}
