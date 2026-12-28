package com.spinelauncher.data

import com.spinelauncher.ui.components.WeatherInk
import com.spinelauncher.ui.components.drawSky
import org.junit.Assert.*
import org.junit.Test

class WeatherCircleTest {
    private val sample = WeatherGlance(50, 57, 42, "Overcast", "Seattle", "°F", 3, 1000)

    @Test fun neverReuseOtherCityOrUnit() {
        val key = "seattle|FAHRENHEIT"
        assertSame(sample, sample.usableFor(key, key, 1500))
        assertNull(sample.usableFor(key, "seattle|CELSIUS", 1500))
        assertNull(sample.usableFor(key, "portland|FAHRENHEIT", 1500))
    }

    @Test fun rejectStaleOrFutureData() {
        assertNull(sample.usableFor("a", "a", 999))
        assertNull(sample.usableFor("a", "a", 1000 + 12*3600_000L + 1))
    }

    @Test fun precipitationAndCloudTypesMatchForecast() {
        assertEquals(Sky.CLEAR, skyFor(0))
        assertEquals(Sky.PARTLY, skyFor(2))
        assertEquals(Sky.CLOUD, skyFor(3))
        assertEquals(Sky.FOG, skyFor(48))
        assertEquals(Sky.RAIN, skyFor(63))
        assertEquals(Sky.RAIN, skyFor(82))
        assertEquals(Sky.SNOW, skyFor(86))
        assertEquals(Sky.STORM, skyFor(95))
        assertEquals(Sky.UNKNOWN, skyFor(-1))
    }

    @Test fun symbolsFitTheCircleThroughoutAnimation() {
        val ink = object : WeatherInk {
            override fun dot(x: Float, y: Float, radius: Float, argb: Long) {
                assertTrue(radius > 0 && x-radius >= 0 && x+radius <= 100 && y-radius >= 0 && y+radius <= 64)
            }
            override fun line(x: Float, y: Float, endX: Float, endY: Float, width: Float, argb: Long) {
                dot(x, y, width/2, argb)
                dot(endX, endY, width/2, argb)
            }
        }
        for (sky in Sky.entries) for (frame in 0..120) for (day in listOf(false, true)) {
            ink.drawSky(sky, day, frame / 120f, !day)
        }
    }
}
