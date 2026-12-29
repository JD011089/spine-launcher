package com.spinelauncher.ui.components

import android.os.SystemClock
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.Pause
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.SkipNext
import androidx.compose.material.icons.outlined.SkipPrevious
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material3.Icon
import com.spinelauncher.ui.theme.SpineText as Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.spinelauncher.LauncherUiState
import com.spinelauncher.data.ExpressiveHomeWidget
import com.spinelauncher.data.LivingHaloResolver
import com.spinelauncher.ui.theme.LocalSpinePalette
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.PI
import kotlin.math.sin

/**
 * Renders Spine's built-in Material 3 Expressive custom home widgets.
 * Adapts smoothly to Material You dynamic colors, Light/Dark Auto mode, and compact vs full canvas slots.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ExpressiveHomeWidgetHost(
    widget: ExpressiveHomeWidget,
    state: LauncherUiState,
    compact: Boolean = false,
    onOpenWeatherAppOrPicker: () -> Unit,
    onOpenWeatherAppPicker: () -> Unit,
    onOpenMusicAppOrPicker: () -> Unit,
    onOpenMusicAppPicker: () -> Unit,
    onMediaPlayPause: () -> Unit,
    onMediaSkipNext: () -> Unit,
    onMediaSkipPrev: () -> Unit,
    onOpenCalendarEvent: (Long?) -> Unit,
    onOpenQuickNoteEditor: () -> Unit,
    onToggleFocusTask: (String) -> Unit,
    onOpenAddFocusTask: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    when (widget) {
        ExpressiveHomeWidget.NONE -> Unit
        ExpressiveHomeWidget.WEATHER_BLOOM -> WeatherBloomExpressiveWidget(
            state = state,
            compact = compact,
            onTap = onOpenWeatherAppOrPicker,
            onLongPress = onOpenWeatherAppPicker,
            modifier = modifier
        )
        ExpressiveHomeWidget.MUSIC_WAVE -> MusicWaveExpressiveWidget(
            state = state,
            compact = compact,
            onTap = onOpenMusicAppOrPicker,
            onLongPress = onOpenMusicAppPicker,
            onPlayPause = onMediaPlayPause,
            onNext = onMediaSkipNext,
            onPrev = onMediaSkipPrev,
            modifier = modifier
        )
        ExpressiveHomeWidget.AGENDA_BATTERY -> AgendaBatteryExpressiveWidget(
            state = state,
            compact = compact,
            onOpenCalendar = onOpenCalendarEvent,
            onLongPress = onOpenSettings,
            modifier = modifier
        )
        ExpressiveHomeWidget.FOCUS_BOARD -> FocusBoardExpressiveWidget(
            state = state,
            compact = compact,
            onEditNote = onOpenQuickNoteEditor,
            onToggleTask = onToggleFocusTask,
            onAddTask = onOpenAddFocusTask,
            onLongPress = onOpenSettings,
            modifier = modifier
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun WeatherBloomExpressiveWidget(
    state: LauncherUiState,
    compact: Boolean,
    onTap: () -> Unit,
    onLongPress: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalSpinePalette.current
    val haptic = LocalHapticFeedback.current
    val weather = state.weather
    val weatherAccent = Color(LivingHaloResolver.weatherColorArgb(weather))
    val cardShape = RoundedCornerShape(28.dp)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .shadow(12.dp, cardShape, ambientColor = palette.glassDropHalo, spotColor = palette.glassDropHalo)
            .clip(cardShape)
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        palette.glassCard.copy(alpha = if (state.isLightMode) 0.94f else 0.84f),
                        weatherAccent.copy(alpha = if (state.isLightMode) 0.16f else 0.22f)
                    )
                )
            )
            .border(1.dp, weatherAccent.copy(alpha = 0.40f), cardShape)
            .combinedClickable(
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onTap()
                },
                onLongClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onLongPress()
                }
            )
            .padding(horizontal = 18.dp, vertical = if (compact) 12.dp else 16.dp)
    ) {
        if (weather != null) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .size(if (compact) 38.dp else 44.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(weatherAccent.copy(alpha = 0.22f))
                            .border(1.dp, weatherAccent.copy(alpha = 0.50f), RoundedCornerShape(16.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.WbSunny,
                            contentDescription = "Weather",
                            tint = weatherAccent,
                            modifier = Modifier.size(if (compact) 20.dp else 24.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text(
                                text = "${weather.tempDisplay}°",
                                color = palette.ink,
                                fontSize = if (compact) 26.sp else 32.sp,
                                fontWeight = FontWeight.Light,
                                lineHeight = if (compact) 28.sp else 34.sp
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = weather.condition,
                                color = palette.inkMuted,
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(bottom = 4.dp)
                            )
                        }
                        Text(
                            text = "${weather.locationName} • H:${weather.highDisplay}° L:${weather.lowDisplay}°",
                            color = palette.inkFaint,
                            fontSize = 11.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(weatherAccent.copy(alpha = 0.20f))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = state.preferredWeatherAppLabel ?: "Open",
                            color = palette.ink,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1
                        )
                    }
                }

                if (!compact && weather.hourlyPoints.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        weather.hourlyPoints.take(4).forEach { pt ->
                            val chipShape = RoundedCornerShape(16.dp)
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(chipShape)
                                    .background(palette.glassSurface.copy(alpha = if (state.isLightMode) 0.72f else 0.50f))
                                    .border(0.75.dp, palette.glassBorder.copy(alpha = 0.6f), chipShape)
                                    .padding(vertical = 7.dp)
                            ) {
                                Text(
                                    text = pt.hourLabel,
                                    color = palette.inkFaint,
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.Medium
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "${pt.tempDisplay}°",
                                    color = palette.ink,
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            }
        } else {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(palette.accentContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.WbSunny,
                        contentDescription = null,
                        tint = palette.onAccentContainer,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = state.preferredWeatherAppLabel ?: "Weather Bloom",
                        color = palette.ink,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "Tap to open weather app • Set city in Settings",
                        color = palette.inkMuted,
                        fontSize = 11.5.sp
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun MusicWaveExpressiveWidget(
    state: LauncherUiState,
    compact: Boolean,
    onTap: () -> Unit,
    onLongPress: () -> Unit,
    onPlayPause: () -> Unit,
    onNext: () -> Unit,
    onPrev: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalSpinePalette.current
    val haptic = LocalHapticFeedback.current
    val np = state.nowPlaying
    val isPlaying = np?.isPlaying == true
    val cardShape = RoundedCornerShape(28.dp)

    var nowElapsedMs by remember { mutableLongStateOf(SystemClock.elapsedRealtime()) }
    LaunchedEffect(np) {
        nowElapsedMs = SystemClock.elapsedRealtime()
        if (np != null && np.isPlaying) {
            while (true) {
                delay(250L)
                nowElapsedMs = SystemClock.elapsedRealtime()
            }
        }
    }

    val targetProgress = LivingHaloResolver.musicProgress(np, nowElapsedMs)
    val animProgress by animateFloatAsState(
        targetValue = targetProgress,
        animationSpec = if (isPlaying) tween(260, easing = LinearEasing) else tween(420, easing = FastOutSlowInEasing),
        label = "widgetMusicProgress"
    )
    val animWaveAmp by animateFloatAsState(
        targetValue = if (isPlaying) 3.2f else 0f,
        animationSpec = tween(320, easing = FastOutSlowInEasing),
        label = "widgetWaveAmp"
    )
    val infinite = rememberInfiniteTransition(label = "widgetWave")
    val phaseRad by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(1300, easing = LinearEasing), RepeatMode.Restart),
        label = "widgetWavePhase"
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .shadow(12.dp, cardShape, ambientColor = palette.glassDropHalo, spotColor = palette.glassDropHalo)
            .clip(cardShape)
            .background(palette.glassCard.copy(alpha = if (state.isLightMode) 0.94f else 0.84f))
            .border(1.dp, palette.glassBorder, cardShape)
            .combinedClickable(
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onTap()
                },
                onLongClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onLongPress()
                }
            )
            .padding(horizontal = 16.dp, vertical = if (compact) 11.dp else 14.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            val artShape = RoundedCornerShape(16.dp)
            Box(
                modifier = Modifier
                    .size(if (compact) 42.dp else 50.dp)
                    .clip(artShape)
                    .background(palette.accentContainer)
                    .border(0.9.dp, palette.glassBorder, artShape),
                contentAlignment = Alignment.Center
            ) {
                val art = np?.albumArt?.takeIf { !it.isRecycled }
                if (art != null) {
                    Image(
                        bitmap = art.asImageBitmap(),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Icon(
                        imageVector = Icons.Outlined.MusicNote,
                        contentDescription = null,
                        tint = palette.onAccentContainer,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = np?.title ?: (state.preferredMusicApp?.label ?: "Pick Music App"),
                    color = palette.ink,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    modifier = Modifier.basicMarquee()
                )
                Text(
                    text = np?.artist?.takeIf { it.isNotBlank() }
                        ?: if (np != null) "Now Playing" else "Tap to launch • Hold to switch app",
                    color = palette.inkMuted,
                    fontSize = 11.5.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                if (np != null) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(palette.glassSurface)
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onPrev()
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Outlined.SkipPrevious, contentDescription = "Previous", tint = palette.ink, modifier = Modifier.size(17.dp))
                    }
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(palette.accent)
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onPlayPause()
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isPlaying) Icons.Outlined.Pause else Icons.Outlined.PlayArrow,
                            contentDescription = if (isPlaying) "Pause" else "Play",
                            tint = palette.onAccent,
                            modifier = Modifier.size(21.dp)
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(palette.glassSurface)
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onNext()
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Outlined.SkipNext, contentDescription = "Next", tint = palette.ink, modifier = Modifier.size(17.dp))
                    }
                }
            }
        }

        if (np != null) {
            Spacer(modifier = Modifier.height(if (compact) 8.dp else 11.dp))
            // Material 3 Expressive Horizontal Wavy Audio Progress Bar
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(12.dp)
            ) {
                if (size.width <= 0f || size.height <= 0f) return@Canvas
                val midY = size.height / 2f
                val minW = minOf(8f, size.width)
                val activeW = (size.width * animProgress).coerceIn(minW, size.width)
                val waveAmpPx = animWaveAmp.dp.toPx()

                // Flat remaining track
                drawLine(
                    color = palette.glassBorder.copy(alpha = 0.55f),
                    start = Offset(activeW, midY),
                    end = Offset(size.width, midY),
                    strokeWidth = 3.dp.toPx(),
                    cap = StrokeCap.Round
                )

                // Wavy completed progress path
                if (waveAmpPx > 0.1f) {
                    val path = Path()
                    val steps = (activeW / 3f).toInt().coerceIn(20, 140)
                    val wavelengthPx = 22.dp.toPx()
                    for (i in 0..steps) {
                        val x = activeW * (i.toFloat() / steps.toFloat())
                        val edgeTaper = minOf(x / 10f, (activeW - x) / 10f).coerceIn(0f, 1f)
                        val y = midY + waveAmpPx * edgeTaper * sin((x / wavelengthPx) * 2.0 * PI - phaseRad).toFloat()
                        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
                    }
                    drawPath(
                        path = path,
                        color = palette.accent,
                        style = Stroke(width = 3.2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                    )
                } else {
                    drawLine(
                        color = palette.accent.copy(alpha = 0.65f),
                        start = Offset(0f, midY),
                        end = Offset(activeW, midY),
                        strokeWidth = 3.2.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }

                // Expressive vertical pill playhead thumb
                drawCircle(
                    color = palette.accent,
                    radius = 4.5.dp.toPx(),
                    center = Offset(activeW, midY)
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun AgendaBatteryExpressiveWidget(
    state: LauncherUiState,
    compact: Boolean,
    onOpenCalendar: (Long?) -> Unit,
    onLongPress: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalSpinePalette.current
    val haptic = LocalHapticFeedback.current
    val context = LocalContext.current
    val is24Hour = remember(context) { android.text.format.DateFormat.is24HourFormat(context) }
    val timeFmt = remember(is24Hour) { SimpleDateFormat(if (is24Hour) "HH:mm" else "h:mm a", Locale.getDefault()) }
    val event = state.nextEvent
    val cardShape = RoundedCornerShape(26.dp)
    val gaugeShape = RoundedCornerShape(26.dp)
    val batteryPct = state.clockBattery.batteryPercent.coerceIn(0, 100)
    val batteryColor = when {
        state.clockBattery.isCharging -> Color(0xFF34D399)
        batteryPct <= 20 -> Color(0xFFFBBF24)
        else -> palette.accent
    }

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Left Tonal Bento: Next Calendar Event
        Column(
            modifier = Modifier
                .weight(1.45f)
                .shadow(10.dp, cardShape, ambientColor = palette.glassDropHalo, spotColor = palette.glassDropHalo)
                .clip(cardShape)
                .background(palette.glassCard.copy(alpha = if (state.isLightMode) 0.94f else 0.84f))
                .border(1.dp, palette.glassBorder, cardShape)
                .combinedClickable(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onOpenCalendar(event?.startTimeMillis)
                    },
                    onLongClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onLongPress()
                    }
                )
                .padding(horizontal = 15.dp, vertical = if (compact) 11.dp else 14.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Outlined.CalendarToday,
                    contentDescription = null,
                    tint = palette.accent,
                    modifier = Modifier.size(13.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (event != null) "UP NEXT" else "SCHEDULE",
                    color = palette.accent,
                    fontSize = 9.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 1.2.sp
                )
            }
            Spacer(modifier = Modifier.height(5.dp))
            Text(
                text = event?.title ?: "Clear schedule today",
                color = palette.ink,
                fontSize = 13.5.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = if (event != null) {
                    buildString {
                        append(timeFmt.format(Date(event.startTimeMillis)))
                        if (!event.location.isNullOrBlank()) append(" • ${event.location}")
                    }
                } else {
                    "Tap to open Calendar"
                },
                color = palette.inkMuted,
                fontSize = 11.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        // Right Tonal Bento: Live Circular Battery Gauge
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .weight(0.75f)
                .height(if (compact) 72.dp else 82.dp)
                .shadow(10.dp, gaugeShape, ambientColor = palette.glassDropHalo, spotColor = palette.glassDropHalo)
                .clip(gaugeShape)
                .background(palette.accentContainer.copy(alpha = if (state.isLightMode) 0.92f else 0.78f))
                .border(1.dp, batteryColor.copy(alpha = 0.45f), gaugeShape)
                .combinedClickable(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onLongPress()
                    },
                    onLongClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onLongPress()
                    }
                )
                .padding(8.dp)
        ) {
            val gaugeSize = if (compact) 52.dp else 58.dp
            Canvas(modifier = Modifier.size(gaugeSize)) {
                val stroke = 4.5.dp.toPx()
                val pad = stroke / 2f
                val arcSize = Size(size.width - stroke, size.height - stroke)
                drawArc(
                    color = palette.onAccentContainer.copy(alpha = 0.16f),
                    startAngle = -90f,
                    sweepAngle = 360f,
                    useCenter = false,
                    topLeft = Offset(pad, pad),
                    size = arcSize,
                    style = Stroke(width = stroke, cap = StrokeCap.Round)
                )
                drawArc(
                    color = batteryColor,
                    startAngle = -90f,
                    sweepAngle = 360f * (batteryPct / 100f).coerceIn(0.05f, 1f),
                    useCenter = false,
                    topLeft = Offset(pad, pad),
                    size = arcSize,
                    style = Stroke(width = stroke, cap = StrokeCap.Round)
                )
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                if (state.clockBattery.isCharging) {
                    Icon(
                        imageVector = Icons.Outlined.Bolt,
                        contentDescription = "Charging",
                        tint = batteryColor,
                        modifier = Modifier.size(11.dp)
                    )
                }
                Text(
                    text = "$batteryPct%",
                    color = palette.onAccentContainer,
                    fontSize = if (compact) 12.sp else 13.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun FocusBoardExpressiveWidget(
    state: LauncherUiState,
    compact: Boolean,
    onEditNote: () -> Unit,
    onToggleTask: (String) -> Unit,
    onAddTask: () -> Unit,
    onLongPress: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalSpinePalette.current
    val haptic = LocalHapticFeedback.current
    val cardShape = RoundedCornerShape(26.dp)
    val tasks = state.prefs.focusTasks.take(if (compact) 2 else 3)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .shadow(12.dp, cardShape, ambientColor = palette.glassDropHalo, spotColor = palette.glassDropHalo)
            .clip(cardShape)
            .background(palette.glassCard.copy(alpha = if (state.isLightMode) 0.94f else 0.84f))
            .border(1.dp, palette.glassBorder, cardShape)
            .combinedClickable(
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onEditNote()
                },
                onLongClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onLongPress()
                }
            )
            .padding(horizontal = 16.dp, vertical = if (compact) 11.dp else 14.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(
                imageVector = Icons.Outlined.Edit,
                contentDescription = null,
                tint = palette.accent,
                modifier = Modifier.size(14.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = state.prefs.quickNote.ifBlank { "Tap to jot a quick note..." },
                color = if (state.prefs.quickNote.isBlank()) palette.inkMuted else palette.ink,
                fontSize = 13.sp,
                fontWeight = if (state.prefs.quickNote.isBlank()) FontWeight.Normal else FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .size(26.dp)
                    .clip(CircleShape)
                    .background(palette.accentContainer)
                    .clickable {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onAddTask()
                    },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.Add,
                    contentDescription = "Add Focus Task",
                    tint = palette.onAccentContainer,
                    modifier = Modifier.size(15.dp)
                )
            }
        }

        if (tasks.isNotEmpty()) {
            Spacer(modifier = Modifier.height(8.dp))
            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                tasks.forEach { task ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(palette.glassSurface.copy(alpha = if (state.isLightMode) 0.72f else 0.45f))
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onToggleTask(task.id)
                            }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(18.dp)
                                .clip(CircleShape)
                                .background(if (task.done) palette.accent else Color.Transparent)
                                .border(1.3.dp, if (task.done) palette.accent else palette.inkMuted, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            if (task.done) {
                                Icon(
                                    imageVector = Icons.Outlined.Check,
                                    contentDescription = "Done",
                                    tint = palette.onAccent,
                                    modifier = Modifier.size(11.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = task.text,
                            color = if (task.done) palette.inkFaint else palette.ink,
                            fontSize = 12.sp,
                            textDecoration = if (task.done) TextDecoration.LineThrough else TextDecoration.None,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}
