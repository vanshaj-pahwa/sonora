package app.vanshajpahwa.kotlinytmusicscraper.extractor

import app.vanshajpahwa.kotlinytmusicscraper.models.SongItem
import app.vanshajpahwa.kotlinytmusicscraper.models.response.DownloadProgress

/**
 * Stream addresses by itag. [checked] is true when one of them has already answered a request, so
 * the caller does not have to ask again.
 */
data class StreamUrls(
    val urls: List<Pair<Int, String>>,
    val checked: Boolean,
)

expect class Extractor() {
    fun init()

    fun logIn(cookie: String?)

    fun mergeAudioVideoDownload(filePath: String): DownloadProgress

    fun saveAudioWithThumbnail(
        filePath: String,
        track: SongItem,
    ): DownloadProgress

    fun newPipePlayer(videoId: String): StreamUrls
}