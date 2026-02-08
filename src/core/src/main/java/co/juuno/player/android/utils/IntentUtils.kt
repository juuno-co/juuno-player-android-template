package co.juuno.player.android.utils

import android.content.Context
import android.content.Intent

/**
 * Utility functions for creating Intents with dynamic class loading.
 * Used by core library module to launch activities from app modules.
 */
object IntentUtils {

    /**
     * Creates an Intent for a dynamically loaded activity class.
     *
     * @param context The context to create the Intent from
     * @param className Fully qualified class name (e.g., "co.juuno.player.android.app.MainActivity")
     * @return Intent for the specified class, or null if class not found
     */
    fun createIntent(context: Context, className: String): Intent? {
        return try {
            val activityClass = Class.forName(className)
            Intent(context, activityClass)
        } catch (e: ClassNotFoundException) {
            AppLog.e("IntentUtils", "Class not found: $className", e)
            null
        } catch (e: Exception) {
            AppLog.e("IntentUtils", "Failed to create intent for: $className", e)
            null
        }
    }

    /**
     * Creates an Intent for a dynamically loaded service class.
     *
     * @param context The context to create the Intent from
     * @param className Fully qualified class name
     * @return Intent for the specified service class, or null if class not found
     */
    fun createServiceIntent(context: Context, className: String): Intent? {
        return createIntent(context, className)
    }

    /**
     * Launches an activity with dynamic class loading and error handling.
     *
     * @param context The context to launch from
     * @param className Fully qualified activity class name
     * @param intentModifier Optional lambda to modify the Intent before launching
     * @return true if activity was launched successfully, false otherwise
     */
    fun launchActivity(
        context: Context,
        className: String,
        intentModifier: ((Intent) -> Unit)? = null
    ): Boolean {
        val intent = createIntent(context, className) ?: return false

        return try {
            intentModifier?.invoke(intent)
            context.startActivity(intent)
            AppLog.d("IntentUtils", "Successfully launched activity: $className")
            true
        } catch (e: Exception) {
            AppLog.e("IntentUtils", "Failed to launch activity: $className", e)
            false
        }
    }
}
