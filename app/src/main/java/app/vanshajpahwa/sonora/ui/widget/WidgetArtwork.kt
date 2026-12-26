package app.vanshajpahwa.sonora.ui.widget

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapShader
import android.graphics.Canvas
import android.graphics.Color as AndroidColor
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.util.LruCache
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.sp
import coil3.SingletonImageLoader
import coil3.request.CachePolicy
import coil3.request.ImageRequest
import coil3.request.SuccessResult
import coil3.request.allowHardware
import coil3.toBitmap
import kotlin.math.roundToInt
import app.vanshajpahwa.sonora.R
import app.vanshajpahwa.sonora.ui.component.waveformHeights

/**
 * The colours and the small text size of the widgets. Glance renders outside the app's
 * composition and cannot read MaterialTheme, so they are literals, and this is the one place
 * that holds them.
 */
internal object WidgetLook {
    val Surface = Color(0xFF0F1216)
    val Text = Color.White
    val TextSecondary = Color(0xB3FFFFFF)
    val Divider = Color(0x1FFFFFFF)
    val PlayGlyph = Color(0xFF0F1216)
    val SmallText = 12.sp
}

private const val COVER_PX = 360
private const val THUMB_PX = 96
private const val PLACEHOLDER_PX = 216
private const val TINT_SAMPLE = 16
private const val TILE_CORNER = 0.14f
private const val THUMB_CORNER = 0.18f

private const val PROGRESS_PLAYED = 0xFFFFFFFF.toInt()
private const val PROGRESS_REST = 0x33FFFFFF
private const val PROGRESS_STEPS = 240

/**
 * One cover as the widgets draw it: the surface colour taken from it and the two shapes it is
 * shown in. The shapes are cut into the bitmap because a RemoteViews corner radius only exists
 * from Android 12.
 */
internal class WidgetArt(
    square: Bitmap,
    val tint: Color,
) {
    val circle: Bitmap by lazy { square.rounded(0.5f) }
    val tile: Bitmap by lazy { square.rounded(TILE_CORNER) }
}

/**
 * Covers the widgets have drawn, kept for the life of the process.
 *
 * A widget composition does not outlive its Glance session, and three widgets show the same cover.
 * Without this every fresh composition would open on the placeholder and load the cover again.
 */
internal object WidgetArtwork {
    private val covers = LruCache<String, WidgetArt>(4)
    private val thumbs = LruCache<String, Bitmap>(12)

    @Volatile
    private var placeholder: WidgetArt? = null

    fun cachedCover(url: String?): WidgetArt? = if (url.isNullOrBlank()) null else covers.get(url)

    fun cachedThumb(url: String?): Bitmap? = if (url.isNullOrBlank()) null else thumbs.get(url)

    suspend fun cover(
        context: Context,
        url: String?,
    ): WidgetArt? {
        if (url.isNullOrBlank()) return null
        covers.get(url)?.let { return it }
        // Shares its disk cache entry with the player's request for the same cover.
        val square = load(context, url, COVER_PX, url + "BIGGER")?.centerSquare() ?: return null
        val tint = runCatching { surfaceTintFrom(square) }.getOrDefault(WidgetLook.Surface)
        return WidgetArt(square, tint).also { covers.put(url, it) }
    }

    /** A small rounded cover for an up next row. */
    suspend fun thumb(
        context: Context,
        url: String?,
    ): Bitmap? {
        if (url.isNullOrBlank()) return null
        thumbs.get(url)?.let { return it }
        val thumb = load(context, url, THUMB_PX, null)?.centerSquare()?.rounded(THUMB_CORNER) ?: return null
        thumbs.put(url, thumb)
        return thumb
    }

    /** Shown when nothing has played or a cover did not load: a still image, never a spinner. */
    fun placeholder(context: Context): WidgetArt =
        placeholder ?: synchronized(this) {
            placeholder ?: WidgetArt(renderPlaceholder(context), WidgetLook.Surface).also { placeholder = it }
        }

    private fun renderPlaceholder(context: Context): Bitmap {
        val bitmap = Bitmap.createBitmap(PLACEHOLDER_PX, PLACEHOLDER_PX, Bitmap.Config.ARGB_8888)
        context.getDrawable(R.drawable.holder)?.apply {
            setBounds(0, 0, PLACEHOLDER_PX, PLACEHOLDER_PX)
            draw(Canvas(bitmap))
        }
        return bitmap
    }

    // Sized down on load: every bitmap in a widget is copied to the launcher's process, and the
    // system refuses an update whose bitmaps add up to more than about a screen and a half.
    private suspend fun load(
        context: Context,
        url: String,
        sizePx: Int,
        diskKey: String?,
    ): Bitmap? {
        val request =
            ImageRequest
                .Builder(context)
                .data(url)
                .size(sizePx)
                .diskCachePolicy(CachePolicy.ENABLED)
                .allowHardware(false)
                .apply { if (diskKey != null) diskCacheKey(diskKey) }
                .build()
        return (SingletonImageLoader.get(context).execute(request) as? SuccessResult)?.image?.toBitmap()
    }
}

/**
 * A stretched one pixel tall bitmap rather than a ProgressBar: a RemoteViews ProgressBar takes its
 * colours and thickness from the launcher's theme, and this has to be a thin white line everywhere.
 */
internal fun progressLineBitmap(fraction: Float): Bitmap {
    val played = (fraction.coerceIn(0f, 1f) * PROGRESS_STEPS).toInt()
    val pixels = IntArray(PROGRESS_STEPS) { if (it < played) PROGRESS_PLAYED else PROGRESS_REST }
    return Bitmap.createBitmap(pixels, PROGRESS_STEPS, 1, Bitmap.Config.ARGB_8888)
}

/** The player's waveform seek bar as a bitmap, with the played bars solid. */
internal fun waveformBitmap(
    playhead: Playhead,
    widthPx: Int,
    heightPx: Int,
    barPx: Float,
    bars: Int,
): Bitmap {
    val bitmap = Bitmap.createBitmap(widthPx, heightPx, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    val paint =
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            strokeWidth = barPx
            strokeCap = Paint.Cap.ROUND
        }
    // Seeded as in the player, so a song has the same bars in both places.
    val heights = waveformHeights(playhead.totalMs, bars)
    val played = (playhead.fraction * bars).roundToInt()
    val step = widthPx.toFloat() / heights.size
    val center = heightPx / 2f
    // The round caps reach past the ends of the line by half its width.
    val room = (heightPx - barPx).coerceAtLeast(0f)
    heights.forEachIndexed { index, share ->
        val x = step * index + step / 2f
        val half = room * share / 2f
        paint.color = if (index < played) PROGRESS_PLAYED else PROGRESS_REST
        canvas.drawLine(x, center - half, x, center + half, paint)
    }
    return bitmap
}

private fun Bitmap.centerSquare(): Bitmap {
    val side = minOf(width, height)
    if (width == height) return this
    return Bitmap.createBitmap(this, (width - side) / 2, (height - side) / 2, side, side)
}

/** [cornerFraction] is the corner radius as a share of the side, so 0.5 gives a circle. */
private fun Bitmap.rounded(cornerFraction: Float): Bitmap {
    val output = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    paint.shader = BitmapShader(this, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP)
    val radius = minOf(width, height) * cornerFraction
    Canvas(output).drawRoundRect(RectF(0f, 0f, width.toFloat(), height.toFloat()), radius, radius, paint)
    return output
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
