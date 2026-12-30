package com.spinelauncher.ui.theme

import android.os.Build
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.spinelauncher.R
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
    // Material 3 Expressive + Material You dynamic tonal accent tokens
    val accent: Color = Color(0xFF4A7C64),
    val onAccent: Color = Color.White,
    val accentContainer: Color = Color(0xFFCCE8D8),
    val onAccentContainer: Color = Color(0xFF0A2016),
    val secondaryContainer: Color = Color(0xFFDDE5DF),
    val onSecondaryContainer: Color = Color(0xFF19241E),
    val glassMaterial: com.spinelauncher.data.GlassMaterial = com.spinelauncher.data.GlassMaterial.LIQUID_CRYSTAL,
)

private val SpineExpressiveShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(32.dp)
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

private fun fallbackM3Scheme(isLight: Boolean): ColorScheme = if (isLight) {
    lightColorScheme(
        primary = Color(0xFF2F6B52),
        onPrimary = Color(0xFFFFFFFF),
        primaryContainer = Color(0xFFB5F0D2),
        onPrimaryContainer = Color(0xFF002114),
        secondary = Color(0xFF4E6358),
        onSecondary = Color(0xFFFFFFFF),
        secondaryContainer = Color(0xFFD0E8D9),
        onSecondaryContainer = Color(0xFF0B1F16),
        surface = Color(0xFFF7F8F5),
        onSurface = Color(0xFF161D19),
        surfaceVariant = Color(0xFFDCE5DF),
        onSurfaceVariant = Color(0xFF404943),
        outline = Color(0xFF707973),
        outlineVariant = Color(0xFFC0C9C2)
    )
} else {
    darkColorScheme(
        primary = Color(0xFF9AD4B7),
        onPrimary = Color(0xFF003824),
        primaryContainer = Color(0xFF14513B),
        onPrimaryContainer = Color(0xFFB5F0D2),
        secondary = Color(0xFFB5CCBE),
        onSecondary = Color(0xFF20352B),
        secondaryContainer = Color(0xFF364B40),
        onSecondaryContainer = Color(0xFFD0E8D9),
        surface = Color(0xFF101512),
        onSurface = Color(0xFFE0E4E0),
        surfaceVariant = Color(0xFF404943),
        onSurfaceVariant = Color(0xFFC0C9C2),
        outline = Color(0xFF8A938C),
        outlineVariant = Color(0xFF404943)
    )
}

private fun buildPalette(
    isLight: Boolean,
    glassStrength: Float,
    dynamicScheme: ColorScheme? = null
): SpinePalette {
    val g = glassStrength.coerceIn(0.2f, 1f)
    val scheme = dynamicScheme ?: fallbackM3Scheme(isLight)
    val useDynamic = dynamicScheme != null

    return if (isLight) {
        val baseInk = if (useDynamic) lerp(Color(0xFF141716), scheme.onSurface, 0.45f) else Color(0xFF141716)
        val glassTint = if (useDynamic) lerp(Color(0xFFFDFCF9), scheme.surfaceContainerHigh, 0.48f) else Color(0xFFFDFCF9)
        val cardTint = if (useDynamic) lerp(Color(0xFFFBF9F5), scheme.surfaceContainerLowest, 0.35f)
            .let { lerp(it, scheme.surfaceContainer, 0.35f) } else Color(0xFFFBF9F5)
        val scrimTint = if (useDynamic) lerp(Color(0xFFEBE8E0), scheme.surfaceContainerHighest, 0.55f) else Color(0xFFEBE8E0)
        val borderTint = if (useDynamic) lerp(Color.White, scheme.outlineVariant, 0.32f) else Color.White
        val activeBg = if (useDynamic) scheme.primary else Color(0xFF1A1E1D)
        val activeInk = if (useDynamic) scheme.onPrimary else Color(0xFFFAF9F6)

        SpinePalette(
            isLight = true,
            ink = baseInk,
            inkMuted = baseInk.copy(alpha = 0.76f),
            inkFaint = baseInk.copy(alpha = 0.46f),
            // High-clarity Material 3 Expressive frosted glass keeps tiles & labels crisp over bright or busy wallpapers
            glassSurface = glassTint.copy(alpha = (0.60f + 0.32f * g).coerceIn(0.60f, 0.92f)),
            glassCard = cardTint.copy(alpha = (0.84f + 0.13f * g).coerceIn(0.84f, 0.97f)),
            glassBorder = borderTint.copy(alpha = (0.72f + 0.24f * g).coerceIn(0.72f, 0.96f)),
            glassActiveBorder = if (useDynamic) scheme.primary.copy(alpha = 0.78f) else Color(0x99141716),
            glassDropHalo = Color(0x2E141716),
            drawerScrim = scrimTint.copy(alpha = (0.78f + 0.16f * g).coerceIn(0.78f, 0.94f)),
            divider = if (useDynamic) scheme.outlineVariant.copy(alpha = 0.55f) else Color(0x26141716),
            deckBarInactive = baseInk.copy(alpha = 0.30f),
            deckBarActive = if (useDynamic) scheme.primary else Color(0xF0141716),
            scrubberPillBg = glassTint.copy(alpha = (0.70f + 0.22f * g).coerceIn(0.70f, 0.92f)),
            scrubberActiveBg = activeBg,
            scrubberActiveInk = activeInk,
            accent = scheme.primary,
            onAccent = scheme.onPrimary,
            accentContainer = scheme.primaryContainer,
            onAccentContainer = scheme.onPrimaryContainer,
            secondaryContainer = scheme.secondaryContainer,
            onSecondaryContainer = scheme.onSecondaryContainer,
        )
    } else {
        val baseInk = if (useDynamic) lerp(Color(0xFFF4F6F5), scheme.onSurface, 0.38f) else Color(0xFFF4F6F5)
        val glassTint = if (useDynamic) lerp(Color(0xFF101815), scheme.surfaceContainerHigh, 0.52f) else Color(0xFF101815)
        val cardTint = if (useDynamic) lerp(Color(0xFF111A16), scheme.surfaceContainer, 0.56f) else Color(0xFF111A16)
        val scrimTint = if (useDynamic) lerp(Color(0xFF0A100D), scheme.surface, 0.55f) else Color(0xFF0A100D)
        val borderTint = if (useDynamic) lerp(Color.White, scheme.outlineVariant, 0.42f) else Color.White
        val activeBg = if (useDynamic) scheme.primaryContainer else Color(0xF0F4F6F5)
        val activeInk = if (useDynamic) scheme.onPrimaryContainer else Color(0xFF111A16)

        SpinePalette(
            isLight = false,
            ink = baseInk,
            inkMuted = baseInk.copy(alpha = 0.77f),
            inkFaint = baseInk.copy(alpha = 0.44f),
            // Dark smoked-glass M3 Expressive backing ensures glyphs stay razor-sharp even over bright/busy photos
            glassSurface = glassTint.copy(alpha = (0.38f + 0.44f * g).coerceIn(0.38f, 0.82f)),
            glassCard = cardTint.copy(alpha = (0.78f + 0.18f * g).coerceIn(0.78f, 0.96f)),
            glassBorder = borderTint.copy(alpha = (0.20f + 0.22f * g).coerceIn(0.20f, 0.42f)),
            glassActiveBorder = if (useDynamic) scheme.primary.copy(alpha = 0.85f) else Color(0x99FFFFFF),
            glassDropHalo = Color(0x55000000),
            drawerScrim = scrimTint.copy(alpha = (0.72f + 0.20f * g).coerceIn(0.72f, 0.92f)),
            divider = if (useDynamic) scheme.outlineVariant.copy(alpha = 0.42f) else Color(0x26FFFFFF),
            deckBarInactive = baseInk.copy(alpha = 0.30f),
            deckBarActive = if (useDynamic) scheme.primary else Color(0xF2F4F6F5),
            scrubberPillBg = glassTint.copy(alpha = (0.54f + 0.30f * g).coerceIn(0.54f, 0.84f)),
            scrubberActiveBg = activeBg,
            scrubberActiveInk = activeInk,
            accent = scheme.primary,
            onAccent = scheme.onPrimary,
            accentContainer = scheme.primaryContainer,
            onAccentContainer = scheme.onPrimaryContainer,
            secondaryContainer = scheme.secondaryContainer,
            onSecondaryContainer = scheme.onSecondaryContainer,
        )
    }
}

val LocalSpinePalette = staticCompositionLocalOf { buildPalette(isLight = false, glassStrength = 0.65f) }

private fun applyBundleCenterpieceStyle(
    base: SpinePalette,
    bundleStyle: StudioWallpaper?,
    isLight: Boolean,
    glassStrength: Float
): SpinePalette {
    val g = glassStrength.coerceIn(0f, 1f)
    return when (bundleStyle) {
        StudioWallpaper.KINTSUGI_PORCELAIN -> if (isLight) {
            val ivoryCard = Color(0xFFF1EADF)
            val ivorySurface = Color(0xFFF6F0E6)
            val gold = Color(0xFFB88A2C)
            val goldBorder = Color(0xFFC9A452)
            val ink = Color(0xFF1E1A14)
            base.copy(
                ink = ink,
                inkMuted = ink.copy(alpha = 0.72f),
                inkFaint = ink.copy(alpha = 0.44f),
                glassSurface = ivorySurface.copy(alpha = (0.72f + 0.22f * g).coerceIn(0.72f, 0.94f)),
                glassCard = ivoryCard.copy(alpha = (0.86f + 0.10f * g).coerceIn(0.86f, 0.96f)),
                glassBorder = goldBorder.copy(alpha = 0.72f),
                glassActiveBorder = gold.copy(alpha = 0.92f),
                accent = gold,
                onAccent = Color(0xFFFFFCF5),
                accentContainer = Color(0xFFEBD9B3),
                onAccentContainer = Color(0xFF3A2A08)
            )
        } else {
            val obsidianCard = Color(0xFF141519)
            val obsidianSurface = Color(0xFF1A1B21)
            val gold = Color(0xFFE6C17A)
            val goldBorder = Color(0xFFD4AD5A)
            val ink = Color(0xFFF5EFE3)
            base.copy(
                ink = ink,
                inkMuted = ink.copy(alpha = 0.76f),
                inkFaint = ink.copy(alpha = 0.44f),
                glassSurface = obsidianSurface.copy(alpha = (0.64f + 0.26f * g).coerceIn(0.64f, 0.90f)),
                glassCard = obsidianCard.copy(alpha = (0.84f + 0.12f * g).coerceIn(0.84f, 0.96f)),
                glassBorder = goldBorder.copy(alpha = 0.56f),
                glassActiveBorder = gold.copy(alpha = 0.92f),
                accent = gold,
                onAccent = Color(0xFF191408),
                accentContainer = Color(0xFF3A2E14),
                onAccentContainer = Color(0xFFF8E5B8)
            )
        }
        StudioWallpaper.GLASS_AURA -> if (isLight) {
            val frostCard = Color(0xFFEAF4FB)
            val frostSurface = Color(0xFFF1F8FD)
            val cyan = Color(0xFF0EA5E9)
            val ink = Color(0xFF0F1B2B)
            base.copy(
                ink = ink,
                inkMuted = ink.copy(alpha = 0.72f),
                inkFaint = ink.copy(alpha = 0.44f),
                glassSurface = frostSurface.copy(alpha = (0.66f + 0.24f * g).coerceIn(0.66f, 0.90f)),
                glassCard = frostCard.copy(alpha = (0.82f + 0.12f * g).coerceIn(0.82f, 0.94f)),
                glassBorder = Color(0xFF38BDF8).copy(alpha = 0.55f),
                glassActiveBorder = cyan.copy(alpha = 0.90f),
                accent = cyan,
                onAccent = Color.White,
                accentContainer = Color(0xFFCCF0FE),
                onAccentContainer = Color(0xFF082F49)
            )
        } else {
            val prismCard = Color(0xFF0D1526)
            val prismSurface = Color(0xFF121E34)
            val aqua = Color(0xFF5EEAD4)
            val ink = Color(0xFFF0F7FF)
            base.copy(
                ink = ink,
                inkMuted = ink.copy(alpha = 0.78f),
                inkFaint = ink.copy(alpha = 0.46f),
                glassSurface = prismSurface.copy(alpha = (0.58f + 0.28f * g).coerceIn(0.58f, 0.86f)),
                glassCard = prismCard.copy(alpha = (0.80f + 0.14f * g).coerceIn(0.80f, 0.94f)),
                glassBorder = aqua.copy(alpha = 0.48f),
                glassActiveBorder = Color(0xFF67E8F9).copy(alpha = 0.90f),
                accent = aqua,
                onAccent = Color(0xFF06201C),
                accentContainer = Color(0xFF113838),
                onAccentContainer = Color(0xFFCCFBF1)
            )
        }
        StudioWallpaper.BRICKCRAFT_CITY -> if (isLight) {
            val brickCard = Color(0xFFFFF8EC)
            val brickSurface = Color(0xFFF3F8FD)
            val skyBlue = Color(0xFF0284C7)
            val ink = Color(0xFF162436)
            base.copy(
                ink = ink,
                inkMuted = ink.copy(alpha = 0.74f),
                inkFaint = ink.copy(alpha = 0.45f),
                glassSurface = brickSurface.copy(alpha = (0.72f + 0.20f * g).coerceIn(0.72f, 0.92f)),
                glassCard = brickCard.copy(alpha = (0.86f + 0.10f * g).coerceIn(0.86f, 0.96f)),
                glassBorder = Color(0xFFF59E0B).copy(alpha = 0.62f),
                glassActiveBorder = skyBlue.copy(alpha = 0.92f),
                accent = skyBlue,
                onAccent = Color.White,
                accentContainer = Color(0xFFFEF3C7),
                onAccentContainer = Color(0xFF78350F)
            )
        } else {
            val nightBrickCard = Color(0xFF101829)
            val nightBrickSurface = Color(0xFF162036)
            val neonAmber = Color(0xFFFBBF24)
            val ink = Color(0xFFF4F8FF)
            base.copy(
                ink = ink,
                inkMuted = ink.copy(alpha = 0.78f),
                inkFaint = ink.copy(alpha = 0.46f),
                glassSurface = nightBrickSurface.copy(alpha = (0.64f + 0.26f * g).coerceIn(0.64f, 0.90f)),
                glassCard = nightBrickCard.copy(alpha = (0.84f + 0.12f * g).coerceIn(0.84f, 0.96f)),
                glassBorder = Color(0xFF38BDF8).copy(alpha = 0.54f),
                glassActiveBorder = neonAmber.copy(alpha = 0.92f),
                accent = neonAmber,
                onAccent = Color(0xFF1A1405),
                accentContainer = Color(0xFF1E3A5F),
                onAccentContainer = Color(0xFFBAE6FD)
            )
        }
        StudioWallpaper.BOTANICAL_TERRARIUM -> if (isLight) {
            val card = Color(0xFFF3FBF6)
            val surf = Color(0xFFE6F6EC)
            val emerald = Color(0xFF059669)
            val ink = Color(0xFF0D281E)
            base.copy(
                ink = ink,
                inkMuted = ink.copy(alpha = 0.74f),
                inkFaint = ink.copy(alpha = 0.45f),
                glassSurface = surf.copy(alpha = (0.72f + 0.20f * g).coerceIn(0.72f, 0.92f)),
                glassCard = card.copy(alpha = (0.86f + 0.10f * g).coerceIn(0.86f, 0.96f)),
                glassBorder = Color(0xFF10B981).copy(alpha = 0.56f),
                glassActiveBorder = emerald.copy(alpha = 0.92f),
                accent = emerald,
                onAccent = Color.White,
                accentContainer = Color(0xFFD1FAE5),
                onAccentContainer = Color(0xFF064E3B)
            )
        } else {
            val card = Color(0xFF081C16)
            val surf = Color(0xFF0E2920)
            val firefly = Color(0xFFFACC15)
            val ink = Color(0xFFECFDF5)
            base.copy(
                ink = ink,
                inkMuted = ink.copy(alpha = 0.78f),
                inkFaint = ink.copy(alpha = 0.46f),
                glassSurface = surf.copy(alpha = (0.64f + 0.26f * g).coerceIn(0.64f, 0.90f)),
                glassCard = card.copy(alpha = (0.84f + 0.12f * g).coerceIn(0.84f, 0.96f)),
                glassBorder = Color(0xFF34D399).copy(alpha = 0.52f),
                glassActiveBorder = firefly.copy(alpha = 0.92f),
                accent = firefly,
                onAccent = Color(0xFF1A1405),
                accentContainer = Color(0xFF064E3B),
                onAccentContainer = Color(0xFFA7F3D0)
            )
        }
        StudioWallpaper.ANALOG_SYNTH -> if (isLight) {
            val card = Color(0xFFF6F6F7)
            val surf = Color(0xFFE9E9EC)
            val safetyOrange = Color(0xFFEA580C)
            val ink = Color(0xFF18181B)
            base.copy(
                ink = ink,
                inkMuted = ink.copy(alpha = 0.74f),
                inkFaint = ink.copy(alpha = 0.45f),
                glassSurface = surf.copy(alpha = (0.76f + 0.18f * g).coerceIn(0.76f, 0.94f)),
                glassCard = card.copy(alpha = (0.88f + 0.08f * g).coerceIn(0.88f, 0.96f)),
                glassBorder = Color(0xFF71717A).copy(alpha = 0.45f),
                glassActiveBorder = safetyOrange.copy(alpha = 0.92f),
                accent = safetyOrange,
                onAccent = Color.White,
                accentContainer = Color(0xFFFFEDD5),
                onAccentContainer = Color(0xFF7C2D12)
            )
        } else {
            val card = Color(0xFF141418)
            val surf = Color(0xFF1E1E24)
            val ledAmber = Color(0xFFFB923C)
            val ink = Color(0xFFFAFAFA)
            base.copy(
                ink = ink,
                inkMuted = ink.copy(alpha = 0.78f),
                inkFaint = ink.copy(alpha = 0.46f),
                glassSurface = surf.copy(alpha = (0.68f + 0.24f * g).coerceIn(0.68f, 0.92f)),
                glassCard = card.copy(alpha = (0.86f + 0.10f * g).coerceIn(0.86f, 0.96f)),
                glassBorder = Color(0xFF22D3EE).copy(alpha = 0.48f),
                glassActiveBorder = ledAmber.copy(alpha = 0.92f),
                accent = ledAmber,
                onAccent = Color(0xFF1A0D04),
                accentContainer = Color(0xFF27272A),
                onAccentContainer = Color(0xFFFED7AA)
            )
        }
        StudioWallpaper.CELESTIAL_STAINED -> if (isLight) {
            val card = Color(0xFFFFFBF2)
            val surf = Color(0xFFF3F0FA)
            val royalGold = Color(0xFFB45309)
            val ink = Color(0xFF1E1B4B)
            base.copy(
                ink = ink,
                inkMuted = ink.copy(alpha = 0.74f),
                inkFaint = ink.copy(alpha = 0.45f),
                glassSurface = surf.copy(alpha = (0.72f + 0.20f * g).coerceIn(0.72f, 0.92f)),
                glassCard = card.copy(alpha = (0.86f + 0.10f * g).coerceIn(0.86f, 0.96f)),
                glassBorder = Color(0xFFD97706).copy(alpha = 0.56f),
                glassActiveBorder = royalGold.copy(alpha = 0.92f),
                accent = royalGold,
                onAccent = Color.White,
                accentContainer = Color(0xFFFEF3C7),
                onAccentContainer = Color(0xFF78350F)
            )
        } else {
            val card = Color(0xFF110F29)
            val surf = Color(0xFF1B173D)
            val astrolabeGold = Color(0xFFFBBF24)
            val ink = Color(0xFFFEFCE8)
            base.copy(
                ink = ink,
                inkMuted = ink.copy(alpha = 0.78f),
                inkFaint = ink.copy(alpha = 0.46f),
                glassSurface = surf.copy(alpha = (0.64f + 0.26f * g).coerceIn(0.64f, 0.90f)),
                glassCard = card.copy(alpha = (0.84f + 0.12f * g).coerceIn(0.84f, 0.96f)),
                glassBorder = astrolabeGold.copy(alpha = 0.54f),
                glassActiveBorder = Color(0xFF38BDF8).copy(alpha = 0.92f),
                accent = astrolabeGold,
                onAccent = Color(0xFF1C1304),
                accentContainer = Color(0xFF312E81),
                onAccentContainer = Color(0xFFFEF3C7)
            )
        }
        else -> base
    }
}

private fun applyGlassMaterial(
    base: SpinePalette,
    material: com.spinelauncher.data.GlassMaterial,
    isLight: Boolean,
    glassStrength: Float
): SpinePalette {
    val g = glassStrength.coerceIn(0.2f, 1f)
    return when (material) {
        com.spinelauncher.data.GlassMaterial.FROSTED -> base.copy(glassMaterial = material)

        com.spinelauncher.data.GlassMaterial.LIQUID_CRYSTAL -> {
            val surfAlpha = if (isLight) (0.18f + 0.16f * g).coerceIn(0.18f, 0.34f)
            else (0.10f + 0.12f * g).coerceIn(0.10f, 0.22f)
            val cardAlpha = if (isLight) (0.50f + 0.18f * g).coerceIn(0.50f, 0.68f)
            else (0.38f + 0.18f * g).coerceIn(0.38f, 0.56f)
            val scrimAlpha = if (isLight) (0.42f + 0.16f * g).coerceIn(0.42f, 0.58f)
            else (0.36f + 0.16f * g).coerceIn(0.36f, 0.52f)
            val scrubAlpha = if (isLight) (0.22f + 0.14f * g).coerceIn(0.22f, 0.36f)
            else (0.14f + 0.14f * g).coerceIn(0.14f, 0.28f)
            val crystalRim = if (isLight) {
                lerp(Color.White, base.glassBorder.copy(alpha = 1f), 0.25f).copy(alpha = 0.92f)
            } else {
                lerp(Color.White, base.accent, 0.22f).copy(alpha = 0.56f)
            }
            base.copy(
                glassSurface = base.glassSurface.copy(alpha = surfAlpha),
                glassCard = base.glassCard.copy(alpha = cardAlpha),
                glassBorder = crystalRim,
                drawerScrim = base.drawerScrim.copy(alpha = scrimAlpha),
                scrubberPillBg = base.scrubberPillBg.copy(alpha = scrubAlpha),
                glassMaterial = material
            )
        }

        com.spinelauncher.data.GlassMaterial.GHOST_CLEAR -> {
            val surfAlpha = if (isLight) (0.08f + 0.06f * g).coerceIn(0.08f, 0.14f)
            else (0.04f + 0.05f * g).coerceIn(0.04f, 0.09f)
            val cardAlpha = if (isLight) (0.34f + 0.14f * g).coerceIn(0.34f, 0.48f)
            else (0.24f + 0.12f * g).coerceIn(0.24f, 0.36f)
            val scrimAlpha = if (isLight) (0.30f + 0.14f * g).coerceIn(0.30f, 0.44f)
            else (0.24f + 0.14f * g).coerceIn(0.24f, 0.38f)
            val scrubAlpha = if (isLight) (0.12f + 0.08f * g).coerceIn(0.12f, 0.20f)
            else (0.08f + 0.08f * g).coerceIn(0.08f, 0.16f)
            val ghostRim = if (isLight) Color.White.copy(alpha = 0.68f) else Color.White.copy(alpha = 0.36f)
            base.copy(
                glassSurface = base.glassSurface.copy(alpha = surfAlpha),
                glassCard = base.glassCard.copy(alpha = cardAlpha),
                glassBorder = ghostRim,
                drawerScrim = base.drawerScrim.copy(alpha = scrimAlpha),
                scrubberPillBg = base.scrubberPillBg.copy(alpha = scrubAlpha),
                glassMaterial = material
            )
        }
    }
}

@Composable
fun SpineTheme(
    isLight: Boolean,
    glassStrength: Float = 0.65f,
    glassMaterial: com.spinelauncher.data.GlassMaterial = com.spinelauncher.data.GlassMaterial.LIQUID_CRYSTAL,
    materialYouEnabled: Boolean = true,
    bundleStyle: StudioWallpaper? = null,
    isSpanish: Boolean = false,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val dynamicScheme = if (materialYouEnabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        runCatching {
            if (isLight) dynamicLightColorScheme(context) else dynamicDarkColorScheme(context)
        }.getOrNull()
    } else {
        null
    }
    val m3ColorScheme = dynamicScheme ?: fallbackM3Scheme(isLight)
    val bundled = applyBundleCenterpieceStyle(
        base = buildPalette(isLight, glassStrength, dynamicScheme),
        bundleStyle = bundleStyle,
        isLight = isLight,
        glassStrength = glassStrength
    )
    val target = applyGlassMaterial(
        base = bundled,
        material = glassMaterial,
        isLight = isLight,
        glassStrength = glassStrength
    )
    val animSpec = tween<Color>(durationMillis = 320)

    val ink by animateColorAsState(target.ink, animSpec, label = "ink")
    val inkMuted by animateColorAsState(target.inkMuted, animSpec, label = "inkMuted")
    val inkFaint by animateColorAsState(target.inkFaint, animSpec, label = "inkFaint")
    val glassSurface by animateColorAsState(target.glassSurface, animSpec, label = "glassSurface")
    val glassCard by animateColorAsState(target.glassCard, animSpec, label = "glassCard")
    val glassBorder by animateColorAsState(target.glassBorder, animSpec, label = "glassBorder")
    val glassActiveBorder by animateColorAsState(target.glassActiveBorder, animSpec, label = "glassActiveBorder")
    val drawerScrim by animateColorAsState(target.drawerScrim, animSpec, label = "drawerScrim")
    val scrubberActiveBg by animateColorAsState(target.scrubberActiveBg, animSpec, label = "scrubberActiveBg")
    val scrubberActiveInk by animateColorAsState(target.scrubberActiveInk, animSpec, label = "scrubberActiveInk")
    val accent by animateColorAsState(target.accent, animSpec, label = "accent")
    val onAccent by animateColorAsState(target.onAccent, animSpec, label = "onAccent")
    val accentContainer by animateColorAsState(target.accentContainer, animSpec, label = "accentContainer")
    val onAccentContainer by animateColorAsState(target.onAccentContainer, animSpec, label = "onAccentContainer")

    val animatedPalette = target.copy(
        ink = ink,
        inkMuted = inkMuted,
        inkFaint = inkFaint,
        glassSurface = glassSurface,
        glassCard = glassCard,
        glassBorder = glassBorder,
        glassActiveBorder = glassActiveBorder,
        drawerScrim = drawerScrim,
        scrubberActiveBg = scrubberActiveBg,
        scrubberActiveInk = scrubberActiveInk,
        accent = accent,
        onAccent = onAccent,
        accentContainer = accentContainer,
        onAccentContainer = onAccentContainer
    )

    MaterialTheme(
        colorScheme = m3ColorScheme,
        shapes = SpineExpressiveShapes
    ) {
        CompositionLocalProvider(
            LocalSpinePalette provides animatedPalette,
            LocalSpineIsSpanish provides isSpanish
        ) {
            content()
        }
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
    val effectiveLight = if (wallpaper.alwaysLight) true else isLight
    when (wallpaper) {
        StudioWallpaper.LIVE_LIQUID_SILK,
        StudioWallpaper.LIVE_VOLUMETRIC_AURORA,
        StudioWallpaper.LIVE_LIQUID_GLASS,
        StudioWallpaper.LIVE_SOLAR_ECLIPSE -> LiveShaderWallpaperBackdrop(wallpaper, effectiveLight, modifier)
        StudioWallpaper.OBSIDIAN_PEAKS -> ObsidianPeaksBackdrop(effectiveLight, modifier)
        StudioWallpaper.KINTSUGI_PORCELAIN -> KintsugiPorcelainBackdrop(effectiveLight, modifier)
        StudioWallpaper.GLASS_AURA -> GlassAuraBackdrop(effectiveLight, modifier)
        StudioWallpaper.BRICKCRAFT_CITY -> BrickcraftCityBackdrop(effectiveLight, modifier)
        StudioWallpaper.BOTANICAL_TERRARIUM -> BotanicalTerrariumBackdrop(effectiveLight, modifier)
        StudioWallpaper.ANALOG_SYNTH -> AnalogSynthBackdrop(effectiveLight, modifier)
        StudioWallpaper.CELESTIAL_STAINED -> CelestialStainedBackdrop(effectiveLight, modifier)
        StudioWallpaper.NEBULA_AURORA -> NebulaAuroraBackdrop(effectiveLight, modifier)
        StudioWallpaper.EMERALD_GLASS -> EmeraldGlassBackdrop(effectiveLight, modifier)
        StudioWallpaper.SUNLIT_ATRIUM -> SunlitAtriumBackdrop(effectiveLight, modifier)
        StudioWallpaper.OBSIDIAN_RIDGE -> ObsidianRidgeBackdrop(effectiveLight, modifier)
        StudioWallpaper.BOTANICAL_MIST -> BotanicalMistBackdrop(effectiveLight, modifier)
        StudioWallpaper.AMBER_HORIZON -> AmberHorizonBackdrop(effectiveLight, modifier)
        StudioWallpaper.MONOLITH_LINEN -> MonolithLinenBackdrop(effectiveLight, modifier)
        StudioWallpaper.DEEP_AURORA -> DeepAuroraBackdrop(effectiveLight, modifier)
        StudioWallpaper.PORCELAIN_DAWN -> PorcelainDawnBackdrop(modifier)
        StudioWallpaper.SKY_CERAMIC -> SkyCeramicBackdrop(modifier)
        StudioWallpaper.SAGE_TERRACE -> SageTerraceBackdrop(modifier)
        StudioWallpaper.SANDSTONE_MIST -> SandstoneMistBackdrop(modifier)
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
            if (size.width <= 0f || size.height <= 0f) return@Canvas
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
            if (size.width <= 0f || size.height <= 0f) return@Canvas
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
            if (size.width <= 0f || size.height <= 0f) return@Canvas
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
            if (size.width <= 0f || size.height <= 0f) return@Canvas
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
            if (size.width <= 0f || size.height <= 0f) return@Canvas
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
            if (size.width <= 0f || size.height <= 0f) return@Canvas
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

@Composable
private fun PorcelainDawnBackdrop(modifier: Modifier) {
    val bg = listOf(Color(0xFFFFF8F0), Color(0xFFFBE9D7), Color(0xFFF3DAC6))
    Box(modifier = modifier.fillMaxSize().background(Brush.verticalGradient(bg))) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            if (size.width <= 0f || size.height <= 0f) return@Canvas
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(Color(0x70FDBA74), Color.Transparent),
                    Offset(size.width * 0.76f, size.height * 0.24f),
                    size.width * 0.82f
                ),
                center = Offset(size.width * 0.76f, size.height * 0.24f),
                radius = size.width * 0.82f
            )
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(Color(0x55FDA4AF), Color.Transparent),
                    Offset(size.width * 0.20f, size.height * 0.72f),
                    size.width * 0.78f
                ),
                center = Offset(size.width * 0.20f, size.height * 0.72f),
                radius = size.width * 0.78f
            )
        }
    }
}

@Composable
private fun SkyCeramicBackdrop(modifier: Modifier) {
    val bg = listOf(Color(0xFFF4F9FF), Color(0xFFE3F0FC), Color(0xFFD2E5F8))
    Box(modifier = modifier.fillMaxSize().background(Brush.verticalGradient(bg))) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            if (size.width <= 0f || size.height <= 0f) return@Canvas
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(Color(0x667DD3FC), Color.Transparent),
                    Offset(size.width * 0.24f, size.height * 0.22f),
                    size.width * 0.84f
                ),
                center = Offset(size.width * 0.24f, size.height * 0.22f),
                radius = size.width * 0.84f
            )
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(Color(0x52A5B4FC), Color.Transparent),
                    Offset(size.width * 0.82f, size.height * 0.68f),
                    size.width * 0.78f
                ),
                center = Offset(size.width * 0.82f, size.height * 0.68f),
                radius = size.width * 0.78f
            )
        }
    }
}

@Composable
private fun SageTerraceBackdrop(modifier: Modifier) {
    val bg = listOf(Color(0xFFF6FAF5), Color(0xFFE7F1E7), Color(0xFFD7E7D9))
    Box(modifier = modifier.fillMaxSize().background(Brush.verticalGradient(bg))) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            if (size.width <= 0f || size.height <= 0f) return@Canvas
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(Color(0x6286EFAC), Color.Transparent),
                    Offset(size.width * 0.78f, size.height * 0.26f),
                    size.width * 0.76f
                ),
                center = Offset(size.width * 0.78f, size.height * 0.26f),
                radius = size.width * 0.76f
            )
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(Color(0x4E5EEAD4), Color.Transparent),
                    Offset(size.width * 0.18f, size.height * 0.70f),
                    size.width * 0.82f
                ),
                center = Offset(size.width * 0.18f, size.height * 0.70f),
                radius = size.width * 0.82f
            )
        }
    }
}

@Composable
private fun SandstoneMistBackdrop(modifier: Modifier) {
    val bg = listOf(Color(0xFFFAF7F2), Color(0xFFF0E9DE), Color(0xFFE5DBCD))
    Box(modifier = modifier.fillMaxSize().background(Brush.verticalGradient(bg))) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            if (size.width <= 0f || size.height <= 0f) return@Canvas
            drawRect(
                color = Color(0x45FFFFFF),
                topLeft = Offset(size.width * 0.14f, 0f),
                size = Size(size.width * 0.28f, size.height)
            )
            drawRect(
                color = Color(0x188C7A62),
                topLeft = Offset(size.width * 0.56f, 0f),
                size = Size(size.width * 0.26f, size.height)
            )
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(Color(0x52FDE68A), Color.Transparent),
                    Offset(size.width * 0.52f, size.height * 0.30f),
                    size.width * 0.78f
                ),
                center = Offset(size.width * 0.52f, size.height * 0.30f),
                radius = size.width * 0.78f
            )
        }
    }
}

/**
 * High-resolution Obsidian Peaks wallpaper (Mockup #2) — lush layered obsidian mountain peaks
 * with luminous cyan-emerald bioluminescent ridge highlights (and frosted Alpine Mist in Light mode).
 */
@Composable
private fun ObsidianPeaksBackdrop(isLight: Boolean, modifier: Modifier) {
    Image(
        painter = painterResource(
            id = if (isLight) R.drawable.wp_obsidian_peaks_light else R.drawable.wp_obsidian_peaks_dark
        ),
        contentDescription = null,
        contentScale = ContentScale.Crop,
        modifier = modifier.fillMaxSize()
    )
}

/**
 * High-resolution Nebula Aurora wallpaper (Mockup #3) — flowing translucent cyan, emerald &
 * electric-violet silk light waves (with a pearl-aqua-lavender silk edition in Light mode).
 */
@Composable
private fun NebulaAuroraBackdrop(isLight: Boolean, modifier: Modifier) {
    Image(
        painter = painterResource(
            id = if (isLight) R.drawable.wp_nebula_aurora_light else R.drawable.wp_nebula_aurora_dark
        ),
        contentDescription = null,
        contentScale = ContentScale.Crop,
        modifier = modifier.fillMaxSize()
    )
}

/**
 * High-resolution Emerald Glass wallpaper (Mockup #4) — deep obsidian-emerald volumetric frosted
 * glass spheres with luminous seafoam rim caustics (and alabaster-mint glass spheres in Light mode).
 */
@Composable
private fun EmeraldGlassBackdrop(isLight: Boolean, modifier: Modifier) {
    Image(
        painter = painterResource(
            id = if (isLight) R.drawable.wp_emerald_glass_light else R.drawable.wp_emerald_glass_dark
        ),
        contentDescription = null,
        contentScale = ContentScale.Crop,
        modifier = modifier.fillMaxSize()
    )
}

@Composable
private fun KintsugiPorcelainBackdrop(isLight: Boolean, modifier: Modifier) {
    Image(
        painter = painterResource(
            id = if (isLight) R.drawable.wp_kintsugi_porcelain_light else R.drawable.wp_kintsugi_porcelain_dark
        ),
        contentDescription = null,
        contentScale = ContentScale.Crop,
        modifier = modifier.fillMaxSize()
    )
}

@Composable
private fun GlassAuraBackdrop(isLight: Boolean, modifier: Modifier) {
    Image(
        painter = painterResource(
            id = if (isLight) R.drawable.wp_glass_aura_light else R.drawable.wp_glass_aura_dark
        ),
        contentDescription = null,
        contentScale = ContentScale.Crop,
        modifier = modifier.fillMaxSize()
    )
}

@Composable
private fun BrickcraftCityBackdrop(isLight: Boolean, modifier: Modifier) {
    Image(
        painter = painterResource(
            id = if (isLight) R.drawable.wp_brickcraft_city_light else R.drawable.wp_brickcraft_city_dark
        ),
        contentDescription = null,
        contentScale = ContentScale.Crop,
        modifier = modifier.fillMaxSize()
    )
}

@Composable
private fun BotanicalTerrariumBackdrop(isLight: Boolean, modifier: Modifier) {
    Image(
        painter = painterResource(
            id = if (isLight) R.drawable.wp_botanical_terrarium_light else R.drawable.wp_botanical_terrarium_dark
        ),
        contentDescription = null,
        contentScale = ContentScale.Crop,
        modifier = modifier.fillMaxSize()
    )
}

@Composable
private fun AnalogSynthBackdrop(isLight: Boolean, modifier: Modifier) {
    Image(
        painter = painterResource(
            id = if (isLight) R.drawable.wp_analog_synth_light else R.drawable.wp_analog_synth_dark
        ),
        contentDescription = null,
        contentScale = ContentScale.Crop,
        modifier = modifier.fillMaxSize()
    )
}

@Composable
private fun CelestialStainedBackdrop(isLight: Boolean, modifier: Modifier) {
    Image(
        painter = painterResource(
            id = if (isLight) R.drawable.wp_celestial_stained_light else R.drawable.wp_celestial_stained_dark
        ),
        contentDescription = null,
        contentScale = ContentScale.Crop,
        modifier = modifier.fillMaxSize()
    )
}



