package app.vanshajpahwa.sonora.utils

import app.vanshajpahwa.sonora.resources.Res
import app.vanshajpahwa.sonora.resources.release_alert_artists_more
import app.vanshajpahwa.sonora.resources.release_alert_text_artists
import app.vanshajpahwa.sonora.resources.release_alert_text_more
import app.vanshajpahwa.sonora.resources.release_alert_text_one
import app.vanshajpahwa.sonora.resources.release_alert_title_artist
import app.vanshajpahwa.sonora.resources.release_alert_title_count
import org.jetbrains.compose.resources.getString

/** One release as the daily alert names it. */
data class ReleaseAlertItem(
    val artist: String,
    val title: String,
)

/** The wording of one alert: [lines] is the expanded list, one release each. */
data class ReleaseAlertText(
    val title: String,
    val text: String,
    val lines: List<String>,
)

private const val MAX_ARTISTS_NAMED = 3

/**
 * Words a single alert for everything one check found, or null when it found nothing.
 *
 * One artist is named in the title with the release in the text. Several artists become a count,
 * with the artists listed in the text, so the alert stays one notification however much came out.
 */
suspend fun buildReleaseAlertText(items: List<ReleaseAlertItem>): ReleaseAlertText? {
    val first = items.firstOrNull() ?: return null
    val artists = items.map { it.artist }.distinct()
    val lines = items.map { "${it.title}, ${it.artist}" }
    if (artists.size == 1) {
        return ReleaseAlertText(
            title = getString(Res.string.release_alert_title_artist, first.artist),
            text =
                if (items.size == 1) {
                    getString(Res.string.release_alert_text_one, first.title)
                } else {
                    getString(Res.string.release_alert_text_more, first.title, items.size - 1)
                },
            lines = lines,
        )
    }
    val named =
        if (artists.size <= MAX_ARTISTS_NAMED) {
            artists.joinToString()
        } else {
            val shown = artists.take(MAX_ARTISTS_NAMED - 1)
            getString(Res.string.release_alert_artists_more, shown.joinToString(), artists.size - shown.size)
        }
    return ReleaseAlertText(
        title = getString(Res.string.release_alert_title_count, items.size),
        text = getString(Res.string.release_alert_text_artists, named),
        lines = lines,
    )
}
