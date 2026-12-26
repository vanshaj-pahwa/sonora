package app.vanshajpahwa.data.dataStore

import androidx.datastore.core.DataStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.withContext

/**
 * Saves away from the thread that asks. A save runs its change where it was asked for, and saves
 * wait in line, so one asked for on the main thread would block for ever behind a caller that
 * holds that thread while it waits for its own save.
 */
internal class BackgroundDataStore<T>(
    private val store: DataStore<T>,
) : DataStore<T> by store {
    override suspend fun updateData(transform: suspend (t: T) -> T): T = withContext(Dispatchers.IO) { store.updateData(transform) }
}
