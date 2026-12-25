package app.vanshajpahwa.media3.utils

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF
import android.net.Uri
import kotlin.math.abs
import kotlin.math.roundToInt

private const val CAR_FRAGMENT = "car"
private const val WIDE = 16f / 9f
private const val STANDARD = 4f / 3f
private const val RATIO_TOLERANCE = 0.02f
private const val BLUR_SIDE = 48
private const val BLUR_RADIUS = 4
private const val BLUR_PASSES = 3

/** The same picture, marked to be loaded as a square. The mark never reaches the server. */
internal fun Uri.asCarArtwork(): Uri = buildUpon().fragment(CAR_FRAGMENT).build()

internal fun Uri.isCarArtwork(): Boolean = fragment == CAR_FRAGMENT

/**
 * The whole picture in the middle of a square no larger than [maxSize], over a blurred copy of
 * itself that fills what the picture leaves open. A square picture is only scaled down.
 */
internal fun Bitmap.fittedSquare(maxSize: Int): Bitmap {
    val source = pictureArea()
    val size = minOf(maxOf(source.width(), source.height()), maxSize)
    if (width == height && width == size) return this
    val output = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(output)
    val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
    val full = RectF(0f, 0f, size.toFloat(), size.toFloat())
    if (source.width() != source.height()) {
        canvas.drawBitmap(blurredCentre(source), null, full, paint)
    }
    val scale = size.toFloat() / maxOf(source.width(), source.height())
    val drawnWidth = source.width() * scale
    val drawnHeight = source.height() * scale
    val left = (size - drawnWidth) / 2
    val top = (size - drawnHeight) / 2
    canvas.drawBitmap(this, source, RectF(left, top, left + drawnWidth, top + drawnHeight), paint)
    return output
}

/** YouTube's 4:3 stills are wide pictures with black bars above and below; the bars are left out. */
private fun Bitmap.pictureArea(): Rect {
    if (abs(width.toFloat() / height - STANDARD) > RATIO_TOLERANCE) return Rect(0, 0, width, height)
    val inner = (width / WIDE).roundToInt()
    val top = (height - inner) / 2
    val samples = (1..9).map { width * it / 10 }
    val hasBars = samples.all { isBlack(it, top / 2) && isBlack(it, height - 1 - top / 2) }
    return if (hasBars) Rect(0, top, width, top + inner) else Rect(0, 0, width, height)
}

private fun Bitmap.isBlack(
    x: Int,
    y: Int,
): Boolean {
    val color = getPixel(x, y)
    return maxOf(color shr 16 and 0xFF, color shr 8 and 0xFF, color and 0xFF) < 16
}

private fun Bitmap.blurredCentre(source: Rect): Bitmap {
    val side = minOf(source.width(), source.height())
    val left = source.left + (source.width() - side) / 2
    val top = source.top + (source.height() - side) / 2
    val small = Bitmap.createBitmap(BLUR_SIDE, BLUR_SIDE, Bitmap.Config.ARGB_8888)
    Canvas(small).drawBitmap(
        this,
        Rect(left, top, left + side, top + side),
        Rect(0, 0, BLUR_SIDE, BLUR_SIDE),
        Paint(Paint.FILTER_BITMAP_FLAG),
    )
    var pixels = IntArray(BLUR_SIDE * BLUR_SIDE)
    small.getPixels(pixels, 0, BLUR_SIDE, 0, 0, BLUR_SIDE, BLUR_SIDE)
    // One pass blurs along the rows and turns the picture on its side, so two of them blur both ways.
    repeat(BLUR_PASSES * 2) { pixels = blurRowsAndTranspose(pixels) }
    small.setPixels(pixels, 0, BLUR_SIDE, 0, 0, BLUR_SIDE, BLUR_SIDE)
    return small
}

private fun blurRowsAndTranspose(pixels: IntArray): IntArray {
    val result = IntArray(pixels.size)
    val count = BLUR_RADIUS * 2 + 1
    for (y in 0 until BLUR_SIDE) {
        for (x in 0 until BLUR_SIDE) {
            var red = 0
            var green = 0
            var blue = 0
            for (offset in -BLUR_RADIUS..BLUR_RADIUS) {
                val color = pixels[y * BLUR_SIDE + (x + offset).coerceIn(0, BLUR_SIDE - 1)]
                red += color shr 16 and 0xFF
                green += color shr 8 and 0xFF
                blue += color and 0xFF
            }
            result[x * BLUR_SIDE + y] =
                (0xFF shl 24) or (red / count shl 16) or (green / count shl 8) or (blue / count)
        }
    }
    return result
}
