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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material.icons.outlined.SwapVert
import androidx.compose.material.icons.outlined.TouchApp
import androidx.compose.material3.Icon
import com.spinelauncher.ui.theme.SpineText as Text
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.spinelauncher.data.HomeLayout
import com.spinelauncher.data.LauncherPrefs
import com.spinelauncher.data.ThemeMode
import com.spinelauncher.ui.theme.LocalSpinePalette

/**
 * 3-step interactive first-run welcome tour for Spine Launcher.
 * Matches the Material 3 Expressive experience and reflects live permission state.
 */
@Composable
fun WelcomeOnboardingOverlay(
    prefs: LauncherPrefs,
    notificationServiceConnected: Boolean,
    isDefaultHome: Boolean,
    onSetHomeLayout: (HomeLayout) -> Unit,
    onSetThemeMode: (ThemeMode) -> Unit,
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
            .padding(horizontal = 20.dp, vertical = 20.dp),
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
                .verticalScroll(rememberScrollState())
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
                                .background(if (i == step) palette.accent else palette.inkFaint)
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
                                color = palette.accent,
                                fontSize = 11.sp,
                                letterSpacing = 1.8.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "Built for one-handed reach & intentional focus.",
                                color = palette.ink,
                                fontSize = 21.sp,
                                lineHeight = 27.sp,
                                fontWeight = FontWeight.Light
                            )
                            Text(
                                text = "Choose your home layout and theme. Everything updates live behind this card.",
                                color = palette.inkMuted,
                                fontSize = 13.sp,
                                lineHeight = 19.sp
                            )

                            // Layout Picker
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = "HOME LAYOUT",
                                    color = palette.accent,
                                    fontSize = 10.5.sp,
                                    letterSpacing = 1.5.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    listOf(
                                        HomeLayout.THUMB_ARC to "Thumb Arc",
                                        HomeLayout.ORBIT_DIAL to "Orbit Dial",
                                        HomeLayout.SPINE_RAIL to "Spine Rail"
                                    ).forEach { (layout, label) ->
                                        val selected = prefs.homeLayout == layout
                                        val shape = RoundedCornerShape(14.dp)
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .clip(shape)
                                                .background(if (selected) palette.accentContainer else palette.glassSurface)
                                                .border(
                                                    1.dp,
                                                    if (selected) palette.accent.copy(alpha = 0.55f) else palette.glassBorder,
                                                    shape
                                                )
                                                .clickable { onSetHomeLayout(layout) }
                                                .padding(vertical = 11.dp, horizontal = 4.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = label,
                                                color = if (selected) palette.onAccentContainer else palette.ink,
                                                fontSize = 12.sp,
                                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            }

                            // Theme Picker
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = "THEME",
                                    color = palette.accent,
                                    fontSize = 10.5.sp,
                                    letterSpacing = 1.5.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    listOf(
                                        ThemeMode.AUTO_WALLPAPER to "Auto",
                                        ThemeMode.DARK to "Dark",
                                        ThemeMode.LIGHT to "Light"
                                    ).forEach { (mode, label) ->
                                        val selected = prefs.themeMode == mode
                                        val shape = RoundedCornerShape(14.dp)
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .clip(shape)
                                                .background(if (selected) palette.accentContainer else palette.glassSurface)
                                                .border(
                                                    1.dp,
                                                    if (selected) palette.accent.copy(alpha = 0.55f) else palette.glassBorder,
                                                    shape
                                                )
                                                .clickable { onSetThemeMode(mode) }
                                                .padding(vertical = 11.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = label,
                                                color = if (selected) palette.onAccentContainer else palette.ink,
                                                fontSize = 12.sp,
                                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
                                            )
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
                                color = palette.accent,
                                fontSize = 11.sp,
                                letterSpacing = 1.8.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "Everything lives under your thumb.",
                                color = palette.ink,
                                fontSize = 21.sp,
                                lineHeight = 27.sp,
                                fontWeight = FontWeight.Light
                            )

                            GestureGuideRow(
                                icon = Icons.Outlined.Search,
                                title = "Tap T9 Dial Dome or swipe up",
                                desc = "Launch any app or contact in 2 thumb taps — or switch to QWERTY for Math & Units."
                            )
                            GestureGuideRow(
                                icon = Icons.Outlined.SwapVert,
                                title = "Swipe ↕ on the center Dome",
                                desc = "Flip between T9 Dial, Now Playing Media, Focus Timer & live Weather."
                            )
                            GestureGuideRow(
                                icon = Icons.Outlined.SwapHoriz,
                                title = "Swipe ↔ on the Arc or tap Deck tabs",
                                desc = "Switch Daily, Work & Chill. Long-press any tab to pick or rename deck apps."
                            )
                            GestureGuideRow(
                                icon = Icons.Outlined.TouchApp,
                                title = "Long-press an app or empty space",
                                desc = "App long-press opens Sub-Trays & Shortcuts; empty space opens Spine Settings."
                            )
                        }
                    }

                    else -> {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text(
                                text = "PRIVATE BY DESIGN",
                                color = palette.accent,
                                fontSize = 11.sp,
                                letterSpacing = 1.8.sp,
                                fontWeight = FontWeight.SemiBold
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
                                    tint = palette.accent,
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
                                            "Alert Digest, Badges & Media: Active ✓"
                                        else
                                            "Optional: Enable Alert Digest & Badges",
                                        color = palette.ink,
                                        fontSize = 12.5.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                    Text(
                                        text = "Powers unread counts/dots, inline quick replies, and Now Playing",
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
                                        text = if (isDefaultHome)
                                            "Default Home Launcher: Active ✓"
                                        else
                                            "Set Spine as Default Home Launcher",
                                        color = palette.ink,
                                        fontSize = 12.5.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                    Text(
                                        text = "Makes the Home gesture return cleanly to Spine every time",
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
                        .background(palette.accentContainer)
                        .border(1.dp, palette.accent.copy(alpha = 0.55f), nextShape)
                        .clickable {
                            if (step < 2) step++ else onFinish()
                        }
                        .padding(vertical = 13.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (step < 2) "Continue" else "Start Using Spine",
                        color = palette.onAccentContainer,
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
