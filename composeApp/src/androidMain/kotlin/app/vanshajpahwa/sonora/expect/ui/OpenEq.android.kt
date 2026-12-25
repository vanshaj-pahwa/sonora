package app.vanshajpahwa.sonora.expect.ui

import android.content.Intent
import android.media.audiofx.AudioEffect
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import app.vanshajpahwa.logger.Logger
import kotlinx.coroutines.runBlocking
import org.jetbrains.compose.resources.getString
import app.vanshajpahwa.sonora.resources.Res
import app.vanshajpahwa.sonora.resources.no_equalizer
import app.vanshajpahwa.sonora.ui.component.AppSnackbar
import app.vanshajpahwa.sonora.ui.component.AppSnackbarMessage

@Composable
actual fun openEqResult(audioSessionId: Int): OpenEqLauncher {
    val context = LocalContext.current
    val resultLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) {}
    return object : OpenEqLauncher {
        override fun launch() {
            val eqIntent = Intent(AudioEffect.ACTION_DISPLAY_AUDIO_EFFECT_CONTROL_PANEL)
            eqIntent.putExtra(AudioEffect.EXTRA_PACKAGE_NAME, context.packageName)
            eqIntent.putExtra(AudioEffect.EXTRA_AUDIO_SESSION, audioSessionId)
            eqIntent.putExtra(AudioEffect.EXTRA_CONTENT_TYPE, AudioEffect.CONTENT_TYPE_MUSIC)
            val packageManager = context.packageManager
            val resolveInfo: List<*> = packageManager.queryIntentActivities(eqIntent, 0)
            Logger.d("EQ", resolveInfo.toString())
            if (resolveInfo.isEmpty()) {
                AppSnackbar.show(AppSnackbarMessage(runBlocking { getString(Res.string.no_equalizer) }))
            } else {
                resultLauncher.launch(eqIntent)
            }
        }
    }
}