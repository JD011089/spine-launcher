package com.spinelauncher.data

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationManager
import android.os.CancellationSignal
import androidx.core.content.ContextCompat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import kotlin.coroutines.resume
import kotlin.math.roundToInt

/**
 * Fetches lightweight, privacy-friendly weather via Open-Meteo (no API key required).
 * - Uses either a user-entered city name or coarse device location when permitted.
 * - Falls back to a fresh single-shot coarse fix (API 31+) when lastKnownLocation is null.
 * - Caches the last forecast on-device so launcher restarts show weather immediately.
 */
class WeatherRepository(private val context: Context) {

    private val cachePrefs = context.getSharedPreferences(CACHE_PREFS, Context.MODE_PRIVATE)

    private val _weather = MutableStateFlow<WeatherGlance?>(loadCachedWeather())
    val weather: StateFlow<WeatherGlance?> = _weather.asStateFlow()

    private var lastFetchKey: String = cachePrefs.getString(KEY_FETCH_KEY, "").orEmpty()
    private var lastFetchMillis: Long = cachePrefs.getLong(KEY_UPDATED_AT, 0L)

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
            saveCachedWeather(fetched, key)
        }
    }

    private data class GeoPoint(val lat: Double, val lon: Double, val label: String)

    private suspend fun resolveCoordinates(cityQuery: String): GeoPoint? {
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
    private suspend fun readCoarseLocation(): GeoPoint? {
        val granted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        if (!granted) return null

        val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager ?: return null
        val providers = listOf(
            LocationManager.FUSED_PROVIDER,
            LocationManager.NETWORK_PROVIDER,
            LocationManager.PASSIVE_PROVIDER,
            LocationManager.GPS_PROVIDER
        )
        val cachedLoc = providers.firstNotNullOfOrNull { provider ->
            runCatching { lm.getLastKnownLocation(provider) }.getOrNull()
        }
        if (cachedLoc != null) {
            return GeoPoint(lat = cachedLoc.latitude, lon = cachedLoc.longitude, label = "Local")
        }

        // Cold-start fallback: request a single fresh coarse fix with a 4-second timeout
        val liveProvider = listOf(
            LocationManager.FUSED_PROVIDER,
            LocationManager.NETWORK_PROVIDER
        ).firstOrNull { p -> runCatching { lm.isProviderEnabled(p) }.getOrDefault(false) }
            ?: return null

        val freshLoc: Location? = withTimeoutOrNull(4_000L) {
            suspendCancellableCoroutine { cont ->
                val signal = CancellationSignal()
                cont.invokeOnCancellation { signal.cancel() }
                runCatching {
                    lm.getCurrentLocation(
                        liveProvider,
                        signal,
                        context.mainExecutor
                    ) { location ->
                        if (cont.isActive) cont.resume(location)
                    }
                }.onFailure {
                    if (cont.isActive) cont.resume(null)
                }
            }
        }
        return freshLoc?.let { GeoPoint(lat = it.latitude, lon = it.longitude, label = "Local") }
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

    private fun saveCachedWeather(w: WeatherGlance, fetchKey: String) {
        runCatching {
            cachePrefs.edit()
                .putString(KEY_FETCH_KEY, fetchKey)
                .putInt(KEY_TEMP, w.tempDisplay)
                .putInt(KEY_HIGH, w.highDisplay)
                .putInt(KEY_LOW, w.lowDisplay)
                .putString(KEY_COND, w.condition)
                .putString(KEY_LOC, w.locationName)
                .putString(KEY_UNIT, w.unitSymbol)
                .putInt(KEY_WMO, w.wmoCode)
                .putLong(KEY_UPDATED_AT, w.updatedAtMillis)
                .apply()
        }
    }

    private fun loadCachedWeather(): WeatherGlance? {
        return runCatching {
            val updated = cachePrefs.getLong(KEY_UPDATED_AT, 0L)
            if (updated <= 0L) return null
            // Discard very old cache (>12h) so we never show yesterday's weather
            if (System.currentTimeMillis() - updated > 12L * 60L * 60L * 1000L) return null
            WeatherGlance(
                tempDisplay = cachePrefs.getInt(KEY_TEMP, 0),
                highDisplay = cachePrefs.getInt(KEY_HIGH, 0),
                lowDisplay = cachePrefs.getInt(KEY_LOW, 0),
                condition = cachePrefs.getString(KEY_COND, "Clear").orEmpty(),
                locationName = cachePrefs.getString(KEY_LOC, "Local").orEmpty(),
                unitSymbol = cachePrefs.getString(KEY_UNIT, "°F").orEmpty(),
                wmoCode = cachePrefs.getInt(KEY_WMO, 0),
                updatedAtMillis = updated
            )
        }.getOrNull()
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
                setRequestProperty("User-Agent", "SpineLauncher/2.3")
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
        private const val CACHE_PREFS = "spine_weather_cache"
        private const val KEY_FETCH_KEY = "fetch_key"
        private const val KEY_TEMP = "temp"
        private const val KEY_HIGH = "high"
        private const val KEY_LOW = "low"
        private const val KEY_COND = "cond"
        private const val KEY_LOC = "loc"
        private const val KEY_UNIT = "unit"
        private const val KEY_WMO = "wmo"
        private const val KEY_UPDATED_AT = "updated_at"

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
