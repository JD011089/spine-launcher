package com.spinelauncher.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material3.Icon
import com.spinelauncher.ui.theme.SpineText as Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.spinelauncher.data.HomeLayout
import com.spinelauncher.data.RailSide
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.sin

/**
 * Full-screen charging animation that mirrors the user's chosen home layout:
 *  - Thumb Arc  → glowing bottom dome whose wavy ring fills to the battery level.
 *  - Orbit Dial → central dial with expanding pulse rings and orbiting energy beads.
 *  - Spine Rail → a liquid-filled vertical rail that rises with the battery level.
 *
 * When [ambientMode] is true (Android Screen Saver / Daydream), uses a deeper OLED-friendly
 * backdrop and gently orbits the content by a few dp over time to protect against burn-in.
 */
@Composable
fun ChargingAnimation(
    layout: HomeLayout,
    level: Int,
    isFull: Boolean,
    isLight: Boolean,
    railSide: RailSide,
    timeText: String,
    ambientMode: Boolean = false,
    reduceMotion: Boolean = false,
    modifier: Modifier = Modifier
) {
    val accent = if (isLight && !ambientMode) Color(0xFF1F8A5B) else Color(0xFF5BE3A0)
    val ink = if (isLight && !ambientMode) Color(0xFF0F1A14) else Color(0xFFF1F7F3)
    val inkMuted = ink.copy(alpha = 0.62f)
    val bg = when {
        ambientMode -> Brush.verticalGradient(listOf(Color.Black, Color(0xFF050B08)))
        isLight -> Brush.verticalGradient(listOf(Color(0xFFEAF2EC), Color(0xFFD7E5DB)))
        else -> Brush.verticalGradient(listOf(Color(0xFF050A07), Color(0xFF0E1A13)))
    }

    val infinite = rememberInfiniteTransition(label = "charge")
    val animPhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(2800, easing = LinearEasing)),
        label = "chargePhase"
    )
    val animPulse by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2400, easing = LinearEasing)),
        label = "chargePulse"
    )
    val driftAngle by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(24000, easing = LinearEasing)),
        label = "oledDrift"
    )

    val phase = if (reduceMotion) 0f else animPhase
    val pulse = if (reduceMotion) 0.25f else animPulse
    val driftRadiusPx = with(LocalDensity.current) { if (ambientMode && !reduceMotion) 10.dp.toPx() else 0f }

    var started by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { started = true }
    val fill by animateFloatAsState(
        targetValue = if (started) level.coerceIn(0, 100) / 100f else 0f,
        animationSpec = tween(if (reduceMotion) 0 else 1700, easing = FastOutSlowInEasing),
        label = "chargeFill"
    )
    val statusText = if (isFull) "Fully charged" else "Charging"

    Box(modifier = modifier.fillMaxSize().background(bg)) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    if (driftRadiusPx > 0f) {
                        translationX = driftRadiusPx * cos(driftAngle)
                        translationY = driftRadiusPx * sin(driftAngle)
                    }
                }
        ) {
            when (layout) {
                HomeLayout.THUMB_ARC,
                HomeLayout.NEBULA_CONSOLE,
                HomeLayout.CRESCENT_BAR -> ThumbArcCharge(fill, level, statusText, accent, ink, inkMuted, phase, pulse)
                HomeLayout.ORBIT_DIAL -> OrbitDialCharge(fill, level, statusText, accent, ink, inkMuted, phase, pulse)
                HomeLayout.SPINE_RAIL -> SpineRailCharge(fill, level, statusText, accent, ink, inkMuted, phase, pulse, railSide)
            }
            Text(
                text = timeText,
                color = ink.copy(alpha = 0.9f),
                fontSize = 54.sp,
                fontWeight = FontWeight.Light,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 96.dp)
            )
        }
    }
}

@Composable
private fun BoxScope.ThumbArcCharge(
    fill: Float, level: Int, status: String,
    accent: Color, ink: Color, inkMuted: Color, phase: Float, pulse: Float
) {
    // Rising aura from the bottom shelf + drifting energy motes
    Canvas(modifier = Modifier.fillMaxSize()) {
        if (size.width <= 0f || size.height <= 0f) return@Canvas
        val auraR = (size.width * 0.85f).coerceAtLeast(1f)
        drawCircle(
            brush = Brush.radialGradient(
                listOf(accent.copy(alpha = 0.30f + 0.10f * sin(phase)), Color.Transparent),
                center = Offset(size.width / 2f, size.height * 0.78f),
                radius = auraR
            ),
            radius = auraR,
            center = Offset(size.width / 2f, size.height * 0.78f)
        )
        repeat(9) { i ->
            val t = (pulse + i / 9f) % 1f
            val x = size.width * (0.18f + 0.64f * ((i * 37 % 100) / 100f)) + 14.dp.toPx() * sin(phase + i)
            val y = size.height * (0.86f - 0.5f * t)
            drawCircle(accent.copy(alpha = (1f - t) * 0.55f), radius = (2f + (i % 3)).dp.toPx(), center = Offset(x, y))
        }
    }
    DialBody(
        dialSize = 250.dp, fill = fill, level = level, status = status,
        accent = accent, ink = ink, inkMuted = inkMuted, phase = phase, pulse = pulse,
        pulseRings = false, beads = false,
        modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 120.dp)
    )
}

@Composable
private fun BoxScope.OrbitDialCharge(
    fill: Float, level: Int, status: String,
    accent: Color, ink: Color, inkMuted: Color, phase: Float, pulse: Float
) {
    DialBody(
        dialSize = 240.dp, fill = fill, level = level, status = status,
        accent = accent, ink = ink, inkMuted = inkMuted, phase = phase, pulse = pulse,
        pulseRings = true, beads = true,
        modifier = Modifier.align(Alignment.Center)
    )
}

@Composable
private fun DialBody(
    dialSize: Dp, fill: Float, level: Int, status: String,
    accent: Color, ink: Color, inkMuted: Color, phase: Float, pulse: Float,
    pulseRings: Boolean, beads: Boolean, modifier: Modifier
) {
    Box(modifier = modifier.size(dialSize * 1.5f), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            if (size.width <= 0f || size.height <= 0f) return@Canvas
            val c = Offset(size.width / 2f, size.height / 2f)
            val r = (dialSize.toPx() / 2f).coerceAtLeast(1f)
            if (pulseRings) {
                repeat(3) { i ->
                    val t = (pulse + i / 3f) % 1f
                    drawCircle(
                        color = accent.copy(alpha = (1f - t) * 0.35f),
                        radius = r * (1.02f + 0.5f * t),
                        center = c,
                        style = Stroke(width = 2.dp.toPx())
                    )
                }
            }
            // Dome body
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(accent.copy(alpha = 0.22f), accent.copy(alpha = 0.06f)),
                    center = c, radius = r
                ),
                radius = r, center = c
            )
            drawCircle(ink.copy(alpha = 0.10f), radius = r, center = c, style = Stroke(2.5.dp.toPx()))
            // Soft glow behind the progress ring
            wavyArc(c, r, -90f, 360f * fill, 0f, 1f, 0f, accent.copy(alpha = 0.28f), 12.dp.toPx())
            // Wavy progress ring (Material 3 Expressive)
            wavyArc(c, r, -90f, 360f * fill, 3.2.dp.toPx(), 16f, phase, accent, 5.dp.toPx())
            // Playhead bead at the ring head
            if (fill > 0.01f) {
                val a = Math.toRadians((-90f + 360f * fill).toDouble())
                drawCircle(Color.White, 5.5.dp.toPx(), Offset(c.x + r * cos(a).toFloat(), c.y + r * sin(a).toFloat()))
            }
            if (beads) {
                repeat(6) { i ->
                    val a = phase * 0.7f + i * (2f * PI.toFloat() / 6f)
                    val rr = r * 0.80f
                    drawCircle(
                        accent.copy(alpha = 0.35f + 0.4f * ((i + 1) / 6f)),
                        radius = (3f + i * 0.6f).dp.toPx(),
                        center = Offset(c.x + rr * cos(a), c.y + rr * sin(a))
                    )
                }
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(Icons.Filled.Bolt, contentDescription = null, tint = accent, modifier = Modifier.size(30.dp))
            Text("$level%", color = ink, fontSize = 52.sp, fontWeight = FontWeight.Light)
            Text(status, color = inkMuted, fontSize = 14.sp, fontWeight = FontWeight.Medium)
        }
    }
}

@Composable
private fun BoxScope.SpineRailCharge(
    fill: Float, level: Int, status: String,
    accent: Color, ink: Color, inkMuted: Color, phase: Float, pulse: Float,
    railSide: RailSide
) {
    val onRight = railSide == RailSide.RIGHT
    Row(
        modifier = Modifier
            .align(if (onRight) Alignment.CenterEnd else Alignment.CenterStart)
            .fillMaxHeight(0.62f)
            .padding(horizontal = 36.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        val label: @Composable () -> Unit = {
            Column(horizontalAlignment = if (onRight) Alignment.End else Alignment.Start) {
                Icon(Icons.Filled.Bolt, contentDescription = null, tint = accent, modifier = Modifier.size(30.dp))
                Text("$level%", color = ink, fontSize = 52.sp, fontWeight = FontWeight.Light)
                Text(status, color = inkMuted, fontSize = 14.sp, fontWeight = FontWeight.Medium)
            }
        }
        val rail: @Composable () -> Unit = {
            Canvas(modifier = Modifier.size(width = 30.dp, height = 360.dp)) {
                if (size.width <= 0f || size.height <= 0f) return@Canvas
                val corner = CornerRadius(size.width / 2f)
                val trackPath = Path().apply {
                    addRoundRect(RoundRect(0f, 0f, size.width, size.height, corner))
                }
                drawPath(trackPath, ink.copy(alpha = 0.10f))
                clipPath(trackPath) {
                    val top = size.height * (1f - fill)
                    val wave = Path().apply {
                        moveTo(0f, size.height)
                        lineTo(0f, top)
                        val steps = 24
                        for (i in 0..steps) {
                            val x = size.width * i / steps
                            lineTo(x, top + 4.dp.toPx() * sin(phase * 1.4f + i * 0.9f))
                        }
                        lineTo(size.width, size.height)
                        close()
                    }
                    val gradStart = top.coerceAtMost(size.height - 1f)
                    drawPath(wave, Brush.verticalGradient(listOf(accent, accent.copy(alpha = 0.55f)), startY = gradStart, endY = size.height))
                    // rising sparkle beads inside the liquid
                    repeat(4) { i ->
                        val t = (pulse + i / 4f) % 1f
                        drawCircle(
                            Color.White.copy(alpha = (1f - t) * 0.6f),
                            radius = 2.5.dp.toPx(),
                            center = Offset(size.width * (0.3f + 0.4f * ((i * 53 % 10) / 10f)), size.height - (size.height - top) * t)
                        )
                    }
                }
                drawPath(trackPath, accent.copy(alpha = 0.5f), style = Stroke(1.5.dp.toPx()))
            }
        }
        if (onRight) { label(); Box(Modifier.size(20.dp)); rail() } else { rail(); Box(Modifier.size(20.dp)); label() }
    }
}

/** Draws an arc whose radius ripples like a sine wave (Material 3 Expressive wavy progress). */
private fun DrawScope.wavyArc(
    center: Offset, radius: Float, startDeg: Float, sweepDeg: Float,
    amplitude: Float, waves: Float, phase: Float, color: Color, strokeWidth: Float
) {
    if (sweepDeg <= 0.5f) return
    val steps = max(8, (sweepDeg / 2f).toInt())
    val path = Path()
    for (i in 0..steps) {
        val t = i / steps.toFloat()
        val ang = Math.toRadians((startDeg + sweepDeg * t).toDouble())
        val envelope = (sin(PI * t.coerceIn(0f, 1f)).toFloat()).coerceIn(0.35f, 1f)
        val rr = radius + amplitude * envelope * sin(waves * 2f * PI.toFloat() * t + phase)
        val x = center.x + rr * cos(ang).toFloat()
        val y = center.y + rr * sin(ang).toFloat()
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    drawPath(path, color, style = Stroke(width = strokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round))
}
