package com.spinelauncher.data

import android.Manifest
import android.app.WallpaperColors
import android.app.WallpaperManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.os.BatteryManager
import android.provider.CalendarContract
import androidx.core.content.ContextCompat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class ClockBatteryState(
    val timeText: String = "10:42",
    val dateText: String = "WED DEC 23",
    val batteryPercent: Int = 100,
    val isCharging: Boolean = false
)

/**
 * Provides calm real-time glance signals: clock, date, battery, next calendar event,
 * and automatic Light/Dark wallpaper luminance detection.
 */
class GlanceRepository(
    private val context: Context,
    private val scope: CoroutineScope
) {
    private val _clockBattery = MutableStateFlow(readInitialClockBattery())
    val clockBattery: StateFlow<ClockBatteryState> = _clockBattery.asStateFlow()

    private val _upcomingEvents = MutableStateFlow<List<CalendarEventGlance>>(emptyList())
    val upcomingEvents: StateFlow<List<CalendarEventGlance>> = _upcomingEvents.asStateFlow()

    private val _nextEvent = MutableStateFlow<CalendarEventGlance?>(null)
    val nextEvent: StateFlow<CalendarEventGlance?> = _nextEvent.asStateFlow()

    private val _wallpaperPrefersLightUi = MutableStateFlow(false)
    val wallpaperPrefersLightUi: StateFlow<Boolean> = _wallpaperPrefersLightUi.asStateFlow()

    private val _wallpaperMood = MutableStateFlow<WallpaperMoodAnalysis?>(null)
    val wallpaperMood: StateFlow<WallpaperMoodAnalysis?> = _wallpaperMood.asStateFlow()

    private val wallpaperManager = WallpaperManager.getInstance(context)

    private val wallpaperColorsListener = WallpaperManager.OnColorsChangedListener { colors, which ->
        if ((which and WallpaperManager.FLAG_SYSTEM) != 0) {
            updateWallpaperHint(colors)
        }
    }

    private val batteryReceiver = object : BroadcastReceiver() {
        override fun onReceive(ctx: Context?, intent: Intent?) {
            val level = intent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
            val scale = intent?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
            val status = intent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
            val charging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
                status == BatteryManager.BATTERY_STATUS_FULL
            if (level >= 0 && scale > 0) {
                val pct = (level * 100) / scale
                _clockBattery.value = _clockBattery.value.copy(
                    batteryPercent = pct,
                    isCharging = charging
                )
            }
        }
    }

    init {
        runCatching {
            val filter = IntentFilter(Intent.ACTION_BATTERY_CHANGED)
            androidx.core.content.ContextCompat.registerReceiver(
                context,
                batteryReceiver,
                filter,
                androidx.core.content.ContextCompat.RECEIVER_NOT_EXPORTED
            )
        }
        runCatching {
            updateWallpaperHint(wallpaperManager.getWallpaperColors(WallpaperManager.FLAG_SYSTEM))
            wallpaperManager.addOnColorsChangedListener(
                wallpaperColorsListener,
                android.os.Handler(android.os.Looper.getMainLooper())
            )
        }

        // Minute-aligned clock ticker + periodic calendar refresh
        scope.launch {
            while (isActive) {
                refreshClockAndCalendar()
                val now = System.currentTimeMillis()
                val msUntilNextMinute = 60_000L - (now % 60_000L)
                delay(msUntilNextMinute.coerceAtLeast(1_000L))
            }
        }
    }

    fun refreshNow() {
        scope.launch { refreshClockAndCalendar() }
    }

    private fun currentTimePattern(): String =
        if (android.text.format.DateFormat.is24HourFormat(context)) "HH:mm" else "h:mm"

    private suspend fun refreshClockAndCalendar() {
        val now = Date()
        val loc = SpineI18n.activeLocale()
        val timeFmt = SimpleDateFormat(currentTimePattern(), loc)
        val dateFmt = SimpleDateFormat("EEE MMM d", loc)
        _clockBattery.value = _clockBattery.value.copy(
            timeText = timeFmt.format(now),
            dateText = dateFmt.format(now).replace(".", "").uppercase(loc)
        )
        val events = queryUpcomingCalendarEvents()
        _upcomingEvents.value = events
        _nextEvent.value = events.firstOrNull()
    }

    private suspend fun queryUpcomingCalendarEvents(): List<CalendarEventGlance> {
        val granted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.READ_CALENDAR
        ) == PackageManager.PERMISSION_GRANTED
        if (!granted) return emptyList()

        return withContext(Dispatchers.IO) {
            runCatching {
                val now = System.currentTimeMillis()
                val horizon = now + 24L * 60L * 60L * 1000L
                val uri = CalendarContract.Instances.CONTENT_URI.buildUpon().apply {
                    android.content.ContentUris.appendId(this, now)
                    android.content.ContentUris.appendId(this, horizon)
                }.build()

                val projection = arrayOf(
                    CalendarContract.Instances.TITLE,
                    CalendarContract.Instances.BEGIN,
                    CalendarContract.Instances.EVENT_LOCATION,
                    CalendarContract.Instances.ALL_DAY
                )

                val out = mutableListOf<CalendarEventGlance>()
                context.contentResolver.query(
                    uri,
                    projection,
                    "${CalendarContract.Instances.ALL_DAY} = 0",
                    null,
                    "${CalendarContract.Instances.BEGIN} ASC"
                )?.use { cursor ->
                    while (cursor.moveToNext() && out.size < 3) {
                        val title = cursor.getString(0)?.trim().orEmpty()
                        val begin = cursor.getLong(1)
                        val loc = cursor.getString(2)?.trim()?.takeIf { it.isNotEmpty() }
                        if (title.isNotEmpty()) {
                            out.add(CalendarEventGlance(title = title, startTimeMillis = begin, location = loc))
                        }
                    }
                }
                out
            }.getOrDefault(emptyList())
        }
    }

    private fun readInitialClockBattery(): ClockBatteryState {
        val now = Date()
        val loc = SpineI18n.activeLocale()
        val bm = context.getSystemService(Context.BATTERY_SERVICE) as? BatteryManager
        val pct = bm?.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)?.takeIf { it in 0..100 } ?: 100
        return ClockBatteryState(
            timeText = SimpleDateFormat(currentTimePattern(), loc).format(now),
            dateText = SimpleDateFormat("EEE MMM d", loc).format(now).replace(".", "").uppercase(loc),
            batteryPercent = pct
        )
    }

    private fun updateWallpaperHint(colors: WallpaperColors?) {
        if (colors == null) return
        val hints = colors.colorHints
        _wallpaperPrefersLightUi.value = (hints and WallpaperColors.HINT_SUPPORTS_DARK_TEXT) != 0
        _wallpaperMood.value = runCatching { WallpaperMoodAnalyzer.analyzeSystemWallpaperColors(colors) }.getOrNull()
    }

    fun dispose() {
        runCatching { context.unregisterReceiver(batteryReceiver) }
        runCatching { wallpaperManager.removeOnColorsChangedListener(wallpaperColorsListener) }
    }
}
