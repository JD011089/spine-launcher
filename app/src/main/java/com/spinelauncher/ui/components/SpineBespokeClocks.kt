package com.spinelauncher.ui.components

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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.spinelauncher.data.ClockStyle
import com.spinelauncher.ui.theme.LocalSpinePalette
import com.spinelauncher.ui.theme.SpineText as Text
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * 6 Bespoke, Architectural, Wallpaper-Matched Flagship Clock Designs for Spine Launcher:
 * - MOLTEN_SPLIT (Liquid Obsidian Silk): Asymmetrical Swiss split with live molten-gold seconds divider
 * - AURORA_MASK (Volumetric Aurora): Live flowing aurora gradient masked inside numerals + Horizon bar
 * - GLASS_CAPSULES (Iridescent Liquid Glass): 4 sculpted 3D frosted prism digit tiles + sweeping glare
 * - SOLAR_CHRONO (Solar Corona Eclipse): 60-tick astronomical orbital bezel + sweeping solar-flare comet
 * - KINTSUGI_SEAL (Kintsugi Porcelain): Gold-vein monolith cartouche + framed vertical editorial date seal
 * - BRICKCRAFT_3D (Brickcraft City): Individual 3D studded glossy toy-brick matrix digits + blinking colon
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
            animation = tween(durationMillis = 10_000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "clockPhase"
    )

    when (style) {
        ClockStyle.MOLTEN_SPLIT -> MoltenSplitClock(hourStr, minStr, dateText, weatherSummary, isLight, scale, phase, modifier)
        ClockStyle.AURORA_MASK -> AuroraMaskClock(timeText, dateText, weatherSummary, batteryPercent, isLight, scale, phase, modifier)
        ClockStyle.GLASS_CAPSULES -> GlassCapsulesClock(hourStr, minStr, dateText, weatherSummary, isLight, scale, phase, modifier)
        ClockStyle.SOLAR_CHRONO -> SolarChronoClock(timeText, dateText, weatherSummary, isLight, scale, phase, modifier)
        ClockStyle.KINTSUGI_SEAL -> KintsugiSealClock(hourStr, minStr, dateText, weatherSummary, isLight, scale, modifier)
        ClockStyle.BRICKCRAFT_3D -> Brickcraft3DClock(hourStr, minStr, dateText, weatherSummary, isLight, scale, phase, modifier)
        else -> Unit
    }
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
    modifier: Modifier
) {
    val ink = if (isLight) Color(0xFF1E293B) else Color(0xFFE2E8F0)
    val accent = if (isLight) Color(0xFF0284C7) else Color(0xFFFDE68A)
    val muted = if (isLight) Color(0xFF334155).copy(alpha = 0.78f) else Color(0xFFCBD5E1).copy(alpha = 0.78f)

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
        modifier = modifier.padding(vertical = 4.dp)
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
            val fillH = (size.height * phase).coerceAtLeast(size.width)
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
    modifier: Modifier
) {
    val shift = 0.5f + 0.5f * sin(phase * 2f * PI.toFloat())
    val auroraBrush = Brush.linearGradient(
        colors = if (isLight) {
            listOf(Color(0xFF0284C7), Color(0xFF7C3AED), Color(0xFF059669))
        } else {
            listOf(Color(0xFF2DD4BF), Color(0xFFA78BFA), Color(0xFF38BDF8))
        },
        start = Offset(shift * 180f, 0f),
        end = Offset(480f - shift * 140f, 180f)
    )
    val pillShape = RoundedCornerShape(999.dp)
    val ink = if (isLight) Color(0xFF0F172A) else Color(0xFFF8FAFC)

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
    ) {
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
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(7.dp),
            modifier = Modifier
                .clip(pillShape)
                .background(if (isLight) Color(0xB8FFFFFF) else Color(0xB0081426))
                .border(
                    width = 1.dp,
                    color = if (isLight) Color(0x700EA5E9) else Color(0x8A2DD4BF),
                    shape = pillShape
                )
                .padding(horizontal = 14.dp, vertical = 6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size((7f + 2f * sin(phase * 4f * PI.toFloat())).dp)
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
                val glareBoost = (1f - kotlin.math.abs(idx - glareIdx).coerceIn(0f, 1f)) * 0.28f
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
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
                            width = 1.3.dp,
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
    modifier: Modifier
) {
    val dialSize = (138f * scale).dp
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier.size(dialSize)
    ) {
        Canvas(modifier = Modifier.size(dialSize)) {
            val c = Offset(size.width / 2f, size.height / 2f)
            val r = size.minDimension * 0.44f

            // Solar corona aura
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0x99FB923C),
                        Color(0x44EA580C),
                        Color.Transparent
                    ),
                    center = c,
                    radius = r * 1.28f
                ),
                radius = r * 1.28f,
                center = c
            )

            // Dark eclipse core
            drawCircle(
                color = if (isLight) Color(0xDF0F172A) else Color(0xF005070E),
                radius = r * 0.86f,
                center = c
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
            val sweepDeg = phase * 360f - 90f
            drawArc(
                color = Color(0xFFFDE047),
                startAngle = sweepDeg - 44f,
                sweepAngle = 44f,
                useCenter = false,
                topLeft = Offset(c.x - r * 0.96f, c.y - r * 0.96f),
                size = Size(r * 1.92f, r * 1.92f),
                style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
            )
            val rad = Math.toRadians(sweepDeg.toDouble())
            drawCircle(
                color = Color.White,
                radius = 3.8.dp.toPx(),
                center = Offset(c.x + (cos(rad) * r * 0.96f).toFloat(), c.y + (sin(rad) * r * 0.96f).toFloat())
            )
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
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
    modifier: Modifier
) {
    val cardShape = RoundedCornerShape(22.dp)
    val goldBrush = Brush.linearGradient(
        colors = if (isLight) {
            listOf(Color(0xFF8A6318), Color(0xFFCFA03E), Color(0xFF6E4E10))
        } else {
            listOf(Color(0xFFFEF08A), Color(0xFFE6C17A), Color(0xFFB4882E))
        }
    )
    val goldLine = if (isLight) Color(0xFFC29638) else Color(0xFFE6C17A)
    val tokens = dateText.trim().split(" ").filter { it.isNotBlank() }
    val monthTok = tokens.getOrNull(1) ?: tokens.firstOrNull() ?: "DEC"
    val dayTok = tokens.lastOrNull() ?: "29"

    Box(
        modifier = modifier
            .clip(cardShape)
            .background(if (isLight) Color(0xCCFFFCF5) else Color(0xD4121218))
            .border(1.4.dp, goldLine.copy(alpha = 0.78f), cardShape)
            .padding(horizontal = (18f * scale).dp, vertical = (12f * scale).dp)
    ) {
        // Subtle hand-inlaid gold kintsugi fracture line across the plaque
        Canvas(modifier = Modifier.matchParentSize()) {
            val p = Path().apply {
                moveTo(0f, size.height * 0.56f)
                lineTo(size.width * 0.34f, size.height * 0.46f)
                lineTo(size.width * 0.58f, size.height * 0.62f)
                lineTo(size.width, size.height * 0.48f)
            }
            drawPath(
                path = p,
                color = goldLine.copy(alpha = if (isLight) 0.55f else 0.72f),
                style = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round)
            )
        }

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

            // Framed vertical Japanese-editorial date cartouche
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
    val canvasW = (240f * scale).dp
    val canvasH = (76f * scale).dp
    val pillShape = RoundedCornerShape(12.dp)

    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = modifier) {
        Canvas(modifier = Modifier.width(canvasW).height(canvasH)) {
            val cell = size.height / 5.75f
            val gap = cell * 0.14f
            val digitW = 3f * cell + 2f * gap
            val totalW = 4f * digitW + 2f * (cell * 0.7f) + cell * 1.9f
            var curX = (size.width - totalW) / 2f
            val startY = cell * 0.15f

            fun drawStudBrick(bx: Float, by: Float, top: Color, side: Color) {
                val cr = CornerRadius(cell * 0.24f, cell * 0.24f)
                // Cast shadow
                drawRoundRect(
                    color = Color(0x52000000),
                    topLeft = Offset(bx + cell * 0.10f, by + cell * 0.26f),
                    size = Size(cell, cell),
                    cornerRadius = cr
                )
                // 3D plastic extrusion wall
                drawRoundRect(
                    color = side,
                    topLeft = Offset(bx, by + cell * 0.15f),
                    size = Size(cell, cell),
                    cornerRadius = cr
                )
                // Glossy top tile
                drawRoundRect(
                    color = top,
                    topLeft = Offset(bx, by),
                    size = Size(cell, cell),
                    cornerRadius = cr
                )
                // Individual 3D cylindrical stud
                val sr = cell * 0.30f
                val sc = Offset(bx + cell / 2f, by + cell / 2f)
                drawCircle(color = side, radius = sr, center = Offset(sc.x, sc.y + cell * 0.06f))
                drawCircle(color = top, radius = sr, center = sc)
                drawCircle(
                    color = Color.White.copy(alpha = 0.62f),
                    radius = sr * 0.34f,
                    center = Offset(sc.x - sr * 0.28f, sc.y - sr * 0.28f)
                )
            }

            seq.forEachIndexed { di, ch ->
                val grid = BRICK_DIGITS_3X5[ch] ?: BRICK_DIGITS_3X5['0']!!
                val (top, side) = brickPalettes[di]
                for (r in 0 until 5) {
                    for (c in 0 until 3) {
                        if (grid[r][c] == '1') {
                            drawStudBrick(curX + c * (cell + gap), startY + r * (cell + gap), top, side)
                        }
                    }
                }
                curX += digitW + cell * 0.65f
                if (di == 1) {
                    val cTop = if (colonLit) Color.White else Color(0xFF94A3B8)
                    val cSide = Color(0xFF475569)
                    drawStudBrick(curX - cell * 0.1f, startY + 1f * (cell + gap), cTop, cSide)
                    drawStudBrick(curX - cell * 0.1f, startY + 3f * (cell + gap), cTop, cSide)
                    curX += cell * 1.25f
                }
            }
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
