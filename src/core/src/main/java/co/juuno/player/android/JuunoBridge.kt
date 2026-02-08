package co.juuno.player.android

import android.app.ActivityManager
import android.content.Context
import android.os.Build
import android.webkit.JavascriptInterface
import co.juuno.player.android.utils.AppLog
import com.google.firebase.crashlytics.ktx.crashlytics
import com.google.firebase.ktx.Firebase
import org.json.JSONObject
import java.util.Locale

/**
 * JavaScript bridge exposing native Android functionality to the WebView.
 *
 * Methods are called from JavaScript via `window.JuunoAndroidBridge.methodName()`.
 */
class JuunoBridge(private val context: Context) {

    companion object {
        private const val TAG = "JuunoBridge"

        /** Name used to expose this bridge to JavaScript. */
        const val BRIDGE_NAME = "JuunoAndroidBridge"
    }

    /**
     * Get native memory metrics.
     *
     * Called from JavaScript: `window.JuunoAndroidBridge.getMemoryMetrics()`
     *
     * @return JSON string with memory info:
     *   - total_mb: Total device RAM in MB
     *   - available_mb: Available RAM in MB
     *   - low_memory: Boolean indicating low memory state
     *   - threshold_mb: Low memory threshold in MB
     */
    @JavascriptInterface
    fun getMemoryMetrics(): String {
        return try {
            val activityManager = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
            val memInfo = ActivityManager.MemoryInfo()
            activityManager.getMemoryInfo(memInfo)

            JSONObject().apply {
                put("total_mb", memInfo.totalMem / 1048576)
                put("available_mb", memInfo.availMem / 1048576)
                put("low_memory", memInfo.lowMemory)
                put("threshold_mb", memInfo.threshold / 1048576)
            }.toString()
        } catch (e: Exception) {
            AppLog.e(TAG, "Failed to get memory metrics", e)
            JSONObject().apply {
                put("error", e.message ?: "Unknown error")
            }.toString()
        }
    }

    /**
     * Get device information.
     *
     * Called from JavaScript: `window.JuunoAndroidBridge.getDeviceInfo()`
     *
     * @return JSON string with device info.
     */
    @JavascriptInterface
    fun getDeviceInfo(): String {
        return try {
            val appVersion = try {
                context.packageManager.getPackageInfo(context.packageName, 0).versionName ?: "unknown"
            } catch (e: Exception) {
                AppLog.e(TAG, "Failed to get app version", e)
                "unknown"
            }

            JSONObject().apply {
                put("model", Build.MODEL)
                put("brand", Build.BRAND)
                put("hardware", Build.HARDWARE)
                put("sdk_version", Build.VERSION.SDK_INT)
                put("app_version", appVersion)
            }.toString()
        } catch (e: Exception) {
            AppLog.e(TAG, "Failed to get device info", e)
            JSONObject().apply {
                put("error", e.message ?: "Unknown error")
            }.toString()
        }
    }

    /**
     * Report a JavaScript error to native logging and Crashlytics.
     *
     * Called from JavaScript: `window.JuunoAndroidBridge.reportError(message, stack)`
     *
     * @param message Error message.
     * @param stack Stack trace string.
     */
    @JavascriptInterface
    fun reportError(message: String, stack: String) {
        AppLog.e(TAG, "JS Error: $message\n$stack")

        try {
            val crashlytics = Firebase.crashlytics
            crashlytics.setCustomKey("js_error_message", message)
            crashlytics.recordException(RuntimeException("JS Error: $message\n$stack"))
        } catch (e: Exception) {
            AppLog.e(TAG, "Failed to report error to Crashlytics", e)
        }
    }

    /**
     * Log a message from JavaScript to native logs.
     *
     * Called from JavaScript: `window.JuunoAndroidBridge.log(level, tag, message)`
     *
     * @param level Log level: "debug", "info", "warn", or "error".
     * @param tag Log tag.
     * @param message Log message.
     */
    @JavascriptInterface
    fun log(level: String, tag: String, message: String) {
        when (level.lowercase(Locale.ROOT)) {
            "debug" -> AppLog.d(tag, message)
            "info" -> AppLog.i(tag, message)
            "warn" -> AppLog.w(tag, message)
            "error" -> AppLog.e(tag, message)
            else -> AppLog.d(tag, message)
        }
    }

    /**
     * Update Crashlytics with the current screen identifier.
     *
     * Called from JavaScript: `window.JuunoAndroidBridge.setScreenId(screenIdx, screenUuid)`
     *
     * @param screenIdx Screen index (e.g., "screen_abc123").
     * @param screenUuid Screen UUID.
     */
    @JavascriptInterface
    fun setScreenId(screenIdx: String, screenUuid: String) {
        try {
            val crashlytics = Firebase.crashlytics
            crashlytics.setCustomKey("screen_idx", screenIdx)
            crashlytics.setCustomKey("screen_uuid", screenUuid)
            AppLog.d(TAG, "Screen ID set: $screenIdx")
        } catch (e: Exception) {
            AppLog.e(TAG, "Failed to set screen ID", e)
        }
    }
}
