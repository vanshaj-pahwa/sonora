package app.vanshajpahwa.sonora.expect

import androidx.compose.runtime.Composable

@Composable
actual fun rememberOtherOutputs(): List<OutputDevice> = emptyList()

@Composable
actual fun rememberMediaVolume(): MediaVolume = MediaVolume(1f) { }
