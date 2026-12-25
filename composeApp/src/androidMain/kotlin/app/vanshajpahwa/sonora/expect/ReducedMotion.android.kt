package app.vanshajpahwa.sonora.expect

import android.content.ContentResolver
import android.database.ContentObserver
import android.os.Handler
import android.os.Looper
import android.os.PowerManager
import android.provider.Settings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.getSystemService

@Composable
actual fun isMotionReduced(): Boolean {
    val context = LocalContext.current
    return remember(context) {
        // ANIMATOR_DURATION_SCALE at 0 is how Android reports "remove animations", both from the
        // accessibility setting and from developer options. Battery saver is checked separately
        // because it suppresses motion without touching that scale.
        val animationsOff = animationsRemoved(context.contentResolver)
        val powerSaving = context.getSystemService<PowerManager>()?.isPowerSaveMode == true
        animationsOff || powerSaving
    }
}

@Composable
actual fun systemAnimationsRemoved(): Boolean {
    val resolver = LocalContext.current.applicationContext.contentResolver
    var removed by remember(resolver) { mutableStateOf(animationsRemoved(resolver)) }
    DisposableEffect(resolver) {
        val observer =
            object : ContentObserver(Handler(Looper.getMainLooper())) {
                override fun onChange(selfChange: Boolean) {
                    removed = animationsRemoved(resolver)
                }
            }
        resolver.registerContentObserver(
            Settings.Global.getUriFor(Settings.Global.ANIMATOR_DURATION_SCALE),
            false,
            observer,
        )
        // The setting can change between the first read and the registration.
        removed = animationsRemoved(resolver)
        onDispose { resolver.unregisterContentObserver(observer) }
    }
    return removed
}

private fun animationsRemoved(resolver: ContentResolver): Boolean =
    Settings.Global.getFloat(resolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f
