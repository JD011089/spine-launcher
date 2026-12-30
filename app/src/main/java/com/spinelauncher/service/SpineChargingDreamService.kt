package com.spinelauncher.service

import android.animation.ValueAnimator
import android.app.AlarmManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.BatteryManager
import android.service.dreams.DreamService
import android.text.format.DateFormat
import android.view.WindowManager
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.ComposeView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.savedstate.SavedStateRegistry
import androidx.savedstate.SavedStateRegistryController
import androidx.savedstate.SavedStateRegistryOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import com.spinelauncher.data.LauncherPrefs
import com.spinelauncher.data.NowPlayingInfo
import com.spinelauncher.data.PreferencesRepository
import com.spinelauncher.ui.components.SpineStandbyScreen
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

/**
 * Spine Standby / Nightstand Screen Saver.
 * Pick "Spine Charging" under Android Settings → Display → Screen saver (start "While charging")
 * to turn your charging phone into an interactive 4-world Standby display over the lock screen,
 * with automatic Ambient-Light Sensor Sleep Shield (pure #000000 OLED black + Circadian Red/Amber
 * + ultra-low brightness so it never shines on your face at night).
 */
class SpineChargingDreamService : DreamService(), LifecycleOwner, SavedStateRegistryOwner {

    private val lifecycleRegistry = LifecycleRegistry(this)
    private val savedStateController = SavedStateRegistryController.create(this)
    override val lifecycle: Lifecycle get() = lifecycleRegistry
    override val savedStateRegistry: SavedStateRegistry get() = savedStateController.savedStateRegistry

    private var dreamScope: CoroutineScope? = null
    private var prefsJob: Job? = null
    private var mediaJob: Job? = null

    private var prefs by mutableStateOf(LauncherPrefs())
    private var level by mutableIntStateOf(0)
    private var full by mutableStateOf(false)
    private var timeText by mutableStateOf("")
    private var dateText by mutableStateOf("")
    private var nextAlarmText by mutableStateOf<String?>(null)
    private var nowPlaying by mutableStateOf<NowPlayingInfo?>(null)
    private var isSleepShield by mutableStateOf(false)
    private var isPeeking by mutableStateOf(false)
    private var standbyWorldIndex by mutableIntStateOf(0)

    private var sensorManager: SensorManager? = null
    private var lightSensor: Sensor? = null
    private var lightListenerRegistered = false

    private val lightSensorListener = object : SensorEventListener {
        override fun onSensorChanged(event: SensorEvent) {
            val lux = event.values.firstOrNull() ?: return
            // Hysteresis prevents flickering when a shadow passes over the sensor
            val nextSleep = when {
                lux < 4.5f -> true
                lux >= 10.0f -> false
                else -> isSleepShield
            }
            if (nextSleep != isSleepShield) {
                isSleepShield = nextSleep
                applyWindowBrightness()
            }
        }

        override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
    }

    private val batteryReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) = readBattery(intent)
    }
    private val tickReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            updateTimeAndAlarm()
            if (lightSensor == null) {
                val bedtime = isBedtimeHour()
                if (bedtime != isSleepShield) {
                    isSleepShield = bedtime
                    applyWindowBrightness()
                }
            }
        }
    }

    override fun onCreate() {
        super.onCreate()
        com.spinelauncher.data.SpineI18n.init(applicationContext)
        savedStateController.performAttach()
        savedStateController.performRestore(null)
        lifecycleRegistry.currentState = Lifecycle.State.CREATED

        standbyWorldIndex = runCatching {
            getSharedPreferences(STANDBY_PREFS, Context.MODE_PRIVATE).getInt(KEY_WORLD_INDEX, 0)
        }.getOrDefault(0)
        isSleepShield = isBedtimeHour()
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        isInteractive = true
        isFullscreen = true
        isScreenBright = true

        window?.decorView?.let {
            it.setViewTreeLifecycleOwner(this)
            it.setViewTreeSavedStateRegistryOwner(this)
        }

        runCatching {
            readBattery(
                androidx.core.content.ContextCompat.registerReceiver(
                    this,
                    null,
                    IntentFilter(Intent.ACTION_BATTERY_CHANGED),
                    androidx.core.content.ContextCompat.RECEIVER_NOT_EXPORTED
                )
            )
        }
        updateTimeAndAlarm()
        applyWindowBrightness()

        val compose = ComposeView(this).apply {
            setViewTreeLifecycleOwner(this@SpineChargingDreamService)
            setViewTreeSavedStateRegistryOwner(this@SpineChargingDreamService)
            setContent {
                val currentPrefs = prefs
                val isSpanish = com.spinelauncher.data.SpineI18n.resolveIsSpanish(currentPrefs.appLanguage)
                androidx.compose.runtime.CompositionLocalProvider(
                    com.spinelauncher.ui.theme.LocalSpineIsSpanish provides isSpanish
                ) {
                    SpineStandbyScreen(
                        timeText = timeText,
                        dateText = dateText,
                        batteryPercent = level,
                        isFull = full,
                        nextAlarmText = nextAlarmText,
                        weatherSummary = null,
                        nowPlaying = nowPlaying,
                        isSleepShield = isSleepShield,
                        initialWorldIndex = standbyWorldIndex,
                        isPreview = false,
                        reduceMotion = !ValueAnimator.areAnimatorsEnabled(),
                        onWorldChanged = { idx ->
                            standbyWorldIndex = idx
                            runCatching {
                                getSharedPreferences(STANDBY_PREFS, Context.MODE_PRIVATE)
                                    .edit()
                                    .putInt(KEY_WORLD_INDEX, idx)
                                    .apply()
                            }
                        },
                        onPeekActiveChange = { active ->
                            isPeeking = active
                            applyWindowBrightness()
                        },
                        onMediaPrev = { NotificationStateHub.skipMediaPrevious() },
                        onMediaPlayPause = { NotificationStateHub.toggleMediaPlayPause() },
                        onMediaNext = { NotificationStateHub.skipMediaNext() },
                        onDismiss = { runCatching { wakeUp() } }
                    )
                }
            }
        }
        setContentView(compose)
    }

    override fun onDreamingStarted() {
        super.onDreamingStarted()
        runCatching { lifecycleRegistry.currentState = Lifecycle.State.RESUMED }
        runCatching {
            androidx.core.content.ContextCompat.registerReceiver(
                this,
                batteryReceiver,
                IntentFilter(Intent.ACTION_BATTERY_CHANGED),
                androidx.core.content.ContextCompat.RECEIVER_NOT_EXPORTED
            )
        }
        runCatching {
            androidx.core.content.ContextCompat.registerReceiver(
                this,
                tickReceiver,
                IntentFilter(Intent.ACTION_TIME_TICK),
                androidx.core.content.ContextCompat.RECEIVER_NOT_EXPORTED
            )
        }

        // Register Ambient-Light Sensor for automatic Sleep Shield
        runCatching {
            val sm = getSystemService(Context.SENSOR_SERVICE) as? SensorManager
            sensorManager = sm
            val ls = sm?.getDefaultSensor(Sensor.TYPE_LIGHT)
            lightSensor = ls
            if (sm != null && ls != null) {
                lightListenerRegistered = sm.registerListener(
                    lightSensorListener,
                    ls,
                    SensorManager.SENSOR_DELAY_NORMAL
                )
            }
        }

        val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
        dreamScope = scope
        prefsJob = scope.launch {
            PreferencesRepository(applicationContext).prefs.collect { latest ->
                prefs = latest
            }
        }
        mediaJob = scope.launch {
            NotificationStateHub.nowPlaying.collect { info ->
                nowPlaying = info
            }
        }
        applyWindowBrightness()
    }

    override fun onDreamingStopped() {
        prefsJob?.cancel()
        prefsJob = null
        mediaJob?.cancel()
        mediaJob = null
        dreamScope?.cancel()
        dreamScope = null
        if (lightListenerRegistered) {
            runCatching { sensorManager?.unregisterListener(lightSensorListener) }
            lightListenerRegistered = false
        }
        runCatching { unregisterReceiver(batteryReceiver) }
        runCatching { unregisterReceiver(tickReceiver) }
        runCatching { lifecycleRegistry.currentState = Lifecycle.State.STARTED }
        super.onDreamingStopped()
    }

    override fun onDetachedFromWindow() {
        if (lightListenerRegistered) {
            runCatching { sensorManager?.unregisterListener(lightSensorListener) }
            lightListenerRegistered = false
        }
        dreamScope?.cancel()
        dreamScope = null
        runCatching { lifecycleRegistry.currentState = Lifecycle.State.DESTROYED }
        super.onDetachedFromWindow()
    }

    private fun applyWindowBrightness() {
        runCatching {
            val w = window ?: return
            val lp = w.attributes
            lp.screenBrightness = when {
                isSleepShield && isPeeking -> 0.16f
                isSleepShield -> 0.03f
                else -> WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE
            }
            w.attributes = lp
        }
    }

    private fun readBattery(intent: Intent?) {
        intent ?: return
        val raw = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
        val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, 100).coerceAtLeast(1)
        if (raw >= 0) level = (raw * 100 / scale).coerceIn(0, 100)
        val status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, -1)
        full = status == BatteryManager.BATTERY_STATUS_FULL || level >= 100
    }

    private fun updateTimeAndAlarm() {
        val cal = Calendar.getInstance()
        val pattern = if (DateFormat.is24HourFormat(this)) "HH:mm" else "h:mm"
        timeText = DateFormat.format(pattern, cal).toString()
        dateText = runCatching {
            SimpleDateFormat("EEE, MMM d", Locale.getDefault()).format(cal.time)
        }.getOrDefault("")
        nextAlarmText = runCatching {
            val am = getSystemService(Context.ALARM_SERVICE) as? AlarmManager
            val next = am?.nextAlarmClock?.triggerTime ?: return@runCatching null
            val alarmFmt = if (DateFormat.is24HourFormat(this)) "HH:mm" else "h:mm a"
            SimpleDateFormat(alarmFmt, Locale.getDefault()).format(Date(next))
        }.getOrNull()
    }

    private fun isBedtimeHour(): Boolean {
        val cal = Calendar.getInstance()
        val mins = cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE)
        return mins >= 22 * 60 + 30 || mins < 6 * 60
    }

    companion object {
        private const val STANDBY_PREFS = "spine_standby_prefs"
        private const val KEY_WORLD_INDEX = "standby_world_index"
    }
}
