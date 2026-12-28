package app.vanshajpahwa.media3.utils

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.AdaptiveIconDrawable
import android.net.Uri
import androidx.media3.common.MediaMetadata
import androidx.media3.common.util.BitmapLoader
import androidx.media3.common.util.UnstableApi
import com.google.common.util.concurrent.Futures
import com.google.common.util.concurrent.ListenableFuture
import com.google.common.util.concurrent.MoreExecutors

/** An adaptive icon is 108 units wide, of which a launcher shows the middle 72. */
private const val ICON_BLEED = 0.25f
private const val FALLBACK_PX = 512

/**
 * Covers for the media notification and the system media controls. One that does not load is taken
 * from the covers saved with downloads. Without any, the app's icon is shown, because the system
 * leaves the space empty.
 */
@UnstableApi
class SessionBitmapLoader(
    private val context: Context,
    private val covers: BitmapLoader,
) : BitmapLoader {
    private val fallback by lazy { context.appIconSquare(FALLBACK_PX) }

    override fun supportsMimeType(mimeType: String): Boolean = covers.supportsMimeType(mimeType)

    override fun decodeBitmap(data: ByteArray): ListenableFuture<Bitmap> = covers.decodeBitmap(data).orFallback()

    override fun loadBitmap(uri: Uri): ListenableFuture<Bitmap> =
        Futures
            .catchingAsync(
                covers.loadBitmap(uri),
                Exception::class.java,
                { failure ->
                    val saved = SavedCovers.find(context, uri.toString()) ?: throw failure
                    covers.loadBitmap(Uri.fromFile(saved))
                },
                MoreExecutors.directExecutor(),
            ).orFallback()

    override fun loadBitmapFromMetadata(metadata: MediaMetadata): ListenableFuture<Bitmap> =
        super.loadBitmapFromMetadata(metadata) ?: Futures.immediateFuture(fallback)

    private fun ListenableFuture<Bitmap>.orFallback(): ListenableFuture<Bitmap> =
        Futures.catching(this, Exception::class.java, { fallback }, MoreExecutors.directExecutor())
}

/** The app's icon drawn from its layers, so it fills the whole square. */
internal fun Context.appIconSquare(size: Int): Bitmap {
    val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    val icon = applicationInfo.loadIcon(packageManager)
    if (icon is AdaptiveIconDrawable) {
        val bleed = (size * ICON_BLEED).toInt()
        listOfNotNull(icon.background, icon.foreground).forEach {
            it.setBounds(-bleed, -bleed, size + bleed, size + bleed)
            it.draw(canvas)
        }
    } else {
        icon.setBounds(0, 0, size, size)
        icon.draw(canvas)
    }
    return bitmap
}
