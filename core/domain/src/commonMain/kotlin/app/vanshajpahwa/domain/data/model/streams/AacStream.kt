package app.vanshajpahwa.domain.data.model.streams

sealed interface AacStream {
    /** [size] is null when YouTube did not say it. */
    data class Found(
        val url: String,
        val size: Long?,
    ) : AacStream

    /** The song cannot be played, or has no AAC audio. */
    data object Unavailable : AacStream

    data object BotCheck : AacStream

    data object Failed : AacStream
}
