package com.spinelauncher.ui.components

import com.spinelauncher.data.deviceReading
import com.spinelauncher.data.needsMediaAccess

import android.os.SystemClock
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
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
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.material.icons.automirrored.outlined.VolumeUp
import androidx.compose.material.icons.outlined.Alarm
import androidx.compose.material.icons.outlined.Bedtime
import androidx.compose.material.icons.outlined.Crop
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.Bluetooth
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.FlashlightOn
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material.icons.outlined.Pause
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.SkipNext
import androidx.compose.material.icons.outlined.SkipPrevious
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.Wifi
import androidx.compose.material3.Icon
import com.spinelauncher.ui.theme.SpineText as Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.spinelauncher.LauncherUiState
import com.spinelauncher.data.CenterHubFace
import com.spinelauncher.data.DockSlotTarget
import com.spinelauncher.data.ExpressiveHomeWidget
import com.spinelauncher.data.LivingHaloResolver
import com.spinelauncher.data.MonochromeIconCache
import com.spinelauncher.data.QuickActionType
import com.spinelauncher.data.SpineWidgetHostManager
import com.spinelauncher.ui.theme.LocalSpinePalette
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Nebula Console Home Layout (Mockup #3):
 * - Centered thin editorial clock + Top Living Ambient Pill + optional widget canvas
 * - Full-bleed sculpted frosted wave console rising into left & right shoulder bays
 * - 2 diagonally stacked circular shortcut buttons tucked into each shoulder bay (4 customizable slots)
 * - Extra-large recessed circular Smart Dome (~156dp) with Living Halo / Split Dual-Arc Ring
 * - 6 glowing circular app orbs arching tightly above the dome
 * - Clean 5-dot indicator + interactive bottom face legend (`T9 • Music • Timer • Weather • Devices`)
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun NebulaConsoleHomeScreen(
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
                                Color.Black.copy(alpha = if (state.isLightMode) 0.12f else 0.36f)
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

                // Top-Right Utility Row (G / Alerts / Settings)
                NebulaUtilityBar(state = state, callbacks = callbacks)

                Spacer(modifier = Modifier.height(10.dp))

                // Centered Hero Clock + Optional 3D Depth Peak + Top Living Ambient Pill + Deck Bar
                NebulaTopHeader(
                    state = state,
                    clockShadow = clockShadow,
                    headerShadow = headerShadow,
                    callbacks = callbacks
                )

                // Breathing middle wallpaper / widget canvas
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    if (prefs.expressiveWidget != ExpressiveHomeWidget.NONE) {
                        ExpressiveHomeWidgetHost(
                            widget = prefs.expressiveWidget,
                            state = state,
                            compact = true,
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
                                    .height(prefs.canvasWidgetHeightDp.coerceIn(110f, 190f).dp)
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

                // Bottom Nebula Console Stage (Mockup #3 exact sculpted geometry!)
                NebulaConsoleBottomStage(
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

@Composable
internal fun SharedSubTrayOverlay(
    state: LauncherUiState,
    iconCache: MonochromeIconCache,
    callbacks: ThumbArcCallbacks
) {
    val focusedApp = state.activeDeckApps.firstOrNull { it.id == state.expandedSubTrayAppId }
    val activeNotif = focusedApp?.let { state.notificationsByPackage[it.packageName] }
    AnimatedVisibility(
        visible = focusedApp != null,
        enter = fadeIn(tween(180)) + scaleIn(initialScale = 0.94f),
        exit = fadeOut(tween(140)) + scaleOut(targetScale = 0.95f),
        modifier = Modifier.fillMaxSize()
    ) {
        if (focusedApp != null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = if (state.isLightMode) 0.14f else 0.36f))
                    .clickable(onClick = callbacks.onCloseSubTray)
                    .padding(horizontal = 20.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(modifier = Modifier.clickable(enabled = false) {}) {
                    ThumbSubTrayCard(
                        primaryApp = focusedApp,
                        subApps = state.subTrayApps,
                        shortcuts = state.subTrayShortcuts,
                        notification = activeNotif,
                        state = state,
                        iconCache = iconCache,
                        onLaunchApp = callbacks.onLaunchApp,
                        onLaunchShortcut = callbacks.onLaunchShortcut,
                        onCustomizeSubTray = { callbacks.onCustomizeSubTray(focusedApp.id) },
                        onDismissNotification = callbacks.onDismissNotification,
                        onRenameApp = {
                            callbacks.onCloseSubTray()
                            callbacks.onRenameApp(focusedApp.id)
                        },
                        onToggleHideApp = {
                            callbacks.onCloseSubTray()
                            callbacks.onToggleHideApp(focusedApp.id)
                        },
                        onReplyNotification = callbacks.onReplyNotification,
                        onClose = callbacks.onCloseSubTray
                    )
                }
            }
        }
    }
}

@Composable
private fun NebulaUtilityBar(state: LauncherUiState, callbacks: ThumbArcCallbacks) {
    val palette = LocalSpinePalette.current
    val haptic = LocalHapticFeedback.current
    val pillShape = RoundedCornerShape(999.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.End,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(7.dp), verticalAlignment = Alignment.CenterVertically) {
            if (state.prefs.swipeRightForGoogleFeed && state.isGoogleAppInstalled) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(palette.glassCard.copy(alpha = if (state.isLightMode) 0.78f else 0.54f))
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
                        .clip(pillShape)
                        .background(palette.glassCard.copy(alpha = if (state.isLightMode) 0.78f else 0.54f))
                        .border(0.85.dp, palette.glassBorder, pillShape)
                        .clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            callbacks.onOpenAlertDigest()
                        }
                        .padding(horizontal = 10.dp)
                ) {
                    Icon(Icons.Outlined.NotificationsNone, contentDescription = "Alerts", tint = palette.accent, modifier = Modifier.size(13.dp))
                    Spacer(modifier = Modifier.width(4.dp))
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
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun NebulaTopHeader(
    state: LauncherUiState,
    clockShadow: androidx.compose.ui.graphics.Shadow,
    headerShadow: androidx.compose.ui.graphics.Shadow,
    callbacks: ThumbArcCallbacks
) {
    val palette = LocalSpinePalette.current
    val haptic = LocalHapticFeedback.current
    val prefs = state.prefs
    val heroClockSp = (prefs.clockSizeSp * 1.28f).coerceIn(64f, 92f)
    val clockTint = if (state.isLightMode) palette.ink else Color(0xFFEDF5FF)

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp)
    ) {
        val resolvedClock = com.spinelauncher.data.ClockStyle.resolve(
            prefs.clockStyle,
            state.activeStudioWallpaper,
            prefs.useSystemWallpaper,
            state.wallpaperMood?.clockStyle
        )
        val w = state.weather
        val weatherSummary = w?.let { "${it.tempDisplay}° ${it.condition}" }

        if (resolvedClock != com.spinelauncher.data.ClockStyle.CLASSIC) {
            SpineBespokeClock(
                style = resolvedClock,
                timeText = state.clockBattery.timeText,
                dateText = state.clockBattery.dateText,
                weatherSummary = weatherSummary,
                batteryPercent = state.clockBattery.batteryPercent,
                isLight = state.isLightMode,
                clockSizeSp = prefs.clockSizeSp,
                modifier = Modifier.clickable {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    callbacks.onExecuteQuickAction(QuickActionType.ALARMS)
                }
            )
            LivingAmbientPill(
                state = state,
                onJumpToDomeFace = callbacks.onSelectCenterHubFace,
                onOpenMusicAppOrPicker = callbacks.onOpenMusicAppOrPicker,
                onOpenCalendarEvent = callbacks.onOpenCalendarEvent,
                modifier = Modifier.padding(top = 10.dp)
            )
        } else {
            Text(
                text = state.clockBattery.timeText,
                color = clockTint,
                fontSize = heroClockSp.sp,
                fontWeight = FontWeight.ExtraLight,
                letterSpacing = (-1.5).sp,
                lineHeight = (heroClockSp * 0.96f).sp,
                style = TextStyle(shadow = clockShadow),
                maxLines = 1,
                modifier = Modifier.clickable {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    callbacks.onExecuteQuickAction(QuickActionType.ALARMS)
                }
            )

            LivingAmbientPill(
                state = state,
                onJumpToDomeFace = callbacks.onSelectCenterHubFace,
                onOpenMusicAppOrPicker = callbacks.onOpenMusicAppOrPicker,
                onOpenCalendarEvent = callbacks.onOpenCalendarEvent,
                modifier = Modifier.padding(top = 10.dp)
            )

            Spacer(modifier = Modifier.height(7.dp))
            val subLine = if (w != null) "${state.clockBattery.dateText} • ${w.tempDisplay}° ${w.condition}" else state.clockBattery.dateText
            Text(
                text = subLine.uppercase(),
                color = if (state.isLightMode) palette.inkMuted else Color(0xB8C8D8F0),
                fontSize = 10.5.sp,
                letterSpacing = 1.9.sp,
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

        if (!prefs.hideDeckBar) {
            Spacer(modifier = Modifier.height(12.dp))
            val deckBarShape = RoundedCornerShape(999.dp)
            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier
                    .fillMaxWidth(0.84f)
                    .clip(deckBarShape)
                    .background(palette.glassCard.copy(alpha = if (state.isLightMode) 0.72f else 0.46f))
                    .border(0.85.dp, Color.White.copy(alpha = if (state.isLightMode) 0.65f else 0.18f), deckBarShape)
                    .padding(4.dp)
            ) {
                state.decks.forEachIndexed { idx, deck ->
                    val selected = idx == state.activeDeckIndex
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .weight(1f)
                            .clip(deckBarShape)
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
                            .padding(vertical = 6.dp)
                    ) {
                        Text(
                            text = deck.name,
                            color = if (selected) palette.onAccentContainer else palette.inkMuted,
                            fontSize = 12.sp,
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
                modifier = Modifier.padding(top = 8.dp)
            )
        }
    }
}

private val NEBULA_ORB_AURA_TINTS = listOf(
    Color(0xFF38BDF8), // Sky cyan
    Color(0xFFF59E0B), // Warm amber
    Color(0xFF818CF8), // Indigo violet
    Color(0xFF60A5FA), // Electric azure
    Color(0xFFF43F5E), // Rose magenta
    Color(0xFF34D399)  // Emerald mint
)

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun NebulaConsoleBottomStage(
    state: LauncherUiState,
    iconCache: MonochromeIconCache,
    navBottomDp: Dp,
    callbacks: ThumbArcCallbacks
) {
    val palette = LocalSpinePalette.current
    val haptic = LocalHapticFeedback.current
    val prefs = state.prefs
    val devicesPager = remember(prefs.centerHubFace) { DevicesPager() }
    val face = prefs.centerHubFace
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
    val arcApps = rotaryPool.take(6)
    val rotaryState = rememberRotaryArchState(resetKey = state.activeDeckIndex)

    val infinite = rememberInfiniteTransition(label = "nebulaHalo")
    val haloAlpha by infinite.animateFloat(
        initialValue = 0.28f,
        targetValue = 0.56f,
        animationSpec = infiniteRepeatable(tween(2800, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "nebulaHaloAlpha"
    )
    val wavePhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(1500, easing = LinearEasing), RepeatMode.Restart),
        label = "nebulaWave"
    )

    var mediaElapsedMs by remember { mutableLongStateOf(SystemClock.elapsedRealtime()) }
    LaunchedEffect(face, state.nowPlaying) {
        mediaElapsedMs = SystemClock.elapsedRealtime()
        if (face == CenterHubFace.MEDIA && state.nowPlaying?.isPlaying == true) {
            while (true) {
                delay(250L)
                mediaElapsedMs = SystemClock.elapsedRealtime()
            }
        }
    }

    val isMediaWave = face == CenterHubFace.MEDIA && state.nowPlaying?.isPlaying == true
    val waveAmp by animateFloatAsState(if (isMediaWave) 2.2f else 0f, tween(320), label = "nebulaAmp")

    val targetProgress = when {
        state.isTimerRunning || face == CenterHubFace.TIMER -> (state.timerSecondsRemaining / 900f).coerceIn(0.04f, 1f)
        face == CenterHubFace.MEDIA -> LivingHaloResolver.musicProgress(state.nowPlaying, mediaElapsedMs)
        face == CenterHubFace.WEATHER -> LivingHaloResolver.weatherProgress(state.weather)
        else -> (state.clockBattery.batteryPercent / 100f).coerceIn(0.06f, 1f)
    }
    val targetColor = when {
        state.isTimerRunning || face == CenterHubFace.TIMER -> Color(0xFFFB923C)
        face == CenterHubFace.MEDIA -> if (state.nowPlaying?.isPlaying == true) Color(0xFF4ADE80) else palette.inkMuted
        face == CenterHubFace.WEATHER -> Color(LivingHaloResolver.weatherColorArgb(state.weather))
        face == CenterHubFace.DEVICES -> DUAL_HALO_PHONE_CYAN
        else -> palette.accent
    }
    val animProgress by animateFloatAsState(targetProgress, tween(380), label = "nebulaProg")
    val animColor by animateColorAsState(targetColor, tween(340), label = "nebulaCol")

    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
        val wDp = maxWidth
        val domeDiameter = (wDp.value * 0.42f).coerceIn(146f, 168f).dp
        val domeRadiusDp = domeDiameter / 2f
        val bezelRadiusDp = domeRadiusDp + 18.dp
        val requestedIconDp = prefs.iconSizeDp.coerceIn(42f, 52f)
        val desiredOrbOuterDp = requestedIconDp + 4f
        val arcCount = arcApps.size.coerceAtLeast(1)
        val arcStartDeg = -162.0
        val arcEndDeg = -18.0
        val arcStepDeg = if (arcCount > 1) (arcEndDeg - arcStartDeg) / (arcCount - 1) else 0.0
        val chordFactor = if (arcCount > 1) (2.0 * kotlin.math.sin((arcStepDeg / 2.0) * PI / 180.0)).toFloat() else 1f
        val cosOuter = kotlin.math.cos(18.0 * PI / 180.0).toFloat()
        val minGapDp = 11f
        val edgeMarginDp = 10f
        // Ensure outer icons stay >= 10dp inside screen edges AND adjacent icons keep >= 11dp clean gap
        val maxOrbFromWidth = ((wDp.value / 2f - edgeMarginDp) * chordFactor / cosOuter - minGapDp) /
            (1f + chordFactor / (2f * cosOuter))
        val safeOrbOuterDp = desiredOrbOuterDp.coerceAtMost(maxOrbFromWidth.coerceAtLeast(38f))
        val orbOuterDp = safeOrbOuterDp.dp
        val iconSize = (safeOrbOuterDp - 4f).coerceAtLeast(36f).dp
        val requiredChordRadius = if (arcCount > 1) (safeOrbOuterDp + minGapDp) / chordFactor else 0f
        val maxSafeRadius = ((wDp.value / 2f - safeOrbOuterDp / 2f - edgeMarginDp) / cosOuter).coerceAtLeast(bezelRadiusDp.value + 36f)
        val arcRadiusDp = maxOf(
            bezelRadiusDp.value + safeOrbOuterDp / 2f + 16f,
            requiredChordRadius
        ).coerceAtMost(maxSafeRadius).dp
        val bottomLegendH = 44.dp + navBottomDp
        val containerH = (arcRadiusDp.value + safeOrbOuterDp / 2f + domeRadiusDp.value + bottomLegendH.value + 34f).dp
        val cxDp = wDp / 2f
        // Generous 22dp vertical buffer below the dome so the Dual-Arc Halo NEVER touches the 5 dots!
        val cyDp = containerH - bottomLegendH - domeRadiusDp - 22.dp

        val btnSize = 46.dp
        val outerCenterX = (wDp * 0.115f).coerceIn(38.dp, 48.dp)
        val innerCenterX = (wDp * 0.185f).coerceIn(60.dp, 76.dp)
        val upperBtnCy = cyDp + 10.dp
        val lowerBtnCy = cyDp + 64.dp

        var swipeX by remember { mutableFloatStateOf(0f) }
        var swipedX by remember { mutableStateOf(false) }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(containerH)
                .pointerInput(state.activeDeckIndex) {
                    detectHorizontalDragGestures(
                        onDragStart = { swipeX = 0f; swipedX = false },
                        onDragEnd = { swipeX = 0f; swipedX = false },
                        onDragCancel = { swipeX = 0f; swipedX = false },
                        onHorizontalDrag = { change, amount ->
                            swipeX += amount
                            if (!swipedX) {
                                if (swipeX < -40f) {
                                    change.consume(); swipedX = true
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    callbacks.onCycleDeck(1)
                                } else if (swipeX > 40f) {
                                    change.consume(); swipedX = true
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    callbacks.onCycleDeck(-1)
                                }
                            }
                        }
                    )
                }
        ) {
            // Layer 1: Full-Bleed Sculpted Frosted Wave Console + Recessed Shoulder Bays + Dual-Arc Halo (Mockup #3!)
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                if (w <= 0f || h <= 0f) return@Canvas

                val cx = cxDp.toPx()
                val cy = cyDp.toPx()
                val domeR = domeRadiusDp.toPx()
                val bezelR = bezelRadiusDp.toPx()
                // Raised sculpted shoulders (~20dp ABOVE the upper shoulder shortcut orbs so ALL 4 orbs sit inside!)
                val shoulderTopY = (upperBtnCy.toPx() - btnSize.toPx() / 2f - 20.dp.toPx()).coerceAtLeast(cy - bezelR * 0.65f)
                val crestY = (cy - bezelR - 6.dp.toPx()).coerceAtLeast(8.dp.toPx())

                // Soft glowing cyan + violet ambient nebula aura behind the Smart Dome
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            animColor.copy(alpha = haloAlpha * 0.34f),
                            DUAL_HALO_ACCESSORY_VIOLET.copy(alpha = haloAlpha * 0.16f),
                            Color.Transparent
                        ),
                        center = Offset(cx, cy),
                        radius = (bezelR * 1.90f).coerceAtLeast(1f)
                    ),
                    radius = bezelR * 1.90f,
                    center = Offset(cx, cy)
                )

                // Sculpted edge-to-edge wave console rising generously over left & right shoulders around the dome
                val saddleX = cx - bezelR - 14.dp.toPx()
                val rightSaddleX = cx + bezelR + 14.dp.toPx()
                val shoulderRimY = shoulderTopY + 30.dp.toPx()
                val consolePath = Path().apply {
                    moveTo(0f, h)
                    lineTo(0f, shoulderRimY)
                    // Sweeping rounded left shoulder arch rising smoothly ABOVE both left shoulder orbs
                    cubicTo(
                        0f, shoulderTopY - 4.dp.toPx(),
                        w * 0.14f, shoulderTopY - 6.dp.toPx(),
                        saddleX, shoulderTopY - 12.dp.toPx()
                    )
                    // Graceful concave-to-convex rise over the top crest of the Smart Dome
                    cubicTo(
                        cx - bezelR - 2.dp.toPx(), cy - bezelR * 0.82f,
                        cx - bezelR * 0.58f, crestY,
                        cx, crestY
                    )
                    cubicTo(
                        cx + bezelR * 0.58f, crestY,
                        cx + bezelR + 2.dp.toPx(), cy - bezelR * 0.82f,
                        rightSaddleX, shoulderTopY - 12.dp.toPx()
                    )
                    // Sweeping rounded right shoulder arch mirroring left side
                    cubicTo(
                        w * 0.86f, shoulderTopY - 6.dp.toPx(),
                        w, shoulderTopY - 4.dp.toPx(),
                        w, shoulderRimY
                    )
                    lineTo(w, h)
                    close()
                }
                // Translucent smoked frosted glass console fill (lets wallpaper color breathe subtly through!)
                drawPath(
                    path = consolePath,
                    brush = Brush.verticalGradient(
                        colors = if (state.isLightMode) {
                            listOf(Color(0xA6EDF4F8), Color(0xC2DCE8F0), Color(0xD8CEDEE8))
                        } else {
                            listOf(Color(0xBA252C3E), Color(0xD4171C2A), Color(0xEB0E121C))
                        },
                        startY = crestY,
                        endY = h
                    )
                )
                // Crisp luminous top-edge glass bevel stroke along the full sculpted wave silhouette
                drawPath(
                    path = consolePath,
                    brush = Brush.horizontalGradient(
                        listOf(
                            Color.White.copy(alpha = if (state.isLightMode) 0.55f else 0.14f),
                            Color.White.copy(alpha = if (state.isLightMode) 0.92f else 0.36f),
                            Color.White.copy(alpha = if (state.isLightMode) 0.55f else 0.14f)
                        )
                    ),
                    style = Stroke(width = 1.3.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                )

                // Recessed sculpted oval wells cradling the left & right stacked shoulder orbs (Mockup #3 detail!)
                val wellW = btnSize.toPx() + 18.dp.toPx()
                val wellH = 114.dp.toPx()
                val leftWellCx = (outerCenterX.toPx() + innerCenterX.toPx()) / 2f
                val rightWellCx = w - leftWellCx
                val wellCy = (upperBtnCy.toPx() + lowerBtnCy.toPx()) / 2f
                val wellFill = if (state.isLightMode) Color(0x2864748B) else Color(0x4A06080E)
                val wellBorder = if (state.isLightMode) Color(0x45FFFFFF) else Color(0x18FFFFFF)
                rotate(degrees = -22f, pivot = Offset(leftWellCx, wellCy)) {
                    drawRoundRect(
                        color = wellFill,
                        topLeft = Offset(leftWellCx - wellW / 2f, wellCy - wellH / 2f),
                        size = Size(wellW, wellH),
                        cornerRadius = CornerRadius(wellW / 2f, wellW / 2f)
                    )
                    drawRoundRect(
                        color = wellBorder,
                        topLeft = Offset(leftWellCx - wellW / 2f, wellCy - wellH / 2f),
                        size = Size(wellW, wellH),
                        cornerRadius = CornerRadius(wellW / 2f, wellW / 2f),
                        style = Stroke(width = 0.9.dp.toPx())
                    )
                }
                rotate(degrees = 22f, pivot = Offset(rightWellCx, wellCy)) {
                    drawRoundRect(
                        color = wellFill,
                        topLeft = Offset(rightWellCx - wellW / 2f, wellCy - wellH / 2f),
                        size = Size(wellW, wellH),
                        cornerRadius = CornerRadius(wellW / 2f, wellW / 2f)
                    )
                    drawRoundRect(
                        color = wellBorder,
                        topLeft = Offset(rightWellCx - wellW / 2f, wellCy - wellH / 2f),
                        size = Size(wellW, wellH),
                        cornerRadius = CornerRadius(wellW / 2f, wellW / 2f),
                        style = Stroke(width = 0.9.dp.toPx())
                    )
                }

                // Deep recessed circular Smart Dome bezel bay (cradles the curved rim labels & halo!)
                drawCircle(
                    brush = Brush.verticalGradient(
                        if (state.isLightMode) listOf(Color(0x4894A3B8), Color(0x26CBD5E1), Color(0x14FFFFFF))
                        else listOf(Color(0xB8090C14), Color(0x88131824), Color(0x661C2434))
                    ),
                    radius = bezelR,
                    center = Offset(cx, cy)
                )
                drawCircle(
                    brush = Brush.verticalGradient(
                        listOf(
                            Color.White.copy(alpha = if (state.isLightMode) 0.72f else 0.24f),
                            Color.White.copy(alpha = if (state.isLightMode) 0.25f else 0.06f)
                        )
                    ),
                    radius = bezelR,
                    center = Offset(cx, cy),
                    style = Stroke(width = 1.dp.toPx())
                )

                if (prefs.haloRingEnabled) {
                    val haloDia = domeDiameter.toPx() + 10.dp.toPx()
                    if (face == CenterHubFace.DEVICES) {
                        val eco = state.deviceEcosystem
                        val phoneProg = (state.clockBattery.batteryPercent / 100f).coerceIn(0.05f, 1f)
                        val reading = eco.deviceReading(devicesPager.stepsSelected)
                        drawDualArcLivingHaloRing(
                            center = Offset(cx, cy),
                            haloDiameterPx = haloDia,
                            leftProgress = phoneProg,
                            rightProgress = reading.fraction,
                            stepsOnly = devicesPager.stepsSelected,
                            leftColor = DUAL_HALO_PHONE_CYAN,
                            rightColor = DUAL_HALO_ACCESSORY_VIOLET,
                            trackColor = Color.White.copy(alpha = if (state.isLightMode) 0.45f else 0.14f),
                            bloomAlpha = (haloAlpha + 0.14f).coerceIn(0.28f, 0.52f),
                            trackStrokePx = 2.6.dp.toPx(),
                            bloomStrokePx = 10.dp.toPx(),
                            coreStrokePx = 3.8.dp.toPx(),
                            leftRimLabel = "PHONE ${state.clockBattery.batteryPercent}%",
                            rightRimLabel = reading.label,
                            labelColorArgb = if (state.isLightMode) 0xCC1E293B.toInt() else 0xD8DCE8F8.toInt()
                        )
                    } else {
                        drawLivingHaloRing(
                            center = Offset(cx, cy),
                            haloDiameterPx = haloDia,
                            progress = animProgress,
                            accentColor = animColor,
                            trackColor = Color.White.copy(alpha = if (state.isLightMode) 0.45f else 0.14f),
                            bloomAlpha = (haloAlpha + 0.16f).coerceIn(0.24f, 0.48f),
                            trackStrokePx = 2.6.dp.toPx(),
                            bloomStrokePx = 9.dp.toPx(),
                            coreStrokePx = 3.6.dp.toPx(),
                            waveAmplitudePx = waveAmp.dp.toPx(),
                            wavePhaseRad = wavePhase,
                            wavesPerFullCircle = 16f,
                            showPlayheadDot = face == CenterHubFace.MEDIA && state.nowPlaying != null
                        )
                    }
                }
            }

            // Layer 2: 6 Translucent Frosted Glass App Orbs arching cleanly above the Smart Dome (Continuous Orbital Carousel!)
            AnimatedContent(
                targetState = state.activeDeckIndex to rotaryPool,
                transitionSpec = {
                    (fadeIn(tween(220)) + scaleIn(initialScale = 0.90f)) togetherWith
                        (fadeOut(tween(140)) + scaleOut(targetScale = 0.92f))
                },
                label = "nebulaArcApps",
                modifier = Modifier.fillMaxSize()
            ) { (_, pool) ->
                val placements = RotaryArchMath.computePlacements(
                    poolSize = pool.size,
                    offset = if (prefs.rotaryAppArchEnabled) rotaryState.offset else 0f
                )
                val visibleCount = minOf(pool.size, RotaryArchMath.VISIBLE_SLOTS).coerceAtLeast(1)
                val stepDeg = if (visibleCount > 1) (arcEndDeg - arcStartDeg) / (visibleCount - 1) else 0.0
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
                        val idx = placement.poolIndex
                        val app = pool[idx]
                        val rad = (arcStartDeg + stepDeg * placement.slotPos) * PI / 180.0
                        val auraTint = NEBULA_ORB_AURA_TINTS[idx % NEBULA_ORB_AURA_TINTS.size]
                        val unread = maxOf(
                            state.unreadCountsByPackage[app.packageName] ?: 0,
                            if (state.notificationsByPackage.containsKey(app.packageName)) 1 else 0
                        )
                        val orbOuter = orbOuterDp
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .offset {
                                    val rPx = arcRadiusDp.toPx()
                                    val ox = cxDp.toPx() + (rPx * cos(rad)).toFloat() - orbOuter.toPx() / 2f
                                    val oy = cyDp.toPx() + (rPx * sin(rad)).toFloat() - orbOuter.toPx() / 2f
                                    IntOffset(ox.roundToInt(), oy.roundToInt())
                                }
                                .graphicsLayer {
                                    alpha = placement.alpha
                                    scaleX = placement.scale
                                    scaleY = placement.scale
                                }
                                .size(orbOuter)
                        ) {
                            val isOriginal = prefs.iconColorStyle == com.spinelauncher.data.IconColorStyle.ORIGINAL_COLOR
                            val outerShape = com.spinelauncher.ui.theme.SpineIconShapes.shapeFor(
                                style = prefs.iconShapeStyle,
                                railSide = com.spinelauncher.data.RailSide.RIGHT,
                                squircleCorner = orbOuter * 0.24f
                            )
                            if (!isOriginal) {
                                // Clipped translucent glass halo matching the exact chosen icon shape
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .shadow(
                                            elevation = 10.dp,
                                            shape = outerShape,
                                            ambientColor = auraTint.copy(alpha = 0.55f),
                                            spotColor = auraTint.copy(alpha = 0.55f)
                                        )
                                        .clip(outerShape)
                                        .background(
                                            Brush.radialGradient(
                                                if (state.isLightMode) {
                                                    listOf(Color(0x98FFFFFF), auraTint.copy(alpha = 0.22f))
                                                } else {
                                                    listOf(auraTint.copy(alpha = 0.28f), Color(0xB8141C2B))
                                                }
                                            )
                                        )
                                        .border(
                                            width = 1.1.dp,
                                            brush = Brush.verticalGradient(
                                                listOf(
                                                    Color.White.copy(alpha = if (state.isLightMode) 0.90f else 0.42f),
                                                    auraTint.copy(alpha = if (state.isLightMode) 0.42f else 0.62f)
                                                )
                                            ),
                                            shape = outerShape
                                        )
                                )
                            }
                            ThumbArcOrbIcon(
                                app = app,
                                iconCache = iconCache,
                                size = if (isOriginal) orbOuter else iconSize - 2.dp,
                                shapeStyle = prefs.iconShapeStyle,
                                colorStyle = prefs.iconColorStyle,
                                renderStyle = prefs.iconRenderStyle,
                                iconPackPackage = prefs.iconPackPackage,
                                useBespokeVectors = prefs.useBespokeVectors,
                                unreadCount = unread,
                                badgeStyle = prefs.notificationBadgeStyle,
                                isFocused = state.expandedSubTrayAppId == app.id,
                                isDimmed = state.expandedSubTrayAppId != null && state.expandedSubTrayAppId != app.id,
                                onClick = { callbacks.onLaunchApp(app) },
                                onLongClick = { callbacks.onToggleSubTray(app) }
                            )
                        }
                    }
                }
            }

            // Layer 3: Diagonally Stacked Shoulder Shortcut Orbs tucked cleanly INSIDE the sculpted wave bays!
            val defaultActions = listOf(
                QuickActionType.TIMER,
                QuickActionType.TORCH,
                QuickActionType.NOTE,
                QuickActionType.CAMERA
            )
            val slotCoords = listOf(
                Triple("thumb_0", outerCenterX - btnSize / 2f, upperBtnCy - btnSize / 2f),
                Triple("thumb_1", innerCenterX - btnSize / 2f, lowerBtnCy - btnSize / 2f),
                Triple("thumb_2", wDp - outerCenterX - btnSize / 2f, upperBtnCy - btnSize / 2f),
                Triple("thumb_3", wDp - innerCenterX - btnSize / 2f, lowerBtnCy - btnSize / 2f)
            )
            slotCoords.forEachIndexed { idx, (slotKey, xDp, yDp) ->
                val target = DockSlotTarget.decode(prefs.customDockSlots[slotKey])
                    ?: DockSlotTarget.Action(defaultActions[idx])
                NebulaShoulderShortcutOrb(
                    target = target,
                    state = state,
                    iconCache = iconCache,
                    size = btnSize,
                    onClick = { callbacks.onExecuteDockSlot(target) },
                    onLongClick = { callbacks.onCustomizeDockSlot(slotKey) },
                    modifier = Modifier.offset {
                        IntOffset(xDp.toPx().roundToInt(), yDp.toPx().roundToInt())
                    }
                )
            }

            // Layer 4: Extra-Large 3D Frosted Crystal Smart Dome
            NebulaSmartCenterDome(
                devicesPager = devicesPager,
                state = state,
                face = face,
                domeDiameter = domeDiameter,
                cxDp = cxDp,
                cyDp = cyDp,
                accentColor = animColor,
                callbacks = callbacks
            )

            // Layer 5: Cleanly Spaced 5-Dot Indicator + Interactive Bottom Face Legend (zero halo overlap!)
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = navBottomDp + 6.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(7.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CenterHubFace.entries.forEach { f ->
                        val active = f == face
                        Box(
                            modifier = Modifier
                                .size(if (active) 6.5.dp else 4.5.dp)
                                .clip(CircleShape)
                                .background(
                                    if (active) (if (state.isLightMode) palette.ink else Color.White)
                                    else palette.inkFaint.copy(alpha = 0.55f)
                                )
                                .clickable {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    callbacks.onSelectCenterHubFace(f)
                                }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val labels = listOf(
                        CenterHubFace.PRIMARY to "T9",
                        CenterHubFace.MEDIA to "Music",
                        CenterHubFace.TIMER to "Timer",
                        CenterHubFace.WEATHER to "Weather",
                        CenterHubFace.DEVICES to "Devices"
                    )
                    labels.forEachIndexed { idx, (f, title) ->
                        val active = f == face
                        Text(
                            text = title,
                            color = if (active) palette.ink else palette.inkMuted.copy(alpha = 0.72f),
                            fontSize = 10.sp,
                            fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal,
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .clickable {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    callbacks.onSelectCenterHubFace(f)
                                }
                                .padding(horizontal = 3.dp, vertical = 1.dp)
                        )
                        if (idx < labels.lastIndex) {
                            Text("•", color = palette.inkFaint.copy(alpha = 0.55f), fontSize = 9.sp)
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun NebulaSmartCenterDome(
    devicesPager: DevicesPager,
    state: LauncherUiState,
    face: CenterHubFace,
    domeDiameter: Dp,
    cxDp: Dp,
    cyDp: Dp,
    accentColor: Color,
    callbacks: ThumbArcCallbacks
) {
    val palette = LocalSpinePalette.current
    val haptic = LocalHapticFeedback.current
    var dragY by remember { mutableFloatStateOf(0f) }
    var swiped by remember { mutableStateOf(false) }

    // True 3D smoked-glass crystal sphere depth matching Mockup #3!
    val domeBrush = remember(state.isLightMode) {
        if (state.isLightMode) {
            Brush.radialGradient(
                colors = listOf(Color(0xE8FFFFFF), Color(0xC8E2EDF4), Color(0xD8C6D8E4))
            )
        } else {
            Brush.radialGradient(
                colors = listOf(Color(0xD848536B), Color(0xE0252C3D), Color(0xEE141926))
            )
        }
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .offset {
                IntOffset(
                    x = (cxDp.toPx() - domeDiameter.toPx() / 2f).roundToInt(),
                    y = (cyDp.toPx() - domeDiameter.toPx() / 2f).roundToInt()
                )
            }
            .size(domeDiameter)
            .shadow(16.dp, CircleShape, ambientColor = accentColor.copy(alpha = 0.42f))
            .clip(CircleShape)
            .background(domeBrush)
            .border(
                width = 1.2.dp,
                brush = Brush.verticalGradient(
                    listOf(
                        Color.White.copy(alpha = if (state.isLightMode) 0.92f else 0.36f),
                        Color.White.copy(alpha = if (state.isLightMode) 0.35f else 0.08f)
                    )
                ),
                shape = CircleShape
            )
            .pointerInput(Unit) {
                detectVerticalDragGestures(
                    onDragStart = { dragY = 0f; swiped = false },
                    onDragEnd = { dragY = 0f; swiped = false },
                    onDragCancel = { dragY = 0f; swiped = false },
                    onVerticalDrag = { change, amount ->
                        dragY += amount
                        if (!swiped && dragY < -24f) {
                            change.consume(); swiped = true
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            callbacks.onCycleCenterHubFace(1)
                        } else if (!swiped && dragY > 24f) {
                            change.consume(); swiped = true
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
                        CenterHubFace.MEDIA -> if (needsMediaAccess(state.notificationServiceConnected, state.nowPlaying != null)) {
                            callbacks.onOpenNotificationAccess()
                        } else callbacks.onOpenMusicAppOrPicker()
                        CenterHubFace.TIMER -> callbacks.onExecuteQuickAction(QuickActionType.TIMER)
                        CenterHubFace.WEATHER -> callbacks.onOpenWeatherAppOrPicker()
                        CenterHubFace.DEVICES -> callbacks.onRequestEcosystemPermissions()
                    }
                },
                onLongClick = {
                    when (face) {
                        CenterHubFace.MEDIA -> callbacks.onOpenMusicAppPicker()
                        CenterHubFace.TIMER -> {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            callbacks.onResetTimer()
                        }
                        CenterHubFace.WEATHER -> callbacks.onOpenWeatherAppPicker()
                        else -> Unit
                    }
                }
            )
            .padding(0.dp)
    ) {
        val safeArt = state.nowPlaying?.albumArt?.takeIf { !it.isRecycled }
        val showMusicArt = face == CenterHubFace.MEDIA && safeArt != null
        if (showMusicArt) {
            Image(
                bitmap = safeArt!!.asImageBitmap(),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Black.copy(alpha = 0.56f),
                                Color.Black.copy(alpha = 0.40f),
                                Color.Black.copy(alpha = 0.68f)
                            )
                        )
                    )
            )
        }

        // Subtle 3D curved glass dome top specular reflection & bottom bounce light
        Canvas(modifier = Modifier.fillMaxSize()) {
            val r = size.minDimension / 2f
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color.White.copy(
                            alpha = when {
                                showMusicArt -> 0.22f
                                state.isLightMode -> 0.55f
                                else -> 0.18f
                            }
                        ),
                        Color.Transparent
                    ),
                    center = Offset(size.width * 0.5f, size.height * 0.18f),
                    radius = r * 0.72f
                ),
                radius = r * 0.72f,
                center = Offset(size.width * 0.5f, size.height * 0.18f)
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color.White.copy(alpha = if (state.isLightMode && !showMusicArt) 0.25f else 0.08f), Color.Transparent),
                    center = Offset(size.width * 0.5f, size.height * 0.88f),
                    radius = r * 0.50f
                ),
                radius = r * 0.50f,
                center = Offset(size.width * 0.5f, size.height * 0.88f)
            )
        }

        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = if (face == CenterHubFace.MEDIA) 4.dp else 10.dp, vertical = 10.dp)
        ) {
            when (face) {
                CenterHubFace.DEVICES -> {
                    ModularDevicesDomeFace(
                        state = state,
                        pager = devicesPager,
                        onRequestEcosystemPermissions = callbacks.onRequestEcosystemPermissions
                    )
                }
                CenterHubFace.PRIMARY -> {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("T9", color = palette.ink, fontSize = 26.sp, fontWeight = FontWeight.Light, letterSpacing = 1.5.sp)
                        Spacer(modifier = Modifier.height(2.dp))
                        Text("QUICK DIAL", color = palette.inkMuted, fontSize = 9.sp, letterSpacing = 1.6.sp)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("${state.clockBattery.batteryPercent}%", color = accentColor, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
                CenterHubFace.MEDIA -> {
                    NebulaMediaDomeFace(
                        state = state,
                        domeDiameter = domeDiameter,
                        hasArt = showMusicArt,
                        callbacks = callbacks
                    )
                }
                CenterHubFace.TIMER -> {
                    FocusTimerDomeFace(
                        secondsRemaining = state.timerSecondsRemaining,
                        isRunning = state.isTimerRunning,
                        accentColor = accentColor,
                        onResetTimer = callbacks.onResetTimer,
                        onSetTimerDurationMinutes = callbacks.onSetTimerDurationMinutes
                    )
                }
                CenterHubFace.WEATHER -> WeatherDomeFace(state)
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun NebulaMediaDomeFace(
    state: LauncherUiState,
    domeDiameter: Dp,
    hasArt: Boolean,
    callbacks: ThumbArcCallbacks
) {
    val palette = LocalSpinePalette.current
    val haptic = LocalHapticFeedback.current
    val np = state.nowPlaying

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier.fillMaxWidth()
    ) {
        if (np != null) {
            val titleInk = if (hasArt) Color.White else palette.ink
            val artistInk = if (hasArt) Color.White.copy(alpha = 0.82f) else palette.inkMuted
            val skipBg = if (hasArt) Color.Black.copy(alpha = 0.42f) else palette.glassSurface
            val skipBorder = if (hasArt) Color.White.copy(alpha = 0.28f) else palette.glassBorder
            val skipTint = if (hasArt) Color.White else palette.ink
            val playSize = (domeDiameter * 0.30f).coerceIn(42.dp, 50.dp)
            val skipSize = (domeDiameter * 0.22f).coerceIn(30.dp, 36.dp)

            Text(
                text = np.title.ifBlank { "Now Playing" },
                color = titleInk,
                fontSize = 12.5.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp)
                    .basicMarquee()
            )
            if (np.artist.isNotBlank()) {
                Text(
                    text = np.artist,
                    color = artistInk,
                    fontSize = 10.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(skipSize)
                        .clip(CircleShape)
                        .background(skipBg)
                        .border(0.85.dp, skipBorder, CircleShape)
                        .clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            callbacks.onMediaSkipPrev()
                        }
                ) {
                    Icon(
                        imageVector = Icons.Outlined.SkipPrevious,
                        contentDescription = "Previous",
                        tint = skipTint,
                        modifier = Modifier.size(19.dp)
                    )
                }
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(playSize)
                        .shadow(10.dp, CircleShape, ambientColor = palette.accent.copy(alpha = 0.55f))
                        .clip(CircleShape)
                        .background(palette.accent)
                        .border(1.dp, Color.White.copy(alpha = 0.38f), CircleShape)
                        .clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            callbacks.onMediaPlayPause()
                        }
                ) {
                    Icon(
                        imageVector = if (np.isPlaying) Icons.Outlined.Pause else Icons.Outlined.PlayArrow,
                        contentDescription = if (np.isPlaying) "Pause" else "Play",
                        tint = palette.onAccent,
                        modifier = Modifier.size(25.dp)
                    )
                }
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(skipSize)
                        .clip(CircleShape)
                        .background(skipBg)
                        .border(0.85.dp, skipBorder, CircleShape)
                        .clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            callbacks.onMediaSkipNext()
                        }
                ) {
                    Icon(
                        imageVector = Icons.Outlined.SkipNext,
                        contentDescription = "Next",
                        tint = skipTint,
                        modifier = Modifier.size(19.dp)
                    )
                }
            }
        } else {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(palette.accentContainer)
                    .border(0.85.dp, palette.accent.copy(alpha = 0.42f), CircleShape)
            ) {
                Icon(
                    imageVector = Icons.Outlined.MusicNote,
                    contentDescription = "Music",
                    tint = palette.onAccentContainer,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = state.preferredMusicApp?.label ?: "Pick Music App",
                color = palette.ink,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 10.dp)
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = if (!state.notificationServiceConnected) "Tap for access"
                else if (state.preferredMusicApp != null) "Tap to launch"
                else "Tap to choose",
                color = palette.inkMuted,
                fontSize = 9.5.sp,
                maxLines = 1
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun NebulaShoulderShortcutOrb(
    target: DockSlotTarget,
    state: LauncherUiState,
    iconCache: MonochromeIconCache,
    size: Dp,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalSpinePalette.current
    val haptic = LocalHapticFeedback.current
    if (target is DockSlotTarget.App) {
        val resolved = state.allApps.firstOrNull { it.id == target.appId }
        if (resolved != null) {
            Box(modifier = modifier) {
                ThumbArcOrbIcon(
                    app = resolved,
                    iconCache = iconCache,
                    size = size,
                    shapeStyle = state.prefs.iconShapeStyle,
                    colorStyle = state.prefs.iconColorStyle,
                    renderStyle = state.prefs.iconRenderStyle,
                    iconPackPackage = state.prefs.iconPackPackage,
                    useBespokeVectors = state.prefs.useBespokeVectors,
                    unreadCount = maxOf(
                        state.unreadCountsByPackage[resolved.packageName] ?: 0,
                        if (state.notificationsByPackage.containsKey(resolved.packageName)) 1 else 0
                    ),
                    badgeStyle = state.prefs.notificationBadgeStyle,
                    isFocused = false,
                    isDimmed = false,
                    onClick = onClick,
                    onLongClick = onLongClick
                )
            }
            return
        }
    }

    val action = (target as? DockSlotTarget.Action)?.action ?: QuickActionType.TIMER
    val isActive = (action == QuickActionType.TORCH && state.isTorchOn) ||
        (action == QuickActionType.TIMER && state.isTimerRunning) ||
        (action == QuickActionType.DND && state.deviceEcosystem.isDndActive)
    val icon = when (action) {
        QuickActionType.NOTE -> Icons.Outlined.EditNote
        QuickActionType.TIMER -> Icons.Outlined.Timer
        QuickActionType.TORCH -> Icons.Outlined.FlashlightOn
        QuickActionType.VOLUME -> Icons.AutoMirrored.Outlined.VolumeUp
        QuickActionType.WIFI -> Icons.Outlined.Wifi
        QuickActionType.BLUETOOTH -> Icons.Outlined.Bluetooth
        QuickActionType.ALARMS -> Icons.Outlined.Alarm
        QuickActionType.CAMERA -> Icons.Outlined.PhotoCamera
        QuickActionType.DND -> Icons.Outlined.Bedtime
        QuickActionType.VOICE_NOTE -> Icons.Outlined.GraphicEq
        QuickActionType.SCREENSHOT -> Icons.Outlined.Crop
    }

    val orbFill = when {
        isActive -> Brush.verticalGradient(listOf(palette.accentContainer, palette.accentContainer))
        state.isLightMode -> Brush.verticalGradient(listOf(Color(0xD8FFFFFF), Color(0xB8DCE7F0)))
        else -> Brush.verticalGradient(listOf(Color(0xC83A445A), Color(0xD81D2332)))
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(size)
            .shadow(10.dp, CircleShape, ambientColor = Color.Black.copy(alpha = 0.45f))
            .clip(CircleShape)
            .background(orbFill)
            .border(
                width = 1.1.dp,
                brush = Brush.verticalGradient(
                    listOf(
                        Color.White.copy(alpha = if (state.isLightMode) 0.92f else 0.34f),
                        Color.White.copy(alpha = if (state.isLightMode) 0.35f else 0.08f)
                    )
                ),
                shape = CircleShape
            )
            .combinedClickable(
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onClick()
                },
                onLongClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onLongClick()
                }
            )
    ) {
        Icon(
            imageVector = icon,
            contentDescription = action.label,
            tint = if (isActive) palette.onAccentContainer else palette.ink,
            modifier = Modifier.size(20.dp)
        )
    }
}

