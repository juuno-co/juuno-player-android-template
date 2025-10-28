package co.juuno.player.android.utils

import android.content.Context
import android.os.Build
import android.util.Log
import java.io.File
import java.io.FileWriter
import java.io.PrintWriter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.locks.ReentrantLock
import kotlin.concurrent.withLock

object AppLog {
    private const val DIR_NAME = "logs"
    private const val BASE_NAME = "app.log"
    private const val MAX_BYTES = 1_000_000   // 1 MB per file
    private const val MAX_BACKUPS = 5         // keep 5 rolled files: app.log.1 ... .5
    private val lock = ReentrantLock()
    private val ts = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSZ", Locale.US)

    @Volatile private var logFile: File? = null

    fun init(context: Context) {
        lock.withLock {
            if (logFile != null) {
                return
            }
            val ctx =
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N)
                    context.createDeviceProtectedStorageContext()
                else
                    context
            val dir = File(ctx.filesDir, DIR_NAME).apply { mkdirs() }
            logFile = File(dir, BASE_NAME)
            // start a new session header
            writeLine("INFO", "AppLog", "---- STARTED (${deviceSummary()})  ---- ")
        }
    }

    fun i(tag: String, msg: String) {
        Log.i(tag, msg)
        writeLine("INFO", tag, msg)
    }
    
    fun d(tag: String, msg: String) {
        Log.d(tag, msg)
        writeLine("DEBUG", tag, msg)
    }
    
    fun w(tag: String, msg: String) {
        Log.w(tag, msg)
        writeLine("WARN", tag, msg)
    }
    
    fun e(tag: String, msg: String, tr: Throwable? = null) {
        if (tr != null) {
            Log.e(tag, msg, tr)
        } else {
            Log.e(tag, msg)
        }
        writeLine("ERROR", tag, msg, tr)
    }

    private fun writeLine(level: String, tag: String, msg: String, tr: Throwable? = null) {
        lock.withLock {
            val f = logFile ?: return
            try {
                rollIfNeeded(f)
                val line = "${ts.format(Date())} $level/$tag: $msg"
                FileWriter(f, /*append=*/true).use { fw ->
                    fw.appendLine(line)
                    if (tr != null) {
                        // Write stack trace as a single block, without closing fw twice
                        fw.appendLine(Log.getStackTraceString(tr))
                    }
                }
            } catch (t: Throwable) {
                // Never let logging crash the app
                Log.e("AppLog", "File logging failed", t)
            }
        }
    }

    private fun rollIfNeeded(f: File) {
        if (f.length() < MAX_BYTES) return
        // delete oldest
        File(f.parentFile, "$BASE_NAME.$MAX_BACKUPS").takeIf { it.exists() }?.delete()
        // shift backups
        for (i in MAX_BACKUPS - 1 downTo 1) {
            val src = File(f.parentFile, "$BASE_NAME.$i")
            if (src.exists()) src.renameTo(File(f.parentFile, "$BASE_NAME.${i + 1}"))
        }
        // current -> .1
        if (f.exists()) f.renameTo(File(f.parentFile, "$BASE_NAME.1"))
        // recreate empty current
        f.createNewFile()
    }

    private fun deviceSummary(): String =
        "hardware=${Build.HARDWARE} brand=${Build.BRAND} model=${Build.MODEL} sdk=${Build.VERSION.SDK_INT} " +
        "fingerprint=${Build.FINGERPRINT.take(40)}..."
}