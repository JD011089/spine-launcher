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

    fun discoverIconPacks(): List<IconPackInfo> = iconPackManager.discoverInstalledIconPacks()

    fun getCached(appId: String, iconPackPackage: String?): IconAsset? {
        return cache.get(cacheKey(appId, iconPackPackage))
    }

    suspend fun loadAsset(
        app: AppEntry,
        iconPackPackage: String? = null
    ): IconAsset? {
        val key = cacheKey(app.id, iconPackPackage)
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
                iconPackManager.loadIconFromPack(iconPackPackage, app)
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

    fun clear() {
        cache.evictAll()
        iconPackManager.clearLoadedPack()
    }

    private fun cacheKey(appId: String, iconPackPackage: String?): String =
        "$appId|${iconPackPackage.orEmpty()}"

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
