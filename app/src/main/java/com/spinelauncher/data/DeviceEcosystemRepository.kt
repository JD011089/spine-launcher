package com.spinelauncher.data

import android.Manifest
import android.annotation.SuppressLint
import android.app.NotificationManager
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothManager
import android.bluetooth.BluetoothProfile
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Build
import android.provider.Settings
import androidx.core.content.ContextCompat
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Tracks live local device ecosystem signals for Spine's Modular Smart Dome and Radial Edge Wheel:
 * - Connected Bluetooth audio / wearable device name & battery % (when BLUETOOTH_CONNECT is granted)
 * - Live daily step count via hardware TYPE_STEP_COUNTER (when ACTIVITY_RECOGNITION is granted)
 * - Current Android Do Not Disturb state & 1-tap toggle
 *
 * Strictly 100% on-device with zero polling loops and safe fallbacks on all Android 12–15 devices.
 */
class DeviceEcosystemRepository(private val context: Context) {

    private val appContext = context.applicationContext
    private val prefs = appContext.getSharedPreferences("spine_device_ecosystem", Context.MODE_PRIVATE)
    private val _state = MutableStateFlow(DeviceEcosystemState())
    val state: StateFlow<DeviceEcosystemState> = _state.asStateFlow()

    private val sensorManager = appContext.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
    private var stepListenerRegistered = false
    private var receiverRegistered = false

    private val stepListener = object : SensorEventListener {
        override fun onSensorChanged(event: SensorEvent?) {
            val totalSinceBoot = event?.values?.firstOrNull()?.toInt() ?: return
            if (totalSinceBoot < 0) return
            val today = todayDateKey()
            val savedDay = prefs.getString("steps_day", null)
            var baseline = prefs.getInt("steps_baseline", -1)
            if (savedDay != today || baseline < 0 || totalSinceBoot < baseline) {
                baseline = totalSinceBoot
                prefs.edit()
                    .putString("steps_day", today)
                    .putInt("steps_baseline", baseline)
                    .apply()
            }
            val daily = (totalSinceBoot - baseline).coerceAtLeast(0)
            prefs.edit().putInt("steps_last_daily", daily).apply()
            _state.value = _state.value.copy(dailySteps = daily)
        }

        override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
    }

    private val ecosystemReceiver = object : BroadcastReceiver() {
        override fun onReceive(ctx: Context?, intent: Intent?) {
            refreshNow()
        }
    }

    init {
        registerReceivers()
        refreshNow()
    }

    private fun registerReceivers() {
        if (receiverRegistered) return
        val filter = IntentFilter().apply {
            addAction("android.bluetooth.device.action.BATTERY_LEVEL_CHANGED")
            addAction(BluetoothDevice.ACTION_ACL_CONNECTED)
            addAction(BluetoothDevice.ACTION_ACL_DISCONNECTED)
            addAction(BluetoothAdapter.ACTION_STATE_CHANGED)
            addAction(NotificationManager.ACTION_INTERRUPTION_FILTER_CHANGED)
            addAction(Intent.ACTION_DATE_CHANGED)
            addAction(Intent.ACTION_TIMEZONE_CHANGED)
        }
        runCatching {
            ContextCompat.registerReceiver(
                appContext,
                ecosystemReceiver,
                filter,
                ContextCompat.RECEIVER_EXPORTED
            )
            receiverRegistered = true
        }
    }

    fun hasBluetoothPermission(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            ContextCompat.checkSelfPermission(appContext, Manifest.permission.BLUETOOTH_CONNECT) ==
                PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun hasActivityPermission(): Boolean {
        return ContextCompat.checkSelfPermission(appContext, Manifest.permission.ACTIVITY_RECOGNITION) ==
            PackageManager.PERMISSION_GRANTED
    }

    private fun ensureStepSensorRegistered() {
        if (stepListenerRegistered || !hasActivityPermission()) return
        val sm = sensorManager ?: return
        val stepSensor = sm.getDefaultSensor(Sensor.TYPE_STEP_COUNTER) ?: return
        runCatching {
            stepListenerRegistered = sm.registerListener(
                stepListener,
                stepSensor,
                SensorManager.SENSOR_DELAY_UI
            )
        }
    }

    fun refreshNow() {
        val btGranted = hasBluetoothPermission()
        val actGranted = hasActivityPermission()
        if (actGranted) {
            ensureStepSensorRegistered()
        } else if (stepListenerRegistered) {
            sensorManager?.unregisterListener(stepListener)
            stepListenerRegistered = false
        }

        val connectedList = if (btGranted) readConnectedBluetoothDevices() else emptyList()
        val primaryBt = connectedList.firstOrNull { it.batteryPercent != null } ?: connectedList.firstOrNull()
        val today = todayDateKey()
        val cachedSteps = if (prefs.getString("steps_day", null) == today) {
            prefs.getInt("steps_last_daily", 0).coerceAtLeast(0)
        } else {
            0
        }
        val dndActive = readIsDndActive()

        _state.value = _state.value.copy(
            btDeviceName = primaryBt?.shortName,
            btBatteryPercent = primaryBt?.batteryPercent,
            connectedDevices = connectedList,
            dailySteps = maxOf(_state.value.dailySteps, cachedSteps).let { if (prefs.getString("steps_day", null) == today) it else 0 },
            hasBluetoothPermission = btGranted,
            hasActivityPermission = actGranted,
            stepSensorReady = stepListenerRegistered,
            isDndActive = dndActive
        )
    }

    fun readIsDndActive(): Boolean {
        return runCatching {
            val nm = appContext.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
            val filter = nm?.currentInterruptionFilter ?: NotificationManager.INTERRUPTION_FILTER_ALL
            filter != NotificationManager.INTERRUPTION_FILTER_ALL &&
                filter != NotificationManager.INTERRUPTION_FILTER_UNKNOWN
        }.getOrDefault(false)
    }

    /**
     * Toggles Android Do Not Disturb. Returns true if toggled directly, or false if the user
     * was routed to Android's Notification Policy Access settings to grant DND control.
     */
    fun toggleDoNotDisturb(): Boolean {
        val nm = appContext.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
            ?: return false
        if (!nm.isNotificationPolicyAccessGranted) {
            runCatching {
                val intent = Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                appContext.startActivity(intent)
            }
            return false
        }
        return runCatching {
            val currentlyActive = readIsDndActive()
            nm.setInterruptionFilter(
                if (currentlyActive) NotificationManager.INTERRUPTION_FILTER_ALL
                else NotificationManager.INTERRUPTION_FILTER_PRIORITY
            )
            _state.value = _state.value.copy(isDndActive = !currentlyActive)
            true
        }.getOrDefault(false)
    }

    @SuppressLint("MissingPermission")
    private fun readConnectedBluetoothDevices(): List<ConnectedBtDevice> {
        return runCatching {
            val btMgr = appContext.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager
            val adapter = btMgr?.adapter ?: return@runCatching emptyList()
            if (!adapter.isEnabled) return@runCatching emptyList()

            val bonded = adapter.bondedDevices.orEmpty()
            val found = mutableListOf<ConnectedBtDevice>()
            val seenKeys = hashSetOf<String>()

            for (device in bonded) {
                val isConnected = isDeviceConnected(device)
                if (!isConnected) continue
                val rawName = device.name?.trim().orEmpty().ifEmpty { "Bluetooth Device" }
                val key = device.address ?: rawName
                if (!seenKeys.add(key)) continue
                val battery = readDeviceBatteryLevel(device).takeIf { it in 0..100 }
                found.add(
                    ConnectedBtDevice(
                        shortName = cleanBtLabel(rawName),
                        fullName = rawName,
                        batteryPercent = battery
                    )
                )
            }

            // Fallback: check bonded devices reporting battery if audio profile is active and reflection didn't flag isConnected
            if (found.isEmpty()) {
                val audioActive = adapter.getProfileConnectionState(BluetoothProfile.A2DP) == BluetoothProfile.STATE_CONNECTED ||
                    adapter.getProfileConnectionState(BluetoothProfile.HEADSET) == BluetoothProfile.STATE_CONNECTED
                if (audioActive) {
                    for (device in bonded) {
                        val battery = readDeviceBatteryLevel(device).takeIf { it in 0..100 } ?: continue
                        val rawName = device.name?.trim().orEmpty().ifEmpty { "Bluetooth Audio" }
                        found.add(
                            ConnectedBtDevice(
                                shortName = cleanBtLabel(rawName),
                                fullName = rawName,
                                batteryPercent = battery
                            )
                        )
                    }
                }
            }

            // Show battery-reporting devices first so the primary accessory leads the carousel
            found.sortedByDescending { it.batteryPercent != null }
        }.getOrDefault(emptyList())
    }

    private fun isDeviceConnected(device: BluetoothDevice): Boolean {
        return runCatching {
            val m = device.javaClass.getMethod("isConnected")
            (m.invoke(device) as? Boolean) == true
        }.getOrDefault(false)
    }

    private fun readDeviceBatteryLevel(device: BluetoothDevice): Int {
        return runCatching {
            val m = device.javaClass.getMethod("getBatteryLevel")
            (m.invoke(device) as? Int) ?: -1
        }.getOrDefault(-1)
    }

    fun dispose() {
        if (stepListenerRegistered) {
            runCatching { sensorManager?.unregisterListener(stepListener) }
            stepListenerRegistered = false
        }
        if (receiverRegistered) {
            runCatching { appContext.unregisterReceiver(ecosystemReceiver) }
            receiverRegistered = false
        }
    }

    companion object {
        fun cleanBtLabel(raw: String?): String {
            val trimmed = raw?.trim().orEmpty()
            if (trimmed.isEmpty()) return "BUDS"
            return when {
                trimmed.contains("buds", ignoreCase = true) -> "BUDS"
                trimmed.contains("airpods", ignoreCase = true) -> "AIRPODS"
                trimmed.contains("watch", ignoreCase = true) -> "WATCH"
                trimmed.contains("pixel", ignoreCase = true) -> "BUDS"
                else -> trimmed.split(Regex("\\s+")).first().take(7).uppercase(Locale.US)
            }
        }

        private fun todayDateKey(): String =
            SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
    }
}
