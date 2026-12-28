package app.vanshajpahwa.sonora.expect.ui

import android.annotation.SuppressLint
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageInstaller
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.annotation.RequiresApi
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.core.content.IntentCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import app.vanshajpahwa.logger.Logger
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

private class AndroidUpdateInstaller(
    private val context: Context,
    private val scope: CoroutineScope,
) : UpdateInstaller {
    override var state: UpdateInstallState by mutableStateOf(UpdateInstallState.Idle)

    // Downloaded, but waiting for the install permission or for the app to be on screen.
    private var pending: File? = null
    private var onScreen = false

    // Android's question whether to install, which it only shows for an app on screen.
    private var question: Intent? = null
    private var asked = false
    private var results: BroadcastReceiver? = null

    // Cache, not external storage: no storage permission, the FileProvider already shares it, and
    // the system may reclaim it once the update is installed.
    private val directory get() = PendingUpdate.downloads(context)

    override fun install(
        apkUrl: String,
        version: String,
    ) {
        if (state.isBusy) return
        val target = File(directory, "sonora-${version.removePrefix("v")}.apk")
        if (target.exists()) {
            prompt(target)
            return
        }
        state = UpdateInstallState.Downloading(null)
        scope.launch {
            val downloaded = runCatching { download(apkUrl, target) }.isSuccess
            if (downloaded) prompt(target) else state = UpdateInstallState.Failed
        }
    }

    /** Continues an install that was waiting on the permission or on the app, once the user is back. */
    fun onResume() {
        onScreen = true
        if (asked) forgetUnanswered()
        question?.let(::ask)
        val file = pending ?: return
        if (state == UpdateInstallState.NeedsPermission && !canInstall()) return
        prompt(file)
    }

    fun onPause() {
        onScreen = false
    }

    private fun ask(intent: Intent) {
        question = null
        asked = true
        context.startActivity(intent)
    }

    /** A question left with the Home button never reports back, which would block every later try. */
    private fun forgetUnanswered() {
        asked = false
        scope.launch {
            delay(UNANSWERED_MILLIS)
            if (state == UpdateInstallState.Installing) state = UpdateInstallState.Idle
        }
    }

    private suspend fun download(
        url: String,
        target: File,
    ) = withContext(Dispatchers.IO) {
        directory.mkdirs()
        // Only the newest APK is worth keeping; older ones would otherwise pile up in the cache.
        directory.listFiles()?.forEach { it.delete() }
        val partial = File(directory, target.name + ".part")
        // GitHub answers the asset URL with a redirect to its file host, which this follows.
        val connection = URL(url).openConnection() as HttpURLConnection
        try {
            connection.instanceFollowRedirects = true
            // Without limits a stalled connection waits forever and the prompt never fails over
            // to the release page. The read limit applies per read, not to the whole download.
            connection.connectTimeout = 20_000
            connection.readTimeout = 30_000
            // Android asks for gzip by default, and a compressed reply reports no length.
            connection.setRequestProperty("Accept-Encoding", "identity")
            connection.connect()
            check(connection.responseCode in 200..299) { "HTTP ${connection.responseCode}" }
            val total = connection.contentLengthLong
            var read = 0L
            var reported = -1
            var reportedMb = -1L
            connection.inputStream.use { input ->
                partial.outputStream().use { output ->
                    val buffer = ByteArray(64 * 1024)
                    while (true) {
                        val count = input.read(buffer)
                        if (count < 0) break
                        output.write(buffer, 0, count)
                        read += count
                        if (total > 0) {
                            val percent = (read * 100 / total).toInt()
                            if (percent != reported) {
                                reported = percent
                                withContext(Dispatchers.Main) {
                                    state = UpdateInstallState.Downloading(percent / 100f, read)
                                }
                            }
                        } else if (read / MEGABYTE != reportedMb) {
                            reportedMb = read / MEGABYTE
                            withContext(Dispatchers.Main) {
                                state = UpdateInstallState.Downloading(null, read)
                            }
                        }
                    }
                }
            }
            check(partial.renameTo(target)) { "Could not finish the download" }
        } finally {
            connection.disconnect()
            partial.delete()
        }
    }

    private fun canInstall(): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.O || context.packageManager.canRequestPackageInstalls()

    private fun prompt(file: File) {
        pending = file
        // Installing closes the app, which would cut the music off while it plays in a pocket.
        if (!onScreen) return
        if (!canInstall()) {
            state = UpdateInstallState.NeedsPermission
            context.startActivity(
                Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, Uri.parse("package:${context.packageName}"))
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
            )
            return
        }
        pending = null
        // The app is closed by its own update and only a notification can bring it back, so with
        // those off the system installer and its Open button serve better.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
            NotificationManagerCompat.from(context).areNotificationsEnabled()
        ) {
            installInPlace(file)
        } else {
            openSystemInstaller(file)
        }
    }

    /**
     * Installs without the system's own page. Android may still ask in a small dialog, and anything
     * that goes wrong falls back to that page, which explains the problem itself.
     */
    @RequiresApi(Build.VERSION_CODES.S)
    private fun installInPlace(file: File) {
        state = UpdateInstallState.Installing
        listenForResult(file)
        scope.launch {
            try {
                withContext(Dispatchers.IO) { commitSession(file) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Logger.e(TAG, "installing in place failed: ${e.message}")
                openSystemInstaller(file)
            }
        }
    }

    @RequiresApi(Build.VERSION_CODES.S)
    private fun commitSession(file: File) {
        val installer = context.packageManager.packageInstaller
        // An unfinished session keeps its copy of the file until it is given up.
        installer.mySessions.forEach { runCatching { installer.abandonSession(it.sessionId) } }
        val params =
            PackageInstaller.SessionParams(PackageInstaller.SessionParams.MODE_FULL_INSTALL).apply {
                setAppPackageName(context.packageName)
                setSize(file.length())
                setRequireUserAction(PackageInstaller.SessionParams.USER_ACTION_NOT_REQUIRED)
            }
        installer.openSession(installer.createSession(params)).use { session ->
            session.openWrite(file.name, 0, file.length()).use { output ->
                file.inputStream().use { it.copyTo(output) }
                session.fsync(output)
            }
            val result =
                PendingIntent.getBroadcast(
                    context,
                    0,
                    Intent(resultAction).setPackage(context.packageName),
                    // Mutable, because the system adds the outcome to it.
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE,
                )
            PendingUpdate.remember(context)
            session.commit(result.intentSender)
        }
    }

    private val resultAction = "${context.packageName}.UPDATE_RESULT"

    private fun listenForResult(file: File) {
        stopListening()
        val receiver =
            object : BroadcastReceiver() {
                override fun onReceive(
                    context: Context,
                    intent: Intent,
                ) {
                    val status = intent.getIntExtra(PackageInstaller.EXTRA_STATUS, PackageInstaller.STATUS_FAILURE)
                    if (status == PackageInstaller.STATUS_PENDING_USER_ACTION) {
                        IntentCompat
                            .getParcelableExtra(intent, Intent.EXTRA_INTENT, Intent::class.java)
                            ?.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            ?.let { if (onScreen) ask(it) else question = it }
                        return
                    }
                    stopListening()
                    if (status == PackageInstaller.STATUS_SUCCESS) return
                    PendingUpdate.forget(context)
                    if (status == PackageInstaller.STATUS_FAILURE_ABORTED) {
                        state = UpdateInstallState.Idle
                    } else {
                        Logger.e(TAG, "update refused: ${intent.getStringExtra(PackageInstaller.EXTRA_STATUS_MESSAGE)}")
                        openSystemInstaller(file)
                    }
                }
            }
        results = receiver
        ContextCompat.registerReceiver(context, receiver, IntentFilter(resultAction), ContextCompat.RECEIVER_NOT_EXPORTED)
    }

    private fun stopListening() {
        results?.let { context.unregisterReceiver(it) }
        results = null
    }

    private fun openSystemInstaller(file: File) {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.FileProvider", file)
        context.startActivity(
            Intent(Intent.ACTION_VIEW)
                .setDataAndType(uri, "application/vnd.android.package-archive")
                .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK),
        )
        state = UpdateInstallState.Idle
    }

    companion object {
        // Holds only the application context.
        @SuppressLint("StaticFieldLeak")
        private var shared: AndroidUpdateInstaller? = null

        /** One for the whole app, as turning the phone rebuilds the screen and would end a download. */
        fun of(context: Context): AndroidUpdateInstaller =
            shared ?: AndroidUpdateInstaller(context.applicationContext, CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate))
                .also { shared = it }
    }
}

private const val TAG = "UpdateInstaller"
private const val MEGABYTE = 1024L * 1024L

/** Longer than installing takes once it was allowed, which ends this process. */
private const val UNANSWERED_MILLIS = 30_000L

@Composable
actual fun rememberUpdateInstaller(): UpdateInstaller? {
    val context = LocalContext.current.applicationContext
    val installer = remember { AndroidUpdateInstaller.of(context) }
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    DisposableEffect(lifecycle) {
        val observer =
            LifecycleEventObserver { _, event ->
                when (event) {
                    Lifecycle.Event.ON_RESUME -> installer.onResume()
                    Lifecycle.Event.ON_PAUSE -> installer.onPause()
                    else -> Unit
                }
            }
        lifecycle.addObserver(observer)
        onDispose { lifecycle.removeObserver(observer) }
    }
    return installer
}
