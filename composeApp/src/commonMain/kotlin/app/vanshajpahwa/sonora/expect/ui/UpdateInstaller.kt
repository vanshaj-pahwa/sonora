package app.vanshajpahwa.sonora.expect.ui

import androidx.compose.runtime.Composable

sealed interface UpdateInstallState {
    data object Idle : UpdateInstallState

    /**
     * [progress] runs from 0 to 1, or is null when the server sends no size. [downloadedBytes]
     * still moves in that case, so a working download never looks the same as a stalled one.
     */
    data class Downloading(
        val progress: Float?,
        val downloadedBytes: Long = 0,
    ) : UpdateInstallState

    /** Waiting on the system's "install unknown apps" permission for this app. */
    data object NeedsPermission : UpdateInstallState

    /** The system is putting the update in place, and closes the app when it is done. */
    data object Installing : UpdateInstallState

    data object Failed : UpdateInstallState
}

/** Whether an update is under way, so there is nothing to start. */
val UpdateInstallState.isBusy: Boolean
    get() = this is UpdateInstallState.Downloading || this == UpdateInstallState.Installing

/** Downloads a release APK and hands it to the system installer. */
interface UpdateInstaller {
    val state: UpdateInstallState

    fun install(
        apkUrl: String,
        version: String,
    )
}

/** Null where installing an APK from inside the app is not possible. */
@Composable
expect fun rememberUpdateInstaller(): UpdateInstaller?
