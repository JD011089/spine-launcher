package com.spinelauncher.data

import kotlin.math.roundToInt

/**
 * Pure-Kotlin resolver for Spine's Living Halo Progress Ring across Thumb Arc and Orbit Dial.
 * Keeps all 4 halo modes (Battery, Focus Timer, Live Music Timeline, and Live Weather Temp/Sky)
 * deterministic, consistent across layouts, and directly unit-testable.
 */
object LivingHaloResolver {

    // Weather Halo palette (ARGB)
    const val COLOR_FREEZING_BLUE = 0xFF1D4ED8L   // Deep dark arctic blue (<= 32°F / 0°C)
    const val COLOR_COLD_BLUE = 0xFF38BDF8L       // Crisp light cold blue (33–54°F / 1–12°C)
    const val COLOR_CLEAR_SKY_BLUE = 0xFF60A5FAL  // Pleasant clear sky blue (55–71°F / 13–21°C)
    const val COLOR_WARM_ORANGE = 0xFFFB923CL     // Warm sunset orange (72–84°F / 22–29°C)
    const val COLOR_HOT_RED = 0xFFEF4444L         // Hot fiery red (>= 85°F / 29°C)
    const val COLOR_CLOUDY_GRAY = 0xFF94A3B8L     // Overcast / fog soft slate gray
    const val COLOR_RAIN_BLUE = 0xFF2563EBL       // Rain / drizzle / showers blue
    const val COLOR_STORM_VIOLET = 0xFF818CF8L    // Thunderstorm electric violet

    /**
     * Computes live normalized track progress (0.02..1.0) from Android MediaSession metadata and
     * elapsed monotonic clock. Returns a minimal idle indicator when no media is active.
     */
    fun musicProgress(nowPlaying: NowPlayingInfo?, nowElapsedMs: Long): Float {
        if (nowPlaying == null) return 0.06f
        if (nowPlaying.durationMs <= 0L) {
            // Live stream or player without duration metadata: loop smoothly over a 60s cycle while playing
            // and hold steady when paused instead of jumping to a hardcoded angle.
            val effectiveSpeed = if (nowPlaying.isPlaying && nowPlaying.playbackSpeed <= 0.01f) 1f else nowPlaying.playbackSpeed.coerceAtLeast(0f)
            val elapsedDeltaMs = if (nowPlaying.isPlaying && nowPlaying.positionUpdateElapsedMs > 0L) {
                ((nowElapsedMs - nowPlaying.positionUpdateElapsedMs).coerceAtLeast(0L) * effectiveSpeed).toLong()
            } else {
                0L
            }
            val virtualPos = (nowPlaying.positionMs + elapsedDeltaMs).coerceAtLeast(0L) % 60_000L
            return (virtualPos.toFloat() / 60_000f).coerceIn(0.06f, 1f)
        }
        val effectiveSpeed = if (nowPlaying.isPlaying && nowPlaying.playbackSpeed <= 0.01f) {
            1f
        } else {
            nowPlaying.playbackSpeed.coerceAtLeast(0f)
        }
        val elapsedDeltaMs = if (nowPlaying.isPlaying && nowPlaying.positionUpdateElapsedMs > 0L) {
            val rawDelta = (nowElapsedMs - nowPlaying.positionUpdateElapsedMs).coerceAtLeast(0L)
            (rawDelta * effectiveSpeed).toLong()
        } else {
            0L
        }
        val livePositionMs = (nowPlaying.positionMs + elapsedDeltaMs).coerceIn(0L, nowPlaying.durationMs)
        return (livePositionMs.toFloat() / nowPlaying.durationMs.toFloat()).coerceIn(0.02f, 1f)
    }

    /**
     * Computes live weather arc progress representing where the current temperature sits between
     * today's forecasted Low and High (10% near morning low -> 100% at afternoon high).
     */
    fun weatherProgress(weather: WeatherGlance?): Float {
        if (weather == null) return 0.08f
        val span = weather.highDisplay - weather.lowDisplay
        if (span <= 0) return 0.50f
        return ((weather.tempDisplay - weather.lowDisplay).toFloat() / span.toFloat()).coerceIn(0.10f, 1f)
    }

    /**
     * Resolves an intuitive atmospheric + thermal halo color (ARGB) from live temperature and WMO code:
     * - Thunderstorms -> Storm Violet
     * - Freezing (<= 32°F / 0°C) or Snow -> Deep Dark Blue
     * - Hot (>= 85°F / 29°C) -> Hot Red
     * - Rain / Drizzle / Showers -> Rain Blue
     * - Overcast / Fog (mild/cool temps) -> Cloudy Gray
     * - Clear / Partly Cloudy -> Thermal spectrum (Cold Light Blue -> Clear Sky Blue -> Warm Orange -> Hot Red)
     */
    fun weatherColorArgb(weather: WeatherGlance?): Long {
        if (weather == null) return COLOR_CLEAR_SKY_BLUE

        val tempF = toFahrenheit(weather.tempDisplay, weather.unitSymbol)
        val code = weather.wmoCode

        return when {
            code in setOf(95, 96, 99) -> COLOR_STORM_VIOLET
            tempF <= 32 || code in setOf(71, 73, 75, 77, 85, 86) -> COLOR_FREEZING_BLUE
            tempF >= 85 -> COLOR_HOT_RED
            code in setOf(51, 53, 55, 56, 57, 61, 63, 65, 66, 67, 80, 81, 82) -> COLOR_RAIN_BLUE
            code in setOf(3, 45, 48) -> COLOR_CLOUDY_GRAY
            tempF <= 54 -> COLOR_COLD_BLUE
            tempF <= 71 -> COLOR_CLEAR_SKY_BLUE
            else -> COLOR_WARM_ORANGE
        }
    }

    internal fun toFahrenheit(temp: Int, unitSymbol: String): Int {
        return if (unitSymbol.contains("C", ignoreCase = true)) {
            ((temp * 9.0 / 5.0) + 32.0).roundToInt()
        } else {
            temp
        }
    }
}
