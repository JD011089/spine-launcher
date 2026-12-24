package com.spinelauncher.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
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
import androidx.compose.foundation.lazy.items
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
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material.icons.outlined.Pause
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.Wifi
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.spinelauncher.LauncherUiState
import com.spinelauncher.data.AppEntry
import com.spinelauncher.data.MonochromeIconCache
import com.spinelauncher.data.QuickActionType
import com.spinelauncher.data.ShortcutSearchResult
import com.spinelauncher.ui.theme.LocalSpinePalette
import com.spinelauncher.ui.theme.WallpaperLegibilityVignette
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Spine 2.0 Signature Home Screen: Orbit Dial Spatial Hub.
 * A glowing ambient glass hub anchored in the thumb zone (Tap for T9 Quick-Dial,
 * swipe left/right to rotate Daily / Work / Chill) surrounded by 6 customizable
 * orbiting app satellites with numeric/dot notification badges.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun OrbitDialHomeScreen(
    state: LauncherUiState,
    iconCache: MonochromeIconCache,
    onLaunchApp: (AppEntry) -> Unit,
    onLaunchShortcut: (ShortcutSearchResult) -> Unit,
    onOpenCalendarEvent: (Long?) -> Unit,
    onOpenAlertDigest: () -> Unit,
    onMediaPlayPause: () -> Unit,
    onExecuteQuickAction: (QuickActionType) -> Unit,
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
    val timeFmt = remember { SimpleDateFormat("h:mm a", Locale.getDefault()) }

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
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // 1. Minimal Top Bar: Date/Weather/Next Event + G Feed / Alerts / Settings
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { onOpenCalendarEvent(state.nextEvent?.startTimeMillis) }
                        ) {
                            val metaLine = buildString {
                                append(state.clockBattery.dateText)
                                state.weather?.let { append("  •  ${it.tempDisplay}°") }
                            }
                            Text(
                                text = metaLine,
                                color = palette.ink,
                                fontSize = 12.sp,
                                letterSpacing = 1.4.sp,
                                fontWeight = FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            val nextLine = state.nextEvent?.let { ev ->
                                "Next: ${ev.title} · ${timeFmt.format(Date(ev.startTimeMillis))}"
                            } ?: "Clear schedule · ${state.clockBattery.batteryPercent}% battery"
                            Text(
                                text = nextLine,
                                color = palette.inkMuted,
                                fontSize = 12.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(7.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val pillShape = RoundedCornerShape(999.dp)
                            if (prefs.swipeRightForGoogleFeed) {
                                Box(
                                    modifier = Modifier
                                        .clip(pillShape)
                                        .background(palette.glassSurface)
                                        .border(1.dp, palette.glassBorder, pillShape)
                                        .clickable {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            onOpenGoogleFeed()
                                        }
                                        .padding(horizontal = 10.dp, vertical = 6.dp)
                                ) {
                                    Text("G", color = palette.ink, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                }
                            }

                            if (state.activeAlerts.isNotEmpty()) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .clip(pillShape)
                                        .background(palette.glassSurface)
                                        .border(1.dp, palette.glassBorder, pillShape)
                                        .clickable {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            onOpenAlertDigest()
                                        }
                                        .padding(horizontal = 10.dp, vertical = 6.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(6.dp)
                                            .clip(CircleShape)
                                            .background(palette.ink)
                                    )
                                    Spacer(modifier = Modifier.width(5.dp))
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
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }

                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(palette.glassSurface)
                                    .border(1.dp, palette.glassBorder, CircleShape)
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
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                        }
                    }

                    // 2. Centered 1-Tap Context Deck Pills (Tap to switch, Long-press or tap Edit to customize apps!)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            state.decks.forEachIndexed { idx, deck ->
                                val isSelected = idx == state.activeDeckIndex
                                val pillShape = RoundedCornerShape(999.dp)
                                Box(
                                    modifier = Modifier
                                        .shadow(
                                            elevation = if (isSelected) 6.dp else 0.dp,
                                            shape = pillShape,
                                            ambientColor = palette.glassDropHalo,
                                            spotColor = palette.glassDropHalo
                                        )
                                        .clip(pillShape)
                                        .background(if (isSelected) palette.scrubberActiveBg else palette.glassSurface)
                                        .border(
                                            width = 1.dp,
                                            color = if (isSelected) palette.scrubberActiveBg else palette.glassBorder,
                                            shape = pillShape
                                        )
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
                                        .padding(horizontal = 15.dp, vertical = 7.dp)
                                ) {
                                    Text(
                                        text = deck.name,
                                        color = if (isSelected) palette.scrubberActiveInk else palette.ink,
                                        fontSize = 12.sp,
                                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                                    )
                                }
                            }

                            // Instant 1-tap "Edit Apps" button for the active deck (Daily / Work / Chill)
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(CircleShape)
                                    .background(palette.glassSurface)
                                    .border(0.75.dp, palette.glassBorder, CircleShape)
                                    .clickable {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onEditDeckDirect(state.activeDeckIndex)
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Edit,
                                    contentDescription = "Customize Deck Apps",
                                    tint = palette.inkMuted,
                                    modifier = Modifier.size(13.dp)
                                )
                            }
                        }
                    }
                }

                // 3. Center Spatial Orbit Dial Hub + 6 Orbiting App Satellites
                BoxWithConstraints(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    val minSide = minOf(maxWidth, maxHeight)
                    val hubDiameter = (minSide * 0.42f).coerceIn(136.dp, 162.dp)
                    val iconSize = prefs.iconSizeDp.coerceIn(46f, 60f).dp
                    val orbitRadiusDp = ((minSide - iconSize - 24.dp) / 2f).coerceIn(108.dp, 146.dp)
                    val orbitApps = state.activeDeckApps.take(6)

                    // Subtle dashed orbital track ring + soft ambient glow
                    Canvas(modifier = Modifier.size(orbitRadiusDp * 2f + 12.dp)) {
                        val ringRadius = orbitRadiusDp.toPx()
                        drawCircle(
                            color = palette.inkFaint.copy(alpha = 0.42f),
                            radius = ringRadius,
                            style = Stroke(
                                width = 1.25.dp.toPx(),
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 12f), 0f)
                            )
                        )
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    palette.ink.copy(alpha = haloAlpha * 0.22f),
                                    palette.glassSurface.copy(alpha = 0f)
                                ),
                                radius = (hubDiameter.toPx() * 0.85f)
                            ),
                            radius = hubDiameter.toPx() * 0.85f
                        )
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
                                                y = (sin(angleRad) * rPx).roundToInt()
                                            )
                                        }
                                        .width(iconSize + 24.dp)
                                ) {
                                    MonochromeGlassIcon(
                                        app = app,
                                        iconCache = iconCache,
                                        size = iconSize,
                                        cornerRadius = (prefs.iconSizeDp * 0.30f).dp,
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
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = app.label,
                                            color = if (isDimmed) palette.inkFaint else palette.ink,
                                            fontSize = 10.5.sp,
                                            lineHeight = 12.sp,
                                            fontWeight = FontWeight.Medium,
                                            textAlign = TextAlign.Center,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Center Living Ambient Glass Hub (Tap -> T9 Quick-Dial, Swipe L/R -> Spin Decks!)
                    var hubSwipeAccum by remember { mutableFloatStateOf(0f) }
                    var hubSwiped by remember { mutableStateOf(false) }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier
                            .size(hubDiameter)
                            .shadow(16.dp, CircleShape, ambientColor = palette.glassDropHalo, spotColor = palette.glassDropHalo)
                            .clip(CircleShape)
                            .background(palette.glassCard)
                            .border(1.25.dp, palette.glassBorder, CircleShape)
                            .pointerInput(state.activeDeckIndex) {
                                detectHorizontalDragGestures(
                                    onDragStart = {
                                        hubSwipeAccum = 0f
                                        hubSwiped = false
                                    },
                                    onDragEnd = {
                                        hubSwipeAccum = 0f
                                        hubSwiped = false
                                    },
                                    onHorizontalDrag = { change, amount ->
                                        hubSwipeAccum += amount
                                        if (!hubSwiped) {
                                            if (hubSwipeAccum < -36f) {
                                                change.consume()
                                                hubSwiped = true
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                onCycleDeck(1)
                                            } else if (hubSwipeAccum > 36f) {
                                                change.consume()
                                                hubSwiped = true
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                onCycleDeck(-1)
                                            }
                                        }
                                    }
                                )
                            }
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onOpenDrawer()
                            }
                            .padding(14.dp)
                    ) {
                        val clockSp = (prefs.clockSizeSp * 0.60f).coerceIn(28f, 44f)
                        Text(
                            text = state.clockBattery.timeText,
                            color = palette.ink,
                            fontSize = clockSp.sp,
                            fontWeight = FontWeight.ExtraLight,
                            letterSpacing = (-1.2).sp,
                            maxLines = 1
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        val nowPlaying = state.nowPlaying
                        if (nowPlaying != null) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onMediaPlayPause()
                                    }
                                    .padding(horizontal = 4.dp, vertical = 1.dp)
                            ) {
                                Icon(
                                    imageVector = if (nowPlaying.isPlaying) Icons.Outlined.Pause else Icons.Outlined.PlayArrow,
                                    contentDescription = "Play Pause",
                                    tint = palette.inkMuted,
                                    modifier = Modifier.size(12.dp)
                                )
                                Text(
                                    text = nowPlaying.title,
                                    color = palette.inkMuted,
                                    fontSize = 10.5.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        } else {
                            val subInfo = buildString {
                                state.weather?.let { append("${it.tempDisplay}°  •  ") }
                                append("${state.clockBattery.batteryPercent}%")
                            }
                            Text(
                                text = subInfo,
                                color = palette.inkMuted,
                                fontSize = 11.sp,
                                maxLines = 1
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(palette.scrubberActiveBg)
                                .padding(horizontal = 11.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "TAP FOR T9",
                                color = palette.scrubberActiveInk,
                                fontSize = 9.5.sp,
                                letterSpacing = 1.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }

                // 4. Bottom Frosted Quick-Actions Strip
                if (prefs.enabledQuickActions.isNotEmpty()) {
                    OrbitQuickActionsRow(
                        actions = prefs.enabledQuickActions,
                        hasSavedNote = prefs.quickNote.isNotBlank(),
                        timerSecondsRemaining = state.timerSecondsRemaining,
                        isTimerRunning = state.isTimerRunning,
                        isTorchOn = state.isTorchOn,
                        onExecuteAction = onExecuteQuickAction,
                        onResetTimer = onResetTimer
                    )
                }
            }

            // 5. Long-Press Satellite Sub-Tray & Notification Peek Card
            val focusedApp = state.activeDeckApps.firstOrNull { it.id == state.expandedSubTrayAppId }
            val activeNotif = focusedApp?.let { state.notificationsByPackage[it.packageName] }
            AnimatedVisibility(
                visible = focusedApp != null,
                enter = fadeIn(tween(180)) + scaleIn(initialScale = 0.94f),
                exit = fadeOut(tween(140)) + scaleOut(targetScale = 0.95f),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(horizontal = 20.dp, vertical = 72.dp)
            ) {
                if (focusedApp != null) {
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

            // 6. Live Elastic Google Discover Pull-Out Pill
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
    actions: List<QuickActionType>,
    hasSavedNote: Boolean,
    timerSecondsRemaining: Int,
    isTimerRunning: Boolean,
    isTorchOn: Boolean,
    onExecuteAction: (QuickActionType) -> Unit,
    onResetTimer: () -> Unit
) {
    val palette = LocalSpinePalette.current
    val haptic = LocalHapticFeedback.current
    val pillShape = RoundedCornerShape(999.dp)

    LazyRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)
    ) {
        items(actions, key = { it.name }) { action ->
            val isActive = when (action) {
                QuickActionType.TORCH -> isTorchOn
                QuickActionType.TIMER -> isTimerRunning
                QuickActionType.NOTE -> hasSavedNote
                else -> false
            }
            val labelText = when (action) {
                QuickActionType.TIMER -> {
                    if (isTimerRunning || timerSecondsRemaining != 15 * 60) {
                        String.format(Locale.US, "%d:%02d", timerSecondsRemaining / 60, timerSecondsRemaining % 60)
                    } else "15m"
                }
                QuickActionType.TORCH -> if (isTorchOn) "On" else "Torch"
                else -> action.label
            }
            val icon: ImageVector = when (action) {
                QuickActionType.NOTE -> Icons.Outlined.Edit
                QuickActionType.TIMER -> Icons.Outlined.Timer
                QuickActionType.TORCH -> if (isTorchOn) Icons.Outlined.FlashlightOn else Icons.Outlined.FlashlightOff
                QuickActionType.VOLUME -> Icons.AutoMirrored.Outlined.VolumeUp
                QuickActionType.WIFI -> Icons.Outlined.Wifi
                QuickActionType.BLUETOOTH -> Icons.Outlined.Bluetooth
                QuickActionType.ALARMS -> Icons.Outlined.Alarm
                QuickActionType.CAMERA -> Icons.Outlined.PhotoCamera
            }
            val inverted = action == QuickActionType.TORCH && isTorchOn
            val bg = if (inverted) palette.scrubberActiveBg else if (isActive) palette.glassCard else palette.glassSurface
            val fg = if (inverted) palette.scrubberActiveInk else palette.ink

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(pillShape)
                    .background(bg)
                    .border(1.dp, if (inverted) palette.scrubberActiveBg else palette.glassBorder, pillShape)
                    .combinedClickable(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onExecuteAction(action)
                        },
                        onLongClick = {
                            if (action == QuickActionType.TIMER) {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                onResetTimer()
                            }
                        }
                    )
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                Icon(icon, action.label, tint = fg, modifier = Modifier.size(14.dp))
                Spacer(modifier = Modifier.width(5.dp))
                Text(labelText, color = fg, fontSize = 11.5.sp, fontWeight = FontWeight.Medium)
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
                contentDescription = "Customize Sub-Tray",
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

        if (shortcuts.isNotEmpty()) {
            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(thickness = 0.75.dp, color = palette.divider)
            Spacer(modifier = Modifier.height(8.dp))
            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                shortcuts.take(3).forEach { sc ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(palette.glassSurface)
                            .clickable { onLaunchShortcut(sc) }
                            .padding(horizontal = 10.dp, vertical = 7.dp)
                    ) {
                        Icon(Icons.Outlined.Bolt, null, tint = palette.inkMuted, modifier = Modifier.size(13.dp))
                        Spacer(modifier = Modifier.width(7.dp))
                        Text(sc.label, color = palette.ink, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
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
