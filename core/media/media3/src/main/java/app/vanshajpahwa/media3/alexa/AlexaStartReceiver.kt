package app.vanshajpahwa.media3.alexa

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

/** Connects again after the phone was restarted or the app was updated. */
class AlexaStartReceiver :
    BroadcastReceiver(),
    KoinComponent {
    private val mode: AlexaModeImpl by inject()

    override fun onReceive(
        context: Context,
        intent: Intent,
    ) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED || intent.action == Intent.ACTION_MY_PACKAGE_REPLACED) mode.startIfOn()
    }
}
