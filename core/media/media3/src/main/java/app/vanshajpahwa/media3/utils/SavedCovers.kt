package app.vanshajpahwa.media3.utils

import android.content.Context
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.security.MessageDigest

/**
 * Covers of downloaded songs, kept next to the songs. The image cache is in a folder Android may
 * empty at any time, which would leave a downloaded song without its cover.
 */
object SavedCovers {
    private const val FOLDER = "covers"
    private val SIZE = Regex("=[wsh]\\d+[^/]*$")
    private val VIDEO_COVER = Regex("ytimg\\.com/(?:vi|vi_webp)/([^/]+)/")
    private val client by lazy { OkHttpClient() }

    /** The same picture is asked for in many sizes, so the size is not part of its name. */
    internal fun nameOf(url: String): String {
        val picture = VIDEO_COVER.find(url)?.groupValues?.get(1) ?: url.substringBefore('?').replace(SIZE, "")
        return MessageDigest
            .getInstance("SHA-1")
            .digest(picture.toByteArray())
            .joinToString("") { "%02x".format(it) }
    }

    private fun file(
        context: Context,
        url: String,
    ) = File(File(context.filesDir, FOLDER), nameOf(url))

    fun find(
        context: Context,
        url: String,
    ): File? = file(context, url).takeIf { it.length() > 0 }

    /** Returns whether the cover is on the phone afterwards. */
    internal fun save(
        context: Context,
        url: String,
    ): Boolean {
        if (!url.startsWith("http")) return true
        if (find(context, url) != null) return true
        val large = url.replace(SIZE, "=w544-h544-l90-rj")
        return listOf(large, url).distinct().any { address ->
            runCatching {
                client.newCall(Request.Builder().url(address).build()).execute().use { response ->
                    if (!response.isSuccessful) return@use false
                    val target = file(context, url)
                    target.parentFile?.mkdirs()
                    val part = File(target.path + ".part")
                    part.outputStream().use { response.body.byteStream().copyTo(it) }
                    part.renameTo(target)
                }
            }.getOrDefault(false)
        }
    }

    /** Deletes every saved cover that none of [stillUsed] shows. */
    internal fun keepOnly(
        context: Context,
        stillUsed: List<String>,
    ) {
        val names = stillUsed.map(::nameOf).toSet()
        File(context.filesDir, FOLDER).listFiles()?.filter { it.name !in names }?.forEach { it.delete() }
    }
}
