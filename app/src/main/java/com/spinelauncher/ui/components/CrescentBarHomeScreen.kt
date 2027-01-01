package com.spinelauncher.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Hub
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material.icons.outlined.Pause
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Smartphone
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material3.Icon
import com.spinelauncher.ui.theme.SpineText as Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.spinelauncher.LauncherUiState
import com.spinelauncher.data.CenterHubFace
import com.spinelauncher.data.ExpressiveHomeWidget
import com.spinelauncher.data.MonochromeIconCache
import com.spinelauncher.data.QuickActionType
import com.spinelauncher.data.SpineWidgetHostManager
import com.spinelauncher.ui.theme.LocalSpinePalette
import kotlin.math.roundToInt

/**
 * Crescent Bar Home Layout (Mockup #4):
 * - Ultra-clean top-left Spine emblem + minimal bold clock & date/weather header
 * - Massive wide-open glass canvas (~75% of screen) for wallpapers, Expressive/Android widgets,
 *   and effortless one-handed use of the Radial Thumb Edge Wheel
 * - Sleek single-arc floating frosted Crescent Bar hovering above the bottom gesture bar:
 *   3 circular app orbs on the left wing + elevated glowing Center Spine Orb + 3 circular app orbs on the right wing
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun CrescentBarHomeScreen(
    state: LauncherUiState,
    iconCache: MonochromeIconCache,
    widgetHostManager: SpineWidgetHostManager,
    callbacks: ThumbArcCallbacks,
    modifier: Modifier = Modifier
) {
    val palette = LocalSpinePalette.current
    val haptic = LocalHapticFeedback.current
    val context = LocalContext.current
    val prefs = state.prefs
    val navBottomDp = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    var verticalDragAccum by remember { mutableFloatStateOf(0f) }
    var verticalGestureFired by remember { mutableStateOf(false) }
    var feedPullProgress by remember { mutableFloatStateOf(0f) }

    Box(modifier = modifier.fillMaxSize()) {
        if (prefs.wallpaperVignette && prefs.useSystemWallpaper) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Black.copy(alpha = if (state.isLightMode) 0.08f else 0.22f),
                                Color.Transparent,
                                Color.Black.copy(alpha = if (state.isLightMode) 0.12f else 0.34f)
                            )
                        )
                    )
            )
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .pointerInput(prefs.doubleTapToSleep) {
                    detectTapGestures(
                        onDoubleTap = {
                            if (prefs.doubleTapToSleep) {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                callbacks.onDoubleTapSleep()
                            }
                        },
                        onLongPress = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            callbacks.onOpenSettings()
                        }
                    )
                }
                .pointerInput(prefs.swipeDownForShade) {
                    detectVerticalDragGestures(
                        onDragStart = { verticalDragAccum = 0f; verticalGestureFired = false },
                        onDragEnd = { verticalDragAccum = 0f; verticalGestureFired = false },
                        onDragCancel = { verticalDragAccum = 0f; verticalGestureFired = false },
                        onVerticalDrag = { _, dragAmount ->
                            verticalDragAccum += dragAmount
                            if (!verticalGestureFired) {
                                if (verticalDragAccum < -42f) {
                                    verticalGestureFired = true
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    callbacks.onOpenDrawer()
                                } else if (verticalDragAccum > 46f && prefs.swipeDownForShade) {
                                    verticalGestureFired = true
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    callbacks.onExpandShade()
                                }
                            }
                        }
                    )
                }
                .pointerInput(prefs.swipeRightForGoogleFeed) {
                    val thresholdPx = 150.dp.toPx()
                    var rawDragX = 0f
                    detectHorizontalDragGestures(
                        onDragStart = { rawDragX = 0f; feedPullProgress = 0f },
                        onDragEnd = {
                            val go = prefs.swipeRightForGoogleFeed && feedPullProgress >= 0.85f
                            rawDragX = 0f; feedPullProgress = 0f
                            if (go) callbacks.onOpenGoogleFeed()
                        },
                        onDragCancel = { rawDragX = 0f; feedPullProgress = 0f },
                        onHorizontalDrag = { _, dragAmount ->
                            if (!prefs.swipeRightForGoogleFeed) return@detectHorizontalDragGestures
                            rawDragX = (rawDragX + dragAmount).coerceAtLeast(0f)
                            feedPullProgress = (rawDragX / thresholdPx).coerceIn(0f, 1.1f)
                        }
                    )
                }
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                val clockShadow = remember(state.isLightMode) { com.spinelauncher.ui.theme.adaptiveTextShadow(state.isLightMode, strong = true) }
                val headerShadow = remember(state.isLightMode) { com.spinelauncher.ui.theme.adaptiveTextShadow(state.isLightMode, strong = false) }
                val neonCyan = if (state.isLightMode) Color(0xFF0E9F8B) else Color(0xFF5EEAD4)

                // Top Header matching Mockup #4: Left Luminous Spine Node Emblem + Bold Clock & Date | Right Utility Pills
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 20.dp, end = 18.dp, top = 12.dp)
                ) {
                    // Minimal Spine Emblem + Bold Time + Date/Weather
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .weight(1f)
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                callbacks.onExecuteQuickAction(QuickActionType.ALARMS)
                            }
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.radialGradient(
                                        if (state.isLightMode) listOf(Color(0x90FFFFFF), Color(0x55D2ECE6))
                                        else listOf(neonCyan.copy(alpha = 0.22f), Color(0x660B1817))
                                    )
                                )
                                .border(1.dp, neonCyan.copy(alpha = if (state.isLightMode) 0.55f else 0.52f), CircleShape)
                        ) {
                            SpineNodeEmblemCanvas(
                                color = neonCyan,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = state.clockBattery.timeText,
                                color = palette.ink,
                                fontSize = 26.sp,
                                fontWeight = FontWeight.SemiBold,
                                style = TextStyle(shadow = clockShadow),
                                maxLines = 1
                            )
                            val w = state.weather
                            val sub = if (w != null) "${state.clockBattery.dateText} • ${w.tempDisplay}° ${w.condition}" else state.clockBattery.dateText
                            Text(
                                text = sub,
                                color = palette.inkMuted,
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Medium,
                                style = TextStyle(shadow = headerShadow),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.clickable {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    callbacks.onRefreshWeatherOrSettings()
                                }
                            )
                        }
                    }

                    // Compact Right Controls (G / Alerts / Settings)
                    Row(horizontalArrangement = Arrangement.spacedBy(7.dp), verticalAlignment = Alignment.CenterVertically) {
                        if (prefs.swipeRightForGoogleFeed && state.isGoogleAppInstalled) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(CircleShape)
                                    .background(palette.glassCard.copy(alpha = if (state.isLightMode) 0.72f else 0.48f))
                                    .border(0.85.dp, palette.glassBorder, CircleShape)
                                    .clickable {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        callbacks.onOpenGoogleFeed()
                                    }
                            ) {
                                Text("G", color = palette.ink, fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                        if (state.activeAlerts.isNotEmpty()) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .height(30.dp)
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(palette.glassCard.copy(alpha = if (state.isLightMode) 0.72f else 0.48f))
                                    .border(0.85.dp, palette.glassBorder, RoundedCornerShape(999.dp))
                                    .clickable {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        callbacks.onOpenAlertDigest()
                                    }
                                    .padding(horizontal = 9.dp)
                            ) {
                                Icon(Icons.Outlined.NotificationsNone, contentDescription = "Alerts", tint = neonCyan, modifier = Modifier.size(13.dp))
                                Spacer(modifier = Modifier.width(3.dp))
                                Text("${state.activeAlerts.size}", color = palette.ink, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                        SettingsIconButton(
                            hasUpdate = state.updateCheckResult is com.spinelauncher.data.UpdateCheckResult.UpdateAvailable,
                            isLightMode = state.isLightMode,
                            onClick = callbacks.onOpenSettings
                        )
                    }
                }

                // Compact Living Ambient Pill & Optional Bespoke Hero Clock + Deck Pills
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth().padding(top = 10.dp)
                ) {
                    val resolvedClock = com.spinelauncher.data.ClockStyle.resolve(
                        prefs.clockStyle,
                        state.activeStudioWallpaper,
                        prefs.useSystemWallpaper,
                        state.wallpaperMood?.clockStyle
                    )
                    if (resolvedClock != com.spinelauncher.data.ClockStyle.CLASSIC) {
                        val w = state.weather
                        SpineBespokeClock(
                            style = resolvedClock,
                            timeText = state.clockBattery.timeText,
                            dateText = state.clockBattery.dateText,
                            weatherSummary = w?.let { "${it.tempDisplay}° ${it.condition}" },
                            batteryPercent = state.clockBattery.batteryPercent,
                            isLight = state.isLightMode,
                            clockSizeSp = prefs.clockSizeSp,
                            modifier = Modifier
                                .padding(top = 6.dp, bottom = 10.dp)
                                .clickable {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    callbacks.onExecuteQuickAction(QuickActionType.ALARMS)
                                }
                        )
                    }
                    LivingAmbientPill(
                        state = state,
                        onJumpToDomeFace = callbacks.onSelectCenterHubFace,
                        onOpenMusicAppOrPicker = callbacks.onOpenMusicAppOrPicker,
                        onOpenCalendarEvent = callbacks.onOpenCalendarEvent
                    )

                    if (!prefs.hideDeckBar) {
                        Spacer(modifier = Modifier.height(10.dp))
                        val barShape = RoundedCornerShape(999.dp)
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier
                                .fillMaxWidth(0.76f)
                                .clip(barShape)
                                .background(palette.glassCard.copy(alpha = if (state.isLightMode) 0.72f else 0.46f))
                                .border(0.8.dp, palette.glassBorder, barShape)
                                .padding(4.dp)
                        ) {
                            state.decks.forEachIndexed { idx, deck ->
                                val selected = idx == state.activeDeckIndex
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(barShape)
                                        .background(if (selected) palette.accentContainer else Color.Transparent)
                                        .combinedClickable(
                                            onClick = {
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                callbacks.onSelectDeck(idx)
                                            },
                                            onLongClick = {
                                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                callbacks.onEditDeckDirect(idx)
                                            }
                                        )
                                        .padding(vertical = 5.dp)
                                ) {
                                    Text(
                                        text = deck.name,
                                        color = if (selected) palette.onAccentContainer else palette.inkMuted,
                                        fontSize = 11.5.sp,
                                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    } else if (state.otherDeckAlerts.isNotEmpty()) {
                        OtherDeckAlertWhisperPill(
                            alerts = state.otherDeckAlerts,
                            onSelectDeck = callbacks.onSelectDeck,
                            modifier = Modifier.padding(top = 6.dp)
                        )
                    }
                }

                // Wide-Open Breathing Canvas for Wallpapers, Widgets & Radial Edge Wheel!
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 14.dp),
                    contentAlignment = Alignment.TopCenter
                ) {
                    if (prefs.expressiveWidget != ExpressiveHomeWidget.NONE) {
                        ExpressiveHomeWidgetHost(
                            widget = prefs.expressiveWidget,
                            state = state,
                            compact = false,
                            onOpenWeatherAppOrPicker = callbacks.onOpenWeatherAppOrPicker,
                            onOpenWeatherAppPicker = callbacks.onOpenWeatherAppPicker,
                            onOpenMusicAppOrPicker = callbacks.onOpenMusicAppOrPicker,
                            onOpenMusicAppPicker = callbacks.onOpenMusicAppPicker,
                            onMediaPlayPause = callbacks.onMediaPlayPause,
                            onMediaSkipNext = callbacks.onMediaSkipNext,
                            onMediaSkipPrev = callbacks.onMediaSkipPrev,
                            onOpenCalendarEvent = callbacks.onOpenCalendarEvent,
                            onOpenQuickNoteEditor = callbacks.onOpenQuickNoteEditor,
                            onToggleFocusTask = callbacks.onToggleFocusTask,
                            onOpenAddFocusTask = callbacks.onOpenAddFocusTask,
                            onOpenSettings = callbacks.onOpenSettings
                        )
                    } else if (prefs.canvasWidgetId > 0) {
                        val widgetShape = RoundedCornerShape(22.dp)
                        val hostView = remember(prefs.canvasWidgetId) {
                            widgetHostManager.createHostView(context, prefs.canvasWidgetId)
                        }
                        if (hostView != null) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(prefs.canvasWidgetHeightDp.coerceIn(110f, 220f).dp)
                                    .clip(widgetShape)
                                    .background(palette.glassCard)
                                    .border(1.dp, palette.glassBorder, widgetShape)
                                    .padding(6.dp)
                            ) {
                                AndroidView(factory = { hostView }, modifier = Modifier.fillMaxSize())
                            }
                        }
                    }
                }

                // Compact Single-Arc Floating Frosted Glass Crescent Bar (Mockup #4 pixel-accurate, zero orb squish!)
                CompactCrescentBarDock(
                    state = state,
                    iconCache = iconCache,
                    navBottomDp = navBottomDp,
                    callbacks = callbacks
                )
            }

            SharedSubTrayOverlay(
                state = state,
                iconCache = iconCache,
                callbacks = callbacks
            )
        }
    }
}

/**
 * Custom-drawn luminous Spine Node-Branch vector emblem matching Mockup #4's signature logo.
 */
@Composable
internal fun SpineNodeEmblemCanvas(
    color: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        if (w <= 0f || h <= 0f) return@Canvas

        // Signature S-spine node coordinates normalized to [0..1]
        val topNode = Offset(w * 0.56f, h * 0.14f)
        val upperLeft = Offset(w * 0.30f, h * 0.36f)
        val midRight = Offset(w * 0.72f, h * 0.50f)
        val lowerLeft = Offset(w * 0.30f, h * 0.68f)
        val botNode = Offset(w * 0.52f, h * 0.88f)

        val spinePath = Path().apply {
            moveTo(topNode.x, topNode.y)
            lineTo(upperLeft.x, upperLeft.y)
            lineTo(midRight.x, midRight.y)
            lineTo(lowerLeft.x, lowerLeft.y)
            lineTo(botNode.x, botNode.y)
        }
        val branchPath = Path().apply {
            moveTo(upperLeft.x, upperLeft.y)
            lineTo(w * 0.18f, h * 0.52f)
            moveTo(midRight.x, midRight.y)
            lineTo(w * 0.84f, h * 0.34f)
        }

        val strokeW = (w * 0.085f).coerceAtLeast(1.8f)
        // Soft luminous outer glow
        drawPath(spinePath, color.copy(alpha = 0.32f), style = Stroke(strokeW * 2.4f, cap = StrokeCap.Round, join = StrokeJoin.Round))
        drawPath(branchPath, color.copy(alpha = 0.25f), style = Stroke(strokeW * 2.0f, cap = StrokeCap.Round))
        // Crisp glowing core lines
        drawPath(spinePath, color, style = Stroke(strokeW, cap = StrokeCap.Round, join = StrokeJoin.Round))
        drawPath(branchPath, color.copy(alpha = 0.85f), style = Stroke(strokeW * 0.82f, cap = StrokeCap.Round))

        val nodeR = (w * 0.095f).coerceAtLeast(2.2f)
        val nodes = listOf(topNode, upperLeft, midRight, lowerLeft, botNode)
        for (pt in nodes) {
            drawCircle(color.copy(alpha = 0.34f), radius = nodeR * 1.65f, center = pt)
            drawCircle(color, radius = nodeR, center = pt)
            drawCircle(Color.White.copy(alpha = 0.78f), radius = nodeR * 0.42f, center = pt)
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun CompactCrescentBarDock(
    state: LauncherUiState,
    iconCache: MonochromeIconCache,
    navBottomDp: Dp,
    callbacks: ThumbArcCallbacks
) {
    val haptic = LocalHapticFeedback.current
    val prefs = state.prefs
    val apps = state.activeDeckApps.take(6)
    val leftApps = apps.take(3)
    val rightApps = apps.drop(3).take(3)
    val neonCyan = if (state.isLightMode) Color(0xFF0E9F8B) else Color(0xFF67F3DC)

    val pulse by rememberInfiniteTransition(label = "crescentGlow").animateFloat(
        initialValue = 0.34f,
        targetValue = 0.68f,
        animationSpec = infiniteRepeatable(tween(2600, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "crescentPulse"
    )

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = navBottomDp + 10.dp)
    ) {
        val wDp = maxWidth
        val barH = 104.dp
        val marginX = 14.dp
        val centerSize = 66.dp
        val cxDp = wDp / 2f

        // Exact symmetric wing geometry: guarantees ALL 6 orbs are 100% circular, equal-sized, never squished!
        val wingStart = marginX + 12.dp
        val wingEnd = cxDp - (centerSize / 2f) - 10.dp
        val wingWidth = (wingEnd - wingStart).coerceAtLeast(96.dp)
        val orbOuterSize = ((wingWidth.value - 8f) / 3f).coerceIn(34f, 44f).dp

        // Arc curve parameters shared between Canvas silhouette and orb placement
        val sideMidYDp = barH - 33.dp
        val archRiseDp = 15.dp

        var swipeX by remember { mutableFloatStateOf(0f) }
        var swipedX by remember { mutableStateOf(false) }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(barH)
                .pointerInput(state.activeDeckIndex) {
                    detectHorizontalDragGestures(
                        onDragStart = { swipeX = 0f; swipedX = false },
                        onDragEnd = { swipeX = 0f; swipedX = false },
                        onDragCancel = { swipeX = 0f; swipedX = false },
                        onHorizontalDrag = { change, amount ->
                            swipeX += amount
                            if (!swipedX && swipeX < -40f) {
                                change.consume(); swipedX = true
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                callbacks.onCycleDeck(1)
                            } else if (!swipedX && swipeX > 40f) {
                                change.consume(); swipedX = true
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                callbacks.onCycleDeck(-1)
                            }
                        }
                    )
                }
        ) {
            // Layer 1: Sculpted Translucent Frosted Crescent Bar + Luminous Cyan-Mint Crest Rim Glow (Mockup #4!)
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                if (w <= 0f || h <= 0f) return@Canvas

                val mX = marginX.toPx()
                val cx = w / 2f
                val capR = 25.dp.toPx()
                val leftCx = mX + capR
                val rightCx = w - mX - capR
                val sideMidY = sideMidYDp.toPx()
                val topCrestCtrlY = (sideMidY - capR) - (archRiseDp.toPx() * 2.15f)
                val botArchCtrlY = (sideMidY + capR) - (archRiseDp.toPx() * 1.95f)

                // Soft glowing cyan-mint aurora bloom radiating behind the center Spine orb
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(
                            neonCyan.copy(alpha = pulse * (if (state.isLightMode) 0.28f else 0.44f)),
                            Color.Transparent
                        ),
                        center = Offset(cx, 38.dp.toPx()),
                        radius = 78.dp.toPx()
                    ),
                    radius = 78.dp.toPx(),
                    center = Offset(cx, 38.dp.toPx())
                )

                val barPath = Path().apply {
                    moveTo(leftCx, sideMidY - capR)
                    quadraticTo(cx, topCrestCtrlY, rightCx, sideMidY - capR)
                    cubicTo(
                        rightCx + capR * 1.05f, sideMidY - capR,
                        rightCx + capR * 1.05f, sideMidY + capR,
                        rightCx, sideMidY + capR
                    )
                    quadraticTo(cx, botArchCtrlY, leftCx, sideMidY + capR)
                    cubicTo(
                        leftCx - capR * 1.05f, sideMidY + capR,
                        leftCx - capR * 1.05f, sideMidY - capR,
                        leftCx, sideMidY - capR
                    )
                    close()
                }

                // True translucent frosted glass crescent body (never flat opaque white!)
                drawPath(
                    path = barPath,
                    brush = Brush.verticalGradient(
                        if (state.isLightMode) {
                            listOf(Color(0x94F4FBF9), Color(0xB8D4E8E3))
                        } else {
                            listOf(Color(0x9E263D3A), Color(0xC2111F1E))
                        },
                        startY = topCrestCtrlY,
                        endY = h
                    )
                )

                // Signature glowing cyan-mint crest rim highlight along the top curve (Mockup #4!)
                val topRimPath = Path().apply {
                    moveTo(leftCx, sideMidY - capR)
                    quadraticTo(cx, topCrestCtrlY, rightCx, sideMidY - capR)
                }
                drawPath(
                    path = topRimPath,
                    brush = Brush.horizontalGradient(
                        listOf(
                            Color.Transparent,
                            neonCyan.copy(alpha = if (state.isLightMode) 0.35f else 0.50f),
                            neonCyan.copy(alpha = if (state.isLightMode) 0.55f else 0.80f),
                            neonCyan.copy(alpha = if (state.isLightMode) 0.35f else 0.50f),
                            Color.Transparent
                        )
                    ),
                    style = Stroke(width = 6.dp.toPx(), cap = StrokeCap.Round)
                )

                // Crisp specular glass outline around the entire floating crescent
                drawPath(
                    path = barPath,
                    brush = Brush.horizontalGradient(
                        listOf(
                            Color.White.copy(alpha = if (state.isLightMode) 0.65f else 0.22f),
                            neonCyan.copy(alpha = if (state.isLightMode) 0.85f else 0.88f),
                            Color.White.copy(alpha = if (state.isLightMode) 0.65f else 0.22f)
                        )
                    ),
                    style = Stroke(width = 1.25.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                )
            }

            // Layer 2: 6 Perfectly Circular, Symmetrically Spaced Frosted Glass App Orbs (Continuous Orbital Carousel!)
            val rotaryPool = remember(
                state.activeDeckApps,
                state.decks,
                state.activeDeckIndex,
                state.frequentApps,
                state.allApps,
                prefs.hiddenAppIds,
                prefs.rotaryAppArchEnabled
            ) {
                buildRotaryArchPool(state, enabled = prefs.rotaryAppArchEnabled, maxApps = 18)
            }
            val rotaryState = rememberRotaryArchState(resetKey = state.activeDeckIndex)
            AnimatedContent(
                targetState = state.activeDeckIndex to rotaryPool,
                transitionSpec = {
                    (fadeIn(tween(200)) + scaleIn(initialScale = 0.90f)) togetherWith
                        (fadeOut(tween(130)) + scaleOut(targetScale = 0.92f))
                },
                label = "crescentBarApps",
                modifier = Modifier.fillMaxSize()
            ) { (_, pool) ->
                val leftSpanStart = wingStart + orbOuterSize / 2f
                val leftSpanEnd = wingEnd - orbOuterSize / 2f
                val rightStart = cxDp + (centerSize / 2f) + 10.dp + orbOuterSize / 2f
                val rightEnd = wDp - marginX - 12.dp - orbOuterSize / 2f
                val barSpanStart = marginX + 25.dp
                val barSpanEnd = wDp - marginX - 25.dp
                val barSpan = (barSpanEnd - barSpanStart).value.coerceAtLeast(1f)

                val slotPoints = remember(leftSpanStart, leftSpanEnd, rightStart, rightEnd, barSpanStart, barSpan, sideMidYDp, archRiseDp) {
                    buildList(6) {
                        for (i in 0..2) {
                            val cxVal = (leftSpanStart + (leftSpanEnd - leftSpanStart) * (i / 2f)).value
                            val t = ((cxVal - barSpanStart.value) / barSpan).coerceIn(0f, 1f)
                            val cyVal = sideMidYDp.value - (archRiseDp.value * (4f * t * (1f - t))) + 1f
                            add(cxVal to cyVal)
                        }
                        for (i in 0..2) {
                            val cxVal = (rightStart + (rightEnd - rightStart) * (i / 2f)).value
                            val t = ((cxVal - barSpanStart.value) / barSpan).coerceIn(0f, 1f)
                            val cyVal = sideMidYDp.value - (archRiseDp.value * (4f * t * (1f - t))) + 1f
                            add(cxVal to cyVal)
                        }
                    }
                }
                val placements = RotaryArchMath.computePlacements(
                    poolSize = pool.size,
                    offset = if (prefs.rotaryAppArchEnabled) rotaryState.offset else 0f
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .rotaryArchDrag(
                            rotaryState = rotaryState,
                            enabled = prefs.rotaryAppArchEnabled,
                            poolSize = pool.size
                        )
                ) {
                    placements.forEach { placement ->
                        val app = pool[placement.poolIndex]
                        val (cxVal, cyVal) = RotaryArchMath.interpolateSlotPoint(slotPoints, placement.slotPos)
                        // Gently tuck behind the elevated center Spine emblem when crossing between slot 2 and 3
                        val centerProximity = (1f - kotlin.math.abs(placement.slotPos - 2.5f) / 0.55f).coerceIn(0f, 1f)
                        val effAlpha = (placement.alpha * (1f - centerProximity * 0.72f)).coerceIn(0f, 1f)
                        val effScale = (placement.scale * (1f - centerProximity * 0.24f)).coerceIn(0.6f, 1f)
                        CrescentGlassDockOrb(
                            app = app,
                            state = state,
                            iconCache = iconCache,
                            orbOuterSize = orbOuterSize,
                            orbCx = cxVal.dp,
                            orbCy = cyVal.dp,
                            orbAlpha = effAlpha,
                            orbScale = effScale,
                            callbacks = callbacks
                        )
                    }
                }
            }

            // Layer 3: Elevated Concentric Glowing Center Spine Hub Orb (Mockup #4 centerpiece!)
            var dragY by remember { mutableFloatStateOf(0f) }
            var swipedY by remember { mutableStateOf(false) }
            val face = prefs.centerHubFace
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .offset(y = 6.dp)
                    .size(centerSize)
                    .shadow(
                        elevation = 18.dp,
                        shape = CircleShape,
                        ambientColor = neonCyan.copy(alpha = 0.72f),
                        spotColor = neonCyan.copy(alpha = 0.72f)
                    )
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            if (state.isLightMode) listOf(Color(0xE8FFFFFF), Color(0xCCF0FAF8), Color(0xD8BDE8DF))
                            else listOf(Color(0xD82F5E58), Color(0xE616302D), Color(0xF00B1918))
                        )
                    )
                    .border(
                        width = 1.6.dp,
                        brush = Brush.verticalGradient(
                            listOf(
                                Color.White.copy(alpha = if (state.isLightMode) 0.95f else 0.72f),
                                neonCyan.copy(alpha = 0.92f)
                            )
                        ),
                        shape = CircleShape
                    )
                    .pointerInput(Unit) {
                        detectVerticalDragGestures(
                            onDragStart = { dragY = 0f; swipedY = false },
                            onDragEnd = { dragY = 0f; swipedY = false },
                            onDragCancel = { dragY = 0f; swipedY = false },
                            onVerticalDrag = { change, amount ->
                                dragY += amount
                                if (!swipedY && dragY < -20f) {
                                    change.consume(); swipedY = true
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    callbacks.onCycleCenterHubFace(1)
                                } else if (!swipedY && dragY > 20f) {
                                    change.consume(); swipedY = true
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    callbacks.onCycleCenterHubFace(-1)
                                }
                            }
                        )
                    }
                    .combinedClickable(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            when (face) {
                                CenterHubFace.PRIMARY -> callbacks.onOpenDrawer()
                                CenterHubFace.MEDIA -> {
                                    if (state.nowPlaying != null) callbacks.onMediaPlayPause()
                                    else callbacks.onOpenMusicAppOrPicker()
                                }
                                CenterHubFace.TIMER -> callbacks.onExecuteQuickAction(QuickActionType.TIMER)
                                CenterHubFace.WEATHER -> callbacks.onOpenWeatherAppOrPicker()
                                CenterHubFace.DEVICES -> callbacks.onRequestEcosystemPermissions()
                            }
                        },
                        onLongClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            when (face) {
                                CenterHubFace.MEDIA -> callbacks.onOpenMusicAppPicker()
                                CenterHubFace.TIMER -> callbacks.onResetTimer()
                                CenterHubFace.WEATHER -> callbacks.onOpenWeatherAppPicker()
                                else -> callbacks.onOpenDrawer()
                            }
                        }
                    )
            ) {
                val np = state.nowPlaying
                val safeArt = np?.albumArt?.takeIf { !it.isRecycled }
                val showMediaArt = face == CenterHubFace.MEDIA && safeArt != null
                // Inner concentric glowing frosted crystal ring (signature Mockup #4 double-ring orb!)
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(centerSize - 12.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                if (state.isLightMode) listOf(Color(0xCCFFFFFF), neonCyan.copy(alpha = 0.16f))
                                else listOf(neonCyan.copy(alpha = 0.24f), Color(0x990D2220))
                            )
                        )
                        .border(0.95.dp, Color.White.copy(alpha = if (state.isLightMode) 0.85f else 0.34f), CircleShape)
                ) {
                    if (showMediaArt) {
                        Image(
                            bitmap = safeArt!!.asImageBitmap(),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color.Black.copy(alpha = 0.44f))
                        )
                    }
                    if (face == CenterHubFace.PRIMARY) {
                        SpineNodeEmblemCanvas(
                            color = if (state.isLightMode) Color(0xFF0A7D6D) else Color(0xFF9DFBF0),
                            modifier = Modifier.size(30.dp)
                        )
                    } else if (face == CenterHubFace.WEATHER) {
                        WeatherDomeFace(state, compact = true)
                    } else if (face == CenterHubFace.MEDIA && np != null) {
                        Icon(
                            imageVector = if (np.isPlaying) Icons.Outlined.Pause else Icons.Outlined.PlayArrow,
                            contentDescription = if (np.isPlaying) "Pause" else "Play",
                            tint = if (showMediaArt) Color.White else if (state.isLightMode) Color(0xFF0A2420) else Color(0xFFE6FFFA),
                            modifier = Modifier.size(28.dp)
                        )
                    } else if (face == CenterHubFace.TIMER && (state.isTimerRunning || state.timerSecondsRemaining != 15 * 60)) {
                        val mins = state.timerSecondsRemaining / 60
                        val secs = state.timerSecondsRemaining % 60
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "%d:%02d".format(mins, secs),
                                color = if (state.isLightMode) Color(0xFF0A2420) else Color(0xFFE6FFFA),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1
                            )
                            Text(
                                text = if (state.isTimerRunning) "HOLD ↺" else "PAUSED",
                                color = if (state.isLightMode) Color(0xFF0E7490) else Color(0xFFFB923C),
                                fontSize = 7.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }
                    } else {
                        val altIcon = when (face) {
                            CenterHubFace.MEDIA -> Icons.Outlined.MusicNote
                            CenterHubFace.TIMER -> Icons.Outlined.Timer
                            CenterHubFace.WEATHER -> Icons.Outlined.WbSunny
                            CenterHubFace.DEVICES -> Icons.Outlined.Smartphone
                            else -> Icons.Outlined.Hub
                        }
                        Icon(
                            imageVector = altIcon,
                            contentDescription = "Center Hub",
                            tint = if (state.isLightMode) Color(0xFF0A2420) else Color(0xFFE6FFFA),
                            modifier = Modifier.size(25.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CrescentGlassDockOrb(
    app: com.spinelauncher.data.AppEntry,
    state: LauncherUiState,
    iconCache: MonochromeIconCache,
    orbOuterSize: Dp,
    orbCx: Dp,
    orbCy: Dp,
    callbacks: ThumbArcCallbacks,
    orbAlpha: Float = 1f,
    orbScale: Float = 1f
) {
    val prefs = state.prefs
    val unread = maxOf(
        state.unreadCountsByPackage[app.packageName] ?: 0,
        if (state.notificationsByPackage.containsKey(app.packageName)) 1 else 0
    )
    // Unclipped outer container so notification badges float cleanly outside the glass rim!
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .offset {
                IntOffset(
                    x = (orbCx.toPx() - orbOuterSize.toPx() / 2f).roundToInt(),
                    y = (orbCy.toPx() - orbOuterSize.toPx() / 2f).roundToInt()
                )
            }
            .graphicsLayer {
                alpha = orbAlpha
                scaleX = orbScale
                scaleY = orbScale
            }
            .size(orbOuterSize)
    ) {
        val isOriginal = prefs.iconColorStyle == com.spinelauncher.data.IconColorStyle.ORIGINAL_COLOR
        val outerShape = com.spinelauncher.ui.theme.SpineIconShapes.shapeFor(
            style = prefs.iconShapeStyle,
            railSide = com.spinelauncher.data.RailSide.RIGHT,
            squircleCorner = orbOuterSize * 0.24f
        )
        if (!isOriginal) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .shadow(6.dp, outerShape, ambientColor = Color.Black.copy(alpha = 0.35f))
                    .clip(outerShape)
                    .background(
                        Brush.verticalGradient(
                            if (state.isLightMode) listOf(Color(0xC8FFFFFF), Color(0x98D8E9E5))
                            else listOf(Color(0x963B5450), Color(0xB8182927))
                        )
                    )
                    .border(
                        width = 1.dp,
                        brush = Brush.verticalGradient(
                            listOf(
                                Color.White.copy(alpha = if (state.isLightMode) 0.92f else 0.38f),
                                Color.White.copy(alpha = if (state.isLightMode) 0.32f else 0.10f)
                            )
                        ),
                        shape = outerShape
                    )
            )
        }
        ThumbArcOrbIcon(
            app = app,
            iconCache = iconCache,
            size = if (isOriginal) orbOuterSize else orbOuterSize - 4.dp,
            shapeStyle = prefs.iconShapeStyle,
            colorStyle = prefs.iconColorStyle,
            renderStyle = prefs.iconRenderStyle,
            iconPackPackage = prefs.iconPackPackage,
            useBespokeVectors = prefs.useBespokeVectors,
            unreadCount = unread,
            badgeStyle = prefs.notificationBadgeStyle,
            isFocused = state.expandedSubTrayAppId == app.id,
            isDimmed = false,
            onClick = { callbacks.onLaunchApp(app) },
            onLongClick = { callbacks.onToggleSubTray(app) }
        )
    }
}

