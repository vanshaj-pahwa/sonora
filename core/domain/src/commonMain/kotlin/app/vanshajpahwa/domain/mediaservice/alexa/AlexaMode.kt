package app.vanshajpahwa.domain.mediaservice.alexa

import app.vanshajpahwa.domain.data.model.browse.album.Track
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

enum class AlexaLinkState {
    Off,

    /** The address or the key is missing. */
    NotSetUp,
    Connecting,
    Connected,
    NoInternet,
    WrongAddress,
    WrongKey,

    /** Another phone took over. */
    OtherPhone,
}

/** Keeps the phone connected to the Worker, so that an Echo can play songs from it. */
interface AlexaMode {
    /** Whether this phone may see that the mode exists. */
    val isShown: StateFlow<Boolean>

    /** Shows the mode from now on if [word] is the right one. */
    fun show(word: String): Boolean

    val isOn: StateFlow<Boolean>
    val state: StateFlow<AlexaLinkState>
    val address: StateFlow<String>
    val hasKey: StateFlow<Boolean>

    /** Null while the Echo plays nothing from here. */
    val playing: StateFlow<EchoPlaying?>

    /** What the Echo plays after that. */
    val upNext: Flow<List<EchoNext>>

    val order: Flow<EchoOrder>

    /** Moves the song to the front of [upNext]. */
    fun playNext(next: EchoNext)

    /** Moves the song to the place of [to]. */
    fun move(
        song: EchoNext,
        to: EchoNext,
    )

    fun remove(next: EchoNext)

    fun putBack(next: EchoNext)

    /** Adds to the queue without replacing it. A silent Echo gets them as [waiting]. */
    fun add(songs: List<Track>): EchoTurn

    /** Removes everything that is still to come. Similar songs follow by themselves. */
    fun clear()

    fun setShuffle(on: Boolean)

    fun setLoop(on: Boolean)

    /** What was picked while the Echo was silent. It starts when Alexa is asked for the queue. */
    val waiting: StateFlow<EchoChoice?>

    /** Plays the choice next, or keeps it as [waiting]. */
    fun play(choice: EchoChoice): EchoTurn

    fun forgetWaiting()

    fun turn(on: Boolean)

    fun isAddress(text: String): Boolean

    fun setAddress(text: String)

    fun isKey(text: String): Boolean

    fun setKey(text: String)

    /** Whether Android lets the connection live while the phone sleeps. */
    fun isBatteryUnrestricted(): Boolean

    /** Opens the question of Android itself. */
    fun askForUnrestrictedBattery()
}
