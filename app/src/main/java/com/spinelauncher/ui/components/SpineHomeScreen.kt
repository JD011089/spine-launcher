package com.spinelauncher.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.systemGestureExclusion
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.displayCutoutPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.spinelauncher.LauncherUiState
import com.spinelauncher.data.AppEntry
import com.spinelauncher.data.DockSlotTarget
import com.spinelauncher.data.IconColorStyle
import com.spinelauncher.data.IconRenderStyle
import com.spinelauncher.data.IconShapeStyle
import com.spinelauncher.data.MonochromeIconCache
import com.spinelauncher.data.NotificationPeekItem
import com.spinelauncher.data.QuickActionType
import com.spinelauncher.data.RailSide
import com.spinelauncher.data.ShortcutSearchResult
import com.spinelauncher.data.SpineWidgetHostManager
import com.spinelauncher.ui.theme.LocalSpinePalette
import com.spinelauncher.ui.theme.WallpaperLegibilityVignette
import com.spinelauncher.ui.theme.adaptiveTextShadow
import kotlinx.coroutines.delay

@Composable
fun SpineHomeScreen(
    state: LauncherUiState,
    iconCache: MonochromeIconCache,
    widgetHostManager: SpineWidgetHostManager,
    onLaunchApp: (AppEntry) -> Unit,
    onLaunchPackage: (String) -> Unit,
    onLaunchShortcut: (ShortcutSearchResult) -> Unit,
    onOpenMusicFallback: () -> Unit,
    onOpenCalendarEvent: (Long?) -> Unit,
    onRefreshWeatherOrSettings: () -> Unit,
    onOpenAlertDigest: () -> Unit,
    onMediaPlayPause: () -> Unit,
    onMediaSkipNext: () -> Unit,
    onMediaSkipPrev: () -> Unit,
    onCycleCanvasMode: (Int) -> Unit,
    onPickWidget: () -> Unit,
    onClearWidget: () -> Unit,
    onOpenQuickNoteEditor: () -> Unit,
    onExecuteQuickAction: (QuickActionType) -> Unit,
    onExecuteDockSlot: (DockSlotTarget) -> Unit,
    onCustomizeDockSlot: (String) -> Unit,
    onResetTimer: () -> Unit,
    onToggleTask: (String) -> Unit,
    onDeleteTask: (String) -> Unit,
    onOpenAddTaskDialog: () -> Unit,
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
    val railSide = prefs.railSide
    val activeDeckName = state.decks.getOrNull(state.activeDeckIndex)?.name ?: "Daily"

    var showDeckToast by remember { mutableStateOf(false) }
    var lastDeckIdx by remember { mutableStateOf(state.activeDeckIndex) }
    LaunchedEffect(state.activeDeckIndex) {
        if (state.activeDeckIndex != lastDeckIdx) {
            lastDeckIdx = state.activeDeckIndex
            showDeckToast = true
            delay(1100)
            showDeckToast = false
        }
    }

    var verticalDragAccum by remember { mutableFloatStateOf(0f) }
    var verticalGestureFired by remember { mutableStateOf(false) }
    var feedPullProgress by remember { mutableFloatStateOf(0f) }
    var feedPullHapticTriggered by remember { mutableStateOf(false) }

    val animatedFeedPull by androidx.compose.animation.core.animateFloatAsState(
        targetValue = feedPullProgress,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "feedPull"
    )

    Box(modifier = modifier.fillMaxSize()) {
        if (prefs.wallpaperVignette) {
            WallpaperLegibilityVignette(
                isLight = state.isLightMode,
                railSide = railSide,
                strength = prefs.glassStrength
            )
        }

        val topInsetModifier = if (prefs.hideStatusBar) {
            Modifier.displayCutoutPadding().padding(top = 6.dp)
        } else {
            Modifier.statusBarsPadding()
        }

        BoxWithConstraints(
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
                            if (shouldLaunch) {
                                onOpenGoogleFeed()
                            }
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
            // Strict top safe zone guarantees rail & bottom canvas NEVER climb into TopDeckHeader
            val totalRailSlots = (state.activeDeckUpperApps.size + state.pinnedAnchorApps.size).coerceAtLeast(1)
            val dividerExtraDp = if (state.pinnedAnchorApps.isNotEmpty()) 22f else 0f
            val labelExtraDp = if (prefs.showAppLabels) 17f else 0f
            val topSafeReserveDp = maxOf(maxHeight.value * 0.35f, prefs.clockSizeSp + 186f).coerceIn(224f, 300f)
            val maxLowerBandDp = (maxHeight.value - topSafeReserveDp).coerceAtLeast(240f)
            // Keep bottom offset reasonable so lifting the rail never shoves icons into the top header
            val minNeededRailDp = totalRailSlots * (38f + labelExtraDp) + (totalRailSlots - 1) * 4f + dividerExtraDp
            val effectiveBottomOffsetDp = prefs.railBottomOffsetDp
                .coerceAtMost((maxLowerBandDp - minNeededRailDp).coerceAtLeast(22f))
                .coerceAtLeast(22f)
            val availableRailHeightDp = (maxLowerBandDp - effectiveBottomOffsetDp - dividerExtraDp).coerceAtLeast(180f)
            val baseSpacingDp = if (prefs.showAppLabels) 6f else 9f
            val maxSlotIconDp = ((availableRailHeightDp - baseSpacingDp * (totalRailSlots - 1)) / totalRailSlots) - labelExtraDp
            val effectiveIconSizeDp = prefs.iconSizeDp.coerceAtMost(maxSlotIconDp).coerceIn(36f, 54f)
            val effectiveSpacingDp = if (maxSlotIconDp < prefs.iconSizeDp) {
                (baseSpacingDp - 2f).coerceAtLeast(4f)
            } else {
                baseSpacingDp
            }

            // 1. Clean Editorial Top Header: Clock + Title-Case Metadata + Single-Row Deck Pills
            val railColumnWidthDp = effectiveIconSizeDp + 16f
            val canvasRailClearance = (railColumnWidthDp + 38f).dp
            val headerRailClearance = (railColumnWidthDp + 44f).dp

            TopDeckHeader(
                clockBattery = state.clockBattery,
                clockSizeSp = prefs.clockSizeSp,
                weather = state.weather,
                decks = state.decks,
                activeDeckIndex = state.activeDeckIndex,
                railSide = railSide,
                onSelectDeck = onSelectDeck,
                onEditDeckDirect = onEditDeckDirect,
                modifier = Modifier
                    .align(if (railSide == RailSide.RIGHT) Alignment.TopStart else Alignment.TopEnd)
                    .padding(
                        start = if (railSide == RailSide.RIGHT) 20.dp else headerRailClearance,
                        end = if (railSide == RailSide.RIGHT) headerRailClearance else 20.dp,
                        top = 14.dp,
                        bottom = 12.dp
                    )
            )

            // 1b. Discreet Opposite-Corner Utility Controls (G / Alerts / Settings — matches Thumb Arc & Orbit Dial)
            Row(
                horizontalArrangement = Arrangement.spacedBy(7.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .align(if (railSide == RailSide.RIGHT) Alignment.TopEnd else Alignment.TopStart)
                    .padding(horizontal = 18.dp, vertical = 14.dp)
            ) {
                val pillShape = RoundedCornerShape(999.dp)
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

            // 2. Dual Independently-Scrollable Bottom Canvas (Strict clearance from Top Header & Spine rail!)
            SpineLeftCanvas(
                state = state,
                iconCache = iconCache,
                widgetHostManager = widgetHostManager,
                onCycleCanvasMode = onCycleCanvasMode,
                onOpenCalendarEvent = onOpenCalendarEvent,
                onOpenMusicFallback = onOpenMusicFallback,
                onOpenQuickNoteEditor = onOpenQuickNoteEditor,
                onExecuteQuickAction = onExecuteQuickAction,
                onExecuteDockSlot = onExecuteDockSlot,
                onCustomizeDockSlot = onCustomizeDockSlot,
                onResetTimer = onResetTimer,
                onToggleTask = onToggleTask,
                onDeleteTask = onDeleteTask,
                onOpenAddTaskDialog = onOpenAddTaskDialog,
                onMediaPlayPause = onMediaPlayPause,
                onMediaSkipNext = onMediaSkipNext,
                onMediaSkipPrev = onMediaSkipPrev,
                onOpenPackage = onLaunchPackage,
                onRefreshWeatherOrSettings = onRefreshWeatherOrSettings,
                onPickWidget = onPickWidget,
                onClearWidget = onClearWidget,
                modifier = Modifier
                    .align(if (railSide == RailSide.RIGHT) Alignment.BottomStart else Alignment.BottomEnd)
                    .heightIn(max = (maxLowerBandDp - 24f).coerceAtLeast(180f).dp)
                    .padding(
                        start = if (railSide == RailSide.RIGHT) 16.dp else canvasRailClearance,
                        end = if (railSide == RailSide.RIGHT) canvasRailClearance else 16.dp,
                        bottom = 26.dp
                    )
            )

            // 3. Whisper Deck Switch Toast
            AnimatedVisibility(
                visible = showDeckToast,
                enter = fadeIn(tween(160)),
                exit = fadeOut(tween(240)),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 6.dp)
            ) {
                Text(
                    text = "${activeDeckName.uppercase()} DECK",
                    color = palette.inkMuted,
                    fontSize = 10.sp,
                    letterSpacing = 2.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            // 4. Right/Left Icon Spine: Morphing Upper Deck + Stationary Pinned Anchor Slots at Bottom!
            val railAlignment = if (railSide == RailSide.RIGHT) Alignment.BottomEnd else Alignment.BottomStart
            var railSwipeAccum by remember { mutableFloatStateOf(0f) }
            var railSwiped by remember { mutableStateOf(false) }

            Row(
                modifier = Modifier
                    .align(railAlignment)
                    .padding(
                        start = if (railSide == RailSide.LEFT) 4.dp else 0.dp,
                        end = if (railSide == RailSide.RIGHT) 4.dp else 0.dp,
                        bottom = effectiveBottomOffsetDp.dp
                    )
                    .systemGestureExclusion { layoutCoords ->
                        // Android caps edge exclusion at 200dp per side; prioritize the bottom thumb zone
                        val h = layoutCoords.size.height.toFloat()
                        val w = layoutCoords.size.width.toFloat()
                        val band = minOf(h, 580f)
                        androidx.compose.ui.geometry.Rect(
                            left = 0f,
                            top = (h - band).coerceAtLeast(0f),
                            right = w,
                            bottom = h
                        )
                    },
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                if (railSide == RailSide.LEFT) {
                    DeckEdgeBars(
                        activeIndex = state.activeDeckIndex,
                        onSelectDeck = { idx ->
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onSelectDeck(idx)
                        },
                        onSwipeDeck = { delta ->
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onCycleDeck(delta)
                        }
                    )
                }

                val iconSize = effectiveIconSizeDp.dp
                val corner = (effectiveIconSizeDp * 0.30f).dp
                val itemSpacing = effectiveSpacingDp.dp

                Column(
                    verticalArrangement = Arrangement.spacedBy(itemSpacing),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.pointerInput(state.activeDeckIndex) {
                        detectVerticalDragGestures(
                            onDragStart = {
                                railSwipeAccum = 0f
                                railSwiped = false
                            },
                            onDragEnd = {
                                railSwipeAccum = 0f
                                railSwiped = false
                            },
                            onVerticalDrag = { _, dy ->
                                railSwipeAccum += dy
                                if (!railSwiped) {
                                    if (railSwipeAccum < -44f) {
                                        railSwiped = true
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onCycleDeck(1)
                                    } else if (railSwipeAccum > 44f) {
                                        railSwiped = true
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onCycleDeck(-1)
                                    }
                                }
                            }
                        )
                    }
                ) {
                    // Morphing upper deck slots
                    AnimatedContent(
                        targetState = state.activeDeckIndex to state.activeDeckUpperApps,
                        transitionSpec = {
                            (fadeIn(tween(220)) + slideInVertically(
                                animationSpec = spring(
                                    dampingRatio = Spring.DampingRatioLowBouncy,
                                    stiffness = Spring.StiffnessMediumLow
                                )
                            ) { it / 10 }) togetherWith (fadeOut(tween(140)) + slideOutVertically { -it / 12 })
                        },
                        label = "spineDeckSwitch"
                    ) { (_, upperApps) ->
                        Column(
                            verticalArrangement = Arrangement.spacedBy(itemSpacing),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            upperApps.forEach { app ->
                                SpineRailAppItem(
                                    app = app,
                                    state = state,
                                    iconCache = iconCache,
                                    railColumnWidthDp = railColumnWidthDp,
                                    iconSize = iconSize,
                                    corner = corner,
                                    onLaunchApp = onLaunchApp,
                                    onToggleSubTray = onToggleSubTray
                                )
                            }
                        }
                    }

                    // Hairline separator + stationary bottom Pinned Anchors
                    if (state.pinnedAnchorApps.isNotEmpty()) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier
                                .width(railColumnWidthDp.dp - 12.dp)
                                .padding(vertical = 1.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(0.75.dp)
                                    .background(palette.inkFaint)
                            )
                            Icon(
                                imageVector = Icons.Outlined.PushPin,
                                contentDescription = "Pinned Anchors",
                                tint = palette.inkFaint,
                                modifier = Modifier.size(9.dp)
                            )
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(0.75.dp)
                                    .background(palette.inkFaint)
                            )
                        }

                        state.pinnedAnchorApps.forEach { anchorApp ->
                            SpineRailAppItem(
                                app = anchorApp,
                                state = state,
                                iconCache = iconCache,
                                railColumnWidthDp = railColumnWidthDp,
                                iconSize = iconSize,
                                corner = corner,
                                onLaunchApp = onLaunchApp,
                                onToggleSubTray = onToggleSubTray
                            )
                        }
                    }
                }

                if (railSide == RailSide.RIGHT) {
                    DeckEdgeBars(
                        activeIndex = state.activeDeckIndex,
                        onSelectDeck = { idx ->
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onSelectDeck(idx)
                        },
                        onSwipeDeck = { delta ->
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onCycleDeck(delta)
                        }
                    )
                }
            }

            // 5. Swipe-Out Sub-Tray, App Shortcuts & Live Notification Peek Card
            val focusedApp = state.activeDeckApps.firstOrNull { it.id == state.expandedSubTrayAppId }
            val activeNotif = focusedApp?.let { state.notificationsByPackage[it.packageName] }
            val trayEdgePad = (railColumnWidthDp + 34f).dp

            AnimatedVisibility(
                visible = focusedApp != null,
                enter = fadeIn(tween(190)) +
                    scaleIn(initialScale = 0.94f, animationSpec = spring(stiffness = Spring.StiffnessMediumLow)) +
                    slideInHorizontally { if (railSide == RailSide.RIGHT) 44 else -44 },
                exit = fadeOut(tween(140)) +
                    scaleOut(targetScale = 0.95f) +
                    slideOutHorizontally { if (railSide == RailSide.RIGHT) 36 else -36 },
                modifier = Modifier
                    .align(if (railSide == RailSide.RIGHT) Alignment.CenterEnd else Alignment.CenterStart)
                    .padding(
                        start = if (railSide == RailSide.LEFT) trayEdgePad else 18.dp,
                        end = if (railSide == RailSide.RIGHT) trayEdgePad else 18.dp,
                        top = 72.dp
                    )
            ) {
                if (focusedApp != null) {
                    SubTrayPeekCard(
                        primaryApp = focusedApp,
                        subApps = state.subTrayApps,
                        shortcuts = state.subTrayShortcuts,
                        notification = activeNotif,
                        iconCache = iconCache,
                        shapeStyle = prefs.iconShapeStyle,
                        colorStyle = prefs.iconColorStyle,
                        renderStyle = prefs.iconRenderStyle,
                        iconPackPackage = prefs.iconPackPackage,
                        useBespokeVectors = prefs.useBespokeVectors,
                        railSide = railSide,
                        onLaunchApp = onLaunchApp,
                        onLaunchShortcut = onLaunchShortcut,
                        onCustomizeSubTray = { onCustomizeSubTray(focusedApp.id) },
                        onDismissNotification = onDismissNotification,
                        onClose = onCloseSubTray
                    )
                }
            }

            // 5b. Live Elastic Pull-Out Pill while swiping right for Google Discover
            if (animatedFeedPull > 0.03f) {
                val ready = animatedFeedPull >= 0.85f
                val pillShape = RoundedCornerShape(999.dp)
                val pillBg = if (ready) palette.scrubberActiveBg else palette.glassCard
                val pillFg = if (ready) palette.scrubberActiveInk else palette.ink
                val pillSub = if (ready) palette.scrubberActiveInk.copy(alpha = 0.78f) else palette.inkMuted

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .padding(start = (12f + animatedFeedPull * 28f).dp)
                        .shadow(12.dp, pillShape, ambientColor = palette.glassDropHalo, spotColor = palette.glassDropHalo)
                        .clip(pillShape)
                        .background(pillBg)
                        .border(1.dp, if (ready) palette.scrubberActiveBg else palette.glassBorder, pillShape)
                        .padding(start = 10.dp, end = 16.dp, top = 9.dp, bottom = 9.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .border(1.5.dp, pillFg.copy(alpha = if (ready) 0.9f else 0.45f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "G",
                            color = pillFg,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Google Discover",
                            color = pillFg,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = if (ready) "Release to open ✓" else "Keep swiping →",
                            color = pillSub,
                            fontSize = 10.5.sp
                        )
                    }
                }
            }

            // 6. Spotless Bottom Edge: Whisper-Thin Gesture Handle
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth(0.55f)
                    .height(34.dp)
                    .clickable(onClick = onOpenDrawer),
                contentAlignment = Alignment.BottomCenter
            ) {
                Box(
                    modifier = Modifier
                        .padding(bottom = 10.dp)
                        .width(72.dp)
                        .height(3.5.dp)
                        .clip(CircleShape)
                        .background(palette.inkFaint)
                )
            }
        }
    }
}

@Composable
private fun SpineRailAppItem(
    app: AppEntry,
    state: LauncherUiState,
    iconCache: MonochromeIconCache,
    railColumnWidthDp: Float,
    iconSize: androidx.compose.ui.unit.Dp,
    corner: androidx.compose.ui.unit.Dp,
    onLaunchApp: (AppEntry) -> Unit,
    onToggleSubTray: (AppEntry) -> Unit
) {
    val palette = LocalSpinePalette.current
    val prefs = state.prefs
    val unreadCount = state.unreadCountsByPackage[app.packageName] ?: 0
    val hasUnread = unreadCount > 0 || state.notificationsByPackage.containsKey(app.packageName)
    val isFocused = state.expandedSubTrayAppId == app.id
    val isDimmed = state.expandedSubTrayAppId != null && !isFocused

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.width(railColumnWidthDp.dp)
    ) {
        MonochromeGlassIcon(
            app = app,
            iconCache = iconCache,
            size = iconSize,
            cornerRadius = corner,
            shapeStyle = prefs.iconShapeStyle,
            colorStyle = prefs.iconColorStyle,
            renderStyle = prefs.iconRenderStyle,
            iconPackPackage = prefs.iconPackPackage,
            useBespokeVectors = prefs.useBespokeVectors,
            hasUnreadDot = hasUnread,
            unreadCount = unreadCount,
            badgeStyle = prefs.notificationBadgeStyle,
            isFocused = isFocused,
            isDimmed = isDimmed,
            railSide = prefs.railSide,
            onClick = { onLaunchApp(app) },
            onSwipeInward = { onToggleSubTray(app) },
            onLongClick = { onToggleSubTray(app) }
        )
        if (prefs.showAppLabels) {
            val labelPillShape = RoundedCornerShape(999.dp)
            val labelBg = if (palette.isLight) palette.glassCard.copy(alpha = 0.86f) else Color(0xFF0A120E).copy(alpha = 0.58f)
            Spacer(modifier = Modifier.height(3.dp))
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .clip(labelPillShape)
                    .background(labelBg)
                    .padding(horizontal = 4.dp, vertical = 1.dp)
            ) {
                Text(
                    text = app.label,
                    color = if (isDimmed) palette.inkFaint else palette.ink,
                    fontSize = 9.sp,
                    lineHeight = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    style = TextStyle(shadow = adaptiveTextShadow(palette.isLight, strong = false)),
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun DeckEdgeBars(
    activeIndex: Int,
    onSelectDeck: (Int) -> Unit,
    onSwipeDeck: (Int) -> Unit
) {
    val palette = LocalSpinePalette.current
    var dragAccum by remember { mutableFloatStateOf(0f) }
    var swiped by remember { mutableStateOf(false) }

    Column(
        verticalArrangement = Arrangement.spacedBy(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .width(24.dp)
            .padding(vertical = 22.dp)
            .pointerInput(Unit) {
                detectVerticalDragGestures(
                    onDragStart = {
                        dragAccum = 0f
                        swiped = false
                    },
                    onDragEnd = {
                        dragAccum = 0f
                        swiped = false
                    },
                    onVerticalDrag = { _, dy ->
                        dragAccum += dy
                        if (!swiped) {
                            if (dragAccum < -22f) {
                                swiped = true
                                onSwipeDeck(1)
                            } else if (dragAccum > 22f) {
                                swiped = true
                                onSwipeDeck(-1)
                            }
                        }
                    }
                )
            }
    ) {
        for (i in 0..2) {
            val isActive = i == activeIndex
            val barHeight by animateDpAsState(
                targetValue = if (isActive) 30.dp else 15.dp,
                animationSpec = spring(stiffness = Spring.StiffnessMedium),
                label = "deckBarHeight"
            )
            Box(
                modifier = Modifier
                    .width(22.dp)
                    .height(barHeight + 8.dp)
                    .clickable { onSelectDeck(i) },
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .width(3.5.dp)
                        .height(barHeight)
                        .clip(CircleShape)
                        .background(if (isActive) palette.deckBarActive else palette.deckBarInactive)
                )
            }
        }
    }
}

@Composable
private fun SubTrayPeekCard(
    primaryApp: AppEntry,
    subApps: List<AppEntry>,
    shortcuts: List<ShortcutSearchResult>,
    notification: NotificationPeekItem?,
    iconCache: MonochromeIconCache,
    shapeStyle: IconShapeStyle,
    colorStyle: IconColorStyle,
    renderStyle: IconRenderStyle,
    iconPackPackage: String?,
    useBespokeVectors: Boolean,
    railSide: RailSide,
    onLaunchApp: (AppEntry) -> Unit,
    onLaunchShortcut: (ShortcutSearchResult) -> Unit,
    onCustomizeSubTray: () -> Unit,
    onDismissNotification: (String) -> Unit,
    onClose: () -> Unit
) {
    val palette = LocalSpinePalette.current
    val shape = RoundedCornerShape(22.dp)

    Column(
        modifier = Modifier
            .width(244.dp)
            .shadow(12.dp, shape, ambientColor = palette.glassDropHalo, spotColor = palette.glassDropHalo)
            .clip(shape)
            .background(palette.glassCard)
            .border(1.dp, palette.glassBorder, shape)
            .padding(14.dp)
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
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Icon(
                imageVector = Icons.Outlined.Edit,
                contentDescription = "Pin Sub-Apps",
                tint = palette.inkMuted,
                modifier = Modifier
                    .size(15.dp)
                    .clickable(onClick = onCustomizeSubTray)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Icon(
                imageVector = Icons.Outlined.Close,
                contentDescription = "Close",
                tint = palette.inkMuted,
                modifier = Modifier
                    .size(16.dp)
                    .clickable(onClick = onClose)
            )
        }

        if (subApps.isNotEmpty()) {
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                subApps.forEach { subApp ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.width(62.dp)) {
                        MonochromeGlassIcon(
                            app = subApp,
                            iconCache = iconCache,
                            size = 46.dp,
                            cornerRadius = 14.dp,
                            shapeStyle = shapeStyle,
                            colorStyle = colorStyle,
                            renderStyle = renderStyle,
                            iconPackPackage = iconPackPackage,
                            useBespokeVectors = useBespokeVectors,
                            railSide = railSide,
                            onClick = { onLaunchApp(subApp) }
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = subApp.label,
                            color = palette.inkMuted,
                            fontSize = 9.5.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }

        // Direct Android App Shortcuts for the focused app
        if (shortcuts.isNotEmpty()) {
            Spacer(modifier = Modifier.height(10.dp))
            if (subApps.isNotEmpty()) {
                HorizontalDivider(thickness = 0.75.dp, color = palette.divider)
                Spacer(modifier = Modifier.height(8.dp))
            }
            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                shortcuts.take(5).forEach { sc ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(palette.glassSurface)
                            .border(0.75.dp, palette.glassBorder, RoundedCornerShape(10.dp))
                            .clickable { onLaunchShortcut(sc) }
                            .padding(horizontal = 10.dp, vertical = 8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Bolt,
                            contentDescription = null,
                            tint = palette.inkMuted,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(7.dp))
                        Text(
                            text = sc.label,
                            color = palette.ink,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        } else if (subApps.isEmpty() && notification == null) {
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(palette.glassSurface)
                    .clickable { onLaunchApp(primaryApp) }
                    .padding(horizontal = 10.dp, vertical = 8.dp)
            ) {
                Icon(Icons.AutoMirrored.Outlined.OpenInNew, null, tint = palette.inkMuted, modifier = Modifier.size(14.dp))
                Spacer(modifier = Modifier.width(7.dp))
                Text("Open ${primaryApp.label}", color = palette.ink, fontSize = 11.5.sp, fontWeight = FontWeight.Medium)
            }
        }

        if (notification != null) {
            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(thickness = 0.75.dp, color = palette.divider)
            Spacer(modifier = Modifier.height(10.dp))

            val ageMins = ((System.currentTimeMillis() - notification.postTimeMillis) / 60_000L).coerceAtLeast(0L)
            val ageText = if (ageMins < 1) "now" else "${ageMins}m"

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${notification.title}  •  $ageText",
                        color = palette.ink,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = notification.text,
                        color = palette.inkMuted,
                        fontSize = 12.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                IconButton(
                    onClick = { onLaunchApp(primaryApp) },
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.OpenInNew,
                        contentDescription = "Open",
                        tint = palette.ink,
                        modifier = Modifier.size(16.dp)
                    )
                }

                if (notification.isClearable) {
                    IconButton(
                        onClick = { onDismissNotification(notification.key) },
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Check,
                            contentDescription = "Dismiss",
                            tint = palette.ink,
                            modifier = Modifier.size(17.dp)
                        )
                    }
                }
            }
        }
    }
}
