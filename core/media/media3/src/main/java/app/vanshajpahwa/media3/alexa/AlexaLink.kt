package app.vanshajpahwa.media3.alexa

import android.net.Network
import app.vanshajpahwa.domain.mediaservice.alexa.AlexaLinkState
import app.vanshajpahwa.domain.mediaservice.alexa.EchoPlaying
import app.vanshajpahwa.domain.utils.toSongEntity
import app.vanshajpahwa.logger.Logger
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.cancelChildren
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.longOrNull
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonObject
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import okio.Buffer
import java.net.UnknownHostException
import kotlin.time.Duration
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds

/**
 * The connection to the Worker. The Worker asks for a song and then for pieces of it, and the phone
 * answers. It comes back by itself after a lost connection or a change of network.
 */
internal class AlexaLink(
    private val http: OkHttpClient,
    private val network: StateFlow<Network?>,
    private val music: EchoMusic,
    private val find: suspend (kind: String, query: String) -> EchoStart,
    private val shelf: SongShelf,
    private val onPlayback: (EchoPlaying?) -> Unit,
    private val onBotCheck: () -> Unit,
) {
    private enum class End { Lost, Moved, WrongAddress, WrongKey, OtherPhone }

    /** Stays connected until it is cancelled, or until another phone takes over. */
    suspend fun keep(
        target: AlexaTarget,
        report: (AlexaLinkState) -> Unit,
    ) {
        var wait = FIRST_WAIT
        while (true) {
            if (network.value == null) {
                report(AlexaLinkState.NoInternet)
                network.first { it != null }
                wait = FIRST_WAIT
            }
            report(AlexaLinkState.Connecting)
            val used = network.value
            val end =
                connect(target, used) {
                    wait = FIRST_WAIT
                    report(AlexaLinkState.Connected)
                }
            Logger.d(TAG, "connection ended: $end")
            when (end) {
                End.Moved -> continue
                End.Lost -> Unit
                End.WrongAddress -> report(AlexaLinkState.WrongAddress)
                End.WrongKey -> report(AlexaLinkState.WrongKey)
                End.OtherPhone -> {
                    report(AlexaLinkState.OtherPhone)
                    return
                }
            }
            // A new network is a good reason to try at once.
            withTimeoutOrNull(if (end == End.WrongKey) REFUSED_WAIT else wait) { network.first { it != used } }
            wait = (wait * 2).coerceAtMost(MAX_WAIT)
        }
    }

    private suspend fun connect(
        target: AlexaTarget,
        used: Network?,
        onConnected: () -> Unit,
    ): End =
        coroutineScope {
            val ended = CompletableDeferred<End>()
            val pongs = Channel<Unit>(Channel.CONFLATED)
            val scope = this
            val listener =
                object : WebSocketListener() {
                    override fun onOpen(
                        webSocket: WebSocket,
                        response: Response,
                    ) {
                        onConnected()
                        scope.launch { ping(webSocket, pongs, ended) }
                    }

                    override fun onMessage(
                        webSocket: WebSocket,
                        text: String,
                    ) {
                        if (text == "pong") {
                            pongs.trySend(Unit)
                        } else {
                            scope.launch(Dispatchers.IO) { answer(webSocket, text) }
                        }
                    }

                    override fun onClosing(
                        webSocket: WebSocket,
                        code: Int,
                        reason: String,
                    ) {
                        webSocket.close(NORMAL, null)
                        ended.complete(if (code == REPLACED) End.OtherPhone else End.Lost)
                    }

                    override fun onFailure(
                        webSocket: WebSocket,
                        t: Throwable,
                        response: Response?,
                    ) {
                        Logger.w(TAG, "connection failed: ${response?.code ?: t.javaClass.simpleName}")
                        ended.complete(
                            when {
                                response?.code == 401 || response?.code == 503 -> End.WrongKey
                                response != null && response.code in 300..499 -> End.WrongAddress
                                t is UnknownHostException -> End.WrongAddress
                                else -> End.Lost
                            },
                        )
                    }
                }
            val request = Request.Builder().url(target.url).header("Authorization", "Bearer ${target.key}").build()
            val socket = http.newWebSocket(request, listener)
            try {
                launch {
                    network.first { it != used }
                    ended.complete(End.Moved)
                }
                ended.await()
            } finally {
                if (!socket.close(NORMAL, null) || ended.isCompleted) socket.cancel()
                coroutineContext.cancelChildren()
            }
        }

    /** The only way to notice a connection that died without a word. */
    private suspend fun ping(
        socket: WebSocket,
        pongs: Channel<Unit>,
        ended: CompletableDeferred<End>,
    ) {
        while (true) {
            delay(PING_EVERY)
            socket.send("ping")
            if (withTimeoutOrNull(PONG_WITHIN) { pongs.receive() } == null) ended.complete(End.Lost)
        }
    }

    private suspend fun answer(
        socket: WebSocket,
        text: String,
    ) {
        val message = runCatching { Json.parseToJsonElement(text).jsonObject }.getOrNull() ?: return
        val type = message.text("type")
        if (type == "playback") return showPlayback(message)
        val id = message.long("id") ?: return
        val queue = message.text("queue").orEmpty()
        val index = message["index"]?.jsonPrimitive?.intOrNull ?: 0
        try {
            when (type) {
                "find" -> {
                    val place = withTimeout(FIND_WITHIN) { music.start(find(message.text("kind").orEmpty(), message.text("query").orEmpty())) }
                    socket.send(found(id, place))
                }
                "move" -> {
                    val place = withTimeout(MOVE_WITHIN) { music.move(queue, index, forward = message.text("to") != "previous") }
                    socket.send(found(id, place))
                }
                "mode" -> {
                    message["shuffle"]?.jsonPrimitive?.booleanOrNull?.let { music.setShuffle(queue, index, it) }
                    message["loop"]?.jsonPrimitive?.booleanOrNull?.let { music.setLoop(queue, it) }
                    socket.send(done(id))
                }
                "open" -> {
                    val reader = withTimeout(OPEN_WITHIN) { shelf.prepare(message.text("song").orEmpty()).await() }
                    socket.send(opened(id, reader.size))
                }
                "read" -> {
                    val length = message["length"]?.jsonPrimitive?.intOrNull ?: 0
                    require(length in 1..MAX_READ) { "bad length" }
                    val bytes = shelf.prepare(message.text("song").orEmpty()).await().read(message.long("start") ?: 0, length)
                    socket.send(Buffer().writeInt(id.toInt()).write(bytes).readByteString())
                }
            }
        } catch (e: Exception) {
            val reason = (e as? SongFailure)?.reason ?: FailureReason.Failed
            // The connection itself went away: there is nobody left to tell.
            if (e is CancellationException && e !is kotlinx.coroutines.TimeoutCancellationException) throw e
            Logger.w(TAG, "request failed: ${reason.word} ${e.message}")
            if (reason == FailureReason.BotCheck) onBotCheck()
            socket.send(failed(id, reason))
        }
    }

    private suspend fun showPlayback(message: JsonObject) {
        val song = message["song"] as? JsonObject
        val state = message.text("state")
        if (song == null || (state != "playing" && state != "paused")) return onPlayback(null)
        val queue = message.text("queue")
        val index = message["index"]?.jsonPrimitive?.intOrNull?.takeIf { it >= 0 }
        onPlayback(
            EchoPlaying(
                title = song.text("title").orEmpty(),
                artist = song.text("artist").orEmpty(),
                cover = song.text("cover"),
                lengthMs = song.long("length")?.takeIf { it > 0 },
                positionMs = message.long("position") ?: 0,
                isPlaying = state == "playing",
                heardAt = System.currentTimeMillis() - (message.long("age") ?: 0),
                queue = queue.takeIf { index != null },
                index = index ?: 0,
            ),
        )
        if (state == "playing" && queue != null && index != null) music.onPlaying(queue, index)
    }

    private fun JsonObject.text(name: String): String? = this[name]?.jsonPrimitive?.contentOrNull

    private fun JsonObject.long(name: String): Long? = this[name]?.jsonPrimitive?.longOrNull

    private fun found(
        id: Long,
        place: EchoPlace,
    ): String =
        buildJsonObject {
            put("type", "found")
            put("id", id)
            put("queue", place.queue)
            put("index", place.index)
            place.from?.let { put("from", spoken(it)) }
            put("position", place.positionMs)
            putJsonObject("song") {
                put("id", place.song.videoId)
                put("title", spoken(place.song.title))
                put(
                    "artist",
                    place.song.artists
                        .orEmpty()
                        .joinToString(", ") { it.name },
                )
                place.song
                    .toSongEntity()
                    .thumbnails
                    ?.takeIf { it.startsWith("https://") }
                    ?.let { put("cover", it) }
                place.song.durationSeconds?.takeIf { it > 0 }?.let { put("length", it * 1000L) }
            }
        }.toString()

    /** A name without what follows it in a video title, and without emoji, which Alexa reads out. */
    private fun spoken(name: String): String =
        name
            .substringBefore(" | ")
            .replace(SYMBOLS, "")
            .trim()
            .ifEmpty { name }

    private fun done(id: Long): String =
        buildJsonObject {
            put("type", "done")
            put("id", id)
        }.toString()

    private fun opened(
        id: Long,
        size: Long,
    ): String =
        buildJsonObject {
            put("type", "opened")
            put("id", id)
            put("size", size)
            put("mime", "audio/mp4")
        }.toString()

    private fun failed(
        id: Long,
        reason: FailureReason,
    ): String =
        buildJsonObject {
            put("type", "failed")
            put("id", id)
            put("reason", reason.word)
        }.toString()

    private companion object {
        const val NORMAL = 1000
        const val REPLACED = 4001
        const val MAX_READ = 262_144
        val FIRST_WAIT: Duration = 1.seconds
        val MAX_WAIT: Duration = 60.seconds
        val REFUSED_WAIT: Duration = 5.minutes
        val PING_EVERY: Duration = 30.seconds
        val PONG_WITHIN: Duration = 15.seconds
        val FIND_WITHIN: Duration = 3.7.seconds
        val SYMBOLS = Regex("""[\p{So}\p{Cs}\p{Cn}\x{FE0F}\x{200D}]+""")
        val MOVE_WITHIN: Duration = 6.5.seconds
        val OPEN_WITHIN: Duration = 11.5.seconds
    }
}
