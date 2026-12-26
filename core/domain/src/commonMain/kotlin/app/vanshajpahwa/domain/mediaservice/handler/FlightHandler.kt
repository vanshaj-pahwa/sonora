package app.vanshajpahwa.domain.mediaservice.handler

import kotlinx.coroutines.flow.StateFlow
import kotlinx.serialization.Serializable

@Serializable
data class FlightList(
    val id: String,
    val title: String,
)

@Serializable
data class FlightSong(
    val videoId: String,
    val title: String,
    val artist: String,
    val thumbnail: String?,
    val seconds: Int,
    /** The estimated size of the file. */
    val bytes: Long,
)

/** The songs being saved for a flight. Stored, so it outlives the process. */
@Serializable
data class FlightTrip(
    val lists: List<FlightList>,
    val songs: List<FlightSong>,
    val useMobileData: Boolean = false,
)

enum class FlightPhase {
    Downloading,
    WaitingForWifi,
    WaitingForConnection,
    PhoneFull,
    SomeFailed,
    Ready,
}

data class FlightStatus(
    val trip: FlightTrip,
    val phase: FlightPhase,
    val done: Int,
    val failed: List<FlightSong>,
    val saving: FlightSong?,
    val bytesLeft: Long,
) {
    val total: Int get() = trip.songs.size
    val running: Boolean get() = phase != FlightPhase.Ready && phase != FlightPhase.SomeFailed
}

/** Saves the songs of a flight and reports how far it is. */
interface FlightHandler {
    /** Null while no flight is being prepared. */
    val status: StateFlow<FlightStatus?>

    /** Starts saving [songs]. A song listed twice is saved once. */
    suspend fun start(
        lists: List<FlightList>,
        songs: List<FlightSong>,
        useMobileData: Boolean,
    )

    /** Drops what is not saved yet. The songs already saved stay on the phone. */
    fun stop()

    fun useMobileData()

    fun retryFailed()

    fun skipFailed()

    /** Forgets a flight that is ready. */
    fun finish()

    /** Free space on the phone, in bytes. */
    fun freeBytes(): Long
}
