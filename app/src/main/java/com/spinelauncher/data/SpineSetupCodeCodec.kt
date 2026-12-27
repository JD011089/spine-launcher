package com.spinelauncher.data

import java.util.Base64
import kotlin.math.roundToInt

/**
 * Compact, human-shareable Spine Launcher setup code codec (`SPINE1:<base64url>`).
 * Encodes a user's visual aesthetic (layout, theme, Material You, Studio wallpaper, icon geometry,
 * finishes, glass strength, Living Halo, Ambient Pill, Radial Edge Wheel, and Expressive Widget)
 * into a short string (~110–160 chars) that fits cleanly in a scannable QR code or Reddit comment,
 * while preserving the importer's personal apps, decks, and private settings.
 */
object SpineSetupCodeCodec {

    private const val PREFIX = "SPINE1:"

    fun encode(prefs: LauncherPrefs): String {
        val fields = listOf(
            "l=${prefs.homeLayout.name}",
            "t=${prefs.themeMode.name}",
            "my=${b(prefs.materialYouEnabled)}",
            "sw=${b(prefs.useSystemWallpaper)}",
            "wp=${prefs.studioWallpaper.name}",
            "ap=${b(prefs.autoDayNightWallpaperPair)}",
            "lw=${prefs.lightStudioWallpaper.name}",
            "dw=${prefs.darkStudioWallpaper.name}",
            "is=${prefs.iconShapeStyle.name}",
            "ic=${prefs.iconColorStyle.name}",
            "lb=${b(prefs.showAppLabels)}",
            "gs=${(prefs.glassStrength * 100f).roundToInt().coerceIn(20, 100)}",
            "hr=${b(prefs.haloRingEnabled)}",
            "ca=${b(prefs.chargingAnimationEnabled)}",
            "hd=${b(prefs.hideDeckBar)}",
            "ew=${prefs.expressiveWidget.name}",
            "lp=${b(prefs.livingAmbientPillEnabled)}",
            "rw=${b(prefs.radialEdgeWheelEnabled)}",
            "rs=${prefs.radialEdgeWheelSide.name}",
            "dc=${b(prefs.depthClockEnabled)}"
        ).joinToString("&")

        val encoded = Base64.getUrlEncoder().withoutPadding()
            .encodeToString(fields.toByteArray(Charsets.UTF_8))
        return "$PREFIX$encoded"
    }

    fun decodeOnto(code: String, base: LauncherPrefs): Result<LauncherPrefs> {
        val trimmed = code.trim()
        val rawBody = when {
            trimmed.startsWith(PREFIX, ignoreCase = true) -> trimmed.substring(PREFIX.length)
            else -> return Result.failure(IllegalArgumentException("Setup code must start with SPINE1:"))
        }
        return runCatching {
            val decoded = String(Base64.getUrlDecoder().decode(rawBody), Charsets.UTF_8)
            val map = decoded.split('&')
                .mapNotNull { part ->
                    val eq = part.indexOf('=')
                    if (eq <= 0) null else part.substring(0, eq) to part.substring(eq + 1)
                }
                .toMap()
            if (map.isEmpty()) error("Empty Spine setup payload")

            fun bool(key: String, fallback: Boolean): Boolean = when (map[key]) {
                "1", "true" -> true
                "0", "false" -> false
                else -> fallback
            }

            base.copy(
                homeLayout = map["l"]?.let { runCatching { HomeLayout.valueOf(it) }.getOrNull() } ?: base.homeLayout,
                themeMode = map["t"]?.let { runCatching { ThemeMode.valueOf(it) }.getOrNull() } ?: base.themeMode,
                materialYouEnabled = bool("my", base.materialYouEnabled),
                useSystemWallpaper = bool("sw", base.useSystemWallpaper),
                studioWallpaper = map["wp"]?.let { runCatching { StudioWallpaper.valueOf(it) }.getOrNull() } ?: base.studioWallpaper,
                autoDayNightWallpaperPair = bool("ap", base.autoDayNightWallpaperPair),
                lightStudioWallpaper = map["lw"]?.let { runCatching { StudioWallpaper.valueOf(it) }.getOrNull() } ?: base.lightStudioWallpaper,
                darkStudioWallpaper = map["dw"]?.let { runCatching { StudioWallpaper.valueOf(it) }.getOrNull() } ?: base.darkStudioWallpaper,
                iconShapeStyle = map["is"]?.let { runCatching { IconShapeStyle.valueOf(it) }.getOrNull() } ?: base.iconShapeStyle,
                iconColorStyle = map["ic"]?.let { runCatching { IconColorStyle.valueOf(it) }.getOrNull() } ?: base.iconColorStyle,
                showAppLabels = bool("lb", base.showAppLabels),
                glassStrength = map["gs"]?.toIntOrNull()?.let { (it / 100f).coerceIn(0.2f, 1f) } ?: base.glassStrength,
                haloRingEnabled = bool("hr", base.haloRingEnabled),
                chargingAnimationEnabled = bool("ca", base.chargingAnimationEnabled),
                hideDeckBar = bool("hd", base.hideDeckBar),
                expressiveWidget = map["ew"]?.let { runCatching { ExpressiveHomeWidget.valueOf(it) }.getOrNull() } ?: base.expressiveWidget,
                livingAmbientPillEnabled = bool("lp", base.livingAmbientPillEnabled),
                radialEdgeWheelEnabled = bool("rw", base.radialEdgeWheelEnabled),
                radialEdgeWheelSide = map["rs"]?.let { runCatching { RailSide.valueOf(it) }.getOrNull() } ?: base.radialEdgeWheelSide,
                depthClockEnabled = bool("dc", base.depthClockEnabled)
            )
        }
    }

    private fun b(v: Boolean): String = if (v) "1" else "0"
}
