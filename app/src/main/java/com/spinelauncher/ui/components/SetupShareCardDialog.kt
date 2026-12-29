package com.spinelauncher.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.QrCodeScanner
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.Icon
import com.spinelauncher.ui.theme.SpineText as Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.spinelauncher.LauncherUiState
import com.spinelauncher.data.HomeLayout
import com.spinelauncher.data.QrCodeEncoder
import com.spinelauncher.data.SpineSetupCodeCodec
import com.spinelauncher.ui.theme.LocalSpinePalette

/**
 * Floating frosted-glass "Share Your Spine Setup" Card matching Mockup #4:
 * - Left: live miniature preview thumbnail of the user's current layout & theme
 * - Middle: live Color Palette Swatches + hex codes + Layout badge ("Thumb Arc • M3 Expressive")
 * - Right: real scannable QR Code framed with futuristic corner brackets
 * - Actions: Share Setup Code (clipboard + Android Share Sheet), Import Setup Code, and Open QR Scanner
 */
@Composable
fun SetupShareCardOverlay(
    state: LauncherUiState,
    onShareCode: (String) -> Unit,
    onCopyCode: (String) -> Unit,
    onImportCode: (String) -> Unit,
    onOpenQrScanner: () -> Unit,
    onDismiss: () -> Unit
) {
    val palette = LocalSpinePalette.current
    val haptic = LocalHapticFeedback.current
    val prefs = state.prefs

    val setupCode = remember(prefs) { SpineSetupCodeCodec.encode(prefs) }
    val qrMatrix = remember(setupCode) { QrCodeEncoder.encode(setupCode) }

    var showImportBox by remember { mutableStateOf(false) }
    var importInput by remember { mutableStateOf("") }

    val surfaceHex = remember(palette.glassSurface) { formatHexRgb(palette.glassSurface) }
    val accentHex = remember(palette.accent) { formatHexRgb(palette.accent) }
    val layoutLabel = when (prefs.homeLayout) {
        HomeLayout.THUMB_ARC -> "Thumb Arc"
        HomeLayout.NEBULA_CONSOLE -> "Nebula Console"
        HomeLayout.CRESCENT_BAR -> "Crescent Bar"
        HomeLayout.ORBIT_DIAL -> "Orbit Dial"
        HomeLayout.SPINE_RAIL -> "Spine Rail"
    }
    val surfaceName = if (state.isLightMode) "Alabaster Glass" else "Obsidian Frost"
    val accentName = if (prefs.materialYouEnabled) "Material You" else "Emerald Mint"

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = if (state.isLightMode) 0.28f else 0.56f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss
            )
            .padding(horizontal = 18.dp)
    ) {
        val cardShape = RoundedCornerShape(26.dp)
        val mintPill = Color(0xFF9BF6E4)

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(22.dp, cardShape, ambientColor = palette.accent.copy(alpha = 0.28f))
                .clip(cardShape)
                .background(
                    if (state.isLightMode) {
                        Brush.verticalGradient(listOf(Color(0xF5F6FAF8), Color(0xF0E6F0EC)))
                    } else {
                        Brush.verticalGradient(listOf(Color(0xEB22312F), Color(0xF2121D1B)))
                    }
                )
                .border(1.1.dp, palette.glassBorder.copy(alpha = 0.85f), cardShape)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {}
                )
                .padding(18.dp)
        ) {
            // Header Row
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Share Your Spine Setup",
                    color = palette.ink,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f)
                )
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(palette.glassCard)
                        .clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onDismiss()
                        }
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Close,
                        contentDescription = "Close",
                        tint = palette.inkMuted,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Main 3-Part Visual Showcase Row (Thumbnail • Swatches & Badge • Framed QR)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                // 1. Live Miniature Phone Preview Thumbnail
                MiniSetupPreviewThumbnail(
                    layout = prefs.homeLayout,
                    isLight = state.isLightMode,
                    accent = palette.accent,
                    modifier = Modifier
                        .width(56.dp)
                        .height(106.dp)
                )

                // 2. Color Swatches + Layout Pill Badge
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    PaletteSwatchRow(
                        swatchColor = if (state.isLightMode) Color(0xFFE6EFEA) else Color(0xFF161F1D),
                        title = surfaceName,
                        hex = surfaceHex
                    )
                    PaletteSwatchRow(
                        swatchColor = palette.accent,
                        title = accentName,
                        hex = accentHex
                    )
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(palette.glassCard.copy(alpha = 0.85f))
                            .border(0.75.dp, palette.glassBorder, RoundedCornerShape(999.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "$layoutLabel • M3",
                            color = palette.ink,
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                // 3. Real Scannable QR Code with Futuristic Corner Brackets
                QrCodeFramedView(
                    matrix = qrMatrix,
                    bracketColor = if (state.isLightMode) palette.accent else mintPill,
                    modifier = Modifier.size(92.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Primary Glowing Pill CTA: Share Setup Code (matching Mockup #4)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(42.dp)
                    .shadow(10.dp, RoundedCornerShape(999.dp), ambientColor = mintPill.copy(alpha = 0.4f))
                    .clip(RoundedCornerShape(999.dp))
                    .background(
                        Brush.horizontalGradient(
                            if (state.isLightMode) listOf(Color(0xFF14B8A6), Color(0xFF0D9488))
                            else listOf(Color(0xFF9BF6E4), Color(0xFF6EE7D2))
                        )
                    )
                    .clickable {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onShareCode(setupCode)
                    }
            ) {
                Icon(
                    imageVector = Icons.Outlined.Share,
                    contentDescription = null,
                    tint = if (state.isLightMode) Color.White else Color(0xFF0B1F1B),
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(7.dp))
                Text(
                    text = "Share Setup Code",
                    color = if (state.isLightMode) Color.White else Color(0xFF0B1F1B),
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Secondary Row: Copy Code • Import Code • QR Scanner
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                SecondaryChipButton(
                    icon = Icons.Outlined.ContentCopy,
                    label = "Copy",
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onCopyCode(setupCode)
                    },
                    modifier = Modifier.weight(1f)
                )
                SecondaryChipButton(
                    icon = Icons.Outlined.Download,
                    label = "Import",
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        showImportBox = !showImportBox
                    },
                    modifier = Modifier.weight(1f)
                )
                SecondaryChipButton(
                    icon = Icons.Outlined.QrCodeScanner,
                    label = "Scan QR",
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onOpenQrScanner()
                    },
                    modifier = Modifier.weight(1f)
                )
            }

            if (showImportBox) {
                Spacer(modifier = Modifier.height(12.dp))
                val inputShape = RoundedCornerShape(14.dp)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(inputShape)
                            .background(palette.glassCard)
                            .border(0.8.dp, palette.glassBorder, inputShape)
                            .padding(horizontal = 12.dp, vertical = 10.dp)
                    ) {
                        if (importInput.isEmpty()) {
                            Text(
                                text = "Paste SPINE1:... setup code",
                                color = palette.inkMuted,
                                fontSize = 12.sp
                            )
                        }
                        BasicTextField(
                            value = importInput,
                            onValueChange = { importInput = it },
                            singleLine = true,
                            textStyle = TextStyle(color = palette.ink, fontSize = 12.sp),
                            cursorBrush = SolidColor(palette.accent),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .clip(inputShape)
                            .background(palette.accentContainer)
                            .clickable {
                                if (importInput.isNotBlank()) {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    onImportCode(importInput)
                                    importInput = ""
                                    showImportBox = false
                                }
                            }
                            .padding(horizontal = 14.dp, vertical = 10.dp)
                    ) {
                        Text(
                            text = "Apply",
                            color = palette.onAccentContainer,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PaletteSwatchRow(
    swatchColor: Color,
    title: String,
    hex: String
) {
    val palette = LocalSpinePalette.current
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(16.dp)
                .clip(CircleShape)
                .background(swatchColor)
                .border(1.dp, Color.White.copy(alpha = 0.45f), CircleShape)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Column {
            Text(
                text = title,
                color = palette.ink,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = hex,
                color = palette.inkMuted,
                fontSize = 9.5.sp,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun MiniSetupPreviewThumbnail(
    layout: HomeLayout,
    isLight: Boolean,
    accent: Color,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(12.dp)
    Box(
        modifier = modifier
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    if (isLight) listOf(Color(0xFFE7F0F2), Color(0xFFD0E3E6))
                    else listOf(Color(0xFF0E1B20), Color(0xFF091114))
                )
            )
            .border(1.dp, Color.White.copy(alpha = if (isLight) 0.7f else 0.25f), shape)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            if (size.width <= 0f || size.height <= 0f) return@Canvas
            val w = size.width
            val h = size.height

            // Soft glowing aurora accent orb
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(accent.copy(alpha = 0.35f), Color.Transparent),
                    center = Offset(w * 0.5f, h * 0.38f),
                    radius = (w * 0.65f).coerceAtLeast(1f)
                ),
                center = Offset(w * 0.5f, h * 0.38f),
                radius = w * 0.65f
            )

            // Mini editorial clock bar at top
            drawRoundRect(
                color = if (isLight) Color(0xAA0F1C1A) else Color(0xCCEEF6F3),
                topLeft = Offset(w * 0.25f, h * 0.14f),
                size = Size(w * 0.50f, h * 0.08f),
                cornerRadius = CornerRadius(4f, 4f)
            )

            when (layout) {
                HomeLayout.THUMB_ARC,
                HomeLayout.NEBULA_CONSOLE -> {
                    // Mini crescent island / nebula console + center dome + 5 arch dots
                    drawRoundRect(
                        color = if (isLight) Color(0xBBFFFFFF) else Color(0x55223632),
                        topLeft = Offset(w * 0.06f, h * 0.74f),
                        size = Size(w * 0.88f, h * 0.20f),
                        cornerRadius = CornerRadius(14f, 14f)
                    )
                    drawCircle(
                        color = accent.copy(alpha = 0.82f),
                        radius = if (layout == HomeLayout.NEBULA_CONSOLE) w * 0.16f else w * 0.13f,
                        center = Offset(w * 0.50f, h * 0.81f),
                        style = Stroke(width = 2.2f)
                    )
                    val xs = listOf(0.18f, 0.34f, 0.50f, 0.66f, 0.82f)
                    val ys = listOf(0.68f, 0.61f, 0.58f, 0.61f, 0.68f)
                    for (i in xs.indices) {
                        drawCircle(
                            color = if (isLight) Color(0xAA0F1C1A) else Color(0xBBCEEAE4),
                            radius = w * 0.055f,
                            center = Offset(w * xs[i], h * ys[i])
                        )
                    }
                }
                HomeLayout.CRESCENT_BAR -> {
                    // Compact single-arc crescent bar at very bottom with 6 orbs + glowing center orb
                    drawRoundRect(
                        color = if (isLight) Color(0xCCFFFFFF) else Color(0x66223632),
                        topLeft = Offset(w * 0.06f, h * 0.78f),
                        size = Size(w * 0.88f, h * 0.14f),
                        cornerRadius = CornerRadius(16f, 16f)
                    )
                    drawCircle(
                        color = accent.copy(alpha = 0.85f),
                        radius = w * 0.11f,
                        center = Offset(w * 0.50f, h * 0.82f),
                        style = Stroke(width = 2f)
                    )
                    val xs = listOf(0.16f, 0.28f, 0.72f, 0.84f)
                    for (x in xs) {
                        drawCircle(
                            color = if (isLight) Color(0xAA0F1C1A) else Color(0xBBCEEAE4),
                            radius = w * 0.048f,
                            center = Offset(w * x, h * 0.85f)
                        )
                    }
                }
                HomeLayout.ORBIT_DIAL -> {
                    val cx = w * 0.5f
                    val cy = h * 0.60f
                    drawCircle(color = accent.copy(alpha = 0.75f), radius = w * 0.15f, center = Offset(cx, cy), style = Stroke(width = 2f))
                    for (i in 0 until 6) {
                        val a = Math.toRadians(-90.0 + i * 60.0)
                        drawCircle(
                            color = if (isLight) Color(0xAA0F1C1A) else Color(0xBBCEEAE4),
                            radius = w * 0.055f,
                            center = Offset(cx + (w * 0.30f * kotlin.math.cos(a)).toFloat(), cy + (w * 0.30f * kotlin.math.sin(a)).toFloat())
                        )
                    }
                }
                HomeLayout.SPINE_RAIL -> {
                    for (i in 0 until 5) {
                        drawCircle(
                            color = if (isLight) Color(0xAA0F1C1A) else Color(0xBBCEEAE4),
                            radius = w * 0.06f,
                            center = Offset(w * 0.80f, h * (0.42f + i * 0.10f))
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun QrCodeFramedView(
    matrix: QrCodeEncoder.QrMatrix,
    bracketColor: Color,
    modifier: Modifier = Modifier
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier.padding(2.dp)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            if (size.width <= 0f || size.height <= 0f) return@Canvas
            val pad = 8.dp.toPx()
            val innerSize = (size.minDimension - pad * 2f).coerceAtLeast(16f)
            val left = (size.width - innerSize) / 2f
            val top = (size.height - innerSize) / 2f

            // White crisp quiet-zone backing so every camera scans instantly
            drawRoundRect(
                color = Color(0xFFF4FAF8),
                topLeft = Offset(left - 4.dp.toPx(), top - 4.dp.toPx()),
                size = Size(innerSize + 8.dp.toPx(), innerSize + 8.dp.toPx()),
                cornerRadius = CornerRadius(10.dp.toPx(), 10.dp.toPx())
            )

            // QR modules
            val cell = innerSize / matrix.size.toFloat()
            val darkColor = Color(0xFF0A1412)
            for (y in 0 until matrix.size) {
                for (x in 0 until matrix.size) {
                    if (matrix[x, y]) {
                        drawRect(
                            color = darkColor,
                            topLeft = Offset(left + x * cell, top + y * cell),
                            size = Size(cell + 0.45f, cell + 0.45f)
                        )
                    }
                }
            }

            // Futuristic corner viewfinder brackets matching Mockup #4
            val bLen = 14.dp.toPx()
            val bStroke = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
            val w = size.width
            val h = size.height
            val m = 1.dp.toPx()
            // Top-left
            drawLine(bracketColor, Offset(m, m + bLen), Offset(m, m), strokeWidth = bStroke.width, cap = StrokeCap.Round)
            drawLine(bracketColor, Offset(m, m), Offset(m + bLen, m), strokeWidth = bStroke.width, cap = StrokeCap.Round)
            // Top-right
            drawLine(bracketColor, Offset(w - m - bLen, m), Offset(w - m, m), strokeWidth = bStroke.width, cap = StrokeCap.Round)
            drawLine(bracketColor, Offset(w - m, m), Offset(w - m, m + bLen), strokeWidth = bStroke.width, cap = StrokeCap.Round)
            // Bottom-left
            drawLine(bracketColor, Offset(m, h - m - bLen), Offset(m, h - m), strokeWidth = bStroke.width, cap = StrokeCap.Round)
            drawLine(bracketColor, Offset(m, h - m), Offset(m + bLen, h - m), strokeWidth = bStroke.width, cap = StrokeCap.Round)
            // Bottom-right
            drawLine(bracketColor, Offset(w - m - bLen, h - m), Offset(w - m, h - m), strokeWidth = bStroke.width, cap = StrokeCap.Round)
            drawLine(bracketColor, Offset(w - m, h - m - bLen), Offset(w - m, h - m), strokeWidth = bStroke.width, cap = StrokeCap.Round)
        }
    }
}

@Composable
private fun SecondaryChipButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalSpinePalette.current
    val shape = RoundedCornerShape(14.dp)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
        modifier = modifier
            .height(36.dp)
            .clip(shape)
            .background(palette.glassCard)
            .border(0.8.dp, palette.glassBorder, shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = palette.inkMuted,
            modifier = Modifier.size(14.dp)
        )
        Spacer(modifier = Modifier.width(5.dp))
        Text(
            text = label,
            color = palette.ink,
            fontSize = 11.5.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1
        )
    }
}

private fun formatHexRgb(color: Color): String {
    val argb = color.toArgb()
    return "#%06X".format(argb and 0xFFFFFF)
}
