package app.vanshajpahwa.domain.mediaservice

import app.vanshajpahwa.domain.data.entities.SongEntity

/** Writes a song as an ordinary music file, for other apps and other devices. */
interface SongFileSaver {
    /** Whether this Android lets an app add to the Music folder without asking for all files. */
    val isSupported: Boolean

    /** Goes on when the page that asked is closed. [onDone] is called once. */
    fun save(
        song: SongEntity,
        onDone: suspend (SongFileResult) -> Unit,
    )

    /** Hands the file to a music app. */
    fun open(address: String)
}

sealed interface SongFileResult {
    data class Saved(
        val address: String,
        val isNew: Boolean,
    ) : SongFileResult

    data object Offline : SongFileResult

    data object NoSpace : SongFileResult

    data object Failed : SongFileResult
}
