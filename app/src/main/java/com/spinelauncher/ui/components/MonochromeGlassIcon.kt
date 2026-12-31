package com.spinelauncher.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import com.spinelauncher.ui.theme.SpineText as Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.spinelauncher.data.AppColorPalette
import com.spinelauncher.data.AppEntry
import com.spinelauncher.data.IconAsset
import com.spinelauncher.data.IconColorStyle
import com.spinelauncher.data.IconRenderStyle
import com.spinelauncher.data.IconShapeStyle
import com.spinelauncher.data.MonochromeIconCache
import com.spinelauncher.data.RailSide
import com.spinelauncher.ui.theme.LocalSpinePalette
import com.spinelauncher.ui.theme.SpineIconShapes
import kotlin.math.roundToInt

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun MonochromeGlassIcon(
    app: AppEntry,
    iconCache: MonochromeIconCache,
    modifier: Modifier = Modifier,
    size: Dp = 52.dp,
    cornerRadius: Dp = 16.dp,
    shapeStyle: IconShapeStyle = IconShapeStyle.SCULPTED_LEAF,
    colorStyle: IconColorStyle = IconColorStyle.STAINED_GLASS,
    renderStyle: IconRenderStyle = IconRenderStyle.PURE_SILHOUETTE,
    iconPackPackage: String? = null,
    useBespokeVectors: Boolean = true,
    hasUnreadDot: Boolean = false,
    unreadCount: Int = 0,
    badgeStyle: com.spinelauncher.data.NotificationBadgeStyle = com.spinelauncher.data.NotificationBadgeStyle.DOT,
    isFocused: Boolean = false,
    isDimmed: Boolean = false,
    railSide: RailSide = RailSide.RIGHT,
    onClick: () -> Unit,
    onSwipeInward: (() -> Unit)? = null,
    onLongClick: (() -> Unit)? = null
) {
    val palette = LocalSpinePalette.current
    val haptic = LocalHapticFeedback.current
    val isDarkMode = !palette.isLight
    var asset by remember(app.id, iconPackPackage, isDarkMode) {
        mutableStateOf<IconAsset?>(iconCache.getCached(app.id, iconPackPackage, isDarkMode))
    }

    LaunchedEffect(app.id, iconPackPackage, isDarkMode) {
        if (asset == null) {
            asset = iconCache.loadAsset(app = app, iconPackPackage = iconPackPackage, isDarkMode = isDarkMode)
        }
    }

    val bespokeVector = remember(app.id, iconPackPackage, useBespokeVectors) {
        if (useBespokeVectors && iconPackPackage.isNullOrBlank()) BespokeGlyphLibrary.resolveGlyph(app) else null
    }

    val accents = asset?.accents ?: remember(app.packageName) {
        AppColorPalette.extractForApp(app.packageName, null)
    }

    var dragAccum by remember { mutableFloatStateOf(0f) }
    var triggeredDuringDrag by remember { mutableStateOf(false) }

    val visualOffsetX by animateFloatAsState(
        targetValue = dragAccum.coerceIn(-28f, 28f),
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "iconDragX"
    )

    val scale by animateFloatAsState(
        targetValue = when {
            isFocused -> 1.09f
            isDimmed -> 0.94f
            else -> 1f
        },
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "iconScale"
    )
    val tileAlpha by animateFloatAsState(
        targetValue = if (isDimmed) 0.36f else 1f,
        label = "iconAlpha"
    )

    val shape = SpineIconShapes.shapeFor(shapeStyle, railSide, cornerRadius)
    val jewelAccent = if (palette.isLight) accents.jewelLight else accents.jewelDark

    // Build tile fill + specular border per IconColorStyle
    val bgBrush: Brush = when (colorStyle) {
        IconColorStyle.STAINED_GLASS -> {
            val alphaTop = if (palette.isLight) 0.88f else 0.78f
            val alphaBot = if (palette.isLight) 0.95f else 0.88f
            Brush.linearGradient(
                colors = listOf(
                    accents.stainedStart.copy(alpha = alphaTop),
                    accents.stainedEnd.copy(alpha = alphaBot)
                ),
                start = Offset(0f, 0f),
                end = Offset(160f, 160f)
            )
        }
        IconColorStyle.JEWEL_RIM -> {
            val glowAlpha = if (palette.isLight) 0.16f else 0.24f
            Brush.radialGradient(
                colors = listOf(
                    jewelAccent.copy(alpha = glowAlpha),
                    palette.glassSurface
                )
            )
        }
        IconColorStyle.VIVID_DUOTONE -> {
            val subtleGlow = if (palette.isLight) 0.08f else 0.13f
            Brush.radialGradient(
                colors = listOf(
                    accents.duotoneStart.copy(alpha = subtleGlow),
                    palette.glassSurface
                )
            )
        }
        IconColorStyle.MONOCHROME -> Brush.linearGradient(listOf(palette.glassSurface, palette.glassSurface))
        IconColorStyle.ORIGINAL_COLOR -> Brush.linearGradient(listOf(palette.glassSurface, palette.glassSurface))
    }

    val borderBrush: Brush = when {
        isFocused -> Brush.linearGradient(listOf(palette.glassActiveBorder, palette.glassActiveBorder))
        colorStyle == IconColorStyle.STAINED_GLASS -> Brush.linearGradient(
            colors = listOf(Color.White.copy(alpha = 0.62f), Color.White.copy(alpha = 0.16f)),
            start = Offset(0f, 0f),
            end = Offset(140f, 140f)
        )
        colorStyle == IconColorStyle.ORIGINAL_COLOR -> Brush.linearGradient(
            colors = listOf(Color.White.copy(alpha = 0.48f), Color.White.copy(alpha = 0.14f)),
            start = Offset(0f, 0f),
            end = Offset(140f, 140f)
        )
        colorStyle == IconColorStyle.JEWEL_RIM -> Brush.linearGradient(
            colors = listOf(jewelAccent.copy(alpha = 0.85f), jewelAccent.copy(alpha = 0.35f)),
            start = Offset(0f, 0f),
            end = Offset(140f, 140f)
        )
        colorStyle == IconColorStyle.VIVID_DUOTONE -> Brush.linearGradient(
            colors = listOf(accents.duotoneStart.copy(alpha = 0.42f), accents.duotoneEnd.copy(alpha = 0.28f)),
            start = Offset(0f, 0f),
            end = Offset(140f, 140f)
        )
        else -> Brush.linearGradient(listOf(palette.glassBorder, palette.glassBorder))
    }

    val borderWidth = when {
        isFocused -> 1.6.dp
        colorStyle == IconColorStyle.JEWEL_RIM -> 1.25.dp
        else -> 1.dp
    }

    val shadowColor = when (colorStyle) {
        IconColorStyle.STAINED_GLASS -> accents.stainedEnd.copy(alpha = 0.42f)
        IconColorStyle.JEWEL_RIM -> jewelAccent.copy(alpha = 0.34f)
        else -> palette.glassDropHalo
    }

    val dragModifier = if (onSwipeInward != null) {
        Modifier.pointerInput(app.id, railSide) {
            detectHorizontalDragGestures(
                onDragStart = {
                    dragAccum = 0f
                    triggeredDuringDrag = false
                },
                onDragEnd = {
                    dragAccum = 0f
                    triggeredDuringDrag = false
                },
                onDragCancel = {
                    dragAccum = 0f
                    triggeredDuringDrag = false
                },
                onHorizontalDrag = { change, dragAmount ->
                    dragAccum += dragAmount
                    val threshold = 24f
                    val swipedInward = if (railSide == RailSide.RIGHT) {
                        dragAccum < -threshold
                    } else {
                        dragAccum > threshold
                    }
                    if (swipedInward && !triggeredDuringDrag) {
                        change.consume()
                        triggeredDuringDrag = true
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onSwipeInward()
                    }
                }
            )
        }
    } else Modifier

    val glyphPadding = if (shapeStyle == IconShapeStyle.SOFT_HEX) size * 0.16f else size * 0.12f

    // Outer unclipped wrapper so notification badges sit cleanly on the rim without colliding with inner glyphs
    Box(
        modifier = modifier
            .offset { IntOffset(visualOffsetX.roundToInt(), 0) }
            .size(size)
            .scale(scale)
            .alpha(tileAlpha)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .shadow(
                    elevation = if (isFocused) 12.dp else 5.dp,
                    shape = shape,
                    ambientColor = shadowColor,
                    spotColor = shadowColor
                )
                .clip(shape)
                .background(brush = bgBrush)
                .border(width = borderWidth, brush = borderBrush, shape = shape)
                .then(dragModifier)
                .combinedClickable(
                    onClick = onClick,
                    onLongClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onLongClick?.invoke() ?: onSwipeInward?.invoke()
                    }
                ),
            contentAlignment = Alignment.Center
        ) {
            val loaded = asset
            when {
                // 0. Full-color original app artwork clipped cleanly edge-to-edge inside Spine's bespoke shape
                colorStyle == IconColorStyle.ORIGINAL_COLOR && loaded != null -> {
                    val bleedScale = SpineIconShapes.fullBleedScaleFor(shapeStyle)
                    Image(
                        bitmap = loaded.originalColor,
                        contentDescription = app.label,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .scale(bleedScale)
                    )
                }
                // 1. Razor-sharp bespoke architectural vector glyph (zero raster blur!)
                bespokeVector != null && colorStyle != IconColorStyle.ORIGINAL_COLOR -> {
                    val vectorSize = size * 0.54f
                    if (colorStyle == IconColorStyle.VIVID_DUOTONE) {
                        val duotoneBrush = Brush.linearGradient(
                            colors = listOf(accents.duotoneStart, accents.duotoneEnd),
                            start = Offset(0f, 0f),
                            end = Offset(100f, 100f)
                        )
                        Icon(
                            imageVector = bespokeVector,
                            contentDescription = app.label,
                            tint = Color.White,
                            modifier = Modifier
                                .size(vectorSize)
                                .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
                                .drawWithContent {
                                    drawContent()
                                    drawRect(brush = duotoneBrush, blendMode = BlendMode.SrcIn)
                                }
                        )
                    } else {
                        val tint = when (colorStyle) {
                            IconColorStyle.STAINED_GLASS -> Color.White.copy(alpha = 0.98f)
                            IconColorStyle.JEWEL_RIM -> jewelAccent
                            else -> palette.ink
                        }
                        Icon(
                            imageVector = bespokeVector,
                            contentDescription = app.label,
                            tint = tint,
                            modifier = Modifier.size(vectorSize)
                        )
                    }
                }
                // 2. Crisp hard-cut silhouette / icon pack asset
                loaded != null -> {
                    when (colorStyle) {
                        IconColorStyle.ORIGINAL_COLOR -> {
                            Image(
                                bitmap = loaded.originalColor,
                                contentDescription = app.label,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        IconColorStyle.VIVID_DUOTONE -> {
                            val duotoneBrush = Brush.linearGradient(
                                colors = listOf(accents.duotoneStart, accents.duotoneEnd),
                                start = Offset(0f, 0f),
                                end = Offset(110f, 110f)
                            )
                            Image(
                                bitmap = loaded.whiteSilhouette,
                                contentDescription = app.label,
                                contentScale = ContentScale.Fit,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(glyphPadding)
                                    .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
                                    .drawWithContent {
                                        drawContent()
                                        drawRect(brush = duotoneBrush, blendMode = BlendMode.SrcIn)
                                    }
                            )
                        }
                        IconColorStyle.STAINED_GLASS -> {
                            Image(
                                bitmap = loaded.whiteSilhouette,
                                contentDescription = app.label,
                                contentScale = ContentScale.Fit,
                                colorFilter = ColorFilter.tint(Color.White.copy(alpha = 0.98f)),
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(glyphPadding)
                            )
                        }
                        IconColorStyle.JEWEL_RIM -> {
                            Image(
                                bitmap = loaded.whiteSilhouette,
                                contentDescription = app.label,
                                contentScale = ContentScale.Fit,
                                colorFilter = ColorFilter.tint(jewelAccent),
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(glyphPadding)
                            )
                        }
                        IconColorStyle.MONOCHROME -> {
                            if (renderStyle == IconRenderStyle.PURE_SILHOUETTE) {
                                Image(
                                    bitmap = loaded.whiteSilhouette,
                                    contentDescription = app.label,
                                    contentScale = ContentScale.Fit,
                                    colorFilter = ColorFilter.tint(palette.ink),
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(glyphPadding)
                                )
                            } else {
                                val softBmp = if (palette.isLight) loaded.softMonochromeLight else loaded.softMonochromeDark
                                Image(
                                    bitmap = softBmp,
                                    contentDescription = app.label,
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(glyphPadding)
                                )
                            }
                        }
                    }
                }
                else -> {
                    val fallbackInk = if (colorStyle == IconColorStyle.STAINED_GLASS) Color.White else palette.ink
                    Text(
                        text = app.label.take(1).uppercase(),
                        color = fallbackInk,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Light
                    )
                }
            }
        }

        val effectiveCount = if (unreadCount > 0) unreadCount else if (hasUnreadDot) 1 else 0
        if (effectiveCount > 0 && badgeStyle != com.spinelauncher.data.NotificationBadgeStyle.OFF) {
            val cutoutColor = if (palette.isLight) Color(0xFFF4F8F6) else Color(0xFF0E1418)
            val badgeRed = Color(0xFFFF4D4F)
            if (badgeStyle == com.spinelauncher.data.NotificationBadgeStyle.COUNT) {
                val badgeText = if (effectiveCount > 9) "9+" else effectiveCount.toString()
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = 5.dp, y = (-5).dp)
                        .shadow(4.dp, CircleShape, ambientColor = Color.Black.copy(alpha = 0.45f))
                        .defaultMinSize(minWidth = 20.dp)
                        .height(20.dp)
                        .clip(CircleShape)
                        .background(badgeRed)
                        .border(1.5.dp, cutoutColor, CircleShape)
                        .padding(horizontal = 4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = badgeText,
                        color = Color.White,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        lineHeight = 10.sp
                    )
                }
            } else {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = 3.dp, y = (-3).dp)
                        .shadow(3.dp, CircleShape, ambientColor = Color.Black.copy(alpha = 0.40f))
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(badgeRed)
                        .border(1.5.dp, cutoutColor, CircleShape)
                )
            }
        }
    }
}
