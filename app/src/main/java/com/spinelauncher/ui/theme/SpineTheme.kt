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
import androidx.compose.ui.graphics.drawscope.rotate
import com.spinelauncher.data.RailSide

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

private fun buildPalette(isLight: Boolean, glassStrength: Float): SpinePalette {
    val g = glassStrength.coerceIn(0.2f, 1f)
    return if (isLight) {
        SpinePalette(
            isLight = true,
            ink = Color(0xFF1A1C1B),
            inkMuted = Color(0xAD1A1C1B),
            inkFaint = Color(0x5E1A1C1B),
            // Higher frosted alabaster opacity + subtle dark drop halo keeps tiles crisp over bright/busy walls
            glassSurface = Color(0xFFFDFCF9).copy(alpha = (0.44f + 0.44f * g).coerceIn(0.45f, 0.90f)),
            glassCard = Color(0xFFFBF9F5).copy(alpha = (0.76f + 0.20f * g).coerceIn(0.76f, 0.96f)),
            glassBorder = Color.White.copy(alpha = (0.65f + 0.30f * g).coerceIn(0.65f, 0.96f)),
            glassActiveBorder = Color(0x881A1C1B),
            glassDropHalo = Color(0x281A1C1B),
            drawerScrim = Color(0xFFEBE8E0).copy(alpha = (0.72f + 0.20f * g).coerceIn(0.72f, 0.92f)),
            divider = Color(0x221A1C1B),
            deckBarInactive = Color(0x451A1C1B),
            deckBarActive = Color(0xEB1A1C1B),
            scrubberPillBg = Color(0xFFFDFCF9).copy(alpha = (0.58f + 0.30f * g).coerceIn(0.58f, 0.88f)),
            scrubberActiveBg = Color(0xFF1E2120),
            scrubberActiveInk = Color(0xFFFAF9F6),
        )
    } else {
        SpinePalette(
            isLight = false,
            ink = Color(0xFFF4F6F5),
            inkMuted = Color(0xB8F4F6F5),
            inkFaint = Color(0x62F4F6F5),
            // Dark smoked-glass backing ensures pure-white glyphs stay razor-sharp even over bright/busy photos
            glassSurface = Color(0xFF101815).copy(alpha = (0.28f + 0.48f * g).coerceIn(0.28f, 0.78f)),
            glassCard = Color(0xFF111A16).copy(alpha = (0.72f + 0.22f * g).coerceIn(0.72f, 0.94f)),
            glassBorder = Color.White.copy(alpha = (0.16f + 0.22f * g).coerceIn(0.16f, 0.38f)),
            glassActiveBorder = Color(0x99FFFFFF),
            glassDropHalo = Color(0x55000000),
            drawerScrim = Color(0xFF0A100D).copy(alpha = (0.68f + 0.22f * g).coerceIn(0.68f, 0.90f)),
            divider = Color(0x26FFFFFF),
            deckBarInactive = Color(0x4DFFFFFF),
            deckBarActive = Color(0xF2F4F6F5),
            scrubberPillBg = Color(0xFF111A16).copy(alpha = (0.46f + 0.34f * g).coerceIn(0.46f, 0.80f)),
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
    val topAlpha = (0.14f + 0.24f * strength).coerceIn(0.14f, 0.38f)
    val edgeAlpha = (0.12f + 0.22f * strength).coerceIn(0.12f, 0.34f)

    Canvas(modifier = modifier.fillMaxSize()) {
        // Gentle top wash behind the clock/glance header
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(tint.copy(alpha = topAlpha), Color.Transparent),
                startY = 0f,
                endY = size.height * 0.42f
            )
        )
        // Gentle vertical edge wash behind the floating icon spine
        val edgeStart = if (railSide == RailSide.RIGHT) size.width else 0f
        val edgeEnd = if (railSide == RailSide.RIGHT) size.width * 0.64f else size.width * 0.36f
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
 * Optional built-in sunlit architectural backdrop matching the Spine design mockups.
 */
@Composable
fun SpineArchitecturalBackdrop(
    isLight: Boolean,
    modifier: Modifier = Modifier
) {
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
