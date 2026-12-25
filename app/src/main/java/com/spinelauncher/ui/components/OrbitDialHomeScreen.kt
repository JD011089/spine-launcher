package com.spinelauncher.ui.components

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
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.displayCutoutPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.automirrored.outlined.VolumeUp
import androidx.compose.material.icons.outlined.Alarm
import androidx.compose.material.icons.outlined.Bluetooth
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.FlashlightOff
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
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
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
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.PathEffect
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.os.SystemClock
import com.spinelauncher.LauncherUiState
import com.spinelauncher.data.AppEntry
import com.spinelauncher.data.DockSlotTarget
import com.spinelauncher.data.IconShapeStyle
import com.spinelauncher.data.LivingHaloResolver
import com.spinelauncher.data.MonochromeIconCache
import com.spinelauncher.data.QuickActionType
import com.spinelauncher.data.ShortcutSearchResult
import com.spinelauncher.ui.theme.LocalSpinePalette
import com.spinelauncher.ui.theme.WallpaperLegibilityVignette
import com.spinelauncher.ui.theme.adaptiveTextShadow
import kotlinx.coroutines.delay
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

private enum class OrbitHubFace { CLOCK, MEDIA, TIMER, WEATHER }

/**
 * Pure, unit-tested geometry solver for the Orbit Dial spatial hub.
 * Guarantees safe margins between all orbiting satellites, labels, the Living Halo Hub,
 * and container edges across compact and tall displays.
 */
object OrbitDialGeometry {
    data class Metrics(
        val hubDiameterDp: Float,
        val iconSizeDp: Float,
        val orbitRadiusDp: Float,
        val labelWidthDp: Float
    )

    fun computeMetrics(
        availableWidthDp: Float,
        availableHeightDp: Float,
        requestedIconSizeDp: Float,
        itemCount: Int = 6,
        showLabels: Boolean = true
    ): Metrics {
        val count = itemCount.coerceIn(1, 6)
        val minSide = minOf(availableWidthDp, availableHeightDp).coerceAtLeast(240f)
        val labelHeight = if (showLabels) 16f else 0f

        val maxIcon = (minSide * 0.148f).coerceIn(44f, 56f)
        val iconSize = requestedIconSizeDp.coerceAtMost(maxIcon).coerceIn(44f, 56f)
        val labelWidth = iconSize + 12f
        var hubDiameter = (minSide * 0.37f).coerceIn(124f, 144f)

        val horizCos = if (count == 6) 0.8660254f else 1f
        // Reserve full labelHeight on bottom satellite (icon is centered at +r, label hangs below +r + iconSize/2)
        val maxRadiusH = (availableHeightDp - iconSize - (2f * labelHeight) - 12f) / 2f
        val maxRadiusW = ((availableWidthDp - labelWidth - 6f) / 2f) / horizCos
        val maxFitRadius = minOf(maxRadiusH, maxRadiusW).coerceAtLeast(88f)
        val minRadiusForHub = (hubDiameter / 2f) + 5f + (iconSize / 2f) + labelHeight + 6f

        val orbitRadius = if (maxFitRadius >= minRadiusForHub) {
            minOf(152f, maxFitRadius)
        } else {
            // Shrink hub slightly on very tight viewports so top satellite label never touches the halo ring
            hubDiameter = (2f * (maxFitRadius - iconSize / 2f - labelHeight - 10f)).coerceIn(106f, hubDiameter)
            maxFitRadius
        }

        return Metrics(
            hubDiameterDp = hubDiameter,
            iconSizeDp = iconSize,
            orbitRadiusDp = orbitRadius,
            labelWidthDp = labelWidth
        )
    }
}

/**
 * Spine 2.1 Signature Home Screen: Living Halo Orbit Dial Spatial Hub.
 * A glowing ambient glass hub with a live progress halo arc (Battery, Timer, Music, Weather)
 * and 4 flippable hub faces, surrounded by 6 customizable orbiting app satellites with
 * numeric/dot notification badges.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun OrbitDialHomeScreen(
    state: LauncherUiState,
    iconCache: MonochromeIconCache,
    onLaunchApp: (AppEntry) -> Unit,
    onLaunchShortcut: (ShortcutSearchResult) -> Unit,
    onOpenCalendarEvent: (Long?) -> Unit,
    onRefreshWeatherOrSettings: () -> Unit,
    onOpenAlertDigest: () -> Unit,
    onOpenQuickNoteEditor: () -> Unit,
    onToggleFocusTask: (String) -> Unit,
    onOpenAddFocusTask: () -> Unit,
    onMediaPlayPause: () -> Unit,
    onMediaSkipNext: () -> Unit,
    onMediaSkipPrev: () -> Unit,
    onOpenMusicAppOrPicker: () -> Unit,
    onOpenMusicAppPicker: () -> Unit,
    onOpenWeatherAppOrPicker: () -> Unit,
    onOpenWeatherAppPicker: () -> Unit,
    onCycleCenterHubFace: (Int) -> Unit,
    onOpenNotificationAccess: () -> Unit,
    onExecuteQuickAction: (QuickActionType) -> Unit,
    onExecuteDockSlot: (DockSlotTarget) -> Unit,
    onCustomizeDockSlot: (String) -> Unit,
    onResetTimer: () -> Unit,
    onToggleSubTray: (AppEntry) -> Unit,
    onCloseSubTray: () -> Unit,
    onCustomizeSubTray: (String) -> Unit,
    onDismissNotification: (String) -> Unit,
    onSelectDeck: (Int) -> Unit,
    onEditDeckDirect: (Int) -> Unit,
    onCycleDeck: (Int) -> Unit,
    onOpenDrawer: () -> Unit,
    onExpandShade: () -> Unit,
    onDoubleTapSleep: () -> Unit,
    onOpenGoogleFeed: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalSpinePalette.current
    val haptic = LocalHapticFeedback.current
    val prefs = state.prefs

    var verticalDragAccum by remember { mutableFloatStateOf(0f) }
    var verticalGestureFired by remember { mutableStateOf(false) }
    var feedPullProgress by remember { mutableFloatStateOf(0f) }
    var feedPullHapticTriggered by remember { mutableStateOf(false) }

    val animatedFeedPull by animateFloatAsState(
        targetValue = feedPullProgress,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "orbitFeedPull"
    )

    val infiniteTransition = rememberInfiniteTransition(label = "orbitHalo")
    val haloAlpha by infiniteTransition.animateFloat(
        initialValue = 0.22f,
        targetValue = 0.52f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "orbitHaloAlpha"
    )
    val haloWavePhaseRad by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "orbitHaloWavePhase"
    )

    Box(modifier = modifier.fillMaxSize()) {
        if (prefs.wallpaperVignette) {
            WallpaperLegibilityVignette(
                isLight = state.isLightMode,
                railSide = prefs.railSide,
                strength = prefs.glassStrength * 0.85f
            )
        }

        val topInsetModifier = if (prefs.hideStatusBar) {
            Modifier.displayCutoutPadding().padding(top = 8.dp)
        } else {
            Modifier.statusBarsPadding()
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .then(topInsetModifier)
                .navigationBarsPadding()
                .pointerInput(prefs.doubleTapToSleep) {
                    detectTapGestures(
                        onTap = { onCloseSubTray() },
                        onDoubleTap = {
                            if (prefs.doubleTapToSleep) {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                onDoubleTapSleep()
                            }
                        },
                        onLongPress = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onOpenSettings()
                        }
                    )
                }
                .pointerInput(prefs.swipeDownForShade) {
                    detectVerticalDragGestures(
                        onDragStart = {
                            verticalDragAccum = 0f
                            verticalGestureFired = false
                        },
                        onDragEnd = {
                            verticalDragAccum = 0f
                            verticalGestureFired = false
                        },
                        onDragCancel = {
                            verticalDragAccum = 0f
                            verticalGestureFired = false
                        },
                        onVerticalDrag = { _, dragAmount ->
                            verticalDragAccum += dragAmount
                            if (!verticalGestureFired) {
                                if (verticalDragAccum < -42f) {
                                    verticalGestureFired = true
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onOpenDrawer()
                                } else if (verticalDragAccum > 46f && prefs.swipeDownForShade) {
                                    verticalGestureFired = true
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onExpandShade()
                                }
                            }
                        }
                    )
                }
                .pointerInput(prefs.swipeRightForGoogleFeed) {
                    val thresholdPx = 150.dp.toPx()
                    var rawDragX = 0f
                    detectHorizontalDragGestures(
                        onDragStart = {
                            rawDragX = 0f
                            feedPullProgress = 0f
                            feedPullHapticTriggered = false
                        },
                        onDragEnd = {
                            val shouldLaunch = prefs.swipeRightForGoogleFeed && feedPullProgress >= 0.85f
                            rawDragX = 0f
                            feedPullProgress = 0f
                            feedPullHapticTriggered = false
                            if (shouldLaunch) onOpenGoogleFeed()
                        },
                        onDragCancel = {
                            rawDragX = 0f
                            feedPullProgress = 0f
                            feedPullHapticTriggered = false
                        },
                        onHorizontalDrag = { _, dragAmount ->
                            if (!prefs.swipeRightForGoogleFeed) return@detectHorizontalDragGestures
                            rawDragX = (rawDragX + dragAmount).coerceAtLeast(0f)
                            val next = (rawDragX / thresholdPx).coerceIn(0f, 1.1f)
                            feedPullProgress = next
                            if (next >= 0.85f && !feedPullHapticTriggered) {
                                feedPullHapticTriggered = true
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            } else if (next < 0.72f) {
                                feedPullHapticTriggered = false
                            }
                        }
                    )
                }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 18.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // 1. Discreet Top-Right Utility Controls (G / Alerts / Settings) + Unified Frosted Deck Pill Bar
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val pillShape = RoundedCornerShape(999.dp)
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(7.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (prefs.swipeRightForGoogleFeed && state.isGoogleAppInstalled) {
                                Box(
                                    modifier = Modifier
                                        .size(30.dp)
                                        .clip(CircleShape)
                                        .background(palette.glassCard.copy(alpha = if (state.isLightMode) 0.78f else 0.56f))
                                        .border(0.85.dp, palette.glassBorder, CircleShape)
                                        .clickable {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            onOpenGoogleFeed()
                                        },
                                    contentAlignment = Alignment.Center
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
                                        .background(palette.glassCard.copy(alpha = if (state.isLightMode) 0.78f else 0.56f))
                                        .border(0.85.dp, palette.glassBorder, pillShape)
                                        .clickable {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            onOpenAlertDigest()
                                        }
                                        .padding(horizontal = 10.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.NotificationsNone,
                                        contentDescription = "Alerts",
                                        tint = palette.ink,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Spacer(modifier = Modifier.width(3.dp))
                                    Text(
                                        text = "${state.activeAlerts.size}",
                                        color = palette.ink,
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }

                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(CircleShape)
                                    .background(palette.glassCard.copy(alpha = if (state.isLightMode) 0.78f else 0.56f))
                                    .border(0.85.dp, palette.glassBorder, CircleShape)
                                    .clickable {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onOpenSettings()
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Tune,
                                    contentDescription = "Settings",
                                    tint = palette.ink,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                    }

                    val activeDeckName = state.decks.getOrNull(state.activeDeckIndex)?.name ?: "Daily"
                    var showDeckToast by remember { mutableStateOf(false) }
                    var lastDeckIdx by remember { mutableStateOf(state.activeDeckIndex) }
                    androidx.compose.runtime.LaunchedEffect(state.activeDeckIndex, prefs.hideDeckBar) {
                        if (state.activeDeckIndex != lastDeckIdx) {
                            lastDeckIdx = state.activeDeckIndex
                            if (prefs.hideDeckBar) {
                                showDeckToast = true
                                kotlinx.coroutines.delay(1100)
                                showDeckToast = false
                            }
                        } else if (!prefs.hideDeckBar) {
                            showDeckToast = false
                        }
                    }

                    if (!prefs.hideDeckBar) {
                        Spacer(modifier = Modifier.height(10.dp))

                        // Unified Frosted Material 3 Expressive Deck Switcher Capsule (long-press any tab to edit apps)
                        val deckBarShape = RoundedCornerShape(999.dp)
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth(0.92f)
                                .shadow(
                                    elevation = 10.dp,
                                    shape = deckBarShape,
                                    ambientColor = palette.glassDropHalo,
                                    spotColor = palette.glassDropHalo
                                )
                                .clip(deckBarShape)
                                .background(palette.glassCard.copy(alpha = if (state.isLightMode) 0.90f else 0.72f))
                                .border(0.9.dp, palette.glassBorder, deckBarShape)
                                .padding(horizontal = 5.dp, vertical = 5.dp)
                        ) {
                            state.decks.forEachIndexed { idx, deck ->
                                val isSelected = idx == state.activeDeckIndex
                                val tabShape = RoundedCornerShape(999.dp)
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(tabShape)
                                        .background(if (isSelected) palette.accentContainer else Color.Transparent)
                                        .combinedClickable(
                                            onClick = {
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                onSelectDeck(idx)
                                            },
                                            onLongClick = {
                                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                onEditDeckDirect(idx)
                                            }
                                        )
                                        .padding(vertical = 8.dp)
                                ) {
                                    val hasOtherUnread = !isSelected && (state.unreadCountByDeckIndex[idx] ?: 0) > 0
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        Text(
                                            text = deck.name,
                                            color = if (isSelected) palette.onAccentContainer else palette.inkMuted,
                                            fontSize = 13.sp,
                                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        if (hasOtherUnread) {
                                            Box(
                                                modifier = Modifier
                                                    .size(5.5.dp)
                                                    .clip(CircleShape)
                                                    .background(palette.accent)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        AnimatedVisibility(
                            visible = showDeckToast,
                            enter = fadeIn(tween(150)),
                            exit = fadeOut(tween(240))
                        ) {
                            Box(
                                modifier = Modifier
                                    .padding(top = 8.dp)
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(palette.glassCard.copy(alpha = if (state.isLightMode) 0.86f else 0.72f))
                                    .border(0.75.dp, palette.glassBorder, RoundedCornerShape(999.dp))
                                    .padding(horizontal = 12.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "${activeDeckName.uppercase()} DECK",
                                    color = palette.accent,
                                    fontSize = 10.sp,
                                    letterSpacing = 1.8.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                        if (!showDeckToast && state.otherDeckAlerts.isNotEmpty()) {
                            OtherDeckAlertWhisperPill(
                                alerts = state.otherDeckAlerts,
                                onSelectDeck = onSelectDeck,
                                modifier = Modifier.padding(top = 8.dp)
                            )
                        }
                    }
                    if (prefs.expressiveWidget != com.spinelauncher.data.ExpressiveHomeWidget.NONE) {
                        Spacer(modifier = Modifier.height(10.dp))
                        ExpressiveHomeWidgetHost(
                            widget = prefs.expressiveWidget,
                            state = state,
                            compact = true,
                            onOpenWeatherAppOrPicker = onOpenWeatherAppOrPicker,
                            onOpenWeatherAppPicker = onOpenWeatherAppPicker,
                            onOpenMusicAppOrPicker = onOpenMusicAppOrPicker,
                            onOpenMusicAppPicker = onOpenMusicAppPicker,
                            onMediaPlayPause = onMediaPlayPause,
                            onMediaSkipNext = onMediaSkipNext,
                            onMediaSkipPrev = onMediaSkipPrev,
                            onOpenCalendarEvent = onOpenCalendarEvent,
                            onOpenQuickNoteEditor = onOpenQuickNoteEditor,
                            onToggleFocusTask = onToggleFocusTask,
                            onOpenAddFocusTask = onOpenAddFocusTask,
                            onOpenSettings = onOpenSettings
                        )
                    }
                }

                // 2. Center Spatial Orbit Dial Hub + Orbiting App Satellites
                val orbitApps = state.activeDeckApps.take(6)
                BoxWithConstraints(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    val metrics = remember(maxWidth, maxHeight, prefs.iconSizeDp, orbitApps.size, prefs.showAppLabels) {
                        OrbitDialGeometry.computeMetrics(
                            availableWidthDp = maxWidth.value,
                            availableHeightDp = maxHeight.value,
                            requestedIconSizeDp = prefs.iconSizeDp,
                            itemCount = orbitApps.size,
                            showLabels = prefs.showAppLabels
                        )
                    }
                    val hubDiameter = metrics.hubDiameterDp.dp
                    val iconSize = metrics.iconSizeDp.dp
                    val orbitRadiusDp = metrics.orbitRadiusDp.dp
                    val labelWidth = metrics.labelWidthDp.dp
                    val labelHalfShiftDp = if (prefs.showAppLabels) 8.dp else 0.dp

                    val hubFace = when (prefs.centerHubFace) {
                        com.spinelauncher.data.CenterHubFace.PRIMARY -> OrbitHubFace.CLOCK
                        com.spinelauncher.data.CenterHubFace.MEDIA -> OrbitHubFace.MEDIA
                        com.spinelauncher.data.CenterHubFace.TIMER -> OrbitHubFace.TIMER
                        com.spinelauncher.data.CenterHubFace.WEATHER -> OrbitHubFace.WEATHER
                    }

                    var mediaClockElapsedMs by remember { mutableLongStateOf(SystemClock.elapsedRealtime()) }
                    LaunchedEffect(hubFace, state.nowPlaying) {
                        mediaClockElapsedMs = SystemClock.elapsedRealtime()
                        val np = state.nowPlaying
                        if (hubFace == OrbitHubFace.MEDIA && np != null && np.isPlaying) {
                            while (true) {
                                delay(250L)
                                mediaClockElapsedMs = SystemClock.elapsedRealtime()
                            }
                        }
                    }

                    val isMediaWavePlaying = hubFace == OrbitHubFace.MEDIA && state.nowPlaying?.isPlaying == true
                    val animatedWaveAmpDp by animateFloatAsState(
                        targetValue = if (isMediaWavePlaying) 2.4f else 0f,
                        animationSpec = tween(durationMillis = 360, easing = FastOutSlowInEasing),
                        label = "orbitHaloWaveAmp"
                    )

                    // Living Halo Progress Ring state (all 4 faces live: Timer, Music timeline, Weather temp/sky, Battery)
                    val targetHaloProgress = when {
                        state.isTimerRunning || hubFace == OrbitHubFace.TIMER ->
                            (state.timerSecondsRemaining / 900f).coerceIn(0.03f, 1f)
                        hubFace == OrbitHubFace.MEDIA ->
                            LivingHaloResolver.musicProgress(state.nowPlaying, mediaClockElapsedMs)
                        hubFace == OrbitHubFace.WEATHER ->
                            LivingHaloResolver.weatherProgress(state.weather)
                        else ->
                            (state.clockBattery.batteryPercent / 100f).coerceIn(0.05f, 1f)
                    }
                    val targetHaloColor = when {
                        state.isTimerRunning || hubFace == OrbitHubFace.TIMER -> Color(0xFFFB923C) // Warm Amber
                        hubFace == OrbitHubFace.MEDIA -> when {
                            state.nowPlaying?.isPlaying == true -> Color(0xFF4ADE80)
                            state.nowPlaying != null -> Color(0xFF4ADE80).copy(alpha = 0.52f)
                            else -> palette.inkMuted
                        }
                        hubFace == OrbitHubFace.WEATHER ->
                            Color(LivingHaloResolver.weatherColorArgb(state.weather))
                        state.clockBattery.isCharging -> Color(0xFF34D399) // Charging Emerald
                        state.clockBattery.batteryPercent <= 20 -> Color(0xFFFBBF24) // Low Battery Gold
                        else -> palette.accent // Material You Dynamic Halo Accent
                    }
                    val animatedHaloProgress by animateFloatAsState(
                        targetValue = targetHaloProgress,
                        animationSpec = if (isMediaWavePlaying) tween(durationMillis = 260, easing = LinearEasing)
                            else tween(durationMillis = 480, easing = FastOutSlowInEasing),
                        label = "livingHaloProgress"
                    )
                    val animatedHaloColor by animateColorAsState(
                        targetValue = targetHaloColor,
                        animationSpec = tween(durationMillis = 360),
                        label = "livingHaloColor"
                    )

                    // Subtle dashed orbital track ring + Living Halo Progress Arc around the Center Hub
                    Canvas(modifier = Modifier.size(orbitRadiusDp * 2f + 16.dp)) {
                        val ringRadius = orbitRadiusDp.toPx()
                        drawCircle(
                            color = palette.inkFaint.copy(alpha = 0.34f),
                            radius = ringRadius,
                            style = Stroke(
                                width = 1.25.dp.toPx(),
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 11f), 0f)
                            )
                        )
                        val glowColor = if (prefs.haloRingEnabled) animatedHaloColor else palette.ink
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    glowColor.copy(alpha = haloAlpha * if (prefs.haloRingEnabled) 0.56f else 0.28f),
                                    glowColor.copy(alpha = haloAlpha * if (prefs.haloRingEnabled) 0.16f else 0.06f),
                                    Color.Transparent
                                ),
                                radius = hubDiameter.toPx() * 0.96f
                            ),
                            radius = hubDiameter.toPx() * 0.96f
                        )

                        if (prefs.haloRingEnabled) {
                            val haloDiameterPx = hubDiameter.toPx() + 8.dp.toPx()
                            drawLivingHaloRing(
                                center = Offset(size.width / 2f, size.height / 2f),
                                haloDiameterPx = haloDiameterPx,
                                progress = animatedHaloProgress,
                                accentColor = animatedHaloColor,
                                trackColor = palette.glassBorder.copy(alpha = 0.45f),
                                bloomAlpha = (haloAlpha + 0.18f).coerceIn(0.24f, 0.48f),
                                trackStrokePx = 2.5.dp.toPx(),
                                bloomStrokePx = 8.5.dp.toPx(),
                                coreStrokePx = 3.4.dp.toPx(),
                                waveAmplitudePx = animatedWaveAmpDp.dp.toPx(),
                                wavePhaseRad = haloWavePhaseRad,
                                wavesPerFullCircle = 18f,
                                showPlayheadDot = hubFace == OrbitHubFace.MEDIA && state.nowPlaying != null
                            )
                        }
                    }

                    // 6 Orbiting App Satellites (Animated smoothly when switching Daily / Work / Chill!)
                    AnimatedContent(
                        targetState = state.activeDeckIndex to orbitApps,
                        transitionSpec = {
                            (fadeIn(tween(240)) + scaleIn(initialScale = 0.88f, animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy))) togetherWith
                                (fadeOut(tween(150)) + scaleOut(targetScale = 0.90f))
                        },
                        label = "orbitSatellites"
                    ) { (_, apps) ->
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            val count = apps.size.coerceAtLeast(1)
                            apps.forEachIndexed { idx, app ->
                                val angleDeg = -90.0 + (360.0 / count) * idx
                                val angleRad = angleDeg * PI / 180.0
                                val unreadCount = state.unreadCountsByPackage[app.packageName] ?: 0
                                val isFocused = state.expandedSubTrayAppId == app.id
                                val isDimmed = state.expandedSubTrayAppId != null && !isFocused

                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier
                                        .offset {
                                            val rPx = orbitRadiusDp.toPx()
                                            IntOffset(
                                                x = (cos(angleRad) * rPx).roundToInt(),
                                                y = (sin(angleRad) * rPx + labelHalfShiftDp.toPx()).roundToInt()
                                            )
                                        }
                                        .width(labelWidth)
                                ) {
                                    MonochromeGlassIcon(
                                        app = app,
                                        iconCache = iconCache,
                                        size = iconSize,
                                        cornerRadius = (metrics.iconSizeDp * 0.30f).dp,
                                        shapeStyle = prefs.iconShapeStyle,
                                        colorStyle = prefs.iconColorStyle,
                                        renderStyle = prefs.iconRenderStyle,
                                        iconPackPackage = prefs.iconPackPackage,
                                        useBespokeVectors = prefs.useBespokeVectors,
                                        hasUnreadDot = unreadCount > 0,
                                        unreadCount = unreadCount,
                                        badgeStyle = prefs.notificationBadgeStyle,
                                        isFocused = isFocused,
                                        isDimmed = isDimmed,
                                        railSide = prefs.railSide,
                                        onClick = { onLaunchApp(app) },
                                        onLongClick = { onToggleSubTray(app) }
                                    )
                                    if (prefs.showAppLabels) {
                                        Spacer(modifier = Modifier.height(3.dp))
                                        val labelPillShape = RoundedCornerShape(999.dp)
                                        Box(
                                            modifier = Modifier
                                                .clip(labelPillShape)
                                                .background(
                                                    if (palette.isLight) palette.glassSurface.copy(alpha = 0.72f)
                                                    else Color.Black.copy(alpha = 0.30f)
                                                )
                                                .padding(horizontal = 5.dp, vertical = 1.5.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = app.label,
                                                color = if (isDimmed) palette.inkFaint else palette.ink,
                                                style = TextStyle(
                                                    fontSize = 10.sp,
                                                    lineHeight = 12.sp,
                                                    fontWeight = if (palette.isLight) FontWeight.SemiBold else FontWeight.Medium,
                                                    shadow = adaptiveTextShadow(palette.isLight)
                                                ),
                                                textAlign = TextAlign.Center,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Center Living Ambient Glass Hub
                    // Tap (Clock) -> T9 Quick-Dial | Swipe L/R -> Spin Decks | Swipe U/D or tap dots -> Flip Hub Face!
                    var hubSwipeAccumX by remember { mutableFloatStateOf(0f) }
                    var hubSwipedX by remember { mutableStateOf(false) }
                    var hubSwipeAccumY by remember { mutableFloatStateOf(0f) }
                    var hubSwipedY by remember { mutableStateOf(false) }

                    fun cycleHubFace(delta: Int) {
                        onCycleCenterHubFace(delta)
                    }

                    val orbGlassBrush = remember(state.isLightMode, palette.glassCard, animatedHaloColor) {
                        Brush.verticalGradient(
                            colors = if (state.isLightMode) {
                                listOf(
                                    Color.White.copy(alpha = 0.84f),
                                    palette.glassCard.copy(alpha = 0.92f)
                                )
                            } else {
                                listOf(
                                    Color(0xFF1E2636).copy(alpha = 0.88f),
                                    Color(0xFF0E131D).copy(alpha = 0.94f)
                                )
                            }
                        )
                    }

                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(hubDiameter)
                            .shadow(20.dp, CircleShape, ambientColor = palette.glassDropHalo, spotColor = palette.glassDropHalo)
                            .clip(CircleShape)
                            .background(orbGlassBrush)
                            .then(
                                if (!prefs.haloRingEnabled) {
                                    Modifier.border(1.25.dp, palette.glassBorder, CircleShape)
                                } else {
                                    Modifier
                                }
                            )
                            .pointerInput(state.activeDeckIndex) {
                                detectHorizontalDragGestures(
                                    onDragStart = {
                                        hubSwipeAccumX = 0f
                                        hubSwipedX = false
                                    },
                                    onDragEnd = {
                                        hubSwipeAccumX = 0f
                                        hubSwipedX = false
                                    },
                                    onHorizontalDrag = { change, amount ->
                                        hubSwipeAccumX += amount
                                        if (!hubSwipedX) {
                                            if (hubSwipeAccumX < -36f) {
                                                change.consume()
                                                hubSwipedX = true
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                onCycleDeck(1)
                                            } else if (hubSwipeAccumX > 36f) {
                                                change.consume()
                                                hubSwipedX = true
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                onCycleDeck(-1)
                                            }
                                        }
                                    }
                                )
                            }
                            .pointerInput(Unit) {
                                detectVerticalDragGestures(
                                    onDragStart = {
                                        hubSwipeAccumY = 0f
                                        hubSwipedY = false
                                    },
                                    onDragEnd = {
                                        hubSwipeAccumY = 0f
                                        hubSwipedY = false
                                    },
                                    onVerticalDrag = { change, amount ->
                                        hubSwipeAccumY += amount
                                        if (!hubSwipedY) {
                                            if (hubSwipeAccumY < -28f) {
                                                change.consume()
                                                hubSwipedY = true
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                cycleHubFace(1)
                                            } else if (hubSwipeAccumY > 28f) {
                                                change.consume()
                                                hubSwipedY = true
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                cycleHubFace(-1)
                                            }
                                        }
                                    }
                                )
                            }
                            .combinedClickable(
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    when (hubFace) {
                                        OrbitHubFace.CLOCK -> onOpenDrawer()
                                        OrbitHubFace.MEDIA -> onOpenMusicAppOrPicker()
                                        OrbitHubFace.TIMER -> onExecuteQuickAction(QuickActionType.TIMER)
                                        OrbitHubFace.WEATHER -> onOpenWeatherAppOrPicker()
                                    }
                                },
                                onLongClick = {
                                    when (hubFace) {
                                        OrbitHubFace.MEDIA -> {
                                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                            onOpenMusicAppPicker()
                                        }
                                        OrbitHubFace.WEATHER -> {
                                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                            onOpenWeatherAppPicker()
                                        }
                                        else -> Unit
                                    }
                                }
                            )
                    ) {
                        val showHubMusicArt = hubFace == OrbitHubFace.MEDIA && state.nowPlaying?.albumArt != null
                        if (showHubMusicArt) {
                            state.nowPlaying?.albumArt?.let { art ->
                                Image(
                                    bitmap = art.asImageBitmap(),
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
                                                    Color.Black.copy(alpha = 0.42f),
                                                    Color.Black.copy(alpha = 0.68f)
                                                )
                                            )
                                        )
                                )
                            }
                        }

                        AnimatedContent(
                            targetState = hubFace,
                            transitionSpec = {
                                (fadeIn(tween(200)) + scaleIn(initialScale = 0.92f)) togetherWith
                                    (fadeOut(tween(130)) + scaleOut(targetScale = 0.94f))
                            },
                            label = "livingHubFace",
                            modifier = Modifier.padding(
                                start = if (hubFace == OrbitHubFace.MEDIA) 4.dp else 10.dp,
                                end = if (hubFace == OrbitHubFace.MEDIA) 4.dp else 10.dp,
                                top = 10.dp,
                                bottom = 22.dp
                            )
                        ) { face ->
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                when (face) {
                                    OrbitHubFace.CLOCK -> {
                                        val clockSp = minOf(prefs.clockSizeSp * 0.62f, metrics.hubDiameterDp * 0.29f)
                                            .coerceIn(26f, 42f)
                                        Text(
                                            text = state.clockBattery.timeText,
                                            color = palette.ink,
                                            fontSize = clockSp.sp,
                                            fontWeight = FontWeight.Light,
                                            letterSpacing = (-1.5).sp,
                                            maxLines = 1,
                                            softWrap = false
                                        )
                                        Spacer(modifier = Modifier.height(3.dp))
                                        val cleanDate = remember(state.clockBattery.dateText) {
                                            val parts = state.clockBattery.dateText.trim().split(Regex("\\s+"))
                                            if (parts.size >= 3) {
                                                val day = parts[0].lowercase().replaceFirstChar { it.uppercase() }.trimEnd(',', '·')
                                                val mon = parts[1].lowercase().replaceFirstChar { it.uppercase() }
                                                "$day, $mon ${parts[2]}"
                                            } else {
                                                state.clockBattery.dateText
                                            }
                                        }
                                        val subInfo = buildString {
                                            append(cleanDate)
                                            val w = state.weather
                                            if (w != null) {
                                                append(" • ${w.tempDisplay}°")
                                            } else {
                                                append(" • ${state.clockBattery.batteryPercent}%")
                                                if (state.clockBattery.isCharging) append(" ⚡")
                                            }
                                        }
                                        Text(
                                            text = subInfo,
                                            color = palette.inkMuted,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Medium,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }

                                    OrbitHubFace.MEDIA -> {
                                        val nowPlaying = state.nowPlaying
                                        if (nowPlaying != null) {
                                            val hasArt = nowPlaying.albumArt != null
                                            val titleInk = if (hasArt) Color.White else palette.ink
                                            val artistInk = if (hasArt) Color.White.copy(alpha = 0.78f) else palette.inkMuted
                                            val skipBg = if (hasArt) Color.Black.copy(alpha = 0.40f) else palette.glassSurface
                                            val skipBorder = if (hasArt) Color.White.copy(alpha = 0.24f) else palette.glassBorder
                                            val skipTint = if (hasArt) Color.White else palette.ink
                                            val hubDp = metrics.hubDiameterDp.dp
                                            val playSize = (hubDp * 0.34f).coerceIn(38.dp, 46.dp)
                                            val skipSize = (hubDp * 0.24f).coerceIn(26.dp, 34.dp)

                                            Text(
                                                text = nowPlaying.title,
                                                color = titleInk,
                                                fontSize = 12.5.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                maxLines = 1,
                                                textAlign = TextAlign.Center,
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(horizontal = 12.dp)
                                                    .basicMarquee()
                                            )
                                            if (nowPlaying.artist.isNotBlank()) {
                                                Text(
                                                    text = nowPlaying.artist,
                                                    color = artistInk,
                                                    fontSize = 10.sp,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                    textAlign = TextAlign.Center,
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .padding(horizontal = 14.dp)
                                                )
                                            }
                                            Spacer(modifier = Modifier.height(7.dp))
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(skipSize)
                                                        .clip(CircleShape)
                                                        .background(skipBg)
                                                        .border(0.75.dp, skipBorder, CircleShape)
                                                        .clickable {
                                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                            onMediaSkipPrev()
                                                        },
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Outlined.SkipPrevious,
                                                        contentDescription = "Previous",
                                                        tint = skipTint,
                                                        modifier = Modifier.size(19.dp)
                                                    )
                                                }
                                                Box(
                                                    modifier = Modifier
                                                        .size(playSize)
                                                        .clip(CircleShape)
                                                        .background(palette.accent)
                                                        .border(1.dp, Color.White.copy(alpha = 0.32f), CircleShape)
                                                        .clickable {
                                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                            onMediaPlayPause()
                                                        },
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Icon(
                                                        imageVector = if (nowPlaying.isPlaying) Icons.Outlined.Pause else Icons.Outlined.PlayArrow,
                                                        contentDescription = if (nowPlaying.isPlaying) "Pause" else "Play",
                                                        tint = palette.onAccent,
                                                        modifier = Modifier.size(24.dp)
                                                    )
                                                }
                                                Box(
                                                    modifier = Modifier
                                                        .size(skipSize)
                                                        .clip(CircleShape)
                                                        .background(skipBg)
                                                        .border(0.75.dp, skipBorder, CircleShape)
                                                        .clickable {
                                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                            onMediaSkipNext()
                                                        },
                                                    contentAlignment = Alignment.Center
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
                                                modifier = Modifier
                                                    .size(38.dp)
                                                    .clip(CircleShape)
                                                    .background(palette.accentContainer)
                                                    .border(0.75.dp, palette.accent.copy(alpha = 0.35f), CircleShape),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Outlined.MusicNote,
                                                    contentDescription = "Music",
                                                    tint = palette.onAccentContainer,
                                                    modifier = Modifier.size(21.dp)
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
                                                modifier = Modifier.padding(horizontal = 8.dp)
                                            )
                                            Spacer(modifier = Modifier.height(2.dp))
                                            if (!state.notificationServiceConnected) {
                                                Text(
                                                    text = "Enable access",
                                                    color = palette.accent,
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    maxLines = 1,
                                                    modifier = Modifier
                                                        .clip(RoundedCornerShape(999.dp))
                                                        .clickable {
                                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                            onOpenNotificationAccess()
                                                        }
                                                        .padding(horizontal = 6.dp, vertical = 1.dp)
                                                )
                                            } else {
                                                Text(
                                                    text = if (state.preferredMusicApp != null) "Tap to open • Hold to swap" else "Tap to choose",
                                                    color = palette.inkMuted,
                                                    fontSize = 9.5.sp,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                    textAlign = TextAlign.Center,
                                                    modifier = Modifier.padding(horizontal = 8.dp)
                                                )
                                            }
                                        }
                                    }

                                    OrbitHubFace.TIMER -> {
                                        val mins = state.timerSecondsRemaining / 60
                                        val secs = state.timerSecondsRemaining % 60
                                        Text(
                                            text = if (state.isTimerRunning) "FOCUS ACTIVE" else "FOCUS TIMER",
                                            color = animatedHaloColor,
                                            fontSize = 9.5.sp,
                                            letterSpacing = 1.4.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        Spacer(modifier = Modifier.height(3.dp))
                                        Text(
                                            text = "%02d:%02d".format(mins, secs),
                                            color = palette.ink,
                                            fontSize = 32.sp,
                                            fontWeight = FontWeight.ExtraLight,
                                            letterSpacing = (-1).sp,
                                            maxLines = 1
                                        )
                                        Spacer(modifier = Modifier.height(5.dp))
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = if (state.isTimerRunning) "Tap to pause" else "Tap to start",
                                                color = palette.inkMuted,
                                                fontSize = 10.sp
                                            )
                                            if (state.timerSecondsRemaining != 900) {
                                                Text(
                                                    text = "Reset",
                                                    color = palette.ink,
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    modifier = Modifier.clickable {
                                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                        onResetTimer()
                                                    }
                                                )
                                            }
                                        }
                                    }

                                    OrbitHubFace.WEATHER -> {
                                        val w = state.weather
                                        if (w != null) {
                                            Text(
                                                text = "${w.tempDisplay}°",
                                                color = palette.ink,
                                                fontSize = 36.sp,
                                                fontWeight = FontWeight.ExtraLight,
                                                maxLines = 1
                                            )
                                            Text(
                                                text = w.condition,
                                                color = palette.inkMuted,
                                                fontSize = 11.sp,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Spacer(modifier = Modifier.height(3.dp))
                                            Text(
                                                text = "H:${w.highDisplay}°  L:${w.lowDisplay}°",
                                                color = palette.inkFaint,
                                                fontSize = 10.sp,
                                                maxLines = 1
                                            )
                                        } else {
                                            Text(
                                                text = state.preferredWeatherAppLabel ?: "WEATHER",
                                                color = animatedHaloColor,
                                                fontSize = 10.sp,
                                                letterSpacing = 1.1.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = if (state.preferredWeatherAppLabel != null) "Tap to open" else "Tap to pick app",
                                                color = palette.ink,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Medium
                                            )
                                            Spacer(modifier = Modifier.height(3.dp))
                                            Text(
                                                text = "Set city",
                                                color = palette.accent,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(999.dp))
                                                    .clickable {
                                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                        onRefreshWeatherOrSettings()
                                                    }
                                                    .padding(horizontal = 6.dp, vertical = 1.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Subtle 4-dot face indicator at bottom rim of the orb (tap to flip!)
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(bottom = 10.dp)
                                .clip(RoundedCornerShape(999.dp))
                                .clickable {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    cycleHubFace(1)
                                }
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            OrbitHubFace.entries.forEach { dotFace ->
                                val active = dotFace == hubFace
                                Box(
                                    modifier = Modifier
                                        .size(if (active) 5.5.dp else 4.dp)
                                        .clip(CircleShape)
                                        .background(
                                            when {
                                                showHubMusicArt && active -> Color.White
                                                showHubMusicArt -> Color.White.copy(alpha = 0.45f)
                                                active -> animatedHaloColor
                                                else -> palette.inkFaint
                                            }
                                        )
                                )
                            }
                        }
                    }
                }

                // 4. Refined Seamless Frosted Bottom Shortcut Dock (long-press any shortcut to customize!)
                if (prefs.enabledQuickActions.isNotEmpty()) {
                    OrbitQuickActionsRow(
                        state = state,
                        iconCache = iconCache,
                        onExecuteDockSlot = onExecuteDockSlot,
                        onCustomizeDockSlot = onCustomizeDockSlot
                    )
                }
            }

            // 5. Long-Press Satellite Sub-Tray & Notification Peek Card (with outside-tap dismissal scrim)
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
                            .background(Color.Black.copy(alpha = if (state.isLightMode) 0.14f else 0.34f))
                            .clickable(onClick = onCloseSubTray)
                            .padding(horizontal = 20.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(modifier = Modifier.clickable(enabled = false) {}) {
                            OrbitSubTrayCard(
                                primaryApp = focusedApp,
                                subApps = state.subTrayApps,
                                shortcuts = state.subTrayShortcuts,
                                notification = activeNotif,
                                state = state,
                                iconCache = iconCache,
                                onLaunchApp = onLaunchApp,
                                onLaunchShortcut = onLaunchShortcut,
                                onCustomizeSubTray = { onCustomizeSubTray(focusedApp.id) },
                                onDismissNotification = onDismissNotification,
                                onClose = onCloseSubTray
                            )
                        }
                    }
                }
            }

            // 6. Live Elastic Google Discover Pull-Out Pill
            if (animatedFeedPull > 0.03f) {
                val ready = animatedFeedPull >= 0.85f
                val pillShape = RoundedCornerShape(999.dp)
                val pillBg = if (ready) palette.accentContainer else palette.glassCard
                val pillFg = if (ready) palette.onAccentContainer else palette.ink
                val pillSub = if (ready) palette.onAccentContainer.copy(alpha = 0.80f) else palette.inkMuted

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .padding(start = (12f + animatedFeedPull * 28f).dp)
                        .shadow(12.dp, pillShape, ambientColor = palette.glassDropHalo, spotColor = palette.glassDropHalo)
                        .clip(pillShape)
                        .background(pillBg)
                        .border(1.dp, if (ready) palette.accent else palette.glassBorder, pillShape)
                        .padding(start = 10.dp, end = 16.dp, top = 9.dp, bottom = 9.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .border(1.5.dp, pillFg.copy(alpha = if (ready) 0.9f else 0.45f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("G", color = pillFg, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text("Google Discover", color = pillFg, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
                        Text(if (ready) "Release to open ✓" else "Keep swiping →", color = pillSub, fontSize = 10.5.sp)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun OrbitQuickActionsRow(
    state: LauncherUiState,
    iconCache: MonochromeIconCache,
    onExecuteDockSlot: (DockSlotTarget) -> Unit,
    onCustomizeDockSlot: (String) -> Unit
) {
    val palette = LocalSpinePalette.current
    val haptic = LocalHapticFeedback.current
    val prefs = state.prefs
    val dockShape = RoundedCornerShape(999.dp)
    val itemShape = RoundedCornerShape(999.dp)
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
            .shadow(10.dp, dockShape, ambientColor = palette.glassDropHalo, spotColor = palette.glassDropHalo)
            .clip(dockShape)
            .background(palette.glassCard.copy(alpha = if (palette.isLight) 0.88f else 0.74f))
            .border(0.9.dp, palette.glassBorder, dockShape)
            .padding(vertical = 6.dp)
    ) {
        LazyRow(
            contentPadding = PaddingValues(horizontal = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(7.dp),
            modifier = Modifier
                .fillMaxWidth()
                .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
                .drawWithContent {
                    drawContent()
                    val fadePx = 14.dp.toPx().coerceAtMost(size.width * 0.10f)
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
                }
        ) {
            itemsIndexed(orderedActions, key = { idx, a -> "orbit_dock_${idx}_${a.name}" }) { idx, defaultAction ->
                val slotKey = "dock_$idx"
                val target = DockSlotTarget.decode(prefs.customDockSlots[slotKey])
                    ?: DockSlotTarget.Action(defaultAction)
                val customApp = (target as? DockSlotTarget.App)?.let { appsById[it.appId] }

                if (customApp != null) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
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
                            .padding(horizontal = 10.dp, vertical = 7.dp)
                    ) {
                        MonochromeGlassIcon(
                            app = customApp,
                            iconCache = iconCache,
                            size = 18.dp,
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
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = customApp.label,
                            color = palette.ink,
                            fontSize = 11.5.sp,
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
                        else -> false
                    }
                    val labelText = when (action) {
                        QuickActionType.TIMER -> {
                            if (state.isTimerRunning || state.timerSecondsRemaining != 15 * 60) {
                                String.format(Locale.US, "%d:%02d", state.timerSecondsRemaining / 60, state.timerSecondsRemaining % 60)
                            } else "Timer"
                        }
                        QuickActionType.TORCH -> if (state.isTorchOn) "Torch" else "Torch"
                        QuickActionType.CAMERA -> "Cam"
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
                    }
                    val highlighted = (action == QuickActionType.TORCH && state.isTorchOn) ||
                        (action == QuickActionType.TIMER && state.isTimerRunning)
                    val bg = when {
                        highlighted -> palette.accentContainer
                        isActive -> palette.glassCard
                        else -> palette.glassSurface.copy(alpha = if (palette.isLight) 0.80f else 0.56f)
                    }
                    val fg = if (highlighted) palette.onAccentContainer else palette.ink
                    val borderColor = if (highlighted) palette.accent.copy(alpha = 0.50f) else palette.glassBorder

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(itemShape)
                            .background(bg)
                            .border(if (highlighted) 1.dp else 0.75.dp, borderColor, itemShape)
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
                            .padding(horizontal = 12.dp, vertical = 7.dp)
                    ) {
                        Icon(icon, action.label, tint = fg, modifier = Modifier.size(14.5.dp))
                        Spacer(modifier = Modifier.width(5.5.dp))
                        Text(
                            text = labelText,
                            color = fg,
                            fontSize = 11.5.sp,
                            fontWeight = if (highlighted) FontWeight.SemiBold else FontWeight.Medium,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun OrbitSubTrayCard(
    primaryApp: AppEntry,
    subApps: List<AppEntry>,
    shortcuts: List<ShortcutSearchResult>,
    notification: com.spinelauncher.data.NotificationPeekItem?,
    state: LauncherUiState,
    iconCache: MonochromeIconCache,
    onLaunchApp: (AppEntry) -> Unit,
    onLaunchShortcut: (ShortcutSearchResult) -> Unit,
    onCustomizeSubTray: () -> Unit,
    onDismissNotification: (String) -> Unit,
    onClose: () -> Unit
) {
    val palette = LocalSpinePalette.current
    val prefs = state.prefs
    val shape = RoundedCornerShape(24.dp)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(16.dp, shape, ambientColor = palette.glassDropHalo, spotColor = palette.glassDropHalo)
            .clip(shape)
            .background(palette.glassCard)
            .border(1.dp, palette.glassBorder, shape)
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = primaryApp.label.uppercase(),
                color = palette.inkMuted,
                fontSize = 11.sp,
                letterSpacing = 1.4.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.weight(1f)
            )
            Icon(
                imageVector = Icons.Outlined.Edit,
                contentDescription = "Pin Sub-Apps",
                tint = palette.inkMuted,
                modifier = Modifier.size(16.dp).clickable(onClick = onCustomizeSubTray)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Icon(
                imageVector = Icons.Outlined.Close,
                contentDescription = "Close",
                tint = palette.inkMuted,
                modifier = Modifier.size(17.dp).clickable(onClick = onClose)
            )
        }

        if (subApps.isNotEmpty()) {
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                subApps.forEach { subApp ->
                    val subUnread = state.unreadCountsByPackage[subApp.packageName] ?: 0
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.width(68.dp)) {
                        MonochromeGlassIcon(
                            app = subApp,
                            iconCache = iconCache,
                            size = 46.dp,
                            cornerRadius = 14.dp,
                            shapeStyle = prefs.iconShapeStyle,
                            colorStyle = prefs.iconColorStyle,
                            renderStyle = prefs.iconRenderStyle,
                            iconPackPackage = prefs.iconPackPackage,
                            useBespokeVectors = prefs.useBespokeVectors,
                            unreadCount = subUnread,
                            badgeStyle = prefs.notificationBadgeStyle,
                            railSide = prefs.railSide,
                            onClick = { onLaunchApp(subApp) }
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = subApp.label,
                            color = palette.inkMuted,
                            fontSize = 10.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }

        if (shortcuts.isNotEmpty()) {
            Spacer(modifier = Modifier.height(10.dp))
            if (subApps.isNotEmpty()) {
                HorizontalDivider(thickness = 0.75.dp, color = palette.divider)
                Spacer(modifier = Modifier.height(8.dp))
            }
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                shortcuts.take(5).forEach { sc ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(palette.glassSurface)
                            .border(0.75.dp, palette.glassBorder, RoundedCornerShape(12.dp))
                            .clickable { onLaunchShortcut(sc) }
                            .padding(horizontal = 12.dp, vertical = 9.dp)
                    ) {
                        Icon(Icons.Outlined.Bolt, null, tint = palette.inkMuted, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(sc.label, color = palette.ink, fontSize = 12.5.sp, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        } else if (subApps.isEmpty() && notification == null) {
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(palette.glassSurface)
                    .border(0.75.dp, palette.glassBorder, RoundedCornerShape(12.dp))
                    .clickable { onLaunchApp(primaryApp) }
                    .padding(horizontal = 12.dp, vertical = 10.dp)
            ) {
                Icon(Icons.AutoMirrored.Outlined.OpenInNew, null, tint = palette.inkMuted, modifier = Modifier.size(15.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Open ${primaryApp.label}", color = palette.ink, fontSize = 12.5.sp, fontWeight = FontWeight.Medium)
            }
        }

        if (notification != null) {
            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(thickness = 0.75.dp, color = palette.divider)
            Spacer(modifier = Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(notification.title, color = palette.ink, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(notification.text, color = palette.inkMuted, fontSize = 12.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                }
                IconButton(onClick = { onLaunchApp(primaryApp) }, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.AutoMirrored.Outlined.OpenInNew, "Open", tint = palette.ink, modifier = Modifier.size(16.dp))
                }
                if (notification.isClearable) {
                    IconButton(onClick = { onDismissNotification(notification.key) }, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Outlined.Check, "Dismiss", tint = palette.ink, modifier = Modifier.size(16.dp))
                    }
                }
            }
        }
    }
}
