package app.vanshajpahwa.sonora.expect

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.media.AudioDeviceCallback
import android.media.AudioDeviceInfo
import android.media.AudioManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.core.content.getSystemService
import kotlin.math.roundToInt

// Not in the public SDK, though it is the broadcast the volume keys produce.
private const val VOLUME_CHANGED_ACTION = "android.media.VOLUME_CHANGED_ACTION"

// Outputs music can play through. A headset also appears as a call route and the phone lists its
// earpiece, and neither is somewhere a song goes.
private val MEDIA_SINKS =
    setOf(
        AudioDeviceInfo.TYPE_BUILTIN_SPEAKER,
        AudioDeviceInfo.TYPE_WIRED_HEADPHONES,
        AudioDeviceInfo.TYPE_WIRED_HEADSET,
        AudioDeviceInfo.TYPE_USB_HEADSET,
        AudioDeviceInfo.TYPE_BLUETOOTH_A2DP,
        AudioDeviceInfo.TYPE_BLE_HEADSET,
        AudioDeviceInfo.TYPE_BLE_SPEAKER,
        AudioDeviceInfo.TYPE_HEARING_AID,
        AudioDeviceInfo.TYPE_USB_DEVICE,
        AudioDeviceInfo.TYPE_DOCK,
        AudioDeviceInfo.TYPE_AUX_LINE,
        AudioDeviceInfo.TYPE_LINE_ANALOG,
        AudioDeviceInfo.TYPE_LINE_DIGITAL,
        AudioDeviceInfo.TYPE_HDMI,
        AudioDeviceInfo.TYPE_HDMI_ARC,
        AudioDeviceInfo.TYPE_HDMI_EARC,
    )

@Composable
actual fun rememberOtherOutputs(): List<OutputDevice> {
    val context = LocalContext.current
    val audioManager = remember(context) { context.getSystemService<AudioManager>() }
    val current = rememberOutputDevice()
    var connected by remember { mutableStateOf(audioManager.connectedOutputs()) }
    DisposableEffect(audioManager) {
        val manager = audioManager ?: return@DisposableEffect onDispose { }
        val callback =
            object : AudioDeviceCallback() {
                override fun onAudioDevicesAdded(addedDevices: Array<out AudioDeviceInfo>?) {
                    connected = manager.connectedOutputs()
                }

                override fun onAudioDevicesRemoved(removedDevices: Array<out AudioDeviceInfo>?) {
                    connected = manager.connectedOutputs()
                }
            }
        manager.registerAudioDeviceCallback(callback, null)
        onDispose { manager.unregisterAudioDeviceCallback(callback) }
    }
    return connected.filter { it != current }
}

private fun AudioManager?.connectedOutputs(): List<OutputDevice> =
    this
        ?.getDevices(AudioManager.GET_DEVICES_OUTPUTS)
        .orEmpty()
        .filter { it.type in MEDIA_SINKS }
        .map { it.asOutputDevice() }
        .distinct()

@Composable
actual fun rememberMediaVolume(): MediaVolume {
    val context = LocalContext.current
    val audioManager = remember(context) { context.getSystemService<AudioManager>() }
    var fraction by remember { mutableFloatStateOf(audioManager.musicFraction()) }
    DisposableEffect(context, audioManager) {
        val receiver =
            object : BroadcastReceiver() {
                override fun onReceive(
                    context: Context?,
                    intent: Intent?,
                ) {
                    fraction = audioManager.musicFraction()
                }
            }
        ContextCompat.registerReceiver(context, receiver, IntentFilter(VOLUME_CHANGED_ACTION), ContextCompat.RECEIVER_NOT_EXPORTED)
        onDispose { context.unregisterReceiver(receiver) }
    }
    return MediaVolume(fraction) { value ->
        val manager = audioManager ?: return@MediaVolume
        val max = manager.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
        // Wrapped: Do Not Disturb can refuse a change, and that must not crash the sheet.
        runCatching {
            manager.setStreamVolume(AudioManager.STREAM_MUSIC, (value * max).roundToInt().coerceIn(0, max), 0)
        }
    }
}

private fun AudioManager?.musicFraction(): Float {
    val manager = this ?: return 0f
    val max = manager.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
    return if (max > 0) manager.getStreamVolume(AudioManager.STREAM_MUSIC).toFloat() / max else 0f
}
