package com.spinelauncher.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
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
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.automirrored.outlined.VolumeUp
import androidx.compose.material.icons.outlined.Alarm
import androidx.compose.material.icons.outlined.BatteryStd
import androidx.compose.material.icons.outlined.Bluetooth
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.FlashlightOff
import androidx.compose.material.icons.outlined.FlashlightOn
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material.icons.outlined.Pause
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.SkipNext
import androidx.compose.material.icons.outlined.SkipPrevious
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.WbCloudy
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material.icons.outlined.Wifi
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.spinelauncher.LauncherUiState
import com.spinelauncher.data.AppColorPalette
import com.spinelauncher.data.AppEntry
import com.spinelauncher.data.IconAsset
import com.spinelauncher.data.IconColorStyle
import com.spinelauncher.data.IconRenderStyle
import com.spinelauncher.data.IconShapeStyle
import com.spinelauncher.data.MonochromeIconCache
import com.spinelauncher.data.NotificationBadgeStyle
import com.spinelauncher.data.QuickActionType
import com.spinelauncher.data.ShortcutSearchResult
import com.spinelauncher.data.SpineWidgetHostManager
import com.spinelauncher.ui.theme.LocalSpinePalette
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

private enum class ThumbDomeFace { T9_DIAL, MEDIA, TIMER, WEATHER }

/**
 * Pure, unit-tested geometry solver for the Thumb Arc layout.
 * Guarantees symmetric arc angles, safe side margins, zero overlap with the center dome,
 * and generous vertical clearance above the flanking quick-tool buttons across all phone widths.
 */
object ThumbArcGeometry {
    data class Metrics(
        val domeDiameterDp: Float,
        val arcRadiusXDp: Float,
        val arcRadiusYDp: Float,
        val iconSizeDp: Float,
        val labelWidthDp: Float,
        val toolButtonSizeDp: Float,
        val toolSidePaddingDp: Float,
        val toolGapDp: Float,
        val domeBottomPadDp: Float,
        val containerHeightDp: Float
    ) {
        val arcRadiusDp: Float get() = arcRadiusXDp
    }

    fun computeMetrics(
        screenWidthDp: Float,
        requestedIconSizeDp: Float,
        itemCount: Int = 6,
        showLabels: Boolean = true
    ): Metrics {
        val count = itemCount.coerceIn(1, 6)
        // Adaptively cap icon size on compact screens so 5-6 orbs + labels never collide
        val maxIconForWidth = when {
            count >= 6 && showLabels -> (screenWidthDp - 64f) / 5.75f
            count == 5 && showLabels -> (screenWidthDp - 48f) / 5.25f
            else -> 58f
        }
        val iconSize = requestedIconSizeDp.coerceAtMost(maxIconForWidth).coerceIn(44f, 58f)
        val domeDiameter = (screenWidthDp * 0.325f).coerceIn(118f, 138f)
        val domeBottomPad = 14f
        val sideSafeMargin = 12f
        val labelWidth = iconSize + 10f

        val angles = arcAnglesDegrees(count)
        val maxAbsCos = angles.maxOfOrNull { kotlin.math.abs(cos(it * PI / 180.0)).toFloat() }
            ?.coerceAtLeast(0.01f) ?: 0.9613f

        val halfItemX = (if (showLabels) labelWidth else iconSize) / 2f
        val maxRadiusForWidth = ((screenWidthDp / 2f) - halfItemX - sideSafeMargin) / maxAbsCos
        val minRadiusForDome = (domeDiameter / 2f) + (iconSize / 2f) + 32f
        val targetRadius = (screenWidthDp * 0.425f).coerceIn(minRadiusForDome, 170f)
        val arcRadiusX = minOf(targetRadius, maxRadiusForWidth).coerceAtLeast(minRadiusForDome)
        // Gently taller vertical arch creates clean vertical stepping between outer and inner labels
        val yStretch = if (showLabels && count >= 5) 1.20f else 1.08f
        val arcRadiusY = arcRadiusX * yStretch

        val toolSize = if (screenWidthDp >= 385f) 42f else 38f
        val toolSidePad = if (screenWidthDp >= 385f) 18f else 14f
        val toolGap = if (screenWidthDp >= 385f) 8f else 6f

        val domeCenterFromBottom = domeBottomPad + domeDiameter / 2f
        val containerHeight = domeCenterFromBottom + arcRadiusY + iconSize / 2f + 10f

        return Metrics(
            domeDiameterDp = domeDiameter,
            arcRadiusXDp = arcRadiusX,
            arcRadiusYDp = arcRadiusY,
            iconSizeDp = iconSize,
            labelWidthDp = labelWidth,
            toolButtonSizeDp = toolSize,
            toolSidePaddingDp = toolSidePad,
            toolGapDp = toolGap,
            domeBottomPadDp = domeBottomPad,
            containerHeightDp = containerHeight
        )
    }

    /** Returns symmetric angles in degrees (-90° = straight up) fanning over the bottom dome. */
    fun arcAnglesDegrees(count: Int): List<Double> {
        if (count <= 0) return emptyList()
        if (count == 1) return listOf(-90.0)
        val (start, end) = when (count) {
            2 -> -118.0 to -62.0
            3 -> -138.0 to -42.0
            4 -> -150.0 to -30.0
            5 -> -158.0 to -22.0
            else -> -164.0 to -16.0
        }
        val step = (end - start) / (count - 1)
        return List(count) { i -> start + i * step }
    }
}

/**
 * Spine 2.3 Signature Home Screen: Thumb Arc + Editorial Hero Clock.
 * - Upper zone: uppercase date header, dramatic ultra-light clock with accent colon,
 *   and compact frosted glance pills (Weather, Next Event, Battery, Active Timer, Quick Note).
 * - Optional middle slot: clean open wallpaper by default, or hosts a pinned Android Widget if chosen.
 * - Lower thumb zone: minimal underlined deck tabs, half-arc fan of tinted translucent
 *   circular (or squircle) app orbs with unclipped notification badges, a Living Halo
 *   glass T9 Dial dome (with 4 flippable faces), and flanking circular quick-tool buttons.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ThumbArcHomeScreen(
    state: LauncherUiState,
    iconCache: MonochromeIconCache,
    widgetHostManager: SpineWidgetHostManager,
    onLaunchApp: (AppEntry) -> Unit,
    onLaunchShortcut: (ShortcutSearchResult) -> Unit,
    onOpenCalendarEvent: (Long?) -> Unit,
    onRefreshWeatherOrSettings: () -> Unit,
    onOpenAlertDigest: () -> Unit,
    onOpenQuickNoteEditor: () -> Unit,
    onMediaPlayPause: () -> Unit,
    onMediaSkipNext: () -> Unit,
    onMediaSkipPrev: () -> Unit,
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
    val context = LocalContext.current
    val prefs = state.prefs
    val is24Hour = remember(context) { android.text.format.DateFormat.is24HourFormat(context) }
    val timeFmt = remember(is24Hour) {
        SimpleDateFormat(if (is24Hour) "HH:mm" else "h:mm", Locale.getDefault())
    }

    var verticalDragAccum by remember { mutableFloatStateOf(0f) }
    var verticalGestureFired by remember { mutableStateOf(false) }
    var feedPullProgress by remember { mutableFloatStateOf(0f) }
    var feedPullHapticTriggered by remember { mutableStateOf(false) }
    var domeFace by remember { mutableStateOf(ThumbDomeFace.T9_DIAL) }

    val animatedFeedPull by animateFloatAsState(
        targetValue = feedPullProgress,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "arcFeedPull"
    )

    val infiniteTransition = rememberInfiniteTransition(label = "arcHalo")
    val haloAlpha by infiniteTransition.animateFloat(
        initialValue = 0.20f,
        targetValue = 0.46f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "arcHaloAlpha"
    )

    // Living Halo Progress & Accent Color (drives clock colon, deck underline, ambient aura, and dome ring)
    val targetHaloProgress = when {
        state.isTimerRunning || domeFace == ThumbDomeFace.TIMER ->
            (state.timerSecondsRemaining / 900f).coerceIn(0.04f, 1f)
        domeFace == ThumbDomeFace.MEDIA ->
            if (state.nowPlaying?.isPlaying == true) 0.74f else if (state.nowPlaying != null) 0.42f else 0.18f
        domeFace == ThumbDomeFace.WEATHER ->
            if (state.weather != null) 0.76f else 0.25f
        else ->
            (state.clockBattery.batteryPercent / 100f).coerceIn(0.06f, 1f)
    }
    val targetHaloColor = when {
        state.isTimerRunning || domeFace == ThumbDomeFace.TIMER -> Color(0xFFFB923C) // Warm Amber
        domeFace == ThumbDomeFace.MEDIA ->
            if (state.nowPlaying?.isPlaying == true) Color(0xFF4ADE80) else palette.inkMuted
        domeFace == ThumbDomeFace.WEATHER -> Color(0xFF38BDF8) // Sky Cyan
        state.clockBattery.isCharging -> Color(0xFF34D399) // Charging Emerald
        state.clockBattery.batteryPercent <= 20 -> Color(0xFFFBBF24) // Low Battery Gold
        else -> Color(0xFF7CC4FF) // Ambient Glacial Blue
    }
    val animatedHaloProgress by animateFloatAsState(
        targetValue = targetHaloProgress,
        animationSpec = tween(durationMillis = 520, easing = FastOutSlowInEasing),
        label = "arcHaloProgress"
    )
    val animatedHaloColor by animateColorAsState(
        targetValue = targetHaloColor,
        animationSpec = tween(durationMillis = 380),
        label = "arcHaloColor"
    )

    val glassPillBrush = remember(state.isLightMode, prefs.glassStrength) {
        if (state.isLightMode) {
            Brush.verticalGradient(
                colors = listOf(
                    Color.White.copy(alpha = (0.72f + 0.16f * prefs.glassStrength).coerceIn(0.72f, 0.90f)),
                    Color(0xFFF2F5F2).copy(alpha = (0.52f + 0.22f * prefs.glassStrength).coerceIn(0.52f, 0.78f))
                )
            )
        } else {
            Brush.verticalGradient(
                colors = listOf(
                    Color.White.copy(alpha = (0.12f + 0.06f * prefs.glassStrength).coerceIn(0.11f, 0.18f)),
                    Color(0xFF0E1612).copy(alpha = (0.44f + 0.24f * prefs.glassStrength).coerceIn(0.42f, 0.70f))
                )
            )
        }
    }

    val sageAccentBg = if (state.isLightMode) Color(0xFF296945) else Color(0xFFA7D8B5)
    val sageAccentFg = if (state.isLightMode) Color.White else Color(0xFF0E2317)

    Box(modifier = modifier.fillMaxSize()) {
        // Subtle top + bottom protective wash (keeps editorial clock & thumb arc sharp over any photo)
        if (prefs.wallpaperVignette) {
            ThumbArcVignette(
                isLight = state.isLightMode,
                strength = prefs.glassStrength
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
                modifier = Modifier.fillMaxSize()
            ) {
                // 1. Upper Hero Zone: Date Header + Giant Editorial Clock + Frosted Glance Pills
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 24.dp, end = 24.dp, top = 12.dp)
                ) {
                    // Top Row: THU · DEC 24 + Frosted Utility Pills (G / Alerts / Settings)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        val formattedDate = remember(state.clockBattery.dateText) {
                            state.clockBattery.dateText.replaceFirst(" ", " · ")
                        }
                        Text(
                            text = formattedDate,
                            color = palette.inkMuted,
                            fontSize = 12.sp,
                            letterSpacing = 2.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier
                                .weight(1f)
                                .clickable { onOpenCalendarEvent(state.nextEvent?.startTimeMillis) }
                        )

                        Spacer(modifier = Modifier.width(8.dp))

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val pillShape = RoundedCornerShape(999.dp)
                            if (prefs.swipeRightForGoogleFeed && state.isGoogleAppInstalled) {
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(CircleShape)
                                        .background(glassPillBrush)
                                        .border(1.dp, palette.glassBorder, CircleShape)
                                        .clickable {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            onOpenGoogleFeed()
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("G", color = palette.ink, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                }
                            }

                            if (state.activeAlerts.isNotEmpty()) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .height(32.dp)
                                        .clip(pillShape)
                                        .background(glassPillBrush)
                                        .border(1.dp, palette.glassBorder, pillShape)
                                        .clickable {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            onOpenAlertDigest()
                                        }
                                        .padding(horizontal = 11.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.NotificationsNone,
                                        contentDescription = "Alerts",
                                        tint = palette.ink,
                                        modifier = Modifier.size(13.5.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "${state.activeAlerts.size}",
                                        color = palette.ink,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }

                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(glassPillBrush)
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
                                    modifier = Modifier.size(14.5.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Oversized Ultra-Light Editorial Clock with Living Halo Accent Colon
                    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                        val baseSp = (prefs.clockSizeSp * 1.56f).coerceIn(72f, 114f)
                        val isWideTime = state.clockBattery.timeText.length >= 5
                        val heroClockSp = if (isWideTime && maxWidth < 365.dp) baseSp * 0.88f else baseSp

                        val clockAnnotated = remember(state.clockBattery.timeText, palette.ink, animatedHaloColor) {
                            buildAnnotatedString {
                                val raw = state.clockBattery.timeText
                                val colonIdx = raw.indexOf(':')
                                if (colonIdx >= 0) {
                                    withStyle(SpanStyle(color = palette.ink)) {
                                        append(raw.substring(0, colonIdx))
                                    }
                                    withStyle(SpanStyle(color = animatedHaloColor)) {
                                        append(":")
                                    }
                                    withStyle(SpanStyle(color = palette.ink)) {
                                        append(raw.substring(colonIdx + 1))
                                    }
                                } else {
                                    withStyle(SpanStyle(color = palette.ink)) {
                                        append(raw)
                                    }
                                }
                            }
                        }

                        Text(
                            text = clockAnnotated,
                            fontSize = heroClockSp.sp,
                            fontWeight = FontWeight.ExtraLight,
                            letterSpacing = (-4.5).sp,
                            lineHeight = (heroClockSp * 0.96f).sp,
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onExecuteQuickAction(QuickActionType.ALARMS)
                            }
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Frosted Glance Pills Row (Weather · Next Event · Battery · Active Timer)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val w = state.weather
                        val weatherIcon = if (w != null && w.wmoCode <= 1) Icons.Outlined.WbSunny else Icons.Outlined.WbCloudy
                        val weatherLabel = if (w != null) "${w.tempDisplay}° ${w.condition}" else "Set weather"
                        ThumbGlancePill(
                            icon = weatherIcon,
                            text = weatherLabel,
                            iconTint = palette.ink,
                            brush = glassPillBrush,
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onRefreshWeatherOrSettings()
                            }
                        )

                        state.nextEvent?.let { ev ->
                            val shortTitle = if (ev.title.length > 16) ev.title.take(15) + "…" else ev.title
                            ThumbGlancePill(
                                icon = Icons.Outlined.CalendarToday,
                                text = "$shortTitle ${timeFmt.format(Date(ev.startTimeMillis))}",
                                iconTint = palette.ink,
                                brush = glassPillBrush,
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onOpenCalendarEvent(ev.startTimeMillis)
                                }
                            )
                        }

                        val batteryIcon = if (state.clockBattery.isCharging) Icons.Outlined.Bolt else Icons.Outlined.BatteryStd
                        val batteryTint = when {
                            state.clockBattery.isCharging -> Color(0xFF34D399)
                            state.clockBattery.batteryPercent <= 20 -> Color(0xFFFBBF24)
                            else -> palette.ink
                        }
                        ThumbGlancePill(
                            icon = batteryIcon,
                            text = "${state.clockBattery.batteryPercent}%",
                            iconTint = batteryTint,
                            brush = glassPillBrush,
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                domeFace = ThumbDomeFace.T9_DIAL
                            }
                        )

                        if (state.isTimerRunning) {
                            val m = state.timerSecondsRemaining / 60
                            val s = state.timerSecondsRemaining % 60
                            ThumbGlancePill(
                                icon = Icons.Outlined.Timer,
                                text = String.format(Locale.US, "%d:%02d", m, s),
                                iconTint = Color(0xFFFB923C),
                                brush = glassPillBrush,
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    domeFace = ThumbDomeFace.TIMER
                                }
                            )
                        }

                        if (prefs.quickNote.isNotBlank()) {
                            val notePreview = if (prefs.quickNote.length > 22) prefs.quickNote.take(21) + "…" else prefs.quickNote
                            ThumbGlancePill(
                                icon = Icons.Outlined.Edit,
                                text = notePreview,
                                iconTint = palette.ink,
                                brush = glassPillBrush,
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onOpenQuickNoteEditor()
                                }
                            )
                        }
                    }
                }

                // Flexible open wallpaper canvas (or optional pinned Android Widget if user picked one)
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    if (prefs.canvasWidgetId > 0) {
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
                                    .background(glassPillBrush)
                                    .border(1.dp, palette.glassBorder, widgetShape)
                                    .padding(6.dp)
                            ) {
                                AndroidView(
                                    factory = { hostView },
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                        }
                    }
                }

                // 2. Editorial Underlined Deck Tabs right above the Thumb Arc
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(24.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        state.decks.forEachIndexed { idx, deck ->
                            val isSelected = idx == state.activeDeckIndex
                            val barWidth by animateDpAsState(
                                targetValue = if (isSelected) 28.dp else 0.dp,
                                animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                                label = "deckUnderlineWidth"
                            )
                            val textColor by animateColorAsState(
                                targetValue = if (isSelected) palette.ink else palette.inkFaint,
                                animationSpec = tween(200),
                                label = "deckTabColor"
                            )
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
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
                                    .padding(horizontal = 4.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = deck.name,
                                    color = textColor,
                                    fontSize = 13.5.sp,
                                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium
                                )
                                Spacer(modifier = Modifier.height(5.dp))
                                Box(
                                    modifier = Modifier
                                        .width(barWidth)
                                        .height(2.dp)
                                        .clip(CircleShape)
                                        .background(animatedHaloColor)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    // Subtle 1-tap Customize Deck button (long-pressing any deck name also works)
                    Box(
                        modifier = Modifier
                            .size(26.dp)
                            .clip(CircleShape)
                            .background(glassPillBrush)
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
                            modifier = Modifier.size(12.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // 3. Bottom Thumb Arc Zone: Ambient Glow + Half-Arc App Orbs + Glass T9 Dome + Flanking Quick Tools
                val arcApps = state.activeDeckApps.take(6)
                BoxWithConstraints(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    val metrics = remember(maxWidth, prefs.iconSizeDp, arcApps.size, prefs.showAppLabels) {
                        ThumbArcGeometry.computeMetrics(
                            screenWidthDp = maxWidth.value,
                            requestedIconSizeDp = prefs.iconSizeDp,
                            itemCount = arcApps.size,
                            showLabels = prefs.showAppLabels
                        )
                    }
                    val containerW = maxWidth
                    val containerH = metrics.containerHeightDp.dp
                    val domeDiameter = metrics.domeDiameterDp.dp
                    val arcRadiusX = metrics.arcRadiusXDp.dp
                    val arcRadiusY = metrics.arcRadiusYDp.dp
                    val iconSize = metrics.iconSizeDp.dp
                    val colWidth = metrics.labelWidthDp.dp

                    val cxDp = containerW / 2f
                    val cyDp = containerH - metrics.domeBottomPadDp.dp - (domeDiameter / 2f)

                    var arcSwipeAccumX by remember { mutableFloatStateOf(0f) }
                    var arcSwipedX by remember { mutableStateOf(false) }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(containerH)
                            .pointerInput(state.activeDeckIndex) {
                                detectHorizontalDragGestures(
                                    onDragStart = {
                                        arcSwipeAccumX = 0f
                                        arcSwipedX = false
                                    },
                                    onDragEnd = {
                                        arcSwipeAccumX = 0f
                                        arcSwipedX = false
                                    },
                                    onDragCancel = {
                                        arcSwipeAccumX = 0f
                                        arcSwipedX = false
                                    },
                                    onHorizontalDrag = { change, amount ->
                                        arcSwipeAccumX += amount
                                        if (!arcSwipedX) {
                                            if (arcSwipeAccumX < -40f) {
                                                change.consume()
                                                arcSwipedX = true
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                onCycleDeck(1)
                                            } else if (arcSwipeAccumX > 40f) {
                                                change.consume()
                                                arcSwipedX = true
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                onCycleDeck(-1)
                                            }
                                        }
                                    }
                                )
                            }
                    ) {
                        // Layer A: Soft Breathing Ambient Aura + Living Halo Progress Arc around the Dome
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val cxPx = cxDp.toPx()
                            val cyPx = cyDp.toPx()
                            val auraRadius = maxOf(arcRadiusX.toPx(), arcRadiusY.toPx()) * 1.32f
                            val glowColor = if (prefs.haloRingEnabled) animatedHaloColor else palette.ink

                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(
                                        glowColor.copy(alpha = haloAlpha * if (prefs.haloRingEnabled) 0.42f else 0.20f),
                                        glowColor.copy(alpha = haloAlpha * if (prefs.haloRingEnabled) 0.14f else 0.05f),
                                        Color.Transparent
                                    ),
                                    center = Offset(cxPx, cyPx),
                                    radius = auraRadius
                                ),
                                radius = auraRadius,
                                center = Offset(cxPx, cyPx)
                            )

                            if (prefs.haloRingEnabled) {
                                val haloDiameterPx = domeDiameter.toPx() + 3.dp.toPx()
                                val topLeft = Offset(
                                    x = cxPx - haloDiameterPx / 2f,
                                    y = cyPx - haloDiameterPx / 2f
                                )
                                val arcSize = Size(haloDiameterPx, haloDiameterPx)

                                // Subtle frosted rim track
                                drawArc(
                                    color = palette.glassBorder.copy(alpha = 0.48f),
                                    startAngle = -90f,
                                    sweepAngle = 360f,
                                    useCenter = false,
                                    topLeft = topLeft,
                                    size = arcSize,
                                    style = Stroke(width = 2.4.dp.toPx(), cap = StrokeCap.Round)
                                )
                                // Soft glowing bloom behind progress arc
                                drawArc(
                                    color = animatedHaloColor.copy(alpha = (haloAlpha + 0.16f).coerceIn(0.22f, 0.46f)),
                                    startAngle = -90f,
                                    sweepAngle = 360f * animatedHaloProgress,
                                    useCenter = false,
                                    topLeft = topLeft,
                                    size = arcSize,
                                    style = Stroke(width = 8.5.dp.toPx(), cap = StrokeCap.Round)
                                )
                                // Crisp progress stroke
                                drawArc(
                                    color = animatedHaloColor,
                                    startAngle = -90f,
                                    sweepAngle = 360f * animatedHaloProgress,
                                    useCenter = false,
                                    topLeft = topLeft,
                                    size = arcSize,
                                    style = Stroke(width = 3.2.dp.toPx(), cap = StrokeCap.Round)
                                )
                            }
                        }

                        // Layer B: Animated Half-Arc of Translucent Tinted Circular App Orbs
                        AnimatedContent(
                            targetState = state.activeDeckIndex to arcApps,
                            transitionSpec = {
                                (fadeIn(tween(240)) + scaleIn(
                                    initialScale = 0.90f,
                                    animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy)
                                )) togetherWith (fadeOut(tween(140)) + scaleOut(targetScale = 0.92f))
                            },
                            label = "thumbArcApps",
                            modifier = Modifier.fillMaxSize()
                        ) { (_, apps) ->
                            Box(modifier = Modifier.fillMaxSize()) {
                                val angles = ThumbArcGeometry.arcAnglesDegrees(apps.size)
                                apps.forEachIndexed { idx, app ->
                                    val angleRad = angles[idx] * PI / 180.0
                                    val unreadCount = state.unreadCountsByPackage[app.packageName] ?: 0
                                    val isFocused = state.expandedSubTrayAppId == app.id
                                    val isDimmed = state.expandedSubTrayAppId != null && !isFocused

                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        modifier = Modifier
                                            .offset {
                                                val rxPx = arcRadiusX.toPx()
                                                val ryPx = arcRadiusY.toPx()
                                                val centerX = cxDp.toPx() + cos(angleRad) * rxPx
                                                val centerY = cyDp.toPx() + sin(angleRad) * ryPx
                                                IntOffset(
                                                    x = (centerX - colWidth.toPx() / 2f).roundToInt(),
                                                    y = (centerY - iconSize.toPx() / 2f).roundToInt()
                                                )
                                            }
                                            .width(colWidth)
                                    ) {
                                        ThumbArcOrbIcon(
                                            app = app,
                                            iconCache = iconCache,
                                            size = iconSize,
                                            shapeStyle = prefs.iconShapeStyle,
                                            colorStyle = prefs.iconColorStyle,
                                            renderStyle = prefs.iconRenderStyle,
                                            iconPackPackage = prefs.iconPackPackage,
                                            useBespokeVectors = prefs.useBespokeVectors,
                                            unreadCount = unreadCount,
                                            badgeStyle = prefs.notificationBadgeStyle,
                                            isFocused = isFocused,
                                            isDimmed = isDimmed,
                                            onClick = { onLaunchApp(app) },
                                            onLongClick = { onToggleSubTray(app) }
                                        )
                                        if (prefs.showAppLabels) {
                                            Spacer(modifier = Modifier.height(3.dp))
                                            Text(
                                                text = app.label,
                                                color = if (isDimmed) palette.inkFaint else palette.ink,
                                                fontSize = 10.sp,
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

                        // Layer C: Center Frosted Glass T9 Dial Dome (Tap -> T9 / Action, Swipe ↕ -> Flip Faces)
                        var domeSwipeAccumY by remember { mutableFloatStateOf(0f) }
                        var domeSwipedY by remember { mutableStateOf(false) }

                        fun cycleDomeFace(delta: Int) {
                            val faces = ThumbDomeFace.entries
                            val nextIdx = (faces.indexOf(domeFace) + delta + faces.size) % faces.size
                            domeFace = faces[nextIdx]
                        }

                        val domeBrush = remember(state.isLightMode, prefs.glassStrength) {
                            if (state.isLightMode) {
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color.White.copy(alpha = 0.86f),
                                        Color(0xFFEDF3EE).copy(alpha = 0.72f)
                                    )
                                )
                            } else {
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color(0xFF212B26).copy(alpha = 0.82f),
                                        Color(0xFF0E1512).copy(alpha = 0.90f)
                                    )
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
                                .shadow(
                                    elevation = 18.dp,
                                    shape = CircleShape,
                                    ambientColor = palette.glassDropHalo,
                                    spotColor = palette.glassDropHalo
                                )
                                .clip(CircleShape)
                                .background(domeBrush)
                                .then(
                                    if (!prefs.haloRingEnabled) {
                                        Modifier.border(1.25.dp, palette.glassBorder, CircleShape)
                                    } else {
                                        Modifier.border(0.75.dp, Color.White.copy(alpha = if (state.isLightMode) 0.55f else 0.14f), CircleShape)
                                    }
                                )
                                .pointerInput(Unit) {
                                    detectVerticalDragGestures(
                                        onDragStart = {
                                            domeSwipeAccumY = 0f
                                            domeSwipedY = false
                                        },
                                        onDragEnd = {
                                            domeSwipeAccumY = 0f
                                            domeSwipedY = false
                                        },
                                        onDragCancel = {
                                            domeSwipeAccumY = 0f
                                            domeSwipedY = false
                                        },
                                        onVerticalDrag = { change, amount ->
                                            domeSwipeAccumY += amount
                                            if (!domeSwipedY) {
                                                if (domeSwipeAccumY < -26f) {
                                                    change.consume()
                                                    domeSwipedY = true
                                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                    cycleDomeFace(1)
                                                } else if (domeSwipeAccumY > 26f) {
                                                    change.consume()
                                                    domeSwipedY = true
                                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                    cycleDomeFace(-1)
                                                }
                                            }
                                        }
                                    )
                                }
                                .clickable {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    when (domeFace) {
                                        ThumbDomeFace.T9_DIAL -> onOpenDrawer()
                                        ThumbDomeFace.MEDIA -> onMediaPlayPause()
                                        ThumbDomeFace.TIMER -> onExecuteQuickAction(QuickActionType.TIMER)
                                        ThumbDomeFace.WEATHER -> onRefreshWeatherOrSettings()
                                    }
                                }
                        ) {
                            // Subtle top specular glass highlight inside the dome
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopCenter)
                                    .padding(top = 6.dp)
                                    .fillMaxWidth(0.66f)
                                    .height(domeDiameter * 0.28f)
                                    .clip(CircleShape)
                                    .background(
                                        Brush.verticalGradient(
                                            colors = listOf(
                                                Color.White.copy(alpha = if (state.isLightMode) 0.62f else 0.14f),
                                                Color.Transparent
                                            )
                                        )
                                    )
                            )

                            AnimatedContent(
                                targetState = domeFace,
                                transitionSpec = {
                                    (fadeIn(tween(190)) + scaleIn(initialScale = 0.92f)) togetherWith
                                        (fadeOut(tween(130)) + scaleOut(targetScale = 0.94f))
                                },
                                label = "thumbDomeFace",
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp)
                            ) { face ->
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center,
                                    modifier = Modifier.padding(bottom = 8.dp)
                                ) {
                                    when (face) {
                                        ThumbDomeFace.T9_DIAL -> {
                                            Icon(
                                                imageVector = Icons.Outlined.Search,
                                                contentDescription = "T9 Search",
                                                tint = palette.ink,
                                                modifier = Modifier.size(22.dp)
                                            )
                                            Spacer(modifier = Modifier.height(5.dp))
                                            Text(
                                                text = "T9 Dial",
                                                color = palette.ink,
                                                fontSize = 14.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                maxLines = 1
                                            )
                                            Spacer(modifier = Modifier.height(1.dp))
                                            Text(
                                                text = "tap · swipe ↕",
                                                color = palette.inkMuted,
                                                fontSize = 10.5.sp,
                                                maxLines = 1
                                            )
                                        }

                                        ThumbDomeFace.MEDIA -> {
                                            val np = state.nowPlaying
                                            Text(
                                                text = if (np?.isPlaying == true) "PLAYING" else "MEDIA",
                                                color = animatedHaloColor,
                                                fontSize = 9.5.sp,
                                                letterSpacing = 1.4.sp,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                            Spacer(modifier = Modifier.height(3.dp))
                                            Text(
                                                text = np?.title ?: "No media",
                                                color = palette.ink,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Medium,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                textAlign = TextAlign.Center
                                            )
                                            Spacer(modifier = Modifier.height(6.dp))
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Outlined.SkipPrevious,
                                                    contentDescription = "Previous",
                                                    tint = palette.inkMuted,
                                                    modifier = Modifier
                                                        .size(18.dp)
                                                        .clickable {
                                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                            onMediaSkipPrev()
                                                        }
                                                )
                                                Box(
                                                    modifier = Modifier
                                                        .size(28.dp)
                                                        .clip(CircleShape)
                                                        .background(palette.scrubberActiveBg)
                                                        .clickable {
                                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                            onMediaPlayPause()
                                                        },
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Icon(
                                                        imageVector = if (np?.isPlaying == true) Icons.Outlined.Pause else Icons.Outlined.PlayArrow,
                                                        contentDescription = "Play Pause",
                                                        tint = palette.scrubberActiveInk,
                                                        modifier = Modifier.size(15.dp)
                                                    )
                                                }
                                                Icon(
                                                    imageVector = Icons.Outlined.SkipNext,
                                                    contentDescription = "Next",
                                                    tint = palette.inkMuted,
                                                    modifier = Modifier
                                                        .size(18.dp)
                                                        .clickable {
                                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                            onMediaSkipNext()
                                                        }
                                                )
                                            }
                                        }

                                        ThumbDomeFace.TIMER -> {
                                            val mins = state.timerSecondsRemaining / 60
                                            val secs = state.timerSecondsRemaining % 60
                                            Text(
                                                text = if (state.isTimerRunning) "FOCUS" else "TIMER",
                                                color = animatedHaloColor,
                                                fontSize = 9.5.sp,
                                                letterSpacing = 1.4.sp,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Text(
                                                text = String.format(Locale.US, "%02d:%02d", mins, secs),
                                                color = palette.ink,
                                                fontSize = 27.sp,
                                                fontWeight = FontWeight.Light,
                                                letterSpacing = (-1).sp,
                                                maxLines = 1
                                            )
                                            Spacer(modifier = Modifier.height(3.dp))
                                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                Text(
                                                    text = if (state.isTimerRunning) "Pause" else "Start",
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

                                        ThumbDomeFace.WEATHER -> {
                                            val w = state.weather
                                            if (w != null) {
                                                Text(
                                                    text = "${w.tempDisplay}°",
                                                    color = palette.ink,
                                                    fontSize = 30.sp,
                                                    fontWeight = FontWeight.ExtraLight,
                                                    maxLines = 1
                                                )
                                                Text(
                                                    text = w.condition,
                                                    color = palette.inkMuted,
                                                    fontSize = 10.5.sp,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Text(
                                                    text = "H:${w.highDisplay}° L:${w.lowDisplay}°",
                                                    color = palette.inkFaint,
                                                    fontSize = 9.5.sp,
                                                    maxLines = 1
                                                )
                                            } else {
                                                Text(
                                                    text = "WEATHER",
                                                    color = animatedHaloColor,
                                                    fontSize = 9.5.sp,
                                                    letterSpacing = 1.4.sp,
                                                    fontWeight = FontWeight.SemiBold
                                                )
                                                Spacer(modifier = Modifier.height(4.dp))
                                                Text(
                                                    text = "Tap to set city",
                                                    color = palette.inkMuted,
                                                    fontSize = 10.5.sp
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            // Subtle 4-dot face switcher tucked inside the bottom rim of the dome
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .padding(bottom = 11.dp)
                                    .clip(RoundedCornerShape(999.dp))
                                    .clickable {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        cycleDomeFace(1)
                                    }
                                    .padding(horizontal = 8.dp, vertical = 3.dp)
                            ) {
                                ThumbDomeFace.entries.forEach { f ->
                                    val active = f == domeFace
                                    Box(
                                        modifier = Modifier
                                            .size(width = if (active) 12.dp else 4.dp, height = 4.dp)
                                            .clip(CircleShape)
                                            .background(if (active) animatedHaloColor else palette.inkFaint)
                                    )
                                }
                            }
                        }

                        // Layer D: Flanking Circular Quick Tool Buttons (Left Pair & Right Pair)
                        val visibleTools = remember(prefs.enabledQuickActions) {
                            if (prefs.enabledQuickActions.size <= 4) {
                                prefs.enabledQuickActions
                            } else {
                                val preferred = listOf(
                                    QuickActionType.TIMER,
                                    QuickActionType.TORCH,
                                    QuickActionType.WIFI,
                                    QuickActionType.BLUETOOTH
                                ).filter { it in prefs.enabledQuickActions }
                                val extras = prefs.enabledQuickActions.filter { it !in preferred }
                                (preferred + extras).take(4)
                            }
                        }
                        if (visibleTools.isNotEmpty()) {
                            val splitAt = (visibleTools.size + 1) / 2
                            val leftTools = visibleTools.take(splitAt)
                            val rightTools = visibleTools.drop(splitAt)
                            val toolSize = metrics.toolButtonSizeDp.dp
                            val toolBottomPad = metrics.domeBottomPadDp.dp + 4.dp

                            if (leftTools.isNotEmpty()) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(metrics.toolGapDp.dp),
                                    modifier = Modifier
                                        .align(Alignment.BottomStart)
                                        .padding(start = metrics.toolSidePaddingDp.dp, bottom = toolBottomPad)
                                ) {
                                    leftTools.forEach { action ->
                                        ThumbQuickToolCircle(
                                            action = action,
                                            size = toolSize,
                                            isAccentDefault = false,
                                            isTorchOn = state.isTorchOn,
                                            isTimerRunning = state.isTimerRunning,
                                            hasSavedNote = prefs.quickNote.isNotBlank(),
                                            glassBrush = glassPillBrush,
                                            accentBg = sageAccentBg,
                                            accentFg = sageAccentFg,
                                            onExecute = onExecuteQuickAction,
                                            onResetTimer = onResetTimer
                                        )
                                    }
                                }
                            }

                            if (rightTools.isNotEmpty()) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(metrics.toolGapDp.dp),
                                    modifier = Modifier
                                        .align(Alignment.BottomEnd)
                                        .padding(end = metrics.toolSidePaddingDp.dp, bottom = toolBottomPad)
                                ) {
                                    rightTools.forEach { action ->
                                        ThumbQuickToolCircle(
                                            action = action,
                                            size = toolSize,
                                            isAccentDefault = action == QuickActionType.WIFI || action == QuickActionType.BLUETOOTH,
                                            isTorchOn = state.isTorchOn,
                                            isTimerRunning = state.isTimerRunning,
                                            hasSavedNote = prefs.quickNote.isNotBlank(),
                                            glassBrush = glassPillBrush,
                                            accentBg = sageAccentBg,
                                            accentFg = sageAccentFg,
                                            onExecute = onExecuteQuickAction,
                                            onResetTimer = onResetTimer
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 4. Long-Press Sub-Tray & Notification Peek Card
            val focusedApp = state.activeDeckApps.firstOrNull { it.id == state.expandedSubTrayAppId }
            val activeNotif = focusedApp?.let { state.notificationsByPackage[it.packageName] }
            AnimatedVisibility(
                visible = focusedApp != null,
                enter = fadeIn(tween(180)) + scaleIn(initialScale = 0.94f),
                exit = fadeOut(tween(140)) + scaleOut(targetScale = 0.95f),
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(horizontal = 20.dp)
            ) {
                if (focusedApp != null) {
                    ThumbSubTrayCard(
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

            // 5. Elastic Google Discover Pull-Out Pill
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

@Composable
private fun ThumbArcVignette(
    isLight: Boolean,
    strength: Float
) {
    val tint = if (isLight) Color(0xFFF6F5F0) else Color(0xFF060B08)
    val topAlpha = (0.14f + 0.22f * strength).coerceIn(0.14f, 0.36f)
    val bottomAlpha = (0.18f + 0.24f * strength).coerceIn(0.18f, 0.42f)

    Canvas(modifier = Modifier.fillMaxSize()) {
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(tint.copy(alpha = topAlpha), Color.Transparent),
                startY = 0f,
                endY = size.height * 0.36f
            )
        )
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color.Transparent, tint.copy(alpha = bottomAlpha)),
                startY = size.height * 0.56f,
                endY = size.height
            )
        )
    }
}

@Composable
private fun ThumbGlancePill(
    icon: ImageVector,
    text: String,
    iconTint: Color,
    brush: Brush,
    onClick: () -> Unit
) {
    val palette = LocalSpinePalette.current
    val pillShape = RoundedCornerShape(999.dp)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .height(32.dp)
            .clip(pillShape)
            .background(brush)
            .border(1.dp, palette.glassBorder, pillShape)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = iconTint,
            modifier = Modifier.size(14.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = text,
            color = palette.ink,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * Signature Thumb Arc circular tinted-glass app orb with unclipped outer-rim notification badge.
 * Matches Mockup C's translucent tinted circles: smoked glass + brand hue tint + crisp rim + white glyph
 * (dark mode) or frosted alabaster + brand hue tint + jewel glyph (light mode).
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun ThumbArcOrbIcon(
    app: AppEntry,
    iconCache: MonochromeIconCache,
    size: Dp,
    shapeStyle: IconShapeStyle = IconShapeStyle.SCULPTED_LEAF,
    colorStyle: IconColorStyle,
    renderStyle: IconRenderStyle,
    iconPackPackage: String?,
    useBespokeVectors: Boolean,
    unreadCount: Int,
    badgeStyle: NotificationBadgeStyle,
    isFocused: Boolean,
    isDimmed: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit
) {
    val palette = LocalSpinePalette.current
    val haptic = LocalHapticFeedback.current
    val orbShape = if (shapeStyle == IconShapeStyle.SQUIRCLE) RoundedCornerShape(size * 0.30f) else CircleShape

    var asset by remember(app.id, iconPackPackage) {
        mutableStateOf<IconAsset?>(iconCache.getCached(app.id, iconPackPackage))
    }
    LaunchedEffect(app.id, iconPackPackage) {
        if (asset == null) {
            asset = iconCache.loadAsset(app = app, iconPackPackage = iconPackPackage)
        }
    }

    val bespokeVector = remember(app.id, iconPackPackage, useBespokeVectors) {
        if (useBespokeVectors && iconPackPackage.isNullOrBlank()) BespokeGlyphLibrary.resolveGlyph(app) else null
    }

    val accents = asset?.accents ?: remember(app.packageName) {
        AppColorPalette.extractForApp(app.packageName, null)
    }

    val scale by animateFloatAsState(
        targetValue = when {
            isFocused -> 1.09f
            isDimmed -> 0.92f
            else -> 1f
        },
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "arcOrbScale"
    )
    val tileAlpha by animateFloatAsState(
        targetValue = if (isDimmed) 0.36f else 1f,
        label = "arcOrbAlpha"
    )

    val brandColor = if (palette.isLight) accents.jewelLight else accents.jewelDark
    val isMono = colorStyle == IconColorStyle.MONOCHROME
    val isOriginal = colorStyle == IconColorStyle.ORIGINAL_COLOR

    // Layered smoked/frosted translucent tinted circle fill
    val baseFill = if (palette.isLight) {
        Color.White.copy(alpha = 0.72f)
    } else {
        Color(0xFF0C1310).copy(alpha = 0.46f)
    }

    val tintWashBrush = when {
        isOriginal -> Brush.verticalGradient(listOf(Color.Transparent, Color.Transparent))
        isMono -> Brush.verticalGradient(
            listOf(
                palette.ink.copy(alpha = if (palette.isLight) 0.08f else 0.10f),
                palette.ink.copy(alpha = if (palette.isLight) 0.03f else 0.04f)
            )
        )
        else -> Brush.linearGradient(
            colors = listOf(
                brandColor.copy(alpha = if (palette.isLight) 0.20f else 0.28f),
                accents.stainedEnd.copy(alpha = if (palette.isLight) 0.10f else 0.16f)
            ),
            start = Offset(0f, 0f),
            end = Offset(140f, 140f)
        )
    }

    val borderBrush = when {
        isFocused -> Brush.linearGradient(listOf(palette.glassActiveBorder, palette.glassActiveBorder))
        isMono || isOriginal -> Brush.linearGradient(
            listOf(palette.glassBorder, palette.glassBorder.copy(alpha = palette.glassBorder.alpha * 0.5f))
        )
        else -> Brush.linearGradient(
            colors = listOf(
                brandColor.copy(alpha = if (palette.isLight) 0.52f else 0.62f),
                brandColor.copy(alpha = if (palette.isLight) 0.22f else 0.26f)
            ),
            start = Offset(0f, 0f),
            end = Offset(140f, 140f)
        )
    }

    val glyphTint = when {
        isMono -> palette.ink
        palette.isLight -> accents.jewelLight
        else -> Color.White.copy(alpha = 0.96f)
    }

    // Outer unclipped wrapper so the notification count/dot badge sits cleanly on the circular rim!
    Box(
        modifier = Modifier
            .size(size)
            .scale(scale)
            .alpha(tileAlpha)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxSize()
                .shadow(
                    elevation = if (isFocused) 12.dp else 6.dp,
                    shape = orbShape,
                    ambientColor = if (isMono) palette.glassDropHalo else brandColor.copy(alpha = 0.28f),
                    spotColor = if (isMono) palette.glassDropHalo else brandColor.copy(alpha = 0.28f)
                )
                .clip(orbShape)
                .background(baseFill)
                .background(tintWashBrush)
                .border(width = if (isFocused) 1.6.dp else 1.15.dp, brush = borderBrush, shape = orbShape)
                .combinedClickable(
                    onClick = onClick,
                    onLongClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onLongClick()
                    }
                )
        ) {
            val loaded = asset
            val glyphPad = size * 0.20f

            when {
                isOriginal && loaded != null -> {
                    Image(
                        bitmap = loaded.originalColor,
                        contentDescription = app.label,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                bespokeVector != null -> {
                    Icon(
                        imageVector = bespokeVector,
                        contentDescription = app.label,
                        tint = glyphTint,
                        modifier = Modifier.size(size * 0.46f)
                    )
                }
                loaded != null -> {
                    if (isMono && renderStyle == IconRenderStyle.SOFT_MONOCHROME) {
                        val softBmp = if (palette.isLight) loaded.softMonochromeLight else loaded.softMonochromeDark
                        Image(
                            bitmap = softBmp,
                            contentDescription = app.label,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(glyphPad)
                        )
                    } else {
                        Image(
                            bitmap = loaded.whiteSilhouette,
                            contentDescription = app.label,
                            contentScale = ContentScale.Fit,
                            colorFilter = ColorFilter.tint(glyphTint),
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(glyphPad)
                        )
                    }
                }
                else -> {
                    Text(
                        text = app.label.take(1).uppercase(),
                        color = glyphTint,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Light
                    )
                }
            }
        }

        // Unclipped coral-red notification badge on top-right rim
        if (unreadCount > 0 && badgeStyle != NotificationBadgeStyle.OFF) {
            val cutoutColor = if (palette.isLight) Color(0xFFE2EAE3) else Color(0xFF101713)
            val badgeRed = Color(0xFFFF4D4F)
            if (badgeStyle == NotificationBadgeStyle.COUNT) {
                val badgeText = if (unreadCount > 9) "9+" else unreadCount.toString()
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = 2.dp, y = (-2).dp)
                        .defaultMinSize(minWidth = 19.dp)
                        .height(19.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(badgeRed)
                        .border(1.5.dp, cutoutColor, RoundedCornerShape(999.dp))
                        .padding(horizontal = 4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = badgeText,
                        color = Color.White,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        lineHeight = 10.sp
                    )
                }
            } else {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = 1.dp, y = (-1).dp)
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(badgeRed)
                        .border(1.5.dp, cutoutColor, CircleShape)
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ThumbQuickToolCircle(
    action: QuickActionType,
    size: Dp,
    isAccentDefault: Boolean,
    isTorchOn: Boolean,
    isTimerRunning: Boolean,
    hasSavedNote: Boolean,
    glassBrush: Brush,
    accentBg: Color,
    accentFg: Color,
    onExecute: (QuickActionType) -> Unit,
    onResetTimer: () -> Unit
) {
    val palette = LocalSpinePalette.current
    val haptic = LocalHapticFeedback.current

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

    val isLiveActive = when (action) {
        QuickActionType.TORCH -> isTorchOn
        QuickActionType.TIMER -> isTimerRunning
        QuickActionType.NOTE -> hasSavedNote
        else -> false
    }

    val useAccent = isLiveActive || isAccentDefault
    val bgColor = when {
        action == QuickActionType.TIMER && isTimerRunning -> Color(0xFFFB923C)
        action == QuickActionType.TORCH && isTorchOn -> palette.scrubberActiveBg
        useAccent -> accentBg
        else -> Color.Transparent
    }
    val fgColor = when {
        action == QuickActionType.TIMER && isTimerRunning -> Color(0xFF1A0F05)
        action == QuickActionType.TORCH && isTorchOn -> palette.scrubberActiveInk
        useAccent -> accentFg
        else -> palette.ink
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .then(
                if (useAccent) {
                    Modifier.background(bgColor)
                } else {
                    Modifier
                        .background(glassBrush)
                        .border(1.dp, palette.glassBorder, CircleShape)
                }
            )
            .combinedClickable(
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onExecute(action)
                },
                onLongClick = {
                    if (action == QuickActionType.TIMER) {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onResetTimer()
                    }
                }
            )
    ) {
        Icon(
            imageVector = icon,
            contentDescription = action.label,
            tint = fgColor,
            modifier = Modifier.size(17.dp)
        )
    }
}

@Composable
private fun ThumbSubTrayCard(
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
                    ThumbArcOrbIcon(
                        app = subApp,
                        iconCache = iconCache,
                        size = 46.dp,
                        colorStyle = prefs.iconColorStyle,
                        renderStyle = prefs.iconRenderStyle,
                        iconPackPackage = prefs.iconPackPackage,
                        useBespokeVectors = prefs.useBespokeVectors,
                        unreadCount = subUnread,
                        badgeStyle = prefs.notificationBadgeStyle,
                        isFocused = false,
                        isDimmed = false,
                        onClick = { onLaunchApp(subApp) },
                        onLongClick = {}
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
