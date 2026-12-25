package app.vanshajpahwa.domain.manager

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Whether YouTube has refused the stored sign-in.
 *
 * Kept in memory only. The lists that need the account ask YouTube each time they are opened, so
 * a refusal is found again after a restart without being stored.
 */
object YouTubeSession {
    private val _expired = MutableStateFlow(false)
    val expired: StateFlow<Boolean> = _expired.asStateFlow()

    /**
     * Records what YouTube said about the account. Null means it said nothing, as when the request
     * never got an answer, and leaves the last known state alone.
     */
    fun report(signedIn: Boolean?) {
        if (signedIn != null) _expired.value = !signedIn
    }

    /** The stored cookie changed, so nothing is known about the new one yet. */
    fun reset() {
        _expired.value = false
    }
}
