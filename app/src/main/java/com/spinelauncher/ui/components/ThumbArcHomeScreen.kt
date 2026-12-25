package com.spinelauncher.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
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
import androidx.compose.foundation.basicMarquee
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
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.displayCutoutPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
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
import androidx.compose.material.icons.outlined.MusicNote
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
import androidx.compose.runtime.mutableLongStateOf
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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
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
import android.os.SystemClock
import com.spinelauncher.LauncherUiState
import com.spinelauncher.data.AppColorPalette
import com.spinelauncher.data.AppEntry
import com.spinelauncher.data.DockSlotTarget
import com.spinelauncher.data.IconAsset
import com.spinelauncher.data.IconColorStyle
import com.spinelauncher.data.IconRenderStyle
import com.spinelauncher.data.IconShapeStyle
import com.spinelauncher.data.LivingHaloResolver
import com.spinelauncher.data.MonochromeIconCache
import com.spinelauncher.data.NotificationBadgeStyle
import com.spinelauncher.data.QuickActionType
import com.spinelauncher.data.ShortcutSearchResult
import com.spinelauncher.data.SpineWidgetHostManager
import com.spinelauncher.ui.theme.LocalSpinePalette
import com.spinelauncher.ui.theme.adaptiveTextShadow
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sqrt

private enum class ThumbDomeFace { T9_DIAL, MEDIA, TIMER, WEATHER }

/**
 * Pure, unit-tested geometry solver for the Thumb Arc layout.
 * Distributes all 1..6 app orbs with EQUAL horizontal spacing along a smooth dome-hugging arch
 * above the sculpted frosted bottom dock cradle and labeled quick-tool buttons, guaranteeing
 * zero overlap across all phone widths.
 */
object ThumbArcGeometry {
    data class SlotOffset(val xDp: Float, val yDp: Float)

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
        val containerHeightDp: Float,
        val slotOffsets: List<SlotOffset>
    ) {
        val arcRadiusDp: Float get() = arcRadiusXDp
    }

    fun computeMetrics(
        screenWidthDp: Float,
        requestedIconSizeDp: Float,
        itemCount: Int = 6,
        showLabels: Boolean = true,
        navBottomPadDp: Float = 0f
    ): Metrics {
        val count = itemCount.coerceIn(1, 6)
        val sideMargin = 10f
        val domeBottomPad = 16f + navBottomPadDp.coerceAtLeast(0f)
        val toolSize = if (screenWidthDp >= 395f) 38f else 35f
        val toolLabelH = 16f
        val toolSidePad = if (screenWidthDp >= 395f) 12f else 9f
        val toolGap = if (screenWidthDp >= 395f) 8f else 6f
        val maxSafeDomeForTools = (screenWidthDp - 2f * (toolSidePad + 2f * (toolSize + 4f) + toolGap + 18f))
            .coerceAtLeast(108f)
        val domeDiameter = (screenWidthDp * 0.34f)
            .coerceIn(118f, 144f)
            .coerceAtMost(maxSafeDomeForTools)

        // Guarantee equal horizontal columns with >= 4dp gap between adjacent label pills
        val maxIconForWidth = if (count >= 2) {
            val maxCol = (screenWidthDp - 2f * sideMargin - (count - 1) * 4f) / count
            maxCol - 8f
        } else {
            58f
        }
        val iconSize = requestedIconSizeDp.coerceAtMost(maxIconForWidth).coerceIn(42f, 58f)
        val labelWidth = iconSize + 8f

        val spanHalf = ((screenWidthDp / 2f) - sideMargin - labelWidth / 2f).coerceAtLeast(1f)
        val xs: List<Float> = if (count == 1) {
            listOf(0f)
        } else {
            val widthFactor = when (count) {
                2 -> 0.44f
                3 -> 0.70f
                4 -> 0.88f
                else -> 1.0f
            }
            val effHalf = spanHalf * widthFactor
            val step = (2f * effHalf) / (count - 1)
            List(count) { i -> -effHalf + i * step }
        }

        // Includes sculpted frosted cradle cushion around the dome
        val domeR = domeDiameter / 2f + 12f
        val labelH = if (showLabels) 18f else 0f
        val domeCyFromBot = domeBottomPad + domeDiameter / 2f
        val toolTopFromBot = domeBottomPad + toolLabelH + toolSize + 10f
        val minOuterCyFromBot = toolTopFromBot + 18f + labelH + iconSize / 2f
        val outerY = -(minOuterCyFromBot - domeCyFromBot)
        val rawPeakY = -(domeR + 14f + labelH + iconSize / 2f)
        val peakY = minOf(rawPeakY, outerY - 38f)

        val slots = xs.map { x ->
            val u = (abs(x) / spanHalf).coerceIn(0f, 1f)
            val arch = cos(u * PI * 0.48).toFloat()
            var y = outerY + (peakY - outerY) * arch

            // Enforce sculpted dock cradle radial clearance for orb + bottom label pill
            if (abs(x) < domeR + labelWidth / 2f) {
                val nearX = (abs(x) - labelWidth / 2f).coerceAtLeast(0f)
                val clearedR = domeR + 8f
                val domeYAtX = -sqrt((clearedR * clearedR - nearX * nearX).coerceAtLeast(0f))
                val maxAllowedY = domeYAtX - iconSize / 2f - labelH
                y = minOf(y, maxAllowedY)
            }
            SlotOffset(xDp = x, yDp = y)
        }

        val maxRise = slots.maxOfOrNull { -it.yDp } ?: (domeR + 40f)
        val containerHeight = domeCyFromBot + maxRise + iconSize / 2f + 14f

        return Metrics(
            domeDiameterDp = domeDiameter,
            arcRadiusXDp = spanHalf,
            arcRadiusYDp = maxRise,
            iconSizeDp = iconSize,
            labelWidthDp = labelWidth,
            toolButtonSizeDp = toolSize,
            toolSidePaddingDp = toolSidePad,
            toolGapDp = toolGap,
            domeBottomPadDp = domeBottomPad,
            containerHeightDp = containerHeight,
            slotOffsets = slots
        )
    }

    /** Returns symmetric angles in degrees (-90° = straight up) for legacy callers. */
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
 * - Upper zone: legible frosted header stage with uppercase date, editorial clock with accent colon,
 *   and compact frosted glance pills (Weather, Next Event, Battery, Active Timer, Quick Note).
 * - Optional middle slot: clean open wallpaper by default, or hosts a pinned Android Widget if chosen.
 * - Lower thumb zone: frosted deck pill bar, equally-spaced arch of tinted translucent app orbs
 *   with crisp legible label pills, a Living Halo glass T9 Dial dome (4 flippable faces),
 *   and unified long-press-customizable flanking quick-tool buttons.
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
    onToggleFocusTask: (String) -> Unit,
    onOpenAddFocusTask: () -> Unit,
    onMediaPlayPause: () -> Unit,
    onMediaSkipNext: () -> Unit,
    onMediaSkipPrev: () -> Unit,
    onOpenMusicAppOrPicker: () -> Unit,
    onOpenMusicAppPicker: () -> Unit,
    onOpenWeatherAppOrPicker: () -> Unit,
    onOpenWeatherAppPicker: () -> Unit,
    onSelectCenterHubFace: (com.spinelauncher.data.CenterHubFace) -> Unit,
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
    val domeFace = when (prefs.centerHubFace) {
        com.spinelauncher.data.CenterHubFace.PRIMARY -> ThumbDomeFace.T9_DIAL
        com.spinelauncher.data.CenterHubFace.MEDIA -> ThumbDomeFace.MEDIA
        com.spinelauncher.data.CenterHubFace.TIMER -> ThumbDomeFace.TIMER
        com.spinelauncher.data.CenterHubFace.WEATHER -> ThumbDomeFace.WEATHER
    }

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
    val haloWavePhaseRad by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "arcHaloWavePhase"
    )

    var mediaClockElapsedMs by remember { mutableLongStateOf(SystemClock.elapsedRealtime()) }
    LaunchedEffect(domeFace, state.nowPlaying) {
        mediaClockElapsedMs = SystemClock.elapsedRealtime()
        val np = state.nowPlaying
        if (domeFace == ThumbDomeFace.MEDIA && np != null && np.isPlaying) {
            while (true) {
                delay(250L)
                mediaClockElapsedMs = SystemClock.elapsedRealtime()
            }
        }
    }

    val isMediaWavePlaying = domeFace == ThumbDomeFace.MEDIA && state.nowPlaying?.isPlaying == true
    val animatedWaveAmpDp by animateFloatAsState(
        targetValue = if (isMediaWavePlaying) 2.2f else 0f,
        animationSpec = tween(durationMillis = 360, easing = FastOutSlowInEasing),
        label = "arcHaloWaveAmp"
    )

    // Living Halo Progress & Accent Color (all 4 faces live: Timer, Music timeline, Weather temp/sky, Battery)
    val targetHaloProgress = when {
        state.isTimerRunning || domeFace == ThumbDomeFace.TIMER ->
            (state.timerSecondsRemaining / 900f).coerceIn(0.04f, 1f)
        domeFace == ThumbDomeFace.MEDIA ->
            LivingHaloResolver.musicProgress(state.nowPlaying, mediaClockElapsedMs)
        domeFace == ThumbDomeFace.WEATHER ->
            LivingHaloResolver.weatherProgress(state.weather)
        else ->
            (state.clockBattery.batteryPercent / 100f).coerceIn(0.06f, 1f)
    }
    val targetHaloColor = when {
        state.isTimerRunning || domeFace == ThumbDomeFace.TIMER -> Color(0xFFFB923C) // Warm Amber
        domeFace == ThumbDomeFace.MEDIA -> when {
            state.nowPlaying?.isPlaying == true -> Color(0xFF4ADE80)
            state.nowPlaying != null -> Color(0xFF4ADE80).copy(alpha = 0.52f)
            else -> palette.inkMuted
        }
        domeFace == ThumbDomeFace.WEATHER ->
            Color(LivingHaloResolver.weatherColorArgb(state.weather))
        state.clockBattery.isCharging -> Color(0xFF34D399) // Charging Emerald
        state.clockBattery.batteryPercent <= 20 -> Color(0xFFFBBF24) // Low Battery Gold
        else -> palette.accent // Material You Dynamic Halo Accent
    }
    val animatedHaloProgress by animateFloatAsState(
        targetValue = targetHaloProgress,
        animationSpec = if (isMediaWavePlaying) tween(durationMillis = 260, easing = LinearEasing)
            else tween(durationMillis = 480, easing = FastOutSlowInEasing),
        label = "arcHaloProgress"
    )
    val animatedHaloColor by animateColorAsState(
        targetValue = targetHaloColor,
        animationSpec = tween(durationMillis = 360),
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

    val accentBg = palette.accentContainer
    val accentFg = palette.onAccentContainer
    val navBottomDp = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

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
                val headerTextShadow = remember(state.isLightMode) { adaptiveTextShadow(state.isLightMode, strong = false) }
                val clockTextShadow = remember(state.isLightMode) { adaptiveTextShadow(state.isLightMode, strong = true) }

                // 0. Discreet Top-Right Utility Controls (G / Alerts / Settings)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 18.dp, end = 18.dp, top = 8.dp),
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

                Spacer(modifier = Modifier.height(14.dp))

                // 1. Centered Editorial Hero Clock + Single-Line Date & Weather Subtitle (matches mockup 1:1)
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp)
                ) {
                    val heroClockSp = (prefs.clockSizeSp * 1.24f).coerceIn(60f, 88f)
                    Text(
                        text = state.clockBattery.timeText,
                        color = palette.ink,
                        fontSize = heroClockSp.sp,
                        fontWeight = if (state.isLightMode) FontWeight.Normal else FontWeight.Light,
                        letterSpacing = (-2.5).sp,
                        lineHeight = (heroClockSp * 0.98f).sp,
                        style = TextStyle(shadow = clockTextShadow),
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        softWrap = false,
                        modifier = Modifier.clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onExecuteQuickAction(QuickActionType.ALARMS)
                        }
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    // Single clean centered line: Thu, Dec 24 • 72° Clear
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
                    val w = state.weather
                    val weatherText = if (w != null) "${w.tempDisplay}° ${w.condition}" else "${state.clockBattery.batteryPercent}%"

                    Row(
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = cleanDate,
                            color = palette.inkMuted,
                            fontSize = 14.5.sp,
                            fontWeight = FontWeight.Medium,
                            style = TextStyle(shadow = headerTextShadow),
                            maxLines = 1,
                            modifier = Modifier.clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onOpenCalendarEvent(state.nextEvent?.startTimeMillis)
                            }
                        )
                        Text(
                            text = "  •  ",
                            color = palette.inkFaint,
                            fontSize = 14.sp,
                            style = TextStyle(shadow = headerTextShadow)
                        )
                        Text(
                            text = weatherText,
                            color = palette.inkMuted,
                            fontSize = 14.5.sp,
                            fontWeight = FontWeight.Medium,
                            style = TextStyle(shadow = headerTextShadow),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onRefreshWeatherOrSettings()
                            }
                        )
                    }

                    val activeDeckName = state.decks.getOrNull(state.activeDeckIndex)?.name ?: "Daily"
                    var showDeckToast by remember { mutableStateOf(false) }
                    var lastDeckIdx by remember { mutableStateOf(state.activeDeckIndex) }
                    LaunchedEffect(state.activeDeckIndex, prefs.hideDeckBar) {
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
                        Spacer(modifier = Modifier.height(18.dp))

                        // 2. Full-Width Frosted Material 3 Expressive Deck Switcher Pill right under the clock!
                        val deckBarShape = RoundedCornerShape(999.dp)
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth(0.88f)
                                .shadow(
                                    elevation = 10.dp,
                                    shape = deckBarShape,
                                    ambientColor = palette.glassDropHalo,
                                    spotColor = palette.glassDropHalo
                                )
                                .clip(deckBarShape)
                                .background(palette.glassCard.copy(alpha = if (state.isLightMode) 0.90f else 0.74f))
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
                                    .padding(top = 12.dp)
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
                                modifier = Modifier.padding(top = 12.dp)
                            )
                        }
                    }

                    // Optional subtle centered micro-glance pill (only when an active event, timer, or note exists)
                    val activeTimerText = if (state.isTimerRunning) {
                        String.format(Locale.US, "Focus %d:%02d", state.timerSecondsRemaining / 60, state.timerSecondsRemaining % 60)
                    } else null
                    val nextEventText = state.nextEvent?.let { ev ->
                        val shortTitle = if (ev.title.length > 18) ev.title.take(17) + "…" else ev.title
                        "$shortTitle • ${timeFmt.format(Date(ev.startTimeMillis))}"
                    }
                    val noteText = prefs.quickNote.takeIf { it.isNotBlank() }?.let {
                        if (it.length > 26) it.take(25) + "…" else it
                    }
                    val microGlance = activeTimerText ?: nextEventText ?: noteText
                    if (microGlance != null) {
                        Spacer(modifier = Modifier.height(10.dp))
                        val microShape = RoundedCornerShape(999.dp)
                        Box(
                            modifier = Modifier
                                .clip(microShape)
                                .background(palette.glassSurface.copy(alpha = if (state.isLightMode) 0.76f else 0.56f))
                                .border(0.75.dp, palette.glassBorder, microShape)
                                .clickable {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    when {
                                        activeTimerText != null -> onSelectCenterHubFace(com.spinelauncher.data.CenterHubFace.TIMER)
                                        nextEventText != null -> onOpenCalendarEvent(state.nextEvent?.startTimeMillis)
                                        else -> onOpenQuickNoteEditor()
                                    }
                                }
                                .padding(horizontal = 12.dp, vertical = 5.dp)
                        ) {
                            Text(
                                text = microGlance,
                                color = palette.ink,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                // Flexible serene breathing wallpaper canvas (or Material 3 Expressive / pinned Android Widget)
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    if (prefs.expressiveWidget != com.spinelauncher.data.ExpressiveHomeWidget.NONE) {
                        ExpressiveHomeWidgetHost(
                            widget = prefs.expressiveWidget,
                            state = state,
                            compact = false,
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

                // 3. Bottom Thumb Arc Zone: Ambient Glow + Half-Arc App Orbs + Glass T9 Dome + Flanking Quick Tools
                val arcApps = state.activeDeckApps.take(6)
                BoxWithConstraints(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    val metrics = remember(maxWidth, prefs.iconSizeDp, arcApps.size, prefs.showAppLabels, navBottomDp) {
                        ThumbArcGeometry.computeMetrics(
                            screenWidthDp = maxWidth.value,
                            requestedIconSizeDp = prefs.iconSizeDp,
                            itemCount = arcApps.size,
                            showLabels = prefs.showAppLabels,
                            navBottomPadDp = navBottomDp.value
                        )
                    }
                    val containerW = maxWidth
                    val containerH = metrics.containerHeightDp.dp
                    val domeDiameter = metrics.domeDiameterDp.dp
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
                        // Layer A: Sculpted Frosted Bottom Dock Cradle + Soft Ambient Aura + Living Halo Ring
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val w = size.width
                            val h = size.height
                            val cxPx = cxDp.toPx()
                            val cyPx = cyDp.toPx()
                            val domeR = domeDiameter.toPx() / 2f
                            val cradleR = domeR + 11.dp.toPx()
                            val shelfTopY = (h - (metrics.domeBottomPadDp + 16f + metrics.toolButtonSizeDp + 14f).dp.toPx())
                                .coerceAtLeast(cyPx - cradleR + 24.dp.toPx())
                            val cradleTopY = (cyPx - cradleR).coerceAtLeast(4.dp.toPx())
                            val cornerR = 24.dp.toPx()
                            val toolBlockRightPx = (metrics.toolSidePaddingDp + 2f * (metrics.toolButtonSizeDp + 4f) + metrics.toolGapDp + 6f).dp.toPx()
                            val maxClearArchSpan = (cxPx - toolBlockRightPx).coerceAtLeast(cradleR + 6.dp.toPx())
                            val archSpanX = (cradleR + 22.dp.toPx()).coerceAtMost(minOf(w * 0.40f, maxClearArchSpan))

                            val haloAccent = animatedHaloColor
                            val glowColor = if (prefs.haloRingEnabled) haloAccent else palette.ink
                            val auraRadius = cradleR * 1.95f
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(
                                        glowColor.copy(alpha = haloAlpha * if (prefs.haloRingEnabled) 0.28f else 0.14f),
                                        glowColor.copy(alpha = haloAlpha * if (prefs.haloRingEnabled) 0.08f else 0.03f),
                                        Color.Transparent
                                    ),
                                    center = Offset(cxPx, cyPx),
                                    radius = auraRadius
                                ),
                                radius = auraRadius,
                                center = Offset(cxPx, cyPx)
                            )

                            // Continuous sculpted frosted bottom dock shelf curving smoothly over the T9 Dome
                            val leftArchStart = (cxPx - archSpanX).coerceAtLeast(cornerR + 8.dp.toPx())
                            val rightArchEnd = (cxPx + archSpanX).coerceAtMost(w - cornerR - 8.dp.toPx())

                            val topContour = Path().apply {
                                moveTo(0f, shelfTopY + cornerR)
                                quadraticTo(0f, shelfTopY, cornerR, shelfTopY)
                                lineTo(leftArchStart, shelfTopY)
                                cubicTo(
                                    cxPx - cradleR * 1.04f, shelfTopY,
                                    cxPx - cradleR * 0.74f, cradleTopY,
                                    cxPx, cradleTopY
                                )
                                cubicTo(
                                    cxPx + cradleR * 0.74f, cradleTopY,
                                    cxPx + cradleR * 1.04f, shelfTopY,
                                    rightArchEnd, shelfTopY
                                )
                                lineTo(w - cornerR, shelfTopY)
                                quadraticTo(w, shelfTopY, w, shelfTopY + cornerR)
                            }
                            val dockFillPath = Path().apply {
                                addPath(topContour)
                                lineTo(w, h)
                                lineTo(0f, h)
                                close()
                            }

                            drawPath(
                                path = topContour,
                                color = palette.glassDropHalo.copy(alpha = if (state.isLightMode) 0.16f else 0.36f),
                                style = Stroke(width = 7.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                            )

                            drawPath(
                                path = dockFillPath,
                                brush = Brush.verticalGradient(
                                    colors = listOf(
                                        palette.glassCard.copy(alpha = if (state.isLightMode) 0.92f else 0.80f),
                                        palette.glassCard.copy(alpha = if (state.isLightMode) 0.96f else 0.90f)
                                    ),
                                    startY = cradleTopY,
                                    endY = h
                                )
                            )

                            drawPath(
                                path = topContour,
                                color = palette.glassBorder.copy(alpha = if (state.isLightMode) 0.92f else 0.44f),
                                style = Stroke(width = 1.15.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                            )

                            if (prefs.haloRingEnabled) {
                                val haloDiameterPx = domeDiameter.toPx() + 8.dp.toPx()
                                drawLivingHaloRing(
                                    center = Offset(cxPx, cyPx),
                                    haloDiameterPx = haloDiameterPx,
                                    progress = animatedHaloProgress,
                                    accentColor = haloAccent,
                                    trackColor = palette.glassBorder.copy(alpha = 0.42f),
                                    bloomAlpha = (haloAlpha + 0.14f).coerceIn(0.18f, 0.42f),
                                    trackStrokePx = 2.2.dp.toPx(),
                                    bloomStrokePx = 7.dp.toPx(),
                                    coreStrokePx = 3.2.dp.toPx(),
                                    waveAmplitudePx = animatedWaveAmpDp.dp.toPx(),
                                    wavePhaseRad = haloWavePhaseRad,
                                    wavesPerFullCircle = 16f,
                                    showPlayheadDot = domeFace == ThumbDomeFace.MEDIA && state.nowPlaying != null
                                )
                            }
                        }

                        // Layer B: Equally-Spaced Arch of Translucent Tinted Circular App Orbs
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
                            val labelShadow = remember(state.isLightMode) { adaptiveTextShadow(state.isLightMode, strong = false) }
                            val labelPillShape = RoundedCornerShape(999.dp)
                            val labelPillBg = if (state.isLightMode) {
                                palette.glassCard.copy(alpha = 0.88f)
                            } else {
                                Color(0xFF0A120E).copy(alpha = 0.62f)
                            }
                            val slotOffsets = remember(containerW, prefs.iconSizeDp, apps.size, prefs.showAppLabels, navBottomDp) {
                                ThumbArcGeometry.computeMetrics(
                                    screenWidthDp = containerW.value,
                                    requestedIconSizeDp = prefs.iconSizeDp,
                                    itemCount = apps.size,
                                    showLabels = prefs.showAppLabels,
                                    navBottomPadDp = navBottomDp.value
                                ).slotOffsets
                            }
                            Box(modifier = Modifier.fillMaxSize()) {
                                apps.forEachIndexed { idx, app ->
                                    val slot = slotOffsets.getOrNull(idx) ?: return@forEachIndexed
                                    val unreadCount = state.unreadCountsByPackage[app.packageName] ?: 0
                                    val isFocused = state.expandedSubTrayAppId == app.id
                                    val isDimmed = state.expandedSubTrayAppId != null && !isFocused

                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        modifier = Modifier
                                            .offset {
                                                val centerX = cxDp.toPx() + slot.xDp.dp.toPx()
                                                val centerY = cyDp.toPx() + slot.yDp.dp.toPx()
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
                                            Box(
                                                contentAlignment = Alignment.Center,
                                                modifier = Modifier
                                                    .clip(labelPillShape)
                                                    .background(labelPillBg)
                                                    .border(
                                                        width = 0.6.dp,
                                                        color = palette.glassBorder.copy(alpha = if (state.isLightMode) 0.85f else 0.35f),
                                                        shape = labelPillShape
                                                    )
                                                    .padding(horizontal = 5.dp, vertical = 1.dp)
                                            ) {
                                                Text(
                                                    text = app.label,
                                                    color = if (isDimmed) palette.inkFaint else palette.ink,
                                                    fontSize = 9.5.sp,
                                                    lineHeight = 11.5.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    style = TextStyle(shadow = labelShadow),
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

                        // Layer C: Center Frosted Glass T9 Dial Dome (Tap -> T9 / Action, Swipe ↕ -> Flip Faces)
                        var domeSwipeAccumY by remember { mutableFloatStateOf(0f) }
                        var domeSwipedY by remember { mutableStateOf(false) }

                        fun cycleDomeFace(delta: Int) {
                            onCycleCenterHubFace(delta)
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
                                .combinedClickable(
                                    onClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        when (domeFace) {
                                            ThumbDomeFace.T9_DIAL -> onOpenDrawer()
                                            ThumbDomeFace.MEDIA -> onOpenMusicAppOrPicker()
                                            ThumbDomeFace.TIMER -> onExecuteQuickAction(QuickActionType.TIMER)
                                            ThumbDomeFace.WEATHER -> onOpenWeatherAppOrPicker()
                                        }
                                    },
                                    onLongClick = {
                                        when (domeFace) {
                                            ThumbDomeFace.MEDIA -> {
                                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                onOpenMusicAppPicker()
                                            }
                                            ThumbDomeFace.WEATHER -> {
                                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                onOpenWeatherAppPicker()
                                            }
                                            else -> Unit
                                        }
                                    }
                                )
                        ) {
                            val showMusicArt = domeFace == ThumbDomeFace.MEDIA && state.nowPlaying?.albumArt != null
                            if (showMusicArt) {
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
                                                        Color.Black.copy(alpha = 0.58f),
                                                        Color.Black.copy(alpha = 0.42f),
                                                        Color.Black.copy(alpha = 0.68f)
                                                    )
                                                )
                                            )
                                    )
                                }
                            }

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
                                                Color.White.copy(
                                                    alpha = when {
                                                        showMusicArt -> 0.20f
                                                        state.isLightMode -> 0.62f
                                                        else -> 0.14f
                                                    }
                                                ),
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
                                modifier = Modifier.padding(
                                    start = if (domeFace == ThumbDomeFace.MEDIA) 4.dp else 10.dp,
                                    end = if (domeFace == ThumbDomeFace.MEDIA) 4.dp else 10.dp,
                                    top = 10.dp,
                                    bottom = 18.dp
                                )
                            ) { face ->
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    when (face) {
                                        ThumbDomeFace.T9_DIAL -> {
                                            Text(
                                                text = "T9",
                                                color = palette.ink,
                                                fontSize = 28.sp,
                                                fontWeight = FontWeight.Bold,
                                                letterSpacing = 0.5.sp,
                                                lineHeight = 29.sp,
                                                maxLines = 1
                                            )
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Text(
                                                text = "DIAL",
                                                color = palette.inkMuted,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                letterSpacing = 2.sp,
                                                maxLines = 1
                                            )
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = buildString {
                                                    append("${state.clockBattery.batteryPercent}%")
                                                    if (state.clockBattery.isCharging) append(" ⚡")
                                                },
                                                color = palette.inkFaint,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Medium,
                                                maxLines = 1
                                            )
                                        }

                                        ThumbDomeFace.MEDIA -> {
                                            val np = state.nowPlaying
                                            if (np != null) {
                                                val hasArt = np.albumArt != null
                                                val titleInk = if (hasArt) Color.White else palette.ink
                                                val artistInk = if (hasArt) Color.White.copy(alpha = 0.80f) else palette.inkMuted
                                                val skipBg = if (hasArt) Color.Black.copy(alpha = 0.40f) else palette.glassSurface
                                                val skipBorder = if (hasArt) Color.White.copy(alpha = 0.24f) else palette.glassBorder
                                                val skipTint = if (hasArt) Color.White else palette.ink
                                                val playSize = (domeDiameter * 0.34f).coerceIn(38.dp, 46.dp)
                                                val skipSize = (domeDiameter * 0.24f).coerceIn(26.dp, 34.dp)

                                                Text(
                                                    text = np.title,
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
                                                            imageVector = if (np.isPlaying) Icons.Outlined.Pause else Icons.Outlined.PlayArrow,
                                                            contentDescription = if (np.isPlaying) "Pause" else "Play",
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
                                                        .size(36.dp)
                                                        .clip(CircleShape)
                                                        .background(palette.accentContainer)
                                                        .border(0.75.dp, palette.accent.copy(alpha = 0.35f), CircleShape),
                                                    contentAlignment = Alignment.Center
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

                                        ThumbDomeFace.TIMER -> {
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
                                                text = String.format(Locale.US, "%02d:%02d", mins, secs),
                                                color = palette.ink,
                                                fontSize = 31.sp,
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

                                        ThumbDomeFace.WEATHER -> {
                                            val w = state.weather
                                            if (w != null) {
                                                Text(
                                                    text = "${w.tempDisplay}°",
                                                    color = palette.ink,
                                                    fontSize = 34.sp,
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

                            // Ultra-subtle 4-dot face switcher tucked inside the bottom rim of the dome
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .padding(bottom = 8.dp)
                                    .clip(RoundedCornerShape(999.dp))
                                    .clickable {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        cycleDomeFace(1)
                                    }
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                ThumbDomeFace.entries.forEach { f ->
                                    val active = f == domeFace
                                    Box(
                                        modifier = Modifier
                                            .size(width = if (active) 9.dp else 3.5.dp, height = 3.5.dp)
                                            .clip(CircleShape)
                                            .background(
                                                when {
                                                    showMusicArt && active -> Color.White
                                                    showMusicArt -> Color.White.copy(alpha = 0.45f)
                                                    active -> palette.accent.copy(alpha = 0.85f)
                                                    else -> palette.inkFaint.copy(alpha = 0.45f)
                                                }
                                            )
                                    )
                                }
                            }
                        }

                        // Layer D: Labeled Unified Customizable Quick Dock inside the Sculpted Shelf
                        val defaultThumbActions = remember(prefs.enabledQuickActions) {
                            if (prefs.enabledQuickActions.size <= 4) {
                                prefs.enabledQuickActions
                            } else {
                                val preferred = listOf(
                                    QuickActionType.TIMER,
                                    QuickActionType.TORCH,
                                    QuickActionType.WIFI,
                                    QuickActionType.CAMERA
                                ).filter { it in prefs.enabledQuickActions }
                                val extras = prefs.enabledQuickActions.filter { it !in preferred }
                                (preferred + extras).take(4)
                            }
                        }
                        val appsById = remember(state.allApps) { state.allApps.associateBy { it.id } }
                        val dockSlots = remember(defaultThumbActions, prefs.customDockSlots) {
                            defaultThumbActions.mapIndexed { idx, defaultAction ->
                                val key = "thumb_$idx"
                                val target = DockSlotTarget.decode(prefs.customDockSlots[key])
                                    ?: DockSlotTarget.Action(defaultAction)
                                key to target
                            }
                        }
                        if (dockSlots.isNotEmpty()) {
                            val splitAt = (dockSlots.size + 1) / 2
                            val leftSlots = dockSlots.take(splitAt)
                            val rightSlots = dockSlots.drop(splitAt)
                            val toolSize = metrics.toolButtonSizeDp.dp
                            val toolBottomPad = (metrics.domeBottomPadDp - 2f).coerceAtLeast(10f).dp

                            if (leftSlots.isNotEmpty()) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(metrics.toolGapDp.dp),
                                    modifier = Modifier
                                        .align(Alignment.BottomStart)
                                        .padding(start = metrics.toolSidePaddingDp.dp, bottom = toolBottomPad)
                                ) {
                                    leftSlots.forEach { (slotKey, target) ->
                                        ThumbQuickToolCircle(
                                            target = target,
                                            resolvedApp = (target as? DockSlotTarget.App)?.let { appsById[it.appId] },
                                            iconCache = iconCache,
                                            state = state,
                                            size = toolSize,
                                            glassBrush = glassPillBrush,
                                            accentBg = accentBg,
                                            accentFg = accentFg,
                                            onExecute = { onExecuteDockSlot(target) },
                                            onCustomize = { onCustomizeDockSlot(slotKey) }
                                        )
                                    }
                                }
                            }

                            if (rightSlots.isNotEmpty()) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(metrics.toolGapDp.dp),
                                    modifier = Modifier
                                        .align(Alignment.BottomEnd)
                                        .padding(end = metrics.toolSidePaddingDp.dp, bottom = toolBottomPad)
                                ) {
                                    rightSlots.forEach { (slotKey, target) ->
                                        ThumbQuickToolCircle(
                                            target = target,
                                            resolvedApp = (target as? DockSlotTarget.App)?.let { appsById[it.appId] },
                                            iconCache = iconCache,
                                            state = state,
                                            size = toolSize,
                                            glassBrush = glassPillBrush,
                                            accentBg = accentBg,
                                            accentFg = accentFg,
                                            onExecute = { onExecuteDockSlot(target) },
                                            onCustomize = { onCustomizeDockSlot(slotKey) }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 4. Long-Press Sub-Tray & Notification Peek Card (with clean outside-tap dismissal scrim)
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
                }
            }

            // 5. Elastic Google Discover Pull-Out Pill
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

@Composable
private fun ThumbArcVignette(
    isLight: Boolean,
    strength: Float
) {
    val tint = if (isLight) Color(0xFFF6F5F0) else Color(0xFF060B08)
    val topAlpha = (if (isLight) 0.34f + 0.28f * strength else 0.16f + 0.24f * strength).coerceIn(0.16f, 0.62f)
    val bottomAlpha = (if (isLight) 0.36f + 0.28f * strength else 0.20f + 0.26f * strength).coerceIn(0.20f, 0.66f)

    Canvas(modifier = Modifier.fillMaxSize()) {
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(tint.copy(alpha = topAlpha), Color.Transparent),
                startY = 0f,
                endY = size.height * 0.40f
            )
        )
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color.Transparent, tint.copy(alpha = bottomAlpha)),
                startY = size.height * 0.52f,
                endY = size.height
            )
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
    target: DockSlotTarget,
    resolvedApp: AppEntry?,
    iconCache: MonochromeIconCache,
    state: LauncherUiState,
    size: Dp,
    glassBrush: Brush,
    accentBg: Color,
    accentFg: Color,
    onExecute: () -> Unit,
    onCustomize: () -> Unit
) {
    val palette = LocalSpinePalette.current
    val haptic = LocalHapticFeedback.current
    val prefs = state.prefs
    val colWidth = size + 4.dp

    if (target is DockSlotTarget.App && resolvedApp != null) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.width(colWidth)
        ) {
            ThumbArcOrbIcon(
                app = resolvedApp,
                iconCache = iconCache,
                size = size,
                shapeStyle = IconShapeStyle.SCULPTED_LEAF,
                colorStyle = prefs.iconColorStyle,
                renderStyle = prefs.iconRenderStyle,
                iconPackPackage = prefs.iconPackPackage,
                useBespokeVectors = prefs.useBespokeVectors,
                unreadCount = state.unreadCountsByPackage[resolvedApp.packageName] ?: 0,
                badgeStyle = prefs.notificationBadgeStyle,
                isFocused = false,
                isDimmed = false,
                onClick = onExecute,
                onLongClick = onCustomize
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = resolvedApp.label,
                color = palette.ink,
                fontSize = 9.5.sp,
                lineHeight = 11.sp,
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        return
    }

    val action = (target as? DockSlotTarget.Action)?.action ?: QuickActionType.TIMER
    val isTorchOn = state.isTorchOn
    val isTimerRunning = state.isTimerRunning
    val hasSavedNote = prefs.quickNote.isNotBlank()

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

    val labelText = when (action) {
        QuickActionType.TIMER -> {
            if (isTimerRunning || state.timerSecondsRemaining != 15 * 60) {
                String.format(Locale.US, "%d:%02d", state.timerSecondsRemaining / 60, state.timerSecondsRemaining % 60)
            } else "Timer"
        }
        QuickActionType.TORCH -> if (isTorchOn) "On" else "Torch"
        else -> action.label
    }

    val isLiveActive = when (action) {
        QuickActionType.TORCH -> isTorchOn
        QuickActionType.TIMER -> isTimerRunning
        QuickActionType.NOTE -> hasSavedNote
        else -> false
    }

    val bgColor = when {
        action == QuickActionType.TIMER && isTimerRunning -> Color(0xFFFB923C)
        isLiveActive -> accentBg
        else -> palette.glassSurface
    }
    val fgColor = when {
        action == QuickActionType.TIMER && isTimerRunning -> Color(0xFF1A0F05)
        isLiveActive -> accentFg
        else -> palette.ink
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.width(colWidth)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(size)
                .shadow(
                    elevation = if (isLiveActive) 6.dp else 3.dp,
                    shape = CircleShape,
                    ambientColor = palette.glassDropHalo,
                    spotColor = palette.glassDropHalo
                )
                .clip(CircleShape)
                .then(
                    if (isLiveActive) {
                        Modifier.background(bgColor)
                    } else {
                        Modifier
                            .background(if (palette.isLight) Color.White.copy(alpha = 0.86f) else palette.glassSurface)
                            .border(0.9.dp, palette.glassBorder, CircleShape)
                    }
                )
                .combinedClickable(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onExecute()
                    },
                    onLongClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onCustomize()
                    }
                )
        ) {
            Icon(
                imageVector = icon,
                contentDescription = labelText,
                tint = fgColor,
                modifier = Modifier.size(18.dp)
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = labelText,
            color = palette.ink,
            fontSize = 9.5.sp,
            lineHeight = 11.sp,
            fontWeight = if (isLiveActive) FontWeight.SemiBold else FontWeight.Medium,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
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

        // Only show user-pinned sub-apps when explicitly configured (no generic suggested apps)
        if (subApps.isNotEmpty()) {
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
        }

        // Direct App-Specific Android Shortcuts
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
