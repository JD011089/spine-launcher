package com.spinelauncher.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Bedtime
import androidx.compose.material.icons.outlined.Crop
import androidx.compose.material.icons.outlined.FlashlightOn
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.QrCodeScanner
import androidx.compose.material3.Icon
import com.spinelauncher.ui.theme.SpineText as Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.spinelauncher.LauncherUiState
import com.spinelauncher.data.RailSide
import com.spinelauncher.ui.theme.LocalSpinePalette
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Immutable
data class RadialEdgeWheelCallbacks(
    val onToggleFlashlight: () -> Unit,
    val onTakeScreenshot: () -> Unit,
    val onStartVoiceNote: () -> Unit,
    val onToggleDnd: () -> Unit,
    val onOpenShareOrQr: () -> Unit
)

private data class EdgeWheelItem(
    val label: String,
    val icon: ImageVector,
    val isActive: Boolean,
    val onClick: () -> Unit
)

/**
 * Ergonomic Radial Thumb Edge Wheel matching Mockup #4:
 * - Discreet glowing vertical edge handle tucked against the chosen bezel (Right or Left).
 * - Swipe inward from the handle (or tap it) to fan out 5 glowing circular frosted-glass
 *   quick tools (Flashlight, Screenshot, Voice Note, Do Not Disturb, QR / Share Setup)
 *   along concentric futuristic cyan/accent circuit arcs right under your thumb.
 */
@Composable
fun RadialEdgeWheelOverlay(
    state: LauncherUiState,
    callbacks: RadialEdgeWheelCallbacks,
    modifier: Modifier = Modifier
) {
    if (!state.prefs.radialEdgeWheelEnabled) return

    val palette = LocalSpinePalette.current
    val haptic = LocalHapticFeedback.current
    val density = LocalDensity.current
    val isRight = state.prefs.radialEdgeWheelSide == RailSide.RIGHT
    var isExpanded by remember { mutableStateOf(false) }

    val expandProgress by animateFloatAsState(
        targetValue = if (isExpanded) 1f else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "edgeWheelExpand"
    )

    val neonCyan = if (state.isLightMode) Color(0xFF0E9F8B) else Color(0xFF5EEAD4)

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val screenW = maxWidth
        val screenH = maxHeight
        val hubYDp = screenH * 0.60f

        // 1. Discreet Edge Handle Pill (swipe inward or tap to open)
        if (!isExpanded) {
            var dragAccum by remember { mutableFloatStateOf(0f) }
            val handleShape = if (isRight) {
                RoundedCornerShape(topStart = 12.dp, bottomStart = 12.dp)
            } else {
                RoundedCornerShape(topEnd = 12.dp, bottomEnd = 12.dp)
            }

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .align(if (isRight) Alignment.TopEnd else Alignment.TopStart)
                    .offset(y = hubYDp - 34.dp)
                    .width(20.dp)
                    .height(68.dp)
                    .pointerInput(isRight) {
                        detectHorizontalDragGestures(
                            onDragStart = { dragAccum = 0f },
                            onDragEnd = { dragAccum = 0f },
                            onDragCancel = { dragAccum = 0f },
                            onHorizontalDrag = { change, dragAmount ->
                                dragAccum += dragAmount
                                val triggered = if (isRight) dragAccum < -22f else dragAccum > 22f
                                if (triggered && !isExpanded) {
                                    change.consume()
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    isExpanded = true
                                }
                            }
                        )
                    }
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        isExpanded = true
                    }
            ) {
                Box(
                    modifier = Modifier
                        .align(if (isRight) Alignment.CenterEnd else Alignment.CenterStart)
                        .width(6.dp)
                        .height(50.dp)
                        .clip(handleShape)
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    neonCyan.copy(alpha = 0.20f),
                                    neonCyan.copy(alpha = 0.72f),
                                    neonCyan.copy(alpha = 0.20f)
                                )
                            )
                        )
                        .border(0.75.dp, Color.White.copy(alpha = 0.35f), handleShape)
                )
            }
        }

        // 2. Expanded Radial Wheel Scrim + Concentric Circuit Arcs + 5 Glowing Tool Orbs
        AnimatedVisibility(
            visible = isExpanded,
            enter = fadeIn(tween(180)),
            exit = fadeOut(tween(150)),
            modifier = Modifier.fillMaxSize()
        ) {
            val items = listOf(
                EdgeWheelItem("Flashlight", Icons.Outlined.FlashlightOn, state.isTorchOn, callbacks.onToggleFlashlight),
                EdgeWheelItem("Screenshot", Icons.Outlined.Crop, false, callbacks.onTakeScreenshot),
                EdgeWheelItem("Voice Note", Icons.Outlined.GraphicEq, false, callbacks.onStartVoiceNote),
                EdgeWheelItem("Do Not Disturb", Icons.Outlined.Bedtime, state.deviceEcosystem.isDndActive, callbacks.onToggleDnd),
                EdgeWheelItem("QR / Setup", Icons.Outlined.QrCodeScanner, false, callbacks.onOpenShareOrQr)
            )

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = if (state.isLightMode) 0.34f else 0.52f))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) { isExpanded = false }
            ) {
                val radiusDp = 128.dp
                val orbSize = 48.dp
                val radiusPx = with(density) { radiusDp.toPx() }
                val screenWPx = with(density) { screenW.toPx() }
                val hubYPx = with(density) { hubYDp.toPx() }
                val hubXPx = if (isRight) screenWPx + with(density) { 14.dp.toPx() } else -with(density) { 14.dp.toPx() }
                val orbHalfPx = with(density) { (orbSize / 2f).toPx() }

                // Concentric glowing circuit wheel & radial spokes anchored on bezel (Mockup #4)
                Canvas(modifier = Modifier.fillMaxSize()) {
                    if (size.width <= 0f || size.height <= 0f) return@Canvas
                    val center = Offset(hubXPx, hubYPx)
                    val animR = radiusPx * expandProgress.coerceAtLeast(0.01f)

                    // Inner frosted core dome on bezel
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                neonCyan.copy(alpha = 0.24f * expandProgress),
                                Color(0xFF0E1A1D).copy(alpha = 0.72f * expandProgress),
                                Color.Transparent
                            ),
                            center = center,
                            radius = (animR * 0.72f).coerceAtLeast(1f)
                        ),
                        radius = animR * 0.68f,
                        center = center
                    )

                    // Concentric futuristic neon rings
                    val innerR = animR * 0.56f
                    val midR = animR * 0.80f
                    drawCircle(
                        color = neonCyan.copy(alpha = 0.45f * expandProgress),
                        radius = innerR,
                        center = center,
                        style = Stroke(width = 1.6.dp.toPx())
                    )
                    drawCircle(
                        color = neonCyan.copy(alpha = 0.22f * expandProgress),
                        radius = midR,
                        center = center,
                        style = Stroke(width = 1.dp.toPx())
                    )
                    drawCircle(
                        color = neonCyan.copy(alpha = 0.30f * expandProgress),
                        radius = animR,
                        center = center,
                        style = Stroke(width = 1.2.dp.toPx())
                    )

                    // Subtle glowing spokes from bezel hub to each orb
                    val anglesDeg = listOf(-60.0, -30.0, 0.0, 30.0, 60.0)
                    for (deg in anglesDeg) {
                        val theta = (if (isRight) 180.0 + deg else deg) * PI / 180.0
                        val start = Offset(
                            center.x + (innerR * cos(theta)).toFloat(),
                            center.y + (innerR * sin(theta)).toFloat()
                        )
                        val end = Offset(
                            center.x + ((animR - orbHalfPx) * cos(theta)).toFloat(),
                            center.y + ((animR - orbHalfPx) * sin(theta)).toFloat()
                        )
                        drawLine(
                            color = neonCyan.copy(alpha = 0.32f * expandProgress),
                            start = start,
                            end = end,
                            strokeWidth = 1.1.dp.toPx(),
                            cap = StrokeCap.Round
                        )
                    }
                }

                // 5 Radial Tool Orbs + Crisp Frosted Labels matching Mockup #4
                val anglesDeg = listOf(-60.0, -30.0, 0.0, 30.0, 60.0)
                val labelShape = RoundedCornerShape(999.dp)
                val labelBg = if (state.isLightMode) Color(0xDCFFFFFF) else Color(0x9E0D1719)
                val labelBorder = if (state.isLightMode) Color(0x88FFFFFF) else neonCyan.copy(alpha = 0.28f)
                val labelInk = if (state.isLightMode) Color(0xFF0E1F1D) else Color.White

                items.forEachIndexed { idx, item ->
                    val deg = anglesDeg[idx]
                    val theta = (if (isRight) 180.0 + deg else deg) * PI / 180.0
                    val orbCx = hubXPx + (radiusPx * expandProgress * cos(theta)).toFloat()
                    val orbCy = hubYPx + (radiusPx * expandProgress * sin(theta)).toFloat()

                    val orbBg = when {
                        item.isActive -> Brush.radialGradient(
                            listOf(neonCyan.copy(alpha = 0.48f), Color(0xCC102826))
                        )
                        state.isLightMode -> Brush.radialGradient(
                            listOf(Color(0xF0EEF7F5), Color(0xE0D7EAE6))
                        )
                        else -> Brush.radialGradient(
                            listOf(Color(0xE6223535), Color(0xEB0E181A))
                        )
                    }

                    val rowWidthPx = with(density) { 196.dp.toPx() }
                    val offsetX = if (isRight) {
                        (orbCx + orbHalfPx - rowWidthPx).roundToInt()
                    } else {
                        (orbCx - orbHalfPx).roundToInt()
                    }
                    val offsetY = (orbCy - orbHalfPx).roundToInt()

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .offset { IntOffset(offsetX, offsetY) }
                            .width(196.dp)
                            .graphicsLayer {
                                alpha = expandProgress.coerceIn(0f, 1f)
                                val sc = 0.72f + 0.28f * expandProgress
                                scaleX = sc
                                scaleY = sc
                            }
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                isExpanded = false
                                item.onClick()
                            }
                    ) {
                        if (isRight) {
                            Spacer(modifier = Modifier.weight(1f))
                            Box(
                                modifier = Modifier
                                    .clip(labelShape)
                                    .background(labelBg)
                                    .border(0.75.dp, labelBorder, labelShape)
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = item.label,
                                    color = labelInk,
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Medium,
                                    maxLines = 1
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                        }

                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(orbSize)
                                .shadow(
                                    elevation = if (item.isActive) 14.dp else 10.dp,
                                    shape = CircleShape,
                                    ambientColor = neonCyan.copy(alpha = 0.55f),
                                    spotColor = neonCyan.copy(alpha = 0.55f)
                                )
                                .clip(CircleShape)
                                .background(orbBg)
                                .border(
                                    width = if (item.isActive) 1.6.dp else 1.2.dp,
                                    color = neonCyan.copy(alpha = if (item.isActive) 0.95f else 0.72f),
                                    shape = CircleShape
                                )
                        ) {
                            Icon(
                                imageVector = item.icon,
                                contentDescription = item.label,
                                tint = if (item.isActive) Color.White else if (state.isLightMode) Color(0xFF0E2422) else Color(0xFFE6FFFA),
                                modifier = Modifier.size(21.dp)
                            )
                        }

                        if (!isRight) {
                            Spacer(modifier = Modifier.width(8.dp))
                            Box(
                                modifier = Modifier
                                    .clip(labelShape)
                                    .background(labelBg)
                                    .border(0.75.dp, labelBorder, labelShape)
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = item.label,
                                    color = labelInk,
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Medium,
                                    maxLines = 1
                                )
                            }
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}
