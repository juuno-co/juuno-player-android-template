package co.juuno.player.android

import android.content.Intent
import android.content.SharedPreferences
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
import androidx.annotation.RequiresApi
import androidx.core.content.edit
import co.juuno.player.android.utils.AppLog
import co.juuno.player.android.utils.DialogUtils
import co.juuno.player.android.utils.IntentUtils

/**
 * Base TV activity that lives in the core library module.
 * App modules extend this with no additional code needed.
 *
 * This activity handles:
 * - First launch overlay permission request
 * - Splash screen with logo animation
 * - Launching WebViewActivity
 */
open class TvActivity : FullScreenActivity() {
    companion object {
        private const val TAG = "TvActivity"
        private const val SPLASH_DELAY_MS = 400L
    }

    private var viewsInitialized = false

    // Modern Activity Result API for overlay permission
    private val overlayPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { _ ->
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (Settings.canDrawOverlays(this)) {
                AppLog.d(TAG, "Overlay permission granted, proceeding to initViews")
                if (!viewsInitialized) {
                    initViews()
                }
            } else {
                AppLog.w(TAG, "Overlay permission denied, finishing activity")
                finish()
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        AppLog.d(TAG, "onCreate")
        setContentView(R.layout.activity_main)

        if (isFirstLaunch()) {
            AppLog.d(TAG, "First launch detected")
            if (
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.M &&
                !Settings.canDrawOverlays(this)
            ) {
                showOverlayPermissionDialog()
            } else {
                initViews()
            }
        } else {
            initViews()
        }
    }

    override fun onResume() {
        super.onResume()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M &&
            isFirstLaunch() && Settings.canDrawOverlays(this)
        ) {
            AppLog.d(TAG, "Overlay permission granted on resume, proceeding to initViews")
            if (!viewsInitialized) {
                initViews()
            }
        }
    }

    private fun isFirstLaunch(): Boolean {
        val prefs: SharedPreferences = getSharedPreferences("AppPrefs", MODE_PRIVATE)
        return prefs.getBoolean("isFirstLaunch", true)
    }

    @RequiresApi(api = Build.VERSION_CODES.M)
    private fun showOverlayPermissionDialog() {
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
                    overlayPermissionLauncher.launch(intent)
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
        Handler(Looper.getMainLooper()).postDelayed({
            AppLog.d(TAG, "Starting WebViewActivity")
            launchWebViewActivity()
        }, SPLASH_DELAY_MS)
    }

    private fun launchWebViewActivity() {
        val webViewActivityClass = getString(R.string.CLASS_WEBVIEW_ACTIVITY)
        AppLog.d(TAG, "Launching WebViewActivity: $webViewActivityClass")
        if (!IntentUtils.launchActivity(this, webViewActivityClass)) {
            AppLog.w(TAG, "Failed to launch WebViewActivity, finishing")
        }
        finish()
    }
}
