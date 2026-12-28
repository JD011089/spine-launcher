package com.spinelauncher.data

import kotlin.math.roundToInt

internal data class RingReading(val fraction: Float, val label: String)

internal fun DeviceEcosystemState.stepReading(): RingReading {
    if (!hasActivityPermission) return RingReading(0f, "STEPS OFF")
    if (!stepSensorReady) return RingReading(0f, "NO SENSOR")
    val fraction = (dailySteps.toFloat() / stepGoal.coerceAtLeast(1)).coerceIn(0f, 1f)
    return RingReading(fraction, "STEPS ${(fraction * 100).roundToInt()}%")
}

internal fun DeviceEcosystemState.deviceReading(stepsSelected: Boolean): RingReading {
    val battery = btBatteryPercent
    if (stepsSelected || battery == null) return stepReading()
    return RingReading((battery / 100f).coerceIn(0f, 1f), "${btDeviceName ?: "BUDS"} $battery%")
}

internal fun needsMediaAccess(listenerConnected: Boolean, hasSession: Boolean) =
    !listenerConnected && !hasSession
