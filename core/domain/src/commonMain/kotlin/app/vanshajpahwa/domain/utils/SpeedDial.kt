package app.vanshajpahwa.domain.utils

import app.vanshajpahwa.domain.data.entities.SongEntity
import app.vanshajpahwa.domain.data.model.browse.album.Track

/**
 * Speed dial with [size] places: the songs of this phone first, then the account's songs in the
 * places left empty. An account song that is already there, as audio or as video, is left out.
 */
fun fillSpeedDial(
    own: List<SongEntity>,
    account: List<Track>,
    size: Int,
): List<SongEntity> {
    val free = size - own.size
    if (free <= 0) return own.take(size)
    val shown = own.map { SongIdentity.of(it.videoId, it.title, it.artistName.orEmpty()) }
    return own + account.withoutRepeatsOf(shown).take(free).map { it.toSongEntity() }
}
