package co.juuno.player.android

import android.app.*
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import co.juuno.player.android.utils.AppLog
import co.juuno.player.android.utils.IntentUtils

/**
 * AutoStartService is a foreground service that ensures the app is running.
 * It is launched by BootReceiver when the device is booted.
 *
 * Note: This service lives in the core library module and launches the
 * app-specific MainActivity via class name resolution from string resources.
 */
class AutoStartService : Service() {
    companion object {
        private const val TAG = "AutoStartService"
        private const val ONGOING_NOTIFICATION_ID = 1
    }

    override fun onBind(intent: Intent): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        AppLog.d(TAG, "onCreate called")
        
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            try {
                startForeground(
                    ONGOING_NOTIFICATION_ID,
                    createNotification(),
                    ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
                )
            } catch (se: SecurityException) {
                AppLog.w(TAG, "SPECIAL_USE foreground service type not permitted; falling back.")
                startForeground(ONGOING_NOTIFICATION_ID, createNotification())
            }
        } else {
            startForeground(ONGOING_NOTIFICATION_ID, createNotification())
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        AppLog.d(TAG, "onStartCommand called")
        launchMainActivity()
        return START_STICKY
    }

    private fun launchMainActivity() {
        val mainActivityClass = getString(R.string.CLASS_MAIN_ACTIVITY)
        AppLog.d(TAG, "Starting MainActivity: $mainActivityClass")
        if (!IntentUtils.launchActivity(this, mainActivityClass) { intent ->
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            intent.putExtra("START_FROM_SERVICE", true)
        }) {
            AppLog.w(TAG, "Failed to launch MainActivity")
        }
    }

    private fun createNotification(): Notification {
        val channelId = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            createNotificationChannel("auto_start_service", "Auto Start Service")
        } else {
            "auto_start_service"
        }

        val mainActivityClass = getString(R.string.CLASS_MAIN_ACTIVITY)
        val notificationIntent =
            IntentUtils.createIntent(this, mainActivityClass)
                ?: packageManager.getLaunchIntentForPackage(packageName)
                ?: Intent().apply { addCategory(Intent.CATEGORY_DEFAULT) }

        val pendingIntent = PendingIntent.getActivity(
            this,
            0,
            notificationIntent,
            PendingIntent.FLAG_IMMUTABLE
        )

        // Get resources from the core library's R class
        val appName = try {
            getString(getResourceId("string", "APP_NAME"))
        } catch (e: Exception) {
            AppLog.w(TAG, "APP_NAME string not found; using fallback: ${e.message}")
            "Player" // Fallback
        }

        // Get the icon ID from the resources, getResourceId can return 0 if the icon is not found
        val iconId = try {
            getResourceId("mipmap", "icon")
        } catch (e: Exception) {
            0
        }

        // If the icon is not found, use the default icon
        val safeIconId = if (iconId != 0) iconId else android.R.drawable.ic_dialog_info

        return NotificationCompat.Builder(this, channelId)
            .setContentTitle(appName)
            .setContentText("Ensuring app is running")
            .setSmallIcon(safeIconId)
            .setContentIntent(pendingIntent)
            .setCategory(Notification.CATEGORY_SERVICE)
            .setOngoing(true)
            .setPriority(NotificationCompat.PRIORITY_MIN)
            .build()
    }

    /**
     * Helper to get resource ID by name
     * Works across library and app modules
     */
    private fun getResourceId(type: String, name: String): Int {
        return resources.getIdentifier(name, type, packageName)
    }

    @androidx.annotation.RequiresApi(Build.VERSION_CODES.O)
    private fun createNotificationChannel(channelId: String, channelName: String): String {
        val channel = NotificationChannel(channelId, channelName, NotificationManager.IMPORTANCE_LOW)
        val service = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        service.createNotificationChannel(channel)
        return channelId
    }

    override fun onDestroy() {
        super.onDestroy()
        AppLog.d(TAG, "onDestroy called. Service is being destroyed.")
    }
}