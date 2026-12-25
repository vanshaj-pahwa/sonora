package app.vanshajpahwa.domain.repository

import app.vanshajpahwa.domain.data.entities.NotificationEntity
import app.vanshajpahwa.domain.data.model.cookie.CookieItem
import app.vanshajpahwa.domain.data.type.RecentlyType
import app.vanshajpahwa.domain.manager.DataStoreManager
import kotlinx.coroutines.flow.Flow

interface CommonRepository {
    fun init(cookiePath: String, dataStoreManager: DataStoreManager)

    // Database
    fun closeDatabase()

    fun getDatabasePath(): String?

    suspend fun databaseDaoCheckpoint()

    // Recently data
    fun getAllRecentData(): Flow<List<RecentlyType>>

    /** The newest date in the recent list, as stored. Emits on every write to its tables. */
    fun observeLatestRecentDate(): Flow<Long?>

    /** Emits when a playlist, its songs or a downloaded collection changes. The value means nothing. */
    fun observePlaylistChanges(): Flow<Int>

    fun observeDownloadedSongCount(): Flow<Int>

    fun observeLikedSongCount(): Flow<Int>

    fun observeFollowedArtistCount(): Flow<Int>

    // Notifications
    suspend fun insertNotification(notificationEntity: NotificationEntity)

    suspend fun getAllNotifications(): Flow<List<NotificationEntity>?>

    /** The same rows as [getAllNotifications], emitted again whenever the table changes. */
    fun observeNotifications(): Flow<List<NotificationEntity>>

    suspend fun isNotificationExists(link: String): Boolean

    suspend fun deleteNotification(id: Long)

    suspend fun writeTextToFile(text: String, filePath: String): Boolean

    suspend fun getCookiesFromInternalDatabase(url: String, packageName: String): CookieItem
}