package co.juuno.player.android

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.view.WindowManager
import android.view.animation.AlphaAnimation
import android.widget.ImageView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.edit
import co.juuno.player.android.utils.AppLog
import co.juuno.player.android.utils.DialogUtils
import co.juuno.player.android.utils.IntentUtils
import co.juuno.player.android.utils.SystemPropertiesUtils

/**
 * Base launcher activity that lives in the core library module.
 * App modules extend this with no additional code needed.
 *
 * Serves as the single entry point for both standard (LAUNCHER) and
 * TV (LEANBACK_LAUNCHER) launch intents.
 *
 * This activity handles:
 * - First launch overlay permission request
 * - Splash screen with logo animation
 * - Launching WebViewActivity
 * - Error dialog on launch failure
 */
open class MainActivity : FullScreenActivity() {
    companion object {
        private const val TAG = "MainActivity"
        private const val SPLASH_DELAY_MS = 400L
    }

    private var viewsInitialized = false
    private var awaitingOverlayPermission = false
    private val handler = Handler(Looper.getMainLooper())
    private val launchRunnable = Runnable { launchWebViewActivity() }

    /**
    * Handles result when user returns from overlay permission settings.
    * Proceeds with initViews() regardless of whether permission was granted or denied.
    */
    private val overlayPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { _ ->
        awaitingOverlayPermission = false
        if (!viewsInitialized) {
            initViews()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        AppLog.i(TAG, "onCreate")
        AppLog.i(TAG, SystemPropertiesUtils.getDeviceDetails())

        setContentView(R.layout.activity_main)

        // Show overlay permission dialog if first launch and overlay permission is needed
        // Once permissions dialog completes overlayPermissionLauncher will call initViews() 
        if (isFirstLaunch() && needsOverlayPermission()) {
            showOverlayPermissionDialog()
        }

        // continues to onResume which will call initViews() 
    }

    override fun onResume() {
        super.onResume()
        AppLog.i(TAG, "onResume")
        if (!viewsInitialized && !awaitingOverlayPermission) {
            initViews()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        handler.removeCallbacks(launchRunnable)
    }

    private fun needsOverlayPermission(): Boolean {
        // Fire OS doesn't expose overlay permission settings via standard UI,
        // so canDrawOverlays() always returns false. Skip the prompt entirely
        // on Amazon devices to avoid showing a dialog the user can never satisfy.
        if ("Amazon".equals(Build.MANUFACTURER, ignoreCase = true)) {
            return false
        }

        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.M &&
            !Settings.canDrawOverlays(this)
    }

    private fun isFirstLaunch(): Boolean {
        val prefs = getSharedPreferences("AppPrefs", MODE_PRIVATE)
        val isFirstLaunch = prefs.getBoolean("isFirstLaunch", true)
        AppLog.i(TAG, "isFirstLaunch: $isFirstLaunch")
        return isFirstLaunch
    }

    /**
     * Shows the overlay permission dialog.
     * Once the dialog is dismissed, initViews() will be called.
     */
    private fun showOverlayPermissionDialog() {
        AppLog.i(TAG, "showOverlayPermissionDialog")
        awaitingOverlayPermission = true
        DialogUtils.createTvDialog(
            this,
            getString(R.string.PERMISSION_REQUIRED),
            getString(R.string.OVERLAY_PERMISSION_MESSAGE),
            getString(R.string.YES),
            null,
            false,
            object : DialogUtils.DialogCallback {
                override fun onPositiveClick() {
                    val intent = Intent(
                        Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                        Uri.parse("package:$packageName")
                    )

                    // Check if there's an activity to handle the intent
                    if (intent.resolveActivity(packageManager) != null) {
                        try {
                            overlayPermissionLauncher.launch(intent)
                        } catch (e: Exception) {
                            AppLog.e(TAG, "Failed to launch overlay permission settings", e)
                            awaitingOverlayPermission = false
                            initViews()
                        }
                    } else {
                        AppLog.w(TAG, "No activity found to handle overlay permission intent.")
                        awaitingOverlayPermission = false
                        initViews()
                    }
                }
            }
        ).show()
    }

    private fun initViews() {
        AppLog.d(TAG, "initViews called")
        viewsInitialized = true

        // Mark onboarding complete once we actually proceed into the UI.
        if (isFirstLaunch()) {
            getSharedPreferences("AppPrefs", MODE_PRIVATE)
                .edit {
                    putBoolean("isFirstLaunch", false)
                }
        }

        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

        // Animate logo
        val logoView = findViewById<ImageView>(R.id.ivLogo)
        logoView?.let {
            val animation = AlphaAnimation(0.0f, 1.0f).apply {
                duration = SPLASH_DELAY_MS
            }
            it.startAnimation(animation)
        }

        // Launch WebViewActivity after delay
        handler.postDelayed(launchRunnable, SPLASH_DELAY_MS)
    }

    private fun launchWebViewActivity() {
        val webViewActivityClass = getString(R.string.CLASS_WEBVIEW_ACTIVITY)
        AppLog.i(TAG, "Launching WebViewActivity: $webViewActivityClass")
        if (IntentUtils.launchActivity(this, webViewActivityClass)) {
            // Launch successful - close splash screen
            finish()
        } else {
            // Launch failed - keep MainActivity alive and show error
            AppLog.e(TAG, "Failed to launch WebViewActivity: $webViewActivityClass")
            showLaunchErrorDialog(webViewActivityClass)
        }
    }

    private fun showLaunchErrorDialog(className: String) {
        val message = "Failed to launch activity:\n$className\n\n" +
                "Please verify the CLASS_WEBVIEW_ACTIVITY resource is configured correctly."

        DialogUtils.createTvDialog(
            this,
            "Configuration Error",
            message,
            "Retry",
            "Exit",
            false,
            object : DialogUtils.DialogCallback {
                override fun onPositiveClick() {
                    AppLog.i(TAG, "User requested retry")
                    launchWebViewActivity()
                }

                override fun onNegativeClick() {
                    AppLog.i(TAG, "User chose to exit")
                    finishAndRemoveTask()
                }
            }
        ).show()
    }
}
