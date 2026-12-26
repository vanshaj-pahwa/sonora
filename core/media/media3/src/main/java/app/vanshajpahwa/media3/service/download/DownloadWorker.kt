package app.vanshajpahwa.media3.service.download

import android.content.Context
import androidx.media3.common.util.UnstableApi
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import app.vanshajpahwa.domain.mediaservice.handler.DownloadHandler
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import java.util.concurrent.TimeUnit

/**
 * Continues downloads after the app was closed or the phone restarted, when no service may be
 * started from the background. Android gives a job ten minutes, so it asks for another turn.
 */
@UnstableApi
internal class DownloadWorker(
    context: Context,
    params: WorkerParameters,
) : CoroutineWorker(context, params),
    KoinComponent {
    private val downloads: DownloadHandler by inject()

    override suspend fun doWork(): Result {
        val utils = downloads as DownloadUtils
        withContext(Dispatchers.Main) { utils.resumeDownloads() }
        val finished =
            withTimeoutOrNull(TURN_MS) {
                while (utils.hasWork()) delay(CHECK_MS)
                true
            }
        return if (finished == true) Result.success() else Result.retry()
    }

    companion object {
        private const val NAME = "downloads"
        private const val TURN_MS = 9 * 60_000L
        private const val CHECK_MS = 2_000L

        fun schedule(
            context: Context,
            wifiOnly: Boolean,
            replace: Boolean,
        ) {
            val request =
                OneTimeWorkRequestBuilder<DownloadWorker>()
                    .setConstraints(
                        Constraints
                            .Builder()
                            .setRequiredNetworkType(if (wifiOnly) NetworkType.UNMETERED else NetworkType.CONNECTED)
                            .build(),
                    ).setBackoffCriteria(BackoffPolicy.LINEAR, 30, TimeUnit.SECONDS)
                    .build()
            WorkManager
                .getInstance(context)
                .enqueueUniqueWork(NAME, if (replace) ExistingWorkPolicy.REPLACE else ExistingWorkPolicy.KEEP, request)
        }
    }
}
