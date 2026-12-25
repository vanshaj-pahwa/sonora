package app.vanshajpahwa.media3.carapp

import android.content.ContentResolver
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.graphics.RectF
import android.graphics.drawable.AdaptiveIconDrawable
import android.net.Uri
import android.text.SpannableString
import android.text.Spanned
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.car.app.CarContext
import androidx.car.app.constraints.ConstraintManager
import androidx.car.app.model.CarColor
import androidx.car.app.model.CarIcon
import androidx.car.app.model.CarIconSpan
import androidx.car.app.model.Row
import androidx.core.content.ContextCompat
import androidx.core.graphics.drawable.IconCompat
import androidx.core.net.toUri
import androidx.media3.common.MediaItem
import androidx.media3.common.util.UnstableApi
import androidx.media3.session.MediaBrowser
import com.google.common.util.concurrent.ListenableFuture
import app.vanshajpahwa.logger.Logger
import app.vanshajpahwa.media3.R
import app.vanshajpahwa.common.MERGING_DATA_TYPE
import app.vanshajpahwa.domain.mediaservice.handler.MediaPlayerHandler
import app.vanshajpahwa.media3.service.callback.CarMediaIds
import app.vanshajpahwa.media3.utils.CoilBitmapLoader
import app.vanshajpahwa.media3.utils.fittedSquare
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.guava.await
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private const val DEFAULT_LIST_LIMIT = 100
private const val ZERO_WIDTH_SPACE = "\u200B"
private const val VIDEO_ID_LENGTH = 11

/** An adaptive icon is 108 units wide, of which a launcher shows the middle 72. */
private const val ICON_BLEED = 0.25f
private const val ARTWORK_CORNER_RADIUS_FRACTION = 0.1f

/** Enough for a cover in a row and on a tile at twice the base density, and small enough to send in bulk. */
internal const val ROW_ARTWORK_PX = 160
internal const val TILE_ARTWORK_PX = 320

/**
 * The whole picture as a square with rounded corners, no larger than [maxSize]. Hosts offer no
 * rounded-corner image API, so the corners are baked in.
 */
private fun Bitmap.asCover(maxSize: Int): Bitmap {
    val square = fittedSquare(maxSize)
    val size = square.width
    val output = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(output)
    val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
    val radius = size * ARTWORK_CORNER_RADIUS_FRACTION
    val target = RectF(0f, 0f, size.toFloat(), size.toFloat())
    canvas.drawRoundRect(target, radius, radius, paint)
    paint.xfermode = PorterDuffXfermode(PorterDuff.Mode.SRC_IN)
    canvas.drawBitmap(square, null, target, paint)
    return output
}

/**
 * The cover of a song as the car draws it, or null when there is none to be had. A picture that
 * cannot be loaded is replaced by the still every video has.
 */
@UnstableApi
internal suspend fun CoilBitmapLoader.loadCarCover(
    uri: Uri?,
    videoId: String?,
    maxSize: Int,
): CarIcon? {
    val still = videoId?.takeIf { it.length == VIDEO_ID_LENGTH }?.let { "https://i.ytimg.com/vi/$it/mqdefault.jpg".toUri() }
    listOfNotNull(uri, still).forEach { source ->
        try {
            val bitmap = loadBitmap(source).await()
            val cover = withContext(Dispatchers.Default) { bitmap.asCover(maxSize) }
            return CarIcon.Builder(IconCompat.createWithBitmap(cover)).build()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Logger.e("CarCover", "a cover failed to load: ${e.message}")
        }
    }
    return null
}

/** Holds a cover's place until it arrives, so the text beside it does not move. */
internal fun CarContext.coverPlaceholder(): CarIcon =
    CarIcon
        .Builder(IconCompat.createWithResource(this, R.drawable.ic_car_album))
        .setTint(CarColor.DEFAULT)
        .build()

/** The video id of the song in the player, without the mark a merged video carries. */
internal fun MediaPlayerHandler.playingVideoId(): String? =
    player.currentMediaItem?.mediaId?.removePrefix(MERGING_DATA_TYPE.VIDEO)

/** The app's icon cut like a cover, drawn from its layers so it fills the square. */
private fun CarContext.appCover(): CarIcon {
    val size = ROW_ARTWORK_PX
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
    return CarIcon.Builder(IconCompat.createWithBitmap(bitmap.asCover(size))).build()
}

/** Host row budget for list templates, with a sane fallback. */
internal fun CarContext.listContentLimit(): Int =
    runCatching {
        getCarService(ConstraintManager::class.java)
            .getContentLimit(ConstraintManager.CONTENT_LIMIT_TYPE_LIST)
    }.getOrDefault(DEFAULT_LIST_LIMIT)

/**
 * Secondary-text line with a static equalizer glyph in front of [suffix],
 * marking the currently playing row. Static by design: animating it requires
 * re-sending the whole template every frame (~420KB of binder traffic per
 * tick), which floods the host and starves its input handling.
 */
internal fun CarContext.nowPlayingText(suffix: String): CharSequence =
    SpannableString(if (suffix.isBlank()) " " else "  $suffix").apply {
        setSpan(
            CarIconSpan.create(
                CarIcon
                    .Builder(IconCompat.createWithResource(this@nowPlayingText, R.drawable.ic_car_now_playing))
                    .build(),
                CarIconSpan.ALIGN_CENTER,
            ),
            0,
            1,
            Spanned.SPAN_INCLUSIVE_EXCLUSIVE,
        )
    }

/**
 * Shared browse/search row: artwork as the start image, equalizer marker on
 * the playing row, chevron for browsable nodes.
 */
internal fun CarContext.mediaRow(
    item: MediaItem,
    artwork: CarIcon?,
    isPlaying: Boolean,
    onClick: () -> Unit,
): Row {
    val metadata = item.mediaMetadata
    val title = metadata.title?.toString()?.takeIf { it.isNotBlank() } ?: item.mediaId
    return Row
        .Builder()
        .setTitle(title)
        .apply {
            val subtitle = metadata.subtitle?.toString().orEmpty()
            if (isPlaying) {
                addText(nowPlayingText(subtitle))
            } else if (subtitle.isNotBlank()) {
                addText(subtitle)
            }
            // A row's own glyph is tinted by the host so it reads on a light theme as well.
            if (artwork != null) {
                setImage(artwork, Row.IMAGE_TYPE_LARGE)
            } else {
                resourceArtwork(item, tinted = true)?.let { setImage(it) }
            }
            setBrowsable(metadata.isBrowsable == true)
        }.setOnClickListener { onClick() }
        .build()
}

/**
 * The icon for an item whose artwork is one of the app's own drawables, or null when it is a
 * picture to be loaded. A drawable is handed to the host as a resource, so it stays a vector.
 */
internal fun CarContext.resourceArtwork(
    item: MediaItem,
    tinted: Boolean,
): CarIcon? {
    val uri = item.mediaMetadata.artworkUri ?: return null
    if (uri.scheme != ContentResolver.SCHEME_ANDROID_RESOURCE) return null
    val segments = uri.pathSegments
    if (segments.size < 2) return null
    val id = resources.getIdentifier(segments[1], segments[0], uri.authority)
    if (id == 0) return null
    return CarIcon
        .Builder(IconCompat.createWithResource(this, id))
        .apply { if (tinted) setTint(CarColor.DEFAULT) }
        .build()
}

/**
 * Fire-and-forget play through the session's browser. Runs on the future's
 * executor, not a screen scope: navigating right after pops the screen and
 * would cancel a coroutine before the command is sent.
 */
/**
 * The credit row: who made the app, over the version that is installed.
 *
 * The Car App library has no footer slot on any template, so this is an ordinary row appended last
 * and given no click listener, which is the closest the surface allows. It costs one row out of
 * [listContentLimit], so callers reserve space for it rather than letting it push content off.
 *
 * The version is read from the package rather than hardcoded, so this cannot drift from the
 * installed build the way a copied string would.
 *
 * A host that finds the same row in the list it is replacing keeps that row where it was and lays
 * the others out around it, which opens a tab scrolled past its first rows. [variant] sets the
 * tabs' rows apart with characters that are not drawn.
 */
internal fun CarContext.creditRow(variant: Int): Row {
    val version =
        runCatching { packageManager.getPackageInfo(packageName, 0).versionName }
            .getOrNull()
            .orEmpty()
    return Row
        .Builder()
        .setTitle(getString(R.string.car_credit) + ZERO_WIDTH_SPACE.repeat(variant))
        .addText(getString(R.string.car_version, version))
        .setImage(appCover(), Row.IMAGE_TYPE_LARGE)
        .build()
}

/** Says why a tab has no songs and how to add one. It cannot be tapped. */
internal fun CarContext.emptyRow(
    @DrawableRes icon: Int,
    @StringRes title: Int,
    @StringRes hint: Int,
): Row =
    Row
        .Builder()
        .setTitle(getString(title))
        .addText(getString(hint))
        .setImage(
            CarIcon
                .Builder(IconCompat.createWithResource(this, icon))
                .setTint(CarColor.DEFAULT)
                .build(),
        ).build()

@UnstableApi
internal fun playViaBrowser(
    carContext: CarContext,
    browserFuture: ListenableFuture<MediaBrowser>,
    item: MediaItem,
    tag: String,
) {
    browserFuture.addListener({
        runCatching {
            val browser = browserFuture.get()
            browser.setMediaItem(item)
            browser.prepare()
            browser.play()
        }.onFailure {
            Logger.e(tag, "playItem(${item.mediaId}) failed: ${it.message}")
        }
    }, ContextCompat.getMainExecutor(carContext))
}

/** Loads row artwork into [artwork], invalidating via [onLoaded] per image. */
@UnstableApi
internal fun loadArtworkInto(
    scope: CoroutineScope,
    bitmapLoader: CoilBitmapLoader,
    items: List<MediaItem>,
    limit: Int,
    artwork: MutableMap<String, CarIcon>,
    maxSize: Int = ROW_ARTWORK_PX,
    onLoaded: () -> Unit,
) {
    items.take(limit).forEach { item ->
        val uri = item.mediaMetadata.artworkUri ?: return@forEach
        if (uri.scheme == ContentResolver.SCHEME_ANDROID_RESOURCE) return@forEach
        if (artwork.containsKey(item.mediaId)) return@forEach
        scope.launch {
            val videoId = CarMediaIds.videoOf(item.mediaId).takeIf { item.mediaMetadata.isPlayable == true }
            artwork[item.mediaId] = bitmapLoader.loadCarCover(uri, videoId, maxSize) ?: return@launch
            onLoaded()
        }
    }
}
