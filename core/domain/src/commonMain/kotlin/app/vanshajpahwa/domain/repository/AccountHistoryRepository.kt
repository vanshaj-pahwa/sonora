package app.vanshajpahwa.domain.repository

import app.vanshajpahwa.domain.data.model.browse.album.Track
import kotlinx.coroutines.flow.Flow

/** The songs the signed-in YouTube Music account listened to last, on any device. */
interface AccountHistoryRepository {
    /**
     * The songs saved by the last [refresh], newest first. Empty without an account, and as soon as
     * another account is used.
     */
    val songs: Flow<List<Track>>

    /** Reads the history again. When that fails, the saved songs stay as they are. */
    suspend fun refresh()
}
