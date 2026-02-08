package co.juuno.player.android

import android.app.Application
import android.os.Build
import co.juuno.player.android.utils.AppLog
import com.google.firebase.crashlytics.ktx.crashlytics
import com.google.firebase.ktx.Firebase

class App : Application() {

    override fun onCreate() {
        super.onCreate()

        // Initialize AppLog for file logging.
        AppLog.init(this)
        AppLog.i(TAG, "Application started")

        // Initialize Firebase Crashlytics with device context.
        initCrashlytics()

        // Set up global exception handler for uncaught exceptions.
        setupUncaughtExceptionHandler()
    }

    private fun initCrashlytics() {
        try {
            val crashlytics = Firebase.crashlytics

            // Get app version from PackageManager.
            val appVersion = try {
                packageManager.getPackageInfo(packageName, 0).versionName ?: "unknown"
            } catch (e: Exception) {
                "unknown"
            }

            // Add device identifiers for debugging.
            crashlytics.setCustomKey("device_model", Build.MODEL)
            crashlytics.setCustomKey("device_brand", Build.BRAND)
            crashlytics.setCustomKey("device_hardware", Build.HARDWARE)
            crashlytics.setCustomKey("android_sdk", Build.VERSION.SDK_INT)
            crashlytics.setCustomKey("app_version", appVersion)

            AppLog.i(TAG, "Crashlytics initialized with version $appVersion")
        } catch (e: Exception) {
            AppLog.e(TAG, "Failed to initialize Crashlytics", e)
        }
    }

    private fun setupUncaughtExceptionHandler() {
        val defaultHandler = Thread.getDefaultUncaughtExceptionHandler()

        Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
            // Log the fatal crash locally before Crashlytics handles it.
            AppLog.e(TAG, "FATAL: Uncaught exception on thread ${thread.name}", throwable)

            // Let the default handler (Crashlytics) process the exception.
            if (defaultHandler != null) {
                defaultHandler.uncaughtException(thread, throwable)
            } else {
                // Ensure app terminates if no default handler exists
                android.os.Process.killProcess(android.os.Process.myPid())
                System.exit(1)
            }
        }

        AppLog.i(TAG, "Global exception handler installed")
    }

    companion object {
        private const val TAG = "App"
    }
}