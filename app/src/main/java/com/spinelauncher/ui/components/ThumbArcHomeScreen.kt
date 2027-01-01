package com.spinelauncher.ui.components

import com.spinelauncher.data.deviceReading
import com.spinelauncher.data.needsMediaAccess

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
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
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
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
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
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material.icons.outlined.Bedtime
import androidx.compose.material.icons.outlined.Crop
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.VisibilityOff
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
import com.spinelauncher.ui.theme.SpineText as Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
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

/** Spring press-scale state read inside graphicsLayer for zero-recomposition GPU feedback. */
@Composable
private fun rememberPressScaleState(
    source: MutableInteractionSource,
    pressedScale: Float
): State<Float> {
    val pressed by source.collectIsPressedAsState()
    return animateFloatAsState(
        targetValue = if (pressed) pressedScale else 1f,
        animationSpec = spring(dampingRatio = 0.78f, stiffness = 620f),
        label = "thumbArcPress"
    )
}

private enum class ThumbDomeFace { T9_DIAL, MEDIA, TIMER, WEATHER, DEVICES }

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
        val domeBottomPad = 24f + navBottomPadDp.coerceAtLeast(0f)
        val toolLabelH = 16f
        val toolSidePad = if (screenWidthDp >= 395f) 18f else 14f
        val toolGap = if (screenWidthDp >= 395f) 10f else 7f
        // Reserve guaranteed clearance for the minimum dome, halo margins, and four labeled columns
        val fixedWidth = 108f + 2f * (18f + toolSidePad + toolGap) + 4f * 4f
        val preferredToolSize = if (screenWidthDp >= 395f) 38f else 35f
        val toolSize = ((screenWidthDp - fixedWidth) / 4f).coerceIn(28f, preferredToolSize)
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

        // Includes floating Crescent Island cushion around the dome and arched inner shortcuts
        val domeR = domeDiameter / 2f + 12f
        val labelH = if (showLabels) 18f else 0f
        val domeCyFromBot = domeBottomPad + domeDiameter / 2f
        val toolTopFromBot = domeBottomPad + toolLabelH + toolSize + 18f
        val minOuterCyFromBot = toolTopFromBot + 16f + labelH + iconSize / 2f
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
@androidx.compose.runtime.Immutable
class ThumbArcCallbacks(
    val onLaunchApp: (AppEntry) -> Unit,
    val onLaunchShortcut: (ShortcutSearchResult) -> Unit,
    val onOpenCalendarEvent: (Long?) -> Unit,
    val onRefreshWeatherOrSettings: () -> Unit,
    val onOpenAlertDigest: () -> Unit,
    val onOpenQuickNoteEditor: () -> Unit,
    val onToggleFocusTask: (String) -> Unit,
    val onOpenAddFocusTask: () -> Unit,
    val onMediaPlayPause: () -> Unit,
    val onMediaSkipNext: () -> Unit,
    val onMediaSkipPrev: () -> Unit,
    val onOpenMusicAppOrPicker: () -> Unit,
    val onOpenMusicAppPicker: () -> Unit,
    val onOpenWeatherAppOrPicker: () -> Unit,
    val onOpenWeatherAppPicker: () -> Unit,
    val onSelectCenterHubFace: (com.spinelauncher.data.CenterHubFace) -> Unit,
    val onCycleCenterHubFace: (Int) -> Unit,
    val onOpenNotificationAccess: () -> Unit,
    val onExecuteQuickAction: (QuickActionType) -> Unit,
    val onExecuteDockSlot: (DockSlotTarget) -> Unit,
    val onCustomizeDockSlot: (String) -> Unit,
    val onResetTimer: () -> Unit,
    val onToggleSubTray: (AppEntry) -> Unit,
    val onCloseSubTray: () -> Unit,
    val onCustomizeSubTray: (String) -> Unit,
    val onDismissNotification: (String) -> Unit,
    val onSelectDeck: (Int) -> Unit,
    val onEditDeckDirect: (Int) -> Unit,
    val onCycleDeck: (Int) -> Unit,
    val onOpenDrawer: () -> Unit,
    val onExpandShade: () -> Unit,
    val onDoubleTapSleep: () -> Unit,
    val onOpenGoogleFeed: () -> Unit,
    val onOpenSettings: () -> Unit,
    val onRequestEcosystemPermissions: () -> Unit = {},
    val onRenameApp: (String) -> Unit = {},
    val onToggleHideApp: (String) -> Unit = {},
    val onReplyNotification: (String, String) -> Unit = { _, _ -> },
    val onMediaSeekTo: (Long) -> Unit = {},
    val onSetTimerDurationMinutes: (Int) -> Unit = {}
)

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ThumbArcHomeScreen(
    state: LauncherUiState,
    iconCache: MonochromeIconCache,
    widgetHostManager: SpineWidgetHostManager,
    callbacks: ThumbArcCallbacks,
    modifier: Modifier = Modifier
) { with(callbacks) {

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
    val animatedFeedPull by animateFloatAsState(
        targetValue = feedPullProgress,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "arcFeedPull"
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

                        SettingsIconButton(
                            hasUpdate = state.updateCheckResult is com.spinelauncher.data.UpdateCheckResult.UpdateAvailable,
                            isLightMode = state.isLightMode,
                            onClick = onOpenSettings
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                ThumbArcHeroHeader(
                    state = state,
                    timeFmt = timeFmt,
                    headerTextShadow = headerTextShadow,
                    clockTextShadow = clockTextShadow,
                    onOpenCalendarEvent = onOpenCalendarEvent,
                    onRefreshWeatherOrSettings = onRefreshWeatherOrSettings,
                    onOpenQuickNoteEditor = onOpenQuickNoteEditor,
                    onOpenMusicAppOrPicker = onOpenMusicAppOrPicker,
                    onSelectCenterHubFace = onSelectCenterHubFace,
                    onExecuteQuickAction = onExecuteQuickAction,
                    onSelectDeck = onSelectDeck,
                    onEditDeckDirect = onEditDeckDirect
                )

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

                ThumbArcBottomDockStage(
                    state = state,
                    iconCache = iconCache,
                    glassPillBrush = glassPillBrush,
                    accentBg = accentBg,
                    accentFg = accentFg,
                    navBottomDp = navBottomDp,
                    onLaunchApp = onLaunchApp,
                    onToggleSubTray = onToggleSubTray,
                    onRefreshWeatherOrSettings = onRefreshWeatherOrSettings,
                    onMediaPlayPause = onMediaPlayPause,
                    onMediaSkipNext = onMediaSkipNext,
                    onMediaSkipPrev = onMediaSkipPrev,
                    onOpenMusicAppOrPicker = onOpenMusicAppOrPicker,
                    onOpenMusicAppPicker = onOpenMusicAppPicker,
                    onOpenWeatherAppOrPicker = onOpenWeatherAppOrPicker,
                    onOpenWeatherAppPicker = onOpenWeatherAppPicker,
                    onCycleCenterHubFace = onCycleCenterHubFace,
                    onOpenNotificationAccess = onOpenNotificationAccess,
                    onExecuteQuickAction = onExecuteQuickAction,
                    onExecuteDockSlot = onExecuteDockSlot,
                    onCustomizeDockSlot = onCustomizeDockSlot,
                    onResetTimer = onResetTimer,
                    onCycleDeck = onCycleDeck,
                    onOpenDrawer = onOpenDrawer,
                    onRequestEcosystemPermissions = onRequestEcosystemPermissions,
                    onMediaSeekTo = onMediaSeekTo,
                    onSetTimerDurationMinutes = onSetTimerDurationMinutes
                )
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
                            .background(Color.Black.copy(alpha = if (state.isLightMode) 0.42f else 0.62f))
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
                                onRenameApp = {
                                    onCloseSubTray()
                                    onRenameApp(focusedApp.id)
                                },
                                onToggleHideApp = {
                                    onCloseSubTray()
                                    onToggleHideApp(focusedApp.id)
                                },
                                onReplyNotification = onReplyNotification,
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
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ThumbArcHeroHeader(
    state: LauncherUiState,
    timeFmt: SimpleDateFormat,
    headerTextShadow: androidx.compose.ui.graphics.Shadow,
    clockTextShadow: androidx.compose.ui.graphics.Shadow,
    onOpenCalendarEvent: (Long?) -> Unit,
    onRefreshWeatherOrSettings: () -> Unit,
    onOpenQuickNoteEditor: () -> Unit,
    onOpenMusicAppOrPicker: () -> Unit,
    onSelectCenterHubFace: (com.spinelauncher.data.CenterHubFace) -> Unit,
    onExecuteQuickAction: (QuickActionType) -> Unit,
    onSelectDeck: (Int) -> Unit,
    onEditDeckDirect: (Int) -> Unit
) {
    val palette = LocalSpinePalette.current
    val haptic = LocalHapticFeedback.current
    val prefs = state.prefs
    // 1. Centered Editorial Hero Clock + Optional 3D Depth Peak Overlap + Single-Line Date & Weather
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
                    onExecuteQuickAction(QuickActionType.ALARMS)
                }
            )
            Spacer(modifier = Modifier.height(6.dp))
        } else {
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
        }

        LivingAmbientPill(
            state = state,
            onJumpToDomeFace = onSelectCenterHubFace,
            onOpenMusicAppOrPicker = onOpenMusicAppOrPicker,
            onOpenCalendarEvent = onOpenCalendarEvent,
            modifier = Modifier.padding(top = 10.dp)
        )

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

}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ThumbArcBottomDockStage(
    state: LauncherUiState,
    iconCache: MonochromeIconCache,
    glassPillBrush: Brush,
    accentBg: Color,
    accentFg: Color,
    navBottomDp: Dp,
    onLaunchApp: (AppEntry) -> Unit,
    onToggleSubTray: (AppEntry) -> Unit,
    onRefreshWeatherOrSettings: () -> Unit,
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
    onCycleDeck: (Int) -> Unit,
    onOpenDrawer: () -> Unit,
    onRequestEcosystemPermissions: () -> Unit,
    onMediaSeekTo: (Long) -> Unit = {},
    onSetTimerDurationMinutes: (Int) -> Unit = {}
) {
    val palette = LocalSpinePalette.current
    val haptic = LocalHapticFeedback.current
    val prefs = state.prefs
    val devicesPager = remember(prefs.centerHubFace) { DevicesPager() }
    val domeFace = when (prefs.centerHubFace) {
        com.spinelauncher.data.CenterHubFace.PRIMARY -> ThumbDomeFace.T9_DIAL
        com.spinelauncher.data.CenterHubFace.MEDIA -> ThumbDomeFace.MEDIA
        com.spinelauncher.data.CenterHubFace.TIMER -> ThumbDomeFace.TIMER
        com.spinelauncher.data.CenterHubFace.WEATHER -> ThumbDomeFace.WEATHER
        com.spinelauncher.data.CenterHubFace.DEVICES -> ThumbDomeFace.DEVICES
    }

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

    // Living Halo Progress & Accent Color (all 5 faces live: Timer, Music timeline, Weather temp/sky, Devices Dual-Arc, Battery)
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
        domeFace == ThumbDomeFace.DEVICES -> DUAL_HALO_PHONE_CYAN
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


    // 3. Bottom Thumb Arc Zone: Ambient Glow + Half-Arc App Orbs + Glass T9 Dome + Flanking Quick Tools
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
            // Layer A: Floating Futuristic Crescent Island (Option 3) + Ambient Aura + Living Halo Ring
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                if (w <= 0f || h <= 0f) return@Canvas

                val cxPx = cxDp.toPx()
                val cyPx = cyDp.toPx()
                val domeR = domeDiameter.toPx() / 2f
                val cradleR = domeR + 10.dp.toPx()
                val domeTopY = (cyPx - cradleR).coerceAtLeast(4.dp.toPx())
                val domeBotY = (cyPx + cradleR).coerceAtMost(h - 4.dp.toPx())

                val haloAccent = animatedHaloColor
                val glowColor = if (prefs.haloRingEnabled) haloAccent else palette.ink
                val auraRadius = cradleR * 1.90f
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            glowColor.copy(alpha = haloAlpha * if (prefs.haloRingEnabled) 0.30f else 0.14f),
                            glowColor.copy(alpha = haloAlpha * if (prefs.haloRingEnabled) 0.10f else 0.04f),
                            Color.Transparent
                        ),
                        center = Offset(cxPx, cyPx),
                        radius = auraRadius
                    ),
                    radius = auraRadius,
                    center = Offset(cxPx, cyPx)
                )

                // Floating sweeping Crescent Island silhouette (C1-continuous curves, zero sharp corners)
                val wingMarginX = (metrics.toolSidePaddingDp - 10f).coerceAtLeast(6f).dp.toPx()
                val outerBottomPadPx = (metrics.domeBottomPadDp - 4f).coerceAtLeast(12f).dp.toPx()
                val toolColHPx = (metrics.toolButtonSizeDp + 16f).dp.toPx()
                val outerCenterY = h - outerBottomPadPx - toolColHPx * 0.50f
                val wingCapR = (toolColHPx * 0.56f + 8.dp.toPx()).coerceIn(33.dp.toPx(), 42.dp.toPx())
                val leftCapCx = (wingMarginX + wingCapR).coerceAtMost(cxPx - cradleR - 8.dp.toPx())
                val rightCapCx = (w - wingMarginX - wingCapR).coerceAtLeast(cxPx + cradleR + 8.dp.toPx())
                val wingTopY = outerCenterY - wingCapR
                val wingBotY = (outerCenterY + wingCapR).coerceAtMost(h - 4.dp.toPx())
                val archPeakOffsetX = (cradleR * 1.14f).coerceAtMost((cxPx - leftCapCx) * 0.72f)
                val leftArchX = cxPx - archPeakOffsetX
                val rightArchX = cxPx + archPeakOffsetX
                val underArchY = (minOf(wingBotY, domeBotY) - 11.dp.toPx()).coerceAtLeast(outerCenterY + toolColHPx * 0.34f)
                val leftSpan = (cxPx - leftCapCx).coerceAtLeast(1f)

                val crescentPath = Path().apply {
                    // Start at top of left rounded wing endcap
                    moveTo(leftCapCx, wingTopY)
                    // Sweep smoothly up over left shortcuts into the circular dome crown
                    cubicTo(
                        leftCapCx + leftSpan * 0.45f, wingTopY - 6.dp.toPx(),
                        cxPx - cradleR * 0.80f, domeTopY,
                        cxPx, domeTopY
                    )
                    // Mirror symmetrically down over right shortcuts to top of right wing endcap
                    cubicTo(
                        cxPx + cradleR * 0.80f, domeTopY,
                        rightCapCx - leftSpan * 0.45f, wingTopY - 6.dp.toPx(),
                        rightCapCx, wingTopY
                    )
                    // Full smooth semicircular right wing endcap
                    arcTo(
                        rect = Rect(
                            left = rightCapCx - wingCapR,
                            top = wingTopY,
                            right = rightCapCx + wingCapR,
                            bottom = wingBotY
                        ),
                        startAngleDegrees = -90f,
                        sweepAngleDegrees = 180f,
                        forceMoveTo = false
                    )
                    // Sweep gracefully up into right crescent under-arch
                    val rWingToArch = (rightCapCx - rightArchX).coerceAtLeast(1f)
                    cubicTo(
                        rightCapCx - rWingToArch * 0.42f, wingBotY,
                        rightArchX + rWingToArch * 0.42f, underArchY,
                        rightArchX, underArchY
                    )
                    // Dip smoothly around bottom of the center dome cradle
                    val rArchToCenter = (rightArchX - cxPx).coerceAtLeast(1f)
                    cubicTo(
                        rightArchX - rArchToCenter * 0.38f, underArchY,
                        cxPx + rArchToCenter * 0.44f, domeBotY,
                        cxPx, domeBotY
                    )
                    // Mirror: rise smoothly into left crescent under-arch
                    val lArchToCenter = (cxPx - leftArchX).coerceAtLeast(1f)
                    cubicTo(
                        cxPx - lArchToCenter * 0.44f, domeBotY,
                        leftArchX + lArchToCenter * 0.38f, underArchY,
                        leftArchX, underArchY
                    )
                    // Mirror: sweep smoothly down to bottom of left rounded wing endcap
                    val lWingToArch = (leftArchX - leftCapCx).coerceAtLeast(1f)
                    cubicTo(
                        leftArchX - lWingToArch * 0.42f, underArchY,
                        leftCapCx + lWingToArch * 0.42f, wingBotY,
                        leftCapCx, wingBotY
                    )
                    // Full smooth semicircular left wing endcap back to start
                    arcTo(
                        rect = Rect(
                            left = leftCapCx - wingCapR,
                            top = wingTopY,
                            right = leftCapCx + wingCapR,
                            bottom = wingBotY
                        ),
                        startAngleDegrees = 90f,
                        sweepAngleDegrees = 180f,
                        forceMoveTo = false
                    )
                    close()
                }

                // 1. Layered floating drop shadow so the Crescent Island hovers cleanly off the wallpaper
                translate(top = 5.dp.toPx()) {
                    drawPath(
                        path = crescentPath,
                        color = palette.glassDropHalo.copy(alpha = if (state.isLightMode) 0.12f else 0.34f)
                    )
                }
                translate(top = 2.dp.toPx()) {
                    drawPath(
                        path = crescentPath,
                        color = palette.glassDropHalo.copy(alpha = if (state.isLightMode) 0.08f else 0.24f),
                        style = Stroke(width = 5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                    )
                }

                // 2. Ceramic frosted translucent glass fill
                drawPath(
                    path = crescentPath,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            palette.glassCard.copy(alpha = if (state.isLightMode) 0.86f else 0.74f),
                            palette.glassCard.copy(alpha = if (state.isLightMode) 0.92f else 0.84f),
                            palette.glassCard.copy(alpha = if (state.isLightMode) 0.96f else 0.90f)
                        ),
                        startY = domeTopY,
                        endY = maxOf(wingBotY, domeBotY)
                    )
                )

                // 3. Clipped upper specular glass sheen + optional Bundle centerpiece artistry + recessed cradle bay
                clipPath(crescentPath) {
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color.White.copy(alpha = if (state.isLightMode) 0.42f else 0.11f),
                                Color.Transparent
                            ),
                            startY = domeTopY,
                            endY = wingTopY + 34.dp.toPx()
                        )
                    )

                    if (prefs.matchBundleCenterpiece && !prefs.useSystemWallpaper) {
                        val wingLeftX = leftCapCx - wingCapR
                        val wingRightX = rightCapCx + wingCapR
                        when (state.activeStudioWallpaper) {
                            com.spinelauncher.data.StudioWallpaper.KINTSUGI_PORCELAIN -> {
                                // Delicate hand-inlaid brushed-gold kintsugi veins across left & right crescent wings
                                val goldVein = Color(if (state.isLightMode) 0xFFC29638 else 0xFFE6C17A)
                                val leftVein = Path().apply {
                                    moveTo(wingLeftX + 6.dp.toPx(), wingTopY + 14.dp.toPx())
                                    lineTo(wingLeftX + 34.dp.toPx(), wingTopY + 32.dp.toPx())
                                    lineTo(wingLeftX + 54.dp.toPx(), wingBotY - 26.dp.toPx())
                                    lineTo(wingLeftX + 26.dp.toPx(), wingBotY - 4.dp.toPx())
                                }
                                val rightVein = Path().apply {
                                    moveTo(wingRightX - 8.dp.toPx(), wingTopY + 22.dp.toPx())
                                    lineTo(wingRightX - 38.dp.toPx(), wingTopY + 46.dp.toPx())
                                    lineTo(wingRightX - 24.dp.toPx(), wingBotY - 18.dp.toPx())
                                    lineTo(wingRightX - 52.dp.toPx(), wingBotY - 2.dp.toPx())
                                }
                                drawPath(
                                    path = leftVein,
                                    color = goldVein.copy(alpha = if (state.isLightMode) 0.52f else 0.48f),
                                    style = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                                )
                                drawPath(
                                    path = rightVein,
                                    color = goldVein.copy(alpha = if (state.isLightMode) 0.52f else 0.48f),
                                    style = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                                )
                            }
                            com.spinelauncher.data.StudioWallpaper.GLASS_AURA -> {
                                // Subtle iridescent cyan-violet prismatic glass sheen across the crescent island
                                drawRect(
                                    brush = Brush.linearGradient(
                                        colors = listOf(
                                            Color(0xFF38BDF8).copy(alpha = if (state.isLightMode) 0.14f else 0.16f),
                                            Color(0xFF5EEAD4).copy(alpha = if (state.isLightMode) 0.08f else 0.10f),
                                            Color(0xFFA855F7).copy(alpha = if (state.isLightMode) 0.10f else 0.14f)
                                        ),
                                        start = Offset(wingLeftX, wingTopY),
                                        end = Offset(wingRightX, wingBotY)
                                    )
                                )
                            }
                            com.spinelauncher.data.StudioWallpaper.BRICKCRAFT_CITY -> {
                                // Playful 3D toy-brick stud texture & sunny-amber / neon-cyan sheen on the crescent wings
                                drawRect(
                                    brush = Brush.linearGradient(
                                        colors = listOf(
                                            Color(0xFF38BDF8).copy(alpha = if (state.isLightMode) 0.12f else 0.16f),
                                            Color(0xFFFBBF24).copy(alpha = if (state.isLightMode) 0.10f else 0.14f),
                                            Color(0xFFFB7185).copy(alpha = if (state.isLightMode) 0.08f else 0.12f)
                                        ),
                                        start = Offset(wingLeftX, wingTopY),
                                        end = Offset(wingRightX, wingBotY)
                                    )
                                )
                                val studR = 3.2.dp.toPx()
                                val studStep = 14.dp.toPx()
                                val studHighlight = (if (state.isLightMode) Color(0xFF0284C7) else Color(0xFFFBBF24))
                                    .copy(alpha = if (state.isLightMode) 0.18f else 0.22f)
                                for (row in 0..2) {
                                    val sy = wingTopY + 14.dp.toPx() + row * studStep
                                    if (sy < wingBotY - 6.dp.toPx()) {
                                        for (col in 0..2) {
                                            drawCircle(
                                                color = studHighlight,
                                                radius = studR,
                                                center = Offset(wingLeftX + 18.dp.toPx() + col * studStep, sy)
                                            )
                                            drawCircle(
                                                color = studHighlight,
                                                radius = studR,
                                                center = Offset(wingRightX - 18.dp.toPx() - col * studStep, sy)
                                            )
                                        }
                                    }
                                }
                            }
                            else -> Unit
                        }
                    }

                    val wellRadius = cradleR + 4.dp.toPx()
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = if (state.isLightMode) {
                                listOf(
                                    glowColor.copy(alpha = if (prefs.haloRingEnabled) 0.14f else 0.06f),
                                    Color(0xFF0F1D16).copy(alpha = 0.05f),
                                    Color.Transparent
                                )
                            } else {
                                listOf(
                                    Color.Black.copy(alpha = 0.42f),
                                    Color.Black.copy(alpha = 0.16f),
                                    Color.Transparent
                                )
                            },
                            center = Offset(cxPx, cyPx + 1.dp.toPx()),
                            radius = wellRadius
                        ),
                        radius = wellRadius,
                        center = Offset(cxPx, cyPx + 1.dp.toPx())
                    )
                }

                // 4. Full-perimeter futuristic luminous rim highlight (brightest over the dome crown)
                val rimHighlight = Brush.horizontalGradient(
                    colorStops = arrayOf(
                        0.0f to palette.glassBorder.copy(alpha = if (state.isLightMode) 0.62f else 0.28f),
                        0.28f to palette.glassBorder.copy(alpha = if (state.isLightMode) 0.88f else 0.48f),
                        0.50f to Color.White.copy(alpha = if (state.isLightMode) 0.98f else 0.62f),
                        0.72f to palette.glassBorder.copy(alpha = if (state.isLightMode) 0.88f else 0.48f),
                        1.0f to palette.glassBorder.copy(alpha = if (state.isLightMode) 0.62f else 0.28f)
                    ),
                    startX = wingMarginX,
                    endX = w - wingMarginX
                )
                drawPath(
                    path = crescentPath,
                    brush = rimHighlight,
                    style = Stroke(width = 1.35.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                )

                // 5. Soft concentric outer bezel ring framing the dome bay
                drawCircle(
                    color = Color.White.copy(alpha = if (state.isLightMode) 0.65f else 0.16f),
                    radius = cradleR - 1.5.dp.toPx(),
                    center = Offset(cxPx, cyPx),
                    style = Stroke(width = 1.dp.toPx())
                )

                if (prefs.haloRingEnabled) {
                    val haloDiameterPx = domeDiameter.toPx() + 8.dp.toPx()
                    if (domeFace == ThumbDomeFace.DEVICES) {
                        val eco = state.deviceEcosystem
                        val phoneProg = (state.clockBattery.batteryPercent / 100f).coerceIn(0.05f, 1f)
                        val reading = eco.deviceReading(devicesPager.stepsSelected)
                        drawDualArcLivingHaloRing(
                            center = Offset(cxPx, cyPx),
                            haloDiameterPx = haloDiameterPx,
                            leftProgress = phoneProg,
                            rightProgress = reading.fraction,
                            stepsOnly = devicesPager.stepsSelected,
                            leftColor = DUAL_HALO_PHONE_CYAN,
                            rightColor = DUAL_HALO_ACCESSORY_VIOLET,
                            trackColor = palette.glassBorder.copy(alpha = 0.40f),
                            bloomAlpha = (haloAlpha + 0.16f).coerceIn(0.20f, 0.44f),
                            trackStrokePx = 2.2.dp.toPx(),
                            bloomStrokePx = 7.5.dp.toPx(),
                            coreStrokePx = 3.2.dp.toPx(),
                            leftRimLabel = "PHONE ${state.clockBattery.batteryPercent}%",
                            rightRimLabel = reading.label,
                            labelColorArgb = if (state.isLightMode) 0xCC1E293B.toInt() else 0xCCE2E8F0.toInt()
                        )
                    } else {
                        drawLivingHaloRing(
                            center = Offset(cxPx, cyPx),
                            haloDiameterPx = haloDiameterPx,
                            progress = animatedHaloProgress,
                            accentColor = haloAccent,
                            trackColor = palette.glassBorder.copy(alpha = 0.42f),
                            bloomAlpha = (haloAlpha + 0.16f).coerceIn(0.20f, 0.44f),
                            trackStrokePx = 2.2.dp.toPx(),
                            bloomStrokePx = 7.5.dp.toPx(),
                            coreStrokePx = 3.2.dp.toPx(),
                            waveAmplitudePx = animatedWaveAmpDp.dp.toPx(),
                            wavePhaseRad = haloWavePhaseRad,
                            wavesPerFullCircle = 16f,
                            showPlayheadDot = domeFace == ThumbDomeFace.MEDIA && state.nowPlaying != null
                        )
                    }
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
                val visibleCount = minOf(rotaryPool.size, RotaryArchMath.VISIBLE_SLOTS).coerceAtLeast(1)
                val slotOffsets = remember(containerW, prefs.iconSizeDp, visibleCount, prefs.showAppLabels, navBottomDp) {
                    ThumbArcGeometry.computeMetrics(
                        screenWidthDp = containerW.value,
                        requestedIconSizeDp = prefs.iconSizeDp,
                        itemCount = visibleCount,
                        showLabels = prefs.showAppLabels,
                        navBottomPadDp = navBottomDp.value
                    ).slotOffsets
                }
                val slotPoints = remember(slotOffsets) { slotOffsets.map { it.xDp to it.yDp } }
                val placements = RotaryArchMath.computePlacements(
                    poolSize = rotaryPool.size,
                    offset = if (prefs.rotaryAppArchEnabled) rotaryState.offset else 0f
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .rotaryArchDrag(
                            rotaryState = rotaryState,
                            enabled = prefs.rotaryAppArchEnabled,
                            poolSize = rotaryPool.size
                        )
                ) {
                    placements.forEach { placement ->
                        val app = rotaryPool[placement.poolIndex]
                        val (slotXDp, slotYDp) = RotaryArchMath.interpolateSlotPoint(slotPoints, placement.slotPos)
                        val unreadCount = maxOf(
                            state.unreadCountsByPackage[app.packageName] ?: 0,
                            if (state.notificationsByPackage.containsKey(app.packageName)) 1 else 0
                        )
                        val isFocused = state.expandedSubTrayAppId == app.id
                        val isDimmed = state.expandedSubTrayAppId != null && !isFocused

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .offset {
                                    val centerX = cxDp.toPx() + slotXDp.dp.toPx()
                                    val centerY = cyDp.toPx() + slotYDp.dp.toPx()
                                    IntOffset(
                                        x = (centerX - colWidth.toPx() / 2f).roundToInt(),
                                        y = (centerY - iconSize.toPx() / 2f).roundToInt()
                                    )
                                }
                                .graphicsLayer {
                                    alpha = placement.alpha
                                    scaleX = placement.scale
                                    scaleY = placement.scale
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

            ThumbArcCenterDome(
                devicesPager = devicesPager,
                state = state,
                domeFace = domeFace,
                domeDiameter = domeDiameter,
                cxDp = cxDp,
                cyDp = cyDp,
                animatedHaloColor = animatedHaloColor,
                onOpenDrawer = onOpenDrawer,
                onOpenMusicAppOrPicker = onOpenMusicAppOrPicker,
                onOpenMusicAppPicker = onOpenMusicAppPicker,
                onOpenWeatherAppOrPicker = onOpenWeatherAppOrPicker,
                onOpenWeatherAppPicker = onOpenWeatherAppPicker,
                onRefreshWeatherOrSettings = onRefreshWeatherOrSettings,
                onMediaPlayPause = onMediaPlayPause,
                onMediaSkipNext = onMediaSkipNext,
                onMediaSkipPrev = onMediaSkipPrev,
                onOpenNotificationAccess = onOpenNotificationAccess,
                onExecuteQuickAction = onExecuteQuickAction,
                onResetTimer = onResetTimer,
                onCycleCenterHubFace = onCycleCenterHubFace,
                onRequestEcosystemPermissions = onRequestEcosystemPermissions,
                onMediaSeekTo = onMediaSeekTo,
                onSetTimerDurationMinutes = onSetTimerDurationMinutes
            )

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
                val outerBottomPad = (metrics.domeBottomPadDp - 4f).coerceAtLeast(12f).dp
                val innerWingLift = 10.dp

                if (leftSlots.isNotEmpty()) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(metrics.toolGapDp.dp),
                        verticalAlignment = Alignment.Bottom,
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(start = metrics.toolSidePaddingDp.dp, bottom = outerBottomPad)
                    ) {
                        leftSlots.forEachIndexed { idx, (slotKey, target) ->
                            val isInner = leftSlots.size >= 2 && idx == leftSlots.lastIndex
                            Box(modifier = Modifier.padding(bottom = if (isInner) innerWingLift else 0.dp)) {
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

                if (rightSlots.isNotEmpty()) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(metrics.toolGapDp.dp),
                        verticalAlignment = Alignment.Bottom,
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(end = metrics.toolSidePaddingDp.dp, bottom = outerBottomPad)
                    ) {
                        rightSlots.forEachIndexed { idx, (slotKey, target) ->
                            val isInner = rightSlots.size >= 2 && idx == 0
                            Box(modifier = Modifier.padding(bottom = if (isInner) innerWingLift else 0.dp)) {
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
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ThumbArcCenterDome(
    devicesPager: DevicesPager,
    state: LauncherUiState,
    domeFace: ThumbDomeFace,
    domeDiameter: Dp,
    cxDp: Dp,
    cyDp: Dp,
    animatedHaloColor: Color,
    onOpenDrawer: () -> Unit,
    onOpenMusicAppOrPicker: () -> Unit,
    onOpenMusicAppPicker: () -> Unit,
    onOpenWeatherAppOrPicker: () -> Unit,
    onOpenWeatherAppPicker: () -> Unit,
    onRefreshWeatherOrSettings: () -> Unit,
    onMediaPlayPause: () -> Unit,
    onMediaSkipNext: () -> Unit,
    onMediaSkipPrev: () -> Unit,
    onOpenNotificationAccess: () -> Unit,
    onExecuteQuickAction: (QuickActionType) -> Unit,
    onResetTimer: () -> Unit,
    onCycleCenterHubFace: (Int) -> Unit,
    onRequestEcosystemPermissions: () -> Unit,
    onMediaSeekTo: (Long) -> Unit = {},
    onSetTimerDurationMinutes: (Int) -> Unit = {}
) {
    val palette = LocalSpinePalette.current
    val haptic = LocalHapticFeedback.current
    val domeView = androidx.compose.ui.platform.LocalView.current
    val prefs = state.prefs
    // Interactive rim scrub state for Music (seek) and Focus Timer (5–60 min)
    var mediaScrubMs by remember(state.nowPlaying?.title) { mutableStateOf<Long?>(null) }
    var lastScrubBucket by remember { mutableIntStateOf(-1) }
    var timerScrubMins by remember { mutableStateOf<Int?>(null) }
    // Layer C: Center Frosted Glass T9 Dial Dome (Tap -> T9 / Action, Swipe ↕ -> Flip Faces)
    val domePressSource = remember { MutableInteractionSource() }
    val domePressScale = rememberPressScaleState(domePressSource, 0.96f)
    var domeSwipeAccumY by remember { mutableFloatStateOf(0f) }
    var domeSwipedY by remember { mutableStateOf(false) }
    var domeDragVisualY by remember { mutableFloatStateOf(0f) }
    var lastFaceStepDir by remember { mutableIntStateOf(1) }
    val animatedDomeDragY by animateFloatAsState(
        targetValue = domeDragVisualY,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "domeDragFollow"
    )

    fun cycleDomeFace(delta: Int) {
        lastFaceStepDir = if (delta >= 0) 1 else -1
        onCycleCenterHubFace(delta)
    }

    val domeBrush = remember(state.isLightMode, prefs.glassStrength) {
        if (state.isLightMode) {
            Brush.verticalGradient(
                colors = listOf(
                    Color.White.copy(alpha = 0.92f),
                    Color(0xFFF1F6F2).copy(alpha = 0.84f),
                    Color(0xFFE3ECE6).copy(alpha = 0.78f)
                )
            )
        } else {
            Brush.verticalGradient(
                colors = listOf(
                    Color(0xFF26332D).copy(alpha = 0.88f),
                    Color(0xFF151E1A).copy(alpha = 0.90f),
                    Color(0xFF0B110E).copy(alpha = 0.94f)
                )
            )
        }
    }

    val domeHaloTintAlpha = if (prefs.haloRingEnabled) {
        if (state.isLightMode) 0.10f else 0.14f
    } else 0f

    val domeBorderBrush = remember(state.isLightMode, prefs.haloRingEnabled, palette.glassBorder) {
        if (!prefs.haloRingEnabled) {
            Brush.verticalGradient(
                listOf(
                    Color.White.copy(alpha = if (state.isLightMode) 0.92f else 0.34f),
                    palette.glassBorder.copy(alpha = if (state.isLightMode) 0.72f else 0.18f)
                )
            )
        } else {
            Brush.verticalGradient(
                listOf(
                    Color.White.copy(alpha = if (state.isLightMode) 0.78f else 0.28f),
                    Color.White.copy(alpha = if (state.isLightMode) 0.24f else 0.06f)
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
            .graphicsLayer {
                val s = domePressScale.value
                scaleX = s
                scaleY = s
                translationY = animatedDomeDragY
            }
            .shadow(
                elevation = 11.dp,
                shape = CircleShape,
                ambientColor = palette.glassDropHalo,
                spotColor = palette.glassDropHalo
            )
            .clip(CircleShape)
            .background(domeBrush)
            .drawBehind {
                if (domeHaloTintAlpha > 0f && size.minDimension > 1f) {
                    val r = size.minDimension / 2f
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                animatedHaloColor.copy(alpha = domeHaloTintAlpha),
                                Color.Transparent
                            ),
                            center = center,
                            radius = r
                        ),
                        radius = r,
                        center = center
                    )
                }
            }
            .border(
                width = if (!prefs.haloRingEnabled) 1.25.dp else 1.dp,
                brush = domeBorderBrush,
                shape = CircleShape
            )
            .pointerInput(Unit) {
                detectVerticalDragGestures(
                    onDragStart = {
                        domeSwipeAccumY = 0f
                        domeSwipedY = false
                        domeDragVisualY = 0f
                    },
                    onDragEnd = {
                        domeSwipeAccumY = 0f
                        domeSwipedY = false
                        domeDragVisualY = 0f
                    },
                    onDragCancel = {
                        domeSwipeAccumY = 0f
                        domeSwipedY = false
                        domeDragVisualY = 0f
                    },
                    onVerticalDrag = { change, amount ->
                        domeSwipeAccumY += amount
                        domeDragVisualY = (domeSwipeAccumY * 0.22f).coerceIn(-12f, 12f)
                        if (!domeSwipedY) {
                            if (domeSwipeAccumY < -26f) {
                                change.consume()
                                domeSwipedY = true
                                domeDragVisualY = 0f
                                SpineHaptics.tick(domeView)
                                cycleDomeFace(1)
                            } else if (domeSwipeAccumY > 26f) {
                                change.consume()
                                domeSwipedY = true
                                domeDragVisualY = 0f
                                SpineHaptics.tick(domeView)
                                cycleDomeFace(-1)
                            }
                        }
                    }
                )
            }
            .pointerInput(domeFace, state.nowPlaying?.durationMs, state.isTimerRunning, state.timerSecondsRemaining) {
                val np = state.nowPlaying
                val canScrubMedia = domeFace == ThumbDomeFace.MEDIA && np != null && np.durationMs > 5_000L
                val canScrubTimer = domeFace == ThumbDomeFace.TIMER && !state.isTimerRunning
                if (canScrubMedia || canScrubTimer) {
                    var dragAccumX = 0f
                    var startMs = np?.positionMs ?: 0L
                    var startMins = (state.timerSecondsRemaining / 60).coerceIn(5, 60)
                    detectHorizontalDragGestures(
                        onDragStart = {
                            dragAccumX = 0f
                            lastScrubBucket = -1
                            startMs = state.nowPlaying?.positionMs ?: 0L
                            startMins = (state.timerSecondsRemaining / 60).coerceIn(5, 60)
                        },
                        onDragCancel = {
                            mediaScrubMs = null
                            timerScrubMins = null
                        },
                        onDragEnd = {
                            mediaScrubMs?.let { target ->
                                SpineHaptics.confirm(domeView)
                                onMediaSeekTo(target)
                            }
                            timerScrubMins?.let { targetMins ->
                                SpineHaptics.confirm(domeView)
                                onSetTimerDurationMinutes(targetMins)
                            }
                            mediaScrubMs = null
                            timerScrubMins = null
                        },
                        onHorizontalDrag = { change, amount ->
                            change.consume()
                            dragAccumX += amount
                            val spanPx = size.width.toFloat().coerceAtLeast(120f)
                            if (canScrubMedia && np != null) {
                                val deltaFrac = dragAccumX / (spanPx * 1.15f)
                                val target = (startMs + (deltaFrac * np.durationMs).toLong())
                                    .coerceIn(0L, np.durationMs)
                                mediaScrubMs = target
                                val bucket = ((target * 50L) / np.durationMs.coerceAtLeast(1L)).toInt()
                                if (bucket != lastScrubBucket) {
                                    lastScrubBucket = bucket
                                    SpineHaptics.tick(domeView)
                                }
                            } else if (canScrubTimer) {
                                val steps = (dragAccumX / 26f).toInt()
                                val target = (((startMins + steps * 5) / 5) * 5).coerceIn(5, 60)
                                timerScrubMins = target
                                if (target != lastScrubBucket) {
                                    lastScrubBucket = target
                                    SpineHaptics.tick(domeView)
                                }
                            }
                        }
                    )
                }
            }
            .combinedClickable(
                interactionSource = domePressSource,
                indication = LocalIndication.current,
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    when (domeFace) {
                        ThumbDomeFace.T9_DIAL -> onOpenDrawer()
                        ThumbDomeFace.MEDIA -> if (needsMediaAccess(state.notificationServiceConnected, state.nowPlaying != null)) {
                            onOpenNotificationAccess()
                        } else onOpenMusicAppOrPicker()
                        ThumbDomeFace.TIMER -> onExecuteQuickAction(QuickActionType.TIMER)
                        ThumbDomeFace.WEATHER -> onOpenWeatherAppOrPicker()
                        ThumbDomeFace.DEVICES -> onRequestEcosystemPermissions()
                    }
                },
                onLongClick = {
                    when (domeFace) {
                        ThumbDomeFace.MEDIA -> {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onOpenMusicAppPicker()
                        }
                        ThumbDomeFace.TIMER -> {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onResetTimer()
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
        val safeArt = state.nowPlaying?.albumArt?.takeIf { !it.isRecycled }
        val showMusicArt = domeFace == ThumbDomeFace.MEDIA && safeArt != null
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
                                Color.Black.copy(alpha = 0.58f),
                                Color.Black.copy(alpha = 0.42f),
                                Color.Black.copy(alpha = 0.68f)
                            )
                        )
                    )
            )
        }

        // Subtle top specular glass highlight inside the dome
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 5.dp)
                .fillMaxWidth(0.68f)
                .height(domeDiameter * 0.28f)
                .clip(CircleShape)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(
                                alpha = when {
                                    showMusicArt -> 0.22f
                                    state.isLightMode -> 0.68f
                                    else -> 0.16f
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
                val slideDir = lastFaceStepDir
                (fadeIn(tween(210)) +
                    slideInVertically(
                        animationSpec = spring(
                            dampingRatio = 0.84f,
                            stiffness = Spring.StiffnessMediumLow
                        ),
                        initialOffsetY = { (it * 0.28f * slideDir).roundToInt() }
                    ) +
                    scaleIn(initialScale = 0.93f, animationSpec = tween(210))) togetherWith
                    (fadeOut(tween(130)) +
                        slideOutVertically(
                            animationSpec = tween(140),
                            targetOffsetY = { (-it * 0.22f * slideDir).roundToInt() }
                        ) +
                        scaleOut(targetScale = 0.94f, animationSpec = tween(130)))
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

                            if (mediaScrubMs != null && np.durationMs > 0L) {
                                val curS = (mediaScrubMs!! / 1000L).coerceAtLeast(0L)
                                val durS = (np.durationMs / 1000L).coerceAtLeast(1L)
                                Text(
                                    text = String.format(
                                        java.util.Locale.US,
                                        "%d:%02d / %d:%02d",
                                        curS / 60, curS % 60, durS / 60, durS % 60
                                    ),
                                    color = if (hasArt) Color(0xFF7DD3FC) else palette.accent,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1
                                )
                            } else {
                                LiveMiniWaveform(
                                    isPlaying = np.isPlaying,
                                    color = if (hasArt) Color(0xFF7DD3FC) else palette.accent
                                )
                            }
                            Spacer(modifier = Modifier.height(3.dp))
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
                                    text = "Tap for access",
                                    color = palette.accent,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    modifier = Modifier
                                        .padding(horizontal = 6.dp, vertical = 1.dp)
                                )
                            } else {
                                Text(
                                    text = if (state.preferredMusicApp != null) "Tap to open" else "Tap to choose",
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
                        FocusTimerDomeFace(
                            secondsRemaining = timerScrubMins?.let { it * 60 } ?: state.timerSecondsRemaining,
                            isRunning = state.isTimerRunning,
                            accentColor = animatedHaloColor,
                            onResetTimer = onResetTimer,
                            onSetTimerDurationMinutes = onSetTimerDurationMinutes
                        )
                    }

                    ThumbDomeFace.WEATHER -> WeatherDomeFace(state)

                    ThumbDomeFace.DEVICES -> {
                        ModularDevicesDomeFace(
                            state = state,
                            pager = devicesPager,
                            onRequestEcosystemPermissions = onRequestEcosystemPermissions
                        )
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
    val orbShape = com.spinelauncher.ui.theme.SpineIconShapes.shapeFor(
        style = shapeStyle,
        railSide = com.spinelauncher.data.RailSide.RIGHT,
        squircleCorner = size * 0.24f
    )

    val isDarkMode = !palette.isLight
    var asset by remember(app.id, iconPackPackage, isDarkMode) {
        mutableStateOf<IconAsset?>(iconCache.getCached(app.id, iconPackPackage, isDarkMode))
    }
    LaunchedEffect(app.id, iconPackPackage, isDarkMode) {
        if (asset == null) {
            asset = iconCache.loadAsset(app = app, iconPackPackage = iconPackPackage, isDarkMode = isDarkMode)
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

    val orbInteraction = remember { MutableInteractionSource() }
    val orbPressScale = rememberPressScaleState(orbInteraction, 0.93f)
    val brandColor = if (palette.isLight) accents.jewelLight else accents.jewelDark
    val isMono = colorStyle == IconColorStyle.MONOCHROME
    val isOriginal = colorStyle == IconColorStyle.ORIGINAL_COLOR

    // Layered smoked/frosted translucent tinted fill (transparent for full-bleed original/pack icons so no dark rim peeks through)
    val hasFullBleedOriginal = isOriginal && asset != null
    val baseFill = when {
        hasFullBleedOriginal -> Color.Transparent
        palette.isLight -> Color.White.copy(alpha = 0.72f)
        else -> Color(0xFF0C1310).copy(alpha = 0.46f)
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
        hasFullBleedOriginal -> Brush.linearGradient(
            listOf(Color.White.copy(alpha = 0.28f), Color.White.copy(alpha = 0.08f))
        )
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

    // Outer unclipped wrapper so the notification count/dot badge sits cleanly on the rim!
    Box(
        modifier = Modifier
            .size(size)
            .graphicsLayer {
                val s = scale * orbPressScale.value
                scaleX = s
                scaleY = s
            }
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
                .border(width = if (isFocused) 1.6.dp else if (hasFullBleedOriginal) 0.85.dp else 1.15.dp, brush = borderBrush, shape = orbShape)
                .combinedClickable(
                    interactionSource = orbInteraction,
                    indication = LocalIndication.current,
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
                    val bleedScale = com.spinelauncher.ui.theme.SpineIconShapes.fullBleedScaleFor(shapeStyle)
                    Image(
                        bitmap = loaded.originalColor,
                        contentDescription = app.label,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                scaleX = bleedScale
                                scaleY = bleedScale
                            }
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

        // Unclipped coral-red notification badge floating cleanly outside the top-right rim
        if (unreadCount > 0 && badgeStyle != NotificationBadgeStyle.OFF) {
            val cutoutColor = if (palette.isLight) Color(0xFFF4F8F6) else Color(0xFF0E1418)
            val badgeRed = Color(0xFFFF4D4F)
            if (badgeStyle == NotificationBadgeStyle.COUNT) {
                val badgeText = if (unreadCount > 9) "9+" else unreadCount.toString()
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = 5.dp, y = (-5).dp)
                        .shadow(4.dp, RoundedCornerShape(999.dp), ambientColor = Color.Black.copy(alpha = 0.45f))
                        .defaultMinSize(minWidth = 20.dp)
                        .height(20.dp)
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
                        .offset(x = 3.dp, y = (-3).dp)
                        .shadow(3.dp, CircleShape, ambientColor = Color.Black.copy(alpha = 0.40f))
                        .size(11.dp)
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
                shapeStyle = prefs.iconShapeStyle,
                colorStyle = prefs.iconColorStyle,
                renderStyle = prefs.iconRenderStyle,
                iconPackPackage = prefs.iconPackPackage,
                useBespokeVectors = prefs.useBespokeVectors,
                unreadCount = maxOf(
                    state.unreadCountsByPackage[resolvedApp.packageName] ?: 0,
                    if (state.notificationsByPackage.containsKey(resolvedApp.packageName)) 1 else 0
                ),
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
        QuickActionType.DND -> Icons.Outlined.Bedtime
        QuickActionType.VOICE_NOTE -> Icons.Outlined.GraphicEq
        QuickActionType.SCREENSHOT -> Icons.Outlined.Crop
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

    val activeOverlay by animateColorAsState(
        targetValue = when {
            action == QuickActionType.TIMER && isTimerRunning -> Color(0xFFFB923C)
            isLiveActive -> accentBg
            else -> Color.Transparent
        },
        animationSpec = tween(220),
        label = "toolOverlayBg"
    )
    val animatedFg by animateColorAsState(
        targetValue = when {
            action == QuickActionType.TIMER && isTimerRunning -> Color(0xFF1A0F05)
            isLiveActive -> accentFg
            else -> palette.ink
        },
        animationSpec = tween(220),
        label = "toolFg"
    )

    val toolInteraction = remember { MutableInteractionSource() }
    val toolPressScale = rememberPressScaleState(toolInteraction, 0.91f)
    val liveScale by animateFloatAsState(
        targetValue = if (isLiveActive) 1.05f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessMediumLow),
        label = "toolLiveScale"
    )
    val bevelBorder = remember(palette.isLight, palette.glassBorder, isLiveActive) {
        Brush.verticalGradient(
            colors = if (isLiveActive) {
                listOf(
                    Color.White.copy(alpha = 0.55f),
                    Color.White.copy(alpha = 0.14f)
                )
            } else {
                listOf(
                    Color.White.copy(alpha = if (palette.isLight) 0.90f else 0.28f),
                    palette.glassBorder.copy(alpha = if (palette.isLight) 0.65f else 0.18f)
                )
            }
        )
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.width(colWidth)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(size)
                .graphicsLayer {
                    val s = liveScale * toolPressScale.value
                    scaleX = s
                    scaleY = s
                }
                .shadow(
                    elevation = if (isLiveActive) 7.dp else 4.dp,
                    shape = CircleShape,
                    ambientColor = if (isLiveActive) activeOverlay.copy(alpha = 0.45f) else palette.glassDropHalo,
                    spotColor = if (isLiveActive) activeOverlay.copy(alpha = 0.45f) else palette.glassDropHalo
                )
                .clip(CircleShape)
                .background(glassBrush)
                .background(activeOverlay)
                .border(1.dp, bevelBorder, CircleShape)
                .combinedClickable(
                    interactionSource = toolInteraction,
                    indication = LocalIndication.current,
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
            // Subtle top glass sheen inside each shortcut circle
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 2.dp)
                    .fillMaxWidth(0.64f)
                    .height(size * 0.30f)
                    .clip(CircleShape)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.White.copy(alpha = if (palette.isLight) 0.52f else 0.14f),
                                Color.Transparent
                            )
                        )
                    )
            )
            Icon(
                imageVector = icon,
                contentDescription = labelText,
                tint = animatedFg,
                modifier = Modifier.size(19.dp)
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
internal fun ThumbSubTrayCard(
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
    onClose: () -> Unit,
    onRenameApp: (() -> Unit)? = null,
    onToggleHideApp: (() -> Unit)? = null,
    onReplyNotification: ((String, String) -> Unit)? = null
) {
    val palette = LocalSpinePalette.current
    val prefs = state.prefs
    val context = androidx.compose.ui.platform.LocalContext.current
    val view = androidx.compose.ui.platform.LocalView.current
    val shape = RoundedCornerShape(26.dp)
    var showReplyBox by remember(notification?.key) { mutableStateOf(false) }
    var replyText by remember(notification?.key) { mutableStateOf("") }

    val cardBrush = if (state.isLightMode) {
        Brush.verticalGradient(
            listOf(
                Color(0xF0FFFFFF),
                Color(0xE8F1F5F9),
                Color(0xE6E8EFF5)
            )
        )
    } else {
        Brush.verticalGradient(
            listOf(
                Color(0xEB18242E),
                Color(0xE6101922),
                Color(0xEA0B1218)
            )
        )
    }
    val pillFill = if (state.isLightMode) Color(0xCCFFFFFF) else Color(0x38FFFFFF)
    val pillBorder = if (state.isLightMode) Color(0x330F172A) else Color(0x3DFFFFFF)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(22.dp, shape, ambientColor = Color.Black.copy(alpha = 0.38f), spotColor = Color.Black.copy(alpha = 0.38f))
            .clip(shape)
            .background(cardBrush)
            .specularGlassRim(isLight = state.isLightMode, cornerRadius = 26.dp, shimmerOffset = 0.26f)
            .border(1.1.dp, if (state.isLightMode) Color.White.copy(alpha = 0.90f) else Color.White.copy(alpha = 0.24f), shape)
            .padding(16.dp)
    ) {
        // 1. Header with crisp app orb + name + close pill
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            ThumbArcOrbIcon(
                app = primaryApp,
                iconCache = iconCache,
                size = 34.dp,
                shapeStyle = prefs.iconShapeStyle,
                colorStyle = prefs.iconColorStyle,
                renderStyle = prefs.iconRenderStyle,
                iconPackPackage = prefs.iconPackPackage,
                useBespokeVectors = prefs.useBespokeVectors,
                unreadCount = 0,
                badgeStyle = prefs.notificationBadgeStyle,
                isFocused = false,
                isDimmed = false,
                onClick = {
                    SpineHaptics.confirm(view)
                    onLaunchApp(primaryApp)
                },
                onLongClick = {}
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = primaryApp.label,
                    color = palette.ink,
                    fontSize = 14.5.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = if (subApps.isNotEmpty()) "${subApps.size} pinned in Sub-Tray" else "Quick Actions",
                    color = palette.inkMuted,
                    fontSize = 10.5.sp,
                    maxLines = 1
                )
            }
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(30.dp)
                    .clip(CircleShape)
                    .background(palette.glassSurface)
                    .border(0.75.dp, palette.glassBorder, CircleShape)
                    .clickable {
                        SpineHaptics.tick(view)
                        onClose()
                    }
            ) {
                Icon(
                    imageVector = Icons.Outlined.Close,
                    contentDescription = "Close",
                    tint = palette.inkMuted,
                    modifier = Modifier.size(16.dp)
                )
            }
        }

        // 2. Live Unread Peek Banner (with 1-tap Open, Quick Reply, and Dismiss)
        if (notification != null) {
            Spacer(modifier = Modifier.height(12.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(palette.accentContainer.copy(alpha = if (state.isLightMode) 0.55f else 0.34f))
                    .border(0.85.dp, palette.accent.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
                    .padding(horizontal = 12.dp, vertical = 10.dp)
            ) {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = notification.title.ifBlank { primaryApp.label },
                            color = palette.ink,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (notification.text.isNotBlank()) {
                            Text(
                                text = notification.text,
                                color = palette.inkMuted,
                                fontSize = 11.5.sp,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    if (notification.canReply && onReplyNotification != null) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .padding(start = 6.dp)
                                .clip(RoundedCornerShape(999.dp))
                                .background(palette.accent)
                                .clickable {
                                    SpineHaptics.tick(view)
                                    showReplyBox = !showReplyBox
                                }
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                        ) {
                            Text(
                                text = "Reply",
                                color = palette.onAccent,
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                    IconButton(
                        onClick = {
                            SpineHaptics.confirm(view)
                            onLaunchApp(primaryApp)
                        },
                        modifier = Modifier.size(30.dp)
                    ) {
                        Icon(Icons.AutoMirrored.Outlined.OpenInNew, "Open", tint = palette.ink, modifier = Modifier.size(15.dp))
                    }
                    if (notification.isClearable) {
                        IconButton(
                            onClick = {
                                SpineHaptics.tick(view)
                                onDismissNotification(notification.key)
                            },
                            modifier = Modifier.size(30.dp)
                        ) {
                            Icon(Icons.Outlined.Check, "Dismiss", tint = palette.ink, modifier = Modifier.size(15.dp))
                        }
                    }
                }
                if (showReplyBox && onReplyNotification != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        androidx.compose.material3.OutlinedTextField(
                            value = replyText,
                            onValueChange = { replyText = it },
                            placeholder = { Text("Quick reply…", fontSize = 12.sp) },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(palette.accent)
                                .clickable(enabled = replyText.isNotBlank()) {
                                    SpineHaptics.confirm(view)
                                    onReplyNotification(notification.key, replyText.trim())
                                    replyText = ""
                                    showReplyBox = false
                                    onClose()
                                }
                                .padding(horizontal = 12.dp, vertical = 10.dp)
                        ) {
                            Text("Send", color = palette.onAccent, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }

        // 3. Pinned Sub-Apps Row (when explicitly configured)
        if (subApps.isNotEmpty()) {
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                subApps.forEach { subApp ->
                    val subUnread = maxOf(
                        state.unreadCountsByPackage[subApp.packageName] ?: 0,
                        if (state.notificationsByPackage.containsKey(subApp.packageName)) 1 else 0
                    )
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.width(68.dp)) {
                        ThumbArcOrbIcon(
                            app = subApp,
                            iconCache = iconCache,
                            size = 46.dp,
                            shapeStyle = prefs.iconShapeStyle,
                            colorStyle = prefs.iconColorStyle,
                            renderStyle = prefs.iconRenderStyle,
                            iconPackPackage = prefs.iconPackPackage,
                            useBespokeVectors = prefs.useBespokeVectors,
                            unreadCount = subUnread,
                            badgeStyle = prefs.notificationBadgeStyle,
                            isFocused = false,
                            isDimmed = false,
                            onClick = {
                                SpineHaptics.confirm(view)
                                onLaunchApp(subApp)
                            },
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

        // 4. Direct Native Android App Shortcuts
        if (shortcuts.isNotEmpty()) {
            Spacer(modifier = Modifier.height(12.dp))
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                shortcuts.take(4).forEach { sc ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(pillFill)
                            .border(0.85.dp, pillBorder, RoundedCornerShape(14.dp))
                            .clickable {
                                SpineHaptics.confirm(view)
                                onLaunchShortcut(sc)
                            }
                            .padding(horizontal = 12.dp, vertical = 10.dp)
                    ) {
                        Icon(Icons.Outlined.Bolt, null, tint = palette.accent, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = sc.label,
                            color = palette.ink,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        // 5. Compact Circular Quick-Action Bar (Sub-Tray · Rename · Hide · App Info)
        Spacer(modifier = Modifier.height(14.dp))
        HorizontalDivider(thickness = 0.85.dp, color = pillBorder)
        Spacer(modifier = Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            PopoverQuickOrb(
                icon = Icons.Outlined.Apps,
                label = "Sub-Tray",
                isLight = state.isLightMode,
                onClick = {
                    SpineHaptics.tick(view)
                    onCustomizeSubTray()
                }
            )
            if (onRenameApp != null) {
                PopoverQuickOrb(
                    icon = Icons.Outlined.Edit,
                    label = "Rename",
                    isLight = state.isLightMode,
                    onClick = {
                        SpineHaptics.tick(view)
                        onRenameApp()
                    }
                )
            }
            if (onToggleHideApp != null) {
                PopoverQuickOrb(
                    icon = Icons.Outlined.VisibilityOff,
                    label = "Hide",
                    isLight = state.isLightMode,
                    onClick = {
                        SpineHaptics.tick(view)
                        onToggleHideApp()
                    }
                )
            }
            PopoverQuickOrb(
                icon = Icons.Outlined.Info,
                label = "App Info",
                isLight = state.isLightMode,
                onClick = {
                    SpineHaptics.tick(view)
                    onClose()
                    runCatching {
                        val intent = android.content.Intent(
                            android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                            android.net.Uri.fromParts("package", primaryApp.packageName, null)
                        ).addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
                        context.startActivity(intent)
                    }
                }
            )
        }
    }
}

@Composable
private fun PopoverQuickOrb(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    isLight: Boolean,
    onClick: () -> Unit
) {
    val palette = LocalSpinePalette.current
    val orbFill = if (isLight) Color(0xE6FFFFFF) else Color(0x36FFFFFF)
    val orbBorder = if (isLight) Color(0x380F172A) else Color(0x45FFFFFF)
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(orbFill)
                .border(0.95.dp, orbBorder, CircleShape)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = palette.ink,
                modifier = Modifier.size(19.dp)
            )
        }
        Spacer(modifier = Modifier.height(5.dp))
        Text(
            text = label,
            color = palette.ink,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1
        )
    }
}
