package app.vanshajpahwa.data.dataStore

import android.app.LocaleManager
import android.content.Context
import android.content.res.Resources
import android.os.Build
import android.telephony.TelephonyManager
import org.koin.mp.KoinPlatform.getKoin
import java.util.Locale

// The phone's own region, never the app's. The app sets its language to "en-US" on first launch, and
// both Locale.getDefault() and the app's resources then report US whatever country the phone is in.
actual fun defaultRegionCode(): String {
    val context = runCatching { getKoin().get<Context>() }.getOrNull()
    val candidates =
        listOf(
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                context?.getSystemService(LocaleManager::class.java)?.systemLocales?.get(0)?.country
            } else {
                Resources.getSystem().configuration.locales[0].country
            },
            context?.getSystemService(TelephonyManager::class.java)?.networkCountryIso?.uppercase(),
            Locale.getDefault().country,
        )
    return candidates.firstOrNull { it?.length == 2 } ?: "US"
}

actual fun liquidGlassByDefault(): Boolean = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
