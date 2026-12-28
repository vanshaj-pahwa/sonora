package app.vanshajpahwa.sonora.ui.component

/**
 * List keys that stay with a song when rows above it come, go or move. A song that is in the list
 * more than once gets a number after its id, because two rows may not share a key.
 */
internal fun rowKeys(ids: List<String>): List<String> {
    val seen = HashMap<String, Int>()
    return ids.map { id ->
        val times = seen.getOrElse(id) { 0 }
        seen[id] = times + 1
        if (times == 0) id else "$id#$times"
    }
}
