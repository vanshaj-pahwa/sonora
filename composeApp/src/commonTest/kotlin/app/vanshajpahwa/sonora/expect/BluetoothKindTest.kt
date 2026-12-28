package app.vanshajpahwa.sonora.expect

import kotlin.test.Test
import kotlin.test.assertEquals

class BluetoothKindTest {
    @Test
    fun earbudsAndHeadsets() {
        for (name in listOf("Galaxy Buds2 Pro", "Echo Buds", "AirPods Pro", "Sony Headphones")) {
            assertEquals(OutputKind.Earbuds, bluetoothKind(name), name)
        }
    }

    @Test
    fun speakers() {
        for (name in listOf("Echo Dot", "JBL Flip 6", "Bose SoundLink Mini", "Samsung Soundbar")) {
            assertEquals(OutputKind.BluetoothSpeaker, bluetoothKind(name), name)
        }
    }

    @Test
    fun cars() {
        for (name in listOf("Media Nav Evolution", "My Car", "Uconnect")) {
            assertEquals(OutputKind.Car, bluetoothKind(name), name)
        }
    }

    @Test
    fun aNameWithoutAHint() {
        for (name in listOf("Rockerz 450", "BT-4021", "")) {
            assertEquals(OutputKind.Bluetooth, bluetoothKind(name), name)
        }
    }

    @Test
    fun aWordInsideAnotherIsNoHint() {
        assertEquals(OutputKind.Bluetooth, bluetoothKind("Oscar"))
        assertEquals(OutputKind.Bluetooth, bluetoothKind("Honest Audio"))
    }
}
