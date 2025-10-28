package co.juuno.player.android.services

import android.content.Context
import android.os.Handler
import android.os.Looper
import android.util.Log
import co.juuno.player.android.utils.NetworkUtils
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

/**
 * Service for handling network connectivity checks and retries.
 * Manages the connection attempt flow with status updates and automatic retries.
 */
class ConnectivityService(private val context: Context) {
    
    companion object {
        private const val TAG = "ConnectivityService"
        private const val RETRY_DELAY_MS = 3000
    }

    interface ConnectivityListener {
        fun onStatusUpdate(message: String)
        fun onConnectionSuccess()
        fun onConnectionFailed(errorMessage: String)
    }

    private val executor: ExecutorService = Executors.newSingleThreadExecutor()
    private val handler = Handler(Looper.getMainLooper())
    private var currentRetry = 0
    private var listener: ConnectivityListener? = null
    private var targetUrl: String? = null
    private var isDestroyed = false

    /**
     * Set the listener to receive connectivity status updates
     */
    fun setListener(listener: ConnectivityListener?) {
        this.listener = listener
    }

    /**
     * Helper function to post status updates to main thread
     */
    private fun postStatusUpdate(message: String) {
        handler.post {
            listener?.onStatusUpdate(message)
        }
    }

    /**
     * Start checking connectivity to the specified URL
     * 
     * @param url The URL to test connectivity to
     */
    fun checkConnectivity(url: String) {
        targetUrl = url
        currentRetry = 0
        startConnectivityCheck()
    }

    /**
     * Start the connectivity check process
     */
    private fun startConnectivityCheck() {
        if (isDestroyed) {
            Log.d(TAG, "Service destroyed, skipping connectivity check")
            return
        }
        
        postStatusUpdate("Checking network connection ...")
        
        // Delay the check for 1 second
        handler.postDelayed({ 
            if (!isDestroyed) {
                checkNetworkAvailability()
            }
        }, 1000)
    }

    /**
     * Check if network is available on the device
     */
    private fun checkNetworkAvailability() {
        if (isDestroyed) {
            Log.d(TAG, "Service destroyed, skipping network check")
            return
        }
        
        try {
            if (!NetworkUtils.isNetworkAvailable(context)) {
                Log.d(TAG, "Network NOT available")
                retryConnection("Error: No network connection")
                return
            } else {
                Log.d(TAG, "Network available")
                postStatusUpdate("Network available ...")
                
                // Wait 1 second before checking player connectivity
                handler.postDelayed({ 
                    if (!isDestroyed && !executor.isShutdown) {
                        executor.execute { checkPlayerConnectivity() }
                    }
                }, 1000)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Network connectivity check failed", e)
            retryConnection("Error: ${e.message}")
        }
    }

    /**
     * Check connectivity to the target URL (runs on background thread)
     */
    private fun checkPlayerConnectivity() {
        try {
            val url = targetUrl ?: return
            
            Log.d(TAG, "Checking connectivity to: $url")
            
            // Update UI on main thread
            postStatusUpdate("Loading player ...")
            
            if (NetworkUtils.canConnect(url)) {
                handler.post { listener?.onConnectionSuccess() }
            } else {
                retryConnection("Error: Unable to load player")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Player connectivity check failed", e)
            retryConnection("Error: Unable to load player: ${e.message}")
        }
    }

    /**
     * Handle connection retry logic
     */
    private fun retryConnection(error: String) {
        if (isDestroyed) {
            Log.d(TAG, "Service destroyed, skipping retry")
            return
        }
        
        val retrySeconds = RETRY_DELAY_MS / 1000
        postStatusUpdate("$error ... retrying in $retrySeconds secs")

        currentRetry++
        handler.postDelayed({ 
            if (!isDestroyed) {
                startConnectivityCheck()
            }
        }, RETRY_DELAY_MS.toLong())
    }

    /**
     * Clean up resources
     */
    fun cleanup() {
        isDestroyed = true
        handler.removeCallbacksAndMessages(null)
        executor.shutdown()
    }
}