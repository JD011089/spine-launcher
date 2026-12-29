package com.spinelauncher.ui.components

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Renders Spine's Living Halo Progress Ring around the circular Dome / Orbit Hub.
 * - Supports Material 3 Expressive sinusoidal wavy progress while audio is actively playing,
 *   smoothly flattening to a crisp circular arc when paused or showing Battery / Timer / Weather.
 * - Optionally draws a glowing playhead bead at the exact live tip of the progress arc.
 */
internal fun DrawScope.drawLivingHaloRing(
    center: Offset,
    haloDiameterPx: Float,
    progress: Float,
    accentColor: Color,
    trackColor: Color,
    bloomAlpha: Float,
    trackStrokePx: Float,
    bloomStrokePx: Float,
    coreStrokePx: Float,
    waveAmplitudePx: Float = 0f,
    wavePhaseRad: Float = 0f,
    wavesPerFullCircle: Float = 16f,
    showPlayheadDot: Boolean = false
) {
    val clampedProgress = progress.coerceIn(0.02f, 1f)
    val sweepDeg = 360f * clampedProgress
    val baseRadius = haloDiameterPx / 2f
    val topLeft = Offset(
        x = center.x - baseRadius,
        y = center.y - baseRadius
    )
    val arcSize = Size(haloDiameterPx, haloDiameterPx)

    // 1. Subtle frosted full-circle rim track (flat remaining portion)
    drawArc(
        color = trackColor,
        startAngle = -90f,
        sweepAngle = 360f,
        useCenter = false,
        topLeft = topLeft,
        size = arcSize,
        style = Stroke(width = trackStrokePx, cap = StrokeCap.Round)
    )

    // 2. Active progress arc (Material 3 Expressive wavy path when playing audio, smooth arc otherwise)
    if (waveAmplitudePx > 0.12f) {
        val wavyPath = buildWavyCircularArcPath(
            center = center,
            baseRadius = baseRadius,
            startAngleDeg = -90f,
            sweepAngleDeg = sweepDeg,
            amplitudePx = waveAmplitudePx,
            phaseRad = wavePhaseRad,
            wavesPerFullCircle = wavesPerFullCircle
        )
        drawPath(
            path = wavyPath,
            color = accentColor.copy(alpha = bloomAlpha),
            style = Stroke(width = bloomStrokePx, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
        drawPath(
            path = wavyPath,
            color = accentColor,
            style = Stroke(width = coreStrokePx, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    } else {
        drawArc(
            color = accentColor.copy(alpha = bloomAlpha),
            startAngle = -90f,
            sweepAngle = sweepDeg,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = bloomStrokePx, cap = StrokeCap.Round)
        )
        drawArc(
            color = accentColor,
            startAngle = -90f,
            sweepAngle = sweepDeg,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = coreStrokePx, cap = StrokeCap.Round)
        )
    }

    // 3. Glowing playhead indicator dot right at the live tip of the audio progress ring
    if (showPlayheadDot) {
        val tipAngleRad = (-90.0 + sweepDeg.toDouble()) * PI / 180.0
        val tip = Offset(
            x = center.x + (baseRadius * cos(tipAngleRad)).toFloat(),
            y = center.y + (baseRadius * sin(tipAngleRad)).toFloat()
        )
        drawCircle(
            color = accentColor.copy(alpha = (bloomAlpha + 0.16f).coerceIn(0.25f, 0.55f)),
            radius = coreStrokePx * 2.0f,
            center = tip
        )
        drawCircle(
            color = Color.White,
            radius = coreStrokePx * 1.15f,
            center = tip
        )
        drawCircle(
            color = accentColor,
            radius = coreStrokePx * 0.72f,
            center = tip
        )
    }
}

internal fun buildWavyCircularArcPath(
    center: Offset,
    baseRadius: Float,
    startAngleDeg: Float,
    sweepAngleDeg: Float,
    amplitudePx: Float,
    phaseRad: Float,
    wavesPerFullCircle: Float
): Path {
    val path = Path()
    val safeSweep = sweepAngleDeg.coerceIn(1f, 360f)
    val steps = (safeSweep * 1.35f).toInt().coerceIn(28, 320)
    val startRad = startAngleDeg.toDouble() * PI / 180.0
    val sweepRad = safeSweep.toDouble() * PI / 180.0
    val taperWindowDeg = minOf(12f, safeSweep * 0.25f)
    val isFullLoop = safeSweep >= 358f

    for (i in 0..steps) {
        val frac = i.toFloat() / steps.toFloat()
        val degAlong = safeSweep * frac
        val theta = startRad + sweepRad * frac.toDouble()
        val angleFromStartRad = sweepRad * frac.toDouble()

        val taper = if (isFullLoop) {
            1f
        } else {
            val startT = (degAlong / taperWindowDeg).coerceIn(0f, 1f)
            val endT = ((safeSweep - degAlong) / taperWindowDeg).coerceIn(0f, 1f)
            val edge = minOf(startT, endT)
            // Smoothstep for silk-smooth entry and exit at start/playhead
            edge * edge * (3f - 2f * edge)
        }

        val waveOffset = amplitudePx * taper * sin(wavesPerFullCircle.toDouble() * angleFromStartRad - phaseRad.toDouble()).toFloat()
        val r = baseRadius + waveOffset
        val x = center.x + (r * cos(theta)).toFloat()
        val y = center.y + (r * sin(theta)).toFloat()

        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    return path
}

/**
 * Renders the split Dual-Arc Living Halo Ring from Mockup #3 for the Modular Smart Dome:
 * - Left glowing cyan arc: Phone Battery % (with curved rim label e.g. "PHONE 84%")
 * - Right glowing violet arc: Connected Bluetooth Earbuds/Watch % or Daily Step Goal % (e.g. "BUDS 92%")
 */
internal fun DrawScope.drawDualArcLivingHaloRing(
    center: Offset,
    haloDiameterPx: Float,
    leftProgress: Float,
    rightProgress: Float,
    stepsOnly: Boolean,
    leftColor: Color,
    rightColor: Color,
    trackColor: Color,
    bloomAlpha: Float,
    trackStrokePx: Float,
    bloomStrokePx: Float,
    coreStrokePx: Float,
    leftRimLabel: String,
    rightRimLabel: String,
    labelColorArgb: Int
) {
    val baseRadius = haloDiameterPx / 2f
    if (baseRadius <= 4f) return
    val topLeft = Offset(center.x - baseRadius, center.y - baseRadius)
    val arcSize = Size(haloDiameterPx, haloDiameterPx)

    // On the dedicated Steps page neither battery belongs in the progress ring.
    if (stepsOnly) {
        drawCircle(trackColor, baseRadius, center, style = Stroke(trackStrokePx))
        if (rightProgress > 0f) {
            drawArc(rightColor, -90f, 360f * rightProgress.coerceAtMost(1f), false,
                topLeft, arcSize, style = Stroke(coreStrokePx, cap = StrokeCap.Round))
        }
        return
    }

    // Left hemisphere track: 102° -> 258° (156° span, sweeping clockwise from bottom-left up to top-left)
    val leftStart = 102f
    val maxHalfSweep = 156f
    // Right hemisphere track: -78° -> +78° (156° span, sweeping clockwise from top-right down to bottom-right)
    val rightStart = -78f

    drawArc(
        color = trackColor,
        startAngle = leftStart,
        sweepAngle = maxHalfSweep,
        useCenter = false,
        topLeft = topLeft,
        size = arcSize,
        style = Stroke(width = trackStrokePx, cap = StrokeCap.Round)
    )
    drawArc(
        color = trackColor,
        startAngle = rightStart,
        sweepAngle = maxHalfSweep,
        useCenter = false,
        topLeft = topLeft,
        size = arcSize,
        style = Stroke(width = trackStrokePx, cap = StrokeCap.Round)
    )

    // Active Left Cyan Arc (anchored from bottom-left upward, multi-layer neon bloom matching Mockup #3)
    val leftSweep = maxHalfSweep * leftProgress.coerceIn(0.05f, 1f)
    drawArc(
        color = leftColor.copy(alpha = (bloomAlpha * 0.42f).coerceIn(0.10f, 0.28f)),
        startAngle = leftStart,
        sweepAngle = leftSweep,
        useCenter = false,
        topLeft = topLeft,
        size = arcSize,
        style = Stroke(width = bloomStrokePx * 1.75f, cap = StrokeCap.Round)
    )
    drawArc(
        color = leftColor.copy(alpha = (bloomAlpha * 0.85f).coerceIn(0.22f, 0.52f)),
        startAngle = leftStart,
        sweepAngle = leftSweep,
        useCenter = false,
        topLeft = topLeft,
        size = arcSize,
        style = Stroke(width = bloomStrokePx, cap = StrokeCap.Round)
    )
    drawArc(
        color = leftColor,
        startAngle = leftStart,
        sweepAngle = leftSweep,
        useCenter = false,
        topLeft = topLeft,
        size = arcSize,
        style = Stroke(width = coreStrokePx, cap = StrokeCap.Round)
    )
    drawArc(
        color = Color.White.copy(alpha = 0.48f),
        startAngle = leftStart,
        sweepAngle = leftSweep,
        useCenter = false,
        topLeft = topLeft,
        size = arcSize,
        style = Stroke(width = coreStrokePx * 0.36f, cap = StrokeCap.Round)
    )

    // Active Right Violet Arc (sweeping from top-right downward, multi-layer neon bloom matching Mockup #3)
    val rightSweep = maxHalfSweep * rightProgress.coerceIn(0f, 1f)
    if (rightSweep > 0f) {
        drawArc(
            color = rightColor.copy(alpha = (bloomAlpha * 0.42f).coerceIn(0.10f, 0.28f)),
            startAngle = rightStart,
            sweepAngle = rightSweep,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = bloomStrokePx * 1.75f, cap = StrokeCap.Round)
        )
        drawArc(
            color = rightColor.copy(alpha = (bloomAlpha * 0.85f).coerceIn(0.22f, 0.52f)),
            startAngle = rightStart,
            sweepAngle = rightSweep,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = bloomStrokePx, cap = StrokeCap.Round)
        )
        drawArc(
            color = rightColor,
            startAngle = rightStart,
            sweepAngle = rightSweep,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = coreStrokePx, cap = StrokeCap.Round)
        )
        drawArc(
            color = Color.White.copy(alpha = 0.44f),
            startAngle = rightStart,
            sweepAngle = rightSweep,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = coreStrokePx * 0.36f, cap = StrokeCap.Round)
        )
    }

    // Crisp curved micro-labels centered cleanly inside the recessed outer bezel channel ("PHONE 84%" / "BUDS 92%")
    val labelRadius = baseRadius + coreStrokePx * 2.55f
    val labelRect = android.graphics.RectF(
        center.x - labelRadius,
        center.y - labelRadius,
        center.x + labelRadius,
        center.y + labelRadius
    )
    val textPaint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
        color = labelColorArgb
        textSize = (baseRadius * 0.118f).coerceIn(13f, 20f)
        textAlign = android.graphics.Paint.Align.CENTER
        letterSpacing = 0.08f
        typeface = android.graphics.Typeface.create(android.graphics.Typeface.DEFAULT, android.graphics.Typeface.BOLD)
    }

    val nativeCanvas = drawContext.canvas.nativeCanvas
    if (leftRimLabel.isNotBlank()) {
        val leftTextPath = android.graphics.Path().apply {
            addArc(labelRect, 198f, 64f)
        }
        nativeCanvas.drawTextOnPath(com.spinelauncher.data.SpineI18n.t(leftRimLabel), leftTextPath, 0f, 0f, textPaint)
    }
    if (rightRimLabel.isNotBlank()) {
        val rightTextPath = android.graphics.Path().apply {
            addArc(labelRect, -82f, 64f)
        }
        nativeCanvas.drawTextOnPath(com.spinelauncher.data.SpineI18n.t(rightRimLabel), rightTextPath, 0f, 0f, textPaint)
    }
}

