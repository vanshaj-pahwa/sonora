package app.vanshajpahwa.media3.alexa

/** Why a request cannot be answered, in the words of the link. */
internal enum class FailureReason(
    val word: String,
) {
    NotFound("not_found"),
    Unavailable("unavailable"),
    Offline("offline"),
    BotCheck("bot_check"),

    /** The queue has nothing more in that direction. */
    End("end"),
    Failed("failed"),
}

internal class SongFailure(
    val reason: FailureReason,
) : Exception(reason.word)
