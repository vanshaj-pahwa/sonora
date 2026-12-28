package app.vanshajpahwa.media3.alexa

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.content.pm.ServiceInfo
import android.net.ConnectivityManager
import android.net.Network
import android.os.Build
import android.os.IBinder
import android.os.PowerManager
import androidx.annotation.StringRes
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import androidx.media3.common.util.UnstableApi
import app.vanshajpahwa.domain.mediaservice.alexa.AlexaLinkState
import app.vanshajpahwa.domain.mediaservice.alexa.EchoPlaying
import app.vanshajpahwa.media3.R
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

/** Holds the connection for as long as Alexa mode is on, also while the screen is locked. */
@UnstableApi
class AlexaModeService :
    Service(),
    KoinComponent {
    private val mode: AlexaModeImpl by inject()
    private val finder: SongFinder by inject()
    private val http: OkHttpClient by inject(ALEXA_HTTP)

    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private val network = MutableStateFlow<Network?>(null)
    private val notifications by lazy { getSystemService(NotificationManager::class.java) }
    private val connectivity by lazy { getSystemService(ConnectivityManager::class.java) }

    // A sleeping phone neither notices a dead connection nor hears a request on it.
    private val awake by lazy {
        getSystemService(PowerManager::class.java)
            .newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "Sonora:AlexaMode")
            .apply { setReferenceCounted(false) }
    }

    private val networkCallback =
        object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) {
                this@AlexaModeService.network.value = network
            }

            override fun onLost(network: Network) {
                this@AlexaModeService.network.compareAndSet(network, null)
            }
        }

    // The state the notification was last shown for.
    private var shownFor: Any? = null

    override fun onCreate() {
        super.onCreate()
        isRunning = true
        notifications.createNotificationChannel(
            NotificationChannel(CHANNEL, getString(R.string.alexa_mode), NotificationManager.IMPORTANCE_LOW)
                .apply { setShowBadge(false) },
        )
        showInForeground()
        network.value = connectivity.activeNetwork
        connectivity.registerDefaultNetworkCallback(networkCallback)

        // A song that is paused shows its queue after a restart too.
        scope.launch { mode.read() }
        val shelf = SongShelf(scope, finder::audio)
        val music = EchoMusic(scope, shelf, finder::similar, mode)
        scope.launch { mode.edits.collect(music::edit) }
        scope.launch { mode.choices.collect(music::follow) }
        val link = AlexaLink(http, network, music, ::find, shelf, { mode.playing.value = it }, ::showBotCheck)
        scope.launch {
            mode.target.collectLatest { target ->
                if (target == null) report(AlexaLinkState.NotSetUp) else link.keep(target, ::report)
            }
        }
        scope.launch {
            combine(mode.state, mode.playing) { state, song -> state to song }.collectLatest { (state, song) ->
                // Most drops last seconds, and nobody has to hear about those.
                if (song == null && state in SHORT_LIVED) delay(DROP_IGNORED_MS)
                showChange(state, song)
            }
        }
        scope.launch {
            mode.playing.collectLatest { song ->
                if (song != null) {
                    delay(song.trustedFor(System.currentTimeMillis()))
                    mode.playing.compareAndSet(song, null)
                }
            }
        }
        scope.launch {
            combine(network, mode.state) { network, state -> network != null && state in NEEDS_AWAKE }
                .distinctUntilChanged()
                .collect { needed -> if (needed) awake.acquire() else awake.release() }
        }
    }

    override fun onStartCommand(
        intent: Intent?,
        flags: Int,
        startId: Int,
    ): Int {
        if (intent?.action == ACTION_OFF || !mode.isOn.value) {
            mode.turn(false)
            stopSelf()
            return START_NOT_STICKY
        }
        return START_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        isRunning = false
        runCatching { connectivity.unregisterNetworkCallback(networkCallback) }
        scope.cancel()
        if (awake.isHeld) awake.release()
        super.onDestroy()
    }

    /** What was picked on the phone comes first. Any other wish means it is no longer wanted. */
    private suspend fun find(
        kind: String,
        query: String,
    ): EchoStart {
        val chosen = mode.waiting.value
        mode.forgetWaiting()
        if (kind != "queue" || chosen == null) return finder.find(kind, query)
        return EchoStart(chosen.songs, chosen.index, chosen.from)
    }

    private fun report(state: AlexaLinkState) {
        if (mode.state.value == state || !mode.isOn.value) return
        mode.state.value = state
    }

    /** Once swiped away, the notification stays away until the state is another one. A new song is not. */
    private fun showChange(
        state: AlexaLinkState,
        song: EchoPlaying?,
    ) {
        val now: Any = song?.isPlaying ?: state
        if (state == AlexaLinkState.Off) return
        val isSwipedAway = notifications.activeNotifications.none { it.id == ID }
        if (now == shownFor && isSwipedAway) return
        shownFor = now
        notifications.notify(ID, notification())
    }

    private fun showInForeground() {
        shownFor = mode.playing.value?.isPlaying ?: mode.state.value
        val type = if (Build.VERSION.SDK_INT >= 29) ServiceInfo.FOREGROUND_SERVICE_TYPE_CONNECTED_DEVICE else 0
        ServiceCompat.startForeground(this, ID, notification(), type)
    }

    private fun notification(): Notification =
        NotificationCompat
            .Builder(this, CHANNEL)
            .setSmallIcon(R.drawable.mono)
            .setContentTitle(getString(R.string.alexa_mode))
            .setContentText(text())
            .setOnlyAlertOnce(true)
            .setOngoing(true)
            .setShowWhen(false)
            .setSilent(true)
            .setContentIntent(openApp())
            .addAction(
                0,
                getString(R.string.alexa_turn_off),
                PendingIntent.getService(
                    this,
                    0,
                    Intent(this, AlexaModeService::class.java).setAction(ACTION_OFF),
                    PendingIntent.FLAG_IMMUTABLE,
                ),
            ).build()

    private fun text(): String {
        val song = mode.playing.value ?: return getString(mode.state.value.text)
        return getString(if (song.isPlaying) R.string.alexa_playing else R.string.alexa_paused, song.title, song.artist)
    }

    private fun showBotCheck() {
        notifications.notify(
            BOT_CHECK_ID,
            NotificationCompat
                .Builder(this, CHANNEL)
                .setSmallIcon(R.drawable.mono)
                .setContentTitle(getString(R.string.alexa_bot_check))
                .setContentText(getString(R.string.alexa_bot_check_text))
                .setAutoCancel(true)
                .setContentIntent(openApp())
                .build(),
        )
    }

    private fun openApp(): PendingIntent? =
        packageManager.getLaunchIntentForPackage(packageName)?.let {
            PendingIntent.getActivity(this, 0, it, PendingIntent.FLAG_IMMUTABLE)
        }

    companion object {
        /** Starting it again would bring back a notification that was swiped away. */
        @Volatile
        internal var isRunning = false

        private const val CHANNEL = "alexa_mode"
        private const val ID = 1_201
        private const val BOT_CHECK_ID = 1_202
        private const val ACTION_OFF = "alexa_off"
        private const val DROP_IGNORED_MS = 60_000L
        private val SHORT_LIVED = setOf(AlexaLinkState.Connecting, AlexaLinkState.NoInternet, AlexaLinkState.WrongAddress)
        private val NEEDS_AWAKE =
            setOf(AlexaLinkState.Connecting, AlexaLinkState.Connected, AlexaLinkState.NoInternet, AlexaLinkState.WrongAddress)
    }
}

@get:StringRes
private val AlexaLinkState.text: Int
    get() =
        when (this) {
            AlexaLinkState.Off, AlexaLinkState.Connecting -> R.string.alexa_connecting
            AlexaLinkState.NotSetUp -> R.string.alexa_not_set_up
            AlexaLinkState.Connected -> R.string.alexa_connected
            AlexaLinkState.NoInternet -> R.string.alexa_no_internet
            AlexaLinkState.WrongAddress -> R.string.alexa_wrong_address
            AlexaLinkState.WrongKey -> R.string.alexa_wrong_key
            AlexaLinkState.OtherPhone -> R.string.alexa_other_phone
        }
