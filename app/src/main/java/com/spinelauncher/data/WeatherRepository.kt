package com.spinelauncher.data

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.LocationManager
import androidx.core.content.ContextCompat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import kotlin.math.roundToInt

/**
 * Fetches lightweight, privacy-friendly weather via Open-Meteo (no API key required).
 * Uses either a user-entered city name or coarse device location when permitted.
 */
class WeatherRepository(private val context: Context) {

    private val _weather = MutableStateFlow<WeatherGlance?>(null)
    val weather: StateFlow<WeatherGlance?> = _weather.asStateFlow()

    private var lastFetchKey: String = ""
    private var lastFetchMillis: Long = 0L

    suspend fun refreshIfNeeded(
        cityQuery: String,
        unit: TempUnit,
        force: Boolean = false
    ) {
        val now = System.currentTimeMillis()
        val key = "${cityQuery.trim().lowercase()}|${unit.name}"
        val stale = (now - lastFetchMillis) > 30L * 60L * 1000L
        if (!force && !stale && key == lastFetchKey && _weather.value != null) {
            return
        }

        val fetched = withContext(Dispatchers.IO) {
            runCatching {
                val coords = resolveCoordinates(cityQuery) ?: return@runCatching null
                fetchForecast(coords.lat, coords.lon, coords.label, unit)
            }.getOrNull()
        }

        if (fetched != null) {
            lastFetchKey = key
            lastFetchMillis = now
            _weather.value = fetched
        }
    }

    private data class GeoPoint(val lat: Double, val lon: Double, val label: String)

    private fun resolveCoordinates(cityQuery: String): GeoPoint? {
        val trimmed = cityQuery.trim()
        if (trimmed.isNotEmpty()) {
            val encoded = URLEncoder.encode(trimmed, "UTF-8")
            val body = httpGet("https://geocoding-api.open-meteo.com/v1/search?name=$encoded&count=1&language=en&format=json")
                ?: return null
            val results = JSONObject(body).optJSONArray("results") ?: return null
            if (results.length() == 0) return null
            val first = results.getJSONObject(0)
            return GeoPoint(
                lat = first.getDouble("latitude"),
                lon = first.getDouble("longitude"),
                label = first.optString("name", trimmed)
            )
        }
        return readCoarseLocation()
    }

    @SuppressLint("MissingPermission")
    private fun readCoarseLocation(): GeoPoint? {
        val granted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        if (!granted) return null

        val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager ?: return null
        val providers = listOf(
            LocationManager.NETWORK_PROVIDER,
            LocationManager.PASSIVE_PROVIDER,
            LocationManager.GPS_PROVIDER
        )
        val loc = providers.firstNotNullOfOrNull { provider ->
            runCatching { lm.getLastKnownLocation(provider) }.getOrNull()
        } ?: return null

        return GeoPoint(lat = loc.latitude, lon = loc.longitude, label = "Local")
    }

    private fun fetchForecast(lat: Double, lon: Double, label: String, unit: TempUnit): WeatherGlance? {
        val unitParam = if (unit == TempUnit.FAHRENHEIT) "fahrenheit" else "celsius"
        val url = "https://api.open-meteo.com/v1/forecast" +
            "?latitude=$lat&longitude=$lon" +
            "&current=temperature_2m,weather_code" +
            "&hourly=temperature_2m" +
            "&daily=temperature_2m_max,temperature_2m_min" +
            "&temperature_unit=$unitParam&forecast_days=2&timezone=auto"

        val body = httpGet(url) ?: return null
        val root = JSONObject(body)
        val current = root.getJSONObject("current")
        val daily = root.getJSONObject("daily")

        val temp = current.getDouble("temperature_2m").roundToInt()
        val code = current.getInt("weather_code")
        val high = daily.getJSONArray("temperature_2m_max").getDouble(0).roundToInt()
        val low = daily.getJSONArray("temperature_2m_min").getDouble(0).roundToInt()

        val hourlyPoints = parseNextHourlyPoints(root, temp)

        return WeatherGlance(
            tempDisplay = temp,
            highDisplay = high,
            lowDisplay = low,
            condition = wmoCodeLabel(code),
            locationName = label,
            unitSymbol = if (unit == TempUnit.FAHRENHEIT) "°F" else "°C",
            wmoCode = code,
            updatedAtMillis = System.currentTimeMillis(),
            hourlyPoints = hourlyPoints
        )
    }

    private fun parseNextHourlyPoints(root: JSONObject, currentTemp: Int): List<HourlyTempPoint> {
        return runCatching {
            val hourly = root.optJSONObject("hourly") ?: return emptyList()
            val times = hourly.optJSONArray("time") ?: return emptyList()
            val temps = hourly.optJSONArray("temperature_2m") ?: return emptyList()
            val currentHour = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY)

            val offsets = listOf(0, 2, 4, 6)
            offsets.mapIndexedNotNull { idx, step ->
                val targetIndex = (currentHour + step).coerceIn(0, temps.length() - 1)
                if (targetIndex >= times.length()) return@mapIndexedNotNull null
                val hour24 = (currentHour + step) % 24
                val label = if (idx == 0) "Now" else formatShortHour(hour24)
                val t = if (idx == 0) currentTemp else temps.getDouble(targetIndex).roundToInt()
                HourlyTempPoint(hourLabel = label, tempDisplay = t)
            }
        }.getOrDefault(emptyList())
    }

    private fun formatShortHour(hour24: Int): String = when {
        hour24 == 0 -> "12a"
        hour24 < 12 -> "${hour24}a"
        hour24 == 12 -> "12p"
        else -> "${hour24 - 12}p"
    }

    private fun httpGet(urlStr: String): String? {
        var conn: HttpURLConnection? = null
        return try {
            conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
                connectTimeout = 6_000
                readTimeout = 6_000
                requestMethod = "GET"
                setRequestProperty("User-Agent", "SpineLauncher/0.2")
            }
            if (conn.responseCode in 200..299) {
                conn.inputStream.bufferedReader().use { it.readText() }
            } else null
        } catch (_: Exception) {
            null
        } finally {
            conn?.disconnect()
        }
    }

    companion object {
        fun wmoCodeLabel(code: Int): String = when (code) {
            0 -> "Clear"
            1 -> "Mostly Clear"
            2 -> "Partly Cloudy"
            3 -> "Overcast"
            45, 48 -> "Fog"
            51, 53, 55, 56, 57 -> "Drizzle"
            61, 63, 65, 66, 67 -> "Rain"
            71, 73, 75, 77 -> "Snow"
            80, 81, 82 -> "Showers"
            85, 86 -> "Snow Showers"
            95, 96, 99 -> "Storm"
            else -> "Clear"
        }
    }
}
