package com.spinelauncher.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.VolumeUp
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Alarm
import androidx.compose.material.icons.outlined.Bedtime
import androidx.compose.material.icons.outlined.Crop
import androidx.compose.material.icons.outlined.Bluetooth
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.FlashlightOff
import androidx.compose.material.icons.outlined.FlashlightOn
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.Pause
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material.icons.outlined.SkipNext
import androidx.compose.material.icons.outlined.SkipPrevious
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material.icons.outlined.Wifi
import androidx.compose.material3.Icon
import com.spinelauncher.ui.theme.SpineText as Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.spinelauncher.LauncherUiState
import com.spinelauncher.data.AppEntry
import com.spinelauncher.data.CalendarEventGlance
import com.spinelauncher.data.CanvasMode
import com.spinelauncher.data.DockSlotTarget
import com.spinelauncher.data.FocusTask
import com.spinelauncher.data.IconShapeStyle
import com.spinelauncher.data.MonochromeIconCache
import com.spinelauncher.data.NowPlayingInfo
import com.spinelauncher.data.QuickActionType
import com.spinelauncher.data.SpineWidgetHostManager
import com.spinelauncher.data.WeatherGlance
import com.spinelauncher.ui.theme.LocalSpinePalette
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.max

/**
 * Dual Independently-Scrollable Bottom Canvas (Zero Duplicates!):
 * - Layer 1: Horizontally swipeable Info Card (Day Timeline ↔ Media Stage ↔ Focus Checklist ↔ Hourly Weather ↔ Native Android Widget).
 * - Layer 2: Seamless frosted horizontally scrollable Shortcut Dock (long-press any slot to replace with any tool or installed app).
 */
@Composable
fun SpineLeftCanvas(
    state: LauncherUiState,
    iconCache: MonochromeIconCache,
    widgetHostManager: SpineWidgetHostManager,
    onCycleCanvasMode: (Int) -> Unit,
    onOpenCalendarEvent: (Long?) -> Unit,
    onOpenMusicFallback: () -> Unit,
    onOpenQuickNoteEditor: () -> Unit,
    onExecuteQuickAction: (QuickActionType) -> Unit,
    onExecuteDockSlot: (DockSlotTarget) -> Unit,
    onCustomizeDockSlot: (String) -> Unit,
    onResetTimer: () -> Unit,
    onToggleTask: (String) -> Unit,
    onDeleteTask: (String) -> Unit,
    onOpenAddTaskDialog: () -> Unit,
    onMediaPlayPause: () -> Unit,
    onMediaSkipNext: () -> Unit,
    onMediaSkipPrev: () -> Unit,
    onOpenPackage: (String) -> Unit,
    onRefreshWeatherOrSettings: () -> Unit,
    onPickWidget: () -> Unit,
    onClearWidget: () -> Unit,
    modifier: Modifier = Modifier
) {
    val mode = state.prefs.canvasMode
    val palette = LocalSpinePalette.current
    val haptic = LocalHapticFeedback.current

    var dragAccum by remember { mutableFloatStateOf(0f) }
    var swiped by remember { mutableStateOf(false) }
    var slideDir by remember { mutableIntStateOf(1) }

    val activePages = listOf(
        CanvasMode.TIMELINE,
        CanvasMode.MEDIA,
        CanvasMode.FOCUS,
        CanvasMode.WEATHER,
        CanvasMode.WIDGET
    )
    val pageIdx = activePages.indexOf(mode).coerceAtLeast(0)

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.Bottom
    ) {
        // LAYER 1: Horizontally Swipeable Info Canvas Card (hidden only in CLEAN mode)
        if (mode != CanvasMode.CLEAN) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .pointerInput(mode) {
                        detectHorizontalDragGestures(
                            onDragStart = {
                                dragAccum = 0f
                                swiped = false
                            },
                            onDragEnd = {
                                dragAccum = 0f
                                swiped = false
                            },
                            onDragCancel = {
                                dragAccum = 0f
                                swiped = false
                            },
                            onHorizontalDrag = { change, amount ->
                                dragAccum += amount
                                if (!swiped) {
                                    if (dragAccum < -40f) {
                                        change.consume()
                                        swiped = true
                                        slideDir = 1
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onCycleCanvasMode(1)
                                    } else if (dragAccum > 40f) {
                                        change.consume()
                                        swiped = true
                                        slideDir = -1
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onCycleCanvasMode(-1)
                                    }
                                }
                            }
                        )
                    }
            ) {
                AnimatedContent(
                    targetState = mode,
                    transitionSpec = {
                        val enterOffset = if (slideDir >= 0) 56 else -56
                        val exitOffset = if (slideDir >= 0) -56 else 56
                        (fadeIn(tween(210)) + slideInHorizontally(tween(250)) { enterOffset }) togetherWith
                            (fadeOut(tween(140)) + slideOutHorizontally(tween(190)) { exitOffset })
                    },
                    label = "infoCanvasSwipe"
                ) { targetMode ->
                    when (targetMode) {
                        CanvasMode.TIMELINE -> QuietDayTimelineCard(
                            events = state.upcomingEvents,
                            savedQuickNote = state.prefs.quickNote,
                            onOpenCalendarEvent = onOpenCalendarEvent,
                            onOpenQuickNoteEditor = onOpenQuickNoteEditor
                        )
                        CanvasMode.MEDIA -> ExpandedMediaCard(
                            nowPlaying = state.nowPlaying,
                            onMediaPlayPause = onMediaPlayPause,
                            onMediaSkipNext = onMediaSkipNext,
                            onMediaSkipPrev = onMediaSkipPrev,
                            onOpenPackage = onOpenPackage,
                            onOpenMusicFallback = onOpenMusicFallback
                        )
                        CanvasMode.FOCUS -> FocusChecklistCard(
                            tasks = state.prefs.focusTasks,
                            onToggleTask = onToggleTask,
                            onDeleteTask = onDeleteTask,
                            onOpenAddTaskDialog = onOpenAddTaskDialog
                        )
                        CanvasMode.WEATHER -> HourlyWeatherCard(
                            weather = state.weather,
                            batteryPercent = state.clockBattery.batteryPercent,
                            onRefreshWeatherOrSettings = onRefreshWeatherOrSettings
                        )
                        CanvasMode.WIDGET -> AndroidWidgetCanvasCard(
                            widgetId = state.prefs.canvasWidgetId,
                            widgetHeightDp = state.prefs.canvasWidgetHeightDp,
                            widgetHostManager = widgetHostManager,
                            onPickWidget = onPickWidget,
                            onClearWidget = onClearWidget
                        )
                        CanvasMode.CLEAN -> Unit
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Subtle swipe-only page indicators for Layer 1
                Row(
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(start = 6.dp)
                ) {
                    for (i in activePages.indices) {
                        Box(
                            modifier = Modifier
                                .height(4.dp)
                                .width(if (i == pageIdx) 14.dp else 5.dp)
                                .clip(CircleShape)
                                .background(if (i == pageIdx) palette.accent else palette.inkFaint)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
        }

        // LAYER 2: Seamless Frosted Horizontally Scrollable Shortcut Dock (long-press any slot to customize!)
        if (state.prefs.enabledQuickActions.isNotEmpty()) {
            ScrollableQuickActionsStrip(
                state = state,
                iconCache = iconCache,
                onExecuteDockSlot = onExecuteDockSlot,
                onCustomizeDockSlot = onCustomizeDockSlot
            )
        }
    }
}

@Composable
private fun QuietDayTimelineCard(
    events: List<CalendarEventGlance>,
    savedQuickNote: String,
    onOpenCalendarEvent: (Long?) -> Unit,
    onOpenQuickNoteEditor: () -> Unit
) {
    val palette = LocalSpinePalette.current
    val timeFmt = remember { SimpleDateFormat("h:mm a", Locale.getDefault()) }
    val cardShape = RoundedCornerShape(22.dp)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(8.dp, cardShape, ambientColor = palette.glassDropHalo, spotColor = palette.glassDropHalo)
            .clip(cardShape)
            .background(palette.glassCard.copy(alpha = if (palette.isLight) 0.88f else 0.74f))
            .border(0.9.dp, palette.glassBorder, cardShape)
            .padding(14.dp)
    ) {
        // Primary Day Timeline area
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .clickable { onOpenCalendarEvent(events.firstOrNull()?.startTimeMillis) }
        ) {
            Text(
                text = "DAY TIMELINE",
                color = palette.accent,
                fontSize = 10.sp,
                letterSpacing = 1.4.sp,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(5.dp))

            if (events.isEmpty()) {
                Text(
                    text = "Clear schedule",
                    color = palette.ink,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Tap to open Calendar",
                    color = palette.inkMuted,
                    fontSize = 11.5.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            } else {
                val primary = events.first()
                val mins = max(0L, (primary.startTimeMillis - System.currentTimeMillis()) / 60_000L)
                val subtitle = buildString {
                    append(timeFmt.format(Date(primary.startTimeMillis)))
                    if (mins in 1..59) append(" · in ${mins}m")
                    if (!primary.location.isNullOrBlank()) append("  •  ${primary.location}")
                }
                Text(
                    text = primary.title,
                    color = palette.ink,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    color = palette.inkMuted,
                    fontSize = 11.5.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                val second = events.getOrNull(1)
                if (second != null) {
                    Spacer(modifier = Modifier.height(5.dp))
                    Text(
                        text = "${timeFmt.format(Date(second.startTimeMillis))}  •  ${second.title}",
                        color = palette.inkMuted.copy(alpha = 0.85f),
                        fontSize = 11.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        // Hairline divider + inline Quick Note row (matches Slide 2 Spine Rail card)
        Spacer(modifier = Modifier.height(10.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(0.75.dp)
                .background(palette.divider)
        )
        Spacer(modifier = Modifier.height(9.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .clickable(onClick = onOpenQuickNoteEditor)
                .padding(vertical = 1.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.Edit,
                contentDescription = "Quick Note",
                tint = if (savedQuickNote.isNotBlank()) palette.accent else palette.inkMuted,
                modifier = Modifier.size(13.dp)
            )
            Spacer(modifier = Modifier.width(7.dp))
            Text(
                text = savedQuickNote.ifBlank { "Add a quick note…" },
                color = if (savedQuickNote.isNotBlank()) palette.ink else palette.inkMuted,
                fontSize = 12.sp,
                fontWeight = if (savedQuickNote.isNotBlank()) FontWeight.Medium else FontWeight.Normal,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun ExpandedMediaCard(
    nowPlaying: NowPlayingInfo?,
    onMediaPlayPause: () -> Unit,
    onMediaSkipNext: () -> Unit,
    onMediaSkipPrev: () -> Unit,
    onOpenPackage: (String) -> Unit,
    onOpenMusicFallback: () -> Unit
) {
    val palette = LocalSpinePalette.current
    val haptic = LocalHapticFeedback.current
    val cardShape = RoundedCornerShape(22.dp)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(8.dp, cardShape, ambientColor = palette.glassDropHalo, spotColor = palette.glassDropHalo)
            .clip(cardShape)
            .background(palette.glassCard.copy(alpha = if (palette.isLight) 0.88f else 0.74f))
            .border(0.9.dp, palette.glassBorder, cardShape)
            .clickable {
                val pkg = nowPlaying?.packageName
                if (pkg != null) onOpenPackage(pkg) else onOpenMusicFallback()
            }
            .padding(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            val artShape = RoundedCornerShape(12.dp)
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(artShape)
                    .background(palette.glassSurface)
                    .border(0.75.dp, palette.glassBorder, artShape),
                contentAlignment = Alignment.Center
            ) {
                val art = nowPlaying?.albumArt?.takeIf { !it.isRecycled }
                if (art != null) {
                    Image(
                        bitmap = art.asImageBitmap(),
                        contentDescription = "Album art",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Icon(Icons.Outlined.GraphicEq, "Media", tint = palette.accent, modifier = Modifier.size(18.dp))
                }
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = nowPlaying?.title ?: "Media Stage",
                    color = palette.ink,
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = nowPlaying?.artist?.ifBlank { "Now Playing" } ?: "Tap to open music",
                    color = palette.inkMuted,
                    fontSize = 11.5.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        if (nowPlaying != null) {
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onMediaSkipPrev()
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Outlined.SkipPrevious, "Previous", tint = palette.ink, modifier = Modifier.size(20.dp))
                }
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(palette.accentContainer)
                        .clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onMediaPlayPause()
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        if (nowPlaying.isPlaying) Icons.Outlined.Pause else Icons.Outlined.PlayArrow,
                        "Play Pause",
                        tint = palette.onAccentContainer,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onMediaSkipNext()
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Outlined.SkipNext, "Next", tint = palette.ink, modifier = Modifier.size(20.dp))
                }
            }
        }
    }
}

@Composable
private fun FocusChecklistCard(
    tasks: List<FocusTask>,
    onToggleTask: (String) -> Unit,
    onDeleteTask: (String) -> Unit,
    onOpenAddTaskDialog: () -> Unit
) {
    val palette = LocalSpinePalette.current
    val haptic = LocalHapticFeedback.current
    val cardShape = RoundedCornerShape(22.dp)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(8.dp, cardShape, ambientColor = palette.glassDropHalo, spotColor = palette.glassDropHalo)
            .clip(cardShape)
            .background(palette.glassCard.copy(alpha = if (palette.isLight) 0.88f else 0.74f))
            .border(0.9.dp, palette.glassBorder, cardShape)
            .padding(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "TODAY'S FOCUS",
                color = palette.accent,
                fontSize = 10.sp,
                letterSpacing = 1.4.sp,
                fontWeight = FontWeight.SemiBold
            )
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(palette.accentContainer)
                    .clickable(onClick = onOpenAddTaskDialog),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Outlined.Add, "Add Focus Task", tint = palette.onAccentContainer, modifier = Modifier.size(15.dp))
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        if (tasks.isEmpty()) {
            Text(
                text = "Tap + to pin your top focus tasks",
                color = palette.inkMuted,
                fontSize = 12.sp,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onOpenAddTaskDialog)
                    .padding(vertical = 4.dp)
            )
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                tasks.take(4).forEach { task ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onToggleTask(task.id)
                            }
                            .padding(vertical = 2.dp)
                    ) {
                        Icon(
                            imageVector = if (task.done) Icons.Outlined.Check else Icons.Outlined.RadioButtonUnchecked,
                            contentDescription = if (task.done) "Done" else "Pending",
                            tint = if (task.done) palette.inkMuted else palette.ink,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = task.text,
                            color = if (task.done) palette.inkMuted else palette.ink,
                            fontSize = 12.5.sp,
                            textDecoration = if (task.done) TextDecoration.LineThrough else TextDecoration.None,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        if (task.done) {
                            Icon(
                                imageVector = Icons.Outlined.Close,
                                contentDescription = "Remove",
                                tint = palette.inkMuted,
                                modifier = Modifier
                                    .size(15.dp)
                                    .clickable { onDeleteTask(task.id) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HourlyWeatherCard(
    weather: WeatherGlance?,
    batteryPercent: Int,
    onRefreshWeatherOrSettings: () -> Unit
) {
    val palette = LocalSpinePalette.current
    val cardShape = RoundedCornerShape(22.dp)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(8.dp, cardShape, ambientColor = palette.glassDropHalo, spotColor = palette.glassDropHalo)
            .clip(cardShape)
            .background(palette.glassCard.copy(alpha = if (palette.isLight) 0.88f else 0.74f))
            .border(0.9.dp, palette.glassBorder, cardShape)
            .clickable(onClick = onRefreshWeatherOrSettings)
            .padding(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "NEXT 6 HOURS",
                    color = palette.accent,
                    fontSize = 10.sp,
                    letterSpacing = 1.4.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = if (weather != null)
                        "${weather.tempDisplay}${weather.unitSymbol} ${weather.condition}"
                    else
                        "Tap to set weather",
                    color = palette.ink,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            val dayFraction = remember(batteryPercent) { (batteryPercent / 100f).coerceIn(0.05f, 1f) }
            Box(modifier = Modifier.size(38.dp), contentAlignment = Alignment.Center) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val stroke = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                    drawArc(color = palette.divider, startAngle = -90f, sweepAngle = 360f, useCenter = false, style = stroke)
                    drawArc(color = palette.accent, startAngle = -90f, sweepAngle = 360f * dayFraction, useCenter = false, style = stroke)
                }
                Text("$batteryPercent%", color = palette.ink, fontSize = 9.sp, fontWeight = FontWeight.SemiBold)
            }
        }

        val points = weather?.hourlyPoints.orEmpty()
        if (points.size >= 2) {
            Spacer(modifier = Modifier.height(10.dp))
            Canvas(modifier = Modifier.fillMaxWidth().height(34.dp)) {
                val minT = points.minOf { it.tempDisplay }
                val maxT = points.maxOf { it.tempDisplay }
                val span = (maxT - minT).coerceAtLeast(1)
                val coords = points.mapIndexed { idx, pt ->
                    val x = (idx.toFloat() / (points.size - 1)) * (size.width - 16f) + 8f
                    val normY = (pt.tempDisplay - minT).toFloat() / span.toFloat()
                    val y = size.height - 6f - normY * (size.height - 12f)
                    Offset(x, y)
                }
                val path = Path().apply {
                    moveTo(coords.first().x, coords.first().y)
                    for (i in 1 until coords.size) {
                        val prev = coords[i - 1]
                        val curr = coords[i]
                        val midX = (prev.x + curr.x) / 2f
                        cubicTo(midX, prev.y, midX, curr.y, curr.x, curr.y)
                    }
                }
                drawPath(path = path, color = palette.accent, style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round))
                coords.forEachIndexed { idx, c ->
                    drawCircle(
                        color = if (idx == 0) palette.accent else palette.inkMuted,
                        radius = if (idx == 0) 3.5.dp.toPx() else 2.5.dp.toPx(),
                        center = c
                    )
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                points.forEach { pt ->
                    Text("${pt.hourLabel} ${pt.tempDisplay}°", color = palette.inkMuted, fontSize = 10.sp)
                }
            }
        } else {
            Spacer(modifier = Modifier.height(6.dp))
            Text("Set city or location in Settings for hourly curve", color = palette.inkMuted, fontSize = 11.sp)
        }
    }
}

@Composable
private fun AndroidWidgetCanvasCard(
    widgetId: Int,
    widgetHeightDp: Float,
    widgetHostManager: SpineWidgetHostManager,
    onPickWidget: () -> Unit,
    onClearWidget: () -> Unit
) {
    val palette = LocalSpinePalette.current
    val cardShape = RoundedCornerShape(22.dp)
    val providerInfo = remember(widgetId) { widgetHostManager.getProviderInfo(widgetId) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(8.dp, cardShape, ambientColor = palette.glassDropHalo, spotColor = palette.glassDropHalo)
            .clip(cardShape)
            .background(palette.glassCard.copy(alpha = if (palette.isLight) 0.88f else 0.74f))
            .border(0.9.dp, palette.glassBorder, cardShape)
            .padding(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "ANDROID WIDGET",
                color = palette.accent,
                fontSize = 10.sp,
                letterSpacing = 1.4.sp,
                fontWeight = FontWeight.SemiBold
            )
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = if (providerInfo != null) "Swap" else "Pick",
                    color = palette.ink,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.clickable(onClick = onPickWidget)
                )
                if (providerInfo != null) {
                    Icon(
                        imageVector = Icons.Outlined.Close,
                        contentDescription = "Remove Widget",
                        tint = palette.inkMuted,
                        modifier = Modifier
                            .size(15.dp)
                            .clickable(onClick = onClearWidget)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        if (widgetId > 0 && providerInfo != null) {
            val hostContainerShape = RoundedCornerShape(14.dp)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(widgetHeightDp.dp)
                    .clip(hostContainerShape)
            ) {
                androidx.compose.runtime.key(widgetId) {
                    AndroidView(
                        factory = { ctx ->
                            widgetHostManager.createHostView(ctx, widgetId)
                                ?: android.widget.FrameLayout(ctx)
                        },
                        update = { view ->
                            if (view is android.appwidget.AppWidgetHostView) {
                                runCatching {
                                    view.updateAppWidgetSize(
                                        android.os.Bundle(),
                                        listOf(android.util.SizeF(230f, widgetHeightDp))
                                    )
                                }
                            }
                        },
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(palette.glassSurface)
                    .border(0.75.dp, palette.glassBorder, RoundedCornerShape(14.dp))
                    .clickable(onClick = onPickWidget)
                    .padding(horizontal = 14.dp, vertical = 18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(Icons.Outlined.Add, "Add Widget", tint = palette.accent, modifier = Modifier.size(22.dp))
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Tap to host any Android widget",
                    color = palette.ink,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Medium
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Keep, Calendar, Galaxy Battery, Spotify & more",
                    color = palette.inkMuted,
                    fontSize = 11.sp
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ScrollableQuickActionsStrip(
    state: LauncherUiState,
    iconCache: MonochromeIconCache,
    onExecuteDockSlot: (DockSlotTarget) -> Unit,
    onCustomizeDockSlot: (String) -> Unit
) {
    val palette = LocalSpinePalette.current
    val haptic = LocalHapticFeedback.current
    val prefs = state.prefs
    val dockShape = RoundedCornerShape(22.dp)
    val itemShape = RoundedCornerShape(15.dp)
    val appsById = remember(state.allApps) { state.allApps.associateBy { it.id } }
    val orderedActions = remember(prefs.enabledQuickActions) {
        val preferred = listOf(
            QuickActionType.TIMER,
            QuickActionType.TORCH,
            QuickActionType.WIFI,
            QuickActionType.CAMERA
        ).filter { it in prefs.enabledQuickActions }
        preferred + prefs.enabledQuickActions.filter { it !in preferred }
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(8.dp, dockShape, ambientColor = palette.glassDropHalo, spotColor = palette.glassDropHalo)
            .clip(dockShape)
            .background(palette.glassCard.copy(alpha = if (palette.isLight) 0.88f else 0.74f))
            .border(0.9.dp, palette.glassBorder, dockShape)
            .padding(vertical = 6.dp)
    ) {
        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
                .drawWithContent {
                    drawContent()
                    val fadePx = 14.dp.toPx().coerceAtMost(size.width * 0.12f)
                    if (size.width > 0f && fadePx > 0f) {
                        drawRect(
                            brush = Brush.horizontalGradient(
                                0f to Color.Transparent,
                                (fadePx / size.width) to Color.Black,
                                (1f - fadePx / size.width) to Color.Black,
                                1f to Color.Transparent
                            ),
                            blendMode = BlendMode.DstIn
                        )
                    }
                },
            contentPadding = PaddingValues(horizontal = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            itemsIndexed(orderedActions, key = { idx, a -> "spine_dock_${idx}_${a.name}" }) { idx, defaultAction ->
                val slotKey = "dock_$idx"
                val target = DockSlotTarget.decode(prefs.customDockSlots[slotKey])
                    ?: DockSlotTarget.Action(defaultAction)
                val customApp = (target as? DockSlotTarget.App)?.let { appsById[it.appId] }

                if (customApp != null) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier
                            .width(68.dp)
                            .clip(itemShape)
                            .background(palette.glassSurface.copy(alpha = if (palette.isLight) 0.82f else 0.56f))
                            .border(0.75.dp, palette.glassBorder, itemShape)
                            .combinedClickable(
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onExecuteDockSlot(target)
                                },
                                onLongClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    onCustomizeDockSlot(slotKey)
                                }
                            )
                            .padding(vertical = 8.dp, horizontal = 6.dp)
                    ) {
                        MonochromeGlassIcon(
                            app = customApp,
                            iconCache = iconCache,
                            size = 20.dp,
                            cornerRadius = 6.dp,
                            shapeStyle = IconShapeStyle.SQUIRCLE,
                            colorStyle = prefs.iconColorStyle,
                            renderStyle = prefs.iconRenderStyle,
                            iconPackPackage = prefs.iconPackPackage,
                            useBespokeVectors = prefs.useBespokeVectors,
                            railSide = prefs.railSide,
                            onClick = { onExecuteDockSlot(target) },
                            onLongClick = { onCustomizeDockSlot(slotKey) }
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = customApp.label,
                            color = palette.ink,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                } else {
                    val action = (target as? DockSlotTarget.Action)?.action ?: defaultAction
                    val isActive = when (action) {
                        QuickActionType.TORCH -> state.isTorchOn
                        QuickActionType.TIMER -> state.isTimerRunning
                        QuickActionType.NOTE -> prefs.quickNote.isNotBlank()
                        QuickActionType.DND -> state.deviceEcosystem.isDndActive
                        else -> false
                    }
                    val labelText = when (action) {
                        QuickActionType.TIMER -> {
                            if (state.isTimerRunning || state.timerSecondsRemaining != 15 * 60) {
                                val m = state.timerSecondsRemaining / 60
                                val s = state.timerSecondsRemaining % 60
                                String.format(Locale.US, "%d:%02d", m, s)
                            } else "Timer"
                        }
                        QuickActionType.TORCH -> if (state.isTorchOn) "Torch On" else "Torch"
                        else -> action.label
                    }
                    val icon: ImageVector = when (action) {
                        QuickActionType.NOTE -> Icons.Outlined.Edit
                        QuickActionType.TIMER -> Icons.Outlined.Timer
                        QuickActionType.TORCH -> if (state.isTorchOn) Icons.Outlined.FlashlightOn else Icons.Outlined.FlashlightOff
                        QuickActionType.VOLUME -> Icons.AutoMirrored.Outlined.VolumeUp
                        QuickActionType.WIFI -> Icons.Outlined.Wifi
                        QuickActionType.BLUETOOTH -> Icons.Outlined.Bluetooth
                        QuickActionType.ALARMS -> Icons.Outlined.Alarm
                        QuickActionType.CAMERA -> Icons.Outlined.PhotoCamera
                        QuickActionType.DND -> Icons.Outlined.Bedtime
                        QuickActionType.VOICE_NOTE -> Icons.Outlined.GraphicEq
                        QuickActionType.SCREENSHOT -> Icons.Outlined.Crop
                    }

                    val highlighted = (action == QuickActionType.TORCH && state.isTorchOn) ||
                        (action == QuickActionType.TIMER && state.isTimerRunning) ||
                        (action == QuickActionType.DND && state.deviceEcosystem.isDndActive)
                    val bgColor = when {
                        highlighted -> palette.accentContainer
                        isActive -> palette.glassCard
                        else -> palette.glassSurface.copy(alpha = if (palette.isLight) 0.80f else 0.56f)
                    }
                    val fgColor = if (highlighted) palette.onAccentContainer else palette.ink
                    val borderColor = when {
                        highlighted -> palette.accent.copy(alpha = 0.50f)
                        isActive -> palette.glassActiveBorder
                        else -> palette.glassBorder
                    }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier
                            .width(68.dp)
                            .clip(itemShape)
                            .background(bgColor)
                            .border(width = if (highlighted) 1.dp else 0.75.dp, color = borderColor, shape = itemShape)
                            .combinedClickable(
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onExecuteDockSlot(target)
                                },
                                onLongClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    onCustomizeDockSlot(slotKey)
                                }
                            )
                            .padding(vertical = 8.dp, horizontal = 6.dp)
                    ) {
                        Icon(icon, labelText, tint = fgColor, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = labelText,
                            color = fgColor,
                            fontSize = 10.5.sp,
                            fontWeight = if (highlighted) FontWeight.SemiBold else FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

/**
 * Crisp inline frosted modal used for editing the Home Quick Note or adding a new Focus Task.
 */
@Composable
fun InlineTextPromptOverlay(
    title: String,
    placeholder: String,
    initialValue: String,
    onSave: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val palette = LocalSpinePalette.current
    var text by remember(initialValue) { mutableStateOf(initialValue) }
    val shape = RoundedCornerShape(22.dp)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.drawerScrim)
            .clickable(onClick = onDismiss)
            .imePadding()
            .padding(horizontal = 24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(shape)
                .background(palette.glassCard)
                .border(1.dp, palette.glassBorder, shape)
                .clickable(enabled = false) {}
                .padding(18.dp)
        ) {
            Text(text = title, color = palette.ink, fontSize = 15.sp, fontWeight = FontWeight.Medium)
            Spacer(modifier = Modifier.height(12.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(palette.glassSurface)
                    .border(1.dp, palette.glassBorder, RoundedCornerShape(14.dp))
                    .padding(horizontal = 14.dp, vertical = 12.dp)
            ) {
                if (text.isEmpty()) {
                    Text(text = placeholder, color = palette.inkMuted, fontSize = 14.sp)
                }
                BasicTextField(
                    value = text,
                    onValueChange = { text = it },
                    textStyle = TextStyle(color = palette.ink, fontSize = 14.sp),
                    cursorBrush = SolidColor(palette.ink),
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            Spacer(modifier = Modifier.height(14.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(onClick = onDismiss)
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Text("Cancel", color = palette.inkMuted, fontSize = 13.sp)
                }
                Spacer(modifier = Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(palette.accentContainer)
                        .border(0.9.dp, palette.accent.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                        .clickable { onSave(text) }
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Text("Save", color = palette.onAccentContainer, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}
