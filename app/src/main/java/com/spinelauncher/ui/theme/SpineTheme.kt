package com.spinelauncher.ui.theme

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.drawscope.rotate
import com.spinelauncher.data.RailSide
import com.spinelauncher.data.StudioWallpaper

@Immutable
data class SpinePalette(
    val isLight: Boolean,
    val ink: Color,
    val inkMuted: Color,
    val inkFaint: Color,
    val glassSurface: Color,
    val glassCard: Color,
    val glassBorder: Color,
    val glassActiveBorder: Color,
    val glassDropHalo: Color,
    val drawerScrim: Color,
    val divider: Color,
    val deckBarInactive: Color,
    val deckBarActive: Color,
    val scrubberPillBg: Color,
    val scrubberActiveBg: Color,
    val scrubberActiveInk: Color,
)

/**
 * Adaptive subtle text shadow/halo so editorial clocks, dates, and app labels remain
 * effortlessly legible over bright, dark, or high-contrast system wallpapers.
 */
fun adaptiveTextShadow(isLight: Boolean, strong: Boolean = false): Shadow = if (isLight) {
    Shadow(
        color = Color.White.copy(alpha = if (strong) 0.92f else 0.78f),
        offset = Offset(0f, if (strong) 1.5f else 1f),
        blurRadius = if (strong) 10f else 6f
    )
} else {
    Shadow(
        color = Color.Black.copy(alpha = if (strong) 0.78f else 0.65f),
        offset = Offset(0f, if (strong) 2.5f else 1.5f),
        blurRadius = if (strong) 12f else 7f
    )
}

private fun buildPalette(isLight: Boolean, glassStrength: Float): SpinePalette {
    val g = glassStrength.coerceIn(0.2f, 1f)
    return if (isLight) {
        SpinePalette(
            isLight = true,
            ink = Color(0xFF141716),
            inkMuted = Color(0xC2141716),
            inkFaint = Color(0x70141716),
            // High-clarity frosted alabaster opacity keeps tiles & labels crisp over bright or busy wallpapers
            glassSurface = Color(0xFFFDFCF9).copy(alpha = (0.58f + 0.34f * g).coerceIn(0.58f, 0.92f)),
            glassCard = Color(0xFFFBF9F5).copy(alpha = (0.82f + 0.15f * g).coerceIn(0.82f, 0.97f)),
            glassBorder = Color.White.copy(alpha = (0.72f + 0.24f * g).coerceIn(0.72f, 0.96f)),
            glassActiveBorder = Color(0x99141716),
            glassDropHalo = Color(0x2E141716),
            drawerScrim = Color(0xFFEBE8E0).copy(alpha = (0.76f + 0.18f * g).coerceIn(0.76f, 0.94f)),
            divider = Color(0x26141716),
            deckBarInactive = Color(0x4D141716),
            deckBarActive = Color(0xF0141716),
            scrubberPillBg = Color(0xFFFDFCF9).copy(alpha = (0.68f + 0.24f * g).coerceIn(0.68f, 0.92f)),
            scrubberActiveBg = Color(0xFF1A1E1D),
            scrubberActiveInk = Color(0xFFFAF9F6),
        )
    } else {
        SpinePalette(
            isLight = false,
            ink = Color(0xFFF4F6F5),
            inkMuted = Color(0xC4F4F6F5),
            inkFaint = Color(0x6AF4F6F5),
            // Dark smoked-glass backing ensures pure-white glyphs stay razor-sharp even over bright/busy photos
            glassSurface = Color(0xFF101815).copy(alpha = (0.34f + 0.46f * g).coerceIn(0.34f, 0.80f)),
            glassCard = Color(0xFF111A16).copy(alpha = (0.76f + 0.20f * g).coerceIn(0.76f, 0.96f)),
            glassBorder = Color.White.copy(alpha = (0.18f + 0.22f * g).coerceIn(0.18f, 0.40f)),
            glassActiveBorder = Color(0x99FFFFFF),
            glassDropHalo = Color(0x55000000),
            drawerScrim = Color(0xFF0A100D).copy(alpha = (0.70f + 0.22f * g).coerceIn(0.70f, 0.92f)),
            divider = Color(0x26FFFFFF),
            deckBarInactive = Color(0x4DFFFFFF),
            deckBarActive = Color(0xF2F4F6F5),
            scrubberPillBg = Color(0xFF111A16).copy(alpha = (0.50f + 0.32f * g).coerceIn(0.50f, 0.82f)),
            scrubberActiveBg = Color(0xF0F4F6F5),
            scrubberActiveInk = Color(0xFF111A16),
        )
    }
}

val LocalSpinePalette = staticCompositionLocalOf { buildPalette(isLight = false, glassStrength = 0.65f) }

@Composable
fun SpineTheme(
    isLight: Boolean,
    glassStrength: Float = 0.65f,
    content: @Composable () -> Unit
) {
    val target = buildPalette(isLight, glassStrength)
    val animSpec = tween<Color>(durationMillis = 320)

    val ink by animateColorAsState(target.ink, animSpec, label = "ink")
    val inkMuted by animateColorAsState(target.inkMuted, animSpec, label = "inkMuted")
    val inkFaint by animateColorAsState(target.inkFaint, animSpec, label = "inkFaint")
    val glassSurface by animateColorAsState(target.glassSurface, animSpec, label = "glassSurface")
    val glassCard by animateColorAsState(target.glassCard, animSpec, label = "glassCard")
    val glassBorder by animateColorAsState(target.glassBorder, animSpec, label = "glassBorder")
    val glassActiveBorder by animateColorAsState(target.glassActiveBorder, animSpec, label = "glassActiveBorder")
    val drawerScrim by animateColorAsState(target.drawerScrim, animSpec, label = "drawerScrim")

    val animatedPalette = target.copy(
        ink = ink,
        inkMuted = inkMuted,
        inkFaint = inkFaint,
        glassSurface = glassSurface,
        glassCard = glassCard,
        glassBorder = glassBorder,
        glassActiveBorder = glassActiveBorder,
        drawerScrim = drawerScrim
    )

    CompositionLocalProvider(LocalSpinePalette provides animatedPalette) {
        content()
    }
}

/**
 * Subtle protective gradient wash behind the clock and edge rail so typography and floating
 * glass tiles remain effortlessly legible over high-contrast or busy photos.
 */
@Composable
fun WallpaperLegibilityVignette(
    isLight: Boolean,
    railSide: RailSide,
    strength: Float,
    modifier: Modifier = Modifier
) {
    val tint = if (isLight) Color(0xFFF6F4EE) else Color(0xFF070C0A)
    val topAlpha = (if (isLight) 0.28f + 0.28f * strength else 0.16f + 0.24f * strength).coerceIn(0.16f, 0.56f)
    val edgeAlpha = (if (isLight) 0.24f + 0.24f * strength else 0.14f + 0.22f * strength).coerceIn(0.14f, 0.48f)

    Canvas(modifier = modifier.fillMaxSize()) {
        // Protective top wash behind the clock/glance header
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(tint.copy(alpha = topAlpha), Color.Transparent),
                startY = 0f,
                endY = size.height * 0.44f
            )
        )
        // Protective vertical edge wash behind the floating icon spine
        val edgeStart = if (railSide == RailSide.RIGHT) size.width else 0f
        val edgeEnd = if (railSide == RailSide.RIGHT) size.width * 0.62f else size.width * 0.38f
        drawRect(
            brush = Brush.horizontalGradient(
                colors = listOf(tint.copy(alpha = edgeAlpha), Color.Transparent),
                startX = edgeStart,
                endX = edgeEnd
            )
        )
    }
}

/**
 * Built-in curated Spine Studio architectural wallpapers, each crafted for both Light and Dark mode.
 */
@Composable
fun SpineArchitecturalBackdrop(
    isLight: Boolean,
    wallpaper: StudioWallpaper = StudioWallpaper.SUNLIT_ATRIUM,
    modifier: Modifier = Modifier
) {
    when (wallpaper) {
        StudioWallpaper.SUNLIT_ATRIUM -> SunlitAtriumBackdrop(isLight, modifier)
        StudioWallpaper.OBSIDIAN_RIDGE -> ObsidianRidgeBackdrop(isLight, modifier)
        StudioWallpaper.BOTANICAL_MIST -> BotanicalMistBackdrop(isLight, modifier)
        StudioWallpaper.AMBER_HORIZON -> AmberHorizonBackdrop(isLight, modifier)
        StudioWallpaper.MONOLITH_LINEN -> MonolithLinenBackdrop(isLight, modifier)
        StudioWallpaper.DEEP_AURORA -> DeepAuroraBackdrop(isLight, modifier)
    }
}

@Composable
private fun SunlitAtriumBackdrop(isLight: Boolean, modifier: Modifier) {
    val baseTop = if (isLight) Color(0xFFEAE7DF) else Color(0xFF1E2D26)
    val baseMid = if (isLight) Color(0xFFDAD6CC) else Color(0xFF131D19)
    val baseBot = if (isLight) Color(0xFFCCC7BA) else Color(0xFF0C1310)
    val beamColor = if (isLight) Color(0x55FFFDF7) else Color(0x16A4C6B2)
    val shadowColor = if (isLight) Color(0x1E5E584C) else Color(0x44000000)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    colors = listOf(baseTop, baseMid, baseBot),
                    start = Offset(900f, 0f),
                    end = Offset(0f, 2200f)
                )
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            rotate(degrees = -16f, pivot = Offset(size.width * 0.65f, size.height * 0.35f)) {
                val paneW = size.width * 0.34f
                val paneH = size.height * 0.24f
                val gap = size.width * 0.055f
                val startX = size.width * 0.24f
                val startY = size.height * 0.08f

                for (row in 0..1) {
                    for (col in 0..1) {
                        val x = startX + col * (paneW + gap)
                        val y = startY + row * (paneH + gap)
                        drawRect(
                            brush = Brush.radialGradient(
                                colors = listOf(beamColor, Color.Transparent),
                                center = Offset(x + paneW / 2f, y + paneH / 2f),
                                radius = paneW * 0.95f
                            ),
                            topLeft = Offset(x, y),
                            size = Size(paneW, paneH)
                        )
                    }
                }
                drawRect(
                    color = shadowColor,
                    topLeft = Offset(startX + paneW + gap * 0.15f, -size.height * 0.2f),
                    size = Size(gap * 0.7f, size.height * 1.4f)
                )
                drawRect(
                    color = shadowColor,
                    topLeft = Offset(-size.width * 0.2f, startY + paneH + gap * 0.15f),
                    size = Size(size.width * 1.4f, gap * 0.7f)
                )
            }
        }
    }
}

@Composable
private fun ObsidianRidgeBackdrop(isLight: Boolean, modifier: Modifier) {
    val sky = if (isLight) {
        listOf(Color(0xFFE6ECEE), Color(0xFFD5E0E4), Color(0xFFC3D0D6))
    } else {
        listOf(Color(0xFF17222B), Color(0xFF101820), Color(0xFF0A0F14))
    }
    val ridge1 = if (isLight) Color(0xFFB3C3CB) else Color(0xFF1B2A35)
    val ridge2 = if (isLight) Color(0xFF99AEB8) else Color(0xFF121D26)
    val ridge3 = if (isLight) Color(0xFF839BA7) else Color(0xFF0B1218)

    Box(modifier = modifier.fillMaxSize().background(Brush.verticalGradient(sky))) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            drawPath(
                path = Path().apply {
                    moveTo(0f, h * 0.62f)
                    cubicTo(w * 0.28f, h * 0.50f, w * 0.58f, h * 0.66f, w, h * 0.55f)
                    lineTo(w, h)
                    lineTo(0f, h)
                    close()
                },
                color = ridge1
            )
            drawPath(
                path = Path().apply {
                    moveTo(0f, h * 0.72f)
                    cubicTo(w * 0.35f, h * 0.64f, w * 0.70f, h * 0.76f, w, h * 0.67f)
                    lineTo(w, h)
                    lineTo(0f, h)
                    close()
                },
                color = ridge2
            )
            drawPath(
                path = Path().apply {
                    moveTo(0f, h * 0.84f)
                    cubicTo(w * 0.42f, h * 0.78f, w * 0.74f, h * 0.87f, w, h * 0.80f)
                    lineTo(w, h)
                    lineTo(0f, h)
                    close()
                },
                color = ridge3
            )
        }
    }
}

@Composable
private fun BotanicalMistBackdrop(isLight: Boolean, modifier: Modifier) {
    val bg = if (isLight) {
        listOf(Color(0xFFECEFE9), Color(0xFFDFE6DC), Color(0xFFD2DDD0))
    } else {
        listOf(Color(0xFF13221A), Color(0xFF0E1913), Color(0xFF080F0B))
    }
    val orbA = if (isLight) Color(0x66A5C4AE) else Color(0x383E7B59)
    val orbB = if (isLight) Color(0x5584B094) else Color(0x2E2E6F5E)

    Box(modifier = modifier.fillMaxSize().background(Brush.verticalGradient(bg))) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(listOf(orbA, Color.Transparent), Offset(size.width * 0.82f, size.height * 0.22f), size.width * 0.72f),
                center = Offset(size.width * 0.82f, size.height * 0.22f),
                radius = size.width * 0.72f
            )
            drawCircle(
                brush = Brush.radialGradient(listOf(orbB, Color.Transparent), Offset(size.width * 0.18f, size.height * 0.62f), size.width * 0.82f),
                center = Offset(size.width * 0.18f, size.height * 0.62f),
                radius = size.width * 0.82f
            )
        }
    }
}

@Composable
private fun AmberHorizonBackdrop(isLight: Boolean, modifier: Modifier) {
    val bg = if (isLight) {
        listOf(Color(0xFFF4ECE3), Color(0xFFECDEC9), Color(0xFFDFCBB0))
    } else {
        listOf(Color(0xFF211812), Color(0xFF16110E), Color(0xFF0D0A09))
    }
    val glow = if (isLight) Color(0x66E5A363) else Color(0x3DF59E0B)

    Box(modifier = modifier.fillMaxSize().background(Brush.verticalGradient(bg))) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(listOf(glow, Color.Transparent), Offset(size.width * 0.5f, size.height * 0.42f), size.width * 0.85f),
                center = Offset(size.width * 0.5f, size.height * 0.42f),
                radius = size.width * 0.85f
            )
        }
    }
}

@Composable
private fun MonolithLinenBackdrop(isLight: Boolean, modifier: Modifier) {
    val bg = if (isLight) {
        listOf(Color(0xFFF0EEE9), Color(0xFFE5E1D9))
    } else {
        listOf(Color(0xFF1C1E1F), Color(0xFF101213))
    }
    val bandA = if (isLight) Color(0x20000000) else Color(0x14FFFFFF)
    val bandB = if (isLight) Color(0x40FFFFFF) else Color(0x2E000000)

    Box(modifier = modifier.fillMaxSize().background(Brush.verticalGradient(bg))) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawRect(color = bandA, topLeft = Offset(size.width * 0.18f, 0f), size = Size(size.width * 0.24f, size.height))
            drawRect(color = bandB, topLeft = Offset(size.width * 0.56f, 0f), size = Size(size.width * 0.28f, size.height))
        }
    }
}

@Composable
private fun DeepAuroraBackdrop(isLight: Boolean, modifier: Modifier) {
    val bg = if (isLight) {
        listOf(Color(0xFFE7EFF7), Color(0xFFDCE7F2), Color(0xFFD2E2EC))
    } else {
        listOf(Color(0xFF0D1824), Color(0xFF0B141D), Color(0xFF070D14))
    }
    val ribbonA = if (isLight) Color(0x5260A5FA) else Color(0x4238BDF8)
    val ribbonB = if (isLight) Color(0x4434D399) else Color(0x3634D399)

    Box(modifier = modifier.fillMaxSize().background(Brush.verticalGradient(bg))) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(listOf(ribbonA, Color.Transparent), Offset(size.width * 0.25f, size.height * 0.28f), size.width * 0.85f),
                center = Offset(size.width * 0.25f, size.height * 0.28f),
                radius = size.width * 0.85f
            )
            drawCircle(
                brush = Brush.radialGradient(listOf(ribbonB, Color.Transparent), Offset(size.width * 0.78f, size.height * 0.70f), size.width * 0.80f),
                center = Offset(size.width * 0.78f, size.height * 0.70f),
                radius = size.width * 0.80f
            )
        }
    }
}
