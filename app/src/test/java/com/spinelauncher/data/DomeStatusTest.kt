package com.spinelauncher.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DomeStatusTest {
    private val tracking = DeviceEcosystemState(
        hasActivityPermission = true, stepSensorReady = true, stepGoal = 8000
    )

    @Test fun stepsPageIgnoresAccessoryBattery() {
        val state = tracking.copy(btDeviceName = "Buds", btBatteryPercent = 40)
        assertEquals(RingReading(0.4f, "Buds 40%"), state.deviceReading(false))
        assertEquals(RingReading(0f, "STEPS 0%"), state.deviceReading(true))
    }

    @Test fun noMinimumFillWhenStartingOut() {
        assertEquals(RingReading(0f, "STEPS 0%"), tracking.deviceReading(false))
        assertEquals(1f / 8000, tracking.copy(dailySteps = 1).stepReading().fraction, 0f)
    }

    @Test fun ringMatchesGoalAndSaturates() {
        assertEquals(RingReading(0.4f, "STEPS 40%"), tracking.copy(dailySteps = 3200).stepReading())
        assertEquals(RingReading(1f, "STEPS 100%"), tracking.copy(dailySteps = 9000).stepReading())
    }

    @Test fun unavailableAndDeniedDoNotReportStaleSteps() {
        val state = tracking.copy(dailySteps = 3500)
        assertEquals(RingReading(0f, "STEPS OFF"), state.copy(hasActivityPermission = false).stepReading())
        assertEquals(RingReading(0f, "NO SENSOR"), state.copy(stepSensorReady = false).stepReading())
    }

    @Test fun musicPromptOnlyWhenMissingBothSessionAndListener() {
        assertTrue(needsMediaAccess(false, false))
        assertFalse(needsMediaAccess(true, false))
        assertFalse(needsMediaAccess(false, true))
        assertFalse(needsMediaAccess(true, true))
    }
}
