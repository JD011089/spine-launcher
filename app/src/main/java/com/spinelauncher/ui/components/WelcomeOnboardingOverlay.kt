package com.spinelauncher.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.SwipeLeft
import androidx.compose.material.icons.outlined.SwipeRight
import androidx.compose.material.icons.outlined.SwipeUp
import androidx.compose.material.icons.outlined.TouchApp
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.spinelauncher.data.LauncherPrefs
import com.spinelauncher.data.RailSide
import com.spinelauncher.data.StudioMoodPreset
import com.spinelauncher.ui.theme.LocalSpinePalette

/**
 * 3-step interactive first-run welcome tour for Spine Launcher.
 * Lets new users choose thumb edge & mood preset live, learn the 4 effortless gestures,
 * and understand Spine's 100% on-device privacy promise before landing on Home.
 */
@Composable
fun WelcomeOnboardingOverlay(
    prefs: LauncherPrefs,
    notificationServiceConnected: Boolean,
    onSetRailSide: (RailSide) -> Unit,
    onApplyMoodPreset: (StudioMoodPreset) -> Unit,
    onOpenNotificationAccess: () -> Unit,
    onOpenDefaultLauncher: () -> Unit,
    onFinish: () -> Unit
) {
    val palette = LocalSpinePalette.current
    var step by remember { mutableIntStateOf(0) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.drawerScrim)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 24.dp),
        contentAlignment = Alignment.Center
    ) {
        val cardShape = RoundedCornerShape(28.dp)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(18.dp, cardShape, ambientColor = palette.glassDropHalo, spotColor = palette.glassDropHalo)
                .clip(cardShape)
                .background(palette.glassCard)
                .border(1.dp, palette.glassBorder, cardShape)
                .padding(22.dp)
        ) {
            // Top bar: Step dots + Skip
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    for (i in 0..2) {
                        Box(
                            modifier = Modifier
                                .height(4.dp)
                                .width(if (i == step) 20.dp else 7.dp)
                                .clip(CircleShape)
                                .background(if (i == step) palette.ink else palette.inkFaint)
                        )
                    }
                }
                Text(
                    text = "Skip",
                    color = palette.inkMuted,
                    fontSize = 12.5.sp,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(onClick = onFinish)
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            AnimatedContent(
                targetState = step,
                transitionSpec = {
                    val dir = if (targetState > initialState) 1 else -1
                    (fadeIn(tween(200)) + slideInHorizontally(tween(240)) { dir * 48 }) togetherWith
                        (fadeOut(tween(140)) + slideOutHorizontally(tween(180)) { -dir * 48 })
                },
                label = "onboardingStep"
            ) { currentStep ->
                when (currentStep) {
                    0 -> {
                        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            Text(
                                text = "WELCOME TO SPINE",
                                color = palette.inkMuted,
                                fontSize = 11.sp,
                                letterSpacing = 2.sp,
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                text = "Built for one-handed reach & calm focus.",
                                color = palette.ink,
                                fontSize = 21.sp,
                                lineHeight = 27.sp,
                                fontWeight = FontWeight.Light
                            )
                            Text(
                                text = "Pick which thumb holds your floating icon rail, and choose a starting Studio mood.",
                                color = palette.inkMuted,
                                fontSize = 13.sp,
                                lineHeight = 19.sp
                            )

                            // Rail Side Picker
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                listOf(RailSide.RIGHT to "Right Thumb", RailSide.LEFT to "Left Thumb").forEach { (side, label) ->
                                    val selected = prefs.railSide == side
                                    val shape = RoundedCornerShape(14.dp)
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(shape)
                                            .background(if (selected) palette.scrubberActiveBg else palette.glassSurface)
                                            .border(
                                                1.dp,
                                                if (selected) palette.scrubberActiveBg else palette.glassBorder,
                                                shape
                                            )
                                            .clickable { onSetRailSide(side) }
                                            .padding(vertical = 11.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = label,
                                            color = if (selected) palette.scrubberActiveInk else palette.ink,
                                            fontSize = 12.5.sp,
                                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
                                        )
                                    }
                                }
                            }

                            // 4 Live Studio Mood Presets
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                StudioMoodPreset.entries.chunked(2).forEach { rowPresets ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        rowPresets.forEach { preset ->
                                            val isActive = prefs.themeMode == preset.themeMode &&
                                                prefs.iconShapeStyle == preset.iconShapeStyle &&
                                                prefs.iconColorStyle == preset.iconColorStyle
                                            val shape = RoundedCornerShape(14.dp)
                                            Column(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .clip(shape)
                                                    .background(if (isActive) palette.scrubberActiveBg else palette.glassSurface)
                                                    .border(
                                                        1.dp,
                                                        if (isActive) palette.scrubberActiveBg else palette.glassBorder,
                                                        shape
                                                    )
                                                    .clickable { onApplyMoodPreset(preset) }
                                                    .padding(horizontal = 11.dp, vertical = 9.dp)
                                            ) {
                                                Text(
                                                    text = preset.title,
                                                    color = if (isActive) palette.scrubberActiveInk else palette.ink,
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    maxLines = 1
                                                )
                                                Text(
                                                    text = preset.subtitle,
                                                    color = if (isActive) palette.scrubberActiveInk.copy(alpha = 0.78f) else palette.inkMuted,
                                                    fontSize = 10.sp,
                                                    maxLines = 1
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    1 -> {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text(
                                text = "4 EFFORTLESS GESTURES",
                                color = palette.inkMuted,
                                fontSize = 11.sp,
                                letterSpacing = 2.sp,
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                text = "Everything lives one swipe away.",
                                color = palette.ink,
                                fontSize = 21.sp,
                                lineHeight = 27.sp,
                                fontWeight = FontWeight.Light
                            )

                            GestureGuideRow(
                                icon = Icons.Outlined.SwipeLeft,
                                title = "Swipe inward on any icon",
                                desc = "Opens 3 hidden sub-apps + native App Shortcuts."
                            )
                            GestureGuideRow(
                                icon = Icons.Outlined.SwipeUp,
                                title = "Swipe up anywhere",
                                desc = "Morphs into the A–Z Scrubber, Math, Units & Search."
                            )
                            GestureGuideRow(
                                icon = Icons.Outlined.SwipeRight,
                                title = "Swipe right on empty canvas (or tap G Feed)",
                                desc = "Pulls out and opens your Google Discover feed."
                            )
                            GestureGuideRow(
                                icon = Icons.Outlined.TouchApp,
                                title = "Long-press empty space",
                                desc = "Opens Spine Settings. Hold any ergonomics slider to preview live!"
                            )
                        }
                    }

                    else -> {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text(
                                text = "PRIVATE BY DESIGN",
                                color = palette.inkMuted,
                                fontSize = 11.sp,
                                letterSpacing = 2.sp,
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                text = "100% on-device. Zero tracking.",
                                color = palette.ink,
                                fontSize = 21.sp,
                                lineHeight = 27.sp,
                                fontWeight = FontWeight.Light
                            )

                            val privacyShape = RoundedCornerShape(16.dp)
                            Row(
                                verticalAlignment = Alignment.Top,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(privacyShape)
                                    .background(palette.glassSurface)
                                    .border(0.75.dp, palette.glassBorder, privacyShape)
                                    .padding(12.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Lock,
                                    contentDescription = null,
                                    tint = palette.ink,
                                    modifier = Modifier
                                        .padding(top = 2.dp)
                                        .size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = "Optional permissions (Notifications, Usage Pulse, Calendar, Contacts) stay strictly on your phone. Spine has zero ads, zero telemetry, and zero cloud accounts.",
                                    color = palette.inkMuted,
                                    fontSize = 12.sp,
                                    lineHeight = 17.sp
                                )
                            }

                            val pillShape = RoundedCornerShape(14.dp)
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(pillShape)
                                    .background(palette.glassSurface)
                                    .border(1.dp, palette.glassBorder, pillShape)
                                    .clickable(onClick = onOpenNotificationAccess)
                                    .padding(horizontal = 14.dp, vertical = 12.dp)
                            ) {
                                Column {
                                    Text(
                                        text = if (notificationServiceConnected)
                                            "Alert Digest & Media Controls: Active ✓"
                                        else
                                            "Optional: Enable Alert Digest & Media Controls",
                                        color = palette.ink,
                                        fontSize = 12.5.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                    Text(
                                        text = "Powers unread dots, inline quick replies, and Now Playing",
                                        color = palette.inkMuted,
                                        fontSize = 11.sp
                                    )
                                }
                            }

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(pillShape)
                                    .background(palette.glassSurface)
                                    .border(1.dp, palette.glassBorder, pillShape)
                                    .clickable(onClick = onOpenDefaultLauncher)
                                    .padding(horizontal = 14.dp, vertical = 12.dp)
                            ) {
                                Column {
                                    Text(
                                        text = "Set Spine as Default Home Launcher",
                                        color = palette.ink,
                                        fontSize = 12.5.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                    Text(
                                        text = "Makes the Home gesture return cleanly to Spine",
                                        color = palette.inkMuted,
                                        fontSize = 11.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            // Footer navigation buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (step > 0) {
                    val backShape = RoundedCornerShape(16.dp)
                    Box(
                        modifier = Modifier
                            .weight(0.4f)
                            .clip(backShape)
                            .background(palette.glassSurface)
                            .border(1.dp, palette.glassBorder, backShape)
                            .clickable { step-- }
                            .padding(vertical = 13.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Back", color = palette.ink, fontSize = 13.sp)
                    }
                }

                val nextShape = RoundedCornerShape(16.dp)
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(nextShape)
                        .background(palette.scrubberActiveBg)
                        .clickable {
                            if (step < 2) step++ else onFinish()
                        }
                        .padding(vertical = 13.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (step < 2) "Continue" else "Start Using Spine",
                        color = palette.scrubberActiveInk,
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
private fun GestureGuideRow(
    icon: ImageVector,
    title: String,
    desc: String
) {
    val palette = LocalSpinePalette.current
    val shape = RoundedCornerShape(14.dp)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(palette.glassSurface)
            .border(0.75.dp, palette.glassBorder, shape)
            .padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = palette.ink,
            modifier = Modifier.size(19.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(text = title, color = palette.ink, fontSize = 12.5.sp, fontWeight = FontWeight.Medium)
            Text(text = desc, color = palette.inkMuted, fontSize = 11.sp, lineHeight = 15.sp)
        }
    }
}
