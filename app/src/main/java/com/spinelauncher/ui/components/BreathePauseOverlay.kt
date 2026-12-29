package com.spinelauncher.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import com.spinelauncher.ui.theme.SpineText as Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.spinelauncher.data.MindfulPauseRequest
import com.spinelauncher.ui.theme.LocalSpinePalette
import kotlinx.coroutines.delay

/**
 * Calm 3-second Mindful "Breathe Pause" glass overlay with today's Screen-Time Pulse
 * (opens count & minutes) to break autopilot app launches without hard lockouts.
 */
@Composable
fun BreathePauseOverlay(
    request: MindfulPauseRequest,
    onStayHome: () -> Unit,
    onContinueToApp: () -> Unit,
    onOpenUsageAccessSettings: () -> Unit
) {
    val palette = LocalSpinePalette.current
    var secondsLeft by remember(request.app.id) { mutableIntStateOf(3) }

    LaunchedEffect(request.app.id) {
        secondsLeft = 3
        while (secondsLeft > 0) {
            delay(1_000L)
            secondsLeft--
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "breathe")
    val ringScale by infiniteTransition.animateFloat(
        initialValue = 0.84f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "breatheScale"
    )
    val ringAlpha by infiniteTransition.animateFloat(
        initialValue = 0.30f,
        targetValue = 0.72f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "breatheAlpha"
    )

    val ready = secondsLeft <= 0

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.drawerScrim)
            .clickable(onClick = onStayHome)
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        val cardShape = RoundedCornerShape(28.dp)
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .shadow(18.dp, cardShape, ambientColor = palette.glassDropHalo, spotColor = palette.glassDropHalo)
                .clip(cardShape)
                .background(palette.glassCard)
                .border(1.dp, palette.glassBorder, cardShape)
                .clickable(enabled = false) {}
                .padding(horizontal = 24.dp, vertical = 28.dp)
        ) {
            Text(
                text = "MINDFUL PAUSE",
                color = palette.accent,
                fontSize = 11.sp,
                letterSpacing = 1.8.sp,
                fontWeight = FontWeight.SemiBold
            )

            // Animated Breathing Ring
            Box(
                modifier = Modifier.size(124.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(108.dp)
                        .scale(ringScale)
                        .clip(CircleShape)
                        .background(palette.accentContainer.copy(alpha = ringAlpha * 0.65f))
                        .border(1.5.dp, palette.accent.copy(alpha = ringAlpha), CircleShape)
                )
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = if (ready) "✓" else "${secondsLeft}s",
                        color = palette.ink,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Light
                    )
                    Text(
                        text = if (ready) "Ready" else "Breathe",
                        color = palette.inkMuted,
                        fontSize = 11.5.sp
                    )
                }
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "Opening ${request.app.label}",
                    color = palette.ink,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(6.dp))

                val pulseText = when {
                    request.hasUsageAccess && request.minutesToday > 0 ->
                        "Opened ${request.opensToday}× today  •  ${request.minutesToday}m"
                    request.hasUsageAccess ->
                        "Opened ${request.opensToday}× today  •  < 1m"
                    request.opensToday > 0 ->
                        "Opened ${request.opensToday}× today via Spine"
                    else ->
                        "Take one calm breath before opening"
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(palette.glassSurface)
                        .border(0.75.dp, palette.glassBorder, RoundedCornerShape(999.dp))
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = pulseText,
                        color = palette.ink,
                        fontSize = 12.sp
                    )
                }

                if (!request.hasUsageAccess) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Grant Usage Access for full daily minutes →",
                        color = palette.inkMuted,
                        fontSize = 11.sp,
                        modifier = Modifier.clickable(onClick = onOpenUsageAccessSettings)
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Primary action: Back to Home
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(palette.accentContainer)
                    .border(1.dp, palette.accent.copy(alpha = 0.55f), RoundedCornerShape(16.dp))
                    .clickable(onClick = onStayHome)
                    .padding(vertical = 13.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Back to Home",
                    color = palette.onAccentContainer,
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            // Secondary action: unlocks after 3s countdown
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .alpha(if (ready) 1f else 0.4f)
                    .clip(RoundedCornerShape(16.dp))
                    .background(palette.glassSurface)
                    .border(0.75.dp, palette.glassBorder, RoundedCornerShape(16.dp))
                    .clickable(enabled = ready, onClick = onContinueToApp)
                    .padding(vertical = 11.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (ready) "Continue to ${request.app.label}" else "Wait ${secondsLeft}s to continue...",
                    color = palette.ink,
                    fontSize = 12.5.sp
                )
            }
        }
    }
}
