package app.vanshajpahwa.data.spotify

import app.vanshajpahwa.data.db.datasource.LocalDataSource
import app.vanshajpahwa.domain.data.entities.LocalPlaylistEntity
import app.vanshajpahwa.domain.data.entities.PairSongLocalPlaylist
import app.vanshajpahwa.domain.data.model.browse.album.Track
import app.vanshajpahwa.domain.spotify.ImportLibrary
import app.vanshajpahwa.domain.spotify.ImportMemory
import app.vanshajpahwa.domain.spotify.SourceList
import app.vanshajpahwa.domain.utils.toSongEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import okio.FileSystem
import okio.Path

internal class RoomImportLibrary(
    private val database: LocalDataSource,
    private val files: FileSystem,
    private val file: Path,
) : ImportLibrary {
    private val json = Json { ignoreUnknownKeys = true }

    override suspend fun keep(track: Track) =
        withContext(Dispatchers.IO) {
            database.insertSongs(listOf(track.copy(thumbnails = track.thumbnails?.ifEmpty { null }).toSongEntity()))
        }

    override suspend fun stored(videoIds: List<String>): Set<String> =
        withContext(Dispatchers.IO) { videoIds.filter { database.getSong(it) != null }.toSet() }

    override suspend fun hasPlaylist(id: Long): Boolean = withContext(Dispatchers.IO) { database.getLocalPlaylist(id) != null }

    override suspend fun addToPlaylist(
        id: Long?,
        list: SourceList,
        videoIds: List<String>,
    ): Long =
        withContext(Dispatchers.IO) {
            val playlist = id?.let { database.getLocalPlaylist(it) }
            if (playlist == null) {
                val songs = videoIds.distinct()
                val cover = songs.firstNotNullOfOrNull { database.getSong(it)?.thumbnails?.takeIf { url -> url.isNotBlank() } }
                database.insertLocalPlaylistWithTracks(LocalPlaylistEntity(title = list.title, thumbnail = cover, tracks = songs), songs)
            } else {
                val before = playlist.tracks.orEmpty()
                val new = videoIds.distinct() - before.toSet()
                new.forEachIndexed { index, videoId ->
                    database.insertPairSongLocalPlaylist(
                        PairSongLocalPlaylist(playlistId = playlist.id, songId = videoId, position = before.size + index),
                    )
                }
                database.updateLocalPlaylistTracks(before + new, playlist.id)
                playlist.id
            }
        }

    override suspend fun load(): ImportMemory =
        withContext(Dispatchers.IO) {
            runCatching { json.decodeFromString<ImportMemory>(files.read(file) { readUtf8() }) }.getOrDefault(ImportMemory())
        }

    override suspend fun save(memory: ImportMemory) =
        withContext(Dispatchers.IO) {
            // Written beside the old file first, so that being cut off never leaves half a file.
            val next = file.parent!! / "${file.name}.new"
            files.write(next) { writeUtf8(json.encodeToString(memory)) }
            files.atomicMove(next, file)
        }
}
