package com.spinelauncher.data

import android.app.WallpaperManager
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.Shader
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * Renders any built-in [StudioWallpaper] to a high-resolution native Android [Bitmap]
 * (matching [com.spinelauncher.ui.theme.SpineArchitecturalBackdrop] pixel-for-pixel) and
 * applies it directly to Android's [WallpaperManager] (Home Screen, Lock Screen, or Both).
 *
 * Syncing Spine Studio wallpapers into Android's real system wallpaper eliminates the
 * system/lock-screen wallpaper flash that otherwise occurs during Android's swipe-up-to-home
 * gesture animation.
 */
object StudioWallpaperManager {

    const val FLAG_HOME_SYSTEM = WallpaperManager.FLAG_SYSTEM
    const val FLAG_LOCK_SCREEN = WallpaperManager.FLAG_LOCK
    const val FLAG_HOME_AND_LOCK = WallpaperManager.FLAG_SYSTEM or WallpaperManager.FLAG_LOCK

    fun resolveWallpaperFlags(target: StudioWallpaperTarget): Int = when (target) {
        StudioWallpaperTarget.HOME_ONLY -> FLAG_HOME_SYSTEM
        StudioWallpaperTarget.LOCK_ONLY -> FLAG_LOCK_SCREEN
        StudioWallpaperTarget.BOTH -> FLAG_HOME_AND_LOCK
    }

    /**
     * Computes a crisp, memory-safe portrait render resolution based on display dimensions.
     */
    fun computeRenderSize(displayWidthPx: Int, displayHeightPx: Int): Pair<Int, Int> {
        val rawW = displayWidthPx.coerceAtLeast(360)
        val rawH = displayHeightPx.coerceAtLeast(640)
        val w = min(rawW, rawH)
        val h = max(rawW, rawH)
        val maxDim = 2560f
        val scale = if (h > maxDim) maxDim / h.toFloat() else 1f
        return (w * scale).roundToInt().coerceAtLeast(360) to
            (h * scale).roundToInt().coerceAtLeast(640)
    }

    private fun studioWallpaperDrawableRes(wallpaper: StudioWallpaper, isLight: Boolean): Int? = when (wallpaper) {
        StudioWallpaper.OBSIDIAN_PEAKS -> if (isLight) com.spinelauncher.R.drawable.wp_obsidian_peaks_light else com.spinelauncher.R.drawable.wp_obsidian_peaks_dark
        StudioWallpaper.KINTSUGI_PORCELAIN -> if (isLight) com.spinelauncher.R.drawable.wp_kintsugi_porcelain_light else com.spinelauncher.R.drawable.wp_kintsugi_porcelain_dark
        StudioWallpaper.GLASS_AURA -> if (isLight) com.spinelauncher.R.drawable.wp_glass_aura_light else com.spinelauncher.R.drawable.wp_glass_aura_dark
        StudioWallpaper.BRICKCRAFT_CITY -> if (isLight) com.spinelauncher.R.drawable.wp_brickcraft_city_light else com.spinelauncher.R.drawable.wp_brickcraft_city_dark
        StudioWallpaper.BOTANICAL_TERRARIUM -> if (isLight) com.spinelauncher.R.drawable.wp_botanical_terrarium_light else com.spinelauncher.R.drawable.wp_botanical_terrarium_dark
        StudioWallpaper.ANALOG_SYNTH -> if (isLight) com.spinelauncher.R.drawable.wp_analog_synth_light else com.spinelauncher.R.drawable.wp_analog_synth_dark
        StudioWallpaper.CELESTIAL_STAINED -> if (isLight) com.spinelauncher.R.drawable.wp_celestial_stained_light else com.spinelauncher.R.drawable.wp_celestial_stained_dark
        StudioWallpaper.NEBULA_AURORA -> if (isLight) com.spinelauncher.R.drawable.wp_nebula_aurora_light else com.spinelauncher.R.drawable.wp_nebula_aurora_dark
        StudioWallpaper.EMERALD_GLASS -> if (isLight) com.spinelauncher.R.drawable.wp_emerald_glass_light else com.spinelauncher.R.drawable.wp_emerald_glass_dark
        else -> null
    }

    private fun decodeCenterCroppedDrawable(context: Context, resId: Int, width: Int, height: Int): Bitmap? {
        val raw = android.graphics.BitmapFactory.decodeResource(context.resources, resId) ?: return null
        return try {
            val out = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(out)
            val scale = max(width.toFloat() / raw.width.toFloat(), height.toFloat() / raw.height.toFloat())
            val dx = (width - raw.width * scale) / 2f
            val dy = (height - raw.height * scale) / 2f
            val matrix = android.graphics.Matrix().apply {
                postScale(scale, scale)
                postTranslate(dx, dy)
            }
            val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
            canvas.drawBitmap(raw, matrix, paint)
            out
        } finally {
            if (!raw.isRecycled) raw.recycle()
        }
    }

    private const val SYNC_PREFS_NAME = "spine_wallpaper_sync"
    private const val KEY_LAST_SYNCED_STAMP = "last_synced_stamp"
    // Bump whenever built-in StudioWallpaper artwork changes so Android's WallpaperManager auto-refreshes
    private const val ARTWORK_REV = "v3"

    fun buildSyncStamp(wallpaper: StudioWallpaper, isLight: Boolean, target: StudioWallpaperTarget): String {
        val effectiveLight = if (wallpaper.alwaysLight) true else isLight
        return "$ARTWORK_REV:${wallpaper.name}:${if (effectiveLight) "L" else "D"}:${target.name}"
    }

    fun getLastSyncedStamp(context: Context): String? =
        context.getSharedPreferences(SYNC_PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_LAST_SYNCED_STAMP, null)

    private fun saveSyncedStamp(context: Context, stamp: String) {
        context.getSharedPreferences(SYNC_PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_LAST_SYNCED_STAMP, stamp)
            .apply()
    }

    suspend fun applyStudioWallpaper(
        context: Context,
        wallpaper: StudioWallpaper,
        isLight: Boolean,
        target: StudioWallpaperTarget
    ): Boolean = withContext(Dispatchers.IO) {
        val wm = WallpaperManager.getInstance(context)
        if (!wm.isWallpaperSupported || !wm.isSetWallpaperAllowed) {
            return@withContext false
        }
        val metrics = context.resources.displayMetrics
        val (width, height) = computeRenderSize(metrics.widthPixels, metrics.heightPixels)
        val effectiveLight = if (wallpaper.alwaysLight) true else isLight
        val drawableRes = studioWallpaperDrawableRes(wallpaper, effectiveLight)
        val bitmap = (drawableRes?.let { decodeCenterCroppedDrawable(context, it, width, height) })
            ?: renderBitmap(wallpaper, effectiveLight, width, height)
        try {
            val flags = resolveWallpaperFlags(target)
            wm.setBitmap(bitmap, null, true, flags)
            saveSyncedStamp(context, buildSyncStamp(wallpaper, effectiveLight, target))
            true
        } catch (_: Exception) {
            false
        } finally {
            if (!bitmap.isRecycled) {
                bitmap.recycle()
            }
        }
    }

    private fun customPhotoFile(context: Context, isDay: Boolean): java.io.File {
        val dir = java.io.File(context.filesDir, "spine_wallpapers").apply { mkdirs() }
        return java.io.File(dir, if (isDay) "day_wallpaper.jpg" else "night_wallpaper.jpg")
    }

    fun hasCustomPhotoWallpaper(context: Context, isDay: Boolean): Boolean {
        val f = customPhotoFile(context, isDay)
        return f.exists() && f.length() > 0L
    }

    fun analyzeCustomPhotoWallpaper(context: Context, isDay: Boolean): WallpaperMoodAnalysis? {
        val f = customPhotoFile(context, isDay)
        if (!f.exists() || f.length() <= 0L) return null
        return WallpaperMoodAnalyzer.analyzePhotoFile(f)
    }

    suspend fun saveCustomPhotoWallpaper(
        context: Context,
        uri: android.net.Uri,
        isDay: Boolean
    ): Boolean = withContext(Dispatchers.IO) {
        runCatching {
            val metrics = context.resources.displayMetrics
            val (reqW, reqH) = computeRenderSize(metrics.widthPixels, metrics.heightPixels)

            val bounds = android.graphics.BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(uri)?.use {
                android.graphics.BitmapFactory.decodeStream(it, null, bounds)
            }
            var sampleSize = 1
            while ((bounds.outWidth / sampleSize) > reqW * 2 && (bounds.outHeight / sampleSize) > reqH * 2) {
                sampleSize *= 2
            }
            val opts = android.graphics.BitmapFactory.Options().apply { inSampleSize = sampleSize }
            val decoded = context.contentResolver.openInputStream(uri)?.use {
                android.graphics.BitmapFactory.decodeStream(it, null, opts)
            } ?: return@runCatching false

            val outFile = customPhotoFile(context, isDay)
            java.io.FileOutputStream(outFile).use { fos ->
                decoded.compress(Bitmap.CompressFormat.JPEG, 92, fos)
            }
            if (!decoded.isRecycled) decoded.recycle()
            true
        }.getOrDefault(false)
    }

    suspend fun applyCustomPhotoWallpaper(
        context: Context,
        isDay: Boolean,
        target: StudioWallpaperTarget
    ): Boolean = withContext(Dispatchers.IO) {
        val file = customPhotoFile(context, isDay)
        if (!file.exists()) return@withContext false
        val wm = WallpaperManager.getInstance(context)
        if (!wm.isWallpaperSupported || !wm.isSetWallpaperAllowed) return@withContext false
        val bitmap = android.graphics.BitmapFactory.decodeFile(file.absolutePath) ?: return@withContext false
        try {
            wm.setBitmap(bitmap, null, true, resolveWallpaperFlags(target))
            true
        } catch (_: Exception) {
            false
        } finally {
            if (!bitmap.isRecycled) bitmap.recycle()
        }
    }

    internal fun renderBitmap(
        wallpaper: StudioWallpaper,
        isLight: Boolean,
        width: Int,
        height: Int
    ): Bitmap {
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val w = width.toFloat()
        val h = height.toFloat()

        val effectiveLight = if (wallpaper.alwaysLight) true else isLight
        when (wallpaper) {
            StudioWallpaper.LIVE_LIQUID_SILK -> drawObsidianPeaks(canvas, w, h, effectiveLight)
            StudioWallpaper.LIVE_VOLUMETRIC_AURORA -> drawDeepAurora(canvas, w, h, effectiveLight)
            StudioWallpaper.LIVE_LIQUID_GLASS -> drawNebulaAurora(canvas, w, h, effectiveLight)
            StudioWallpaper.LIVE_SOLAR_ECLIPSE -> drawAmberHorizon(canvas, w, h, effectiveLight)
            StudioWallpaper.OBSIDIAN_PEAKS -> drawObsidianPeaks(canvas, w, h, effectiveLight)
            StudioWallpaper.KINTSUGI_PORCELAIN -> drawObsidianPeaks(canvas, w, h, effectiveLight)
            StudioWallpaper.GLASS_AURA -> drawNebulaAurora(canvas, w, h, effectiveLight)
            StudioWallpaper.BRICKCRAFT_CITY -> drawSkyCeramic(canvas, w, h)
            StudioWallpaper.BOTANICAL_TERRARIUM -> drawBotanicalMist(canvas, w, h, effectiveLight)
            StudioWallpaper.ANALOG_SYNTH -> drawObsidianRidge(canvas, w, h, effectiveLight)
            StudioWallpaper.CELESTIAL_STAINED -> drawDeepAurora(canvas, w, h, effectiveLight)
            StudioWallpaper.NEBULA_AURORA -> drawNebulaAurora(canvas, w, h, effectiveLight)
            StudioWallpaper.EMERALD_GLASS -> drawEmeraldGlass(canvas, w, h, effectiveLight)
            StudioWallpaper.SUNLIT_ATRIUM -> drawSunlitAtrium(canvas, w, h, effectiveLight)
            StudioWallpaper.OBSIDIAN_RIDGE -> drawObsidianRidge(canvas, w, h, effectiveLight)
            StudioWallpaper.BOTANICAL_MIST -> drawBotanicalMist(canvas, w, h, effectiveLight)
            StudioWallpaper.AMBER_HORIZON -> drawAmberHorizon(canvas, w, h, effectiveLight)
            StudioWallpaper.MONOLITH_LINEN -> drawMonolithLinen(canvas, w, h, effectiveLight)
            StudioWallpaper.DEEP_AURORA -> drawDeepAurora(canvas, w, h, effectiveLight)
            StudioWallpaper.PORCELAIN_DAWN -> drawPorcelainDawn(canvas, w, h)
            StudioWallpaper.SKY_CERAMIC -> drawSkyCeramic(canvas, w, h)
            StudioWallpaper.SAGE_TERRACE -> drawSageTerrace(canvas, w, h)
            StudioWallpaper.SANDSTONE_MIST -> drawSandstoneMist(canvas, w, h)
        }
        return bitmap
    }

    private fun drawSunlitAtrium(canvas: Canvas, w: Float, h: Float, isLight: Boolean) {
        val colors = if (isLight) {
            intArrayOf(0xFFEAE7DF.toInt(), 0xFFDAD6CC.toInt(), 0xFFCCC7BA.toInt())
        } else {
            intArrayOf(0xFF1E2D26.toInt(), 0xFF131D19.toInt(), 0xFF0C1310.toInt())
        }
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                w * 0.85f, 0f, 0f, h,
                colors,
                floatArrayOf(0f, 0.5f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, w, h, bgPaint)

        val beamColor = if (isLight) 0x55FFFDF7.toInt() else 0x16A4C6B2.toInt()
        val shadowColor = if (isLight) 0x1E5E584C.toInt() else 0x44000000.toInt()

        canvas.save()
        canvas.rotate(-16f, w * 0.65f, h * 0.35f)
        val paneW = w * 0.34f
        val paneH = h * 0.24f
        val gap = w * 0.055f
        val startX = w * 0.24f
        val startY = h * 0.08f
        val beamPaint = Paint(Paint.ANTI_ALIAS_FLAG)
        for (row in 0..1) {
            for (col in 0..1) {
                val x = startX + col * (paneW + gap)
                val y = startY + row * (paneH + gap)
                beamPaint.shader = RadialGradient(
                    x + paneW / 2f,
                    y + paneH / 2f,
                    (paneW * 0.95f).coerceAtLeast(1f),
                    beamColor,
                    0x00000000,
                    Shader.TileMode.CLAMP
                )
                canvas.drawRect(x, y, x + paneW, y + paneH, beamPaint)
            }
        }
        val shadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = shadowColor }
        canvas.drawRect(
            startX + paneW + gap * 0.15f,
            -h * 0.2f,
            startX + paneW + gap * 0.85f,
            h * 1.2f,
            shadowPaint
        )
        canvas.drawRect(
            -w * 0.2f,
            startY + paneH + gap * 0.15f,
            w * 1.2f,
            startY + paneH + gap * 0.85f,
            shadowPaint
        )
        canvas.restore()
    }

    private fun drawObsidianRidge(canvas: Canvas, w: Float, h: Float, isLight: Boolean) {
        val sky = if (isLight) {
            intArrayOf(0xFFE6ECEE.toInt(), 0xFFD5E0E4.toInt(), 0xFFC3D0D6.toInt())
        } else {
            intArrayOf(0xFF17222B.toInt(), 0xFF101820.toInt(), 0xFF0A0F14.toInt())
        }
        drawVerticalGradient(canvas, w, h, sky)

        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
        paint.color = if (isLight) 0xFFB3C3CB.toInt() else 0xFF1B2A35.toInt()
        canvas.drawPath(
            Path().apply {
                moveTo(0f, h * 0.62f)
                cubicTo(w * 0.28f, h * 0.50f, w * 0.58f, h * 0.66f, w, h * 0.55f)
                lineTo(w, h)
                lineTo(0f, h)
                close()
            },
            paint
        )
        paint.color = if (isLight) 0xFF99AEB8.toInt() else 0xFF121D26.toInt()
        canvas.drawPath(
            Path().apply {
                moveTo(0f, h * 0.72f)
                cubicTo(w * 0.35f, h * 0.64f, w * 0.70f, h * 0.76f, w, h * 0.67f)
                lineTo(w, h)
                lineTo(0f, h)
                close()
            },
            paint
        )
        paint.color = if (isLight) 0xFF839BA7.toInt() else 0xFF0B1218.toInt()
        canvas.drawPath(
            Path().apply {
                moveTo(0f, h * 0.84f)
                cubicTo(w * 0.42f, h * 0.78f, w * 0.74f, h * 0.87f, w, h * 0.80f)
                lineTo(w, h)
                lineTo(0f, h)
                close()
            },
            paint
        )
    }

    private fun drawBotanicalMist(canvas: Canvas, w: Float, h: Float, isLight: Boolean) {
        val bg = if (isLight) {
            intArrayOf(0xFFECEFE9.toInt(), 0xFFDFE6DC.toInt(), 0xFFD2DDD0.toInt())
        } else {
            intArrayOf(0xFF13221A.toInt(), 0xFF0E1913.toInt(), 0xFF080F0B.toInt())
        }
        drawVerticalGradient(canvas, w, h, bg)

        val orbA = if (isLight) 0x66A5C4AE.toInt() else 0x383E7B59.toInt()
        val orbB = if (isLight) 0x5584B094.toInt() else 0x2E2E6F5E.toInt()
        drawRadialOrb(canvas, w * 0.82f, h * 0.22f, w * 0.72f, orbA)
        drawRadialOrb(canvas, w * 0.18f, h * 0.62f, w * 0.82f, orbB)
    }

    private fun drawAmberHorizon(canvas: Canvas, w: Float, h: Float, isLight: Boolean) {
        val bg = if (isLight) {
            intArrayOf(0xFFF4ECE3.toInt(), 0xFFECDEC9.toInt(), 0xFFDFCBB0.toInt())
        } else {
            intArrayOf(0xFF211812.toInt(), 0xFF16110E.toInt(), 0xFF0D0A09.toInt())
        }
        drawVerticalGradient(canvas, w, h, bg)
        val glow = if (isLight) 0x66E5A363.toInt() else 0x3DF59E0B.toInt()
        drawRadialOrb(canvas, w * 0.50f, h * 0.42f, w * 0.85f, glow)
    }

    private fun drawMonolithLinen(canvas: Canvas, w: Float, h: Float, isLight: Boolean) {
        val bg = if (isLight) {
            intArrayOf(0xFFF0EEE9.toInt(), 0xFFE5E1D9.toInt())
        } else {
            intArrayOf(0xFF1C1E1F.toInt(), 0xFF101213.toInt())
        }
        drawVerticalGradient(canvas, w, h, bg)
        val bandA = if (isLight) 0x20000000 else 0x14FFFFFF
        val bandB = if (isLight) 0x40FFFFFF else 0x2E000000
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        p.color = bandA
        canvas.drawRect(w * 0.18f, 0f, w * 0.42f, h, p)
        p.color = bandB
        canvas.drawRect(w * 0.56f, 0f, w * 0.84f, h, p)
    }

    private fun drawDeepAurora(canvas: Canvas, w: Float, h: Float, isLight: Boolean) {
        val bg = if (isLight) {
            intArrayOf(0xFFE7EFF7.toInt(), 0xFFDCE7F2.toInt(), 0xFFD2E2EC.toInt())
        } else {
            intArrayOf(0xFF0D1824.toInt(), 0xFF0B141D.toInt(), 0xFF070D14.toInt())
        }
        drawVerticalGradient(canvas, w, h, bg)
        val ribbonA = if (isLight) 0x5260A5FA.toInt() else 0x4238BDF8.toInt()
        val ribbonB = if (isLight) 0x4434D399.toInt() else 0x3634D399.toInt()
        drawRadialOrb(canvas, w * 0.25f, h * 0.28f, w * 0.85f, ribbonA)
        drawRadialOrb(canvas, w * 0.78f, h * 0.70f, w * 0.80f, ribbonB)
    }

    private fun drawPorcelainDawn(canvas: Canvas, w: Float, h: Float) {
        drawVerticalGradient(
            canvas, w, h,
            intArrayOf(0xFFFFF8F0.toInt(), 0xFFFBE9D7.toInt(), 0xFFF3DAC6.toInt())
        )
        drawRadialOrb(canvas, w * 0.76f, h * 0.24f, w * 0.82f, 0x70FDBA74.toInt())
        drawRadialOrb(canvas, w * 0.20f, h * 0.72f, w * 0.78f, 0x55FDA4AF.toInt())
    }

    private fun drawSkyCeramic(canvas: Canvas, w: Float, h: Float) {
        drawVerticalGradient(
            canvas, w, h,
            intArrayOf(0xFFF4F9FF.toInt(), 0xFFE3F0FC.toInt(), 0xFFD2E5F8.toInt())
        )
        drawRadialOrb(canvas, w * 0.24f, h * 0.22f, w * 0.84f, 0x667DD3FC.toInt())
        drawRadialOrb(canvas, w * 0.82f, h * 0.68f, w * 0.78f, 0x52A5B4FC.toInt())
    }

    private fun drawSageTerrace(canvas: Canvas, w: Float, h: Float) {
        drawVerticalGradient(
            canvas, w, h,
            intArrayOf(0xFFF6FAF5.toInt(), 0xFFE7F1E7.toInt(), 0xFFD7E7D9.toInt())
        )
        drawRadialOrb(canvas, w * 0.78f, h * 0.26f, w * 0.76f, 0x6286EFAC.toInt())
        drawRadialOrb(canvas, w * 0.18f, h * 0.70f, w * 0.82f, 0x4E5EEAD4.toInt())
    }

    private fun drawSandstoneMist(canvas: Canvas, w: Float, h: Float) {
        drawVerticalGradient(
            canvas, w, h,
            intArrayOf(0xFFFAF7F2.toInt(), 0xFFF0E9DE.toInt(), 0xFFE5DBCD.toInt())
        )
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        p.color = 0x45FFFFFF
        canvas.drawRect(w * 0.14f, 0f, w * 0.42f, h, p)
        p.color = 0x188C7A62
        canvas.drawRect(w * 0.56f, 0f, w * 0.82f, h, p)
        drawRadialOrb(canvas, w * 0.52f, h * 0.30f, w * 0.78f, 0x52FDE68A.toInt())
    }

    private fun drawObsidianPeaks(canvas: Canvas, w: Float, h: Float, isLight: Boolean) {
        val sky = if (isLight) {
            intArrayOf(0xFFE7F0F2.toInt(), 0xFFD5E4E7.toInt(), 0xFFC5D7DB.toInt(), 0xFF9EB4BC.toInt())
        } else {
            intArrayOf(0xFF0A1116.toInt(), 0xFF101C23.toInt(), 0xFF172730.toInt(), 0xFF070C10.toInt())
        }
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, 0f, h,
                sky,
                floatArrayOf(0f, 0.24f, 0.42f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, w, h, bgPaint)

        // Luminous horizon mist glow behind central peak
        val mistColor = if (isLight) 0x88FFFFFF.toInt() else 0x385EEAD4.toInt()
        drawRadialOrb(canvas, w * 0.50f, h * 0.29f, w * 0.72f, mistColor)

        // Subtle star glints in dark mode upper sky
        if (!isLight) {
            val starPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0x55CFEAE5.toInt() }
            val stars = arrayOf(
                0.14f to 0.08f, 0.28f to 0.06f, 0.42f to 0.11f, 0.66f to 0.07f,
                0.82f to 0.10f, 0.91f to 0.14f, 0.19f to 0.17f, 0.76f to 0.18f
            )
            for ((sx, sy) in stars) {
                canvas.drawCircle(w * sx, h * sy, w * 0.0024f, starPaint)
            }
        }

        // Far misty mountain silhouette range
        val farPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = if (isLight) 0xFFB4C8CE.toInt() else 0xFF1B2B33.toInt()
        }
        canvas.drawPath(
            Path().apply {
                moveTo(0f, h * 0.34f)
                lineTo(w * 0.12f, h * 0.305f)
                lineTo(w * 0.27f, h * 0.335f)
                lineTo(w * 0.44f, h * 0.285f)
                lineTo(w * 0.61f, h * 0.32f)
                lineTo(w * 0.78f, h * 0.292f)
                lineTo(w * 0.92f, h * 0.328f)
                lineTo(w, h * 0.305f)
                lineTo(w, h)
                lineTo(0f, h)
                close()
            },
            farPaint
        )

        // Hero faceted Obsidian Peak (center ridge rising to y=0.220)
        val heroPath = Path().apply {
            moveTo(0f, h * 0.40f)
            lineTo(w * 0.14f, h * 0.355f)
            lineTo(w * 0.30f, h * 0.305f)
            lineTo(w * 0.41f, h * 0.262f)
            lineTo(w * 0.495f, h * 0.220f)
            lineTo(w * 0.60f, h * 0.275f)
            lineTo(w * 0.75f, h * 0.335f)
            lineTo(w * 0.89f, h * 0.378f)
            lineTo(w, h * 0.42f)
            lineTo(w, h)
            lineTo(0f, h)
            close()
        }
        val heroFill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                w * 0.25f, h * 0.22f, w * 0.75f, h * 0.75f,
                if (isLight) intArrayOf(0xFF9EB6BE.toInt(), 0xFF7D99A3.toInt(), 0xFF66838E.toInt())
                else intArrayOf(0xFF1A2D34.toInt(), 0xFF0E1A20.toInt(), 0xFF070C10.toInt()),
                null,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawPath(heroPath, heroFill)

        // Right shadowed facet of hero peak
        val shadowFacet = Path().apply {
            moveTo(w * 0.495f, h * 0.220f)
            lineTo(w * 0.46f, h * 0.305f)
            lineTo(w * 0.50f, h * 0.40f)
            lineTo(w * 0.74f, h * 0.49f)
            lineTo(w, h * 0.42f)
            lineTo(w * 0.89f, h * 0.378f)
            lineTo(w * 0.75f, h * 0.335f)
            lineTo(w * 0.60f, h * 0.275f)
            close()
        }
        val facetPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = if (isLight) 0x3347646E.toInt() else 0x99060A0D.toInt()
        }
        canvas.drawPath(shadowFacet, facetPaint)

        // Overlapping lower ridges for crisp 3D depth layers
        val midRidge = Path().apply {
            moveTo(0f, h * 0.46f)
            lineTo(w * 0.22f, h * 0.388f)
            lineTo(w * 0.38f, h * 0.338f)
            lineTo(w * 0.51f, h * 0.418f)
            lineTo(w * 0.69f, h * 0.468f)
            lineTo(w, h * 0.53f)
            lineTo(w, h)
            lineTo(0f, h)
            close()
        }
        val midFill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, h * 0.34f, 0f, h * 0.86f,
                if (isLight) intArrayOf(0xFF8AA4AE.toInt(), 0xFF6B8893.toInt())
                else intArrayOf(0xFF14242A.toInt(), 0xFF070C10.toInt()),
                null,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawPath(midRidge, midFill)

        val frontRidge = Path().apply {
            moveTo(0f, h * 0.59f)
            lineTo(w * 0.18f, h * 0.528f)
            lineTo(w * 0.40f, h * 0.458f)
            lineTo(w * 0.58f, h * 0.420f)
            lineTo(w * 0.74f, h * 0.505f)
            lineTo(w, h * 0.61f)
            lineTo(w, h)
            lineTo(0f, h)
            close()
        }
        val frontFill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, h * 0.42f, 0f, h,
                if (isLight) intArrayOf(0xFF77949F.toInt(), 0xFF5D7A85.toInt())
                else intArrayOf(0xFF0F1B20.toInt(), 0xFF060A0D.toInt()),
                null,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawPath(frontRidge, frontFill)

        // Luminous glowing aqua-emerald rim strokes along the ridge crests
        val glowColor = if (isLight) 0xAAFFFFFF.toInt() else 0x523CE8C2.toInt()
        val coreColor = if (isLight) 0xDDF0FFFA.toInt() else 0xD86AF7D7.toInt()
        val rimPaths = listOf(
            Path().apply {
                moveTo(0f, h * 0.40f)
                lineTo(w * 0.14f, h * 0.355f)
                lineTo(w * 0.30f, h * 0.305f)
                lineTo(w * 0.41f, h * 0.262f)
                lineTo(w * 0.495f, h * 0.220f)
                lineTo(w * 0.60f, h * 0.275f)
                lineTo(w * 0.75f, h * 0.335f)
                lineTo(w * 0.89f, h * 0.378f)
                lineTo(w, h * 0.42f)
            },
            Path().apply {
                moveTo(0f, h * 0.46f)
                lineTo(w * 0.22f, h * 0.388f)
                lineTo(w * 0.38f, h * 0.338f)
                lineTo(w * 0.51f, h * 0.418f)
                lineTo(w * 0.69f, h * 0.468f)
            },
            Path().apply {
                moveTo(w * 0.18f, h * 0.528f)
                lineTo(w * 0.40f, h * 0.458f)
                lineTo(w * 0.58f, h * 0.420f)
                lineTo(w * 0.74f, h * 0.505f)
            }
        )
        val bloomPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            color = glowColor
            strokeWidth = w * 0.014f
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
        }
        val rimPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            color = coreColor
            strokeWidth = w * 0.0036f
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
        }
        for (rp in rimPaths) {
            canvas.drawPath(rp, bloomPaint)
            canvas.drawPath(rp, rimPaint)
        }
    }

    private fun drawNebulaAurora(canvas: Canvas, w: Float, h: Float, isLight: Boolean) {
        drawVerticalGradient(
            canvas, w, h,
            if (isLight) intArrayOf(0xFFEEF5FA.toInt(), 0xFFE2EEF7.toInt(), 0xFFEAE6F8.toInt())
            else intArrayOf(0xFF070C15.toInt(), 0xFF0B1424.toInt(), 0xFF101325.toInt(), 0xFF070912.toInt())
        )
        drawRadialOrb(canvas, w * 0.22f, h * 0.36f, w * 0.85f, if (isLight) 0x555EEAD4.toInt() else 0x452DD4BF.toInt())
        drawRadialOrb(canvas, w * 0.82f, h * 0.44f, w * 0.85f, if (isLight) 0x55C084FC.toInt() else 0x4CA855F7.toInt())

        val r1 = Path().apply {
            moveTo(-w * 0.1f, h * 0.30f)
            cubicTo(w * 0.28f, h * 0.48f, w * 0.62f, h * 0.44f, w * 1.1f, h * 0.26f)
        }
        val r2 = Path().apply {
            moveTo(-w * 0.1f, h * 0.64f)
            cubicTo(w * 0.24f, h * 0.44f, w * 0.66f, h * 0.50f, w * 1.1f, h * 0.66f)
        }
        val p1 = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = w * 0.12f
            strokeCap = Paint.Cap.ROUND
            shader = LinearGradient(0f, 0f, w, 0f, intArrayOf(0x002DD4BF, 0xAA38BDF8.toInt(), 0xBB818CF8.toInt(), 0x88C084FC.toInt()), null, Shader.TileMode.CLAMP)
        }
        val p2 = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = w * 0.10f
            strokeCap = Paint.Cap.ROUND
            shader = LinearGradient(0f, 0f, w, 0f, intArrayOf(0x6634D399.toInt(), 0x9938BDF8.toInt(), 0xAAA855F7.toInt(), 0x00EC4899), null, Shader.TileMode.CLAMP)
        }
        canvas.drawPath(r1, p1)
        canvas.drawPath(r2, p2)
    }

    private fun drawEmeraldGlass(canvas: Canvas, w: Float, h: Float, isLight: Boolean) {
        drawVerticalGradient(
            canvas, w, h,
            if (isLight) intArrayOf(0xFFE7F2EE.toInt(), 0xFFD2E6DF.toInt(), 0xFFBED8CF.toInt())
            else intArrayOf(0xFF142723.toInt(), 0xFF0E1D1B.toInt(), 0xFF0A1413.toInt(), 0xFF070F0E.toInt())
        )
        drawRadialOrb(canvas, w * 0.85f, h * 0.12f, w * 0.88f, if (isLight) 0x66FFFFFF.toInt() else 0x525EEAD4.toInt())
        drawRadialOrb(canvas, w * 0.14f, h * 0.46f, w * 0.48f, if (isLight) 0x44FFFFFF.toInt() else 0x285EEAD4.toInt())
        drawRadialOrb(canvas, w * 0.72f, h * 0.60f, w * 0.56f, if (isLight) 0x3899F6E4.toInt() else 0x222DD4BF.toInt())
        val rim = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = w * 0.004f
            color = if (isLight) 0x66FFFFFF.toInt() else 0x1AFFFFFF.toInt()
        }
        canvas.drawCircle(w * 0.14f, h * 0.46f, w * 0.41f, rim)
        canvas.drawCircle(w * 0.72f, h * 0.60f, w * 0.48f, rim)
    }

    private fun drawVerticalGradient(canvas: Canvas, w: Float, h: Float, colors: IntArray) {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(0f, 0f, 0f, h, colors, null, Shader.TileMode.CLAMP)
        }
        canvas.drawRect(0f, 0f, w, h, paint)
    }

    private fun drawRadialOrb(canvas: Canvas, cx: Float, cy: Float, radius: Float, color: Int) {
        val r = radius.coerceAtLeast(1f)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(cx, cy, r, color, 0x00000000, Shader.TileMode.CLAMP)
        }
        canvas.drawCircle(cx, cy, r, paint)
    }
}
