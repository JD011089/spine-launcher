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
        val bitmap = renderBitmap(wallpaper, isLight, width, height)
        try {
            val flags = resolveWallpaperFlags(target)
            wm.setBitmap(bitmap, null, true, flags)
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
