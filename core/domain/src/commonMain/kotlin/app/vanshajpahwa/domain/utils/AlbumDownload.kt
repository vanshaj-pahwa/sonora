package app.vanshajpahwa.domain.utils

import app.vanshajpahwa.domain.data.entities.DownloadState
import app.vanshajpahwa.domain.manager.DataStoreManager
import app.vanshajpahwa.domain.mediaservice.handler.DownloadHandler
import app.vanshajpahwa.domain.repository.SongRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.firstOrNull

/** Whether saving an album also downloads it. Kept as text, like every other stored setting. */
const val DOWNLOAD_SAVED_ALBUMS = "download_saved_albums"

suspend fun DataStoreManager.downloadsSavedAlbums(): Boolean =
    getString(DOWNLOAD_SAVED_ALBUMS).first() == DataStoreManager.TRUE

/** Starts a download for every one of [videoIds] that is stored and not on the phone yet. */
suspend fun DownloadHandler.downloadMissing(
    videoIds: List<String>,
    songs: SongRepository,
) {
    songs
        .getSongsByListVideoId(videoIds)
        .firstOrNull()
        .orEmpty()
        .filter { it.downloadState != DownloadState.STATE_DOWNLOADED }
        .forEach { downloadTrack(it.videoId, it.title, it.thumbnails.orEmpty()) }
}
