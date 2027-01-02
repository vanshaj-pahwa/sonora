package app.vanshajpahwa.data.parser

import app.vanshajpahwa.domain.data.model.browse.album.Track
import app.vanshajpahwa.kotlinytmusicscraper.models.MusicResponsiveListItemRenderer
import app.vanshajpahwa.kotlinytmusicscraper.models.response.BrowseResponse

private const val PODCAST_EPISODE = "MUSIC_VIDEO_TYPE_PODCAST_EPISODE"

/**
 * The songs on the account's history page, newest first and each once.
 *
 * The page has one shelf per day. Null when it has rows but none can be read, so that a changed page
 * is not taken for an empty history.
 */
internal fun parseHistory(response: BrowseResponse): List<Track>? {
    val rows =
        response.contents
            ?.singleColumnBrowseResultsRenderer
            ?.tabs
            ?.firstOrNull()
            ?.tabRenderer
            ?.content
            ?.sectionListRenderer
            ?.contents
            ?.flatMap { it.musicShelfRenderer?.contents.orEmpty() }
            ?.mapNotNull { it.musicResponsiveListItemRenderer }
            ?: return null
    val songs = rows.filterNot { it.isEpisode() }.mapNotNull { it.toHistoryTrack() }.distinctBy { it.videoId }
    return songs.takeIf { it.isNotEmpty() || rows.isEmpty() }
}

private fun MusicResponsiveListItemRenderer.isEpisode(): Boolean =
    listOfNotNull(
        navigationEndpoint,
        overlay?.musicItemThumbnailOverlayRenderer?.content?.musicPlayButtonRenderer?.playNavigationEndpoint,
        flexColumns.firstOrNull()?.musicResponsiveListItemFlexColumnRenderer?.text?.runs?.firstOrNull()?.navigationEndpoint,
    ).any { it.watchEndpoint?.watchEndpointMusicSupportedConfigs?.watchEndpointMusicConfig?.musicVideoType == PODCAST_EPISODE }

private fun MusicResponsiveListItemRenderer.toHistoryTrack(): Track? {
    val columns = findSongColumns(this)
    val title =
        flexColumns
            .getOrNull(columns.titleIndex ?: 0)
            ?.musicResponsiveListItemFlexColumnRenderer
            ?.text
            ?.runs
            ?.firstOrNull()
            ?.text
            ?.takeIf { it.isNotBlank() } ?: return null
    val duration =
        fixedColumns
            ?.firstOrNull()
            ?.musicResponsiveListItemFlexColumnRenderer
            ?.text
            ?.runs
            ?.firstOrNull()
            ?.text
    return Track(
        album = parseSongAlbumAt(this, columns.albumIndex),
        artists = parseSongArtistsAt(this, columns.artistIndex),
        duration = duration.orEmpty(),
        durationSeconds = parseDurationSeconds(duration),
        isAvailable = true,
        isExplicit = badges?.any { it.musicInlineBadgeRenderer?.icon?.iconType == "MUSIC_EXPLICIT_BADGE" } == true,
        likeStatus = "INDIFFERENT",
        thumbnails = thumbnail?.musicThumbnailRenderer?.thumbnail?.thumbnails?.toListThumbnail()?.ifEmpty { null },
        title = title,
        videoId = videoId ?: return null,
        videoType = "video",
        category = null,
        feedbackTokens = null,
        resultType = null,
    )
}
