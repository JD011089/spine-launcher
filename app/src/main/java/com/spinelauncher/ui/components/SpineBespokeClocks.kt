package com.spinelauncher.ui.components

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.spinelauncher.data.ClockStyle
import com.spinelauncher.ui.theme.SpineText as Text
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/**
 * Low-power smoothed phone tilt observer (-1..+1 on X and Y) for subtle 3D parallax depth
 * between our 6 bespoke clocks and their bundled wallpapers. Automatically unregisters
 * whenever the home screen is not composed (zero background battery drain).
 */
@Composable
private fun rememberClockTilt(enabled: Boolean): State<Offset> {
    val context = LocalContext.current
    val tiltState = remember { mutableStateOf(Offset.Zero) }

    DisposableEffect(context, enabled) {
        if (!enabled) {
            tiltState.value = Offset.Zero
            return@DisposableEffect onDispose {}
        }
        val mgr = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        val sensor = mgr?.getDefaultSensor(Sensor.TYPE_GRAVITY)
            ?: mgr?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        if (mgr == null || sensor == null) {
            return@DisposableEffect onDispose {}
        }
        var smoothX = 0f
        var smoothY = 0f
        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                val nx = (-event.values[0] / 5.5f).coerceIn(-1f, 1f)
                val ny = ((event.values[1] - 4.5f) / 5.5f).coerceIn(-1f, 1f)
                smoothX += (nx - smoothX) * 0.14f
                smoothY += (ny - smoothY) * 0.14f
                if (abs(smoothX - tiltState.value.x) > 0.015f || abs(smoothY - tiltState.value.y) > 0.015f) {
                    tiltState.value = Offset(smoothX, smoothY)
                }
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }
        mgr.registerListener(listener, sensor, SensorManager.SENSOR_DELAY_UI)
        onDispose {
            mgr.unregisterListener(listener)
        }
    }
    return tiltState
}

/**
 * 6 Bespoke, Architectural, Living Wallpaper-Interactive Clock Worlds for Spine Launcher:
 * - MOLTEN_SPLIT (Liquid Obsidian Silk / Peaks): Alpine clouds & silhouetted birds gliding BEHIND the
 *   Swiss hour + foreground obsidian ridge occlusion & rising molten-gold embers IN FRONT.
 * - AURORA_MASK (Volumetric Aurora): Twinkling stars & shooting stars streaking BEHIND the aurora-masked
 *   numerals + miniature arctic pine silhouettes & living northern-lights veil IN FRONT.
 * - GLASS_CAPSULES (Iridescent Liquid Glass): Rising iridescent prism bubbles BEHIND the 4 frosted
 *   3D-tilting glass tiles + a floating refractive crystal droplet gliding IN FRONT.
 * - SOLAR_CHRONO (Solar Corona Eclipse): Tilted 3D Saturn-style golden dust ring & orbiting mini moon
 *   looping BEHIND the top of the 60-tick eclipse dial and crossing IN FRONT of the bottom.
 * - KINTSUGI_SEAL (Kintsugi Porcelain): Delicate gold-leaf & sakura petals drifting BEHIND and IN FRONT
 *   of the porcelain cartouche + branching 24k molten-gold cracks with a flowing gold light bead.
 * - BRICKCRAFT_3D (Brickcraft City): Fluffy 3D toy-brick clouds drifting BEHIND the studded matrix digits
 *   + a cute miniature colorful hot-air balloon floating IN FRONT + domino brick-hop spring physics.
 */
@Composable
fun SpineBespokeClock(
    style: ClockStyle,
    timeText: String,
    dateText: String,
    weatherSummary: String?,
    batteryPercent: Int,
    isLight: Boolean,
    clockSizeSp: Float,
    interactiveDepth: Boolean = true,
    modifier: Modifier = Modifier
) {
    val scale = (clockSizeSp / 60f).coerceIn(0.76f, 1.24f)
    val parts = timeText.split(":")
    val hourStr = parts.getOrNull(0)?.padStart(2, '0') ?: "10"
    val minStr = parts.getOrNull(1)?.take(2)?.padStart(2, '0') ?: "08"

    val infinite = rememberInfiniteTransition(label = "bespokeClock")
    val phase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 12_000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "clockPhase"
    )

    val tilt by rememberClockTilt(enabled = interactiveDepth)
    val pulseAnim = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(style) {
        pulseAnim.snapTo(1f)
        pulseAnim.animateTo(0f, animationSpec = tween(durationMillis = 1150, easing = FastOutSlowInEasing))
    }

    // Observe touches on Initial pass without consuming clicks so existing clickable (Alarms) stays intact
    val interactiveMod = modifier.pointerInput(style) {
        awaitPointerEventScope {
            while (true) {
                val ev = awaitPointerEvent(PointerEventPass.Initial)
                if (ev.changes.any { it.pressed && !it.previousPressed }) {
                    scope.launch {
                        pulseAnim.snapTo(1f)
                        pulseAnim.animateTo(0f, animationSpec = tween(durationMillis = 1000, easing = FastOutSlowInEasing))
                    }
                }
            }
        }
    }
    val pulse = pulseAnim.value

    when (style) {
        ClockStyle.MOLTEN_SPLIT -> MoltenSplitClock(hourStr, minStr, dateText, weatherSummary, isLight, scale, phase, tilt, pulse, interactiveMod)
        ClockStyle.AURORA_MASK -> AuroraMaskClock(timeText, dateText, weatherSummary, batteryPercent, isLight, scale, phase, tilt, pulse, interactiveMod)
        ClockStyle.GLASS_CAPSULES -> GlassCapsulesClock(hourStr, minStr, dateText, weatherSummary, isLight, scale, phase, tilt, pulse, interactiveMod)
        ClockStyle.SOLAR_CHRONO -> SolarChronoClock(timeText, dateText, weatherSummary, isLight, scale, phase, tilt, pulse, interactiveMod)
        ClockStyle.KINTSUGI_SEAL -> KintsugiSealClock(hourStr, minStr, dateText, weatherSummary, isLight, scale, phase, tilt, pulse, interactiveMod)
        ClockStyle.BRICKCRAFT_3D -> Brickcraft3DClock(hourStr, minStr, dateText, weatherSummary, isLight, scale, phase, tilt, pulse, interactiveMod)
        else -> Unit
    }
}

internal fun DrawScope.drawSoftCloud(x: Float, y: Float, r: Float, color: Color) {
    drawCircle(color = color, radius = r, center = Offset(x, y))
    drawCircle(color = color, radius = r * 1.15f, center = Offset(x + r * 0.9f, y - r * 0.25f))
    drawCircle(color = color, radius = r * 0.85f, center = Offset(x + r * 1.9f, y))
}

@Composable
private fun MoltenSplitClock(
    hourStr: String,
    minStr: String,
    dateText: String,
    weatherSummary: String?,
    isLight: Boolean,
    scale: Float,
    phase: Float,
    tilt: Offset,
    pulse: Float,
    modifier: Modifier
) {
    val ink = if (isLight) Color(0xFF1E293B) else Color(0xFFE2E8F0)
    val accent = if (isLight) Color(0xFF0284C7) else Color(0xFFFDE68A)
    val muted = if (isLight) Color(0xFF334155).copy(alpha = 0.78f) else Color(0xFFCBD5E1).copy(alpha = 0.78f)

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier.padding(vertical = 4.dp)
    ) {
        // 1. LAYER BEHIND: Soft alpine clouds + tiny flock of gliding mountain birds behind the Swiss hour!
        Canvas(modifier = Modifier.matchParentSize()) {
            val cloudCol = if (isLight) Color(0x3894A3B8) else Color(0x24E2E8F0)
            val span = size.width + 90.dp.toPx()
            val c1x = ((phase * span) % span) - 45.dp.toPx() - tilt.x * 5.dp.toPx()
            val c2x = (((phase * 0.7f + 0.45f) % 1f) * span) - 45.dp.toPx() - tilt.x * 3.dp.toPx()
            drawSoftCloud(c1x, size.height * 0.28f, 13.dp.toPx(), cloudCol)
            drawSoftCloud(c2x, size.height * 0.56f, 10.dp.toPx(), cloudCol.copy(alpha = cloudCol.alpha * 0.75f))

            // Tiny distant mountain birds gliding behind the digits
            val birdX = ((phase * 1.4f % 1f) * (size.width + 50.dp.toPx())) - 25.dp.toPx()
            val birdCol = accent.copy(alpha = if (isLight) 0.55f else 0.48f)
            val offsets = listOf(Offset(0f, 0f), Offset(11.dp.toPx(), -5.dp.toPx()), Offset(20.dp.toPx(), 3.dp.toPx()))
            offsets.forEachIndexed { i, off ->
                val bx = birdX + off.x
                val by = size.height * 0.18f + off.y
                val flap = sin(phase * 18f * PI.toFloat() + i * 1.2f) * 2.2.dp.toPx()
                val w = 4.2.dp.toPx()
                val p = Path().apply {
                    moveTo(bx - w, by + flap)
                    quadraticTo(bx - w * 0.3f, by - 2.dp.toPx(), bx, by)
                    quadraticTo(bx + w * 0.3f, by - 2.dp.toPx(), bx + w, by + flap)
                }
                drawPath(path = p, color = birdCol, style = Stroke(width = 1.2.dp.toPx(), cap = StrokeCap.Round))
            }
        }

        // 2. MIDDLE LAYER: Signature Swiss asymmetrical clock
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.graphicsLayer {
                translationX = -tilt.x * 4.dp.toPx()
                translationY = -tilt.y * 2.5.dp.toPx()
            }
        ) {
            Text(
                text = hourStr,
                color = ink,
                fontSize = (70f * scale).sp,
                fontWeight = FontWeight.ExtraLight,
                letterSpacing = (-2).sp
            )
            Spacer(modifier = Modifier.width((12f * scale).dp))

            // Vertical molten-gold liquid divider with live seconds fill
            Canvas(modifier = Modifier.width(5.dp).height((68f * scale).dp)) {
                drawRoundRect(
                    color = if (isLight) Color(0x1F0F172A) else Color(0x28FFFFFF),
                    cornerRadius = CornerRadius(size.width / 2f, size.width / 2f)
                )
                val fillH = (size.height * ((phase + pulse * 0.25f).coerceAtMost(1f))).coerceAtLeast(size.width)
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color(0xFFFDE047), Color(0xFFF59E0B), Color(0xFF38BDF8))
                    ),
                    topLeft = Offset(0f, size.height - fillH),
                    size = Size(size.width, fillH),
                    cornerRadius = CornerRadius(size.width / 2f, size.width / 2f)
                )
            }

            Spacer(modifier = Modifier.width((12f * scale).dp))
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = minStr,
                    color = accent,
                    fontSize = (42f * scale).sp,
                    lineHeight = (44f * scale).sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = (-1).sp
                )
                Text(
                    text = dateText,
                    color = ink,
                    fontSize = (11f * scale).sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
                if (!weatherSummary.isNullOrBlank()) {
                    Text(
                        text = weatherSummary,
                        color = muted,
                        fontSize = (10.5f * scale).sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }

        // 3. LAYER IN FRONT: Parallax Obsidian Peak Ridge + Rising Molten-Gold Embers from the divider!
        Canvas(
            modifier = Modifier
                .matchParentSize()
                .graphicsLayer {
                    translationX = tilt.x * 8.dp.toPx()
                    translationY = tilt.y * 4.dp.toPx()
                }
        ) {
            val ridge = Path().apply {
                moveTo(0f, size.height * 0.96f)
                lineTo(size.width * 0.14f, size.height * 0.72f)
                lineTo(size.width * 0.28f, size.height * 0.84f)
                lineTo(size.width * 0.44f, size.height * 0.64f)
                lineTo(size.width * 0.56f, size.height * 0.96f)
                close()
            }
            val ridgeBrush = if (isLight) {
                Brush.verticalGradient(
                    colors = listOf(Color(0x88E2E8F0), Color(0xCC94A3B8)),
                    startY = size.height * 0.62f,
                    endY = size.height
                )
            } else {
                Brush.verticalGradient(
                    colors = listOf(Color(0xB81E293B), Color(0xE8070B14)),
                    startY = size.height * 0.62f,
                    endY = size.height
                )
            }
            drawPath(path = ridge, brush = ridgeBrush)

            val rimPath = Path().apply {
                moveTo(0f, size.height * 0.96f)
                lineTo(size.width * 0.14f, size.height * 0.72f)
                lineTo(size.width * 0.28f, size.height * 0.84f)
                lineTo(size.width * 0.44f, size.height * 0.64f)
                lineTo(size.width * 0.56f, size.height * 0.96f)
            }
            drawPath(
                path = rimPath,
                color = accent.copy(alpha = (0.42f + pulse * 0.50f).coerceAtMost(0.95f)),
                style = Stroke(width = (1.5f + pulse * 1.2f).dp.toPx(), cap = StrokeCap.Round)
            )

            // Glowing molten-gold embers drifting gently upward out of the live seconds divider
            val emberCol = if (isLight) Color(0xFF0284C7) else Color(0xFFFDE047)
            for (i in 0 until 10) {
                val prog = ((i / 10f) + phase * (1.2f + (i % 3) * 0.35f) + (1f - pulse) * 0.3f) % 1f
                val sway = sin(phase * 8f * PI.toFloat() + i * 1.7f) * (6f + pulse * 8f).dp.toPx()
                val ex = size.width * (0.46f + (i % 3 - 1) * 0.04f) + sway
                val ey = size.height * (0.88f - prog * 0.82f)
                val ea = sin(prog * PI.toFloat()) * (0.62f + pulse * 0.34f).coerceAtMost(0.95f)
                val er = (1.4f + (i % 3) * 0.65f).dp.toPx() * (1f - prog * 0.35f)
                drawCircle(color = emberCol.copy(alpha = ea), radius = er, center = Offset(ex, ey))
            }
        }
    }
}

@Composable
private fun AuroraMaskClock(
    timeText: String,
    dateText: String,
    weatherSummary: String?,
    batteryPercent: Int,
    isLight: Boolean,
    scale: Float,
    phase: Float,
    tilt: Offset,
    pulse: Float,
    modifier: Modifier
) {
    val shift = 0.5f + 0.5f * sin(phase * 2f * PI.toFloat())
    val auroraBrush = Brush.linearGradient(
        colors = if (isLight) {
            listOf(Color(0xFF0284C7), Color(0xFF7C3AED), Color(0xFF059669))
        } else {
            listOf(Color(0xFF2DD4BF), Color(0xFFA78BFA), Color(0xFF38BDF8))
        },
        start = Offset(shift * 180f + tilt.x * 45f, 0f),
        end = Offset(480f - shift * 140f + tilt.x * 45f, 180f)
    )
    val pillShape = RoundedCornerShape(999.dp)
    val ink = if (isLight) Color(0xFF0F172A) else Color(0xFFF8FAFC)

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
    ) {
        Box(contentAlignment = Alignment.Center) {
            // 1. LAYER BEHIND: Twinkling constellations + periodic shooting star streaking BEHIND the digits!
            Canvas(modifier = Modifier.matchParentSize()) {
                val starCol = if (isLight) Color(0xFF0284C7) else Color(0xFFE2E8F0)
                for (i in 0 until 14) {
                    val sx = size.width * (((i * 37 + 9) % 94) / 100f) - tilt.x * 4.dp.toPx()
                    val sy = size.height * (((i * 29 + 7) % 86) / 100f) - tilt.y * 2.dp.toPx()
                    val twinkle = 0.25f + 0.65f * (0.5f + 0.5f * sin(phase * 8f * PI.toFloat() + i * 1.3f))
                    drawCircle(
                        color = starCol.copy(alpha = twinkle),
                        radius = (0.9f + (i % 3) * 0.45f).dp.toPx(),
                        center = Offset(sx, sy)
                    )
                }
                // Shooting star streaking behind the numerals
                val shootP = (phase * 2.2f + (1f - pulse)) % 1f
                if (shootP < 0.42f) {
                    val sp = shootP / 0.42f
                    val sx = size.width * (0.08f + sp * 0.84f)
                    val sy = size.height * (0.12f + sp * 0.68f)
                    val tailX = sx - 28.dp.toPx()
                    val tailY = sy - 11.dp.toPx()
                    drawLine(
                        brush = Brush.linearGradient(
                            colors = listOf(Color.White.copy(alpha = 0.92f), Color(0x002DD4BF)),
                            start = Offset(sx, sy),
                            end = Offset(tailX, tailY)
                        ),
                        start = Offset(sx, sy),
                        end = Offset(tailX, tailY),
                        strokeWidth = 2.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }
            }

            // 2. MIDDLE LAYER: Bold Aurora-masked time
            Text(
                text = timeText,
                style = TextStyle(
                    brush = auroraBrush,
                    fontSize = (68f * scale).sp,
                    lineHeight = (70f * scale).sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = (-2).sp
                )
            )

            // 3. LAYER IN FRONT: Translucent Aurora curtain veil + miniature arctic pine silhouettes!
            Canvas(modifier = Modifier.matchParentSize()) {
                val wavePath = Path().apply {
                    val baseY = size.height * 0.62f + tilt.y * 7.dp.toPx()
                    moveTo(0f, size.height)
                    val steps = 16
                    for (i in 0..steps) {
                        val frac = i / steps.toFloat()
                        val x = size.width * frac
                        val amp = (8f + pulse * 10f).dp.toPx()
                        val y = baseY + sin(frac * 2.2f * PI.toFloat() - phase * 2f * PI.toFloat() + tilt.x * 1.8f) * amp
                        lineTo(x, y)
                    }
                    lineTo(size.width, size.height)
                    close()
                }
                val veilAlpha = (0.24f + pulse * 0.26f).coerceAtMost(0.55f)
                drawPath(
                    path = wavePath,
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color(0xFF2DD4BF).copy(alpha = veilAlpha),
                            Color(0xFF38BDF8).copy(alpha = veilAlpha * 1.1f),
                            Color(0xFFA78BFA).copy(alpha = veilAlpha * 0.85f),
                            Color.Transparent
                        )
                    )
                )

                // Crisp miniature arctic pine trees perched along the bottom edges
                val pineCol = if (isLight) Color(0xCC0F172A) else Color(0xE0081426)
                val treeFracs = listOf(0.10f, 0.17f, 0.23f, 0.77f, 0.84f, 0.90f)
                treeFracs.forEachIndexed { idx, frac ->
                    val tx = size.width * frac + tilt.x * 4.dp.toPx()
                    val th = (if (idx % 2 == 0) 14f else 10f).dp.toPx()
                    val tw = 4.5.dp.toPx()
                    val pine = Path().apply {
                        moveTo(tx, size.height - th)
                        lineTo(tx - tw, size.height)
                        lineTo(tx + tw, size.height)
                        close()
                    }
                    drawPath(path = pine, color = pineCol)
                }
            }
        }
        Spacer(modifier = Modifier.height(5.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(7.dp),
            modifier = Modifier
                .clip(pillShape)
                .background(if (isLight) Color(0xB8FFFFFF) else Color(0xB0081426))
                .border(
                    width = (1f + pulse * 0.7f).dp,
                    color = if (isLight) Color(0x700EA5E9) else Color(0xFF2DD4BF).copy(alpha = (0.54f + pulse * 0.42f).coerceAtMost(0.98f)),
                    shape = pillShape
                )
                .padding(horizontal = 14.dp, vertical = 6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size((7f + 2f * sin(phase * 4f * PI.toFloat()) + pulse * 2.5f).dp)
                    .clip(CircleShape)
                    .background(Color(0xFF2DD4BF))
            )
            val telemetry = buildString {
                append(dateText)
                if (!weatherSummary.isNullOrBlank()) append("  •  $weatherSummary")
                append("  •  $batteryPercent%")
            }
            Text(
                text = telemetry,
                color = ink,
                fontSize = (11f * scale).sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.6.sp
            )
        }
    }
}

@Composable
private fun GlassCapsulesClock(
    hourStr: String,
    minStr: String,
    dateText: String,
    weatherSummary: String?,
    isLight: Boolean,
    scale: Float,
    phase: Float,
    tilt: Offset,
    pulse: Float,
    modifier: Modifier
) {
    val ink = if (isLight) Color(0xFF0F172A) else Color(0xFFF8FAFC)
    val muted = if (isLight) Color(0xFF1E293B).copy(alpha = 0.72f) else Color(0xFFE2E8F0).copy(alpha = 0.78f)
    val digits = listOf(hourStr[0].toString(), hourStr[1].toString(), minStr[0].toString(), minStr[1].toString())
    val tileW = (46f * scale).dp
    val tileH = (62f * scale).dp
    val tileShape = RoundedCornerShape((16f * scale).dp)
    val colonAlpha = 0.45f + 0.55f * (0.5f + 0.5f * sin(phase * 6f * PI.toFloat()))
    val glareIdx = (phase * 6f) - 1f

    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = modifier) {
        Box(contentAlignment = Alignment.Center) {
            // 1. LAYER BEHIND: Iridescent cyan/violet prism bubbles rising slowly BEHIND the 4 glass tiles!
            Canvas(modifier = Modifier.matchParentSize()) {
                for (i in 0 until 9) {
                    val prog = ((i / 9f) + phase * (0.9f + (i % 3) * 0.3f) + (1f - pulse) * 0.25f) % 1f
                    val bx = size.width * (0.08f + ((i * 23) % 84) / 100f) + sin(phase * 4f * PI.toFloat() + i) * 5.dp.toPx() - tilt.x * 5.dp.toPx()
                    val by = size.height * (1.15f - prog * 1.3f)
                    val br = (4f + (i % 4) * 2.6f).dp.toPx()
                    val ba = sin(prog * PI.toFloat()) * 0.56f
                    val rimCol = if (i % 2 == 0) Color(0xFF67E8F9) else Color(0xFFC084FC)
                    drawCircle(color = Color.White.copy(alpha = ba * 0.16f), radius = br, center = Offset(bx, by))
                    drawCircle(color = rimCol.copy(alpha = ba), radius = br, center = Offset(bx, by), style = Stroke(width = 1.dp.toPx()))
                    drawCircle(color = Color.White.copy(alpha = ba * 0.78f), radius = br * 0.22f, center = Offset(bx - br * 0.3f, by - br * 0.3f))
                }
            }

            // 2. MIDDLE LAYER: 4 Sculpted 3D Frosted Prism Digit Tiles
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy((6f * scale).dp)
            ) {
                digits.forEachIndexed { idx, ch ->
                    if (idx == 2) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy((8f * scale).dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(horizontal = 2.dp)
                        ) {
                            val dotCol = (if (isLight) Color(0xFF0284C7) else Color(0xFF5EEAD4)).copy(alpha = colonAlpha)
                            Box(Modifier.size((6f * scale).dp).clip(CircleShape).background(dotCol))
                            Box(Modifier.size((6f * scale).dp).clip(CircleShape).background(dotCol))
                        }
                    }
                    val glareBoost = (1f - abs(idx - glareIdx).coerceIn(0f, 1f)) * 0.28f
                    val tileWave = sin((pulse * 2.5f - idx * 0.28f).coerceIn(0f, 1f) * PI.toFloat())
                    val tileLiftPx = -tileWave * 7f * pulse
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .graphicsLayer {
                                translationY = tileLiftPx.dp.toPx()
                                rotationY = tilt.x * 11f
                                rotationX = -tilt.y * 8f
                                cameraDistance = 14f * density
                            }
                            .width(tileW)
                            .height(tileH)
                            .clip(tileShape)
                            .background(
                                Brush.linearGradient(
                                    colors = if (isLight) {
                                        listOf(
                                            Color.White.copy(alpha = (0.78f + glareBoost).coerceAtMost(0.96f)),
                                            Color(0xFFDBEAFE).copy(alpha = 0.52f)
                                        )
                                    } else {
                                        listOf(
                                            Color.White.copy(alpha = 0.22f + glareBoost),
                                            Color(0xFF0F172A).copy(alpha = 0.46f),
                                            Color(0xFF38BDF8).copy(alpha = 0.20f)
                                        )
                                    }
                                )
                            )
                            .border(
                                width = (1.3f + tileWave * 0.6f).dp,
                                brush = Brush.linearGradient(
                                    colors = listOf(
                                        if (isLight) Color.White else Color(0xCCBAE6FD),
                                        Color(0x99C084FC),
                                        Color(0xCC2DD4BF)
                                    )
                                ),
                                shape = tileShape
                            )
                    ) {
                        Text(
                            text = ch,
                            color = ink,
                            fontSize = (36f * scale).sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // 3. LAYER IN FRONT: Floating 3D Liquid-Glass Refractive Droplet gliding across the 4 tiles!
            Canvas(modifier = Modifier.matchParentSize()) {
                if (size.width <= 1f || size.height <= 1f) return@Canvas
                val orbX = size.width * (0.5f + 0.38f * sin(phase * 2f * PI.toFloat())) + tilt.x * 18.dp.toPx()
                val orbY = size.height * (0.48f + 0.18f * cos(phase * 2f * PI.toFloat())) + tilt.y * 8.dp.toPx()
                val orbR = ((15f + pulse * 5f).dp.toPx()).coerceAtMost(minOf(size.width, size.height) * 0.45f)
                val center = Offset(
                    orbX.coerceIn(orbR, (size.width - orbR).coerceAtLeast(orbR)),
                    orbY.coerceIn(orbR, (size.height - orbR).coerceAtLeast(orbR))
                )

                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.24f),
                            Color(0xFF38BDF8).copy(alpha = 0.18f),
                            Color(0xFFC084FC).copy(alpha = 0.14f),
                            Color.Transparent
                        ),
                        center = center,
                        radius = orbR * 1.15f
                    ),
                    radius = orbR * 1.15f,
                    center = center
                )
                drawCircle(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.85f),
                            Color(0xFF67E8F9).copy(alpha = 0.55f),
                            Color(0xFFC084FC).copy(alpha = 0.72f)
                        ),
                        start = Offset(center.x - orbR, center.y - orbR),
                        end = Offset(center.x + orbR, center.y + orbR)
                    ),
                    radius = orbR,
                    center = center,
                    style = Stroke(width = 1.4.dp.toPx())
                )
                drawCircle(
                    color = Color.White.copy(alpha = 0.72f),
                    radius = orbR * 0.22f,
                    center = Offset(center.x - orbR * 0.34f, center.y - orbR * 0.34f)
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = if (!weatherSummary.isNullOrBlank()) "$dateText  •  $weatherSummary" else dateText,
            color = muted,
            fontSize = (11f * scale).sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 0.8.sp
        )
    }
}

@Composable
private fun SolarChronoClock(
    timeText: String,
    dateText: String,
    weatherSummary: String?,
    isLight: Boolean,
    scale: Float,
    phase: Float,
    tilt: Offset,
    pulse: Float,
    modifier: Modifier
) {
    val dialW = (196f * scale).dp
    val dialH = (142f * scale).dp
    val moonRad = phase * 2f * PI.toFloat()
    val moonInFront = sin(moonRad) >= 0f
    val ringTiltDeg = -15f + tilt.y * 8f

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier.width(dialW).height(dialH)
    ) {
        // 1. LAYER BEHIND + MIDDLE DIAL: Solar corona, BACK half of 3D tilted planetary ring, eclipse core & 60 ticks
        Canvas(modifier = Modifier.width(dialW).height(dialH)) {
            val c = Offset(size.width / 2f, size.height / 2f)
            val r = size.height * 0.43f
            val rx = size.width * 0.45f
            val ry = size.height * 0.16f
            val auraCenter = Offset(c.x - tilt.x * 5.dp.toPx(), c.y - tilt.y * 5.dp.toPx())
            val moonCenter = Offset(c.x + tilt.x * 4.dp.toPx(), c.y + tilt.y * 4.dp.toPx())

            // Solar corona aura
            val coronaR = r * (1.28f + pulse * 0.22f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFFFB923C).copy(alpha = (0.62f + pulse * 0.32f).coerceAtMost(0.95f)),
                        Color(0xFFEA580C).copy(alpha = (0.28f + pulse * 0.25f).coerceAtMost(0.65f)),
                        Color.Transparent
                    ),
                    center = auraCenter,
                    radius = coronaR
                ),
                radius = coronaR,
                center = auraCenter
            )

            // BACK half of tilted 3D Saturn-style golden dust ring (passes BEHIND top of eclipse dial!)
            rotate(degrees = ringTiltDeg, pivot = c) {
                drawArc(
                    color = Color(0x66FB923C),
                    startAngle = 180f,
                    sweepAngle = 180f,
                    useCenter = false,
                    topLeft = Offset(c.x - rx, c.y - ry),
                    size = Size(rx * 2f, ry * 2f),
                    style = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round)
                )
                if (!moonInFront) {
                    val px = c.x + cos(moonRad) * rx
                    val py = c.y + sin(moonRad) * ry
                    drawCircle(color = Color(0xFFFB923C), radius = 3.8.dp.toPx(), center = Offset(px, py))
                }
            }

            if (pulse > 0.02f) {
                val ringR = r * (0.95f + (1f - pulse) * 0.42f)
                drawCircle(
                    color = Color(0xFFFDE047).copy(alpha = pulse * 0.65f),
                    radius = ringR,
                    center = auraCenter,
                    style = Stroke(width = 2.dp.toPx())
                )
            }

            // Dark eclipse core
            drawCircle(
                color = if (isLight) Color(0xDF0F172A) else Color(0xF005070E),
                radius = r * 0.86f,
                center = moonCenter
            )

            // 60 precision ticks
            for (i in 0 until 60) {
                val a = (i / 60f) * 2f * PI.toFloat() - (PI / 2f).toFloat()
                val major = i % 5 == 0
                val r0 = r * if (major) 0.89f else 0.94f
                val r1 = r * 1.03f
                drawLine(
                    color = if (major) Color(0xD9FDE047) else Color(0x59FB923C),
                    start = Offset(c.x + cos(a) * r0, c.y + sin(a) * r0),
                    end = Offset(c.x + cos(a) * r1, c.y + sin(a) * r1),
                    strokeWidth = if (major) 2.2.dp.toPx() else 1.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }

            // Sweeping solar-flare comet arc
            val sweepDeg = ((phase + pulse * 0.18f) * 360f) - 90f
            drawArc(
                color = Color(0xFFFDE047),
                startAngle = sweepDeg - 44f,
                sweepAngle = 44f,
                useCenter = false,
                topLeft = Offset(c.x - r * 0.96f, c.y - r * 0.96f),
                size = Size(r * 1.92f, r * 1.92f),
                style = Stroke(width = (3f + pulse * 1.2f).dp.toPx(), cap = StrokeCap.Round)
            )
            val rad = Math.toRadians(sweepDeg.toDouble())
            drawCircle(
                color = Color.White,
                radius = (3.8f + pulse * 1.4f).dp.toPx(),
                center = Offset(c.x + (cos(rad) * r * 0.96f).toFloat(), c.y + (sin(rad) * r * 0.96f).toFloat())
            )
        }

        // 2. MIDDLE TEXT: Crisp time & date inside eclipse core
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.graphicsLayer {
                translationX = tilt.x * 3.dp.toPx()
                translationY = tilt.y * 3.dp.toPx()
            }
        ) {
            Text(
                text = timeText,
                color = Color.White,
                fontSize = (31f * scale).sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-1).sp
            )
            Text(
                text = if (!weatherSummary.isNullOrBlank()) "$dateText • $weatherSummary" else dateText,
                color = Color(0xFFFDBA74),
                fontSize = (9.5f * scale).sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 0.5.sp
            )
        }

        // 3. LAYER IN FRONT: FRONT half of the 3D tilted golden dust ring + orbiting mini moon sweeping IN FRONT!
        Canvas(modifier = Modifier.width(dialW).height(dialH)) {
            val c = Offset(size.width / 2f, size.height / 2f)
            val rx = size.width * 0.45f
            val ry = size.height * 0.16f
            rotate(degrees = ringTiltDeg, pivot = c) {
                drawArc(
                    color = Color(0xCCFDE047),
                    startAngle = 0f,
                    sweepAngle = 180f,
                    useCenter = false,
                    topLeft = Offset(c.x - rx, c.y - ry),
                    size = Size(rx * 2f, ry * 2f),
                    style = Stroke(width = (2.4f + pulse * 0.8f).dp.toPx(), cap = StrokeCap.Round)
                )
                if (moonInFront) {
                    val px = c.x + cos(moonRad) * rx
                    val py = c.y + sin(moonRad) * ry
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(0xFFFEF9C3), Color(0x99F59E0B), Color.Transparent),
                            center = Offset(px, py),
                            radius = 10.dp.toPx()
                        ),
                        radius = 10.dp.toPx(),
                        center = Offset(px, py)
                    )
                    drawCircle(color = Color(0xFFFEF08A), radius = 5.dp.toPx(), center = Offset(px, py))
                }
            }
        }
    }
}

private fun DrawScope.drawSakuraPetals(
    phase: Float,
    tilt: Offset,
    pulse: Float,
    frontLayer: Boolean
) {
    for (i in 0 until 12) {
        val isFront = (i % 3 == 0)
        if (isFront != frontLayer) continue
        val prog = ((i / 12f) + phase * (0.75f + (i % 4) * 0.18f) + (1f - pulse) * 0.35f) % 1f
        val sway = sin(phase * 6f * PI.toFloat() + i * 1.4f) * 14.dp.toPx()
        val x = ((size.width * ((i * 29) % 100) / 100f + sway + phase * 32.dp.toPx()) % (size.width + 24.dp.toPx())) - 12.dp.toPx() +
            (if (frontLayer) tilt.x * 7.dp.toPx() else -tilt.x * 4.dp.toPx())
        val y = size.height * (-0.15f + prog * 1.3f)
        val alpha = sin(prog * PI.toFloat()) * (if (frontLayer) 0.90f else 0.52f)
        val pw = (4.2f + (i % 3) * 1.4f).dp.toPx()
        val ph = pw * 0.54f
        val col = if (i % 2 == 0) Color(0xFFFDE047) else Color(0xFFFBCFE8)
        rotate(degrees = (phase * 360f + i * 52f) % 360f, pivot = Offset(x, y)) {
            drawOval(
                color = col.copy(alpha = alpha),
                topLeft = Offset(x - pw / 2f, y - ph / 2f),
                size = Size(pw, ph)
            )
        }
    }
}

@Composable
private fun KintsugiSealClock(
    hourStr: String,
    minStr: String,
    dateText: String,
    weatherSummary: String?,
    isLight: Boolean,
    scale: Float,
    phase: Float,
    tilt: Offset,
    pulse: Float,
    modifier: Modifier
) {
    val cardShape = RoundedCornerShape(22.dp)
    val goldBrush = Brush.linearGradient(
        colors = if (isLight) {
            listOf(Color(0xFF8A6318), Color(0xFFCFA03E), Color(0xFF6E4E10))
        } else {
            listOf(Color(0xFFFEF08A), Color(0xFFE6C17A), Color(0xFFB4882E))
        },
        start = Offset(tilt.x * 60f, 0f),
        end = Offset(180f + tilt.x * 60f, 160f)
    )
    val goldLine = if (isLight) Color(0xFFC29638) else Color(0xFFE6C17A)
    val tokens = dateText.trim().split(" ").filter { it.isNotBlank() }
    val monthTok = tokens.getOrNull(1) ?: tokens.firstOrNull() ?: "DEC"
    val dayTok = tokens.lastOrNull() ?: "29"

    Box(contentAlignment = Alignment.Center, modifier = modifier) {
        // 1. LAYER BEHIND: Gold-leaf & blush sakura petals drifting BEHIND the porcelain plaque!
        Canvas(modifier = Modifier.matchParentSize()) {
            drawSakuraPetals(phase, tilt, pulse, frontLayer = false)
        }

        // 2. MIDDLE LAYER: Porcelain Kintsugi Seal Plaque + Branching 24k Gold Veins + Flowing Gold Bead
        Box(
            modifier = Modifier
                .graphicsLayer {
                    rotationY = tilt.x * 7f
                    rotationX = -tilt.y * 5f
                    cameraDistance = 16f * density
                }
                .clip(cardShape)
                .background(if (isLight) Color(0xCCFFFCF5) else Color(0xD4121218))
                .border((1.4f + pulse * 0.8f).dp, goldLine.copy(alpha = (0.78f + pulse * 0.22f).coerceAtMost(1f)), cardShape)
                .padding(horizontal = (18f * scale).dp, vertical = (12f * scale).dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy((18f * scale).dp)
            ) {
                Column {
                    Text(
                        text = hourStr,
                        style = TextStyle(
                            brush = goldBrush,
                            fontFamily = FontFamily.Serif,
                            fontSize = (42f * scale).sp,
                            lineHeight = (44f * scale).sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                    Text(
                        text = minStr,
                        color = if (isLight) Color(0xFF1E1A14) else Color(0xFFF5EFE3),
                        fontFamily = FontFamily.Serif,
                        fontSize = (42f * scale).sp,
                        lineHeight = (44f * scale).sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(start = (14f * scale).dp)
                    )
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(3.dp),
                    modifier = Modifier
                        .border(1.dp, goldLine.copy(alpha = 0.65f), RoundedCornerShape(6.dp))
                        .padding(horizontal = 10.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = monthTok,
                        color = goldLine,
                        fontFamily = FontFamily.Serif,
                        fontSize = (10f * scale).sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.2.sp
                    )
                    Text(
                        text = dayTok,
                        color = if (isLight) Color(0xFF1E1A14) else Color(0xFFFFFBEB),
                        fontFamily = FontFamily.Serif,
                        fontSize = (20f * scale).sp,
                        fontWeight = FontWeight.Bold
                    )
                    if (!weatherSummary.isNullOrBlank()) {
                        Text(
                            text = weatherSummary.substringBefore(" "),
                            color = goldLine,
                            fontSize = (10f * scale).sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            // Branching 24k gold cracks + flowing molten-gold bead
            Canvas(modifier = Modifier.matchParentSize()) {
                val p0 = Offset(0f, size.height * 0.56f)
                val p1 = Offset(size.width * 0.34f, size.height * 0.44f)
                val p2 = Offset(size.width * 0.58f, size.height * 0.62f)
                val p3 = Offset(size.width, size.height * 0.46f)

                val mainVein = Path().apply {
                    moveTo(p0.x, p0.y); lineTo(p1.x, p1.y); lineTo(p2.x, p2.y); lineTo(p3.x, p3.y)
                }
                val branchVein = Path().apply {
                    moveTo(p1.x, p1.y); lineTo(size.width * 0.46f, size.height * 0.16f)
                    moveTo(p2.x, p2.y); lineTo(size.width * 0.48f, size.height * 0.94f)
                }
                val glowAlpha = (0.22f + pulse * 0.55f).coerceAtMost(0.85f)
                drawPath(path = mainVein, color = Color(0xFFFBBF24).copy(alpha = glowAlpha), style = Stroke(width = (4.2f + pulse * 3.5f).dp.toPx(), cap = StrokeCap.Round))
                drawPath(path = branchVein, color = Color(0xFFFBBF24).copy(alpha = glowAlpha * 0.75f), style = Stroke(width = (2.8f + pulse * 2.2f).dp.toPx(), cap = StrokeCap.Round))
                val veinCol = if (pulse > 0.2f) Color(0xFFFEF08A) else goldLine
                drawPath(path = mainVein, color = veinCol.copy(alpha = if (isLight) 0.72f else 0.88f), style = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round))
                drawPath(path = branchVein, color = veinCol.copy(alpha = if (isLight) 0.54f else 0.68f), style = Stroke(width = 1.1.dp.toPx(), cap = StrokeCap.Round))

                val flow = (phase * 1.4f + (1f - pulse) * 0.6f) % 1f
                val beadPos = when {
                    flow < 0.34f -> Offset(p0.x + (p1.x - p0.x) * (flow / 0.34f), p0.y + (p1.y - p0.y) * (flow / 0.34f))
                    flow < 0.64f -> Offset(p1.x + (p2.x - p1.x) * ((flow - 0.34f) / 0.30f), p1.y + (p2.y - p1.y) * ((flow - 0.34f) / 0.30f))
                    else -> Offset(p2.x + (p3.x - p2.x) * ((flow - 0.64f) / 0.36f), p2.y + (p3.y - p2.y) * ((flow - 0.64f) / 0.36f))
                }
                val beadR = (9f + pulse * 5f).dp.toPx()
                drawCircle(
                    brush = Brush.radialGradient(listOf(Color(0xFFFEF9C3), Color(0xAAEAB308), Color.Transparent), center = beadPos, radius = beadR),
                    radius = beadR,
                    center = beadPos
                )
            }
        }

        // 3. LAYER IN FRONT: Foreground sakura & gold-leaf petals fluttering across the plaque!
        Canvas(modifier = Modifier.matchParentSize()) {
            drawSakuraPetals(phase, tilt, pulse, frontLayer = true)
        }
    }
}

private val BRICK_DIGITS_3X5: Map<Char, List<String>> = mapOf(
    '0' to listOf("111", "101", "101", "101", "111"),
    '1' to listOf("010", "110", "010", "010", "111"),
    '2' to listOf("111", "001", "111", "100", "111"),
    '3' to listOf("111", "001", "111", "001", "111"),
    '4' to listOf("101", "101", "111", "001", "001"),
    '5' to listOf("111", "100", "111", "001", "111"),
    '6' to listOf("111", "100", "111", "101", "111"),
    '7' to listOf("111", "001", "001", "010", "010"),
    '8' to listOf("111", "101", "111", "101", "111"),
    '9' to listOf("111", "101", "111", "001", "111")
)

@Composable
private fun Brickcraft3DClock(
    hourStr: String,
    minStr: String,
    dateText: String,
    weatherSummary: String?,
    isLight: Boolean,
    scale: Float,
    phase: Float,
    tilt: Offset,
    pulse: Float,
    modifier: Modifier
) {
    val seq = listOf(hourStr[0], hourStr[1], minStr[0], minStr[1])
    val brickPalettes = listOf(
        Color(0xFFEF4444) to Color(0xFF991B1B),
        Color(0xFFFACC15) to Color(0xFFA16207),
        Color(0xFF22C55E) to Color(0xFF15803D),
        Color(0xFF38BDF8) to Color(0xFF0369A1)
    )
    val colonLit = sin(phase * 6f * PI.toFloat()) > -0.15f
    val canvasW = (248f * scale).dp
    val canvasH = (92f * scale).dp
    val pillShape = RoundedCornerShape(12.dp)

    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = modifier) {
        Canvas(modifier = Modifier.width(canvasW).height(canvasH)) {
            val cell = size.height / 6.8f
            val gap = cell * 0.14f
            val digitW = 3f * cell + 2f * gap
            val totalW = 4f * digitW + 2f * (cell * 0.7f) + cell * 1.9f
            var curX = (size.width - totalW) / 2f
            val startY = cell * 1.05f
            val shadowShiftX = cell * (0.10f + tilt.x * 0.14f)
            val shadowShiftY = cell * (0.26f + tilt.y * 0.10f)

            fun drawStudBrick(bx: Float, by: Float, s: Float, top: Color, side: Color, alpha: Float = 1f) {
                val cr = CornerRadius(s * 0.24f, s * 0.24f)
                drawRoundRect(color = Color(0x52000000).copy(alpha = 0.32f * alpha), topLeft = Offset(bx + shadowShiftX, by + shadowShiftY), size = Size(s, s), cornerRadius = cr)
                drawRoundRect(color = side.copy(alpha = alpha), topLeft = Offset(bx, by + s * 0.15f), size = Size(s, s), cornerRadius = cr)
                drawRoundRect(color = top.copy(alpha = alpha), topLeft = Offset(bx, by), size = Size(s, s), cornerRadius = cr)
                val sr = s * 0.30f
                val sc = Offset(bx + s / 2f, by + s / 2f)
                drawCircle(color = side.copy(alpha = alpha), radius = sr, center = Offset(sc.x, sc.y + s * 0.06f))
                drawCircle(color = top.copy(alpha = alpha), radius = sr, center = sc)
                drawCircle(color = Color.White.copy(alpha = 0.62f * alpha), radius = sr * 0.34f, center = Offset(sc.x - sr * 0.28f, sc.y - sr * 0.28f))
            }

            fun drawBrickCloud(cx: Float, cy: Float, s: Float, alpha: Float) {
                val cTop = if (isLight) Color(0xFFFFFFFF) else Color(0xFFE2E8F0)
                val cSide = if (isLight) Color(0xFF94A3B8) else Color(0xFF64748B)
                drawStudBrick(cx, cy + s * 0.88f, s, cTop, cSide, alpha)
                drawStudBrick(cx + s * 0.94f, cy + s * 0.88f, s, cTop, cSide, alpha)
                drawStudBrick(cx + s * 1.88f, cy + s * 0.88f, s, cTop, cSide, alpha)
                drawStudBrick(cx + s * 0.48f, cy, s, cTop, cSide, alpha)
                drawStudBrick(cx + s * 1.40f, cy, s, cTop, cSide, alpha)
            }

            // 1. LAYER BEHIND: Two fluffy 3D toy-brick clouds drifting peacefully BEHIND the studded digits!
            val span = size.width + cell * 8f
            val c1x = ((phase * span) % span) - cell * 4f - tilt.x * 6.dp.toPx()
            val c2x = (((phase * 0.65f + 0.52f) % 1f) * span) - cell * 4f - tilt.x * 4.dp.toPx()
            drawBrickCloud(c1x, cell * 0.55f, cell * 0.96f, 0.72f)
            drawBrickCloud(c2x, cell * 3.10f, cell * 0.84f, 0.56f)

            // 2. MIDDLE LAYER: Actual 3D studded red/yellow/green/blue matrix digits + domino hop!
            seq.forEachIndexed { di, ch ->
                val grid = BRICK_DIGITS_3X5[ch] ?: BRICK_DIGITS_3X5['0']!!
                val (top, side) = brickPalettes[di]
                val waveArg = ((pulse * 2.4f) - di * 0.22f).coerceIn(0f, 1f)
                val hopY = -sin(waveArg * PI.toFloat()) * cell * 0.72f * pulse
                for (r in 0 until 5) {
                    for (c in 0 until 3) {
                        if (grid[r][c] == '1') {
                            drawStudBrick(curX + c * (cell + gap), startY + hopY + r * (cell + gap), cell, top, side)
                        }
                    }
                }
                curX += digitW + cell * 0.65f
                if (di == 1) {
                    val cTop = if (colonLit) Color.White else Color(0xFF94A3B8)
                    val cSide = Color(0xFF475569)
                    drawStudBrick(curX - cell * 0.1f, startY + 1f * (cell + gap), cell, cTop, cSide)
                    drawStudBrick(curX - cell * 0.1f, startY + 3f * (cell + gap), cell, cTop, cSide)
                    curX += cell * 1.25f
                }
            }

            // 3. LAYER IN FRONT: Cute miniature colorful toy hot-air balloon drifting lazily IN FRONT!
            val bSpan = size.width + 44.dp.toPx()
            val bx = (size.width + 22.dp.toPx()) - ((phase * 1.15f % 1f) * bSpan) + tilt.x * 10.dp.toPx()
            val by = cell * 1.1f + sin(phase * 6f * PI.toFloat()) * 4.dp.toPx() - pulse * 7.dp.toPx() + tilt.y * 3.dp.toPx()
            val br = cell * 0.86f
            // Striped balloon envelope
            drawCircle(color = Color(0xFFF43F5E), radius = br, center = Offset(bx, by))
            drawOval(
                color = Color(0xFFFACC15),
                topLeft = Offset(bx - br * 0.45f, by - br),
                size = Size(br * 0.90f, br * 2f)
            )
            drawCircle(color = Color.White.copy(alpha = 0.55f), radius = br, center = Offset(bx, by), style = Stroke(width = 0.9.dp.toPx()))
            // Strings + tiny basket
            val basketTop = by + br + cell * 0.35f
            drawLine(Color.White.copy(alpha = 0.72f), Offset(bx - br * 0.32f, by + br), Offset(bx - br * 0.22f, basketTop), strokeWidth = 0.9.dp.toPx())
            drawLine(Color.White.copy(alpha = 0.72f), Offset(bx + br * 0.32f, by + br), Offset(bx + br * 0.22f, basketTop), strokeWidth = 0.9.dp.toPx())
            drawRoundRect(
                color = Color(0xFF92400E),
                topLeft = Offset(bx - br * 0.36f, basketTop),
                size = Size(br * 0.72f, cell * 0.45f),
                cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
            )
        }

        Spacer(modifier = Modifier.height(6.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .clip(pillShape)
                .background(if (isLight) Color(0xCCFFFFFF) else Color(0xC40F172A))
                .border(1.4.dp, Color(0xFFFBBF24), pillShape)
                .padding(horizontal = 12.dp, vertical = 4.dp)
        ) {
            Text(
                text = if (!weatherSummary.isNullOrBlank()) "$dateText  •  $weatherSummary" else dateText,
                color = if (isLight) Color(0xFF0F172A) else Color(0xFFFDE047),
                fontSize = (11f * scale).sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 0.7.sp
            )
        }
    }
}
