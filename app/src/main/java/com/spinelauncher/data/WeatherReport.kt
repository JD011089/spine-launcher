package com.spinelauncher.data

internal enum class Sky { CLEAR, PARTLY, CLOUD, FOG, RAIN, SNOW, STORM, UNKNOWN }

internal fun skyFor(code: Int) = when (code) {
    0, 1 -> Sky.CLEAR
    2 -> Sky.PARTLY
    3 -> Sky.CLOUD
    45, 48 -> Sky.FOG
    in 51..67, in 80..82 -> Sky.RAIN
    in 71..77, 85, 86 -> Sky.SNOW
    95, 96, 99 -> Sky.STORM
    else -> Sky.UNKNOWN
}

enum class WeatherStatus { SETUP, LOADING, READY, UNAVAILABLE, CITY_NOT_FOUND, CACHED }

data class WeatherReport(val glance: WeatherGlance?, val status: WeatherStatus)

internal fun WeatherGlance?.usableFor(previous: String, requested: String, now: Long): WeatherGlance? =
    this?.takeIf { previous == requested && now - it.updatedAtMillis in 0..(12L * 60 * 60 * 1000) }
