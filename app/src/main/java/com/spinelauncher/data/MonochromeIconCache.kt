package com.spinelauncher.data

import android.content.Context
import android.content.Intent
import android.content.pm.LauncherApps
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Paint
import android.graphics.PorterDuff
import android.graphics.PorterDuffColorFilter
import android.graphics.drawable.AdaptiveIconDrawable
import android.graphics.drawable.Drawable
import android.os.Build
import android.util.LruCache
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.abs
import kotlin.math.sqrt

/**
 * Cached GPU-ready icon assets for a single app:
 * - [whiteSilhouette]: pure white alpha mask tinted dynamically by Compose for Monochrome,
 *   Stained Glass (white), Jewel Rim (brand accent), or Vivid Duotone (diagonal gradient).
 * - [softMonochromeDark] / [softMonochromeLight]: desaturated tonal fallbacks.
 * - [accents]: harmonized jewel palette extracted from the app's real icon colors.
 */
data class IconAsset(
    val whiteSilhouette: ImageBitmap,
    val softMonochromeDark: ImageBitmap,
    val softMonochromeLight: ImageBitmap,
    val originalColor: ImageBitmap,
    val accents: AppAccentColors
)

class MonochromeIconCache(private val context: Context) {

    private val launcherApps = context.getSystemService(Context.LAUNCHER_APPS_SERVICE) as LauncherApps
    private val iconPackManager = IconPackManager(context)
    private val cache = LruCache<String, IconAsset>(240)
    private val packVersionStamps = java.util.concurrent.ConcurrentHashMap<String, String>()

    fun discoverIconPacks(): List<IconPackInfo> = iconPackManager.discoverInstalledIconPacks()

    fun getCached(
        appId: String,
        iconPackPackage: String?,
        isDarkMode: Boolean = false
    ): IconAsset? {
        return cache.get(cacheKey(appId, iconPackPackage, isDarkMode))
    }

    suspend fun loadAsset(
        app: AppEntry,
        iconPackPackage: String? = null,
        isDarkMode: Boolean = false
    ): IconAsset? {
        val key = cacheKey(app.id, iconPackPackage, isDarkMode)
        cache.get(key)?.let { return it }

        return withContext(Dispatchers.IO) {
            val info = runCatching {
                launcherApps.resolveActivity(
                    Intent().setComponent(app.componentName),
                    app.userHandle
                )
            }.getOrNull()

            val systemDrawable = runCatching { info?.getBadgedIcon(0) }.getOrNull()
            val packDrawable = if (!iconPackPackage.isNullOrBlank()) {
                iconPackManager.loadIconFromPack(iconPackPackage, app, isDarkMode = isDarkMode)
            } else null

            val renderDrawable = packDrawable ?: systemDrawable ?: return@withContext null

            // Sample brand color from full system icon (including adaptive background!) so colors feel authentic
            val colorSampleBmp = (systemDrawable ?: renderDrawable).let { renderFullSample(it) }
            val accents = AppColorPalette.extractForApp(app.packageName, colorSampleBmp)
            colorSampleBmp.recycle()

            val whiteBmp = buildWhiteSilhouette(renderDrawable, isPack = packDrawable != null)
            val originalColorBmp = renderFullColorIcon(renderDrawable, isPack = packDrawable != null)
            val rawFg = extractForegroundBitmap(renderDrawable, isPack = packDrawable != null)
            val softDark = applySoftMonochrome(rawFg, isLightMode = false)
            val softLight = applySoftMonochrome(rawFg, isLightMode = true)
            rawFg.recycle()

            val asset = IconAsset(
                whiteSilhouette = whiteBmp.asImageBitmap(),
                softMonochromeDark = softDark.asImageBitmap(),
                softMonochromeLight = softLight.asImageBitmap(),
                originalColor = originalColorBmp.asImageBitmap(),
                accents = accents
            )
            cache.put(key, asset)
            asset
        }
    }

    fun invalidateIconPackCache() {
        cache.evictAll()
        packVersionStamps.clear()
        iconPackManager.clearLoadedPack()
    }

    fun clear() {
        invalidateIconPackCache()
    }

    private fun resolvePackVersionStamp(iconPackPackage: String): String {
        return packVersionStamps.getOrPut(iconPackPackage) {
            runCatching {
                val pi = context.packageManager.getPackageInfo(iconPackPackage, 0)
                val code = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    pi.longVersionCode
                } else {
                    @Suppress("DEPRECATION")
                    pi.versionCode.toLong()
                }
                "$code:${pi.lastUpdateTime}"
            }.getOrDefault("none")
        }
    }

    private fun cacheKey(
        appId: String,
        iconPackPackage: String?,
        isDarkMode: Boolean
    ): String {
        val pkg = iconPackPackage.orEmpty()
        val stamp = if (pkg.isBlank()) "" else resolvePackVersionStamp(pkg)
        val themeTag = if (pkg.isBlank()) "" else if (isDarkMode) "d" else "l"
        return "$appId|$pkg|$stamp|$themeTag"
    }

    private fun targetSizePx(): Int =
        (56 * context.resources.displayMetrics.density).toInt().coerceIn(96, 192)

    private fun renderFullColorIcon(drawable: Drawable, isPack: Boolean): Bitmap {
        val sizePx = targetSizePx()
        val bmp = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        if (!isPack && drawable is AdaptiveIconDrawable) {
            // Draw adaptive background + foreground full-bleed so Spine's custom shape clips seamlessly
            val inset = (-sizePx * 0.22f).toInt()
            drawable.background?.mutate()?.let { bg ->
                bg.setBounds(inset, inset, sizePx - inset, sizePx - inset)
                bg.draw(c)
            }
            drawable.foreground?.mutate()?.let { fg ->
                fg.setBounds(inset, inset, sizePx - inset, sizePx - inset)
                fg.draw(c)
            }
        } else if (isPack) {
            // Render pack drawable into a scratch canvas, trim empty transparent padding, and
            // detect whether the pack uses solid tiles (e.g., Kintsugi squircles) vs floating artwork.
            val scratch = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
            val sc = Canvas(scratch)
            val copy = drawable.mutate()
            copy.setBounds(0, 0, sizePx, sizePx)
            copy.draw(sc)

            val pixels = IntArray(sizePx * sizePx)
            scratch.getPixels(pixels, 0, sizePx, 0, 0, sizePx, sizePx)
            var minX = sizePx
            var minY = sizePx
            var maxX = -1
            var maxY = -1
            var opaqueCount = 0
            for (y in 0 until sizePx) {
                val row = y * sizePx
                for (x in 0 until sizePx) {
                    val a = (pixels[row + x] ushr 24) and 0xFF
                    if (a > 24) {
                        opaqueCount++
                        if (x < minX) minX = x
                        if (x > maxX) maxX = x
                        if (y < minY) minY = y
                        if (y > maxY) maxY = y
                    }
                }
            }

            if (maxX > minX && maxY > minY) {
                val contentW = (maxX - minX + 1).toFloat()
                val contentH = (maxY - minY + 1).toFloat()
                val fillDensity = opaqueCount / (contentW * contentH)
                val aspect = minOf(contentW, contentH) / maxOf(contentW, contentH)
                // Tiled/boxed pack icons (like rounded porcelain/squircle tiles) have high fill density
                // and nearly square bounds: zoom slightly full-bleed so circular/custom Spine orbs have zero gap.
                val isTiledPackIcon = fillDensity >= 0.72f && aspect >= 0.85f
                val targetFill = if (isTiledPackIcon) 1.12f else 0.88f
                val scale = (sizePx * targetFill) / maxOf(contentW, contentH)
                val dstW = contentW * scale
                val dstH = contentH * scale
                val dstLeft = (sizePx - dstW) * 0.5f
                val dstTop = (sizePx - dstH) * 0.5f
                val srcRect = android.graphics.Rect(minX, minY, maxX + 1, maxY + 1)
                val dstRect = android.graphics.RectF(dstLeft, dstTop, dstLeft + dstW, dstTop + dstH)
                val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
                c.drawBitmap(scratch, srcRect, dstRect, paint)
            } else {
                c.drawBitmap(scratch, 0f, 0f, null)
            }
            scratch.recycle()
        } else {
            val copy = drawable.mutate()
            copy.setBounds(0, 0, sizePx, sizePx)
            copy.draw(c)
        }
        return bmp
    }

    private fun renderFullSample(drawable: Drawable): Bitmap {
        val sampleSize = 64
        val bmp = Bitmap.createBitmap(sampleSize, sampleSize, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        val copy = drawable.mutate()
        copy.setBounds(0, 0, sampleSize, sampleSize)
        copy.draw(c)
        return bmp
    }

    private fun extractForegroundBitmap(drawable: Drawable, isPack: Boolean): Bitmap {
        val sizePx = targetSizePx()
        val source = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val srcCanvas = Canvas(source)
        if (!isPack && drawable is AdaptiveIconDrawable && drawable.foreground != null) {
            val fg = drawable.foreground.mutate()
            val inset = (-sizePx * 0.22f).toInt()
            fg.setBounds(inset, inset, sizePx - inset, sizePx - inset)
            fg.draw(srcCanvas)
        } else {
            val pad = (sizePx * if (isPack) 0.05f else 0.07f).toInt()
            val copy = drawable.mutate()
            copy.setBounds(pad, pad, sizePx - pad, sizePx - pad)
            copy.draw(srcCanvas)
        }
        return source
    }

    private fun buildWhiteSilhouette(drawable: Drawable, isPack: Boolean): Bitmap {
        val sizePx = targetSizePx()
        val pureWhite = 0xFFFFFFFF.toInt()

        // Prefer true Android 13+ Material You monochrome layer when available
        if (!isPack && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && drawable is AdaptiveIconDrawable) {
            val mono = drawable.monochrome?.mutate()
            if (mono != null) {
                val output = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
                val canvas = Canvas(output)
                val inset = (-sizePx * 0.16f).toInt()
                mono.setBounds(inset, inset, sizePx - inset, sizePx - inset)
                mono.colorFilter = PorterDuffColorFilter(pureWhite, PorterDuff.Mode.SRC_IN)
                mono.draw(canvas)
                return output
            }
        }

        val source = extractForegroundBitmap(drawable, isPack)
        return extractSmartSilhouette(source, pureWhite).also { source.recycle() }
    }

    private fun extractSmartSilhouette(source: Bitmap, tintColor: Int): Bitmap {
        val w = source.width
        val h = source.height
        val pixels = IntArray(w * h)
        source.getPixels(pixels, 0, w, 0, 0, w, h)

        val tintR = (tintColor shr 16) and 0xFF
        val tintG = (tintColor shr 8) and 0xFF
        val tintB = tintColor and 0xFF

        var opaqueCount = 0
        var borderOpaque = 0
        var borderSamples = 0
        var bgR = 0L
        var bgG = 0L
        var bgB = 0L

        for (y in 0 until h) {
            for (x in 0 until w) {
                val p = pixels[y * w + x]
                val a = (p ushr 24) and 0xFF
                if (a > 40) opaqueCount++
                val isBorder = x == 2 || x == w - 3 || y == 2 || y == h - 3
                if (isBorder) {
                    borderSamples++
                    if (a > 200) {
                        borderOpaque++
                        bgR += (p shr 16) and 0xFF
                        bgG += (p shr 8) and 0xFF
                        bgB += p and 0xFF
                    }
                }
            }
        }

        val total = (w * h).toFloat()
        val opaqueRatio = opaqueCount / total
        var hasSolidBackdrop = borderSamples > 0 && (borderOpaque.toFloat() / borderSamples > 0.55f || opaqueRatio > 0.78f)
        var refR = 0f
        var refG = 0f
        var refB = 0f

        if (hasSolidBackdrop && borderOpaque > 0) {
            refR = (bgR / borderOpaque).toFloat()
            refG = (bgG / borderOpaque).toFloat()
            refB = (bgB / borderOpaque).toFloat()
        } else if (opaqueRatio > 0.28f) {
            // Detect circular/squircle badge icons with transparent corners (e.g., Navy Federal, Chase):
            // sample the first/last opaque rim pixels on rows to find the badge's dominant fill color.
            var rimSamples = 0
            var rimR = 0L
            var rimG = 0L
            var rimB = 0L
            for (y in (h / 5) until (h * 4 / 5) step 2) {
                var leftX = -1
                var rightX = -1
                for (x in 0 until w) {
                    if (((pixels[y * w + x] ushr 24) and 0xFF) > 200) {
                        if (leftX == -1) leftX = x
                        rightX = x
                    }
                }
                if (leftX >= 0 && rightX - leftX > w / 4) {
                    val lx = (leftX + 3).coerceAtMost(w - 1)
                    val rx = (rightX - 3).coerceAtLeast(0)
                    for (sx in intArrayOf(lx, rx)) {
                        val sp = pixels[y * w + sx]
                        if (((sp ushr 24) and 0xFF) > 200) {
                            rimSamples++
                            rimR += (sp shr 16) and 0xFF
                            rimG += (sp shr 8) and 0xFF
                            rimB += sp and 0xFF
                        }
                    }
                }
            }
            if (rimSamples >= 12) {
                val candR = (rimR / rimSamples).toFloat()
                val candG = (rimG / rimSamples).toFloat()
                val candB = (rimB / rimSamples).toFloat()
                // Check if there is genuine high-contrast artwork inside the badge (vs. a single-color glyph)
                var highContrastPixels = 0
                for (i in pixels.indices) {
                    val p = pixels[i]
                    if (((p ushr 24) and 0xFF) > 140) {
                        val dr = ((p shr 16) and 0xFF) - candR
                        val dg = ((p shr 8) and 0xFF) - candG
                        val db = (p and 0xFF) - candB
                        if (sqrt(dr * dr + dg * dg + db * db) > 58f) {
                            highContrastPixels++
                        }
                    }
                }
                val contrastShare = highContrastPixels.toFloat() / opaqueCount.coerceAtLeast(1)
                if (contrastShare in 0.04f..0.72f) {
                    hasSolidBackdrop = true
                    refR = candR
                    refG = candG
                    refB = candB
                }
            }
        }

        val outPixels = IntArray(w * h)

        if (hasSolidBackdrop) {
            var maxDist = 1f
            val dists = FloatArray(w * h)
            for (i in pixels.indices) {
                val p = pixels[i]
                val a = (p ushr 24) and 0xFF
                if (a < 40) {
                    dists[i] = 0f
                } else {
                    val dr = ((p shr 16) and 0xFF) - refR
                    val dg = ((p shr 8) and 0xFF) - refG
                    val db = (p and 0xFF) - refB
                    val d = sqrt(dr * dr + dg * dg + db * db)
                    dists[i] = d
                    if (d > maxDist) maxDist = d
                }
            }

            // Crisp hard-cut smoothstep (eliminates gradient shadow haze completely!)
            val cx = w / 2f
            val cy = h / 2f
            val maxR = w * 0.45f

            for (y in 0 until h) {
                for (x in 0 until w) {
                    val i = y * w + x
                    val srcA = ((pixels[i] ushr 24) and 0xFF) / 255f
                    val rel = dists[i] / maxDist
                    // Suppress low-distance background gradient/shadows (< 0.36) and snap logo edges crisp
                    val crispMask = ((rel - 0.36f) / 0.20f).coerceIn(0f, 1f)
                    val radial = sqrt((x - cx) * (x - cx) + (y - cy) * (y - cy))
                    val edgeMask = ((maxR - radial) / (w * 0.06f)).coerceIn(0f, 1f)
                    val outA = (crispMask * srcA * edgeMask * 255f).toInt().coerceIn(0, 255)
                    outPixels[i] = (outA shl 24) or (tintR shl 16) or (tintG shl 8) or tintB
                }
            }
        } else {
            // Transparent-backed foreground glyph: strip dark semi-transparent drop shadows
            // (which otherwise become fuzzy white halos) and snap glyph edges razor-sharp.
            for (i in pixels.indices) {
                val p = pixels[i]
                val a = (p ushr 24) and 0xFF
                val r = (p shr 16) and 0xFF
                val g = (p shr 8) and 0xFF
                val b = p and 0xFF
                val lum = (r * 30 + g * 59 + b * 11) / 100
                val isDropShadow = a < 215 && lum < 55
                val crispA = if (isDropShadow || a < 130) {
                    0
                } else {
                    (((a - 130f) / 85f).coerceIn(0f, 1f) * 255f).toInt()
                }
                outPixels[i] = (crispA shl 24) or (tintR shl 16) or (tintG shl 8) or tintB
            }
        }

        return Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888).apply {
            setPixels(outPixels, 0, w, 0, 0, w, h)
        }
    }

    private fun applySoftMonochrome(source: Bitmap, isLightMode: Boolean): Bitmap {
        val output = Bitmap.createBitmap(source.width, source.height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(output)
        val matrix = ColorMatrix().apply { setSaturation(0f) }
        val contrast = if (isLightMode) 1.32f else 1.24f
        val shift = if (isLightMode) -52f else 48f
        val tone = ColorMatrix(
            floatArrayOf(
                contrast, 0f, 0f, 0f, shift,
                0f, contrast, 0f, 0f, shift,
                0f, 0f, contrast, 0f, shift,
                0f, 0f, 0f, 0.94f, 0f
            )
        )
        matrix.postConcat(tone)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply {
            colorFilter = ColorMatrixColorFilter(matrix)
        }
        canvas.drawBitmap(source, 0f, 0f, paint)
        return output
    }
}
