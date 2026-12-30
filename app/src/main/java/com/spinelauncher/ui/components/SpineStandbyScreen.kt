package com.spinelauncher.ui.components

import android.graphics.Bitmap
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Alarm
import androidx.compose.material.icons.outlined.Bedtime
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Pause
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.SkipNext
import androidx.compose.material.icons.outlined.SkipPrevious
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.spinelauncher.data.NowPlayingInfo
import com.spinelauncher.ui.theme.SpineText as Text
import kotlinx.coroutines.delay
import java.util.Calendar
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

enum class StandbyWorld(val label: String) {
    ASTROLABE("Orbital Astrolabe"),
    VINYL_DECK("Vinyl Deck"),
    FLIP_TERRARIUM("Flip + Terrarium"),
    PULSE_HORIZON("Pulse Horizon")
}

/**
 * Computes an accurate astronomical moon phase name for today's date (zero network needed).
 */
internal fun computeMoonPhaseName(nowMillis: Long = System.currentTimeMillis()): String {
    // Reference known New Moon: Jan 11, 2024 11:57 UTC (1704974220000L)
    val synodicMs = 29.53058867 * 86_400_000.0
    val age = (((nowMillis - 1704974220000.0) % synodicMs) + synodicMs) % synodicMs
    val frac = age / synodicMs
    return when {
        frac < 0.0625 || frac >= 0.9375 -> "New Moon"
        frac < 0.1875 -> "Waxing Crescent"
        frac < 0.3125 -> "First Quarter"
        frac < 0.4375 -> "Waxing Gibbous"
        frac < 0.5625 -> "Full Moon"
        frac < 0.6875 -> "Waning Gibbous"
        frac < 0.8125 -> "Last Quarter"
        else -> "Waning Crescent"
    }
}

/**
 * Flagship Spine Standby / Nightstand Lock Screen featuring:
 * - 4 swipeable living worlds: Orbital Astrolabe, Vinyl Turntable Deck, 3D Split-Flap + Weather Terrarium,
 *   and Holographic Pulse Horizon.
 * - Automatic Portrait & Landscape adaptation.
 * - Zero-glare Sleep Shield: pure #000000 OLED black + Circadian Red/Amber night vision when dark.
 * - 5-second Tap-to-Peek + 60-second OLED burn-in pixel drift protection.
 */
@Composable
fun SpineStandbyScreen(
    timeText: String,
    dateText: String,
    batteryPercent: Int,
    isFull: Boolean,
    nextAlarmText: String?,
    weatherSummary: String?,
    nowPlaying: NowPlayingInfo?,
    isSleepShield: Boolean,
    initialWorldIndex: Int = 0,
    isPreview: Boolean = false,
    reduceMotion: Boolean = false,
    onWorldChanged: (Int) -> Unit = {},
    onPeekActiveChange: (Boolean) -> Unit = {},
    onMediaPrev: () -> Unit = {},
    onMediaPlayPause: () -> Unit = {},
    onMediaNext: () -> Unit = {},
    onDismiss: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val worlds = StandbyWorld.entries
    var worldIdx by remember(initialWorldIndex) { mutableIntStateOf(initialWorldIndex.coerceIn(0, worlds.lastIndex)) }
    var previewSleepOverride by remember { mutableStateOf<Boolean?>(null) }
    val effectiveSleep = previewSleepOverride ?: isSleepShield

    // 5-second Tap-to-Peek boost in Sleep Shield mode
    var peekToken by remember { mutableIntStateOf(0) }
    var isPeeking by remember { mutableStateOf(false) }
    LaunchedEffect(peekToken) {
        if (peekToken > 0) {
            isPeeking = true
            onPeekActiveChange(true)
            delay(5_000L)
            isPeeking = false
            onPeekActiveChange(false)
        }
    }

    val sleepActive = effectiveSleep && !isPeeking
    val peekAlpha by animateFloatAsState(
        targetValue = if (sleepActive) 0.56f else 1f,
        animationSpec = tween(420, easing = FastOutSlowInEasing),
        label = "sleepDim"
    )

    val infinite = rememberInfiniteTransition(label = "standbyAnim")
    val phase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 12_000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "standbyPhase"
    )
    val driftAngle by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 60_000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "oledBurnInDrift"
    )

    val activePhase = if (reduceMotion) 0f else phase
    val driftPx = with(LocalDensity.current) { if (!reduceMotion && !isPreview) 10.dp.toPx() else 0f }
    val driftX = cos(driftAngle) * driftPx
    val driftY = sin(driftAngle) * driftPx

    var dragAccum by remember { mutableFloatStateOf(0f) }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
            .pointerInput(effectiveSleep) {
                detectTapGestures(
                    onTap = {
                        if (effectiveSleep) peekToken++
                    },
                    onDoubleTap = { onDismiss() }
                )
            }
            .pointerInput(worldIdx) {
                detectHorizontalDragGestures(
                    onDragStart = { dragAccum = 0f },
                    onHorizontalDrag = { _, dragAmount -> dragAccum += dragAmount },
                    onDragEnd = {
                        val threshold = 72f
                        if (dragAccum < -threshold) {
                            worldIdx = (worldIdx + 1) % worlds.size
                            onWorldChanged(worldIdx)
                        } else if (dragAccum > threshold) {
                            worldIdx = (worldIdx - 1 + worlds.size) % worlds.size
                            onWorldChanged(worldIdx)
                        }
                        dragAccum = 0f
                    }
                )
            }
    ) {
        val isLandscape = maxWidth > maxHeight

        // Main OLED-drifting content stage
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    translationX = driftX
                    translationY = driftY
                    alpha = peekAlpha
                }
                .padding(horizontal = if (isLandscape) 28.dp else 20.dp, vertical = 20.dp)
        ) {
            AnimatedContent(
                targetState = worlds[worldIdx],
                transitionSpec = { fadeIn(tween(260)) togetherWith fadeOut(tween(180)) },
                label = "standbyWorldSwitch"
            ) { world ->
                when (world) {
                    StandbyWorld.ASTROLABE -> AstrolabeStandbyWorld(
                        timeText = timeText,
                        dateText = dateText,
                        batteryPercent = batteryPercent,
                        isFull = isFull,
                        nextAlarmText = nextAlarmText,
                        weatherSummary = weatherSummary,
                        isLandscape = isLandscape,
                        sleepRed = sleepActive,
                        phase = activePhase
                    )
                    StandbyWorld.VINYL_DECK -> VinylDeckStandbyWorld(
                        timeText = timeText,
                        batteryPercent = batteryPercent,
                        isFull = isFull,
                        nextAlarmText = nextAlarmText,
                        nowPlaying = nowPlaying,
                        isLandscape = isLandscape,
                        sleepRed = sleepActive,
                        phase = activePhase,
                        onPrev = onMediaPrev,
                        onPlayPause = onMediaPlayPause,
                        onNext = onMediaNext
                    )
                    StandbyWorld.FLIP_TERRARIUM -> FlipTerrariumStandbyWorld(
                        timeText = timeText,
                        dateText = dateText,
                        batteryPercent = batteryPercent,
                        isFull = isFull,
                        nextAlarmText = nextAlarmText,
                        weatherSummary = weatherSummary,
                        isLandscape = isLandscape,
                        sleepRed = sleepActive,
                        phase = activePhase
                    )
                    StandbyWorld.PULSE_HORIZON -> PulseHorizonStandbyWorld(
                        timeText = timeText,
                        dateText = dateText,
                        batteryPercent = batteryPercent,
                        isFull = isFull,
                        nextAlarmText = nextAlarmText,
                        weatherSummary = weatherSummary,
                        isLandscape = isLandscape,
                        sleepRed = sleepActive,
                        phase = activePhase
                    )
                }
            }
        }

        // Subtle bottom world-switcher dots (hidden in deep Sleep Shield so OLED stays pure black)
        if (!sleepActive) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 18.dp)
            ) {
                worlds.forEachIndexed { idx, w ->
                    val active = idx == worldIdx
                    Box(
                        modifier = Modifier
                            .height(6.dp)
                            .width(if (active) 22.dp else 6.dp)
                            .clip(CircleShape)
                            .background(if (active) Color.White.copy(alpha = 0.85f) else Color.White.copy(alpha = 0.28f))
                            .clickable {
                                worldIdx = idx
                                onWorldChanged(idx)
                            }
                    )
                }
            }
        }

        // Preview-only top bar so user can test Sleep Shield & all 4 worlds right from Settings!
        if (isPreview) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .statusBarsPadding()
                    .padding(top = 12.dp, end = 16.dp)
            ) {
                val pillShape = RoundedCornerShape(999.dp)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier
                        .clip(pillShape)
                        .background(if (effectiveSleep) Color(0x55DC3A30) else Color(0x33FFFFFF))
                        .border(1.dp, if (effectiveSleep) Color(0xFFEF4444) else Color.White.copy(alpha = 0.45f), pillShape)
                        .clickable { previewSleepOverride = !effectiveSleep }
                        .padding(horizontal = 12.dp, vertical = 7.dp)
                ) {
                    Icon(
                        imageVector = if (effectiveSleep) Icons.Outlined.Bedtime else Icons.Outlined.WbSunny,
                        contentDescription = null,
                        tint = if (effectiveSleep) Color(0xFFFCA5A5) else Color.White,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = if (effectiveSleep) "3 AM Sleep Shield" else "Desk Mode",
                        color = if (effectiveSleep) Color(0xFFFCA5A5) else Color.White,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(Color(0x38FFFFFF))
                        .border(1.dp, Color.White.copy(alpha = 0.45f), CircleShape)
                        .clickable(onClick = onDismiss)
                ) {
                    Icon(Icons.Outlined.Close, contentDescription = "Close", tint = Color.White, modifier = Modifier.size(17.dp))
                }
            }
        }
    }
}

@Composable
private fun StandbyGlassPill(
    title: String,
    subtitle: String,
    sleepRed: Boolean,
    amberSleep: Boolean = false,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(16.dp)
    val mainInk = when {
        sleepRed && amberSleep -> Color(0xFFDA5824)
        sleepRed -> Color(0xFFDC3A30)
        else -> Color(0xFFF8FAFC)
    }
    val subInk = when {
        sleepRed && amberSleep -> Color(0xFFBA481E)
        sleepRed -> Color(0xFFB93028)
        else -> Color(0xFF94A3B8)
    }
    val fill = when {
        sleepRed && amberSleep -> Color(0x40261006)
        sleepRed -> Color(0x402A0808)
        else -> Color(0x1AFFFFFF)
    }
    val border = when {
        sleepRed && amberSleep -> Color(0x66DA5824)
        sleepRed -> Color(0x66DC3A30)
        else -> Color(0x4DFFFFFF)
    }
    Column(
        modifier = modifier
            .clip(shape)
            .background(fill)
            .border(1.dp, border, shape)
            .padding(horizontal = 14.dp, vertical = 10.dp)
    ) {
        Text(text = title, color = mainInk, fontSize = 14.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Text(text = subtitle, color = subInk, fontSize = 11.sp, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun AstrolabeStandbyWorld(
    timeText: String,
    dateText: String,
    batteryPercent: Int,
    isFull: Boolean,
    nextAlarmText: String?,
    weatherSummary: String?,
    isLandscape: Boolean,
    sleepRed: Boolean,
    phase: Float
) {
    val moonLabel = remember { computeMoonPhaseName() }
    val cMain by animateColorAsState(if (sleepRed) Color(0xFFDC3A30) else Color(0xFFF8FAFC), tween(400), label = "astroMain")
    val cAcc by animateColorAsState(if (sleepRed) Color(0xFFB83028) else Color(0xFF38BDF8), tween(400), label = "astroAcc")
    val cGold by animateColorAsState(if (sleepRed) Color(0xFFA82C24) else Color(0xFFFDE047), tween(400), label = "astroGold")
    val cRing by animateColorAsState(if (sleepRed) Color(0xFFDC3A30) else Color(0xFF34D399), tween(400), label = "astroRing")
    val dialSize = if (isLandscape) 216.dp else 248.dp

    val dialContent: @Composable () -> Unit = {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.size(dialSize)) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                if (size.width <= 1f || size.height <= 1f) return@Canvas
                val c = Offset(size.width / 2f, size.height / 2f)
                val r = size.minDimension * 0.44f

                if (!sleepRed) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(0x3838BDF8), Color(0x228B5CF6), Color.Transparent),
                            center = c,
                            radius = r * 1.25f
                        ),
                        radius = r * 1.25f,
                        center = c
                    )
                }

                // Counter-rotating 36-tick celestial astrolabe ring
                rotate(degrees = (phase * 180f / PI.toFloat()) * 0.25f, pivot = c) {
                    drawCircle(
                        color = if (sleepRed) Color(0x44B83028) else Color(0x33FFFFFF),
                        radius = r,
                        center = c,
                        style = Stroke(width = 1.dp.toPx())
                    )
                    for (i in 0 until 36) {
                        val a = (i / 36f) * 2f * PI.toFloat()
                        val maj = i % 3 == 0
                        val r0 = r * if (maj) 0.90f else 0.95f
                        val r1 = r * 1.02f
                        drawLine(
                            color = if (maj) cGold else if (sleepRed) Color(0x55B83028) else Color(0x44FFFFFF),
                            start = Offset(c.x + cos(a) * r0, c.y + sin(a) * r0),
                            end = Offset(c.x + cos(a) * r1, c.y + sin(a) * r1),
                            strokeWidth = if (maj) 1.8.dp.toPx() else 0.9.dp.toPx(),
                            cap = StrokeCap.Round
                        )
                    }
                }

                // Tilted 3D orbital ellipse + orbiting moon planetoid
                val rx = r * 0.86f
                val ry = r * 0.34f
                rotate(degrees = -20f + sin(phase) * 4f, pivot = c) {
                    drawOval(
                        color = cAcc.copy(alpha = 0.45f),
                        topLeft = Offset(c.x - rx, c.y - ry),
                        size = Size(rx * 2f, ry * 2f),
                        style = Stroke(width = 1.4.dp.toPx())
                    )
                    val mx = c.x + cos(phase * 1.4f) * rx
                    val my = c.y + sin(phase * 1.4f) * ry
                    drawCircle(color = cGold, radius = 4.6.dp.toPx(), center = Offset(mx, my))
                }

                // Liquid Crystal battery orbital arc
                val br = r * 0.72f
                drawCircle(
                    color = if (sleepRed) Color(0x33B83028) else Color(0x22FFFFFF),
                    radius = br,
                    center = c,
                    style = Stroke(width = 4.5.dp.toPx())
                )
                val sweep = (batteryPercent.coerceIn(0, 100) / 100f) * 360f
                drawArc(
                    color = cRing,
                    startAngle = -90f,
                    sweepAngle = sweep,
                    useCenter = false,
                    topLeft = Offset(c.x - br, c.y - br),
                    size = Size(br * 2f, br * 2f),
                    style = Stroke(width = 4.8.dp.toPx(), cap = StrokeCap.Round)
                )
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(text = timeText, color = cMain, fontSize = 42.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = (-1.5).sp)
                Text(
                    text = if (sleepRed) "SLEEP SHIELD • $batteryPercent%" else if (isFull) "CHARGED • 100%" else "⚡ $batteryPercent% CHARGING",
                    color = cAcc,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
            }
        }
    }

    val telemetryContent: @Composable () -> Unit = {
        Column(
            horizontalAlignment = if (isLandscape) Alignment.Start else Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(text = "☾ ${moonLabel.uppercase()}", color = cGold, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
            Text(text = dateText, color = cMain, fontSize = 17.sp, fontWeight = FontWeight.Bold)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StandbyGlassPill(
                    title = nextAlarmText ?: "No Alarm",
                    subtitle = "Next Alarm",
                    sleepRed = sleepRed
                )
                StandbyGlassPill(
                    title = weatherSummary ?: "$batteryPercent%",
                    subtitle = if (weatherSummary != null) "Live Weather" else if (isFull) "Battery Full" else "Charging",
                    sleepRed = sleepRed
                )
            }
        }
    }

    if (isLandscape) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(32.dp)
        ) {
            dialContent()
            telemetryContent()
        }
    } else {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            dialContent()
            telemetryContent()
        }
    }
}

@Composable
private fun VinylDeckStandbyWorld(
    timeText: String,
    batteryPercent: Int,
    isFull: Boolean,
    nextAlarmText: String?,
    nowPlaying: NowPlayingInfo?,
    isLandscape: Boolean,
    sleepRed: Boolean,
    phase: Float,
    onPrev: () -> Unit,
    onPlayPause: () -> Unit,
    onNext: () -> Unit
) {
    val isPlaying = nowPlaying?.isPlaying == true
    val cMain by animateColorAsState(if (sleepRed) Color(0xFFDC3A30) else Color(0xFFF8FAFC), tween(400), label = "vinylMain")
    val cAcc by animateColorAsState(if (sleepRed) Color(0xFFB83028) else Color(0xFFF43F5E), tween(400), label = "vinylAcc")
    val tonearmAngle by animateFloatAsState(
        targetValue = if (isPlaying) 24f else 4f,
        animationSpec = tween(550, easing = FastOutSlowInEasing),
        label = "tonearm"
    )
    val platterSize = if (isLandscape) 206.dp else 232.dp
    val albumArt: Bitmap? = nowPlaying?.albumArt

    val platterContent: @Composable () -> Unit = {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.size(platterSize)) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                if (size.width <= 1f || size.height <= 1f) return@Canvas
                val c = Offset(size.width / 2f, size.height / 2f)
                val r = size.minDimension * 0.42f

                if (!sleepRed) {
                    drawCircle(
                        brush = Brush.radialGradient(listOf(Color(0x3CF43F5E), Color(0x228B5CF6), Color.Transparent), center = c, radius = r * 1.3f),
                        radius = r * 1.3f,
                        center = c
                    )
                }

                // Glowing charging platter ring
                val ringR = r + 7.dp.toPx()
                drawCircle(color = if (sleepRed) Color(0x33B83028) else Color(0x24FFFFFF), radius = ringR, center = c, style = Stroke(4.dp.toPx()))
                drawArc(
                    color = cAcc,
                    startAngle = -90f,
                    sweepAngle = (batteryPercent.coerceIn(0, 100) / 100f) * 360f,
                    useCenter = false,
                    topLeft = Offset(c.x - ringR, c.y - ringR),
                    size = Size(ringR * 2f, ringR * 2f),
                    style = Stroke(width = 4.2.dp.toPx(), cap = StrokeCap.Round)
                )

                // Spinning grooved vinyl record
                val spinDeg = (phase * 180f / PI.toFloat()) * (if (isPlaying && !sleepRed) 2.2f else 0.45f)
                rotate(degrees = spinDeg, pivot = c) {
                    drawCircle(color = if (sleepRed) Color(0xFF0A0303) else Color(0xFF0F131A), radius = r, center = c)
                    for (step in 1..7) {
                        val gr = r * (0.44f + step * 0.075f)
                        drawCircle(
                            color = if (sleepRed) Color(0x2ADC3A30) else Color(0x18FFFFFF),
                            radius = gr,
                            center = c,
                            style = Stroke(width = 0.9.dp.toPx())
                        )
                    }
                    if (!sleepRed) {
                        drawArc(Color(0x14FFFFFF), -28f, 34f, useCenter = true, topLeft = Offset(c.x - r, c.y - r), size = Size(r * 2f, r * 2f))
                        drawArc(Color(0x14FFFFFF), 152f, 34f, useCenter = true, topLeft = Offset(c.x - r, c.y - r), size = Size(r * 2f, r * 2f))
                    }
                }
            }

            // Center album art label (rotates with the vinyl!)
            val spinDeg = (phase * 180f / PI.toFloat()) * (if (isPlaying && !sleepRed) 2.2f else 0.45f)
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(platterSize * 0.34f)
                    .graphicsLayer { rotationZ = spinDeg }
                    .clip(CircleShape)
                    .background(
                        if (sleepRed) Brush.linearGradient(listOf(Color(0xFF5A1210), Color(0xFF280605)))
                        else Brush.linearGradient(listOf(Color(0xFFF43F5E), Color(0xFF8B5CF6), Color(0xFF38BDF8)))
                    )
                    .border(1.5.dp, if (sleepRed) Color(0x66DC3A30) else Color.White.copy(alpha = 0.4f), CircleShape)
            ) {
                if (albumArt != null && !sleepRed) {
                    Image(
                        bitmap = albumArt.asImageBitmap(),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                Box(modifier = Modifier.size(12.dp).clip(CircleShape).background(Color.Black))
            }

            // Animated brushed-metal Tonearm
            Canvas(modifier = Modifier.fillMaxSize()) {
                val pivot = Offset(size.width * 0.88f, size.height * 0.14f)
                rotate(degrees = tonearmAngle, pivot = pivot) {
                    val elbow = Offset(pivot.x - size.width * 0.04f, pivot.y + size.height * 0.44f)
                    val stylus = Offset(elbow.x - size.width * 0.10f, elbow.y + size.height * 0.08f)
                    val armCol = if (sleepRed) Color(0xAADD3A30) else Color(0xFFCBD5E1)
                    drawLine(armCol, pivot, elbow, strokeWidth = 3.2.dp.toPx(), cap = StrokeCap.Round)
                    drawLine(armCol, elbow, stylus, strokeWidth = 3.8.dp.toPx(), cap = StrokeCap.Round)
                }
                drawCircle(color = if (sleepRed) Color(0xBBDC3A30) else Color(0xFFF8FAFC), radius = 6.5.dp.toPx(), center = pivot)
            }
        }
    }

    val controlsContent: @Composable () -> Unit = {
        Column(
            horizontalAlignment = if (isLandscape) Alignment.Start else Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(text = timeText, color = cMain, fontSize = 52.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = (-2).sp)
            Text(
                text = nowPlaying?.title?.ifBlank { "Spine Turntable" } ?: "Spine Turntable",
                color = cAcc,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = nowPlaying?.artist?.ifBlank { null } ?: if (isFull) "Battery 100% Full" else "⚡ $batteryPercent% • ${nextAlarmText ?: "Ready"}",
                color = cMain.copy(alpha = 0.68f),
                fontSize = 12.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(4.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                val btnBg = if (sleepRed) Color(0x38DC3A30) else Color(0x22FFFFFF)
                val btnBorder = if (sleepRed) Color(0x66DC3A30) else Color(0x4DFFFFFF)
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.size(38.dp).clip(CircleShape).background(btnBg).border(1.dp, btnBorder, CircleShape).clickable(onClick = onPrev)
                ) {
                    Icon(Icons.Outlined.SkipPrevious, "Previous", tint = cMain, modifier = Modifier.size(20.dp))
                }
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.size(46.dp).clip(CircleShape).background(cAcc.copy(alpha = if (sleepRed) 0.35f else 0.90f)).clickable(onClick = onPlayPause)
                ) {
                    Icon(if (isPlaying) Icons.Outlined.Pause else Icons.Outlined.PlayArrow, "Play/Pause", tint = Color.White, modifier = Modifier.size(24.dp))
                }
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.size(38.dp).clip(CircleShape).background(btnBg).border(1.dp, btnBorder, CircleShape).clickable(onClick = onNext)
                ) {
                    Icon(Icons.Outlined.SkipNext, "Next", tint = cMain, modifier = Modifier.size(20.dp))
                }
            }
        }
    }

    if (isLandscape) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(28.dp)) {
            platterContent()
            controlsContent()
        }
    } else {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(22.dp)) {
            platterContent()
            controlsContent()
        }
    }
}

@Composable
private fun FlipTerrariumStandbyWorld(
    timeText: String,
    dateText: String,
    batteryPercent: Int,
    isFull: Boolean,
    nextAlarmText: String?,
    weatherSummary: String?,
    isLandscape: Boolean,
    sleepRed: Boolean,
    phase: Float
) {
    val parts = timeText.split(":")
    val hh = parts.getOrNull(0)?.padStart(2, '0') ?: "10"
    val mm = parts.getOrNull(1)?.take(2)?.padStart(2, '0') ?: "08"
    val cNum by animateColorAsState(if (sleepRed) Color(0xFFDA5824) else Color(0xFFF8FAFC), tween(400), label = "flipNum")
    val tileW = if (isLandscape) 104.dp else 118.dp
    val tileH = if (isLandscape) 128.dp else 142.dp
    val tileShape = RoundedCornerShape(18.dp)

    val flipClockBlock: @Composable () -> Unit = {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                listOf(hh, mm).forEach { digits ->
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .width(tileW)
                            .height(tileH)
                            .clip(tileShape)
                            .background(if (sleepRed) Color(0xFF0E0705) else Color(0xFF141C2B))
                            .border(1.3.dp, if (sleepRed) Color(0x55DA5824) else Color(0x40FFFFFF), tileShape)
                    ) {
                        // Top-half subtle glossy split-flap sheen
                        if (!sleepRed) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(tileH / 2)
                                    .align(Alignment.TopCenter)
                                    .background(Color(0x0DFFFFFF))
                            )
                        }
                        Text(text = digits, color = cNum, fontSize = 62.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = (-2).sp)
                        // Mechanical split-flap hinge seam
                        Box(modifier = Modifier.fillMaxWidth().height(3.dp).background(Color.Black))
                    }
                }
            }
            Text(
                text = buildString {
                    append(dateText)
                    if (!nextAlarmText.isNullOrBlank()) append("  •  ⏰ $nextAlarmText")
                    append("  •  ⚡ $batteryPercent%")
                },
                color = if (sleepRed) Color(0xFFBA481E) else Color(0xFFCBD5E1),
                fontSize = 11.5.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }

    // Liquid Crystal Glass Weather Terrarium Capsule with live rain/clouds + liquid battery pool!
    val terrariumBlock: @Composable () -> Unit = {
        val capShape = RoundedCornerShape(999.dp)
        val capW = if (isLandscape) 104.dp else 188.dp
        val capH = if (isLandscape) 156.dp else 112.dp
        Box(
            contentAlignment = Alignment.BottomCenter,
            modifier = Modifier
                .width(capW)
                .height(capH)
                .clip(capShape)
                .background(if (sleepRed) Color(0x38240C05) else Color(0x16FFFFFF))
                .border(1.5.dp, if (sleepRed) Color(0x66DA5824) else Color(0x88FFFFFF), capShape)
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                if (size.width <= 1f || size.height <= 1f) return@Canvas
                // Liquid battery level pool rising smoothly with batteryPercent!
                val poolH = size.height * (0.22f + 0.34f * (batteryPercent.coerceIn(0, 100) / 100f))
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = if (sleepRed) listOf(Color(0x44DA5824), Color(0x668C2E0E))
                        else listOf(Color(0x5534D399), Color(0x78059669)),
                        startY = size.height - poolH,
                        endY = size.height
                    ),
                    topLeft = Offset(0f, size.height - poolH),
                    size = Size(size.width, poolH)
                )
                // Gentle falling weather drops inside the glass capsule
                val dropCol = if (sleepRed) Color(0x66DA5824) else Color(0xAA7DD3FC)
                for (i in 0 until 12) {
                    val prog = ((i / 12f) + (phase / (2f * PI.toFloat())) * (1.8f + (i % 3) * 0.5f)) % 1f
                    val dx = size.width * (0.16f + ((i * 23) % 68) / 100f)
                    val dy = size.height * (0.32f + prog * 0.58f)
                    drawLine(dropCol, Offset(dx, dy), Offset(dx - 2.dp.toPx(), dy + 7.dp.toPx()), strokeWidth = 1.3.dp.toPx(), cap = StrokeCap.Round)
                }
                // Floating cloud inside top of dome
                val cx = size.width * 0.36f + sin(phase) * 7.dp.toPx()
                val cy = size.height * 0.28f
                val cloudCol = if (sleepRed) Color(0x77B8481C) else Color(0xE8F1F5F9)
                drawSoftCloud(cx, cy, 10.dp.toPx(), cloudCol)
            }
            Text(
                text = weatherSummary?.substringBefore(" ") ?: "$batteryPercent%",
                color = cNum,
                fontSize = 18.sp,
                fontWeight = FontWeight.ExtraBold,
                modifier = Modifier.padding(bottom = 12.dp)
            )
        }
    }

    if (isLandscape) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(24.dp)) {
            flipClockBlock()
            terrariumBlock()
        }
    } else {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(22.dp)) {
            flipClockBlock()
            terrariumBlock()
        }
    }
}

@Composable
private fun PulseHorizonStandbyWorld(
    timeText: String,
    dateText: String,
    batteryPercent: Int,
    isFull: Boolean,
    nextAlarmText: String?,
    weatherSummary: String?,
    isLandscape: Boolean,
    sleepRed: Boolean,
    phase: Float
) {
    val cMain by animateColorAsState(if (sleepRed) Color(0xFFDC3A30) else Color(0xFFF8FAFC), tween(400), label = "horMain")

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = timeText,
            color = cMain,
            fontSize = if (isLandscape) 78.sp else 72.sp,
            fontWeight = FontWeight.Black,
            letterSpacing = (-3).sp
        )
        Text(
            text = dateText,
            color = cMain.copy(alpha = 0.68f),
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 1.4.sp
        )

        Spacer(modifier = Modifier.height(if (isLandscape) 12.dp else 20.dp))

        // 3-Layer Flowing 3D Holographic Energy Wave Horizon (collapses to 1 quiet ruby line in Sleep Shield!)
        Canvas(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .height(if (isLandscape) 48.dp else 64.dp)
        ) {
            if (size.width <= 1f || size.height <= 1f) return@Canvas
            val layers = if (sleepRed) 1 else 3
            val waveColors = listOf(Color(0xFF2DD4BF), Color(0xBB38BDF8), Color(0x88A78BFA))
            for (l in 0 until layers) {
                val p = Path()
                val baseY = size.height * (0.42f + l * 0.16f)
                val steps = 40
                for (i in 0..steps) {
                    val frac = i / steps.toFloat()
                    val x = size.width * frac
                    val env = sin(frac * PI.toFloat())
                    val amp = if (sleepRed) 3.dp.toPx() else (11f + l * 4f).dp.toPx()
                    val y = baseY + sin(frac * 3.5f * PI.toFloat() + phase * (1.8f - l * 0.35f) + l * 1.3f) * amp * env
                    if (i == 0) p.moveTo(x, y) else p.lineTo(x, y)
                }
                drawPath(
                    path = p,
                    color = if (sleepRed) Color(0xBBDC3A30) else waveColors[l],
                    style = Stroke(width = (if (l == 0) 2.6f else 1.5f).dp.toPx(), cap = StrokeCap.Round)
                )
            }
        }

        Spacer(modifier = Modifier.height(if (isLandscape) 14.dp else 22.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
            StandbyGlassPill(
                title = nextAlarmText ?: "No Alarm",
                subtitle = "Next Alarm",
                sleepRed = sleepRed
            )
            if (!sleepRed && !weatherSummary.isNullOrBlank()) {
                StandbyGlassPill(
                    title = weatherSummary,
                    subtitle = "Weather",
                    sleepRed = false
                )
            }
            StandbyGlassPill(
                title = "$batteryPercent%",
                subtitle = if (isFull) "Full" else if (sleepRed) "Sleep Shield" else "Charging",
                sleepRed = sleepRed
            )
        }
    }
}
