package co.juuno.player.android

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import co.juuno.player.android.utils.AppLog
import co.juuno.player.android.utils.IntentUtils
import co.juuno.player.android.utils.SystemPropertiesUtils
import co.juuno.player.android.workers.AutoStartWorker
import java.util.concurrent.TimeUnit

/**
 * BootReceiver is a broadcast receiver that listens for boot events.
 * - Starts the AutoStartService when the device is booted.
 * - except on Amazon Signage Stick and Geniatech devices (because they automatically start the app).
 *
 * Note: This receiver lives in the core library module and starts the
 * AutoStartService via class name resolution.
 */
class BootReceiver : BroadcastReceiver() {
    companion object {
        private const val TAG = "BootReceiver"

        // The core module's AutoStartService class name
        private const val AUTO_START_SERVICE_CLASS_NAME = "co.juuno.player.android.AutoStartService"
    }

    override fun onReceive(context: Context, intent: Intent) {
        // Initialize AppLog in case BootReceiver is called before Application.onCreate()
        AppLog.init(context)
        
        AppLog.i(TAG, "onReceive called intent: ${intent.action}")
        
        // val deviceDetails = SystemPropertiesUtils.getDeviceDetails()
        // AppLog.i(TAG, deviceDetails)

        // Don't autostart on Amazon Signage Stick or Geniatech devices
        if (SystemPropertiesUtils.isAmazonSignageStick() || SystemPropertiesUtils.isGeniatech()) {
            AppLog.d(TAG, "Skipping autostart on Amazon Signage Stick or Geniatech devices")
            return
        }

        when (intent.action) {
            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_USER_PRESENT,
            Intent.ACTION_SCREEN_ON,
            "co.juuno.player.android.DEBUG_BOOT",
            "android.intent.action.DREAMING_STOPPED" -> {
//                startAutoStartService(context, intent)
                startAutoStartWorker(context, intent)
            }
            else -> {
                AppLog.d(TAG, "Received unhandled intent: ${intent.action}")
            }
        }
    }

    private fun startAutoStartService(context: Context, intent: Intent) {
        AppLog.d(TAG, "startAutoStartService called: ${intent.action}")

        val serviceIntent = IntentUtils.createServiceIntent(context, AUTO_START_SERVICE_CLASS_NAME)
        if (serviceIntent != null) {
            try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    AppLog.d(TAG, "SDK version >= O, calling startForegroundService")
                    context.startForegroundService(serviceIntent)
                } else {
                    AppLog.d(TAG, "SDK version < O, calling startService")
                    context.startService(serviceIntent)
                }
            } catch (e: Exception) {
                AppLog.e(TAG, "Failed to start AutoStartService", e)
            }
        } else {
            AppLog.w(TAG, "AutoStartService intent could not be created (null)")
        }
    }

    private fun startAutoStartWorker(context: Context, intent: Intent) {
        AppLog.d(TAG, "startAutoStartWorker called: ${intent.action}")

        // Thread-safe WorkManager initialization
        synchronized(BootReceiver::class.java) {
            if (!WorkManager.isInitialized()) {
                AppLog.d(TAG, "Initializing WorkManager manually")
                val config = androidx.work.Configuration.Builder()
                    .setMinimumLoggingLevel(android.util.Log.INFO)
                    .build()
                WorkManager.initialize(context, config)
            }
        }

        val workRequest = OneTimeWorkRequestBuilder<AutoStartWorker>()
            .setInitialDelay(2, TimeUnit.SECONDS)
            .addTag("AutoStartWorker")
            .build()
        
        try {
            WorkManager.getInstance(context).enqueueUniqueWork(
                "AutoStartWorker",
                androidx.work.ExistingWorkPolicy.KEEP,
                workRequest
            )
            AppLog.d(TAG, "AutoStartWorker enqueued successfully")
        } catch (e: Exception) {
            AppLog.e(TAG, "Failed to enqueue AutoStartWorker", e)
        }
    }
}