package co.juuno.player.android.utils

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.util.Log

/**
 * Utility class for monitoring network state changes and providing callbacks
 * when network becomes available, changes capabilities, or is lost.
 * Automatically handles IP address updates through callback interface.
 */
class NetworkStateListener(private val context: Context) {
    
    companion object {
        private const val TAG = "NetworkStateListener"
        private const val IP_UPDATE_DELAY_AVAILABLE = 1000L // 1 second after network available
        private const val IP_UPDATE_DELAY_CAPABILITIES = 2000L // 2 seconds after internet capability
    }

    /**
     * Interface for receiving network state change notifications
     */
    interface NetworkStateCallback {
        /**
         * Called when network becomes available
         * @param network The network that became available
         */
        fun onNetworkAvailable(network: Network)
        
        /**
         * Called when network capabilities change (e.g., internet connectivity)
         * @param network The network with changed capabilities
         * @param capabilities The new network capabilities
         */
        fun onNetworkCapabilitiesChanged(network: Network, capabilities: NetworkCapabilities)
        
        /**
         * Called when network is lost
         * @param network The network that was lost
         */
        fun onNetworkLost(network: Network)
        
        /**
         * Called when IP address should be updated
         * This is called with appropriate delays after network events
         */
        fun onUpdateIpAddress()
    }

    private var connectivityManager: ConnectivityManager? = null
    private var networkCallback: ConnectivityManager.NetworkCallback? = null
    private var callback: NetworkStateCallback? = null
    private val mainHandler = Handler(Looper.getMainLooper())
    private val ipUpdateRunnable = Runnable {
        callback?.onUpdateIpAddress()
    }

    /**
     * Set the callback to receive network state notifications
     * @param callback The callback interface implementation
     */
    fun setCallback(callback: NetworkStateCallback?) {
        this.callback = callback
    }

    /**
     * Start monitoring network state changes
     * Requires API 21+ (Lollipop)
     */
    fun startMonitoring() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.LOLLIPOP) {
            Log.w(TAG, "Network monitoring requires API 21+")
            return
        }

        connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        
        networkCallback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) {
                Log.d(TAG, "Network available: $network")
                callback?.onNetworkAvailable(network)

                // Cancel any pending IP updates, then schedule a new one after network is available
                mainHandler.removeCallbacks(ipUpdateRunnable)
                mainHandler.postDelayed(ipUpdateRunnable, IP_UPDATE_DELAY_AVAILABLE)
            }
            
            override fun onCapabilitiesChanged(network: Network, networkCapabilities: NetworkCapabilities) {
                if (networkCapabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)) {
                    Log.d(TAG, "Network capabilities changed with internet: $network")
                    callback?.onNetworkCapabilitiesChanged(network, networkCapabilities)

                    // Cancel any pending IP updates, then schedule a new one after internet capability is confirmed
                    mainHandler.removeCallbacks(ipUpdateRunnable)
                    mainHandler.postDelayed(ipUpdateRunnable, IP_UPDATE_DELAY_CAPABILITIES)
                }
            }
            
            override fun onLost(network: Network) {
                Log.d(TAG, "Network lost: $network")
                callback?.onNetworkLost(network)
                
                // Update IP immediately when network is lost
                mainHandler.removeCallbacks(ipUpdateRunnable)
                mainHandler.post(ipUpdateRunnable)
            }
        }

        // Register for WiFi and Ethernet networks
        val networkRequest = NetworkRequest.Builder()
            .addTransportType(NetworkCapabilities.TRANSPORT_WIFI)
            .addTransportType(NetworkCapabilities.TRANSPORT_ETHERNET)
            .build()
        
        try {
            connectivityManager?.registerNetworkCallback(networkRequest, networkCallback!!)
            Log.d(TAG, "Network callback registered successfully")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to register network callback", e)
        }
    }

    /**
     * Stop monitoring network state changes
     * Should be called in onDestroy() or similar lifecycle methods
     */
    fun stopMonitoring() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP &&
            connectivityManager != null && networkCallback != null) {
            try {
                connectivityManager?.unregisterNetworkCallback(networkCallback!!)
                Log.d(TAG, "Network callback unregistered successfully")
            } catch (e: Exception) {
                Log.e(TAG, "Failed to unregister network callback", e)
            }
        }
        
        // Clear references
        connectivityManager = null
        networkCallback = null
        callback = null
        mainHandler.removeCallbacksAndMessages(null)
    }

    /**
     * Check if network monitoring is currently active
     * @return true if monitoring is active, false otherwise
     */
    fun isMonitoring(): Boolean {
        return networkCallback != null && connectivityManager != null
    }
}