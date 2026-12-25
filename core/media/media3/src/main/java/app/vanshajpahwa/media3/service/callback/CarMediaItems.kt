package app.vanshajpahwa.media3.service.callback

import android.content.ContentResolver
import android.content.Context
import android.net.Uri
import android.os.Bundle
import androidx.annotation.DrawableRes
import androidx.core.net.toUri
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.util.UnstableApi
import androidx.media3.session.MediaConstants
import app.vanshajpahwa.domain.data.entities.SongEntity
import app.vanshajpahwa.domain.data.model.browse.album.Track
import app.vanshajpahwa.domain.utils.connectArtists
import app.vanshajpahwa.domain.utils.toListName

/**
 * The media ids of the car browse tree.
 *
 * A song is `<list id>/<video id>`: the list it was shown in, then the song. A video id never holds
 * a slash, so the last segment always names the song and everything before it names the queue to
 * build around it. An action is `action/<kind>/<list id>` and plays without being a song itself.
 */
internal object CarMediaIds {
    const val ROOT = "root"
    const val HOME = "home"
    const val FAVORITE = "favorite"
    const val PLAYLIST = "playlist"
    const val DOWNLOADED = "downloaded"
    const val SONG = "song"
    const val MOST_PLAYED = "most_played"
    const val RECENTLY_PLAYED = "recently_played"
    const val ALBUM = "album"
    const val ONLINE_PLAYLIST = "online_playlist"
    const val SUGGESTION = "suggestion"
    const val CHART = "chart"
    const val SEARCH = "search"

    private const val ACTION = "action"
    const val ACTION_PLAY = "play"
    const val ACTION_SHUFFLE = "shuffle"
    const val ACTION_RESUME = "resume"
    const val RESUME = "$ACTION/$ACTION_RESUME"

    fun child(
        parent: String,
        key: String,
    ) = "$parent/${Uri.encode(key)}"

    fun action(
        kind: String,
        listId: String,
    ) = "$ACTION/$kind/$listId"

    fun isAction(mediaId: String) = mediaId.startsWith("$ACTION/")

    /** The kind and the list of an action id; the list is blank for Resume. */
    fun parseAction(mediaId: String): Pair<String, String> {
        val rest = mediaId.removePrefix("$ACTION/")
        return rest.substringBefore('/') to rest.substringAfter('/', "")
    }

    fun listOf(mediaId: String) = mediaId.substringBeforeLast('/', "")

    fun videoOf(mediaId: String) = mediaId.substringAfterLast('/')

    /** The key after [prefix] in a list id such as `album/<id>`, or null for another list. */
    fun keyOf(
        listId: String,
        prefix: String,
    ): String? =
        if (listId.startsWith("$prefix/")) {
            Uri.decode(listId.removePrefix("$prefix/")).takeIf { it.isNotBlank() }
        } else {
            null
        }
}

/** Builds the [MediaItem]s both car surfaces draw. */
@UnstableApi
internal class CarMediaItems(
    private val context: Context,
) {
    fun drawableUri(
        @DrawableRes id: Int,
    ): Uri =
        Uri
            .Builder()
            .scheme(ContentResolver.SCHEME_ANDROID_RESOURCE)
            .authority(context.resources.getResourcePackageName(id))
            .appendPath(context.resources.getResourceTypeName(id))
            .appendPath(context.resources.getResourceEntryName(id))
            .build()

    fun folder(
        id: String,
        title: String,
        subtitle: String?,
        art: Uri?,
        mediaType: Int,
        group: String? = null,
        grid: Boolean = true,
    ): MediaItem =
        item(
            id = id,
            title = title,
            subtitle = subtitle,
            art = art,
            mediaType = mediaType,
            playable = false,
            group = group,
            grid = grid,
        )

    /** A row or tile that starts playback when tapped and is never queued as a song. */
    fun action(
        id: String,
        title: String,
        subtitle: String?,
        @DrawableRes icon: Int,
        group: String? = null,
        grid: Boolean = false,
    ): MediaItem =
        item(
            id = id,
            title = title,
            subtitle = subtitle,
            art = drawableUri(icon),
            mediaType = MediaMetadata.MEDIA_TYPE_PLAYLIST,
            playable = true,
            group = group,
            grid = grid,
        )

    fun song(
        listId: String,
        song: SongEntity,
        group: String? = null,
        grid: Boolean = false,
    ): MediaItem =
        item(
            id = "$listId/${song.videoId}",
            title = song.title,
            subtitle = song.artistName?.joinToString(", "),
            art = song.thumbnails?.toUri(),
            mediaType = MediaMetadata.MEDIA_TYPE_MUSIC,
            playable = true,
            group = group,
            grid = grid,
        )

    fun song(
        listId: String,
        track: Track,
        group: String? = null,
        grid: Boolean = false,
    ): MediaItem =
        item(
            id = "$listId/${track.videoId}",
            title = track.title,
            subtitle = track.artists?.toListName()?.connectArtists(),
            art =
                track.thumbnails
                    ?.lastOrNull()
                    ?.url
                    ?.toUri(),
            mediaType = MediaMetadata.MEDIA_TYPE_MUSIC,
            playable = true,
            group = group,
            grid = grid,
        )

    private fun item(
        id: String,
        title: String,
        subtitle: String?,
        art: Uri?,
        mediaType: Int,
        playable: Boolean,
        group: String?,
        grid: Boolean,
    ): MediaItem {
        // The style is set on every item, so a list can mix tiles and rows and neither surface has
        // to guess from whether the item plays or opens.
        val extras =
            Bundle().apply {
                putInt(
                    MediaConstants.EXTRAS_KEY_CONTENT_STYLE_SINGLE_ITEM,
                    if (grid) {
                        MediaConstants.EXTRAS_VALUE_CONTENT_STYLE_GRID_ITEM
                    } else {
                        MediaConstants.EXTRAS_VALUE_CONTENT_STYLE_LIST_ITEM
                    },
                )
                if (!group.isNullOrBlank()) {
                    putString(MediaConstants.EXTRAS_KEY_CONTENT_STYLE_GROUP_TITLE, group)
                }
            }
        return MediaItem
            .Builder()
            .setMediaId(id)
            .setMediaMetadata(
                MediaMetadata
                    .Builder()
                    .setTitle(title)
                    .setSubtitle(subtitle)
                    .setArtist(subtitle)
                    .setArtworkUri(art)
                    .setIsPlayable(playable)
                    .setIsBrowsable(!playable)
                    .setMediaType(mediaType)
                    .setExtras(extras)
                    .build(),
            ).build()
    }

    companion object {
        fun isGrid(item: MediaItem): Boolean =
            item.mediaMetadata.extras?.getInt(MediaConstants.EXTRAS_KEY_CONTENT_STYLE_SINGLE_ITEM) ==
                MediaConstants.EXTRAS_VALUE_CONTENT_STYLE_GRID_ITEM

        fun groupOf(item: MediaItem): String? =
            item.mediaMetadata.extras?.getString(MediaConstants.EXTRAS_KEY_CONTENT_STYLE_GROUP_TITLE)
    }
}
