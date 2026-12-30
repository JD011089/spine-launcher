package com.spinelauncher.data

import android.app.WallpaperColors
import android.graphics.BitmapFactory
import java.io.File
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

data class WallpaperMoodAnalysis(
    val clockStyle: ClockStyle,
    val t9ThemeStyle: T9ThemeStyle,
    val moodLabel: String,
    val accentArgb: Int? = null
)

/**
 * 100% on-device, zero-permission wallpaper analyzer that inspects either Android's
 * [WallpaperColors] (for any System Wallpaper) or a downscaled thumbnail of a user's
 * custom photo wallpaper, and selects the best-matching Living Clock World & T9 Theme.
 */
object WallpaperMoodAnalyzer {

    fun analyzeSystemWallpaperColors(colors: WallpaperColors?): WallpaperMoodAnalysis? {
        if (colors == null) return null
        val primary = colors.primaryColor.toArgb()
        val secondary = colors.secondaryColor?.toArgb()
        val tertiary = colors.tertiaryColor?.toArgb()
        val supportsDarkText = (colors.colorHints and WallpaperColors.HINT_SUPPORTS_DARK_TEXT) != 0
        val spread = computeHueSpread(listOfNotNull(primary, secondary, tertiary))
        return analyzeColors(
            primaryArgb = primary,
            secondaryArgb = secondary,
            tertiaryArgb = tertiary,
            supportsDarkText = supportsDarkText,
            skyContrast = 0f,
            hueSpreadDeg = spread
        )
    }

    /**
     * Fast (<3ms) pixel-level thumbnail analysis for user-picked custom photo wallpapers.
     */
    fun analyzePhotoFile(file: File): WallpaperMoodAnalysis? {
        if (!file.exists() || !file.isFile) return null
        return runCatching {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(file.absolutePath, bounds)
            val maxDim = max(bounds.outWidth, bounds.outHeight).coerceAtLeast(1)
            var sample = 1
            while (maxDim / (sample * 2) >= 64) sample *= 2
            val opts = BitmapFactory.Options().apply { inSampleSize = sample }
            val bmp = BitmapFactory.decodeFile(file.absolutePath, opts) ?: return null
            try {
                val w = bmp.width
                val h = bmp.height
                if (w <= 0 || h <= 0) return null
                val pixels = IntArray(w * h)
                bmp.getPixels(pixels, 0, w, 0, 0, w, h)

                // 12 hue buckets (30° each) + average luminance in top vs bottom third
                val hueCounts = IntArray(12)
                val hueR = LongArray(12)
                val hueG = LongArray(12)
                val hueB = LongArray(12)
                var totalR = 0L
                var totalG = 0L
                var totalB = 0L
                var satCount = 0
                var topLumaSum = 0.0
                var topCount = 0
                var botLumaSum = 0.0
                var botCount = 0
                val hsv = FloatArray(3)

                for (y in 0 until h) {
                    for (x in 0 until w) {
                        val px = pixels[y * w + x]
                        val r = (px shr 16) and 0xFF
                        val g = (px shr 8) and 0xFF
                        val b = px and 0xFF
                        totalR += r
                        totalG += g
                        totalB += b
                        val luma = (0.299 * r + 0.587 * g + 0.114 * b) / 255.0
                        if (y < h / 3) {
                            topLumaSum += luma; topCount++
                        } else if (y > (h * 2) / 3) {
                            botLumaSum += luma; botCount++
                        }
                        rgbToHsvPure(r, g, b, hsv)
                        if (hsv[1] >= 0.22f && hsv[2] >= 0.15f) {
                            val bucket = ((hsv[0] / 30f).toInt()).coerceIn(0, 11)
                            hueCounts[bucket]++
                            hueR[bucket] += r
                            hueG[bucket] += g
                            hueB[bucket] += b
                            satCount++
                        }
                    }
                }

                val n = (w * h).coerceAtLeast(1)
                val avgR = (totalR / n).toInt()
                val avgG = (totalG / n).toInt()
                val avgB = (totalB / n).toInt()
                val avgLuma = (0.299 * avgR + 0.587 * avgG + 0.114 * avgB) / 255.0
                val topLuma = if (topCount > 0) topLumaSum / topCount else avgLuma
                val botLuma = if (botCount > 0) botLumaSum / botCount else avgLuma
                val skyContrast = (topLuma - botLuma).toFloat()

                val rankedBuckets = (0 until 12)
                    .filter { hueCounts[it] > 0 }
                    .sortedByDescending { hueCounts[it] }

                fun bucketArgb(idx: Int): Int {
                    val cnt = hueCounts[idx].coerceAtLeast(1)
                    val rr = (hueR[idx] / cnt).toInt().coerceIn(0, 255)
                    val gg = (hueG[idx] / cnt).toInt().coerceIn(0, 255)
                    val bb = (hueB[idx] / cnt).toInt().coerceIn(0, 255)
                    return (0xFF shl 24) or (rr shl 16) or (gg shl 8) or bb
                }

                val avgArgb = (0xFF shl 24) or (avgR shl 16) or (avgG shl 8) or avgB
                val primary = if (satCount > n / 12 && rankedBuckets.isNotEmpty()) bucketArgb(rankedBuckets[0]) else avgArgb
                val secondary = rankedBuckets.getOrNull(1)?.takeIf { hueCounts[it] > n / 24 }?.let(::bucketArgb)
                val tertiary = rankedBuckets.getOrNull(2)?.takeIf { hueCounts[it] > n / 32 }?.let(::bucketArgb)

                // Distinct vibrant hue spread across top buckets
                val distinctVibrantBuckets = rankedBuckets.count { hueCounts[it] > n / 20 }
                val hueSpread = if (distinctVibrantBuckets >= 3) 140f else computeHueSpread(listOfNotNull(primary, secondary, tertiary))

                analyzeColors(
                    primaryArgb = primary,
                    secondaryArgb = secondary,
                    tertiaryArgb = tertiary,
                    supportsDarkText = avgLuma >= 0.62,
                    skyContrast = skyContrast,
                    hueSpreadDeg = hueSpread
                )
            } finally {
                bmp.recycle()
            }
        }.getOrNull()
    }

    /**
     * Pure JVM-testable HSV mood classifier mapping any wallpaper palette to the best
     * Spine Living Clock World & T9 Theme.
     */
    fun analyzeColors(
        primaryArgb: Int,
        secondaryArgb: Int? = null,
        tertiaryArgb: Int? = null,
        supportsDarkText: Boolean = false,
        skyContrast: Float = 0f,
        hueSpreadDeg: Float = 0f
    ): WallpaperMoodAnalysis {
        val pHsv = argbToHsv(primaryArgb)
        val sHsv = secondaryArgb?.let(::argbToHsv)
        val tHsv = tertiaryArgb?.let(::argbToHsv)

        val hue = pHsv[0] // 0..360
        val sat = pHsv[1] // 0..1
        val value = pHsv[2] // 0..1

        val allHsv = listOfNotNull(pHsv, sHsv, tHsv)
        val maxSat = allHsv.maxOf { it[1] }
        val vividCount = allHsv.count { it[1] >= 0.58f && it[2] >= 0.45f }

        // 1. Playful high-saturation multicolor wallpapers -> Brickcraft 3D
        if (hueSpreadDeg >= 105f && vividCount >= 2 && maxSat >= 0.68f && value >= 0.35f) {
            return WallpaperMoodAnalysis(
                clockStyle = ClockStyle.BRICKCRAFT_3D,
                t9ThemeStyle = T9ThemeStyle.BRICKCRAFT_3D,
                moodLabel = "Vivid Multicolor",
                accentArgb = primaryArgb
            )
        }

        // 2. Fiery sunset, amber, orange, crimson, volcanic -> Solar Eclipse
        val isFieryPrimary = sat >= 0.42f && (hue <= 36f || hue >= 342f) && value in 0.22f..0.95f
        val isFierySecondary = sHsv != null && sHsv[1] >= 0.55f && (sHsv[0] <= 34f || sHsv[0] >= 345f) && value < 0.45f
        if (isFieryPrimary || isFierySecondary) {
            return WallpaperMoodAnalysis(
                clockStyle = ClockStyle.SOLAR_CHRONO,
                t9ThemeStyle = T9ThemeStyle.SOLAR_ECLIPSE,
                moodLabel = "Warm Sunset",
                accentArgb = primaryArgb
            )
        }

        // 3. Emerald, teal, jade, or cosmic violet night skies -> Aurora Mask
        val isAuroraHue = (hue in 115f..188f && sat >= 0.30f) ||
            (hue in 252f..302f && sat >= 0.34f && !supportsDarkText)
        if (isAuroraHue) {
            return WallpaperMoodAnalysis(
                clockStyle = ClockStyle.AURORA_MASK,
                t9ThemeStyle = T9ThemeStyle.VOLUMETRIC_AURORA,
                moodLabel = "Aurora & Cosmic",
                accentArgb = primaryArgb
            )
        }

        // 4. Warm ivory, cream, gold, sandstone, sepia, or soft sakura blush -> Kintsugi Seal
        val isWarmGoldOrCream = (hue in 32f..62f && sat in 0.14f..0.68f && value >= 0.48f) ||
            (hue in 312f..352f && sat in 0.12f..0.48f && value >= 0.60f) ||
            (supportsDarkText && sat < 0.22f && hue in 20f..65f)
        if (isWarmGoldOrCream) {
            return WallpaperMoodAnalysis(
                clockStyle = ClockStyle.KINTSUGI_SEAL,
                t9ThemeStyle = T9ThemeStyle.KINTSUGI_GOLD,
                moodLabel = "Warm Porcelain & Gold",
                accentArgb = primaryArgb
            )
        }

        // 5. Cool sky-blue, ocean cyan, icy frost, or bright lavender -> Glass Capsules
        val isCoolGlass = (hue in 188f..252f && sat >= 0.26f && (value >= 0.36f || supportsDarkText)) ||
            (supportsDarkText && hue in 180f..280f)
        if (isCoolGlass) {
            return WallpaperMoodAnalysis(
                clockStyle = ClockStyle.GLASS_CAPSULES,
                t9ThemeStyle = T9ThemeStyle.LIQUID_PRISM,
                moodLabel = "Cool Prism & Sky",
                accentArgb = primaryArgb
            )
        }

        // 6. Dark moody, monochrome, charcoal, slate, or mountain horizon landscapes -> Molten Split
        val label = if (skyContrast >= 0.16f) "Mountain Horizon" else "Dark Minimal"
        return WallpaperMoodAnalysis(
            clockStyle = ClockStyle.MOLTEN_SPLIT,
            t9ThemeStyle = T9ThemeStyle.OBSIDIAN_SILK,
            moodLabel = label,
            accentArgb = primaryArgb
        )
    }

    private fun computeHueSpread(colors: List<Int>): Float {
        val hues = colors.map(::argbToHsv).filter { it[1] >= 0.25f }.map { it[0] }
        if (hues.size < 2) return 0f
        var maxDist = 0f
        for (i in hues.indices) {
            for (j in i + 1 until hues.size) {
                val diff = abs(hues[i] - hues[j])
                val circular = min(diff, 360f - diff)
                if (circular > maxDist) maxDist = circular
            }
        }
        return maxDist
    }

    private fun argbToHsv(argb: Int): FloatArray {
        val out = FloatArray(3)
        rgbToHsvPure((argb shr 16) and 0xFF, (argb shr 8) and 0xFF, argb and 0xFF, out)
        return out
    }

    private fun rgbToHsvPure(rInt: Int, gInt: Int, bInt: Int, out: FloatArray) {
        val r = rInt / 255f
        val g = gInt / 255f
        val b = bInt / 255f
        val cMax = max(r, max(g, b))
        val cMin = min(r, min(g, b))
        val delta = cMax - cMin

        val h = when {
            delta < 1e-5f -> 0f
            cMax == r -> 60f * (((g - b) / delta) % 6f)
            cMax == g -> 60f * (((b - r) / delta) + 2f)
            else -> 60f * (((r - g) / delta) + 4f)
        }.let { if (it < 0f) it + 360f else it }

        val s = if (cMax < 1e-5f) 0f else delta / cMax
        out[0] = h
        out[1] = s
        out[2] = cMax
    }
}
