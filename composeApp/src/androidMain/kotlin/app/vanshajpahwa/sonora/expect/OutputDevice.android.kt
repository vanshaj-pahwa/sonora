package app.vanshajpahwa.sonora.expect

import android.media.AudioAttributes
import android.media.AudioDeviceCallback
import android.media.AudioDeviceInfo
import android.media.AudioManager
import android.os.Build
import android.os.Handler
import android.os.Looper
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.car.app.connection.CarConnection
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.getSystemService
import androidx.lifecycle.Observer
import androidx.lifecycle.compose.LifecycleResumeEffect

/** The list of devices can change a moment before the route does, so the route is read twice. */
private const val ROUTE_SETTLE_MS = 400L

@Composable
actual fun rememberOutputDevice(): OutputDevice {
    val context = LocalContext.current
    val audioManager = remember(context) { context.getSystemService<AudioManager>() }
    var device by remember { mutableStateOf(audioManager.currentOutput()) }

    // Registered rather than polled. Routes change when a plug is pulled or a connection drops,
    // which is exactly the moment this needs to be right, and a poll would either be late or run
    // forever for something that changes a handful of times a session.
    DisposableEffect(audioManager) {
        val manager = audioManager ?: return@DisposableEffect onDispose { }
        val handler = Handler(Looper.getMainLooper())
        val read = Runnable { device = manager.currentOutput() }
        val callback =
            object : AudioDeviceCallback() {
                override fun onAudioDevicesAdded(addedDevices: Array<out AudioDeviceInfo>?) = readTwice()

                override fun onAudioDevicesRemoved(removedDevices: Array<out AudioDeviceInfo>?) = readTwice()

                private fun readTwice() {
                    read.run()
                    handler.removeCallbacks(read)
                    handler.postDelayed(read, ROUTE_SETTLE_MS)
                }
            }
        manager.registerAudioDeviceCallback(callback, null)
        onDispose {
            manager.unregisterAudioDeviceCallback(callback)
            handler.removeCallbacks(read)
        }
    }
    // The device callback only fires when something connects or disconnects. Picking another
    // output in the system panel while both stay connected changes the route without either, and
    // the panel pauses this screen, so coming back is the moment to read it again.
    LifecycleResumeEffect(audioManager) {
        device = audioManager.currentOutput()
        onPauseOrDispose { }
    }
    // Android Auto takes the sound over a link that Android does not list as a device.
    return if (rememberAndroidAutoRunning() && device.kind == OutputKind.Phone) OutputDevice(OutputKind.Car) else device
}

@Composable
actual fun rememberAndroidAutoRunning(): Boolean {
    val context = LocalContext.current
    var running by remember { mutableStateOf(false) }
    DisposableEffect(context) {
        val connection = CarConnection(context.applicationContext).type
        val observer = Observer<Int> { running = it == CarConnection.CONNECTION_TYPE_PROJECTION }
        connection.observeForever(observer)
        onDispose { connection.removeObserver(observer) }
    }
    return running
}

/**
 * Reads the route audio would take right now.
 *
 * Asks the platform which device it would use for music rather than listing what is connected and
 * choosing: a phone can have three outputs attached at once, and only one of them is playing.
 */
private fun AudioManager?.currentOutput(): OutputDevice {
    val manager = this ?: return OutputDevice(OutputKind.Phone)
    val routed =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val attributes =
                AudioAttributes
                    .Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .build()
            manager.getAudioDevicesForAttributes(attributes).firstOrNull()
        } else {
            // Before the routing query existed, the best available answer is the connected outputs,
            // preferring anything that is not the built in speaker: if something is plugged in or
            // paired, that is where music goes.
            manager
                .getDevices(AudioManager.GET_DEVICES_OUTPUTS)
                .sortedBy { it.type == AudioDeviceInfo.TYPE_BUILTIN_SPEAKER }
                .firstOrNull()
        } ?: return OutputDevice(OutputKind.Phone)
    return routed.asOutputDevice()
}

internal fun AudioDeviceInfo.asOutputDevice(): OutputDevice {
    val kind =
        when (type) {
            AudioDeviceInfo.TYPE_WIRED_HEADPHONES,
            AudioDeviceInfo.TYPE_WIRED_HEADSET,
            AudioDeviceInfo.TYPE_USB_HEADSET,
            -> OutputKind.Wired

            AudioDeviceInfo.TYPE_BLUETOOTH_A2DP,
            AudioDeviceInfo.TYPE_BLUETOOTH_SCO,
            -> bluetoothKind(productName?.toString().orEmpty())

            AudioDeviceInfo.TYPE_BLE_HEADSET,
            AudioDeviceInfo.TYPE_HEARING_AID,
            -> OutputKind.Earbuds

            AudioDeviceInfo.TYPE_BLE_BROADCAST -> OutputKind.Bluetooth

            AudioDeviceInfo.TYPE_BLE_SPEAKER -> OutputKind.BluetoothSpeaker

            AudioDeviceInfo.TYPE_USB_DEVICE,
            AudioDeviceInfo.TYPE_USB_ACCESSORY,
            AudioDeviceInfo.TYPE_DOCK,
            AudioDeviceInfo.TYPE_AUX_LINE,
            AudioDeviceInfo.TYPE_LINE_ANALOG,
            AudioDeviceInfo.TYPE_LINE_DIGITAL,
            -> OutputKind.Speaker

            AudioDeviceInfo.TYPE_HDMI,
            AudioDeviceInfo.TYPE_HDMI_ARC,
            AudioDeviceInfo.TYPE_HDMI_EARC,
            -> OutputKind.Cast

            else -> OutputKind.Phone
        }
    // The built in speaker needs no name, and naming it would only add a second thing to read.
    val name = if (kind == OutputKind.Phone) "" else productName?.toString().orEmpty()
    return OutputDevice(kind = kind, name = name)
}
