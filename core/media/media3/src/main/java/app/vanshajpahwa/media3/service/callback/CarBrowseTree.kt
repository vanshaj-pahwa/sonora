package app.vanshajpahwa.media3.service.callback

import android.content.Context
import androidx.core.net.toUri
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.util.UnstableApi
import app.vanshajpahwa.media3.R

/**
 * The lists of the car, by parent id.
 *
 * Both car surfaces draw from here: the classic browse tree returns these lists as they are, and
 * the templated screens read the same lists through the session and only decide how to lay them
 * out. Nothing in here waits on the network except a list that exists nowhere else, and that wait
 * is capped by [CarLibrary].
 */
@UnstableApi
internal class CarBrowseTree(
    private val context: Context,
    private val items: CarMediaItems,
    private val library: CarLibrary,
    private val home: CarHomeBuilder,
) {
    suspend fun children(parentId: String): List<MediaItem> =
        when (parentId) {
            CarMediaIds.ROOT -> root()
            CarMediaIds.HOME -> home.children()
            CarMediaIds.PLAYLIST -> playlists()
            else -> songs(parentId)
        }

    private fun root(): List<MediaItem> =
        listOf(
            tab(CarMediaIds.HOME, R.string.home, R.drawable.ic_car_home, MediaMetadata.MEDIA_TYPE_FOLDER_MIXED),
            tab(CarMediaIds.FAVORITE, R.string.favorites, R.drawable.ic_car_favourites, MediaMetadata.MEDIA_TYPE_PLAYLIST),
            tab(CarMediaIds.PLAYLIST, R.string.playlists, R.drawable.ic_car_playlists, MediaMetadata.MEDIA_TYPE_FOLDER_PLAYLISTS),
            tab(CarMediaIds.DOWNLOADED, R.string.downloaded, R.drawable.ic_car_downloaded, MediaMetadata.MEDIA_TYPE_PLAYLIST),
        )

    private fun tab(
        id: String,
        titleRes: Int,
        icon: Int,
        mediaType: Int,
    ) = items.folder(id, context.getString(titleRes), null, items.drawableUri(icon), mediaType)

    /** Shuffle all, All songs, then the listener's own playlists, as one list. */
    private suspend fun playlists(): List<MediaItem> {
        val songCount = library.allSongs().size
        val head =
            if (songCount == 0) {
                emptyList()
            } else {
                listOfNotNull(
                    shuffleAll(CarMediaIds.SONG, songCount),
                    items.folder(
                        id = CarMediaIds.SONG,
                        title = context.getString(R.string.car_all_songs),
                        subtitle = songCountText(songCount),
                        art = items.drawableUri(R.drawable.ic_car_songs),
                        mediaType = MediaMetadata.MEDIA_TYPE_PLAYLIST,
                        grid = false,
                    ),
                )
            }
        return head +
            library.localPlaylists().filter { !it.tracks.isNullOrEmpty() }.sortedBy { it.inLibrary }.map {
                items.folder(
                    id = CarMediaIds.child(CarMediaIds.PLAYLIST, it.id.toString()),
                    title = it.title,
                    subtitle = songCountText(it.tracks?.size ?: 0),
                    art = it.thumbnail?.toUri() ?: items.drawableUri(R.drawable.ic_car_playlists),
                    mediaType = MediaMetadata.MEDIA_TYPE_PLAYLIST,
                    grid = false,
                )
            }
    }

    /**
     * The songs of a list, under the rows that play all of it. An empty list has no such rows:
     * there would be nothing for them to start.
     */
    private suspend fun songs(listId: String): List<MediaItem> {
        val tracks = library.songList(listId)?.tracks.orEmpty()
        if (tracks.isEmpty()) return emptyList()
        val head =
            when {
                listId == CarMediaIds.FAVORITE || listId == CarMediaIds.DOWNLOADED -> {
                    listOfNotNull(shuffleAll(listId, tracks.size))
                }

                listId == CarMediaIds.SONG || OPENED_LISTS.any { listId.startsWith("$it/") } -> {
                    listOfNotNull(
                        items.action(
                            id = CarMediaIds.action(CarMediaIds.ACTION_PLAY, listId),
                            title = context.getString(R.string.car_play_all),
                            subtitle = songCountText(tracks.size),
                            icon = R.drawable.ic_car_play,
                        ),
                        items.action(
                            id = CarMediaIds.action(CarMediaIds.ACTION_SHUFFLE, listId),
                            title = context.getString(R.string.shuffle),
                            subtitle = null,
                            icon = R.drawable.ic_car_shuffle,
                        ).takeIf { tracks.size >= SHUFFLE_FROM },
                    )
                }

                else -> {
                    emptyList()
                }
            }
        return head + tracks.map { items.song(listId, it) }
    }

    private fun shuffleAll(
        listId: String,
        songCount: Int,
    ): MediaItem? = if (songCount < SHUFFLE_FROM) null else shuffleAllRow(listId, songCount)

    private fun shuffleAllRow(
        listId: String,
        songCount: Int,
    ) = items.action(
        id = CarMediaIds.action(CarMediaIds.ACTION_SHUFFLE, listId),
        title = context.getString(R.string.car_shuffle_all),
        subtitle = songCountText(songCount),
        icon = R.drawable.ic_car_shuffle,
    )

    private fun songCountText(count: Int) = context.resources.getQuantityString(R.plurals.n_song, count, count)

    private companion object {
        /** One song has no order to mix up. */
        const val SHUFFLE_FROM = 2

        /** Lists that are opened from a tile or a row, as against the tabs. */
        val OPENED_LISTS = listOf(CarMediaIds.PLAYLIST, CarMediaIds.ALBUM, CarMediaIds.ONLINE_PLAYLIST)
    }
}
