package app.vanshajpahwa.sonora.ui.component

import androidx.compose.ui.graphics.Color

/**
 * The colour picked out of each cover, by artwork url, so a cover is only read once however many
 * times it comes back on screen. Kept for as long as the app runs. Main thread only.
 */
object ArtworkColors {
    private const val MAX_COVERS = 500
    private val colors = LinkedHashMap<String, Color>()

    operator fun get(url: String): Color? = colors[url]

    operator fun set(
        url: String,
        color: Color,
    ) {
        colors[url] = color
        if (colors.size > MAX_COVERS) colors.remove(colors.keys.first())
    }
}
