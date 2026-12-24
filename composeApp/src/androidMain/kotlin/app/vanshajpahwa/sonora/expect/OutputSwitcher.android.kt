package app.vanshajpahwa.sonora.expect

import android.content.Context
import android.content.Intent
import android.media.MediaRouter2
import android.os.Build
import org.koin.core.context.GlobalContext

// Literals because none of these are in the public SDK, even though the platform dispatches them.
private const val ACTION_SYSTEM_UI_OUTPUT = "com.android.systemui.action.LAUNCH_MEDIA_OUTPUT_DIALOG"
private const val SYSTEM_UI_PACKAGE = "com.android.systemui"
private const val EXTRA_SYSTEM_UI_PACKAGE_NAME = "package_name"
private const val ACTION_SETTINGS_OUTPUT = "com.android.settings.panel.action.MEDIA_OUTPUT"
private const val EXTRA_SETTINGS_PACKAGE_NAME = "com.android.settings.panel.extra.PACKAGE_NAME"

/**
 * The system media output picker, the same sheet the volume panel opens.
 *
 * How to reach it moved twice: a Settings panel on Android 11, a System UI broadcast from 12, and a
 * platform call from 14. Each is tried newest first, because an older route that no longer exists
 * fails silently and the tap then does nothing.
 */
actual fun openOutputSwitcher() {
    val context = GlobalContext.get().get<Context>()
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
        val shown = runCatching { MediaRouter2.getInstance(context).showSystemOutputSwitcher() }.getOrDefault(false)
        if (shown) return
    }
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        // Sent without asking who receives it: package visibility can hide System UI from that
        // query, and a broadcast nobody takes is harmless.
        context.sendBroadcast(
            Intent(ACTION_SYSTEM_UI_OUTPUT)
                .setPackage(SYSTEM_UI_PACKAGE)
                .putExtra(EXTRA_SYSTEM_UI_PACKAGE_NAME, context.packageName),
        )
        return
    }
    // Wrapped: a panel is not guaranteed on every build, and failing to find one must not take
    // playback down with it.
    runCatching {
        context.startActivity(
            Intent(ACTION_SETTINGS_OUTPUT)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                .putExtra(EXTRA_SETTINGS_PACKAGE_NAME, context.packageName),
        )
    }
}
