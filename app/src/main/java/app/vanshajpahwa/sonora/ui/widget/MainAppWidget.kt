package app.vanshajpahwa.sonora.ui.widget

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color as AndroidColor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.ColorFilter
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.LocalSize
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.ContentScale
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextAlign
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import coil3.ImageLoader
import coil3.request.CachePolicy
import coil3.request.ImageRequest
import coil3.request.SuccessResult
import coil3.request.allowHardware
import coil3.request.crossfade
import coil3.request.error
import coil3.request.placeholder
import coil3.toBitmap
import app.vanshajpahwa.common.Config
import app.vanshajpahwa.domain.data.model.streams.TimeLine
import app.vanshajpahwa.domain.manager.DataStoreManager
import app.vanshajpahwa.domain.mediaservice.handler.ControlState
import app.vanshajpahwa.domain.mediaservice.handler.RepeatState
import app.vanshajpahwa.sonora.MainActivity
import app.vanshajpahwa.sonora.R
import app.vanshajpahwa.sonora.ui.theme.seed
import app.vanshajpahwa.sonora.viewModel.SharedViewModel
import app.vanshajpahwa.sonora.viewModel.UIEvent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.first
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import org.koin.core.qualifier.named

class MainAppWidget :
    GlanceAppWidget(),
    KoinComponent {
    /**
     * Three layouts, picked by height.
     *
     * The widget is placed as a 4x1 strip and resizes up to 4x4. One layout cannot serve a strip
     * about 60dp tall and a square four cells high, so the short strip carries three controls, the
     * taller strip the full set, and anything tall enough for the cover puts it on top.
     */
    override val sizeMode = SizeMode.Responsive(setOf(COMPACT_SIZE, WIDE_SIZE, TALL_SIZE))

    val sharedViewModel by inject<SharedViewModel>()
    private val dataStoreManager by inject<DataStoreManager>()
    val serviceScope by inject<CoroutineScope>(named(Config.SERVICE_SCOPE))

    @SuppressLint("RestrictedApi")
    override suspend fun provideGlance(
        context: Context,
        id: GlanceId,
    ) {
        // No manual collect-and-update loop here, deliberately.
        //
        // There used to be two collectors on controllerState and nowPlayingScreenData, each calling
        // update() on every emission. update() re-invokes provideGlance, which launched two more
        // collectors, which called update again: a self feeding rebuild loop. A track change emits
        // on both flows at once, so a single skip kicked off several overlapping rebuilds, and every
        // rebuild throws the RemoteViews away and constructs them again. That is what made the
        // widget disappear on skip and reappear a few seconds later once the storm settled.
        //
        // provideContent below already collects both flows with collectAsState, which is how Glance
        // is meant to observe state: it recomposes in place instead of recreating the widget.

        // A widget cannot collect DataStore during composition, so the toggle is read once here and
        // applies from the next refresh. Both values are complete surfaces on their own, so the
        // widget never renders broken while it waits for that refresh.
        val glassEnabled =
            runCatching { dataStoreManager.enableLiquidGlass.first() == DataStoreManager.TRUE }
                .getOrDefault(false)

        provideContent {
            GlanceTheme {
                val controllerState by sharedViewModel.controllerState.collectAsState()
                val screenDataState by sharedViewModel.nowPlayingScreenData.collectAsState()

                val thumbUrl by remember {
                    derivedStateOf {
                        screenDataState.thumbnailURL
                    }
                }

                val title by remember {
                    derivedStateOf {
                        screenDataState.nowPlayingTitle
                    }
                }

                val artist by remember {
                    derivedStateOf {
                        screenDataState.artistName
                    }
                }

                var cover by remember(thumbUrl) { mutableStateOf<Bitmap?>(null) }
                // Not keyed on the url: the previous tint stays until the next cover has loaded,
                // so a skip does not flash the default surface in between.
                var coverTint by remember { mutableStateOf<Color?>(null) }

                LaunchedEffect(thumbUrl) {
                    val request =
                        ImageRequest
                            .Builder(context)
                            .data(thumbUrl)
                            .diskCachePolicy(CachePolicy.ENABLED)
                            .diskCacheKey(thumbUrl + "BIGGER")
                            .crossfade(true)
                            .placeholder(R.drawable.holder)
                            .error(R.drawable.holder)
                            .allowHardware(false)
                            .build()
                    val loaded = (ImageLoader(context).execute(request) as? SuccessResult)?.image?.toBitmap()
                    cover = loaded
                    coverTint = loaded?.let { runCatching { surfaceTintFrom(it) }.getOrNull() }
                }

                // The timeline moves ten times a second and collecting it would push a new
                // RemoteViews at that rate, which is the flicker described above. It is read once
                // per track change and per play or pause instead, plus whenever the system starts
                // a fresh composition, so the line can lag behind the player in between.
                val trackKey = "$title\n$artist"
                val seenTrack = remember { arrayOfNulls<String>(1) }
                val progress =
                    remember(trackKey, controllerState.isPlaying) {
                        // Straight after a skip the timeline still holds the previous track.
                        val skipped = seenTrack[0] != null && seenTrack[0] != trackKey
                        seenTrack[0] = trackKey
                        if (skipped) 0f else sharedViewModel.timeline.value.playedFraction()
                    }
                val progressLine = remember(progress) { progressLineBitmap(progress) }

                val content =
                    WidgetContent(
                        title = title.ifBlank { "Sonora" },
                        artist = artist,
                        cover = cover,
                        progressLine = progressLine,
                        control = controllerState,
                    )
                val onEvent: (UIEvent) -> Unit = { sharedViewModel.onUIEvent(it) }

                // Tinted from the cover, with the brightness capped in surfaceTintFrom so white
                // text reads on any artwork. Without a cover it is the app's own dark surface.
                val surface = (coverTint ?: BASE_SURFACE).copy(alpha = if (glassEnabled) 0.8f else 1f)
                val widgetHeight = LocalSize.current.height

                Box(
                    GlanceModifier
                        .fillMaxSize()
                        .background(ColorProvider(surface))
                        .cornerRadius(20.dp)
                        .clickable(actionStartActivity<MainActivity>()),
                    contentAlignment = Alignment.Center,
                ) {
                    if (widgetHeight >= TALL_SIZE.height) {
                        TallLayout(content, onEvent)
                    } else {
                        StripLayout(content, compact = widgetHeight < WIDE_SIZE.height, onEvent = onEvent)
                    }
                }
            }
        }
    }

    private companion object {
        // Height decides the layout. TALL_SIZE keeps the narrow width so a tall widget on a
        // launcher with narrow cells still qualifies for it.
        private val COMPACT_SIZE = DpSize(250.dp, 60.dp)
        private val WIDE_SIZE = DpSize(300.dp, 110.dp)
        private val TALL_SIZE = DpSize(250.dp, 300.dp)
    }
}

private class WidgetContent(
    val title: String,
    val artist: String,
    val cover: Bitmap?,
    val progressLine: Bitmap,
    val control: ControlState,
)

// Glance renders outside the app's composition and cannot read MaterialTheme, so these are literals.
private val BASE_SURFACE = Color(0xFF0F1216)
private val TEXT_SECONDARY = Color(0xB3FFFFFF)
private val ICON_IDLE = Color(0x99FFFFFF)
private val ICON_DISABLED = Color(0x4DFFFFFF)
private val PLAY_GLYPH = Color(0xFF0F1216)

private const val PROGRESS_PLAYED = 0xFFFFFFFF.toInt()
private const val PROGRESS_REST = 0x33FFFFFF
private const val PROGRESS_STEPS = 240
private const val TINT_SAMPLE = 16

/** One row: cover, titles, mark and controls, with the progress line along the bottom edge. */
@Composable
private fun StripLayout(
    content: WidgetContent,
    compact: Boolean,
    onEvent: (UIEvent) -> Unit,
) {
    Column(modifier = GlanceModifier.fillMaxSize()) {
        Row(
            modifier = GlanceModifier.defaultWeight().fillMaxWidth().padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            WidgetCover(
                cover = content.cover,
                modifier = GlanceModifier.size(if (compact) 46.dp else 64.dp),
                radius = 10.dp,
                scale = ContentScale.FillBounds,
            )
            WidgetTitles(
                content = content,
                modifier = GlanceModifier.defaultWeight().padding(horizontal = 10.dp),
                large = false,
            )
            SonoraMark(if (compact) 22.dp else 28.dp)
            Spacer(GlanceModifier.size(6.dp))
            // A row of their own, which keeps both rows under the ten children a RemoteViews
            // container is given.
            Row(verticalAlignment = Alignment.CenterVertically) {
                // Shuffle and repeat exist only on the taller strip. On the 4x1 strip they are the
                // difference between three comfortable targets and five cramped ones.
                if (!compact) {
                    ShuffleButton(content.control, 30.dp, onEvent)
                    Spacer(GlanceModifier.size(4.dp))
                }
                PreviousButton(content.control, 34.dp, onEvent)
                Spacer(GlanceModifier.size(4.dp))
                PlayButton(content.control.isPlaying, if (compact) 40.dp else 46.dp, onEvent)
                Spacer(GlanceModifier.size(4.dp))
                NextButton(content.control, 34.dp, onEvent)
                if (!compact) {
                    Spacer(GlanceModifier.size(4.dp))
                    RepeatButton(content.control, 30.dp, onEvent)
                }
            }
        }
        ProgressLine(
            line = content.progressLine,
            modifier = GlanceModifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, bottom = 5.dp),
        )
    }
}

/** Cover on top taking whatever height is left, then titles, the progress line and every control. */
@Composable
private fun TallLayout(
    content: WidgetContent,
    onEvent: (UIEvent) -> Unit,
) {
    Column(modifier = GlanceModifier.fillMaxSize().padding(16.dp)) {
        WidgetCover(
            cover = content.cover,
            modifier = GlanceModifier.defaultWeight().fillMaxWidth(),
            radius = 16.dp,
            // The space left for the cover is rarely square, and a cropped cover that fills it
            // reads better than a letterboxed one.
            scale = ContentScale.Crop,
        )
        Spacer(GlanceModifier.height(12.dp))
        Row(
            modifier = GlanceModifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            WidgetTitles(
                content = content,
                modifier = GlanceModifier.defaultWeight(),
                large = true,
            )
            Spacer(GlanceModifier.size(8.dp))
            SonoraMark(26.dp)
            Spacer(GlanceModifier.size(4.dp))
            LikeButton(content.control, 36.dp, onEvent)
        }
        Spacer(GlanceModifier.height(10.dp))
        ProgressLine(line = content.progressLine, modifier = GlanceModifier.fillMaxWidth())
        Spacer(GlanceModifier.height(10.dp))
        Row(
            modifier = GlanceModifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ShuffleButton(content.control, 40.dp, onEvent)
            Spacer(GlanceModifier.defaultWeight())
            PreviousButton(content.control, 44.dp, onEvent)
            Spacer(GlanceModifier.defaultWeight())
            PlayButton(content.control.isPlaying, 56.dp, onEvent)
            Spacer(GlanceModifier.defaultWeight())
            NextButton(content.control, 44.dp, onEvent)
            Spacer(GlanceModifier.defaultWeight())
            RepeatButton(content.control, 40.dp, onEvent)
        }
    }
}

@Composable
private fun WidgetCover(
    cover: Bitmap?,
    modifier: GlanceModifier,
    radius: Dp,
    scale: ContentScale,
) {
    Image(
        // Nothing loaded yet, or nothing has played: a still placeholder, never a spinner that
        // runs forever.
        provider = if (cover != null) ImageProvider(cover) else ImageProvider(R.drawable.holder),
        contentDescription = "",
        contentScale = scale,
        modifier = modifier.cornerRadius(radius),
    )
}

@Composable
private fun WidgetTitles(
    content: WidgetContent,
    modifier: GlanceModifier,
    large: Boolean,
) {
    Column(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = content.title,
            style =
                TextStyle(
                    color = ColorProvider(Color.White),
                    fontSize = if (large) 16.sp else 14.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Start,
                ),
            maxLines = 1,
            modifier = GlanceModifier.fillMaxWidth(),
        )
        Text(
            text = content.artist,
            style =
                TextStyle(
                    color = ColorProvider(TEXT_SECONDARY),
                    fontSize = if (large) 13.sp else 12.sp,
                    fontWeight = FontWeight.Normal,
                    textAlign = TextAlign.Start,
                ),
            maxLines = 1,
            modifier = GlanceModifier.fillMaxWidth(),
        )
    }
}

/**
 * The Sonora mark, using ic_launcher_foreground so it is literally the same artwork the launcher
 * shows rather than a second copy that could drift. It is the Sky Blue version, which is what
 * reads as ours on the dark surface.
 */
@Composable
private fun SonoraMark(size: Dp) {
    Image(
        provider = ImageProvider(R.drawable.ic_launcher_foreground),
        contentDescription = "Sonora",
        contentScale = ContentScale.Fit,
        modifier = GlanceModifier.size(size),
    )
}

/**
 * A stretched one pixel tall bitmap rather than a ProgressBar: a RemoteViews ProgressBar takes its
 * colours and thickness from the launcher's theme, and this has to be a thin white line everywhere.
 */
@Composable
private fun ProgressLine(
    line: Bitmap,
    modifier: GlanceModifier,
) {
    Box(modifier = modifier) {
        Image(
            provider = ImageProvider(line),
            contentDescription = null,
            contentScale = ContentScale.FillBounds,
            modifier = GlanceModifier.fillMaxWidth().height(3.dp).cornerRadius(2.dp),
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
            contentDescription = if (isPlaying) "Pause" else "Play",
            colorFilter = ColorFilter.tint(ColorProvider(PLAY_GLYPH)),
            modifier = GlanceModifier.size(size * 0.5f),
        )
    }
}

@Composable
private fun PreviousButton(
    control: ControlState,
    size: Dp,
    onEvent: (UIEvent) -> Unit,
) {
    WidgetIconButton(
        icon = R.drawable.ic_ph_skip_back,
        description = "Previous",
        tint = if (control.isPreviousAvailable) Color.White else ICON_DISABLED,
        size = size,
    ) {
        if (control.isPreviousAvailable) onEvent(UIEvent.Previous)
    }
}

@Composable
private fun NextButton(
    control: ControlState,
    size: Dp,
    onEvent: (UIEvent) -> Unit,
) {
    WidgetIconButton(
        icon = R.drawable.ic_ph_skip_forward,
        description = "Next",
        tint = if (control.isNextAvailable) Color.White else ICON_DISABLED,
        size = size,
    ) {
        if (control.isNextAvailable) onEvent(UIEvent.Next)
    }
}

@Composable
private fun ShuffleButton(
    control: ControlState,
    size: Dp,
    onEvent: (UIEvent) -> Unit,
) {
    WidgetIconButton(
        icon = R.drawable.ic_ph_shuffle,
        description = "Shuffle",
        tint = if (control.isShuffle) seed else ICON_IDLE,
        size = size,
    ) {
        onEvent(UIEvent.Shuffle)
    }
}

@Composable
private fun RepeatButton(
    control: ControlState,
    size: Dp,
    onEvent: (UIEvent) -> Unit,
) {
    WidgetIconButton(
        icon =
            if (control.repeatState is RepeatState.One) {
                R.drawable.ic_ph_repeat_once
            } else {
                R.drawable.ic_ph_repeat
            },
        description = "Repeat",
        tint = if (control.repeatState is RepeatState.None) ICON_IDLE else seed,
        size = size,
    ) {
        onEvent(UIEvent.Repeat)
    }
}

@Composable
private fun LikeButton(
    control: ControlState,
    size: Dp,
    onEvent: (UIEvent) -> Unit,
) {
    WidgetIconButton(
        icon = if (control.isLiked) R.drawable.ic_ph_heart_fill else R.drawable.ic_ph_heart,
        description = "Like",
        tint = if (control.isLiked) seed else Color.White,
        size = size,
    ) {
        onEvent(UIEvent.ToggleLike)
    }
}

private fun TimeLine.playedFraction(): Float =
    if (total > 0L && current >= 0L) (current.toFloat() / total).coerceIn(0f, 1f) else 0f

private fun progressLineBitmap(fraction: Float): Bitmap {
    val played = (fraction.coerceIn(0f, 1f) * PROGRESS_STEPS).toInt()
    val pixels = IntArray(PROGRESS_STEPS) { if (it < played) PROGRESS_PLAYED else PROGRESS_REST }
    return Bitmap.createBitmap(pixels, PROGRESS_STEPS, 1, Bitmap.Config.ARGB_8888)
}

/**
 * The cover's average colour, darkened until white text reads on it.
 *
 * Capping the HSV value keeps the artwork's hue and drops its brightness. Capping the saturation
 * stops a vivid cover from turning the whole widget into one loud block of colour.
 */
private fun surfaceTintFrom(cover: Bitmap): Color {
    val sample = Bitmap.createScaledBitmap(cover, TINT_SAMPLE, TINT_SAMPLE, true)
    val pixels = IntArray(TINT_SAMPLE * TINT_SAMPLE)
    sample.getPixels(pixels, 0, TINT_SAMPLE, 0, 0, TINT_SAMPLE, TINT_SAMPLE)
    var red = 0
    var green = 0
    var blue = 0
    for (pixel in pixels) {
        red += AndroidColor.red(pixel)
        green += AndroidColor.green(pixel)
        blue += AndroidColor.blue(pixel)
    }
    val hsv = FloatArray(3)
    AndroidColor.RGBToHSV(red / pixels.size, green / pixels.size, blue / pixels.size, hsv)
    hsv[1] = hsv[1].coerceAtMost(0.6f)
    hsv[2] = hsv[2].coerceIn(0.12f, 0.24f)
    return Color(AndroidColor.HSVToColor(hsv))
}
