package com.spinelauncher.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.VolumeUp
import androidx.compose.material.icons.outlined.Alarm
import androidx.compose.material.icons.outlined.Bedtime
import androidx.compose.material.icons.outlined.Crop
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.Bluetooth
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.FlashlightOn
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material.icons.outlined.Wifi
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import com.spinelauncher.ui.theme.SpineText as Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.spinelauncher.LauncherUiState
import com.spinelauncher.data.DockSlotTarget
import com.spinelauncher.data.MonochromeIconCache
import com.spinelauncher.data.QuickActionType
import com.spinelauncher.ui.theme.LocalSpinePalette

/**
 * Frosted glass overlay triggered when long-pressing any bottom quick-dock shortcut.
 * Lets users assign any Quick Tool or any installed App to that dock slot, or reset to default.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DockShortcutCustomizerOverlay(
    slotKey: String,
    state: LauncherUiState,
    iconCache: MonochromeIconCache,
    onSelectTarget: (DockSlotTarget) -> Unit,
    onResetDefault: () -> Unit,
    onResetTimer: () -> Unit,
    onDismiss: () -> Unit
) {
    val palette = LocalSpinePalette.current
    val prefs = state.prefs
    var query by remember(slotKey) { mutableStateOf("") }
    val currentTarget = remember(slotKey, prefs.customDockSlots) {
        DockSlotTarget.decode(prefs.customDockSlots[slotKey])
    }
    val q = query.trim().lowercase()
    val filteredApps = remember(state.allApps, q) {
        if (q.isEmpty()) state.allApps else state.allApps.filter {
            it.label.lowercase().contains(q) || it.originalLabel.lowercase().contains(q)
        }
    }

    val cardShape = RoundedCornerShape(26.dp)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.drawerScrim)
            .clickable(onClick = onDismiss)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
            .padding(18.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .shadow(20.dp, cardShape, ambientColor = palette.glassDropHalo, spotColor = palette.glassDropHalo)
                .clip(cardShape)
                .background(palette.glassCard)
                .border(1.dp, palette.glassBorder, cardShape)
                .clickable(enabled = false) {}
                .padding(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Customize Shortcut",
                        color = palette.ink,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = "Pick a quick tool or any installed app",
                        color = palette.inkMuted,
                        fontSize = 11.5.sp
                    )
                }
                if (prefs.customDockSlots.containsKey(slotKey)) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(palette.glassSurface)
                            .border(0.75.dp, palette.glassBorder, RoundedCornerShape(999.dp))
                            .clickable(onClick = onResetDefault)
                            .padding(horizontal = 11.dp, vertical = 6.dp)
                    ) {
                        Text("Reset", color = palette.ink, fontSize = 11.5.sp, fontWeight = FontWeight.Medium)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                }
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(palette.glassSurface)
                        .border(0.75.dp, palette.glassBorder, CircleShape)
                        .clickable(onClick = onDismiss),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Close,
                        contentDescription = "Close",
                        tint = palette.ink,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            if (state.isTimerRunning || state.timerSecondsRemaining != 15 * 60) {
                Spacer(modifier = Modifier.height(10.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(palette.glassSurface)
                        .border(0.75.dp, palette.glassBorder, RoundedCornerShape(12.dp))
                        .clickable {
                            onResetTimer()
                            onDismiss()
                        }
                        .padding(horizontal = 12.dp, vertical = 9.dp)
                ) {
                    Text(
                        text = "Reset Focus Timer back to 15:00",
                        color = palette.ink,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = "QUICK TOOLS",
                color = palette.accent,
                fontSize = 10.5.sp,
                letterSpacing = 1.5.sp,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(8.dp))

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                QuickActionType.entries.forEach { action ->
                    val selected = (currentTarget as? DockSlotTarget.Action)?.action == action
                    val chipShape = RoundedCornerShape(999.dp)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(chipShape)
                            .background(if (selected) palette.accentContainer else palette.glassSurface)
                            .border(
                                width = 1.dp,
                                color = if (selected) palette.accent.copy(alpha = 0.55f) else palette.glassBorder,
                                shape = chipShape
                            )
                            .clickable { onSelectTarget(DockSlotTarget.Action(action)) }
                            .padding(horizontal = 11.dp, vertical = 7.dp)
                    ) {
                        Icon(
                            imageVector = quickActionVector(action),
                            contentDescription = null,
                            tint = if (selected) palette.onAccentContainer else palette.ink,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = action.label,
                            color = if (selected) palette.onAccentContainer else palette.ink,
                            fontSize = 12.sp,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            HorizontalDivider(thickness = 0.75.dp, color = palette.divider)
            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "OR CHOOSE ANY APP",
                color = palette.accent,
                fontSize = 10.5.sp,
                letterSpacing = 1.5.sp,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(8.dp))

            // Search box
            val searchShape = RoundedCornerShape(14.dp)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(searchShape)
                    .background(palette.glassSurface)
                    .border(0.75.dp, palette.glassBorder, searchShape)
                    .padding(horizontal = 12.dp, vertical = 9.dp)
            ) {
                Icon(Icons.Outlined.Search, null, tint = palette.inkMuted, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Box(modifier = Modifier.weight(1f)) {
                    if (query.isEmpty()) {
                        Text("Search installed apps…", color = palette.inkMuted, fontSize = 13.sp)
                    }
                    BasicTextField(
                        value = query,
                        onValueChange = { query = it },
                        singleLine = true,
                        textStyle = TextStyle(color = palette.ink, fontSize = 13.sp),
                        cursorBrush = SolidColor(palette.ink),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                if (query.isNotEmpty()) {
                    Icon(
                        imageVector = Icons.Outlined.Close,
                        contentDescription = "Clear",
                        tint = palette.inkMuted,
                        modifier = Modifier
                            .size(16.dp)
                            .clickable { query = "" }
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(filteredApps, key = { "dock_pick_${it.id}" }) { app ->
                    val selected = (currentTarget as? DockSlotTarget.App)?.appId == app.id
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (selected) palette.glassSurface else Color.Transparent)
                            .clickable { onSelectTarget(DockSlotTarget.App(app.id)) }
                            .padding(horizontal = 10.dp, vertical = 7.dp)
                    ) {
                        MonochromeGlassIcon(
                            app = app,
                            iconCache = iconCache,
                            size = 34.dp,
                            cornerRadius = 10.dp,
                            shapeStyle = prefs.iconShapeStyle,
                            colorStyle = prefs.iconColorStyle,
                            renderStyle = prefs.iconRenderStyle,
                            iconPackPackage = prefs.iconPackPackage,
                            useBespokeVectors = prefs.useBespokeVectors,
                            railSide = prefs.railSide,
                            onClick = { onSelectTarget(DockSlotTarget.App(app.id)) }
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = app.label,
                            color = palette.ink,
                            fontSize = 13.5.sp,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        if (selected) {
                            Icon(Icons.Outlined.Check, "Selected", tint = palette.ink, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }
    }
}

private fun quickActionVector(action: QuickActionType): ImageVector = when (action) {
    QuickActionType.NOTE -> Icons.Outlined.Edit
    QuickActionType.TIMER -> Icons.Outlined.Timer
    QuickActionType.TORCH -> Icons.Outlined.FlashlightOn
    QuickActionType.VOLUME -> Icons.AutoMirrored.Outlined.VolumeUp
    QuickActionType.WIFI -> Icons.Outlined.Wifi
    QuickActionType.BLUETOOTH -> Icons.Outlined.Bluetooth
    QuickActionType.ALARMS -> Icons.Outlined.Alarm
    QuickActionType.CAMERA -> Icons.Outlined.PhotoCamera
    QuickActionType.DND -> Icons.Outlined.Bedtime
    QuickActionType.VOICE_NOTE -> Icons.Outlined.GraphicEq
    QuickActionType.SCREENSHOT -> Icons.Outlined.Crop
}
