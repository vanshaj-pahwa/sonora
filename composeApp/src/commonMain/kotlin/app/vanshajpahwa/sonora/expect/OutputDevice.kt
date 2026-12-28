package app.vanshajpahwa.sonora.expect

import androidx.compose.runtime.Composable

/**
 * Where the audio is actually coming out.
 *
 * Exists to answer one question quickly: is this playing somewhere I meant it to. The failure it
 * guards against is specific and recoverable but loud, music arriving from the phone speaker in a
 * gym because a pair of earbuds dropped without saying so.
 */
data class OutputDevice(
    val kind: OutputKind,
    /**
     * What the device calls itself, when it says. Blank for the phone's own speaker, which needs no
     * name, and for routes the platform describes only by type.
     */
    val name: String = "",
)

/**
 * The kinds worth telling apart on screen.
 *
 * Android reports most Bluetooth devices the same way and says what they are only to an app holding
 * the nearby devices permission, so [Earbuds], a [BluetoothSpeaker] and a car stereo are told apart by
 * [bluetoothKind]. [Bluetooth] is any other. Android Auto is reported directly.
 */
enum class OutputKind {
    Phone,
    Wired,
    Earbuds,
    Bluetooth,
    BluetoothSpeaker,
    Speaker,
    Cast,
    Car,
}

private val HEADPHONE_NAME = Regex("buds|pods|headphone|headset|earphone|earbud", RegexOption.IGNORE_CASE)
private val CAR_NAME = Regex("\\b(car|carkit|carplay|android auto|media nav|uconnect|mylink)\\b", RegexOption.IGNORE_CASE)
private val SPEAKER_NAME =
    Regex(
        "speaker|sound ?bar|soundlink|boombox|party ?box|homepod|\\b(echo|google home|nest|boom|stone|jbl (go|clip|flip|charge|xtreme|pulse))\\b",
        RegexOption.IGNORE_CASE,
    )

/** What a Bluetooth device most likely is, from its [name]. */
internal fun bluetoothKind(name: String): OutputKind =
    when {
        HEADPHONE_NAME.containsMatchIn(name) -> OutputKind.Earbuds
        CAR_NAME.containsMatchIn(name) -> OutputKind.Car
        SPEAKER_NAME.containsMatchIn(name) -> OutputKind.BluetoothSpeaker
        else -> OutputKind.Bluetooth
    }

/**
 * The current output, recomposing when it changes.
 *
 * Returns [OutputKind.Phone] when nothing else is connected, which is the truth rather than a
 * fallback: with no headphones and no car, the phone speaker is where the sound goes.
 */
@Composable
expect fun rememberOutputDevice(): OutputDevice

/** True while Android Auto shows Sonora on the screen of a car. */
@Composable
expect fun rememberAndroidAutoRunning(): Boolean
