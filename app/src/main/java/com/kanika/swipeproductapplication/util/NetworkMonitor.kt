package com.kanika.swipeproductapplication.util


import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import androidx.core.content.getSystemService
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.callbackFlow

/**
 * A Flow-based monitor that emits the current network connectivity status.
 */
class NetworkMonitor(context: Context) {

    private val connectivityManager = context.getSystemService<ConnectivityManager>()

    val isOnline = callbackFlow {

        val networkCallback = object : ConnectivityManager.NetworkCallback() {
            private fun updateNetworkStatus() {
                // Check the active network status
                val isConnected = connectivityManager?.activeNetwork?.let { network ->
                    connectivityManager.getNetworkCapabilities(network)?.hasCapability(
                        NetworkCapabilities.NET_CAPABILITY_INTERNET
                    ) == true
                } ?: false
                trySend(isConnected)
            }

            override fun onAvailable(network: Network) {
                updateNetworkStatus()
            }

            override fun onLost(network: Network) {
                updateNetworkStatus()
            }

            override fun onCapabilitiesChanged(network: Network, networkCapabilities: NetworkCapabilities) {
                updateNetworkStatus()
            }
        }

        // Initial status check
        val initialIsConnected = connectivityManager?.getNetworkCapabilities(connectivityManager.activeNetwork)?.hasCapability(
            NetworkCapabilities.NET_CAPABILITY_INTERNET
        ) ?: false
        trySend(initialIsConnected)

        // Register the callback
        val request = NetworkRequest.Builder()
            .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            .build()

        connectivityManager?.registerNetworkCallback(request, networkCallback)

        // Clean up the callback when the flow is closed
        awaitClose {
            connectivityManager?.unregisterNetworkCallback(networkCallback)
        }
    }
}