package com.spinelauncher.ui.components

import android.os.SystemClock
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Event
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.Timer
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.spinelauncher.LauncherUiState
import com.spinelauncher.data.CenterHubFace
import com.spinelauncher.ui.theme.LocalSpinePalette
import kotlinx.coroutines.delay
import kotlin.math.sin

/**
 * Top Living Ambient Pill matching Mockup #3:
 * Morphs softly below the hero clock to show live contextual activity:
 * - Active Now Playing audio (animated 4-bar equalizer + track title + live elapsed time)
 * - Running Focus Timer countdown (pulsing emerald/amber dot + mm:ss)
 * - Upcoming Calendar Event within 90 minutes ("Standup in 12m")
 * Stays cleanly invisible when nothing live is active so your wallpaper breathes.
 */
@Composable
internal fun LivingAmbientPill(
    state: LauncherUiState,
    onJumpToDomeFace: (CenterHubFace) -> Unit,
    onOpenMusicAppOrPicker: () -> Unit,
    onOpenCalendarEvent: (Long?) -> Unit,
    modifier: Modifier = Modifier
) {
    if (!state.prefs.livingAmbientPillEnabled) return

    val palette = LocalSpinePalette.current
    val pillView = androidx.compose.ui.platform.LocalView.current
    val nowPlaying = state.nowPlaying
    val isMusicActive = nowPlaying != null && nowPlaying.isPlaying
    val isTimerActive = state.isTimerRunning

    // Tick smoothly while music is actively playing so elapsed time never drifts or stutters
    var nowElapsedMs by remember { mutableLongStateOf(SystemClock.elapsedRealtime()) }
    LaunchedEffect(isMusicActive) {
        nowElapsedMs = SystemClock.elapsedRealtime()
        while (isMusicActive) {
            delay(500L)
            nowElapsedMs = SystemClock.elapsedRealtime()
        }
    }

    val upcomingEvent = remember(state.nextEvent, state.clockBattery.timeText) {
        val ev = state.nextEvent ?: return@remember null
        val mins = ((ev.startTimeMillis - System.currentTimeMillis()) / 60_000L).toInt()
        if (mins in 0..90) ev to mins else null
    }

    val showPill = isMusicActive || isTimerActive || upcomingEvent != null

    AnimatedVisibility(
        visible = showPill,
        enter = fadeIn(tween(220)) + scaleIn(initialScale = 0.92f, animationSpec = tween(220)),
        exit = fadeOut(tween(160)) + scaleOut(targetScale = 0.94f, animationSpec = tween(160)),
        modifier = modifier
    ) {
        val pillShape = RoundedCornerShape(999.dp)
        val emeraldGlow = Color(0xFF4ADE80)
        val amberGlow = Color(0xFFFB923C)
        val accentEdge = when {
            isMusicActive -> emeraldGlow
            isTimerActive -> amberGlow
            else -> palette.accent
        }

        val pillFill = when (palette.glassMaterial) {
            com.spinelauncher.data.GlassMaterial.LIQUID_CRYSTAL -> if (state.isLightMode) {
                Brush.verticalGradient(listOf(Color(0x54FFFFFF), Color(0x22E4F3EC)))
            } else {
                Brush.verticalGradient(listOf(Color(0x2EFFFFFF), Color(0x120E1B1F), accentEdge.copy(alpha = 0.14f)))
            }
            com.spinelauncher.data.GlassMaterial.GHOST_CLEAR -> if (state.isLightMode) {
                Brush.verticalGradient(listOf(Color(0x26FFFFFF), Color(0x0FFFFFFF)))
            } else {
                Brush.verticalGradient(listOf(Color(0x14FFFFFF), Color(0x06FFFFFF)))
            }
            com.spinelauncher.data.GlassMaterial.FROSTED -> if (state.isLightMode) {
                Brush.verticalGradient(listOf(Color(0x94FFFFFF), Color(0x78E4F3EC)))
            } else {
                Brush.verticalGradient(listOf(Color(0x7A1E3234), Color(0x960E1B1F)))
            }
        }

        val rimTopAlpha = when (palette.glassMaterial) {
            com.spinelauncher.data.GlassMaterial.LIQUID_CRYSTAL -> if (state.isLightMode) 0.96f else 0.78f
            com.spinelauncher.data.GlassMaterial.GHOST_CLEAR -> if (state.isLightMode) 0.68f else 0.42f
            com.spinelauncher.data.GlassMaterial.FROSTED -> if (state.isLightMode) 0.85f else 0.36f
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier
                .widthIn(max = 276.dp)
                .shadow(
                    elevation = 14.dp,
                    shape = pillShape,
                    ambientColor = accentEdge.copy(alpha = 0.55f),
                    spotColor = accentEdge.copy(alpha = 0.55f)
                )
                .clip(pillShape)
                .background(pillFill)
                .specularGlassRim(isLight = state.isLightMode, cornerRadius = 999.dp, shimmerOffset = 0.30f)
                .border(
                    width = if (palette.glassMaterial == com.spinelauncher.data.GlassMaterial.LIQUID_CRYSTAL) 1.35.dp else 1.2.dp,
                    brush = Brush.verticalGradient(
                        listOf(
                            Color.White.copy(alpha = rimTopAlpha),
                            accentEdge.copy(alpha = if (state.isLightMode) 0.65f else 0.82f)
                        )
                    ),
                    shape = pillShape
                )
                .clickable {
                    SpineHaptics.tick(pillView)
                    when {
                        isMusicActive -> {
                            onJumpToDomeFace(CenterHubFace.MEDIA)
                            if (state.prefs.homeLayout == com.spinelauncher.data.HomeLayout.SPINE_RAIL) {
                                onOpenMusicAppOrPicker()
                            }
                        }
                        isTimerActive -> onJumpToDomeFace(CenterHubFace.TIMER)
                        upcomingEvent != null -> onOpenCalendarEvent(upcomingEvent.first.startTimeMillis)
                    }
                }
                .padding(horizontal = 13.dp, vertical = 7.dp)
        ) {
            when {
                isMusicActive -> {
                    val activeTrack = nowPlaying!!
                    AnimatedMiniWaveform(color = emeraldGlow)
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.Outlined.MusicNote,
                        contentDescription = null,
                        tint = palette.inkMuted,
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    val livePosMs = computeLivePositionMs(activeTrack, nowElapsedMs)
                    val timeLabel = formatMmSs(livePosMs)
                    Text(
                        text = activeTrack.title.ifBlank { "Now Playing" },
                        color = palette.ink,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    Text(
                        text = " • $timeLabel",
                        color = palette.inkMuted,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Normal,
                        maxLines = 1
                    )
                }

                isTimerActive -> {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(amberGlow)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.Outlined.Timer,
                        contentDescription = null,
                        tint = amberGlow,
                        modifier = Modifier.size(13.5.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    val mins = state.timerSecondsRemaining / 60
                    val secs = state.timerSecondsRemaining % 60
                    Text(
                        text = "Focus • %d:%02d".format(mins, secs),
                        color = palette.ink,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1
                    )
                }

                upcomingEvent != null -> {
                    val (ev, mins) = upcomingEvent
                    Icon(
                        imageVector = Icons.Outlined.Event,
                        contentDescription = null,
                        tint = palette.accent,
                        modifier = Modifier.size(13.5.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    val soon = if (mins <= 1) "now" else "in ${mins}m"
                    Text(
                        text = "${ev.title} • $soon",
                        color = palette.ink,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun AnimatedMiniWaveform(color: Color) {
    val transition = rememberInfiniteTransition(label = "ambientEq")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * Math.PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "eqPhase"
    )
    val offsets = listOf(0f, 1.3f, 2.5f, 3.8f)
    Row(
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.height(13.dp)
    ) {
        offsets.forEach { shift ->
            val norm = ((sin((phase + shift).toDouble()) + 1.0) / 2.0).toFloat()
            val barH = (4f + norm * 9f).dp
            Box(
                modifier = Modifier
                    .width(2.2.dp)
                    .height(barH)
                    .clip(RoundedCornerShape(99.dp))
                    .background(color)
            )
        }
    }
}

private fun computeLivePositionMs(info: com.spinelauncher.data.NowPlayingInfo, nowElapsedMs: Long): Long {
    val speed = if (info.isPlaying && info.playbackSpeed <= 0.01f) 1f else info.playbackSpeed.coerceAtLeast(0f)
    val delta = if (info.isPlaying && info.positionUpdateElapsedMs > 0L) {
        ((nowElapsedMs - info.positionUpdateElapsedMs).coerceAtLeast(0L) * speed).toLong()
    } else 0L
    val raw = (info.positionMs + delta).coerceAtLeast(0L)
    return if (info.durationMs > 0L) raw.coerceAtMost(info.durationMs) else raw
}

private fun formatMmSs(ms: Long): String {
    val totalSec = (ms / 1000L).coerceAtLeast(0L)
    val m = totalSec / 60L
    val s = totalSec % 60L
    return "%d:%02d".format(m, s)
}
