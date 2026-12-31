package com.spinelauncher.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddCircleOutline
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.spinelauncher.LauncherUiState
import com.spinelauncher.data.AppEntry
import com.spinelauncher.data.MonochromeIconCache
import com.spinelauncher.data.NotificationPeekItem
import com.spinelauncher.data.T9ThemeStyle
import com.spinelauncher.service.NotificationStateHub
import com.spinelauncher.ui.theme.LocalSpinePalette
import com.spinelauncher.ui.theme.SpineText as Text

internal enum class T9SurfaceDecor {
    NONE,
    PRISM_SHEEN,
    KINTSUGI_VEINS,
    BRICK_STUDS,
    AURORA_RIM,
    SOLAR_CORONA,
    SILK_BRUSH
}

internal data class T9VisualTheme(
    val style: T9ThemeStyle,
    val isLight: Boolean,
    val accentBright: Color,
    val accentDeep: Color,
    val accentText: Color,
    val scrimBrush: Brush,
    val heroFill: Brush,
    val heroBorder: Brush,
    val alertBoxFill: Color,
    val alertBoxBorder: Color,
    val keyFill: Brush,
    val keyLitFill: Brush,
    val keyAlertFill: Brush,
    val keyBorderTop: Color,
    val keyBorderBot: Color,
    val keyLitTop: Color,
    val keyLitBot: Color,
    val queryFill: Brush,
    val switcherFill: Brush,
    val medallionFill: Brush,
    val medallionBorder: Color,
    val decor: T9SurfaceDecor,
    val brickAccents: List<Color> = emptyList()
)

@Composable
internal fun rememberT9VisualTheme(
    style: T9ThemeStyle,
    isLight: Boolean,
    glassMaterial: com.spinelauncher.data.GlassMaterial = com.spinelauncher.data.GlassMaterial.LIQUID_CRYSTAL
): T9VisualTheme {
    return remember(style, isLight, glassMaterial) {
        applyT9GlassMaterial(buildT9VisualTheme(style, isLight), glassMaterial)
    }
}

private fun applyT9GlassMaterial(
    base: T9VisualTheme,
    material: com.spinelauncher.data.GlassMaterial
): T9VisualTheme {
    val isLight = base.isLight
    val accent = base.accentBright
    return when (material) {
        com.spinelauncher.data.GlassMaterial.FROSTED -> base

        com.spinelauncher.data.GlassMaterial.LIQUID_CRYSTAL -> {
            val scrim = if (isLight) {
                Brush.verticalGradient(listOf(Color(0x30EEF6FC), Color(0x46E0EEF8), Color(0x5CD4E6F4)))
            } else {
                Brush.verticalGradient(listOf(Color(0x56060C14), Color(0x6E070E18), Color(0x82050A12)))
            }
            val heroFill = if (isLight) {
                Brush.verticalGradient(listOf(Color(0x58FFFFFF), Color(0x28E2F1FA), accent.copy(alpha = 0.12f)))
            } else {
                Brush.verticalGradient(listOf(Color(0x30FFFFFF), Color(0x160C1522), accent.copy(alpha = 0.14f)))
            }
            val keyFill = if (isLight) {
                Brush.verticalGradient(listOf(Color(0x48FFFFFF), Color(0x1EE2F1FA)))
            } else {
                Brush.verticalGradient(listOf(Color(0x26FFFFFF), Color(0x100A1420), accent.copy(alpha = 0.08f)))
            }
            val queryFill = if (isLight) {
                Brush.verticalGradient(listOf(Color(0x52FFFFFF), Color(0x26E2F1FA)))
            } else {
                Brush.verticalGradient(listOf(Color(0x2AFFFFFF), Color(0x140C1522)))
            }
            val crystalRim = Brush.linearGradient(
                listOf(
                    Color.White.copy(alpha = if (isLight) 0.96f else 0.78f),
                    accent.copy(alpha = if (isLight) 0.55f else 0.62f),
                    Color.White.copy(alpha = if (isLight) 0.72f else 0.34f)
                )
            )
            base.copy(
                scrimBrush = scrim,
                heroFill = heroFill,
                heroBorder = crystalRim,
                keyFill = keyFill,
                keyBorderTop = Color.White.copy(alpha = if (isLight) 0.96f else 0.72f),
                keyBorderBot = accent.copy(alpha = if (isLight) 0.48f else 0.44f),
                queryFill = queryFill,
                switcherFill = queryFill,
                medallionFill = keyFill,
                medallionBorder = Color.White.copy(alpha = if (isLight) 0.92f else 0.66f)
            )
        }

        com.spinelauncher.data.GlassMaterial.GHOST_CLEAR -> {
            val scrim = if (isLight) {
                Brush.verticalGradient(listOf(Color(0x1EFFFFFF), Color(0x32E8F2F8), Color(0x44DCEBF4)))
            } else {
                Brush.verticalGradient(listOf(Color(0x38050A10), Color(0x4E050A10), Color(0x6404080E)))
            }
            val ghostFill = if (isLight) {
                Brush.verticalGradient(listOf(Color(0x24FFFFFF), Color(0x10FFFFFF)))
            } else {
                Brush.verticalGradient(listOf(Color(0x12FFFFFF), Color(0x06FFFFFF)))
            }
            val ghostRim = Brush.verticalGradient(
                listOf(
                    Color.White.copy(alpha = if (isLight) 0.72f else 0.44f),
                    Color.White.copy(alpha = if (isLight) 0.28f else 0.14f)
                )
            )
            base.copy(
                scrimBrush = scrim,
                heroFill = ghostFill,
                heroBorder = ghostRim,
                keyFill = ghostFill,
                keyBorderTop = Color.White.copy(alpha = if (isLight) 0.72f else 0.42f),
                keyBorderBot = Color.White.copy(alpha = if (isLight) 0.24f else 0.14f),
                queryFill = ghostFill,
                switcherFill = ghostFill,
                medallionFill = ghostFill,
                medallionBorder = Color.White.copy(alpha = if (isLight) 0.64f else 0.36f)
            )
        }
    }
}

private fun buildT9VisualTheme(style: T9ThemeStyle, isLight: Boolean): T9VisualTheme {
    return when (style) {
        T9ThemeStyle.LIQUID_PRISM -> if (isLight) {
            val accent = Color(0xFF0EA5E9)
            val deep = Color(0xFF6366F1)
            T9VisualTheme(
                style = style,
                isLight = true,
                accentBright = accent,
                accentDeep = deep,
                accentText = Color(0xFF0369A1),
                scrimBrush = Brush.verticalGradient(listOf(Color(0x6CE4F2FE), Color(0x84D5E8FA), Color(0x9ECBDDF8))),
                heroFill = Brush.verticalGradient(listOf(Color(0xD4FFFFFF), Color(0xA8D6EEFF))),
                heroBorder = Brush.linearGradient(listOf(Color(0xFF38BDF8), Color(0xFFA78BFA), Color(0xFFFFFFFF))),
                alertBoxFill = Color(0x55E0F2FE),
                alertBoxBorder = Color(0x8838BDF8),
                keyFill = Brush.verticalGradient(listOf(Color(0xAAFFFFFF), Color(0x78CBE6FA))),
                keyLitFill = Brush.linearGradient(listOf(Color(0xFF38BDF8), Color(0xFF818CF8))),
                keyAlertFill = Brush.verticalGradient(listOf(Color(0xCCBAE6FD), Color(0xB8C7D2FE))),
                keyBorderTop = Color(0xF0FFFFFF),
                keyBorderBot = Color(0x7038BDF8),
                keyLitTop = Color(0xFFF0F9FF),
                keyLitBot = Color(0xFF38BDF8),
                queryFill = Brush.verticalGradient(listOf(Color(0xB4FFFFFF), Color(0x82D2E9FC))),
                switcherFill = Brush.verticalGradient(listOf(Color(0xB8FFFFFF), Color(0x8AD0E6FA))),
                medallionFill = Brush.verticalGradient(listOf(Color(0xC2FFFFFF), Color(0x90CFE7FB))),
                medallionBorder = Color(0xAA38BDF8),
                decor = T9SurfaceDecor.PRISM_SHEEN
            )
        } else {
            val accent = Color(0xFF5EEAD4)
            val deep = Color(0xFF6366F1)
            T9VisualTheme(
                style = style,
                isLight = false,
                accentBright = accent,
                accentDeep = deep,
                accentText = Color(0xFF67E8F9),
                scrimBrush = Brush.verticalGradient(listOf(Color(0xA6081020), Color(0xC2091226), Color(0xD8060C1A))),
                heroFill = Brush.verticalGradient(listOf(Color(0x921B2E4E), Color(0xAE0D182D))),
                heroBorder = Brush.linearGradient(listOf(Color(0xCC67E8F9), Color(0xAA818CF8), Color(0x665EEAD4))),
                alertBoxFill = Color(0x55132645),
                alertBoxBorder = Color(0x8867E8F9),
                keyFill = Brush.verticalGradient(listOf(Color(0x7C223656), Color(0x96101B32))),
                keyLitFill = Brush.linearGradient(listOf(Color(0xFF22D3EE), Color(0xFF6366F1))),
                keyAlertFill = Brush.verticalGradient(listOf(Color(0xC81A4B5C), Color(0xDC132347))),
                keyBorderTop = Color(0x8867E8F9),
                keyBorderBot = Color(0x44818CF8),
                keyLitTop = Color(0xFFCFFAFE),
                keyLitBot = Color(0xFF818CF8),
                queryFill = Brush.verticalGradient(listOf(Color(0x821B2D4B), Color(0x9C0E182C))),
                switcherFill = Brush.verticalGradient(listOf(Color(0x861A2B48), Color(0xA40C1528))),
                medallionFill = Brush.verticalGradient(listOf(Color(0x8E1E3354), Color(0xA4101C33))),
                medallionBorder = Color(0x8867E8F9),
                decor = T9SurfaceDecor.PRISM_SHEEN
            )
        }

        T9ThemeStyle.KINTSUGI_GOLD -> if (isLight) {
            val gold = Color(0xFFC59636)
            val goldDeep = Color(0xFF9A6F1C)
            T9VisualTheme(
                style = style,
                isLight = true,
                accentBright = gold,
                accentDeep = goldDeep,
                accentText = Color(0xFF8C6214),
                scrimBrush = Brush.verticalGradient(listOf(Color(0x74F4ECE0), Color(0x8EECE1CF), Color(0xA6E4D6BE))),
                heroFill = Brush.verticalGradient(listOf(Color(0xE8FBF6EE), Color(0xD4EFE4D2))),
                heroBorder = Brush.linearGradient(listOf(Color(0xFFE5C16A), Color(0xFFB88A2C), Color(0xFFF3DC9B))),
                alertBoxFill = Color(0x66EFE1C6),
                alertBoxBorder = Color(0xAAC9A452),
                keyFill = Brush.verticalGradient(listOf(Color(0xD6FAF4EA), Color(0xBCECE0CD))),
                keyLitFill = Brush.verticalGradient(listOf(Color(0xFFD9AE4E), Color(0xFFA67921))),
                keyAlertFill = Brush.verticalGradient(listOf(Color(0xDCF3E2BA), Color(0xCCE3C98D))),
                keyBorderTop = Color(0xE6DFBE72),
                keyBorderBot = Color(0x88B88A2C),
                keyLitTop = Color(0xFFFFF5D6),
                keyLitBot = Color(0xFFB88A2C),
                queryFill = Brush.verticalGradient(listOf(Color(0xDAF8F1E5), Color(0xC2EAE0CE))),
                switcherFill = Brush.verticalGradient(listOf(Color(0xDCF7EFE2), Color(0xC6E8DBC6))),
                medallionFill = Brush.verticalGradient(listOf(Color(0xE2FAF4E9), Color(0xCAEBE0CE))),
                medallionBorder = Color(0xB8C9A452),
                decor = T9SurfaceDecor.KINTSUGI_VEINS
            )
        } else {
            val gold = Color(0xFFE8C478)
            val goldDeep = Color(0xFFB58932)
            T9VisualTheme(
                style = style,
                isLight = false,
                accentBright = gold,
                accentDeep = goldDeep,
                accentText = Color(0xFFF3D58D),
                scrimBrush = Brush.verticalGradient(listOf(Color(0xAE0D0E12), Color(0xC8101116), Color(0xDC0A0B0F))),
                heroFill = Brush.verticalGradient(listOf(Color(0xC423242B), Color(0xDA131419))),
                heroBorder = Brush.linearGradient(listOf(Color(0xD8F2D28B), Color(0x99B88A2C), Color(0xCCE8C478))),
                alertBoxFill = Color(0x66272116),
                alertBoxBorder = Color(0x99E6C17A),
                keyFill = Brush.verticalGradient(listOf(Color(0xA824252C), Color(0xC214151A))),
                keyLitFill = Brush.verticalGradient(listOf(Color(0xFFE8C478), Color(0xFFB58932))),
                keyAlertFill = Brush.verticalGradient(listOf(Color(0xCC44351A), Color(0xDC2A200E))),
                keyBorderTop = Color(0x9CE8C478),
                keyBorderBot = Color(0x4CB88A2C),
                keyLitTop = Color(0xFFFFF2CC),
                keyLitBot = Color(0xFFD4AD5A),
                queryFill = Brush.verticalGradient(listOf(Color(0xAC22232A), Color(0xC4131419))),
                switcherFill = Brush.verticalGradient(listOf(Color(0xB4202128), Color(0xCC121318))),
                medallionFill = Brush.verticalGradient(listOf(Color(0xBA25262E), Color(0xCE14151B))),
                medallionBorder = Color(0x9CE6C17A),
                decor = T9SurfaceDecor.KINTSUGI_VEINS
            )
        }

        T9ThemeStyle.BRICKCRAFT_3D -> {
            val brickPalette = listOf(
                Color(0xFFE53935), // Classic Brick Red
                Color(0xFF1E88E5), // Toy Cobalt Blue
                Color(0xFF43A047), // Brick Meadow Green
                Color(0xFFF9A825)  // Sunny Brick Yellow
            )
            if (isLight) {
                T9VisualTheme(
                    style = style,
                    isLight = true,
                    accentBright = Color(0xFF2563EB),
                    accentDeep = Color(0xFF1D4ED8),
                    accentText = Color(0xFF1D4ED8),
                    scrimBrush = Brush.verticalGradient(listOf(Color(0x70E6F0FC), Color(0x8AD7E7FA), Color(0xA4C8DDF6))),
                    heroFill = Brush.verticalGradient(listOf(Color(0xEEFFFFFF), Color(0xDAE8F1FB))),
                    heroBorder = Brush.linearGradient(listOf(Color(0xFFEF4444), Color(0xFFF59E0B), Color(0xFF3B82F6))),
                    alertBoxFill = Color(0x66FEF3C7),
                    alertBoxBorder = Color(0xCCF59E0B),
                    keyFill = Brush.verticalGradient(listOf(Color(0xE8FFFFFF), Color(0xCEDBE8F7))),
                    keyLitFill = Brush.verticalGradient(listOf(Color(0xFF3B82F6), Color(0xFF1D4ED8))),
                    keyAlertFill = Brush.verticalGradient(listOf(Color(0xE6FEF08A), Color(0xDCFDE047))),
                    keyBorderTop = Color(0xFFFFFFFF),
                    keyBorderBot = Color(0x8894A3B8),
                    keyLitTop = Color(0xFF93C5FD),
                    keyLitBot = Color(0xFF1E40AF),
                    queryFill = Brush.verticalGradient(listOf(Color(0xE4FFFFFF), Color(0xCCDFEBF8))),
                    switcherFill = Brush.verticalGradient(listOf(Color(0xE8FFFFFF), Color(0xD0DCE8F6))),
                    medallionFill = Brush.verticalGradient(listOf(Color(0xECFFFFFF), Color(0xD4E2EEFA))),
                    medallionBorder = Color(0xBB3B82F6),
                    decor = T9SurfaceDecor.BRICK_STUDS,
                    brickAccents = brickPalette
                )
            } else {
                T9VisualTheme(
                    style = style,
                    isLight = false,
                    accentBright = Color(0xFF38BDF8),
                    accentDeep = Color(0xFF2563EB),
                    accentText = Color(0xFF60A5FA),
                    scrimBrush = Brush.verticalGradient(listOf(Color(0xAA0C1322), Color(0xC60B111E), Color(0xDC080D18))),
                    heroFill = Brush.verticalGradient(listOf(Color(0xC81E2B44), Color(0xDC111A2C))),
                    heroBorder = Brush.linearGradient(listOf(Color(0xFFEF4444), Color(0xFFFACC15), Color(0xFF38BDF8))),
                    alertBoxFill = Color(0x663B280A),
                    alertBoxBorder = Color(0xCCFACC15),
                    keyFill = Brush.verticalGradient(listOf(Color(0xB424334E), Color(0xCA141E32))),
                    keyLitFill = Brush.verticalGradient(listOf(Color(0xFF3B82F6), Color(0xFF1D4ED8))),
                    keyAlertFill = Brush.verticalGradient(listOf(Color(0xD4B45309), Color(0xE278350F))),
                    keyBorderTop = Color(0x66FFFFFF),
                    keyBorderBot = Color(0x880B1220),
                    keyLitTop = Color(0xFF93C5FD),
                    keyLitBot = Color(0xFF1D4ED8),
                    queryFill = Brush.verticalGradient(listOf(Color(0xB41E2B44), Color(0xCC11192B))),
                    switcherFill = Brush.verticalGradient(listOf(Color(0xB81D2940), Color(0xD2101727))),
                    medallionFill = Brush.verticalGradient(listOf(Color(0xC2243452), Color(0xD6131E33))),
                    medallionBorder = Color(0xAA38BDF8),
                    decor = T9SurfaceDecor.BRICK_STUDS,
                    brickAccents = brickPalette
                )
            }
        }

        T9ThemeStyle.VOLUMETRIC_AURORA -> if (isLight) {
            T9VisualTheme(
                style = style,
                isLight = true,
                accentBright = Color(0xFF10B981),
                accentDeep = Color(0xFF0891B2),
                accentText = Color(0xFF047857),
                scrimBrush = Brush.verticalGradient(listOf(Color(0x6EE0F7F4), Color(0x86D1EEF2), Color(0x9EC8E4F2))),
                heroFill = Brush.verticalGradient(listOf(Color(0xD0FFFFFF), Color(0xA4CFF4EE))),
                heroBorder = Brush.linearGradient(listOf(Color(0xFF10B981), Color(0xFF06B6D4), Color(0xFF8B5CF6))),
                alertBoxFill = Color(0x55D1FAE5),
                alertBoxBorder = Color(0x8810B981),
                keyFill = Brush.verticalGradient(listOf(Color(0xA4FFFFFF), Color(0x74CBECEB))),
                keyLitFill = Brush.linearGradient(listOf(Color(0xFF10B981), Color(0xFF06B6D4))),
                keyAlertFill = Brush.verticalGradient(listOf(Color(0xCCA7F3D0), Color(0xB8A5F3FC))),
                keyBorderTop = Color(0xECFFFFFF),
                keyBorderBot = Color(0x6606B6D4),
                keyLitTop = Color(0xFFD1FAE5),
                keyLitBot = Color(0xFF06B6D4),
                queryFill = Brush.verticalGradient(listOf(Color(0xACFFFFFF), Color(0x80CBECEB))),
                switcherFill = Brush.verticalGradient(listOf(Color(0xB4FFFFFF), Color(0x88C8EAEB))),
                medallionFill = Brush.verticalGradient(listOf(Color(0xBEFFFFFF), Color(0x8ECAECEB))),
                medallionBorder = Color(0x9910B981),
                decor = T9SurfaceDecor.AURORA_RIM
            )
        } else {
            T9VisualTheme(
                style = style,
                isLight = false,
                accentBright = Color(0xFF34D399),
                accentDeep = Color(0xFF06B6D4),
                accentText = Color(0xFF34D399),
                scrimBrush = Brush.verticalGradient(listOf(Color(0xA8051418), Color(0xC206121C), Color(0xDA050D17))),
                heroFill = Brush.verticalGradient(listOf(Color(0x9610323C), Color(0xB4091B26))),
                heroBorder = Brush.linearGradient(listOf(Color(0xCC34D399), Color(0xBB22D3EE), Color(0x99A78BFA))),
                alertBoxFill = Color(0x550D383A),
                alertBoxBorder = Color(0x9934D399),
                keyFill = Brush.verticalGradient(listOf(Color(0x7A12303A), Color(0x96091A24))),
                keyLitFill = Brush.linearGradient(listOf(Color(0xFF34D399), Color(0xFF06B6D4))),
                keyAlertFill = Brush.verticalGradient(listOf(Color(0xCE145349), Color(0xDE0E3B4A))),
                keyBorderTop = Color(0x8834D399),
                keyBorderBot = Color(0x44A78BFA),
                keyLitTop = Color(0xFFA7F3D0),
                keyLitBot = Color(0xFF22D3EE),
                queryFill = Brush.verticalGradient(listOf(Color(0x84112E38), Color(0x9E091922))),
                switcherFill = Brush.verticalGradient(listOf(Color(0x8A102B35), Color(0xA6081620))),
                medallionFill = Brush.verticalGradient(listOf(Color(0x9212333D), Color(0xA8091B25))),
                medallionBorder = Color(0x9934D399),
                decor = T9SurfaceDecor.AURORA_RIM
            )
        }

        T9ThemeStyle.SOLAR_ECLIPSE -> if (isLight) {
            T9VisualTheme(
                style = style,
                isLight = true,
                accentBright = Color(0xFFEA580C),
                accentDeep = Color(0xFFC2410C),
                accentText = Color(0xFFC2410C),
                scrimBrush = Brush.verticalGradient(listOf(Color(0x70FDF2E9), Color(0x8AF9E4D2), Color(0xA2F3D4BA))),
                heroFill = Brush.verticalGradient(listOf(Color(0xDCFFFBF7), Color(0xB8F9E6D4))),
                heroBorder = Brush.linearGradient(listOf(Color(0xFFF59E0B), Color(0xFFEA580C), Color(0xFFFDE68A))),
                alertBoxFill = Color(0x55FFEDD5),
                alertBoxBorder = Color(0x99F97316),
                keyFill = Brush.verticalGradient(listOf(Color(0xB8FFFDF9), Color(0x8CF6DFCA))),
                keyLitFill = Brush.verticalGradient(listOf(Color(0xFFF97316), Color(0xFFEA580C))),
                keyAlertFill = Brush.verticalGradient(listOf(Color(0xDCFED7AA), Color(0xCCFDBA74))),
                keyBorderTop = Color(0xF0FFFFFF),
                keyBorderBot = Color(0x66EA580C),
                keyLitTop = Color(0xFFFFEDD5),
                keyLitBot = Color(0xFFEA580C),
                queryFill = Brush.verticalGradient(listOf(Color(0xBEFFFBF6), Color(0x92F5DEC9))),
                switcherFill = Brush.verticalGradient(listOf(Color(0xC2FFFBF5), Color(0x96F4DBC5))),
                medallionFill = Brush.verticalGradient(listOf(Color(0xCCFFFBF6), Color(0x9CF5DFCA))),
                medallionBorder = Color(0xAAEA580C),
                decor = T9SurfaceDecor.SOLAR_CORONA
            )
        } else {
            T9VisualTheme(
                style = style,
                isLight = false,
                accentBright = Color(0xFFFB923C),
                accentDeep = Color(0xFFEA580C),
                accentText = Color(0xFFFDBA74),
                scrimBrush = Brush.verticalGradient(listOf(Color(0xAE140B07), Color(0xC8110906), Color(0xDC0B0604))),
                heroFill = Brush.verticalGradient(listOf(Color(0xAE2D1B12), Color(0xCA170E09))),
                heroBorder = Brush.linearGradient(listOf(Color(0xDDFBBF24), Color(0xBBF97316), Color(0x55EA580C))),
                alertBoxFill = Color(0x663B1E0D),
                alertBoxBorder = Color(0xAAFB923C),
                keyFill = Brush.verticalGradient(listOf(Color(0x8C2C1B12), Color(0xA8160D08))),
                keyLitFill = Brush.verticalGradient(listOf(Color(0xFFF59E0B), Color(0xFFEA580C))),
                keyAlertFill = Brush.verticalGradient(listOf(Color(0xD05A2910), Color(0xDE381608))),
                keyBorderTop = Color(0x99FBBF24),
                keyBorderBot = Color(0x44EA580C),
                keyLitTop = Color(0xFFFEF3C7),
                keyLitBot = Color(0xFFEA580C),
                queryFill = Brush.verticalGradient(listOf(Color(0x922A1911), Color(0xAC150C08))),
                switcherFill = Brush.verticalGradient(listOf(Color(0x98281810), Color(0xB4130B07))),
                medallionFill = Brush.verticalGradient(listOf(Color(0x9E2D1B12), Color(0xB6170E09))),
                medallionBorder = Color(0xAAFB923C),
                decor = T9SurfaceDecor.SOLAR_CORONA
            )
        }

        T9ThemeStyle.OBSIDIAN_SILK -> if (isLight) {
            T9VisualTheme(
                style = style,
                isLight = true,
                accentBright = Color(0xFF0284C7),
                accentDeep = Color(0xFF0369A1),
                accentText = Color(0xFF0369A1),
                scrimBrush = Brush.verticalGradient(listOf(Color(0x70EEF2F6), Color(0x8AE2E8F0), Color(0xA2CBD5E1))),
                heroFill = Brush.verticalGradient(listOf(Color(0xDCFFFFFF), Color(0xB2E2E8F0))),
                heroBorder = Brush.verticalGradient(listOf(Color(0xFFFFFFFF), Color(0x8894A3B8))),
                alertBoxFill = Color(0x55E2E8F0),
                alertBoxBorder = Color(0x8864748B),
                keyFill = Brush.verticalGradient(listOf(Color(0xBCFFFFFF), Color(0x8AD5DFE9))),
                keyLitFill = Brush.verticalGradient(listOf(Color(0xFF0284C7), Color(0xFF0369A1))),
                keyAlertFill = Brush.verticalGradient(listOf(Color(0xCCBAE6FD), Color(0xB893C5FD))),
                keyBorderTop = Color(0xF2FFFFFF),
                keyBorderBot = Color(0x6664748B),
                keyLitTop = Color(0xFFE0F2FE),
                keyLitBot = Color(0xFF0284C7),
                queryFill = Brush.verticalGradient(listOf(Color(0xC2FFFFFF), Color(0x92DCE4EE))),
                switcherFill = Brush.verticalGradient(listOf(Color(0xC6FFFFFF), Color(0x96D8E1EC))),
                medallionFill = Brush.verticalGradient(listOf(Color(0xCEFFFFFF), Color(0x9CDCE4EE))),
                medallionBorder = Color(0x8864748B),
                decor = T9SurfaceDecor.SILK_BRUSH
            )
        } else {
            val moltenGold = Color(0xFFFDE68A)
            T9VisualTheme(
                style = style,
                isLight = false,
                accentBright = moltenGold,
                accentDeep = Color(0xFFD97706),
                accentText = moltenGold,
                scrimBrush = Brush.verticalGradient(listOf(Color(0xAC0A0D12), Color(0xC60B0E14), Color(0xDC07090D))),
                heroFill = Brush.verticalGradient(listOf(Color(0xB0242A34), Color(0xCC12161D))),
                heroBorder = Brush.verticalGradient(listOf(Color(0x99FDE68A), Color(0x3894A3B8))),
                alertBoxFill = Color(0x55222730),
                alertBoxBorder = Color(0x88FDE68A),
                keyFill = Brush.verticalGradient(listOf(Color(0x90252C36), Color(0xAA13171F))),
                keyLitFill = Brush.verticalGradient(listOf(Color(0xFFFDE68A), Color(0xFFD97706))),
                keyAlertFill = Brush.verticalGradient(listOf(Color(0xC83E3522), Color(0xDC231D11))),
                keyBorderTop = Color(0x70E2E8F0),
                keyBorderBot = Color(0x2894A3B8),
                keyLitTop = Color(0xFFFEF9C3),
                keyLitBot = Color(0xFFF59E0B),
                queryFill = Brush.verticalGradient(listOf(Color(0x96222832), Color(0xB012161D))),
                switcherFill = Brush.verticalGradient(listOf(Color(0x9C202630), Color(0xB610141B))),
                medallionFill = Brush.verticalGradient(listOf(Color(0xA4252B36), Color(0xBC13171F))),
                medallionBorder = Color(0x7CFDE68A),
                decor = T9SurfaceDecor.SILK_BRUSH
            )
        }

        // DEFAULT_GLASS (and AUTO_MATCH fallback)
        else -> if (isLight) {
            T9VisualTheme(
                style = T9ThemeStyle.DEFAULT_GLASS,
                isLight = true,
                accentBright = Color(0xFF3AE3A5),
                accentDeep = Color(0xFF14B881),
                accentText = Color(0xFF047857),
                scrimBrush = Brush.verticalGradient(listOf(Color(0x6CE8F1F5), Color(0x82D8E6EE), Color(0x9AC8DAE4))),
                heroFill = Brush.verticalGradient(listOf(Color(0xC6FFFFFF), Color(0x9AD8E7EC))),
                heroBorder = Brush.verticalGradient(listOf(Color(0xF5FFFFFF), Color(0x5CFFFFFF))),
                alertBoxFill = Color(0x50D1FAE5),
                alertBoxBorder = Color(0x8814B881),
                keyFill = Brush.verticalGradient(listOf(Color(0x94FFFFFF), Color(0x64CFE0E8))),
                keyLitFill = Brush.verticalGradient(listOf(Color(0xEB3AE3A5), Color(0xF514B881))),
                keyAlertFill = Brush.verticalGradient(listOf(Color(0xCCA7F3D0), Color(0xB86EE7B7))),
                keyBorderTop = Color(0xF0FFFFFF),
                keyBorderBot = Color(0x4594A3B8),
                keyLitTop = Color(0xD8A7F3D0),
                keyLitBot = Color(0xEB3AE3A5),
                queryFill = Brush.verticalGradient(listOf(Color(0x9CFFFFFF), Color(0x76D8E7EC))),
                switcherFill = Brush.verticalGradient(listOf(Color(0xA8FFFFFF), Color(0x82D4E4E8))),
                medallionFill = Brush.verticalGradient(listOf(Color(0xB8FFFFFF), Color(0x8CD6E6EC))),
                medallionBorder = Color(0xD8FFFFFF),
                decor = T9SurfaceDecor.NONE
            )
        } else {
            T9VisualTheme(
                style = T9ThemeStyle.DEFAULT_GLASS,
                isLight = false,
                accentBright = Color(0xFF3AE3A5),
                accentDeep = Color(0xFF14B881),
                accentText = Color(0xFF3AE3A5),
                scrimBrush = Brush.verticalGradient(listOf(Color(0xA40A1118), Color(0xBD080E15), Color(0xD2060B11))),
                heroFill = Brush.verticalGradient(listOf(Color(0x8C3E5260), Color(0xA61D2933))),
                heroBorder = Brush.verticalGradient(listOf(Color(0x70FFFFFF), Color(0x20FFFFFF))),
                alertBoxFill = Color(0x5512342C),
                alertBoxBorder = Color(0x883AE3A5),
                keyFill = Brush.verticalGradient(listOf(Color(0x6C384858), Color(0x881A2430))),
                keyLitFill = Brush.verticalGradient(listOf(Color(0xEB3AE3A5), Color(0xF514B881))),
                keyAlertFill = Brush.verticalGradient(listOf(Color(0xD2377561), Color(0xDE13382F))),
                keyBorderTop = Color(0x57FFFFFF),
                keyBorderBot = Color(0x14FFFFFF),
                keyLitTop = Color(0xD8A7F3D0),
                keyLitBot = Color(0xEB3AE3A5),
                queryFill = Brush.verticalGradient(listOf(Color(0x702B3946), Color(0x8817212B))),
                switcherFill = Brush.verticalGradient(listOf(Color(0x78283642), Color(0x98131D26))),
                medallionFill = Brush.verticalGradient(listOf(Color(0x7C384B5A), Color(0x961A2530))),
                medallionBorder = Color(0x55FFFFFF),
                decor = T9SurfaceDecor.NONE
            )
        }
    }
}

/**
 * Draws procedural bespoke surface accents matching each wallpaper & setup bundle
 * (3D Brickcraft studs, Kintsugi 24k gold hairline veins, Liquid Prism refraction, etc.).
 */
internal fun Modifier.t9SurfaceDecoration(
    theme: T9VisualTheme,
    seed: Int = 0,
    isHero: Boolean = false
): Modifier = drawBehind {
    when (theme.decor) {
        T9SurfaceDecor.NONE -> Unit

        T9SurfaceDecor.BRICK_STUDS -> {
            val studR = if (isHero) 4.5.dp.toPx() else 3.8.dp.toPx()
            val insetX = if (isHero) 18.dp.toPx() else 12.dp.toPx()
            val insetY = if (isHero) 10.dp.toPx() else 9.dp.toPx()
            val centers = if (isHero) {
                listOf(
                    Offset(insetX, insetY),
                    Offset(insetX + studR * 3.2f, insetY),
                    Offset(size.width - insetX - studR * 3.2f, insetY),
                    Offset(size.width - insetX, insetY)
                )
            } else {
                listOf(
                    Offset(insetX, insetY),
                    Offset(size.width - insetX, insetY)
                )
            }
            val studTint = theme.brickAccents.getOrNull(seed % theme.brickAccents.size.coerceAtLeast(1))
                ?: theme.accentBright
            val baseAlpha = if (theme.isLight) 0.22f else 0.26f
            centers.forEach { c ->
                // Soft drop shadow beneath raised brick stud
                drawCircle(
                    color = Color.Black.copy(alpha = if (theme.isLight) 0.12f else 0.34f),
                    radius = studR,
                    center = Offset(c.x, c.y + 1.4.dp.toPx())
                )
                // Glossy brick stud body
                drawCircle(
                    color = studTint.copy(alpha = baseAlpha),
                    radius = studR,
                    center = c
                )
                // Specular rim ring
                drawCircle(
                    color = Color.White.copy(alpha = if (theme.isLight) 0.55f else 0.28f),
                    radius = studR,
                    center = c,
                    style = Stroke(width = 0.9.dp.toPx())
                )
                // Top-left glossy dot highlight
                drawCircle(
                    color = Color.White.copy(alpha = if (theme.isLight) 0.65f else 0.38f),
                    radius = studR * 0.32f,
                    center = Offset(c.x - studR * 0.3f, c.y - studR * 0.3f)
                )
            }
        }

        T9SurfaceDecor.KINTSUGI_VEINS -> {
            val gold = if (theme.isLight) Color(0xFFB88A2C) else Color(0xFFE8C478)
            val flip = (seed % 2 == 0)
            val startX = if (flip) size.width * 0.08f else size.width * 0.92f
            val midX = if (flip) size.width * 0.42f else size.width * 0.56f
            val endX = if (flip) size.width * 0.86f else size.width * 0.14f
            val path = Path().apply {
                moveTo(startX, 0f)
                lineTo(midX, size.height * (0.38f + (seed % 3) * 0.08f))
                lineTo(midX + (if (flip) 12.dp.toPx() else -12.dp.toPx()), size.height * 0.64f)
                lineTo(endX, size.height)
            }
            // Soft gold glow under-stroke
            drawPath(
                path = path,
                color = gold.copy(alpha = if (theme.isLight) 0.18f else 0.22f),
                style = Stroke(width = 3.2.dp.toPx(), cap = StrokeCap.Round)
            )
            // Crisp 24k gold hairline crack
            drawPath(
                path = path,
                color = gold.copy(alpha = if (theme.isLight) 0.48f else 0.56f),
                style = Stroke(width = 1.dp.toPx(), cap = StrokeCap.Round)
            )
        }

        T9SurfaceDecor.PRISM_SHEEN -> {
            val sheen = Brush.linearGradient(
                colors = listOf(
                    Color.Transparent,
                    Color.White.copy(alpha = if (theme.isLight) 0.38f else 0.12f),
                    theme.accentBright.copy(alpha = if (theme.isLight) 0.14f else 0.12f),
                    Color.Transparent
                ),
                start = Offset(0f, 0f),
                end = Offset(size.width * 0.85f, size.height)
            )
            drawRect(brush = sheen)
        }

        T9SurfaceDecor.AURORA_RIM -> {
            val aurora = Brush.horizontalGradient(
                colors = listOf(
                    Color(0x0034D399),
                    Color(0x4034D399),
                    Color(0x4822D3EE),
                    Color(0x38A78BFA),
                    Color(0x00A78BFA)
                )
            )
            drawRect(
                brush = aurora,
                size = size.copy(height = (size.height * 0.32f).coerceAtLeast(10.dp.toPx()))
            )
        }

        T9SurfaceDecor.SOLAR_CORONA -> {
            val glow = Brush.radialGradient(
                colors = listOf(
                    Color(0x44FBBF24),
                    Color(0x22EA580C),
                    Color.Transparent
                ),
                center = Offset(size.width * 0.85f, 0f),
                radius = size.width * 0.72f
            )
            drawRect(brush = glow)
        }

        T9SurfaceDecor.SILK_BRUSH -> {
            drawLine(
                brush = Brush.horizontalGradient(
                    listOf(
                        Color.Transparent,
                        theme.accentBright.copy(alpha = if (theme.isLight) 0.35f else 0.48f),
                        Color.Transparent
                    )
                ),
                start = Offset(size.width * 0.12f, 1.dp.toPx()),
                end = Offset(size.width * 0.88f, 1.dp.toPx()),
                strokeWidth = 1.2.dp.toPx()
            )
        }
    }
}

/**
 * Highlights the matched prefix letters of an app name in the active T9 theme accent color.
 */
internal fun buildMatchedT9Label(
    label: String,
    t9Digits: String,
    accentColor: Color,
    defaultColor: Color
): AnnotatedString {
    if (t9Digits.isEmpty()) return AnnotatedString(label)
    val matchLen = t9Digits.length.coerceAtMost(label.length)
    return buildAnnotatedString {
        withStyle(SpanStyle(color = accentColor, fontWeight = FontWeight.Bold)) {
            append(label.substring(0, matchLen))
        }
        if (matchLen < label.length) {
            withStyle(SpanStyle(color = defaultColor)) {
                append(label.substring(matchLen))
            }
        }
    }
}

/**
 * Option #2: Holographic Split-Stage + Alert Peek
 * - Spacious floating Hero Card with matched-letter highlighting, live inline Alert Peek
 *   notification preview (with 1-tap Open), and clean inline action pills.
 * - Horizontal Circular Icon Carousel right below for the next matching apps with
 *   themed medallions, unread dots, and matched-letter labels.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun T9HolographicSplitStage(
    orderedMatches: List<AppEntry>,
    t9Digits: String,
    alertCounts: Map<String, Int>,
    notificationsByPackage: Map<String, NotificationPeekItem>,
    t9Theme: T9VisualTheme,
    state: LauncherUiState,
    iconCache: MonochromeIconCache,
    activeDeckAppIds: Set<String>,
    actionMenuAppId: String?,
    onToggleActionMenu: (String?) -> Unit,
    onLaunchApp: (AppEntry) -> Unit,
    onSetT9Pin: (String, String?) -> Unit = { _, _ -> },
    onToggleAppInActiveDeck: (String) -> Unit,
    onRenameApp: (String) -> Unit,
    onOpenAppInfo: (AppEntry) -> Unit,
    onHideApp: (String) -> Unit,
    onUninstallApp: (AppEntry) -> Unit,
    modifier: Modifier = Modifier
) {
    if (orderedMatches.isEmpty()) return
    val palette = LocalSpinePalette.current
    val haptic = LocalHapticFeedback.current
    val isLight = t9Theme.isLight
    val cleanedDigits = t9Digits.filter { it in '0'..'9' }

    val heroApp = orderedMatches.first()
    val carouselApps = remember(orderedMatches) { orderedMatches.drop(1).take(12) }
    val heroUnread = alertCounts[heroApp.id] ?: 0
    val heroNotification = notificationsByPackage[heroApp.packageName]
    val heroInDeck = heroApp.id in activeDeckAppIds
    val heroIsPinnedToT9 = cleanedDigits.isNotEmpty() && state.prefs.t9PinnedApps[cleanedDigits] == heroApp.id
    val heroShowActions = actionMenuAppId == heroApp.id

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. Floating Holographic Hero Match Card + Inline Alert Peek
        val heroShape = RoundedCornerShape(22.dp)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(
                    elevation = 16.dp,
                    shape = heroShape,
                    ambientColor = if (heroUnread > 0) t9Theme.accentBright.copy(alpha = 0.42f)
                    else Color.Black.copy(alpha = if (isLight) 0.14f else 0.52f),
                    spotColor = Color.Black.copy(alpha = if (isLight) 0.14f else 0.52f)
                )
                .clip(heroShape)
                .background(t9Theme.heroFill)
                .t9SurfaceDecoration(t9Theme, seed = 0, isHero = true)
                .border(width = 1.2.dp, brush = t9Theme.heroBorder, shape = heroShape)
                .combinedClickable(
                    onClick = {
                        if (heroShowActions) onToggleActionMenu(null) else onLaunchApp(heroApp)
                    },
                    onLongClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onToggleActionMenu(if (heroShowActions) null else heroApp.id)
                    }
                )
                .padding(horizontal = 15.dp, vertical = 14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                MonochromeGlassIcon(
                    app = heroApp,
                    iconCache = iconCache,
                    size = 48.dp,
                    cornerRadius = 14.dp,
                    shapeStyle = state.prefs.iconShapeStyle,
                    colorStyle = state.prefs.iconColorStyle,
                    renderStyle = state.prefs.iconRenderStyle,
                    iconPackPackage = state.prefs.iconPackPackage,
                    useBespokeVectors = state.prefs.useBespokeVectors,
                    hasUnreadDot = heroUnread > 0,
                    unreadCount = heroUnread,
                    badgeStyle = state.prefs.notificationBadgeStyle,
                    railSide = state.prefs.railSide,
                    onClick = { onLaunchApp(heroApp) },
                    onLongClick = { onToggleActionMenu(if (heroShowActions) null else heroApp.id) }
                )
                Spacer(modifier = Modifier.width(13.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        androidx.compose.material3.Text(
                            text = buildMatchedT9Label(
                                label = heroApp.label,
                                t9Digits = t9Digits,
                                accentColor = t9Theme.accentText,
                                defaultColor = if (isLight) palette.ink else Color.White
                            ),
                            fontSize = 17.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        if (heroUnread > 0) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(t9Theme.accentBright.copy(alpha = 0.20f))
                                    .border(0.8.dp, t9Theme.accentBright.copy(alpha = 0.65f), RoundedCornerShape(999.dp))
                                    .padding(horizontal = 7.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "$heroUnread new",
                                    color = t9Theme.accentText,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    T9HeroQuickPillsRow(
                        cleanedDigits = cleanedDigits,
                        heroIsPinnedToT9 = heroIsPinnedToT9,
                        heroInDeck = heroInDeck,
                        isLight = isLight,
                        t9Theme = t9Theme,
                        onToggleT9Pin = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onSetT9Pin(cleanedDigits, if (heroIsPinnedToT9) null else heroApp.id)
                        },
                        onToggleDeck = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onToggleAppInActiveDeck(heroApp.id)
                        },
                        onOpenAppInfo = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onOpenAppInfo(heroApp)
                        }
                    )
                }
            }

            // Live Inline Alert Peek panel when the hero app has an active notification!
            if (heroNotification != null && (heroNotification.title.isNotBlank() || heroNotification.text.isNotBlank())) {
                Spacer(modifier = Modifier.height(10.dp))
                val peekShape = RoundedCornerShape(14.dp)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(peekShape)
                        .background(t9Theme.alertBoxFill)
                        .border(0.9.dp, t9Theme.alertBoxBorder, peekShape)
                        .clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            if (!NotificationStateHub.openNotification(heroNotification.key)) {
                                onLaunchApp(heroApp)
                            }
                        }
                        .padding(horizontal = 11.dp, vertical = 9.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.NotificationsActive,
                        contentDescription = null,
                        tint = t9Theme.accentBright,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(9.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        if (heroNotification.title.isNotBlank()) {
                            Text(
                                text = heroNotification.title,
                                color = if (isLight) palette.ink else Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        if (heroNotification.text.isNotBlank()) {
                            Text(
                                text = heroNotification.text,
                                color = palette.inkMuted,
                                fontSize = 11.5.sp,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                lineHeight = 14.5.sp
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(Brush.verticalGradient(listOf(t9Theme.accentBright, t9Theme.accentDeep)))
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Text(
                            text = if (heroNotification.canReply) "Reply" else "Open",
                            color = Color.White,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            // Long-press full management bar
            AnimatedVisibility(visible = heroShowActions) {
                T9InlineManageRow(
                    app = heroApp,
                    isInActiveDeck = heroInDeck,
                    inkColor = palette.ink,
                    onDismiss = { onToggleActionMenu(null) },
                    onToggleAppInActiveDeck = onToggleAppInActiveDeck,
                    onRenameApp = onRenameApp,
                    onOpenAppInfo = onOpenAppInfo,
                    onHideApp = onHideApp,
                    onUninstallApp = onUninstallApp,
                    t9Digits = cleanedDigits,
                    isPinnedToT9 = heroIsPinnedToT9,
                    onToggleT9Pin = {
                        onSetT9Pin(cleanedDigits, if (heroIsPinnedToT9) null else heroApp.id)
                    }
                )
            }
        }

        // 2. Horizontal Circular Icon Carousel for Next Matches
        if (carouselApps.isNotEmpty()) {
            val activeCarouselApp = carouselApps.firstOrNull { it.id == actionMenuAppId }
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(horizontal = 2.dp)
            ) {
                itemsIndexed(carouselApps, key = { _, app -> app.id }) { idx, app ->
                    val unread = alertCounts[app.id] ?: 0
                    val isSelected = actionMenuAppId == app.id
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .width(64.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .combinedClickable(
                                onClick = {
                                    if (isSelected) onToggleActionMenu(null) else onLaunchApp(app)
                                },
                                onLongClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    onToggleActionMenu(if (isSelected) null else app.id)
                                }
                            )
                            .padding(vertical = 3.dp)
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(52.dp)
                                .shadow(
                                    elevation = if (unread > 0 || isSelected) 10.dp else 4.dp,
                                    shape = CircleShape,
                                    ambientColor = if (unread > 0) t9Theme.accentBright.copy(alpha = 0.5f)
                                    else Color.Black.copy(alpha = 0.35f)
                                )
                                .clip(CircleShape)
                                .background(t9Theme.medallionFill)
                                .border(
                                    width = if (isSelected || unread > 0) 1.4.dp else 0.9.dp,
                                    color = if (isSelected || unread > 0) t9Theme.accentBright else t9Theme.medallionBorder,
                                    shape = CircleShape
                                )
                        ) {
                            MonochromeGlassIcon(
                                app = app,
                                iconCache = iconCache,
                                size = 36.dp,
                                cornerRadius = 11.dp,
                                shapeStyle = state.prefs.iconShapeStyle,
                                colorStyle = state.prefs.iconColorStyle,
                                renderStyle = state.prefs.iconRenderStyle,
                                iconPackPackage = state.prefs.iconPackPackage,
                                useBespokeVectors = state.prefs.useBespokeVectors,
                                hasUnreadDot = unread > 0,
                                unreadCount = unread,
                                badgeStyle = state.prefs.notificationBadgeStyle,
                                railSide = state.prefs.railSide,
                                onClick = {
                                    if (isSelected) onToggleActionMenu(null) else onLaunchApp(app)
                                },
                                onLongClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    onToggleActionMenu(if (isSelected) null else app.id)
                                }
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        androidx.compose.material3.Text(
                            text = buildMatchedT9Label(
                                label = app.label,
                                t9Digits = t9Digits,
                                accentColor = t9Theme.accentText,
                                defaultColor = if (isLight) palette.ink.copy(alpha = 0.88f) else Color(0xFFE5EFF8)
                            ),
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            // If user long-pressed a carousel app, show its inline management bar cleanly below the row
            if (activeCarouselApp != null) {
                val activeIsPinned = cleanedDigits.isNotEmpty() && state.prefs.t9PinnedApps[cleanedDigits] == activeCarouselApp.id
                val barShape = RoundedCornerShape(16.dp)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(barShape)
                        .background(t9Theme.heroFill)
                        .border(1.dp, t9Theme.heroBorder, barShape)
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    T9InlineManageRow(
                        app = activeCarouselApp,
                        isInActiveDeck = activeCarouselApp.id in activeDeckAppIds,
                        inkColor = palette.ink,
                        onDismiss = { onToggleActionMenu(null) },
                        onToggleAppInActiveDeck = onToggleAppInActiveDeck,
                        onRenameApp = onRenameApp,
                        onOpenAppInfo = onOpenAppInfo,
                        onHideApp = onHideApp,
                        onUninstallApp = onUninstallApp,
                        t9Digits = cleanedDigits,
                        isPinnedToT9 = activeIsPinned,
                        onToggleT9Pin = {
                            onSetT9Pin(cleanedDigits, if (activeIsPinned) null else activeCarouselApp.id)
                        }
                    )
                }
            } else if (cleanedDigits.length >= 2 && state.prefs.t9PinnedApps[cleanedDigits] == null) {
                Text(
                    text = "Hold any match to pin it #1 for $cleanedDigits",
                    color = palette.inkMuted.copy(alpha = 0.78f),
                    fontSize = 10.5.sp,
                    modifier = Modifier.padding(start = 4.dp)
                )
            }
        }
    }
}

@Composable
private fun T9HeroQuickPillsRow(
    cleanedDigits: String,
    heroIsPinnedToT9: Boolean,
    heroInDeck: Boolean,
    isLight: Boolean,
    t9Theme: T9VisualTheme,
    onToggleT9Pin: () -> Unit,
    onToggleDeck: () -> Unit,
    onOpenAppInfo: () -> Unit
) {
    val palette = LocalSpinePalette.current
    val chipShape = RoundedCornerShape(999.dp)
    val chipBg = if (isLight) Color(0x88FFFFFF) else Color(0x42263440)
    val chipBorder = if (isLight) Color(0x660F172A) else Color(0x38FFFFFF)

    Row(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (cleanedDigits.isNotEmpty()) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier
                    .clip(chipShape)
                    .background(if (heroIsPinnedToT9) t9Theme.accentBright.copy(alpha = 0.24f) else chipBg)
                    .border(
                        width = 0.85.dp,
                        color = if (heroIsPinnedToT9) t9Theme.accentBright.copy(alpha = 0.78f) else chipBorder,
                        shape = chipShape
                    )
                    .clickable(onClick = onToggleT9Pin)
                    .padding(horizontal = 9.dp, vertical = 4.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.PushPin,
                    contentDescription = null,
                    tint = if (heroIsPinnedToT9) t9Theme.accentText else palette.inkMuted,
                    modifier = Modifier.size(12.dp)
                )
                Text(
                    text = if (heroIsPinnedToT9) "Pinned · $cleanedDigits" else "Pin $cleanedDigits",
                    color = if (heroIsPinnedToT9) t9Theme.accentText else palette.ink,
                    fontSize = 11.sp,
                    fontWeight = if (heroIsPinnedToT9) FontWeight.Bold else FontWeight.Medium
                )
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier
                .clip(chipShape)
                .background(if (heroInDeck) t9Theme.accentBright.copy(alpha = 0.20f) else chipBg)
                .border(
                    width = 0.8.dp,
                    color = if (heroInDeck) t9Theme.accentBright.copy(alpha = 0.65f) else chipBorder,
                    shape = chipShape
                )
                .clickable(onClick = onToggleDeck)
                .padding(horizontal = 9.dp, vertical = 4.dp)
        ) {
            Icon(
                imageVector = if (heroInDeck) Icons.Outlined.CheckCircle else Icons.Outlined.AddCircleOutline,
                contentDescription = null,
                tint = if (heroInDeck) t9Theme.accentText else palette.inkMuted,
                modifier = Modifier.size(12.dp)
            )
            Text(
                text = if (heroInDeck) "In Deck" else "Pin to Deck",
                color = if (heroInDeck) t9Theme.accentText else palette.ink,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium
            )
        }

        if (cleanedDigits.isEmpty()) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier
                    .clip(chipShape)
                    .background(chipBg)
                    .border(0.8.dp, chipBorder, chipShape)
                    .clickable(onClick = onOpenAppInfo)
                    .padding(horizontal = 9.dp, vertical = 4.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.Info,
                    contentDescription = null,
                    tint = palette.inkMuted,
                    modifier = Modifier.size(12.dp)
                )
                Text(
                    text = "App Info",
                    color = palette.ink,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}
