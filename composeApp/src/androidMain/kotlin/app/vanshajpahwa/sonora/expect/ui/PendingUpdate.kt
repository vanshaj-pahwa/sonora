package app.vanshajpahwa.sonora.expect.ui

import android.annotation.SuppressLint
import android.content.Context
import androidx.core.content.edit
import androidx.core.content.pm.PackageInfoCompat
import java.io.File

/**
 * Remembers that the app is installing its own update, so the new version can tell that apart from
 * an update that came from anywhere else.
 */
object PendingUpdate {
    private const val PREFERENCES = "app_update"
    private const val REPLACED_VERSION = "replaced_version"

    // Written at once: the install ends this process, and a delayed write would end with it.
    @SuppressLint("ApplySharedPref")
    fun remember(context: Context) =
        preferences(context).edit(commit = true) { putLong(REPLACED_VERSION, versionCode(context)) }

    fun forget(context: Context) = preferences(context).edit { remove(REPLACED_VERSION) }

    /** Call after the app was replaced. True once, if the app did that itself with another version. */
    fun takeFinished(context: Context): Boolean {
        val replaced = preferences(context).getLong(REPLACED_VERSION, -1)
        forget(context)
        // The downloaded file has done its job, also when the system's own page installed it, and
        // nothing else would remove it before the next one.
        downloads(context).deleteRecursively()
        return replaced != -1L && replaced != versionCode(context)
    }

    /** Where a release is kept from its download until it is installed. */
    fun downloads(context: Context) = File(context.cacheDir, "updates")

    private fun preferences(context: Context) = context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE)

    private fun versionCode(context: Context): Long =
        PackageInfoCompat.getLongVersionCode(context.packageManager.getPackageInfo(context.packageName, 0))
}
