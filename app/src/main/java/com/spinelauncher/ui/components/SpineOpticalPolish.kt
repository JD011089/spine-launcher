package com.spinelauncher.ui.components

import android.view.HapticFeedbackConstants
import android.view.View
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.sin

/**
 * Tactile haptic detents built on Android 12+ (minSdk 31) platform constants.
 * Provides crisp watch-like mechanical ticks for dial scrubbing, face flipping,
 * deck switching, and T9 glass keycaps without relying on harsh vibrations.
 */
object SpineHaptics {
    fun tick(view: View) {
        runCatching { view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK) }
    }

    fun confirm(view: View) {
        runCatching { view.performHapticFeedback(HapticFeedbackConstants.CONFIRM) }
    }

    fun heavy(view: View) {
        runCatching { view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS) }
    }
}

/**
 * Adds a subtle optical specular bevel & grazing rim sheen to Liquid Crystal glass surfaces.
 * Uses a single lightweight sweep gradient along the top-left edge and soft bounce along bottom-right.
 */
fun Modifier.specularGlassRim(
    isLight: Boolean,
    cornerRadius: Dp = 24.dp,
    shimmerOffset: Float = 0.28f
): Modifier = this.drawWithContent {
    drawContent()
    if (size.width <= 2f || size.height <= 2f) return@drawWithContent
    val cr = cornerRadius.toPx().coerceAtMost(size.minDimension / 2f)
    val startX = (size.width * (shimmerOffset - 0.35f)).coerceIn(-size.width * 0.2f, size.width)
    val endX = (size.width * (shimmerOffset + 0.65f)).coerceIn(0f, size.width * 1.2f)
    val peakAlpha = if (isLight) 0.78f else 0.36f
    val softAlpha = if (isLight) 0.22f else 0.08f
    drawRoundRect(
        brush = Brush.linearGradient(
            colors = listOf(
                Color.White.copy(alpha = peakAlpha),
                Color.White.copy(alpha = softAlpha),
                Color.Transparent,
                Color.White.copy(alpha = softAlpha * 0.85f)
            ),
            start = Offset(startX, 0f),
            end = Offset(endX, size.height)
        ),
        topLeft = Offset(0.5f, 0.5f),
        size = Size((size.width - 1f).coerceAtLeast(1f), (size.height - 1f).coerceAtLeast(1f)),
        cornerRadius = CornerRadius(cr, cr),
        style = Stroke(width = 1.15.dp.toPx())
    )
}

/**
 * Crisp 4-bar miniature live audio waveform for the Center Orbital Dial's Music face.
 */
@Composable
fun LiveMiniWaveform(
    isPlaying: Boolean,
    color: Color,
    modifier: Modifier = Modifier.size(width = 24.dp, height = 12.dp)
) {
    val phase = if (isPlaying) {
        val infinite = rememberInfiniteTransition(label = "miniWave")
        val p by infinite.animateFloat(
            initialValue = 0f,
            targetValue = (2f * PI).toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1200, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "wavePhase"
        )
        p
    } else {
        0f
    }

    Canvas(modifier = modifier) {
        if (size.width <= 2f || size.height <= 2f) return@Canvas
        val barCount = 4
        val gap = size.width * 0.14f
        val barW = ((size.width - gap * (barCount - 1)) / barCount).coerceAtLeast(1.5f)
        val r = barW / 2f
        val offsets = floatArrayOf(0f, 1.3f, 2.5f, 0.7f)
        for (i in 0 until barCount) {
            val hFrac = if (isPlaying) {
                (0.32f + 0.68f * ((sin(phase + offsets[i]) + 1f) * 0.5f)).coerceIn(0.24f, 1f)
            } else {
                0.28f + (i % 2) * 0.16f
            }
            val bh = (size.height * hFrac).coerceAtLeast(barW)
            val x = i * (barW + gap)
            drawRoundRect(
                color = color,
                topLeft = Offset(x, size.height - bh),
                size = Size(barW, bh),
                cornerRadius = CornerRadius(r, r)
            )
        }
    }
}
