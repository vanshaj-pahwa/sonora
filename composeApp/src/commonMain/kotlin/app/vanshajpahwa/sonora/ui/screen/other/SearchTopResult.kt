package app.vanshajpahwa.sonora.ui.screen.other

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import app.vanshajpahwa.common.Config
import app.vanshajpahwa.domain.data.entities.SongEntity
import app.vanshajpahwa.domain.data.model.browse.album.Track
import app.vanshajpahwa.domain.data.model.searchResult.albums.AlbumsResult
import app.vanshajpahwa.domain.data.model.searchResult.artists.ArtistsResult
import app.vanshajpahwa.domain.data.model.searchResult.playlists.PlaylistsResult
import app.vanshajpahwa.domain.data.model.searchResult.songs.Album as SongAlbum
import app.vanshajpahwa.domain.data.model.searchResult.songs.SongsResult
import app.vanshajpahwa.domain.data.model.searchResult.videos.VideosResult
import app.vanshajpahwa.domain.data.type.SearchResultType
import app.vanshajpahwa.domain.utils.isRadioPlaylistId
import app.vanshajpahwa.domain.utils.toSongEntity
import app.vanshajpahwa.domain.utils.toTrack
import app.vanshajpahwa.sonora.expect.ui.toImageBitmap
import app.vanshajpahwa.sonora.extension.formatSecondsLabel
import app.vanshajpahwa.sonora.extension.getColorFromPalette
import app.vanshajpahwa.sonora.extension.normalizeDurationLabel
import app.vanshajpahwa.sonora.extension.toShortViewCount
import app.vanshajpahwa.sonora.resources.Res
import app.vanshajpahwa.sonora.resources.add_to_a_playlist
import app.vanshajpahwa.sonora.resources.album
import app.vanshajpahwa.sonora.resources.artist
import app.vanshajpahwa.sonora.resources.artist_following
import app.vanshajpahwa.sonora.resources.follow
import app.vanshajpahwa.sonora.resources.like
import app.vanshajpahwa.sonora.resources.liked
import app.vanshajpahwa.sonora.resources.n_song
import app.vanshajpahwa.sonora.resources.pause
import app.vanshajpahwa.sonora.resources.play
import app.vanshajpahwa.sonora.resources.play_next
import app.vanshajpahwa.sonora.resources.playlist
import app.vanshajpahwa.sonora.resources.save
import app.vanshajpahwa.sonora.resources.saved
import app.vanshajpahwa.sonora.resources.search_artist_played_songs
import app.vanshajpahwa.sonora.resources.search_from_the_album
import app.vanshajpahwa.sonora.resources.search_latest_release
import app.vanshajpahwa.sonora.resources.search_play_top_songs
import app.vanshajpahwa.sonora.resources.search_played_times
import app.vanshajpahwa.sonora.resources.shuffle
import app.vanshajpahwa.sonora.resources.song
import app.vanshajpahwa.sonora.resources.start_radio
import app.vanshajpahwa.sonora.resources.video
import app.vanshajpahwa.sonora.ui.component.RippleIconButton
import app.vanshajpahwa.sonora.ui.component.glassPageCardFill
import app.vanshajpahwa.sonora.ui.component.rememberHolderPainter
import app.vanshajpahwa.sonora.ui.component.songClickable
import app.vanshajpahwa.sonora.ui.icon.Album
import app.vanshajpahwa.sonora.ui.icon.ArrowForwardIos
import app.vanshajpahwa.sonora.ui.icon.Check
import app.vanshajpahwa.sonora.ui.icon.Favorite
import app.vanshajpahwa.sonora.ui.icon.FavoriteBorder
import app.vanshajpahwa.sonora.ui.icon.Headphones
import app.vanshajpahwa.sonora.ui.icon.MoreVert
import app.vanshajpahwa.sonora.ui.icon.PauseFilled
import app.vanshajpahwa.sonora.ui.icon.PersonAdd
import app.vanshajpahwa.sonora.ui.icon.PlayArrowFilled
import app.vanshajpahwa.sonora.ui.icon.PlaylistAdd
import app.vanshajpahwa.sonora.ui.icon.QueueMusic
import app.vanshajpahwa.sonora.ui.icon.Sensors
import app.vanshajpahwa.sonora.ui.icon.Shuffle
import app.vanshajpahwa.sonora.ui.icon.SonoraIcons
import app.vanshajpahwa.sonora.ui.theme.LocalIsDarkTheme
import app.vanshajpahwa.sonora.ui.theme.SonoraShapes
import app.vanshajpahwa.sonora.ui.component.MainButton
import app.vanshajpahwa.sonora.ui.component.QuietIconButton
import app.vanshajpahwa.sonora.ui.component.SonoraButtonGap
import app.vanshajpahwa.sonora.ui.component.SonoraButtonSize
import app.vanshajpahwa.sonora.ui.theme.typo
import app.vanshajpahwa.sonora.viewModel.ArtistLocalInfo
import app.vanshajpahwa.sonora.viewModel.ArtistRelease
import app.vanshajpahwa.sonora.viewModel.ArtistSpotlight
import app.vanshajpahwa.sonora.viewModel.SearchType
import coil3.compose.AsyncImage
import com.kmpalette.rememberPaletteState
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

/**
 * The single result most likely to be what the query asked for, or null with nothing to offer.
 *
 * Search runs one request per type, each ranked by YouTube within its own type, and nothing ranks
 * across them. This scores the head of each list against the query: how much of the query the
 * title and artist names account for, how much of the title the query names, and a small nudge for
 * YouTube's own order. "you karan aujla" lands on the song You, while "karan aujla" lands on the
 * artist, whose name is the whole query. A query that matches nothing falls back to YouTube's
 * first song.
 */
fun pickTopResult(
    query: String,
    songs: List<SongsResult>,
    videos: List<VideosResult>,
    artists: List<ArtistsResult>,
    albums: List<AlbumsResult> = emptyList(),
    playlists: List<PlaylistsResult> = emptyList(),
): SearchResultType? {
    val queryTokens = tokens(query).toSet()
    val candidates =
        songs.take(5).mapIndexed { rank, song ->
            Candidate(song, song.title.orEmpty(), song.artists.orEmpty().map { it.name }, rank, 0.0)
        } +
            artists.take(2).mapIndexed { rank, artist ->
                Candidate(artist, artist.artist, emptyList(), rank, 0.0)
            } +
            // Behind songs on a tie: the same track as a music video is the weaker thing to feature.
            videos.take(3).mapIndexed { rank, video ->
                Candidate(video, video.title, video.artists.orEmpty().map { it.name }, rank, -0.1)
            } +
            // An album loses a tie to its own title track, and a playlist to anything it was named after.
            albums.take(2).mapIndexed { rank, album ->
                Candidate(album, album.title, album.artists.map { it.name }, rank, -0.05)
            } +
            playlists
                .filter { it.resultType != "Podcast" && !it.browseId.isRadioPlaylistId() }
                .take(2)
                .mapIndexed { rank, playlist ->
                    Candidate(playlist, playlist.title, emptyList(), rank, -0.15)
                }
    if (queryTokens.isEmpty()) return candidates.firstOrNull()?.result
    return candidates.maxByOrNull { it.score(queryTokens) }?.result
}

private class Candidate(
    val result: SearchResultType,
    val name: String,
    val credits: List<String>,
    val rank: Int,
    val typeBias: Double,
) {
    fun score(query: Set<String>): Double {
        val nameTokens = tokens(name)
        if (nameTokens.isEmpty()) return Double.NEGATIVE_INFINITY
        val creditTokens = credits.flatMap(::tokens).toSet()
        val coverage = query.count { it in nameTokens || it in creditTokens }.toDouble() / query.size
        val precision = nameTokens.count { it in query }.toDouble() / nameTokens.size
        return coverage + 0.5 * precision - 0.05 * rank + typeBias
    }
}

// Bracketed asides ("(feat. X)", "[Official Video]") and joining words say nothing about which
// result was meant, and left in they dilute every score equally.
private val BRACKETED = Regex("""\(.*?\)|\[.*?]""")
private val SEPARATORS = Regex("""[^\p{L}\p{N}]+""")
private val FILLER = setOf("by", "the", "a", "ft", "feat", "official", "video", "audio", "lyrics", "song")

private fun tokens(text: String): List<String> =
    text
        .lowercase()
        .replace(BRACKETED, " ")
        .split(SEPARATORS)
        .filter { it.isNotBlank() && it !in FILLER }

/** One titled block of the All results, capped at [limit] rows with the rest behind See all. */
data class SearchSection(
    val type: SearchType,
    val items: List<SearchResultType>,
    val limit: Int,
)

/** Room between the card's edge and its content. */
private val CardPadding = 16.dp

private val ArtistPhotoSize = 132.dp

// How far the artist photo runs past the card's top and end edges, where the card cuts it off.
private val ArtistPhotoPastTop = 28.dp
private val ArtistPhotoPastEnd = 12.dp

/** The artist header is at least this tall, so whatever follows it starts below the photo. */
private val ArtistHeaderMinHeight = 74.dp

private val CoverSize = 76.dp

/** The brightest the card's tint may be on the dark theme and still carry light text. */
private const val MAX_TINT_LUMINANCE = 0.26f

// The gradient reaches the page colour a little past the far corner, so the corner keeps some tint.
private const val GRADIENT_REACH = 1.2f

/**
 * Card tints already worked out, by artwork url. A card that comes back into view takes its colour
 * from here at once instead of fading in from the neutral fill again.
 */
private val artworkTints = mutableStateMapOf<String, Color>()

/** Fills the top result card for whichever kind of result won. */
@Composable
fun SearchTopResult(
    result: SearchResultType,
    spotlight: ArtistSpotlight?,
    artistLocal: ArtistLocalInfo?,
    songLocal: SongEntity?,
    collectionSaved: Boolean,
    collectionSongs: Int?,
    currentVideoId: String?,
    isPlaying: Boolean,
    onPlay: (Track, String) -> Unit,
    onPlayPause: () -> Unit,
    onPlayNext: (Track) -> Unit,
    onToggleLike: (Track) -> Unit,
    onSave: (SongEntity) -> Unit,
    onMoreSong: (Track) -> Unit,
    onOpenAlbum: (String) -> Unit,
    onOpenPlaylist: (String) -> Unit,
    onOpenArtist: (ArtistsResult) -> Unit,
    onPlayTopSongs: (ArtistSpotlight) -> Unit,
    onShuffleArtist: (ArtistsResult) -> Unit,
    onStartRadio: (ArtistsResult) -> Unit,
    onToggleFollow: (ArtistsResult) -> Unit,
    onPlayRelease: (ArtistRelease) -> Unit,
    onPlayCollection: (SearchResultType) -> Unit,
    onShuffleCollection: (SearchResultType) -> Unit,
    onToggleSaveCollection: (SearchResultType) -> Unit,
    onMoreCollection: (SearchResultType) -> Unit,
    modifier: Modifier = Modifier,
    glass: Boolean = false,
) {
    when (result) {
        is SongsResult -> {
            val track = result.toTrack()
            // Only the row stored for this song; a previous search's may still be held.
            val local = songLocal?.takeIf { it.videoId == result.videoId }
            TrackTopResult(
                label = stringResource(Res.string.song),
                title = result.title.orEmpty(),
                artists = result.artists.orEmpty().joinToString { it.name },
                duration = durationLabel(result.duration, result.durationSeconds),
                thumbnail = result.thumbnails?.lastOrNull()?.url,
                wideArtwork = false,
                playCount = local?.totalPlayTime?.toInt() ?: 0,
                liked = local?.liked == true,
                album = result.album?.takeIf { it.id.isNotBlank() && it.name.isNotBlank() },
                isCurrent = result.videoId == currentVideoId,
                isPlaying = isPlaying,
                onPlay = { onPlay(track, Config.SONG_CLICK) },
                onPlayPause = onPlayPause,
                onPlayNext = { onPlayNext(track) },
                onToggleLike = { onToggleLike(track) },
                onSave = { onSave(track.toSongEntity()) },
                onMore = { onMoreSong(track) },
                onOpenAlbum = onOpenAlbum,
                glass = glass,
                modifier = modifier,
            )
        }

        is VideosResult -> {
            val track = result.toTrack()
            val local = songLocal?.takeIf { it.videoId == result.videoId }
            TrackTopResult(
                label = stringResource(Res.string.video),
                title = result.title,
                artists = result.artists.orEmpty().joinToString { it.name },
                duration = durationLabel(result.duration, result.durationSeconds),
                thumbnail = result.thumbnails?.lastOrNull()?.url,
                wideArtwork = true,
                playCount = local?.totalPlayTime?.toInt() ?: 0,
                liked = local?.liked == true,
                album = null,
                isCurrent = result.videoId == currentVideoId,
                isPlaying = isPlaying,
                onPlay = { onPlay(track, Config.VIDEO_CLICK) },
                onPlayPause = onPlayPause,
                onPlayNext = { onPlayNext(track) },
                onToggleLike = { onToggleLike(track) },
                onSave = { onSave(track.toSongEntity()) },
                onMore = { onMoreSong(track) },
                onOpenAlbum = onOpenAlbum,
                glass = glass,
                modifier = modifier,
            )
        }

        is ArtistsResult -> {
            // Only what was loaded for this artist; a previous search's may still be held.
            ArtistTopResult(
                artist = result,
                spotlight = spotlight?.takeIf { it.channelId == result.browseId },
                local = artistLocal?.takeIf { it.channelId == result.browseId },
                onOpen = { onOpenArtist(result) },
                onPlayTopSongs = onPlayTopSongs,
                onShuffle = { onShuffleArtist(result) },
                onStartRadio = { onStartRadio(result) },
                onToggleFollow = { onToggleFollow(result) },
                onPlayRelease = onPlayRelease,
                glass = glass,
                modifier = modifier,
            )
        }

        is AlbumsResult -> {
            MediaTopResult(
                label = stringResource(Res.string.album),
                title = result.title,
                subtitle = result.artists.joinToString { it.name },
                stat = collectionSongs?.let { pluralStringResource(Res.plurals.n_song, it, it) },
                statIsPlays = false,
                duration = null,
                thumbnail = result.thumbnails.lastOrNull()?.url,
                wideArtwork = false,
                onClick = { onOpenAlbum(result.browseId) },
                onMore = { onMoreCollection(result) },
                glass = glass,
                modifier = modifier,
            ) {
                CollectionActions(
                    saved = collectionSaved,
                    onPlay = { onPlayCollection(result) },
                    onShuffle = { onShuffleCollection(result) },
                    onToggleSave = { onToggleSaveCollection(result) },
                )
            }
        }

        is PlaylistsResult -> {
            // YouTube sends the count as display text, and now and then as a bare number.
            val count = result.itemCount.trim()
            val songCount =
                (collectionSongs ?: count.toIntOrNull())?.let { pluralStringResource(Res.plurals.n_song, it, it) }
                    ?: count.takeIf { it.isNotEmpty() }
            MediaTopResult(
                label = stringResource(Res.string.playlist),
                title = result.title,
                subtitle = result.author.ifEmpty { "YouTube Music" },
                stat = songCount,
                statIsPlays = false,
                duration = null,
                thumbnail = result.thumbnails.lastOrNull()?.url,
                wideArtwork = false,
                onClick = { onOpenPlaylist(result.browseId) },
                onMore = { onMoreCollection(result) },
                glass = glass,
                modifier = modifier,
            ) {
                CollectionActions(
                    saved = collectionSaved,
                    onPlay = { onPlayCollection(result) },
                    onShuffle = { onShuffleCollection(result) },
                    onToggleSave = { onToggleSaveCollection(result) },
                )
            }
        }

        else -> Unit
    }
}

/** A song or video as the top result. Tapping the card plays it; a long press opens its menu. */
@Composable
private fun TrackTopResult(
    label: String,
    title: String,
    artists: String,
    duration: String?,
    thumbnail: String?,
    wideArtwork: Boolean,
    playCount: Int,
    liked: Boolean,
    album: SongAlbum?,
    isCurrent: Boolean,
    isPlaying: Boolean,
    onPlay: () -> Unit,
    onPlayPause: () -> Unit,
    onPlayNext: () -> Unit,
    onToggleLike: () -> Unit,
    onSave: () -> Unit,
    onMore: () -> Unit,
    onOpenAlbum: (String) -> Unit,
    glass: Boolean,
    modifier: Modifier = Modifier,
) {
    MediaTopResult(
        label = label,
        title = title,
        subtitle = artists,
        stat =
            if (playCount > 0) {
                pluralStringResource(Res.plurals.search_played_times, playCount, playCount)
            } else {
                null
            },
        statIsPlays = true,
        duration = duration,
        thumbnail = thumbnail,
        wideArtwork = wideArtwork,
        onClick = onPlay,
        onMore = onMore,
        glass = glass,
        modifier = modifier,
        strip =
            if (album != null) {
                {
                    TopResultStrip(onClick = { onOpenAlbum(album.id) }) {
                        Icon(
                            imageVector = SonoraIcons.Album,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp),
                        )
                        Spacer(Modifier.width(12.dp))
                        Text(
                            text = stringResource(Res.string.search_from_the_album, album.name),
                            style = typo().bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                        Spacer(Modifier.width(8.dp))
                        Icon(
                            imageVector = SonoraIcons.ArrowForwardIos,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(14.dp),
                        )
                    }
                }
            } else {
                null
            },
    ) {
        // On the song already loaded the button controls the player rather than restarting it.
        if (isCurrent) {
            MainButton(
                text = stringResource(if (isPlaying) Res.string.pause else Res.string.play),
                onClick = onPlayPause,
                modifier = Modifier.weight(1f),
                icon = if (isPlaying) SonoraIcons.PauseFilled else SonoraIcons.PlayArrowFilled,
                size = SonoraButtonSize.Card,
            )
        } else {
            MainButton(
                text = stringResource(Res.string.play),
                onClick = onPlay,
                modifier = Modifier.weight(1f),
                icon = SonoraIcons.PlayArrowFilled,
                size = SonoraButtonSize.Card,
            )
        }
        CardIconButton(
            icon = SonoraIcons.QueueMusic,
            contentDescription = stringResource(Res.string.play_next),
            onClick = onPlayNext,
        )
        CardIconButton(
            icon = if (liked) SonoraIcons.Favorite else SonoraIcons.FavoriteBorder,
            contentDescription = stringResource(if (liked) Res.string.liked else Res.string.like),
            accent = liked,
            onClick = onToggleLike,
        )
        CardIconButton(
            icon = SonoraIcons.PlaylistAdd,
            contentDescription = stringResource(Res.string.add_to_a_playlist),
            onClick = onSave,
        )
    }
}

/** Play, Shuffle and Save for an album or playlist top result. */
@Composable
private fun RowScope.CollectionActions(
    saved: Boolean,
    onPlay: () -> Unit,
    onShuffle: () -> Unit,
    onToggleSave: () -> Unit,
) {
    MainButton(
        text = stringResource(Res.string.play),
        onClick = onPlay,
        modifier = Modifier.weight(1f),
        icon = SonoraIcons.PlayArrowFilled,
        size = SonoraButtonSize.Card,
    )
    CardIconButton(
        icon = SonoraIcons.Shuffle,
        contentDescription = stringResource(Res.string.shuffle),
        onClick = onShuffle,
    )
    CardIconButton(
        icon = if (saved) SonoraIcons.Favorite else SonoraIcons.FavoriteBorder,
        contentDescription = stringResource(if (saved) Res.string.saved else Res.string.save),
        accent = saved,
        onClick = onToggleSave,
    )
}

/**
 * The card for anything with a cover: a song, a video, an album or a playlist. [stat] and
 * [duration] share one line, and only [stat] gives way when the line runs out of room.
 */
@Composable
private fun MediaTopResult(
    label: String,
    title: String,
    subtitle: String,
    stat: String?,
    statIsPlays: Boolean,
    duration: String?,
    thumbnail: String?,
    wideArtwork: Boolean,
    onClick: () -> Unit,
    onMore: (() -> Unit)?,
    glass: Boolean,
    modifier: Modifier = Modifier,
    strip: (@Composable () -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit,
) {
    TopResultCard(
        artworkUrl = thumbnail,
        glass = glass,
        onClick = onClick,
        onLongClick = onMore,
        modifier = modifier,
    ) { onArtwork ->
        Column(modifier = Modifier.fillMaxWidth().padding(vertical = CardPadding)) {
            Row(
                // The menu button brings 12dp of its own around the glyph, hence the smaller end.
                modifier = Modifier.padding(start = CardPadding, end = if (onMore != null) 4.dp else CardPadding),
                verticalAlignment = Alignment.Top,
            ) {
                Box(modifier = Modifier.size(CoverSize), contentAlignment = Alignment.Center) {
                    AsyncImage(
                        model = thumbnail,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        placeholder = rememberHolderPainter(isVideo = wideArtwork),
                        error = rememberHolderPainter(isVideo = wideArtwork),
                        onSuccess = { onArtwork(it.result.image.toImageBitmap()) },
                        modifier =
                            (if (wideArtwork) Modifier.fillMaxWidth().aspectRatio(16f / 9f) else Modifier.fillMaxSize())
                                .clip(SonoraShapes.Media),
                    )
                }
                Spacer(Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = label,
                        style = typo().bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                    )
                    Text(
                        text = title,
                        style = typo().headlineMedium.copy(fontWeight = FontWeight.Medium),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (subtitle.isNotBlank()) {
                        Text(
                            text = subtitle,
                            style = typo().bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    if (stat != null || duration != null) {
                        Spacer(Modifier.height(4.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (stat != null) {
                                if (statIsPlays) {
                                    Icon(
                                        imageVector = SonoraIcons.Headphones,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(14.dp),
                                    )
                                    Spacer(Modifier.width(6.dp))
                                }
                                Text(
                                    text = stat,
                                    style = typo().bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false),
                                )
                            }
                            if (duration != null) {
                                // Its own text with no weight, so it is measured first and never wraps.
                                Text(
                                    text = if (stat != null) " · $duration" else duration,
                                    style = typo().bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    softWrap = false,
                                )
                            }
                        }
                    }
                }
                if (onMore != null) {
                    RippleIconButton(
                        imageVector = SonoraIcons.MoreVert,
                        // Lifts the glyph to the label's line; the button centres it 12dp lower.
                        modifier = Modifier.offset(y = (-12).dp),
                        tint = MaterialTheme.colorScheme.onSurface,
                        onClick = onMore,
                    )
                }
            }
            if (strip != null) {
                Spacer(Modifier.height(14.dp))
                Box(modifier = Modifier.padding(horizontal = CardPadding)) { strip() }
            }
            Spacer(Modifier.height(10.dp))
            TopResultActions(content = actions)
        }
    }
}

/**
 * The artist on a card of their own: who they are, what this device has played of them or how
 * many follow them, their newest release, and ways to start listening. Tapping the card opens the
 * artist page.
 *
 * The audience line and the release come from [spotlight], an artist fetch that lands a moment
 * after the search does. Until then the card stands on the search row alone.
 */
@Composable
private fun ArtistTopResult(
    artist: ArtistsResult,
    spotlight: ArtistSpotlight?,
    local: ArtistLocalInfo?,
    onOpen: () -> Unit,
    onPlayTopSongs: (ArtistSpotlight) -> Unit,
    onShuffle: () -> Unit,
    onStartRadio: () -> Unit,
    onToggleFollow: () -> Unit,
    onPlayRelease: (ArtistRelease) -> Unit,
    glass: Boolean,
    modifier: Modifier = Modifier,
) {
    val photo = remember(artist) { largerArtwork(artist.thumbnails.lastOrNull()?.url) }
    TopResultCard(
        artworkUrl = photo,
        glass = glass,
        onClick = onOpen,
        onLongClick = null,
        modifier = modifier,
    ) { onArtwork ->
        // Drawn inside the card, which clips it, so the part past the corner is cut off there and
        // nothing reaches the search bar and chips above.
        AsyncImage(
            model = photo,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            placeholder = rememberHolderPainter(),
            error = rememberHolderPainter(),
            onSuccess = { onArtwork(it.result.image.toImageBitmap()) },
            modifier =
                Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = ArtistPhotoPastEnd, y = -ArtistPhotoPastTop)
                    .size(ArtistPhotoSize)
                    .clip(CircleShape),
        )
        Column(modifier = Modifier.fillMaxWidth().padding(vertical = CardPadding)) {
            Column(
                modifier =
                    Modifier
                        // Ends short of the photo.
                        .padding(start = CardPadding, end = ArtistPhotoSize - ArtistPhotoPastEnd + 12.dp)
                        .heightIn(min = ArtistHeaderMinHeight),
            ) {
                Text(
                    text = stringResource(Res.string.artist),
                    style = typo().bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                )
                Text(
                    text = artist.artist,
                    style = typo().headlineLarge.copy(fontWeight = FontWeight.Medium),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(4.dp))
                val played = local?.playedSongs ?: 0
                Row(verticalAlignment = Alignment.Top) {
                    if (played > 0) {
                        Icon(
                            imageVector = SonoraIcons.Headphones,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(top = 2.dp).size(14.dp),
                        )
                        Spacer(Modifier.width(6.dp))
                    }
                    // Always laid out, empty until there is something to say, so the card keeps
                    // its height when the subscriber count lands.
                    Text(
                        text =
                            if (played > 0) {
                                pluralStringResource(Res.plurals.search_artist_played_songs, played, played)
                            } else {
                                spotlight?.subscribers?.takeIf { it.isNotBlank() }?.toShortViewCount().orEmpty()
                            },
                        style = typo().bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            Spacer(Modifier.height(14.dp))
            // Nothing is held for the strip while the artist fetch is out; it opens when a release arrives.
            val release = spotlight?.latestRelease
            AnimatedVisibility(
                visible = release != null,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically(),
            ) {
                Column(modifier = Modifier.padding(start = CardPadding, end = CardPadding, bottom = 4.dp)) {
                    if (release != null) {
                        TopResultStrip(onClick = { onPlayRelease(release) }) {
                            AsyncImage(
                                model = release.thumbnail,
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                placeholder = rememberHolderPainter(),
                                error = rememberHolderPainter(),
                                modifier = Modifier.size(40.dp).clip(SonoraShapes.Media),
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = stringResource(Res.string.search_latest_release),
                                    style = typo().bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                )
                                Text(
                                    text = release.title,
                                    style = typo().titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            Spacer(Modifier.width(8.dp))
                            Icon(
                                imageVector = SonoraIcons.PlayArrowFilled,
                                contentDescription = stringResource(Res.string.play),
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                }
            }
            TopResultActions {
                val withSongs = spotlight?.takeIf { it.topSongs.isNotEmpty() }
                MainButton(
                    text = stringResource(Res.string.search_play_top_songs),
                    // Nothing to play until the artist's songs have loaded.
                    enabled = withSongs != null,
                    onClick = { withSongs?.let(onPlayTopSongs) },
                    modifier = Modifier.weight(1f),
                    icon = SonoraIcons.PlayArrowFilled,
                    size = SonoraButtonSize.Card,
                )
                if (artist.shuffleId.isNotBlank() || spotlight?.shuffle != null || withSongs != null) {
                    CardIconButton(
                        icon = SonoraIcons.Shuffle,
                        contentDescription = stringResource(Res.string.shuffle),
                        onClick = onShuffle,
                    )
                }
                if (artist.radioId.isNotBlank() || spotlight?.radio != null) {
                    CardIconButton(
                        icon = SonoraIcons.Sensors,
                        contentDescription = stringResource(Res.string.start_radio),
                        onClick = onStartRadio,
                    )
                }
                val followed = local?.followed == true
                CardIconButton(
                    icon = if (followed) SonoraIcons.Check else SonoraIcons.PersonAdd,
                    contentDescription = stringResource(if (followed) Res.string.artist_following else Res.string.follow),
                    onClick = onToggleFollow,
                )
            }
        }
    }
}

/**
 * The shell every top result shares: the card shape, and a gradient that runs from the artwork's
 * colour at the top start corner to the page colour at the bottom end. It is never glass and has
 * no outline. With [glass] the page has the artwork glow behind it, so the gradient ends in the
 * page's thin veil and the card has no hard far edge.
 *
 * [content] is handed a callback for the loaded artwork, which is where the colour comes from.
 * The card is clipped to its shape, so content placed past an edge is cut off there.
 */
@Composable
private fun TopResultCard(
    artworkUrl: String?,
    glass: Boolean,
    onClick: () -> Unit,
    onLongClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.(onArtwork: (ImageBitmap) -> Unit) -> Unit,
) {
    val dark = LocalIsDarkTheme.current
    val page = MaterialTheme.colorScheme.background
    val paletteState = rememberPaletteState()
    var artwork by remember(artworkUrl) { mutableStateOf<ImageBitmap?>(null) }
    LaunchedEffect(artworkUrl, artwork) {
        val source = artwork ?: return@LaunchedEffect
        if (artworkUrl == null || artworkUrl in artworkTints) return@LaunchedEffect
        paletteState.generate(source)
        val picked = paletteState.palette?.getColorFromPalette() ?: return@LaunchedEffect
        // A palette with no usable swatch comes back fully transparent.
        if (picked.alpha > 0f) artworkTints[artworkUrl] = picked.copy(alpha = 1f)
    }
    val neutral = if (glass) glassPageCardFill() else MaterialTheme.colorScheme.surfaceContainer
    val picked = artworkUrl?.let { artworkTints[it] }
    // Text on the card is the theme's own. On the dark theme the colour is held dark enough for
    // it, and on the light theme it is washed out towards the page instead.
    val target =
        when {
            picked == null -> neutral
            dark -> picked.dimmedForLightText()
            else -> lerp(picked, page, 0.72f)
        }
    val tint by animateColorAsState(targetValue = target, animationSpec = tween(600), label = "top_result_tint")
    val farCorner = if (glass) glassPageCardFill() else page
    val onArtwork: (ImageBitmap) -> Unit = { artwork = it }
    Box(
        modifier =
            modifier
                .fillMaxWidth()
                .clip(SonoraShapes.Container)
                .drawBehind {
                    drawRect(
                        Brush.linearGradient(
                            colors = listOf(tint, farCorner),
                            start = Offset.Zero,
                            end = Offset(size.width * GRADIENT_REACH, size.height * GRADIENT_REACH),
                        ),
                    )
                }.songClickable(onClick = onClick, onLongClick = onLongClick),
    ) {
        content(onArtwork)
    }
}

/** A full width row inside the card that leads somewhere: the latest release, or a song's album. */
@Composable
private fun TopResultStrip(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable RowScope.() -> Unit,
) {
    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .clip(SonoraShapes.Container)
                .background(MaterialTheme.colorScheme.scrim.copy(alpha = if (LocalIsDarkTheme.current) 0.22f else 0.06f))
                .clickable(role = Role.Button, onClick = onClick)
                .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        content = content,
    )
}

/**
 * The buttons row: the Main button, which takes the spare width, then the icon buttons, all at the
 * card size. The vertical padding fills each button out to a 48dp touch target.
 */
@Composable
private fun TopResultActions(content: @Composable RowScope.() -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = CardPadding, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(SonoraButtonGap),
        verticalAlignment = Alignment.CenterVertically,
        content = content,
    )
}

/** A Quiet icon button at the card size. [accent] draws the icon in the accent, for a heart that is on. */
@Composable
private fun CardIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    accent: Boolean = false,
) {
    QuietIconButton(
        icon = icon,
        contentDescription = contentDescription,
        onClick = onClick,
        size = SonoraButtonSize.Card,
        content =
            if (accent) {
                { _ -> Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp)) }
            } else {
                null
            },
    )
}

/** This colour, darkened only as far as it needs to be for light text to stay readable on it. */
private fun Color.dimmedForLightText(): Color {
    val luminance = 0.299f * red + 0.587f * green + 0.114f * blue
    if (luminance <= MAX_TINT_LUMINANCE) return this
    val scale = MAX_TINT_LUMINANCE / luminance
    return Color(red = red * scale, green = green * scale, blue = blue * scale, alpha = 1f)
}

/**
 * YouTube sends some pictures at list size, which blurs at the size a card draws them. The size is
 * part of the url, so the larger one is the same address with the numbers changed.
 */
internal fun largerArtwork(url: String?): String? = url?.let { ListSizeArtwork.replace(it, "=w544-h544") }

private val ListSizeArtwork = Regex("=w(60|120)-h(60|120)(?!\\d)")

// YouTube usually sends a display string; the seconds cover the results that arrive without one.
private fun durationLabel(
    display: String?,
    seconds: Int?,
): String? =
    display?.takeIf { it.isNotBlank() && it.contains(':') }?.let(::normalizeDurationLabel)
        ?: seconds?.takeIf { it > 0 }?.let { formatSecondsLabel(it.toLong()) }
