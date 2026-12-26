package app.vanshajpahwa.sonora.expect

import android.content.Context
import android.content.Intent
import android.os.storage.StorageManager
import android.provider.Settings
import org.koin.mp.KoinPlatform.getKoin

actual fun openStorageSettings() {
    val context: Context = getKoin().get()
    // Not every phone has the page with cleaning suggestions.
    listOf(StorageManager.ACTION_MANAGE_STORAGE, Settings.ACTION_INTERNAL_STORAGE_SETTINGS, Settings.ACTION_SETTINGS).any { action ->
        runCatching { context.startActivity(Intent(action).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }.isSuccess
    }
}
