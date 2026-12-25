package com.spinelauncher

import android.content.Context
import java.io.File
import java.io.PrintWriter
import java.io.StringWriter

/**
 * Lightweight uncaught-exception recorder and crash-loop shield.
 * Saves the most recent crash trace to internal storage so a crash loop on a device
 * can present a copyable diagnostic recovery screen instead of bouncing back to stock home.
 */
object CrashGuard {

    private const val CRASH_FILE = "spine_last_crash.txt"
    private const val CRASH_TIME_FILE = "spine_last_crash_ts.txt"
    private const val LOOP_WINDOW_MS = 15_000L

    @Volatile
    private var installed = false

    fun install(context: Context) {
        if (installed) return
        synchronized(this) {
            if (installed) return
            val appCtx = context.applicationContext
            val previous = Thread.getDefaultUncaughtExceptionHandler()
            Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
                runCatching {
                    val sw = StringWriter()
                    throwable.printStackTrace(PrintWriter(sw))
                    val report = buildString {
                        appendLine("Thread: ${thread.name}")
                        appendLine("Error: ${throwable::class.java.name}: ${throwable.message}")
                        appendLine()
                        append(sw.toString())
                    }
                    File(appCtx.filesDir, CRASH_FILE).writeText(report.take(12_000))
                    File(appCtx.filesDir, CRASH_TIME_FILE).writeText(System.currentTimeMillis().toString())
                }
                previous?.uncaughtException(thread, throwable)
            }
            installed = true
        }
    }

    fun recentCrashReport(context: Context): String? {
        return runCatching {
            val tsFile = File(context.applicationContext.filesDir, CRASH_TIME_FILE)
            val reportFile = File(context.applicationContext.filesDir, CRASH_FILE)
            if (!tsFile.exists() || !reportFile.exists()) return null
            val ts = tsFile.readText().trim().toLongOrNull() ?: return null
            if (System.currentTimeMillis() - ts > LOOP_WINDOW_MS) return null
            reportFile.readText().takeIf { it.isNotBlank() }
        }.getOrNull()
    }

    fun clearRecentCrash(context: Context) {
        runCatching {
            File(context.applicationContext.filesDir, CRASH_TIME_FILE).delete()
        }
    }
}
