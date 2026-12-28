package app.vanshajpahwa.media3.alexa

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.ApplicationInfo
import android.os.PowerManager
import android.provider.Settings
import androidx.core.content.edit
import androidx.core.net.toUri
import app.vanshajpahwa.domain.data.model.browse.album.Track
import app.vanshajpahwa.domain.mediaservice.alexa.AlexaLinkState
import app.vanshajpahwa.domain.mediaservice.alexa.AlexaMode
import app.vanshajpahwa.domain.mediaservice.alexa.EchoChoice
import app.vanshajpahwa.domain.mediaservice.alexa.EchoNext
import app.vanshajpahwa.domain.mediaservice.alexa.EchoOrder
import app.vanshajpahwa.domain.mediaservice.alexa.EchoPlaying
import app.vanshajpahwa.domain.mediaservice.alexa.EchoQueue
import app.vanshajpahwa.domain.mediaservice.alexa.EchoTurn
import app.vanshajpahwa.logger.Logger
import app.vanshajpahwa.media3.BuildConfig
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.serialization.json.Json
import java.io.File

/**
 * The settings of Alexa mode. They live in a file of their own, so the key never ends up in a
 * backup of the app.
 */
internal class AlexaModeImpl(
    private val context: Context,
) : AlexaMode,
    EchoMusic.Saved {
    private val saved = context.getSharedPreferences("alexa_mode", Context.MODE_PRIVATE)
    private val isDebuggable = context.applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE != 0

    // A phone that was set up before the word existed keeps the mode.
    override val isShown = MutableStateFlow(saved.contains(SHOWN) || saved.contains(KEY))

    init {
        if (isShown.value) letItStart()
    }

    override fun show(word: String): Boolean {
        if (isShown.value || !AlexaWord.isRight(word, BuildConfig.ALEXA_WORD_HASH)) return false
        saved.edit { putBoolean(SHOWN, true) }
        letItStart()
        isShown.value = true
        return true
    }

    private fun letItStart() =
        context.packageManager.setComponentEnabledSetting(
            ComponentName(context, AlexaStartReceiver::class.java),
            PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
            PackageManager.DONT_KILL_APP,
        )

    override val isOn = MutableStateFlow(saved.getBoolean(ON, false))
    override val address = MutableStateFlow(saved.getString(ADDRESS, null).orEmpty())
    override val hasKey = MutableStateFlow(saved.contains(KEY))
    override val playing = MutableStateFlow<EchoPlaying?>(null)
    private val queue = MutableStateFlow<EchoQueue?>(null)
    override val upNext =
        combine(playing, queue) { song, queue ->
            if (song == null || queue == null || song.queue != queue.name) emptyList() else queue.coming(song.index)
        }
    override val order = queue.map { EchoOrder(it?.isShuffled == true, it?.isLooping == true) }.distinctUntilChanged()
    private val _edits = MutableSharedFlow<EchoEdit>(extraBufferCapacity = 16)
    val edits: SharedFlow<EchoEdit> = _edits

    private fun edit(change: EchoQueue.(index: Int) -> EchoQueue) {
        val song = playing.value ?: return
        _edits.tryEmit(EchoEdit(song.queue ?: return, song.index, change))
    }

    // The list on the screen can be a moment old.
    private fun EchoQueue.has(next: EchoNext) = songs.getOrNull(next.place)?.videoId == next.song.videoId

    override fun playNext(next: EchoNext) = edit { if (has(next)) playNext(it, next.place) else this }

    override fun move(
        song: EchoNext,
        to: EchoNext,
    ) = edit { if (has(song) && has(to)) move(it, song.place, to.place) else this }

    override fun remove(next: EchoNext) = edit { if (has(next)) without(it, next.place) else this }

    override fun putBack(next: EchoNext) = edit { with(it, next.place, next.song) }

    override fun clear() {
        edit { cleared(it) }
    }

    override fun setShuffle(on: Boolean) = edit { shuffledBehindGiven(it, on) }

    override fun setLoop(on: Boolean) = edit { copy(isLooping = on) }

    override fun add(songs: List<Track>): EchoTurn {
        val turn = turn()
        if (turn == EchoTurn.WhenAsked) {
            waiting.update { it?.copy(songs = it.songs + songs) ?: EchoChoice(songs, from = songs.first().title, cover = songs.first().thumbnails?.lastOrNull()?.url) }
        } else {
            val added = songs
            edit { add(it, added) }
        }
        return turn
    }

    private fun turn(): EchoTurn {
        val song = playing.value
        val queue = queue.value
        return when {
            song == null || queue == null || song.queue != queue.name -> EchoTurn.WhenAsked
            queue.given > song.index -> EchoTurn.AfterNextSong
            else -> EchoTurn.AfterThisSong
        }
    }

    override val waiting = MutableStateFlow<EchoChoice?>(null)
    private val _choices = MutableSharedFlow<EchoFollow>(extraBufferCapacity = 8)
    val choices: SharedFlow<EchoFollow> = _choices

    override fun play(choice: EchoChoice): EchoTurn {
        val turn = turn()
        val song = playing.value
        if (turn == EchoTurn.WhenAsked || song == null) {
            waiting.value = choice
        } else {
            _choices.tryEmit(EchoFollow(song.queue.orEmpty(), song.index, choice))
        }
        return turn
    }

    override fun forgetWaiting() {
        waiting.value = null
    }

    override val state = MutableStateFlow(if (isOn.value) AlexaLinkState.Connecting else AlexaLinkState.Off)

    private val _target = MutableStateFlow(readTarget())

    /** Null until both the address and the key are there. */
    val target: StateFlow<AlexaTarget?> = _target

    override fun turn(on: Boolean) {
        saved.edit { putBoolean(ON, on) }
        isOn.value = on
        if (on) {
            startIfOn()
        } else {
            AlexaModeService.isRunning = false
            context.stopService(Intent(context, AlexaModeService::class.java))
            state.value = AlexaLinkState.Off
            playing.value = null
        }
    }

    /** Android refuses the start from the background without unrestricted battery use. */
    fun startIfOn() {
        if (!isOn.value || AlexaModeService.isRunning) return
        try {
            context.startForegroundService(Intent(context, AlexaModeService::class.java))
        } catch (e: IllegalStateException) {
            Logger.w(TAG, "could not start: ${e.message}")
        }
    }

    override fun isAddress(text: String): Boolean = AlexaTarget.address(text, isDebuggable) != null

    override fun setAddress(text: String) {
        val host = AlexaTarget.address(text, isDebuggable) ?: return
        saved.edit { putString(ADDRESS, host) }
        address.value = host
        _target.value = readTarget()
    }

    override fun isKey(text: String): Boolean = AlexaTarget.key(text) != null

    override fun setKey(text: String) {
        val key = AlexaTarget.key(text) ?: return
        saved.edit { putString(KEY, key) }
        hasKey.value = true
        _target.value = readTarget()
    }

    // Saved, so the Echo can go on after Android has stopped the app.
    private val queueFile get() = File(context.noBackupFilesDir, "echo_queue.json")

    override fun read(): EchoQueue? =
        runCatching { json.decodeFromString(EchoQueue.serializer(), queueFile.readText()) }
            .getOrNull()
            ?.also { queue.compareAndSet(null, it) }

    override fun write(queue: EchoQueue) {
        this.queue.value = queue
        runCatching { queueFile.writeText(json.encodeToString(EchoQueue.serializer(), queue)) }
            .onFailure { Logger.w(TAG, "queue not saved: ${it.message}") }
    }

    private fun readTarget(): AlexaTarget? {
        val host = saved.getString(ADDRESS, null) ?: return null
        return AlexaTarget(host, saved.getString(KEY, null) ?: return null)
    }

    override fun isBatteryUnrestricted(): Boolean =
        context.getSystemService(PowerManager::class.java).isIgnoringBatteryOptimizations(context.packageName)

    // The page of the app, where Battery is one tap away. The direct question needs a permission
    // that every phone would list.
    override fun askForUnrestrictedBattery() {
        val ask =
            Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, "package:${context.packageName}".toUri())
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        runCatching { context.startActivity(ask) }.onFailure { Logger.w(TAG, "no battery question: ${it.message}") }
    }

    private companion object {
        val json = Json { ignoreUnknownKeys = true }
        const val SHOWN = "shown"
        const val ON = "on"
        const val ADDRESS = "address"
        const val KEY = "key"
    }
}
