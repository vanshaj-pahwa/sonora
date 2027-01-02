package app.vanshajpahwa.data.io

import androidx.datastore.preferences.core.PreferencesFileSerializer
import app.vanshajpahwa.data.dataStore.DataStoreManagerImpl
import java.io.ByteArrayOutputStream
import java.io.File

/** The settings file as it goes into a backup: complete, but without the Spotify login. */
suspend fun settingsForBackup(file: File): ByteArray {
    val settings = file.inputStream().buffered().use { PreferencesFileSerializer.readFrom(it) }.toMutablePreferences()
    DataStoreManagerImpl.SPOTIFY_LOGIN_KEYS.forEach { settings.remove(it) }
    return ByteArrayOutputStream().also { PreferencesFileSerializer.writeTo(settings, it) }.toByteArray()
}
