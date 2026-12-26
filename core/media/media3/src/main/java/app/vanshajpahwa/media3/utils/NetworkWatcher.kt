package app.vanshajpahwa.media3.utils

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import app.vanshajpahwa.domain.mediaservice.handler.NetworkKind
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/** The connection the phone uses now, and whether it costs mobile data. */
internal class NetworkWatcher(
    context: Context,
) {
    private val manager = context.getSystemService(ConnectivityManager::class.java)
    private val _kind = MutableStateFlow(read())
    val kind: StateFlow<NetworkKind> = _kind

    init {
        manager?.registerDefaultNetworkCallback(
            object : ConnectivityManager.NetworkCallback() {
                override fun onCapabilitiesChanged(
                    network: Network,
                    networkCapabilities: NetworkCapabilities,
                ) {
                    _kind.value = kindOf(networkCapabilities)
                }

                override fun onLost(network: Network) {
                    _kind.value = NetworkKind.None
                }
            },
        )
    }

    private fun read(): NetworkKind = kindOf(manager?.getNetworkCapabilities(manager.activeNetwork))

    private fun kindOf(capabilities: NetworkCapabilities?): NetworkKind =
        when {
            capabilities?.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) != true -> NetworkKind.None
            // A network that asks to sign in first. One that is only not checked yet may still work.
            capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_CAPTIVE_PORTAL) -> NetworkKind.None
            capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_NOT_METERED) -> NetworkKind.Unmetered
            else -> NetworkKind.Metered
        }
}
