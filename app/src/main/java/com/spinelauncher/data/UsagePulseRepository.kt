package com.spinelauncher.data

import android.app.AppOpsManager
import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.Context
import android.os.Process
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Calendar
import java.util.concurrent.ConcurrentHashMap

/**
 * Computes today's open count and foreground screen time for Mindful Pause apps
 * via UsageStatsManager, falling back gracefully to Spine's in-session daily counter
 * when Android Usage Access has not been granted yet.
 */
class UsagePulseRepository(private val context: Context) {

    private var trackedDayKey: Int = currentDayKey()
    private val localDailyOpens = ConcurrentHashMap<String, Int>()

    fun hasUsageAccess(): Boolean {
        return runCatching {
            val appOps = context.getSystemService(Context.APP_OPS_SERVICE) as AppOpsManager
            val mode = appOps.unsafeCheckOpNoThrow(
                AppOpsManager.OPSTR_GET_USAGE_STATS,
                Process.myUid(),
                context.packageName
            )
            mode == AppOpsManager.MODE_ALLOWED
        }.getOrDefault(false)
    }

    fun recordLocalOpen(packageName: String) {
        ensureSameDay()
        localDailyOpens.compute(packageName) { _, prev -> (prev ?: 0) + 1 }
    }

    suspend fun getTodayPulse(packageName: String): Triple<Int, Int, Boolean> {
        ensureSameDay()
        val granted = hasUsageAccess()
        if (!granted) {
            return Triple(localDailyOpens[packageName] ?: 0, 0, false)
        }

        return withContext(Dispatchers.IO) {
            runCatching {
                val usm = context.getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager
                val startOfDay = startOfLocalDayMillis()
                val now = System.currentTimeMillis()

                var opens = 0
                var foregroundMs = 0L
                var lastResumedAt: Long? = null

                val events = usm.queryEvents(startOfDay, now)
                val event = UsageEvents.Event()
                while (events.hasNextEvent()) {
                    events.getNextEvent(event)
                    if (event.packageName != packageName) continue
                    when (event.eventType) {
                        UsageEvents.Event.ACTIVITY_RESUMED -> {
                            opens++
                            if (lastResumedAt == null) lastResumedAt = event.timeStamp
                        }
                        UsageEvents.Event.ACTIVITY_PAUSED,
                        UsageEvents.Event.ACTIVITY_STOPPED -> {
                            val start = lastResumedAt
                            if (start != null && event.timeStamp >= start) {
                                foregroundMs += (event.timeStamp - start)
                                lastResumedAt = null
                            }
                        }
                    }
                }
                val stillOpen = lastResumedAt
                if (stillOpen != null && now >= stillOpen) {
                    foregroundMs += (now - stillOpen)
                }

                // Fallback to aggregated foreground time if events returned 0ms
                if (foregroundMs == 0L) {
                    val stats = usm.queryAndAggregateUsageStats(startOfDay, now)
                    foregroundMs = stats[packageName]?.totalTimeInForeground ?: 0L
                }

                val minutes = (foregroundMs / 60_000L).toInt().coerceAtLeast(0)
                val safeOpens = maxOf(opens, localDailyOpens[packageName] ?: 0)
                Triple(safeOpens, minutes, true)
            }.getOrDefault(Triple(localDailyOpens[packageName] ?: 0, 0, true))
        }
    }

    private fun ensureSameDay() {
        val today = currentDayKey()
        if (today != trackedDayKey) {
            trackedDayKey = today
            localDailyOpens.clear()
        }
    }

    private fun currentDayKey(): Int {
        val cal = Calendar.getInstance()
        return cal.get(Calendar.YEAR) * 1000 + cal.get(Calendar.DAY_OF_YEAR)
    }

    private fun startOfLocalDayMillis(): Long {
        return Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }
}
