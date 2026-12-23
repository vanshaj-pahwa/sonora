package app.vanshajpahwa.sonora.viewModel

/** What a tap on the Home resume card does, given what the player already holds. */
internal enum class ResumeAction {
    /** The song is loaded and paused, usually by the launch-time restore: start it. */
    Play,

    /** The song is already playing; a toggle here would pause it. */
    Nothing,

    /** Something else is loaded, or nothing is: load the song and play it. */
    Load,
}

internal fun resumeAction(
    resumeVideoId: String,
    loadedMediaId: String?,
    isPlaying: Boolean,
): ResumeAction =
    when {
        loadedMediaId != resumeVideoId -> ResumeAction.Load
        isPlaying -> ResumeAction.Nothing
        else -> ResumeAction.Play
    }
