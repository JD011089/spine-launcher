package com.spinelauncher.service

import android.animation.ValueAnimator
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.res.Configuration
import android.os.BatteryManager
import android.service.dreams.DreamService
import android.text.format.DateFormat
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
import com.spinelauncher.data.PreferencesRepository
import com.spinelauncher.data.ThemeMode
import com.spinelauncher.ui.components.ChargingAnimation
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import java.util.Calendar

/**
 * Spine Charging Screensaver. Pick "Spine Charging" under Android Settings → Display →
 * Screen saver (start "While charging") and the phone shows a charging animation that matches
 * the user's Spine home layout whenever it is plugged in and idle — including over the lock screen.
 * Android owns activation, dismissal, and keyguard security.
 */
class SpineChargingDreamService : DreamService(), LifecycleOwner, SavedStateRegistryOwner {

    private val lifecycleRegistry = LifecycleRegistry(this)
    private val savedStateController = SavedStateRegistryController.create(this)
    override val lifecycle: Lifecycle get() = lifecycleRegistry
    override val savedStateRegistry: SavedStateRegistry get() = savedStateController.savedStateRegistry

    private var dreamScope: CoroutineScope? = null
    private var prefsJob: Job? = null

    private var prefs by mutableStateOf(LauncherPrefs())
    private var level by mutableIntStateOf(0)
    private var full by mutableStateOf(false)
    private var timeText by mutableStateOf("")

    private val batteryReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) = readBattery(intent)
    }
    private val tickReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) = updateTime()
    }

    override fun onCreate() {
        super.onCreate()
        com.spinelauncher.data.SpineI18n.init(applicationContext)
        savedStateController.performAttach()
        savedStateController.performRestore(null)
        lifecycleRegistry.currentState = Lifecycle.State.CREATED
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        isInteractive = false
        isFullscreen = true
        isScreenBright = false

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
        updateTime()

        val compose = ComposeView(this).apply {
            setViewTreeLifecycleOwner(this@SpineChargingDreamService)
            setViewTreeSavedStateRegistryOwner(this@SpineChargingDreamService)
            setContent {
                val currentPrefs = prefs
                val systemDark =
                    (resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES
                val isLight = when (currentPrefs.themeMode) {
                    ThemeMode.LIGHT -> true
                    ThemeMode.DARK -> false
                    ThemeMode.AUTO_WALLPAPER -> !systemDark
                }
                val isSpanish = com.spinelauncher.data.SpineI18n.resolveIsSpanish(currentPrefs.appLanguage)
                androidx.compose.runtime.CompositionLocalProvider(
                    com.spinelauncher.ui.theme.LocalSpineIsSpanish provides isSpanish
                ) {
                    ChargingAnimation(
                        layout = currentPrefs.homeLayout,
                        level = level,
                        isFull = full,
                        isLight = isLight,
                        railSide = currentPrefs.railSide,
                        timeText = timeText,
                        ambientMode = true,
                        reduceMotion = !ValueAnimator.areAnimatorsEnabled()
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
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
        dreamScope = scope
        prefsJob = scope.launch {
            PreferencesRepository(applicationContext).prefs.collect { latest ->
                prefs = latest
            }
        }
    }

    override fun onDreamingStopped() {
        prefsJob?.cancel()
        prefsJob = null
        dreamScope?.cancel()
        dreamScope = null
        runCatching { unregisterReceiver(batteryReceiver) }
        runCatching { unregisterReceiver(tickReceiver) }
        runCatching { lifecycleRegistry.currentState = Lifecycle.State.STARTED }
        super.onDreamingStopped()
    }

    override fun onDetachedFromWindow() {
        dreamScope?.cancel()
        dreamScope = null
        runCatching { lifecycleRegistry.currentState = Lifecycle.State.DESTROYED }
        super.onDetachedFromWindow()
    }

    private fun readBattery(intent: Intent?) {
        intent ?: return
        val raw = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
        val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, 100).coerceAtLeast(1)
        if (raw >= 0) level = (raw * 100 / scale).coerceIn(0, 100)
        val status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, -1)
        full = status == BatteryManager.BATTERY_STATUS_FULL || level >= 100
    }

    private fun updateTime() {
        val pattern = if (DateFormat.is24HourFormat(this)) "HH:mm" else "h:mm"
        timeText = DateFormat.format(pattern, Calendar.getInstance()).toString()
    }
}
