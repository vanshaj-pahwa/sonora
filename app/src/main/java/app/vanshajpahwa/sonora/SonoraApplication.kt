package app.vanshajpahwa.sonora

import app.vanshajpahwa.media3.utils.SavedCoverInterceptor
import android.annotation.SuppressLint
import android.app.Application
import android.content.pm.ApplicationInfo
import android.database.CursorWindow
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.SystemClock
import android.util.Log
import androidx.appcompat.app.AppCompatDelegate
import androidx.work.Configuration
import androidx.work.WorkManager
import cat.ereza.customactivityoncrash.config.CaocConfig
import coil3.ImageLoader
import coil3.PlatformContext
import coil3.SingletonImageLoader
import coil3.disk.DiskCache
import coil3.network.okhttp.OkHttpNetworkFetcherFactory
import coil3.request.CachePolicy
import coil3.request.crossfade
import app.vanshajpahwa.data.di.loader.loadAllModules
import app.vanshajpahwa.domain.manager.DataStoreManager
import app.vanshajpahwa.logger.Logger
import app.vanshajpahwa.logger.SpeedLog
import app.vanshajpahwa.sonora.di.viewModelModule
import app.vanshajpahwa.sonora.service.backup.AutoBackupScheduler
import app.vanshajpahwa.sonora.ui.widget.WidgetUpdater
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import multiplatform.network.cmptoast.AppContext
import okhttp3.OkHttpClient
import okio.FileSystem
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import org.koin.core.context.loadKoinModules
import org.koin.core.context.startKoin
import org.koin.core.logger.Level
import java.io.File
import java.lang.reflect.Field

class SonoraApplication :
    Application(),
    KoinComponent,
    SingletonImageLoader.Factory {

    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val dataStoreManager: DataStoreManager by inject()
    private lateinit var autoBackupScheduler: AutoBackupScheduler

    override fun onCreate() {
        super.onCreate()
        Logger.isDebug = applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE != 0
        setUpSpeedLog()
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
        startKoin {
            androidLogger(level = Level.DEBUG)
            androidContext(this@SonoraApplication)
            loadAllModules()
            loadKoinModules(viewModelModule)
        }
        // provide custom configuration
        val workConfig =
            Configuration
                .Builder()
                .setMinimumLoggingLevel(Log.INFO)
                .build()

        // initialize WorkManager
        WorkManager.initialize(this, workConfig)

        // Keeps the home screen widgets on the current song while no widget composition is running.
        WidgetUpdater.start(this)

        // Initialize and start AutoBackupScheduler
        autoBackupScheduler = AutoBackupScheduler(this, dataStoreManager)
        applicationScope.launch {
            autoBackupScheduler.observeAndSchedule()
        }

        CaocConfig.Builder
            .create()
            .backgroundMode(CaocConfig.BACKGROUND_MODE_SILENT) // default: CaocConfig.BACKGROUND_MODE_SHOW_CUSTOM
            .enabled(true) // default: true
            .showErrorDetails(true) // default: true
            .showRestartButton(true) // default: true
            .errorDrawable(R.mipmap.ic_launcher_round)
            .logErrorOnRestart(false) // default: true
            .trackActivities(true) // default: false
            .minTimeBetweenCrashesMs(2000) // default: 3000 //default: bug image
            .restartActivity(MainActivity::class.java) // default: null (your app's launch activity)
            .apply()

        @SuppressLint("DiscouragedPrivateApi")
        val field: Field = CursorWindow::class.java.getDeclaredField("sCursorWindowSize")
        field.isAccessible = true
        val expectSize = 100 * 1024 * 1024
        field.set(null, expectSize)

        AppContext.apply {
            set(applicationContext)
        }
    }

    /**
     * Turns the tap to sound timing lines on, for debuggable builds only.
     *
     * Runs before Koin starts, because the player's data source reads the switch while it is being
     * built. Summary lines also go to a small file in the cache directory: runs taken on mobile
     * data happen away from adb, and by the time the phone is back the logcat buffer has rolled over.
     */
    private fun setUpSpeedLog() {
        if (applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE == 0) return
        SpeedLog.clock = { SystemClock.elapsedRealtime() }
        val connectivity = getSystemService(ConnectivityManager::class.java)
        SpeedLog.networkType = {
            val capabilities = connectivity?.getNetworkCapabilities(connectivity.activeNetwork)
            val transport =
                when {
                    capabilities == null -> "none"
                    capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> "wifi"
                    capabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> "cellular"
                    else -> "other"
                }
            if (capabilities?.hasTransport(NetworkCapabilities.TRANSPORT_VPN) == true) "$transport+vpn" else transport
        }
        val file = File(cacheDir, SPEED_LOG_FILE)
        val writing = Mutex()
        SpeedLog.sink = { line ->
            applicationScope.launch(Dispatchers.IO) {
                writing.withLock {
                    runCatching {
                        val kept = if (file.exists()) file.readLines().takeLast(SPEED_LOG_MAX_LINES - 1) else emptyList()
                        file.writeText((kept + line).joinToString(separator = "\n", postfix = "\n"))
                    }
                }
            }
        }
        SpeedLog.enabled = true
    }

    override fun onTerminate() {
        super.onTerminate()

        Logger.w("Terminate", "Checking")
    }

    override fun newImageLoader(context: PlatformContext): ImageLoader =
        ImageLoader
            .Builder(context)
            .components {
                add(SavedCoverInterceptor())
                add(
                    OkHttpNetworkFetcherFactory(
                        callFactory = {
                            OkHttpClient()
                        },
                    ),
                )
            }.diskCachePolicy(CachePolicy.ENABLED)
            .networkCachePolicy(CachePolicy.ENABLED)
            .diskCache(
                DiskCache
                    .Builder()
                    .directory(FileSystem.SYSTEM_TEMPORARY_DIRECTORY / "image_cache")
                    .maxSizeBytes(512L * 1024 * 1024)
                    .build(),
            ).crossfade(true)
            .build()

    private companion object {
        const val SPEED_LOG_FILE = "speed.log"
        const val SPEED_LOG_MAX_LINES = 200
    }
}