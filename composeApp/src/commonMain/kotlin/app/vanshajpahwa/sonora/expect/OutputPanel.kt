package app.vanshajpahwa.sonora.expect

import androidx.compose.runtime.Composable

/** Media volume as a fraction of its range, and the way to change it. */
class MediaVolume(
    val fraction: Float,
    val set: (Float) -> Unit,
)

/** Connected outputs that audio is not going to right now. Empty when the current one is the only one. */
@Composable
expect fun rememberOtherOutputs(): List<OutputDevice>

/** The media volume, following the hardware keys while it is on screen. */
@Composable
expect fun rememberMediaVolume(): MediaVolume
