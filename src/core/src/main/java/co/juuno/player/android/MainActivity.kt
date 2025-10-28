package co.juuno.player.android

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.WindowManager
import android.view.animation.AlphaAnimation
import android.widget.ImageView
import androidx.fragment.app.FragmentActivity
import co.juuno.player.android.utils.AppLog
import co.juuno.player.android.utils.DialogUtils
import co.juuno.player.android.utils.IntentUtils
import co.juuno.player.android.utils.SystemPropertiesUtils

/**
 * Base splash screen activity that lives in the core library module.
 * App modules extend this with no additional code needed.
 *
 * This activity shows a splash screen with logo animation, then launches WebViewActivity.
 */
open class MainActivity : FragmentActivity() {
    companion object {
        private const val TAG = "MainActivity"
        private const val SPLASH_DELAY_MS = 400L
    }

    private val handler = Handler(Looper.getMainLooper())
    private val launchRunnable = Runnable {
        launchWebViewActivity()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        AppLog.d(TAG, "onCreate")
        AppLog.i(TAG, SystemPropertiesUtils.getDeviceDetails())

        setContentView(R.layout.activity_main)
        initViews()
    }

    override fun onDestroy() {
        super.onDestroy()
        handler.removeCallbacks(launchRunnable)
    }

    private fun initViews() {
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

        // Animate logo
        val logoView = findViewById<ImageView>(R.id.ivLogo)
        logoView?.let {
            val fadeIn = AlphaAnimation(0.0f, 1.0f)
            fadeIn.duration = SPLASH_DELAY_MS
            it.animation = fadeIn
        }

        // Launch WebViewActivity after delay
        handler.postDelayed(launchRunnable, SPLASH_DELAY_MS)
    }

    private fun launchWebViewActivity() {
        val webViewActivityClass = getString(R.string.CLASS_WEBVIEW_ACTIVITY)
        AppLog.d(TAG, "Launching WebViewActivity: $webViewActivityClass")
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

        val dialog = DialogUtils.createTvDialog(
            this,  // context
            "Configuration Error",  // title
            message,  // message
            "Retry",  // positiveButtonText
            "Exit",  // negativeButtonText
            false,  // cancelable
            object : DialogUtils.DialogCallback {
                override fun onPositiveClick() {
                    // Retry launching WebViewActivity
                    AppLog.d(TAG, "User requested retry")
                    launchWebViewActivity()
                }

                override fun onNegativeClick() {
                    // Exit app cleanly
                    AppLog.d(TAG, "User chose to exit")
                    finishAndRemoveTask()
                }
            }
        )

        dialog.show()
    }
}
