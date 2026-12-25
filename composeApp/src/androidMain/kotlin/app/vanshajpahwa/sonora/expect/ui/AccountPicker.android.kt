package app.vanshajpahwa.sonora.expect.ui

import android.accounts.AccountManager
import android.app.Activity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState

private const val GOOGLE_ACCOUNT_TYPE = "com.google"

@Composable
actual fun rememberGoogleAccountPicker(onResult: (email: String?) -> Unit): () -> Unit {
    val latestResult by rememberUpdatedState(onResult)
    val launcher =
        rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            latestResult(
                result.data
                    ?.takeIf { result.resultCode == Activity.RESULT_OK }
                    ?.getStringExtra(AccountManager.KEY_ACCOUNT_NAME)
                    ?.takeIf { it.isNotBlank() },
            )
        }
    return {
        // With no Google account on the device the system offers to add one, and leaving that
        // comes back here as a closed list.
        val intent =
            AccountManager.newChooseAccountIntent(null, null, arrayOf(GOOGLE_ACCOUNT_TYPE), null, null, null, null)
        runCatching { launcher.launch(intent) }.onFailure { latestResult(null) }
    }
}
