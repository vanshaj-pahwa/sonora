package app.vanshajpahwa.media3.file

/** "Artist - Title.m4a", without what a file name on a phone, a computer or a memory card cannot hold. */
internal object SongFileName {
    fun of(
        artist: String?,
        title: String,
    ): String {
        // The title of a video often starts with the artist already.
        val first = artist?.takeIf { it.isNotBlank() && !title.startsWith(it, ignoreCase = true) }
        val name = listOfNotNull(first, title).joinToString(" - ")
        val clean = name.replace(FORBIDDEN, " ").replace(SPACES, " ").trim(' ', '.')
        return clean.ifEmpty { "Song" }.cut(MAX_BYTES).trim(' ', '.') + ".m4a"
    }

    // The limit of a file name is in bytes, and a Hindi letter takes three of them.
    private fun String.cut(bytes: Int): String {
        var end = length
        while (substring(0, end).encodeToByteArray().size > bytes) {
            end = offsetByCodePoints(end, -1)
        }
        return substring(0, end)
    }

    private val FORBIDDEN = Regex("""[\\/:*?"<>|\p{Cntrl}]""")
    private val SPACES = Regex("""\s+""")
    private const val MAX_BYTES = 200
}
