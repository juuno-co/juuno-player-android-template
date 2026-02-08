package co.juuno.player.android.workers

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.work.Worker
import androidx.work.WorkerParameters
import co.juuno.player.android.R
import co.juuno.player.android.utils.AppLog
import co.juuno.player.android.utils.IntentUtils

class AutoStartWorker(
    context: Context,
    workerParams: WorkerParameters
) : Worker(context, workerParams) {

    companion object {
        private const val TAG = "AutoStartWorker"
    }

    override fun doWork(): Result {
        return try {
            AppLog.d(TAG, "AutoStartWorker started")

            val mainActivityClass = applicationContext.getString(R.string.CLASS_MAIN_ACTIVITY)
            AppLog.d(TAG, "Creating intent for MainActivity: $mainActivityClass")

            val intent = IntentUtils.createIntent(applicationContext, mainActivityClass)?.apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
                putExtra("START_FROM_WORKER", true)
            } ?: run {
                AppLog.e(TAG, "Failed to create intent for MainActivity: $mainActivityClass")
                return Result.failure()
            }

            val pendingIntent = PendingIntent.getActivity(
                applicationContext,
                0,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            AppLog.d(TAG, "Starting MainActivity from Worker using PendingIntent")
            pendingIntent.send()
            AppLog.d(TAG, "MainActivity PendingIntent sent successfully from Worker")

            Result.success()
        } catch (e: Exception) {
            AppLog.e(TAG, "Failed to start MainActivity from Worker", e)
            Result.failure()
        }
    }
}
