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
                val inset = (-sizePx * 0.22f).toInt()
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
        val hasSolidBackdrop = borderSamples > 0 && (borderOpaque.toFloat() / borderSamples > 0.55f || opaqueRatio > 0.78f)
        val outPixels = IntArray(w * h)

        if (hasSolidBackdrop && borderOpaque > 0) {
            val avgR = (bgR / borderOpaque).toFloat()
            val avgG = (bgG / borderOpaque).toFloat()
            val avgB = (bgB / borderOpaque).toFloat()

            var maxDist = 1f
            val dists = FloatArray(w * h)
            for (i in pixels.indices) {
                val p = pixels[i]
                val a = (p ushr 24) and 0xFF
                if (a < 40) {
                    dists[i] = 0f
                } else {
                    val dr = ((p shr 16) and 0xFF) - avgR
                    val dg = ((p shr 8) and 0xFF) - avgG
                    val db = (p and 0xFF) - avgB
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
                    val crispMask = ((rel - 0.36f) / 0.22f).coerceIn(0f, 1f)
                    val radial = sqrt((x - cx) * (x - cx) + (y - cy) * (y - cy))
                    val edgeMask = ((maxR - radial) / (w * 0.06f)).coerceIn(0f, 1f)
                    val outA = (crispMask * srcA * edgeMask * 255f).toInt().coerceIn(0, 255)
                    outPixels[i] = (outA shl 24) or (tintR shl 16) or (tintG shl 8) or tintB
                }
            }
        } else {
            // Transparent-backed foreground glyph: razor-sharp alpha threshold kills drop-shadow fog
            for (i in pixels.indices) {
                val a = (pixels[i] ushr 24) and 0xFF
                val crispA = if (a < 75) 0 else (((a - 75f) / 140f).coerceIn(0f, 1f) * 255f).toInt()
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
