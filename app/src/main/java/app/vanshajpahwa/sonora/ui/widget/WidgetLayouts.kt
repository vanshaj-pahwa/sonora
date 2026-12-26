package app.vanshajpahwa.sonora.ui.widget

import android.graphics.Bitmap
import android.widget.RemoteViews
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.ColorFilter
import androidx.glance.GlanceModifier
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.LocalContext
import androidx.glance.LocalSize
import androidx.glance.action.clickable
import androidx.glance.appwidget.AndroidRemoteViews
import androidx.glance.appwidget.cornerRadius
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.ContentScale
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxHeight
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextAlign
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import app.vanshajpahwa.domain.mediaservice.handler.ControlState
import app.vanshajpahwa.sonora.R
import app.vanshajpahwa.sonora.ui.component.WAVEFORM_BARS
import app.vanshajpahwa.sonora.ui.theme.seed
import app.vanshajpahwa.sonora.viewModel.UIEvent

/** A queued song on the 4x4 widget. [index] is its place in the queue's track list. */
internal class UpNextItem(
    val index: Int,
    val videoId: String,
    val title: String,
    val artist: String,
    val thumb: Bitmap,
)

internal class WidgetContent(
    val title: String,
    val artist: String,
    val source: String?,
    val cover: Bitmap,
    val surface: Color,
    val glass: Boolean,
    val waves: Boolean,
    val control: ControlState,
    val upNext: List<UpNextItem>,
) {
    // Mixed towards the surface instead of given an alpha. RemoteViews tints an image with a
    // colour filter that keeps the image's own alpha, so a translucent white on these white
    // glyphs would draw as plain white and an idle control would look the same as an active one.
    val iconIdle: Color = lerp(surface, WidgetLook.Text, 0.6f)
    val iconDisabled: Color = lerp(surface, WidgetLook.Text, 0.3f)
}

// Shorter than this the bars are too squat to read as a waveform, and a line is drawn instead.
private val MinWaveHeight = 12.dp
private val MaxWaveHeight = 28.dp
private const val MAX_WAVE_PX = 1_200
private val MaxStackedCover = 200.dp
private const val HOUR_MS = 3_600_000L

// Closer together than this the bars run into one another, so a narrow waveform has fewer of them.
private val MinBarStep = 4.5.dp

/** 4x1: a capsule with a round cover, the titles over the progress, play and next. */
@Composable
internal fun StripLayout(
    content: WidgetContent,
    onEvent: (UIEvent) -> Unit,
) {
    val size = LocalSize.current
    // A launcher cell is often taller than the strip should be, so the capsule keeps its own
    // height and sits in the middle of the cell.
    val height = size.height.coerceIn(52.dp, 72.dp)
    val narrow = size.width < 300.dp
    val coverSize = if (narrow) (height - 16.dp).coerceAtMost(48.dp) else height - 16.dp
    val playSize = if (narrow) 40.dp else 44.dp
    val nextSize = if (narrow) 36.dp else 40.dp
    val gap = if (narrow) 8.dp else 12.dp
    val titlesWidth = size.width - 20.dp - coverSize - gap * 2 - playSize - 4.dp - nextSize
    val playhead by WidgetUpdater.playhead.collectAsState()
    val fontScale = LocalContext.current.resources.configuration.fontScale
    val waveHeight = (height - 12.dp - 36.dp * fontScale).coerceAtMost(18.dp)
    WidgetSurface(
        content = content,
        capsule = true,
        modifier = GlanceModifier.fillMaxWidth().height(height),
    ) {
        Row(
            modifier = GlanceModifier.fillMaxSize().padding(start = 8.dp, end = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            WidgetCover(content.cover, coverSize)
            Column(modifier = GlanceModifier.defaultWeight().padding(horizontal = gap)) {
                Titles(
                    content = content,
                    modifier = GlanceModifier.fillMaxWidth(),
                    titleSize = 14.sp,
                    artistSize = 12.sp,
                )
                // A strip without the height for it keeps to the titles.
                if (waveHeight >= MinWaveHeight) {
                    Progress(
                        playhead = playhead,
                        waves = content.waves,
                        width = titlesWidth,
                        height = waveHeight,
                        modifier = GlanceModifier.fillMaxWidth().padding(top = 2.dp),
                    )
                }
            }
            PlayButton(content.control.isPlaying, playSize, onEvent)
            Spacer(GlanceModifier.width(4.dp))
            NextButton(content, nextSize, onEvent)
        }
    }
}

/** 4x2: the cover on the left; mark, like, titles, the progress and three controls beside it. */
@Composable
internal fun CardLayout(
    content: WidgetContent,
    onEvent: (UIEvent) -> Unit,
) {
    val size = LocalSize.current
    // Two cells are short on a dense grid. Below this the mark gives up its row, and like moves
    // beside the titles, so the controls keep a usable size.
    val roomy = size.height >= 156.dp
    val playSize = if (roomy) 44.dp else 38.dp
    // The cover leaves the controls the width they need, or the outer two would be cut off.
    val coverSize =
        (size.height - 24.dp)
            .coerceAtMost(size.width * 0.42f)
            .coerceAtMost(size.width - 36.dp - playSize - 84.dp)
            .coerceAtLeast(72.dp)
    val bodyWidth = size.width - 36.dp - coverSize
    val controlGap = ((bodyWidth - playSize - 72.dp) / 2).coerceIn(0.dp, 14.dp)
    val playhead by WidgetUpdater.playhead.collectAsState()
    // What is left once the padding, the two lines of text and the controls have their height.
    val fontScale = LocalContext.current.resources.configuration.fontScale
    val taken = if (roomy) 24.dp + 32.dp + 8.dp + 44.dp else 24.dp + 4.dp + 38.dp
    val waveHeight = (size.height - taken - 40.dp * fontScale).coerceIn(3.dp, MaxWaveHeight)
    WidgetSurface(
        content = content,
        capsule = false,
        modifier = GlanceModifier.fillMaxSize(),
    ) {
        Row(
            modifier = GlanceModifier.fillMaxSize().padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            WidgetCover(content.cover, coverSize)
            Spacer(GlanceModifier.width(12.dp))
            Column(modifier = GlanceModifier.defaultWeight().fillMaxHeight()) {
                if (roomy) {
                    Row(
                        modifier = GlanceModifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        SonoraMark(22.dp)
                        Spacer(GlanceModifier.defaultWeight())
                        LikeButton(content, 32.dp, onEvent)
                    }
                    Titles(
                        content = content,
                        modifier = GlanceModifier.fillMaxWidth(),
                        titleSize = 15.sp,
                        artistSize = 12.sp,
                    )
                } else {
                    Row(
                        modifier = GlanceModifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Titles(
                            content = content,
                            modifier = GlanceModifier.defaultWeight(),
                            titleSize = 14.sp,
                            artistSize = 12.sp,
                        )
                        LikeButton(content, 32.dp, onEvent)
                    }
                }
                Spacer(GlanceModifier.defaultWeight())
                Progress(
                    playhead = playhead,
                    waves = content.waves,
                    width = bodyWidth,
                    height = waveHeight,
                    modifier = GlanceModifier.fillMaxWidth(),
                )
                Spacer(GlanceModifier.height(if (roomy) 8.dp else 4.dp))
                Row(
                    modifier = GlanceModifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    PreviousButton(content, 36.dp, onEvent)
                    Spacer(GlanceModifier.width(controlGap))
                    PlayButton(content.control.isPlaying, playSize, onEvent)
                    Spacer(GlanceModifier.width(controlGap))
                    NextButton(content, 36.dp, onEvent)
                }
            }
        }
    }
}

/**
 * 4x4: cover with the mark, titles and where playback came from; the progress between elapsed
 * and total time; five controls; then the next songs in the queue.
 */
@Composable
internal fun PanelLayout(
    content: WidgetContent,
    onEvent: (UIEvent) -> Unit,
    onPlayQueued: (UpNextItem) -> Unit,
) {
    val height = LocalSize.current.height
    val playhead by WidgetUpdater.playhead.collectAsState()
    // Everything above the queue needs about 225dp and each queued song about 46dp more. A song
    // is shown only when the widget is tall enough to fit it without squeezing the controls.
    val rows =
        when {
            height >= 356.dp -> 2
            height >= 306.dp -> 1
            else -> 0
        }.coerceAtMost(content.upNext.size)
    // Height beyond what the queue needs goes to the cover and the waveform.
    val spare = (height - 370.dp).coerceIn(0.dp, 60.dp)
    val coverSize = if (height >= 260.dp) 104.dp + spare / 4 else 72.dp
    val waveHeight = 26.dp + spare / 3
    val fontScale = LocalContext.current.resources.configuration.fontScale
    // With nothing up next, a tall widget puts a larger cover above the titles.
    val stackedCoverSize =
        (height - 144.dp - waveHeight - 76.dp * fontScale)
            .coerceAtMost(LocalSize.current.width - 32.dp)
            .coerceAtMost(MaxStackedCover)
    val stacked = rows == 0 && stackedCoverSize > coverSize
    // Room for the longest time of this song, the same on both sides of the waveform.
    val timeWidth = (if (playhead.totalMs >= HOUR_MS) 54.dp else 40.dp) * fontScale
    WidgetSurface(
        content = content,
        capsule = false,
        modifier = GlanceModifier.fillMaxSize(),
    ) {
        // The queue is a column of its own, which keeps both columns under the ten children a
        // RemoteViews container is given.
        Column(modifier = GlanceModifier.fillMaxSize().padding(16.dp)) {
            if (stacked) {
                Box(modifier = GlanceModifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    WidgetCover(content.cover, stackedCoverSize)
                }
                Spacer(GlanceModifier.defaultWeight())
            }
            Row(
                modifier = GlanceModifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (!stacked) {
                    WidgetCover(content.cover, coverSize)
                    Spacer(GlanceModifier.width(14.dp))
                }
                Column(modifier = GlanceModifier.defaultWeight()) {
                    SonoraMark(22.dp)
                    Spacer(GlanceModifier.height(6.dp))
                    Titles(
                        content = content,
                        modifier = GlanceModifier.fillMaxWidth(),
                        titleSize = 16.sp,
                        artistSize = 13.sp,
                        showSource = true,
                    )
                }
            }
            Spacer(GlanceModifier.defaultWeight())
            Row(
                modifier = GlanceModifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                // A nested RemoteViews takes the whole row unless it is given a width.
                ElapsedTime(playhead, GlanceModifier.width(timeWidth))
                Progress(
                    playhead = playhead,
                    waves = content.waves,
                    width = LocalSize.current.width - 44.dp - timeWidth * 2,
                    height = waveHeight,
                    modifier = GlanceModifier.defaultWeight().padding(horizontal = 6.dp),
                )
                TimeText(
                    text = if (playhead.totalMs > 0L) clockText(playhead.totalMs) else "--:--",
                    modifier = GlanceModifier.width(timeWidth),
                    align = TextAlign.End,
                )
            }
            Spacer(GlanceModifier.height(8.dp))
            Row(
                modifier = GlanceModifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                ShuffleButton(content, 36.dp, onEvent)
                Spacer(GlanceModifier.defaultWeight())
                PreviousButton(content, 40.dp, onEvent)
                Spacer(GlanceModifier.defaultWeight())
                PlayButton(content.control.isPlaying, 52.dp, onEvent)
                Spacer(GlanceModifier.defaultWeight())
                NextButton(content, 40.dp, onEvent)
                Spacer(GlanceModifier.defaultWeight())
                LikeButton(content, 36.dp, onEvent)
            }
            if (rows > 0) {
                Spacer(GlanceModifier.defaultWeight())
                Column(modifier = GlanceModifier.fillMaxWidth()) {
                    Spacer(GlanceModifier.fillMaxWidth().height(1.dp).background(ColorProvider(WidgetLook.Divider)))
                    Spacer(GlanceModifier.height(10.dp))
                    Text(
                        text = LocalContext.current.getString(R.string.widget_up_next),
                        style =
                            TextStyle(
                                color = ColorProvider(WidgetLook.TextSecondary),
                                fontSize = WidgetLook.SmallText,
                                fontWeight = FontWeight.Bold,
                            ),
                        maxLines = 1,
                    )
                    Spacer(GlanceModifier.height(6.dp))
                    UpNextRow(content.upNext[0], onPlayQueued)
                    if (rows > 1) {
                        Spacer(GlanceModifier.height(6.dp))
                        UpNextRow(content.upNext[1], onPlayQueued)
                    }
                }
            }
        }
    }
}

/**
 * The widget's body: a shape tinted from the cover, and the light rim of the liquid glass style.
 *
 * Drawn as images rather than a background colour with a corner radius, because RemoteViews only
 * rounds corners from Android 12 and has no stroke at all. Glance cannot blur what is behind a
 * widget, so the glass style is the translucent body and the rim.
 */
@Composable
private fun WidgetSurface(
    content: WidgetContent,
    capsule: Boolean,
    modifier: GlanceModifier,
    body: @Composable () -> Unit,
) {
    val fill =
        when {
            capsule && content.glass -> R.drawable.widget_capsule_glass
            capsule -> R.drawable.widget_capsule
            content.glass -> R.drawable.widget_surface_glass
            else -> R.drawable.widget_surface
        }
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Image(
            provider = ImageProvider(fill),
            contentDescription = null,
            contentScale = ContentScale.FillBounds,
            colorFilter = ColorFilter.tint(ColorProvider(content.surface)),
            modifier = GlanceModifier.fillMaxSize(),
        )
        if (content.glass) {
            Image(
                provider = ImageProvider(if (capsule) R.drawable.widget_capsule_edge else R.drawable.widget_edge),
                contentDescription = null,
                contentScale = ContentScale.FillBounds,
                modifier = GlanceModifier.fillMaxSize(),
            )
        }
        body()
    }
}

@Composable
private fun WidgetCover(
    cover: Bitmap,
    size: Dp,
) {
    Image(
        provider = ImageProvider(cover),
        contentDescription = null,
        contentScale = ContentScale.Fit,
        modifier = GlanceModifier.size(size),
    )
}

@Composable
private fun Titles(
    content: WidgetContent,
    modifier: GlanceModifier,
    titleSize: TextUnit,
    artistSize: TextUnit,
    showSource: Boolean = false,
) {
    Column(modifier = modifier) {
        Line(content.title, titleSize, WidgetLook.Text, bold = true)
        Line(content.artist, artistSize, WidgetLook.TextSecondary)
        if (showSource && content.source != null) {
            Line(content.source, 12.sp, WidgetLook.TextSecondary)
        }
    }
}

@Composable
private fun Line(
    text: String,
    size: TextUnit,
    color: Color,
    bold: Boolean = false,
) {
    Text(
        text = text,
        style =
            TextStyle(
                color = ColorProvider(color),
                fontSize = size,
                fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal,
            ),
        maxLines = 1,
        modifier = GlanceModifier.fillMaxWidth(),
    )
}

@Composable
private fun TimeText(
    text: String,
    modifier: GlanceModifier,
    align: TextAlign = TextAlign.Start,
) {
    Text(
        text = text,
        style =
            TextStyle(
                color = ColorProvider(WidgetLook.TextSecondary),
                fontSize = WidgetLook.SmallText,
                textAlign = align,
            ),
        maxLines = 1,
        modifier = modifier,
    )
}

/**
 * Elapsed time. While playing it is a Chronometer, which counts in the launcher without a widget
 * update per second. Paused it is plain text: a stopped Chronometer works its text out again
 * whenever the launcher rebuilds the view, and would show the time since then as played.
 */
@Composable
private fun ElapsedTime(
    playhead: Playhead,
    modifier: GlanceModifier,
) {
    if (playhead.isPlaying) {
        val views = RemoteViews(LocalContext.current.packageName, R.layout.widget_elapsed)
        views.setChronometer(R.id.widget_elapsed, playhead.readAt - playhead.positionMs, null, true)
        AndroidRemoteViews(remoteViews = views, modifier = modifier)
    } else {
        TimeText(clockText(playhead.positionMs), modifier)
    }
}

/** Minutes and seconds the way a Chronometer writes them, so both ends of the line match. */
private fun clockText(ms: Long): String {
    val seconds = (ms / 1000L).coerceAtLeast(0L)
    val hours = seconds / 3600L
    val minutes = seconds % 3600L / 60L
    return if (hours > 0L) {
        "%d:%02d:%02d".format(hours, minutes, seconds % 60L)
    } else {
        "%02d:%02d".format(minutes, seconds % 60L)
    }
}

@Composable
private fun UpNextRow(
    item: UpNextItem,
    onPlayQueued: (UpNextItem) -> Unit,
) {
    Row(
        modifier = GlanceModifier.fillMaxWidth().cornerRadius(8.dp).clickable { onPlayQueued(item) },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Image(
            provider = ImageProvider(item.thumb),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = GlanceModifier.size(40.dp),
        )
        Spacer(GlanceModifier.width(10.dp))
        Column(modifier = GlanceModifier.defaultWeight()) {
            Line(item.title, 13.sp, WidgetLook.Text)
            Line(item.artist, 12.sp, WidgetLook.TextSecondary)
        }
    }
}

/** The five bars of the launcher icon, in the Sky Blue that reads as ours on a dark surface. */
@Composable
private fun SonoraMark(size: Dp) {
    Image(
        provider = ImageProvider(R.drawable.widget_mark),
        contentDescription = "Sonora",
        contentScale = ContentScale.Fit,
        modifier = GlanceModifier.size(size),
    )
}

/** How far the song is, as the player's waveform or as a thin line, by the seek bar setting. */
@Composable
private fun Progress(
    playhead: Playhead,
    waves: Boolean,
    width: Dp,
    height: Dp,
    modifier: GlanceModifier,
) {
    val asWaves = waves && height >= MinWaveHeight
    val density = LocalContext.current.resources.displayMetrics.density
    val image =
        remember(playhead, asWaves, width, height, density) {
            if (asWaves) {
                waveformBitmap(
                    playhead = playhead,
                    widthPx = (width.value * density).toInt().coerceIn(1, MAX_WAVE_PX),
                    heightPx = (height.value * density).toInt().coerceAtLeast(1),
                    barPx = 2.5f * density,
                    bars = (width / MinBarStep).toInt().coerceIn(1, WAVEFORM_BARS),
                )
            } else {
                progressLineBitmap(playhead.fraction)
            }
        }
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Image(
            provider = ImageProvider(image),
            contentDescription = null,
            contentScale = ContentScale.FillBounds,
            modifier =
                if (asWaves) {
                    GlanceModifier.fillMaxWidth().height(height)
                } else {
                    GlanceModifier.fillMaxWidth().height(3.dp).cornerRadius(2.dp)
                },
        )
    }
}

/** A plain icon with no disc behind it. The touch target is the box, the glyph is 60% of it. */
@Composable
private fun WidgetIconButton(
    icon: Int,
    description: String,
    tint: Color,
    size: Dp,
    onClick: () -> Unit,
) {
    Box(
        modifier = GlanceModifier.size(size).cornerRadius(size / 2).clickable { onClick() },
        contentAlignment = Alignment.Center,
    ) {
        Image(
            provider = ImageProvider(icon),
            contentDescription = description,
            colorFilter = ColorFilter.tint(ColorProvider(tint)),
            modifier = GlanceModifier.size(size * 0.6f),
        )
    }
}

/** The one filled control: a Sky Blue disc with a dark glyph, so it is found without looking. */
@Composable
private fun PlayButton(
    isPlaying: Boolean,
    size: Dp,
    onEvent: (UIEvent) -> Unit,
) {
    Box(
        modifier = GlanceModifier.size(size).cornerRadius(size / 2).clickable { onEvent(UIEvent.PlayPause) },
        contentAlignment = Alignment.Center,
    ) {
        Image(
            provider = ImageProvider(R.drawable.widget_play_circle),
            contentDescription = null,
            contentScale = ContentScale.FillBounds,
            colorFilter = ColorFilter.tint(ColorProvider(seed)),
            modifier = GlanceModifier.fillMaxSize(),
        )
        Image(
            provider =
                ImageProvider(
                    if (isPlaying) R.drawable.ic_ph_pause_fill else R.drawable.ic_ph_play_fill,
                ),
            contentDescription =
                LocalContext.current.getString(if (isPlaying) R.string.widget_pause else R.string.widget_play),
            colorFilter = ColorFilter.tint(ColorProvider(WidgetLook.PlayGlyph)),
            modifier = GlanceModifier.size(size * 0.5f),
        )
    }
}

@Composable
private fun PreviousButton(
    content: WidgetContent,
    size: Dp,
    onEvent: (UIEvent) -> Unit,
) {
    val available = content.control.isPreviousAvailable
    WidgetIconButton(
        icon = R.drawable.ic_ph_skip_back,
        description = LocalContext.current.getString(R.string.widget_previous),
        tint = if (available) WidgetLook.Text else content.iconDisabled,
        size = size,
    ) {
        if (available) onEvent(UIEvent.Previous)
    }
}

@Composable
private fun NextButton(
    content: WidgetContent,
    size: Dp,
    onEvent: (UIEvent) -> Unit,
) {
    val available = content.control.isNextAvailable
    WidgetIconButton(
        icon = R.drawable.ic_ph_skip_forward,
        description = LocalContext.current.getString(R.string.widget_next),
        tint = if (available) WidgetLook.Text else content.iconDisabled,
        size = size,
    ) {
        if (available) onEvent(UIEvent.Next)
    }
}

@Composable
private fun ShuffleButton(
    content: WidgetContent,
    size: Dp,
    onEvent: (UIEvent) -> Unit,
) {
    WidgetIconButton(
        icon = R.drawable.ic_ph_shuffle,
        description =
            LocalContext.current.getString(
                if (content.control.isShuffle) R.string.widget_shuffle_on else R.string.widget_shuffle_off,
            ),
        tint = if (content.control.isShuffle) seed else content.iconIdle,
        size = size,
    ) {
        onEvent(UIEvent.Shuffle)
    }
}

@Composable
private fun LikeButton(
    content: WidgetContent,
    size: Dp,
    onEvent: (UIEvent) -> Unit,
) {
    val liked = content.control.isLiked
    WidgetIconButton(
        icon = if (liked) R.drawable.ic_ph_heart_fill else R.drawable.ic_ph_heart,
        description = LocalContext.current.getString(if (liked) R.string.widget_liked else R.string.widget_like),
        tint = if (liked) seed else WidgetLook.Text,
        size = size,
    ) {
        onEvent(UIEvent.ToggleLike)
    }
}
