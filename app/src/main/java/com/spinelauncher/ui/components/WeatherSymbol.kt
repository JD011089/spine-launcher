package com.spinelauncher.ui.components

import com.spinelauncher.data.Sky
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/** Draw in a 100 by 64 viewport. Phase spans one six-second loop. */
internal interface WeatherInk {
    fun dot(x: Float, y: Float, radius: Float, argb: Long)
    fun line(x: Float, y: Float, endX: Float, endY: Float, width: Float, argb: Long)
}

internal fun WeatherInk.drawSky(sky: Sky, day: Boolean, phase: Float, light: Boolean) {
    val a = phase * 2 * PI
    val drift = 4f * sin(a).toFloat()
    val gold = if (light) 0xFFE88908 else 0xFFFFCD64
    val ice = if (light) 0xFF1975BC else 0xFF92D8FF
    val mist = if (light) 0xFF7898AC else 0xFFD4E7F5
    if (sky == Sky.CLEAR || sky == Sky.PARTLY) {
        val x = if (sky == Sky.CLEAR) 50f else 35f
        val y = if (sky == Sky.CLEAR) 32f else 27f
        val r = if (sky == Sky.CLEAR) 17f else 13f
        if (day) {
            dot(x, y, r, gold)
            repeat(8) { i ->
                val ray = (i + phase) * PI / 4
                val dx = cos(ray).toFloat()
                val dy = sin(ray).toFloat()
                line(x + dx*(r+6), y + dy*(r+6), x + dx*(r+11), y + dy*(r+11), 4f, gold)
            }
        } else {
            // A crescent made of short chords leaves the glass background visible.
            for (i in -16..16) {
                val t = i / 16f
                val span = r * kotlin.math.sqrt(1f - t*t)
                line(x - span, y + t*r, x - span*0.21f + t*t*2, y + t*r, 2.4f, mist)
            }
            dot(x + 13, y - 13, 3f + sin(a).toFloat(), gold)
            dot(x + 21, y + 1, 2f, gold)
        }
        if (sky == Sky.CLEAR) return
    }
    val x = (if (sky == Sky.PARTLY) 60f else 50f) + drift
    val y = when (sky) {
        Sky.PARTLY -> 45f
        Sky.CLOUD, Sky.UNKNOWN -> 40f
        else -> 28f
    }
    val cloud = if (sky == Sky.STORM) 0xFF9099D4 else mist
    dot(x, y - 9, 16f, cloud)
    dot(x - 16, y, 10f, cloud)
    dot(x + 16, y - 2, 12f, cloud)
    line(x - 16, y + 1, x + 16, y + 1, 18f, cloud)
    when (sky) {
        Sky.RAIN, Sky.SNOW -> repeat(4) { i ->
            val t = (phase * 5f + i * 0.37f) % 1f
            val px = x - 16 + i*11
            val py = 41 + t*19
            val size = 2.7f * sin(t * PI).toFloat()
            if (size > 0.1f) {
                if (sky == Sky.SNOW) dot(px + sin(t*PI).toFloat()*3, py, size, ice)
                else line(px, py, px - 2, py + 4, size * 1.4f, ice)
            }
        }
        Sky.FOG -> {
            line(26-drift, 47f, 70-drift, 47f, 4f, mist)
            line(36+drift, 57f, 76+drift, 57f, 4f, mist)
        }
        Sky.STORM -> {
            val bolt = if (cos(a*2) > 0) gold else 0xFFE9A732
            line(x+4, 33f, x-6, 47f, 6f, bolt)
            line(x-6, 47f, x+5, 47f, 6f, bolt)
            line(x+5, 47f, x-4, 60f, 6f, bolt)
        }
        else -> Unit
    }
}
