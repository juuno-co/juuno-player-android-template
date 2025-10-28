package co.juuno.player.android.utils

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Build
import android.util.Log
import androidx.annotation.RequiresApi
import java.io.IOException
import java.net.HttpURLConnection
import java.net.InetAddress
import java.net.NetworkInterface
import java.net.URL
import java.util.Collections

/**
 * Utility class for network connectivity checks.
 * Provides methods to verify device network availability and test HTTP connectivity.
 */
object NetworkUtils {
    private const val TAG = "NetworkUtils"

    /**
     * Checks if the device has an active network connection.
     * Uses NetworkCapabilities for API 23+ and NetworkInfo for older versions.
     * Only considers WiFi and Ethernet connections as valid.
     *
     * @param context The application context
     * @return true if network is available and connected, false otherwise
     */
    @JvmStatic
    fun isNetworkAvailable(context: Context): Boolean {
        val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            checkNetworkCapabilities(connectivityManager)
        } else {
            @Suppress("DEPRECATION")
            val activeNetworkInfo = connectivityManager.activeNetworkInfo
            activeNetworkInfo != null && activeNetworkInfo.isConnected
        }
    }

    /**
     * Checks network capabilities for Android M (API 23) and above.
     * Verifies the device has internet capability and uses WiFi or Ethernet transport.
     *
     * @param connectivityManager The ConnectivityManager instance
     * @return true if network has required capabilities, false otherwise
     */
    @RequiresApi(api = Build.VERSION_CODES.M)
    private fun checkNetworkCapabilities(connectivityManager: ConnectivityManager): Boolean {
        val network = connectivityManager.activeNetwork ?: return false
        val capabilities = connectivityManager.getNetworkCapabilities(network) ?: return false

        return capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
               (capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) ||
                capabilities.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET))
    }

    /**
     * Tests HTTP connectivity to a specific URL.
     * Performs a GET request with timeouts to check if URL is reachable.
     * Accepts successful HTTP response codes (2xx) and redirects (3xx).
     *
     * @param urlString The URL to test connectivity to
     * @return true if URL returns a successful response, false otherwise
     */
    @JvmStatic
    fun canConnect(urlString: String): Boolean {
        return try {
            val url = URL(urlString)
            val connection = url.openConnection() as HttpURLConnection
            connection.connectTimeout = 5000
            connection.requestMethod = "HEAD"
            connection.readTimeout = 5000
            connection.setRequestProperty("User-Agent", "Mozilla/5.0 (Android)")
            connection.instanceFollowRedirects = true
            
            val responseCode = connection.responseCode
            connection.disconnect()
            
            // Accept 2xx (success) and 3xx (redirect) responses
            responseCode in 200..399
        } catch (e: IOException) {
            Log.e(TAG, "canConnect failed", e);
            false
        } catch (e: Exception) {
            Log.e(TAG, "canConnect failed", e);
            false
        }
    }

    /**
     * Get the device's IP address.
     * Finds the first non-loopback IPv4 address.
     *
     * @return IP address as string, or "Unknown" if not found
     */
    @JvmStatic
    fun getIPAddress(): String {
        return try {
            val interfaces = Collections.list(NetworkInterface.getNetworkInterfaces())
            for (networkInterface in interfaces) {
                val addresses = Collections.list(networkInterface.inetAddresses)
                for (address in addresses) {
                    if (!address.isLoopbackAddress) {
                        val hostAddress = address.hostAddress
                        // Return IPv4 address (not IPv6)
                        if (hostAddress != null && !hostAddress.contains(':')) {
                            return hostAddress
                        }
                    }
                }
            }
            "Unknown"
        } catch (e: Exception) {
            Log.e(TAG, "Error getting IP address", e)
            "Unknown"
        }
    }
}