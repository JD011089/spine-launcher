package com.spinelauncher.data

import android.graphics.Bitmap
import androidx.compose.ui.graphics.Color
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

data class AppAccentColors(
    val jewelDark: Color,       // Rich luminous jewel for Dark Mode rim / glyph
    val jewelLight: Color,      // Deeper saturated jewel for Light Mode rim / glyph
    val stainedStart: Color,    // Primary stained-glass wash
    val stainedEnd: Color,      // Deeper analog stained-glass corner wash
    val duotoneStart: Color,    // Vivid duotone gradient start
    val duotoneEnd: Color       // Vivid duotone gradient companion
)

/**
 * Extracts each installed app's signature brand hue (or assigns a distinct studio jewel hue
 * for monochrome/system apps) and harmonizes it across Stained Glass, Jewel Rim, and Vivid Duotone.
 */
object AppColorPalette {

    // Curated 10-hue studio jewel wheel (Sapphire, Cyan, Teal, Emerald, Amber, Terracotta, Coral, Rose, Violet, Indigo)
    private val curatedHues = floatArrayOf(
        214f, 192f, 172f, 148f, 38f, 18f, 4f, 338f, 272f, 240f
    )

    fun extractForApp(packageName: String, sourceBitmap: Bitmap?): AppAccentColors {
        val dominantHue = sourceBitmap?.let { findDominantHue(it) }
            ?: fallbackHueForPackage(packageName)
        return buildHarmonicPalette(dominantHue)
    }

    internal fun buildHarmonicPalette(hue: Float): AppAccentColors {
        val h = ((hue % 360f) + 360f) % 360f
        val companionHue = (h + 36f) % 360f
        val deepHue = (h + 16f) % 360f

        return AppAccentColors(
            jewelDark = hslToColor(h, 0.72f, 0.67f),
            jewelLight = hslToColor(h, 0.72f, 0.42f),
            stainedStart = hslToColor(h, 0.64f, 0.46f),
            stainedEnd = hslToColor(deepHue, 0.68f, 0.31f),
            duotoneStart = hslToColor(h, 0.86f, 0.64f),
            duotoneEnd = hslToColor(companionHue, 0.88f, 0.58f)
        )
    }

    internal fun fallbackHueForPackage(packageName: String): Float {
        val lower = packageName.lowercase()
        return when {
            lower.contains("camera") -> 258f
            lower.contains("messag") || lower.contains("sms") || lower.contains("signal") -> 196f
            lower.contains("whatsapp") || lower.contains("spotify") || lower.contains("music") -> 148f
            lower.contains("calendar") || lower.contains("youtube") || lower.contains("gmail") -> 8f
            lower.contains("note") || lower.contains("keep") -> 40f
            lower.contains("browser") || lower.contains("chrome") -> 174f
            lower.contains("maps") || lower.contains("phone") || lower.contains("dialer") -> 212f
            lower.contains("settings") -> 22f
            else -> curatedHues[abs(packageName.hashCode()) % curatedHues.size]
        }
    }

    private fun findDominantHue(bitmap: Bitmap): Float? {
        val step = max(1, min(bitmap.width, bitmap.height) / 24)
        val hueBuckets = FloatArray(36) // 10-degree buckets
        var totalChromaticWeight = 0f

        var y = 0
        while (y < bitmap.height) {
            var x = 0
            while (x < bitmap.width) {
                val p = bitmap.getPixel(x, y)
                val a = (p ushr 24) and 0xFF
                if (a > 120) {
                    val r = ((p shr 16) and 0xFF) / 255f
                    val g = ((p shr 8) and 0xFF) / 255f
                    val b = (p and 0xFF) / 255f
                    val cMax = max(r, max(g, b))
                    val cMin = min(r, min(g, b))
                    val delta = cMax - cMin
                    val lum = (cMax + cMin) / 2f
                    val sat = if (delta < 0.001f) 0f else delta / (1f - abs(2f * lum - 1f))

                    // Only count genuinely chromatic pixels (skip white/gray/black backgrounds)
                    if (sat > 0.24f && lum in 0.14f..0.86f) {
                        var hue = when (cMax) {
                            r -> 60f * (((g - b) / delta) % 6f)
                            g -> 60f * (((b - r) / delta) + 2f)
                            else -> 60f * (((r - g) / delta) + 4f)
                        }
                        if (hue < 0f) hue += 360f
                        val bucket = ((hue / 10f).toInt()).coerceIn(0, 35)
                        val weight = sat * (a / 255f)
                        hueBuckets[bucket] += weight
                        totalChromaticWeight += weight
                    }
                }
                x += step
            }
            y += step
        }

        if (totalChromaticWeight < 1.5f) return null

        var bestBucket = 0
        var bestWeight = -1f
        for (i in hueBuckets.indices) {
            if (hueBuckets[i] > bestWeight) {
                bestWeight = hueBuckets[i]
                bestBucket = i
            }
        }
        return bestBucket * 10f + 5f
    }

    internal fun hslToColor(h: Float, s: Float, l: Float): Color {
        val c = (1f - abs(2f * l - 1f)) * s
        val x = c * (1f - abs(((h / 60f) % 2f) - 1f))
        val m = l - c / 2f
        val (r1, g1, b1) = when {
            h < 60f -> Triple(c, x, 0f)
            h < 120f -> Triple(x, c, 0f)
            h < 180f -> Triple(0f, c, x)
            h < 240f -> Triple(0f, x, c)
            h < 300f -> Triple(x, 0f, c)
            else -> Triple(c, 0f, x)
        }
        return Color(
            red = (r1 + m).coerceIn(0f, 1f),
            green = (g1 + m).coerceIn(0f, 1f),
            blue = (b1 + m).coerceIn(0f, 1f),
            alpha = 1f
        )
    }
}
