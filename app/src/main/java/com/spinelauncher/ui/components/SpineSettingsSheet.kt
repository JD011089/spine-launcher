package com.spinelauncher.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsDraggedAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowDownward
import androidx.compose.material.icons.outlined.ArrowUpward
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.HourglassBottom
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.spinelauncher.LauncherUiState
import com.spinelauncher.data.CanvasMode
import com.spinelauncher.data.DeckResolver
import com.spinelauncher.data.HomeLayout
import com.spinelauncher.data.IconColorStyle
import com.spinelauncher.data.IconRenderStyle
import com.spinelauncher.data.IconShapeStyle
import com.spinelauncher.data.MonochromeIconCache
import com.spinelauncher.data.NotificationBadgeStyle
import com.spinelauncher.data.QuickActionType
import com.spinelauncher.data.RailSide
import com.spinelauncher.data.StudioMoodPreset
import com.spinelauncher.data.TempUnit
import com.spinelauncher.data.ThemeMode
import com.spinelauncher.ui.theme.LocalSpinePalette
import kotlin.math.roundToInt

private enum class SettingsTab(val label: String) {
    HOME("Home"),
    STYLE("Style"),
    TOOLS("Tools"),
    SYSTEM("System")
}

@Composable
fun SpineSettingsSheet(
    state: LauncherUiState,
    iconCache: MonochromeIconCache,
    onLivePreviewChange: (Boolean) -> Unit,
    onApplyMoodPreset: (StudioMoodPreset) -> Unit,
    onSetHomeLayout: (HomeLayout) -> Unit,
    onSetHaloRingEnabled: (Boolean) -> Unit,
    onSetNotificationBadgeStyle: (NotificationBadgeStyle) -> Unit,
    onSetThemeMode: (ThemeMode) -> Unit,
    onSetRailSide: (RailSide) -> Unit,
    onSetDrawerMode: (com.spinelauncher.data.DrawerMode) -> Unit,
    onSetUseSystemWallpaper: (Boolean) -> Unit,
    onSetHideStatusBar: (Boolean) -> Unit,
    onSetCanvasMode: (CanvasMode) -> Unit,
    onSetCanvasWidgetHeightDp: (Float) -> Unit,
    onPickWidget: () -> Unit,
    onClearWidget: () -> Unit,
    onToggleQuickAction: (QuickActionType) -> Unit,
    onSetIconShapeStyle: (IconShapeStyle) -> Unit,
    onSetIconColorStyle: (IconColorStyle) -> Unit,
    onSetIconRenderStyle: (IconRenderStyle) -> Unit,
    onSetIconPack: (String?) -> Unit,
    onSetUseBespokeVectors: (Boolean) -> Unit,
    onSetShowAppLabels: (Boolean) -> Unit,
    onSetIconSizeDp: (Float) -> Unit,
    onSetRailBottomOffsetDp: (Float) -> Unit,
    onSetClockSizeSp: (Float) -> Unit,
    onSetGlassStrength: (Float) -> Unit,
    onSetWallpaperVignette: (Boolean) -> Unit,
    onSetSmartAutoDecks: (Boolean) -> Unit,
    onSetDoubleTapToSleep: (Boolean) -> Unit,
    onSetSwipeDownForShade: (Boolean) -> Unit,
    onSetSwipeRightForGoogleFeed: (Boolean) -> Unit,
    onSetWeatherCity: (String) -> Unit,
    onSetTempUnit: (TempUnit) -> Unit,
    onEditDeck: (Int?) -> Unit,
    onToggleAppInDeck: (Int, String) -> Unit,
    onMoveAppInDeck: (Int, String, Int) -> Unit,
    onEditSubTray: (String?) -> Unit,
    onToggleAppInSubTray: (String, String) -> Unit,
    onResetSubTray: (String) -> Unit,
    onRenameApp: (String?) -> Unit,
    onManageAnchors: (Boolean) -> Unit,
    onTogglePinnedAnchor: (String) -> Unit,
    onClearPinnedAnchors: () -> Unit,
    onManageMindfulApps: (Boolean) -> Unit,
    onToggleMindfulApp: (String) -> Unit,
    onManageHiddenApps: (Boolean) -> Unit,
    onToggleHiddenApp: (String) -> Unit,
    onExportBackup: () -> Unit,
    onImportBackup: () -> Unit,
    onReplayOnboarding: () -> Unit,
    onOpenNotificationAccess: () -> Unit,
    onOpenAccessibilitySettings: () -> Unit,
    onOpenUsageAccessSettings: () -> Unit,
    onRequestCalendarPermission: () -> Unit,
    onRequestContactsPermission: () -> Unit,
    onRequestLocationPermission: () -> Unit,
    onOpenDefaultLauncher: () -> Unit,
    onClose: () -> Unit
) {
    val palette = LocalSpinePalette.current
    val prefs = state.prefs
    val editingIdx = state.editingDeckIndex
    val editingSubTrayId = state.editingSubTrayAppId
    var cityInput by remember(prefs.weatherCity) { mutableStateOf(prefs.weatherCity) }
    var activeSliderKey by remember { mutableStateOf<String?>(null) }
    var selectedTab by remember { mutableStateOf(SettingsTab.HOME) }

    val isPreviewing = activeSliderKey != null
    LaunchedEffect(isPreviewing) {
        onLivePreviewChange(isPreviewing)
    }
    DisposableEffect(Unit) {
        onDispose { onLivePreviewChange(false) }
    }

    val chromeAlpha by animateFloatAsState(
        targetValue = if (isPreviewing) 0f else 1f,
        animationSpec = tween(durationMillis = 150),
        label = "settingsChromeAlpha"
    )

    val isInSubPicker = editingSubTrayId != null ||
        editingIdx != null ||
        state.managingAnchors ||
        state.managingMindfulApps ||
        state.managingHiddenApps

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.drawerScrim.copy(alpha = palette.drawerScrim.alpha * chromeAlpha))
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(18.dp)
    ) {
        val cardShape = RoundedCornerShape(26.dp)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .clip(cardShape)
                .background(palette.glassCard.copy(alpha = palette.glassCard.alpha * chromeAlpha))
                .border(1.dp, palette.glassBorder.copy(alpha = palette.glassBorder.alpha * chromeAlpha), cardShape)
                .padding(20.dp)
        ) {
            // Sheet Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .alpha(chromeAlpha),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                val deckCap = if (prefs.homeLayout == HomeLayout.SPINE_RAIL) 7 else 6
                val title = when {
                    editingSubTrayId != null -> {
                        val target = state.allApps.firstOrNull { it.id == editingSubTrayId }
                        "Sub-Tray: ${target?.label ?: "App"}"
                    }
                    editingIdx != null -> {
                        val deck = state.decks.getOrNull(editingIdx)
                        "Edit ${deck?.name ?: "Deck"} (${deck?.appIds?.size ?: 0}/$deckCap)"
                    }
                    state.managingAnchors -> "Pinned Anchors (${prefs.pinnedAnchorIds.size}/2)"
                    state.managingMindfulApps -> "Mindful Pause (${prefs.mindfulAppIds.size})"
                    state.managingHiddenApps -> "Hidden Apps (${prefs.hiddenAppIds.size})"
                    else -> "Spine Settings"
                }
                Text(
                    text = title,
                    color = palette.ink,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    imageVector = Icons.Outlined.Close,
                    contentDescription = "Close",
                    tint = palette.ink,
                    modifier = Modifier
                        .size(22.dp)
                        .clickable {
                            when {
                                editingSubTrayId != null -> onEditSubTray(null)
                                editingIdx != null -> onEditDeck(null)
                                state.managingAnchors -> onManageAnchors(false)
                                state.managingMindfulApps -> onManageMindfulApps(false)
                                state.managingHiddenApps -> onManageHiddenApps(false)
                                else -> onClose()
                            }
                        }
                )
            }

            if (!isInSubPicker) {
                Spacer(modifier = Modifier.height(12.dp))
                Box(modifier = Modifier.alpha(chromeAlpha)) {
                    SegmentedRow(
                        options = SettingsTab.entries.map { it to it.label },
                        selected = selectedTab,
                        onSelect = { selectedTab = it }
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            when {
                // Sub-Tray Editor (pick up to 3 hidden sub-apps for any Spine app)
                editingSubTrayId != null -> {
                    val primary = state.allApps.firstOrNull { it.id == editingSubTrayId }
                    val currentSubIds = if (primary != null) {
                        prefs.customSubTrays[editingSubTrayId]
                            ?: DeckResolver.resolveSubTray(primary, state.allApps, emptyMap()).map { it.id }
                    } else emptyList()
                    val selectedSet = currentSubIds.toSet()

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Pick up to 3 apps shown when swiping inward on ${primary?.label ?: "this icon"}.",
                            color = palette.inkMuted,
                            fontSize = 12.sp,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        ActionPill(
                            label = "Reset",
                            onClick = { onResetSubTray(editingSubTrayId) }
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(state.allApps.filter { it.id != editingSubTrayId }, key = { "sub_${it.id}" }) { app ->
                            val isSelected = app.id in selectedSet
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(if (isSelected) palette.glassSurface else Color.Transparent)
                                    .clickable { onToggleAppInSubTray(editingSubTrayId, app.id) }
                                    .padding(horizontal = 10.dp, vertical = 8.dp)
                            ) {
                                MonochromeGlassIcon(
                                    app = app,
                                    iconCache = iconCache,
                                    size = 36.dp,
                                    cornerRadius = 11.dp,
                                    shapeStyle = prefs.iconShapeStyle,
                                    colorStyle = prefs.iconColorStyle,
                                    renderStyle = prefs.iconRenderStyle,
                                    iconPackPackage = prefs.iconPackPackage,
                                    useBespokeVectors = prefs.useBespokeVectors,
                                    railSide = prefs.railSide,
                                    onClick = { onToggleAppInSubTray(editingSubTrayId, app.id) }
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = app.label,
                                    color = palette.ink,
                                    fontSize = 14.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                if (isSelected) {
                                    Icon(Icons.Outlined.Check, "Selected", tint = palette.ink, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }

                // Deck Editor with Up/Down Reordering, Rename & Sub-Tray Editing
                editingIdx != null -> {
                    val deck = state.decks.getOrNull(editingIdx)
                    val appsById = remember(state.allApps) { state.allApps.associateBy { it.id } }
                    val pinnedApps = deck?.appIds?.mapNotNull { appsById[it] }.orEmpty()
                    val selectedIds = deck?.appIds?.toSet().orEmpty()

                    val deckCap = if (prefs.homeLayout == HomeLayout.SPINE_RAIL) 7 else 6
                    Text(
                        text = when (prefs.homeLayout) {
                            HomeLayout.THUMB_ARC ->
                                "Pick up to $deckCap apps fanning across your ${deck?.name ?: "mode"} Thumb Arc. Reorder with ↑↓, edit Sub-Tray, or rename."
                            HomeLayout.ORBIT_DIAL ->
                                "Pick up to $deckCap apps orbiting your ${deck?.name ?: "mode"} hub. Reorder with ↑↓, edit Sub-Tray, or rename."
                            HomeLayout.SPINE_RAIL ->
                                "Reorder with ↑↓, customize Sub-Tray or rename pinned apps, or tap below to add up to $deckCap."
                        },
                        color = palette.inkMuted,
                        fontSize = 12.sp
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (pinnedApps.isNotEmpty()) {
                            item { SectionLabel("PINNED ORDER (TOP → BOTTOM)") }
                            itemsIndexed(pinnedApps, key = { _, app -> "pin_${app.id}" }) { idx, app ->
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(palette.glassSurface)
                                        .border(0.75.dp, palette.glassBorder, RoundedCornerShape(14.dp))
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
                                        onClick = {}
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = app.label,
                                            color = palette.ink,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Medium,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                            Text(
                                                text = "Sub-Tray",
                                                color = palette.inkMuted,
                                                fontSize = 10.5.sp,
                                                modifier = Modifier.clickable { onEditSubTray(app.id) }
                                            )
                                            Text(
                                                text = "Rename",
                                                color = palette.inkMuted,
                                                fontSize = 10.5.sp,
                                                modifier = Modifier.clickable { onRenameApp(app.id) }
                                            )
                                        }
                                    }
                                    Icon(
                                        imageVector = Icons.Outlined.ArrowUpward,
                                        contentDescription = "Move Up",
                                        tint = if (idx > 0) palette.ink else palette.inkFaint,
                                        modifier = Modifier
                                            .size(20.dp)
                                            .clickable(enabled = idx > 0) { onMoveAppInDeck(editingIdx, app.id, -1) }
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Icon(
                                        imageVector = Icons.Outlined.ArrowDownward,
                                        contentDescription = "Move Down",
                                        tint = if (idx < pinnedApps.lastIndex) palette.ink else palette.inkFaint,
                                        modifier = Modifier
                                            .size(20.dp)
                                            .clickable(enabled = idx < pinnedApps.lastIndex) { onMoveAppInDeck(editingIdx, app.id, 1) }
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Icon(
                                        imageVector = Icons.Outlined.Close,
                                        contentDescription = "Remove",
                                        tint = palette.inkMuted,
                                        modifier = Modifier
                                            .size(18.dp)
                                            .clickable { onToggleAppInDeck(editingIdx, app.id) }
                                    )
                                }
                            }
                            item {
                                Spacer(modifier = Modifier.height(6.dp))
                                SectionLabel("ALL APPS (TAP TO ADD)")
                            }
                        }

                        items(state.allApps.filter { it.id !in selectedIds }, key = { "add_${it.id}" }) { app ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { onToggleAppInDeck(editingIdx, app.id) }
                                    .padding(horizontal = 10.dp, vertical = 7.dp)
                            ) {
                                MonochromeGlassIcon(
                                    app = app,
                                    iconCache = iconCache,
                                    size = 36.dp,
                                    cornerRadius = 11.dp,
                                    shapeStyle = prefs.iconShapeStyle,
                                    colorStyle = prefs.iconColorStyle,
                                    renderStyle = prefs.iconRenderStyle,
                                    iconPackPackage = prefs.iconPackPackage,
                                    useBespokeVectors = prefs.useBespokeVectors,
                                    railSide = prefs.railSide,
                                    onClick = { onToggleAppInDeck(editingIdx, app.id) }
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = app.label,
                                    color = palette.ink,
                                    fontSize = 14.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Icon(
                                    imageVector = Icons.Outlined.Edit,
                                    contentDescription = "Rename",
                                    tint = palette.inkMuted,
                                    modifier = Modifier
                                        .size(16.dp)
                                        .clickable { onRenameApp(app.id) }
                                )
                            }
                        }
                    }
                }

                // Pinned Anchor Slots Picker (0..2 apps locked at the bottom across ALL decks)
                state.managingAnchors -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Lock up to 2 apps at the bottom of your Spine rail across Daily, Work, and Chill.",
                            color = palette.inkMuted,
                            fontSize = 12.sp,
                            modifier = Modifier.weight(1f)
                        )
                        if (prefs.pinnedAnchorIds.isNotEmpty()) {
                            Spacer(modifier = Modifier.width(8.dp))
                            ActionPill(label = "Clear", onClick = onClearPinnedAnchors)
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(state.allApps, key = { "anc_${it.id}" }) { app ->
                            val isAnchored = app.id in prefs.pinnedAnchorIds
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(if (isAnchored) palette.glassSurface else Color.Transparent)
                                    .clickable { onTogglePinnedAnchor(app.id) }
                                    .padding(horizontal = 10.dp, vertical = 8.dp)
                            ) {
                                MonochromeGlassIcon(
                                    app = app,
                                    iconCache = iconCache,
                                    size = 36.dp,
                                    cornerRadius = 11.dp,
                                    shapeStyle = prefs.iconShapeStyle,
                                    colorStyle = prefs.iconColorStyle,
                                    renderStyle = prefs.iconRenderStyle,
                                    iconPackPackage = prefs.iconPackPackage,
                                    useBespokeVectors = prefs.useBespokeVectors,
                                    railSide = prefs.railSide,
                                    onClick = { onTogglePinnedAnchor(app.id) }
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = app.label,
                                    color = palette.ink,
                                    fontSize = 14.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Icon(
                                    imageVector = Icons.Outlined.PushPin,
                                    contentDescription = if (isAnchored) "Anchored" else "Pin",
                                    tint = if (isAnchored) palette.ink else palette.inkFaint,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }

                // Mindful Pause Apps Picker
                state.managingMindfulApps -> {
                    Text(
                        text = "Selected apps trigger a 3-second calm Breathe Pause + today's Screen-Time Pulse before opening.",
                        color = palette.inkMuted,
                        fontSize = 12.sp
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(state.allApps, key = { "mnd_${it.id}" }) { app ->
                            val isMindful = app.id in prefs.mindfulAppIds
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(if (isMindful) palette.glassSurface else Color.Transparent)
                                    .clickable { onToggleMindfulApp(app.id) }
                                    .padding(horizontal = 10.dp, vertical = 8.dp)
                            ) {
                                MonochromeGlassIcon(
                                    app = app,
                                    iconCache = iconCache,
                                    size = 36.dp,
                                    cornerRadius = 11.dp,
                                    shapeStyle = prefs.iconShapeStyle,
                                    colorStyle = prefs.iconColorStyle,
                                    renderStyle = prefs.iconRenderStyle,
                                    iconPackPackage = prefs.iconPackPackage,
                                    useBespokeVectors = prefs.useBespokeVectors,
                                    railSide = prefs.railSide,
                                    onClick = { onToggleMindfulApp(app.id) }
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = app.label,
                                    color = palette.ink,
                                    fontSize = 14.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Icon(
                                    imageVector = Icons.Outlined.HourglassBottom,
                                    contentDescription = if (isMindful) "Mindful Active" else "Off",
                                    tint = if (isMindful) palette.ink else palette.inkFaint,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }

                // Hidden Apps Picker
                state.managingHiddenApps -> {
                    Text(
                        text = "Hidden apps stay out of the drawer list. Tap any app to hide or unhide it.",
                        color = palette.inkMuted,
                        fontSize = 12.sp
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(state.allApps, key = { "hid_${it.id}" }) { app ->
                            val isHidden = app.id in prefs.hiddenAppIds
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(if (isHidden) palette.glassSurface else Color.Transparent)
                                    .clickable { onToggleHiddenApp(app.id) }
                                    .padding(horizontal = 10.dp, vertical = 8.dp)
                            ) {
                                MonochromeGlassIcon(
                                    app = app,
                                    iconCache = iconCache,
                                    size = 36.dp,
                                    cornerRadius = 11.dp,
                                    shapeStyle = prefs.iconShapeStyle,
                                    colorStyle = prefs.iconColorStyle,
                                    renderStyle = prefs.iconRenderStyle,
                                    iconPackPackage = prefs.iconPackPackage,
                                    useBespokeVectors = prefs.useBespokeVectors,
                                    railSide = prefs.railSide,
                                    onClick = { onToggleHiddenApp(app.id) }
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = app.label,
                                    color = if (isHidden) palette.inkMuted else palette.ink,
                                    fontSize = 14.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Icon(
                                    imageVector = if (isHidden) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                                    contentDescription = if (isHidden) "Hidden" else "Visible",
                                    tint = if (isHidden) palette.ink else palette.inkMuted,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }

                // Main Settings (4 Clean Tabs: Home | Style | Tools | System)
                else -> {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(18.dp)
                    ) {
                        when (selectedTab) {
                            SettingsTab.HOME -> {
                                // 1. Home Layout
                                item {
                                    Column(modifier = Modifier.alpha(chromeAlpha)) {
                                        SectionLabel("HOME LAYOUT")
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = "Pick the bottom Thumb Arc, radial Orbit Dial, or classic side Spine Rail.",
                                            color = palette.inkMuted,
                                            fontSize = 11.sp
                                        )
                                        Spacer(modifier = Modifier.height(8.dp))
                                        SegmentedRow(
                                            options = listOf(
                                                HomeLayout.THUMB_ARC to "Thumb Arc",
                                                HomeLayout.ORBIT_DIAL to "Orbit Dial",
                                                HomeLayout.SPINE_RAIL to "Spine Rail"
                                            ),
                                            selected = prefs.homeLayout,
                                            onSelect = onSetHomeLayout
                                        )
                                        if (prefs.homeLayout != HomeLayout.SPINE_RAIL) {
                                            Spacer(modifier = Modifier.height(6.dp))
                                            ToggleRow(
                                                title = "Living Halo Progress Ring",
                                                subtitle = "Glowing arc around the dome/orb for Battery, Timer & Music",
                                                checked = prefs.haloRingEnabled,
                                                onCheckedChange = onSetHaloRingEnabled
                                            )
                                        }
                                    }
                                }

                                // 2. Customize Deck Apps (Daily / Work / Chill)
                                item {
                                    Column(modifier = Modifier.alpha(chromeAlpha)) {
                                        HorizontalDivider(thickness = 0.75.dp, color = palette.divider)
                                        Spacer(modifier = Modifier.height(14.dp))
                                        SectionLabel("CUSTOMIZE DECK APPS")
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = "Choose the exact apps shown in Daily, Work & Chill. Tip: long-press any deck pill on Home to jump right here.",
                                            color = palette.inkMuted,
                                            fontSize = 11.sp,
                                            lineHeight = 15.sp
                                        )
                                        Spacer(modifier = Modifier.height(10.dp))
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            state.decks.forEachIndexed { idx, deck ->
                                                ActionPill(
                                                    label = "${deck.name} (${deck.appIds.size})",
                                                    onClick = { onEditDeck(idx) },
                                                    modifier = Modifier.weight(1f)
                                                )
                                            }
                                        }
                                    }
                                }

                                // 3. Notification Badges (Numbers vs Dots vs Off)
                                item {
                                    Column(modifier = Modifier.alpha(chromeAlpha)) {
                                        HorizontalDivider(thickness = 0.75.dp, color = palette.divider)
                                        Spacer(modifier = Modifier.height(14.dp))
                                        SectionLabel("NOTIFICATION BADGES ON ICONS")
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = if (state.notificationServiceConnected)
                                                "Show live unread counts or subtle dots on your app icons."
                                            else
                                                "Enable Notification Access in the System tab to display live badges.",
                                            color = palette.inkMuted,
                                            fontSize = 11.sp,
                                            lineHeight = 15.sp
                                        )
                                        Spacer(modifier = Modifier.height(8.dp))
                                        SegmentedRow(
                                            options = listOf(
                                                NotificationBadgeStyle.COUNT to "Numbers",
                                                NotificationBadgeStyle.DOT to "Dots",
                                                NotificationBadgeStyle.OFF to "Off"
                                            ),
                                            selected = prefs.notificationBadgeStyle,
                                            onSelect = onSetNotificationBadgeStyle
                                        )
                                        if (!state.notificationServiceConnected) {
                                            Spacer(modifier = Modifier.height(8.dp))
                                            ActionPill(
                                                label = "Enable Notification Access →",
                                                onClick = onOpenNotificationAccess,
                                                modifier = Modifier.fillMaxWidth()
                                            )
                                        }
                                    }
                                }

                                // 4. Theme & Wallpaper
                                item {
                                    Column(modifier = Modifier.alpha(chromeAlpha)) {
                                        HorizontalDivider(thickness = 0.75.dp, color = palette.divider)
                                        Spacer(modifier = Modifier.height(14.dp))
                                        SectionLabel("THEME & CANVAS")
                                        Spacer(modifier = Modifier.height(8.dp))
                                        SegmentedRow(
                                            options = listOf(
                                                ThemeMode.AUTO_WALLPAPER to "Auto",
                                                ThemeMode.DARK to "Dark",
                                                ThemeMode.LIGHT to "Light"
                                            ),
                                            selected = prefs.themeMode,
                                            onSelect = onSetThemeMode
                                        )
                                        Spacer(modifier = Modifier.height(8.dp))
                                        SegmentedRow(
                                            options = listOf(
                                                true to "System Wallpaper",
                                                false to "Spine Studio"
                                            ),
                                            selected = prefs.useSystemWallpaper,
                                            onSelect = onSetUseSystemWallpaper
                                        )
                                        if (prefs.homeLayout == HomeLayout.SPINE_RAIL) {
                                            Spacer(modifier = Modifier.height(8.dp))
                                            SegmentedRow(
                                                options = listOf(
                                                    RailSide.RIGHT to "Right Edge",
                                                    RailSide.LEFT to "Left Edge"
                                                ),
                                                selected = prefs.railSide,
                                                onSelect = onSetRailSide
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(6.dp))
                                        ToggleRow(
                                            title = "Hide Android Status Bar",
                                            subtitle = "Ultra-clean edge-to-edge canvas",
                                            checked = prefs.hideStatusBar,
                                            onCheckedChange = onSetHideStatusBar
                                        )
                                    }
                                }

                                // 5. 1-Tap Studio Mood Presets
                                item {
                                    Column(modifier = Modifier.alpha(chromeAlpha)) {
                                        HorizontalDivider(thickness = 0.75.dp, color = palette.divider)
                                        Spacer(modifier = Modifier.height(14.dp))
                                        SectionLabel("1-TAP STUDIO PRESETS")
                                        Spacer(modifier = Modifier.height(8.dp))
                                        val presetRows = StudioMoodPreset.entries.chunked(2)
                                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                            presetRows.forEach { rowPresets ->
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                ) {
                                                    rowPresets.forEach { preset ->
                                                        val isActive = prefs.themeMode == preset.themeMode &&
                                                            prefs.iconShapeStyle == preset.iconShapeStyle &&
                                                            prefs.iconColorStyle == preset.iconColorStyle
                                                        val chipShape = RoundedCornerShape(16.dp)
                                                        Column(
                                                            modifier = Modifier
                                                                .weight(1f)
                                                                .clip(chipShape)
                                                                .background(if (isActive) palette.scrubberActiveBg else palette.glassSurface)
                                                                .border(
                                                                    width = 1.dp,
                                                                    color = if (isActive) palette.scrubberActiveBg else palette.glassBorder,
                                                                    shape = chipShape
                                                                )
                                                                .clickable { onApplyMoodPreset(preset) }
                                                                .padding(horizontal = 12.dp, vertical = 10.dp)
                                                        ) {
                                                            Text(
                                                                text = preset.title,
                                                                color = if (isActive) palette.scrubberActiveInk else palette.ink,
                                                                fontSize = 12.sp,
                                                                fontWeight = FontWeight.SemiBold,
                                                                maxLines = 1,
                                                                overflow = TextOverflow.Ellipsis
                                                            )
                                                            Spacer(modifier = Modifier.height(2.dp))
                                                            Text(
                                                                text = preset.subtitle,
                                                                color = if (isActive) palette.scrubberActiveInk.copy(alpha = 0.78f) else palette.inkMuted,
                                                                fontSize = 10.sp,
                                                                maxLines = 1,
                                                                overflow = TextOverflow.Ellipsis
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            SettingsTab.STYLE -> {
                                // 1. Live Icon Shapes & Color Studio
                                item {
                                    Column(modifier = Modifier.alpha(chromeAlpha)) {
                                        SectionLabel("ICON SHAPE & COLOR")
                                        Spacer(modifier = Modifier.height(10.dp))

                                        val previewApps = state.activeDeckApps.take(5)
                                        if (previewApps.isNotEmpty()) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clip(RoundedCornerShape(18.dp))
                                                    .background(palette.glassSurface)
                                                    .border(0.75.dp, palette.glassBorder, RoundedCornerShape(18.dp))
                                                    .padding(horizontal = 12.dp, vertical = 12.dp),
                                                horizontalArrangement = Arrangement.SpaceEvenly,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                previewApps.forEachIndexed { idx, app ->
                                                    MonochromeGlassIcon(
                                                        app = app,
                                                        iconCache = iconCache,
                                                        size = 44.dp,
                                                        cornerRadius = 13.dp,
                                                        shapeStyle = prefs.iconShapeStyle,
                                                        colorStyle = prefs.iconColorStyle,
                                                        renderStyle = prefs.iconRenderStyle,
                                                        iconPackPackage = prefs.iconPackPackage,
                                                        useBespokeVectors = prefs.useBespokeVectors,
                                                        hasUnreadDot = idx == 0,
                                                        unreadCount = if (idx == 0) 3 else 0,
                                                        badgeStyle = prefs.notificationBadgeStyle,
                                                        railSide = prefs.railSide,
                                                        onClick = {}
                                                    )
                                                }
                                            }
                                            Spacer(modifier = Modifier.height(10.dp))
                                        }

                                        SegmentedRow(
                                            options = listOf(
                                                IconShapeStyle.SCULPTED_LEAF to "Leaf",
                                                IconShapeStyle.CHAMFERED to "Chamfer",
                                                IconShapeStyle.SOFT_HEX to "Soft Hex",
                                                IconShapeStyle.SQUIRCLE to "Squircle"
                                            ),
                                            selected = prefs.iconShapeStyle,
                                            onSelect = onSetIconShapeStyle
                                        )
                                        Spacer(modifier = Modifier.height(8.dp))
                                        SegmentedRow(
                                            options = listOf(
                                                IconColorStyle.STAINED_GLASS to "Stained",
                                                IconColorStyle.JEWEL_RIM to "Jewel",
                                                IconColorStyle.VIVID_DUOTONE to "Duotone",
                                                IconColorStyle.MONOCHROME to "Mono",
                                                IconColorStyle.ORIGINAL_COLOR to "Original"
                                            ),
                                            selected = prefs.iconColorStyle,
                                            onSelect = onSetIconColorStyle
                                        )
                                        Spacer(modifier = Modifier.height(8.dp))
                                        ToggleRow(
                                            title = "Show App Names Under Icons",
                                            subtitle = "Clean labels tucked neatly below each icon",
                                            checked = prefs.showAppLabels,
                                            onCheckedChange = onSetShowAppLabels
                                        )
                                        ToggleRow(
                                            title = "Bespoke Crisp Vector Glyphs",
                                            subtitle = "Sharp line-art vectors for 45+ popular apps",
                                            checked = prefs.useBespokeVectors,
                                            onCheckedChange = onSetUseBespokeVectors
                                        )
                                    }
                                }

                                // 2. Live-Preview Ergonomics Sliders
                                item {
                                    Column {
                                        Column(modifier = Modifier.alpha(chromeAlpha)) {
                                            HorizontalDivider(thickness = 0.75.dp, color = palette.divider)
                                            Spacer(modifier = Modifier.height(14.dp))
                                            SectionLabel("SIZE & GLASS (HOLD SLIDER TO LIVE-PREVIEW)")
                                            Spacer(modifier = Modifier.height(8.dp))

                                            ToggleRow(
                                                title = "Wallpaper Legibility Vignette",
                                                subtitle = "Soft edge wash behind clock & icons on busy photos",
                                                checked = prefs.wallpaperVignette,
                                                onCheckedChange = onSetWallpaperVignette
                                            )
                                        }

                                        SliderRow(
                                            sliderKey = "glass",
                                            activeSliderKey = activeSliderKey,
                                            label = "Glass Frost & Contrast",
                                            valueText = "${(prefs.glassStrength * 100).roundToInt()}%",
                                            value = prefs.glassStrength,
                                            range = 0.2f..1.0f,
                                            onValueChange = onSetGlassStrength,
                                            onActiveChange = { active ->
                                                activeSliderKey = if (active) "glass" else if (activeSliderKey == "glass") null else activeSliderKey
                                            }
                                        )
                                        SliderRow(
                                            sliderKey = "icon_size",
                                            activeSliderKey = activeSliderKey,
                                            label = "Icon Size",
                                            valueText = "${prefs.iconSizeDp.roundToInt()} dp",
                                            value = prefs.iconSizeDp,
                                            range = 44f..64f,
                                            onValueChange = onSetIconSizeDp,
                                            onActiveChange = { active ->
                                                activeSliderKey = if (active) "icon_size" else if (activeSliderKey == "icon_size") null else activeSliderKey
                                            }
                                        )
                                        SliderRow(
                                            sliderKey = "clock_size",
                                            activeSliderKey = activeSliderKey,
                                            label = "Clock Size",
                                            valueText = "${prefs.clockSizeSp.roundToInt()} sp",
                                            value = prefs.clockSizeSp,
                                            range = 46f..80f,
                                            onValueChange = onSetClockSizeSp,
                                            onActiveChange = { active ->
                                                activeSliderKey = if (active) "clock_size" else if (activeSliderKey == "clock_size") null else activeSliderKey
                                            }
                                        )
                                        if (prefs.homeLayout == HomeLayout.SPINE_RAIL) {
                                            SliderRow(
                                                sliderKey = "rail_height",
                                                activeSliderKey = activeSliderKey,
                                                label = "Rail Height (Bottom Offset)",
                                                valueText = "${prefs.railBottomOffsetDp.roundToInt()} dp",
                                                value = prefs.railBottomOffsetDp,
                                                range = 12f..150f,
                                                onValueChange = onSetRailBottomOffsetDp,
                                                onActiveChange = { active ->
                                                    activeSliderKey = if (active) "rail_height" else if (activeSliderKey == "rail_height") null else activeSliderKey
                                                }
                                            )
                                            SliderRow(
                                                sliderKey = "widget_height",
                                                activeSliderKey = activeSliderKey,
                                                label = "Android Widget Card Height",
                                                valueText = "${prefs.canvasWidgetHeightDp.roundToInt()} dp",
                                                value = prefs.canvasWidgetHeightDp,
                                                range = 110f..260f,
                                                onValueChange = onSetCanvasWidgetHeightDp,
                                                onActiveChange = { active ->
                                                    activeSliderKey = if (active) "widget_height" else if (activeSliderKey == "widget_height") null else activeSliderKey
                                                }
                                            )
                                        }
                                    }
                                }

                                // 3. Glyph Engine & Third-Party Icon Packs
                                item {
                                    Column(modifier = Modifier.alpha(chromeAlpha)) {
                                        HorizontalDivider(thickness = 0.75.dp, color = palette.divider)
                                        Spacer(modifier = Modifier.height(14.dp))
                                        SectionLabel("GLYPH ENGINE & ICON PACKS")
                                        Spacer(modifier = Modifier.height(8.dp))
                                        SegmentedRow(
                                            options = listOf(
                                                IconRenderStyle.PURE_SILHOUETTE to "Pure Silhouette",
                                                IconRenderStyle.SOFT_MONOCHROME to "Soft Monochrome"
                                            ),
                                            selected = prefs.iconRenderStyle,
                                            onSelect = onSetIconRenderStyle
                                        )

                                        Spacer(modifier = Modifier.height(10.dp))
                                        Text(
                                            text = if (state.installedIconPacks.isEmpty())
                                                "Icon Pack: Built-in (install Whicons, Lines, or Reev to select here)"
                                            else
                                                "Installed Icon Packs:",
                                            color = palette.inkMuted,
                                            fontSize = 11.sp
                                        )
                                        if (state.installedIconPacks.isNotEmpty()) {
                                            Spacer(modifier = Modifier.height(6.dp))
                                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                                ActionPill(
                                                    label = if (prefs.iconPackPackage == null) "Spine Built-In Monochrome ✓" else "Spine Built-In Monochrome",
                                                    onClick = { onSetIconPack(null) },
                                                    modifier = Modifier.fillMaxWidth()
                                                )
                                                state.installedIconPacks.forEach { pack ->
                                                    val selected = prefs.iconPackPackage == pack.packageName
                                                    ActionPill(
                                                        label = if (selected) "${pack.label} ✓" else pack.label,
                                                        onClick = { onSetIconPack(pack.packageName) },
                                                        modifier = Modifier.fillMaxWidth()
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            SettingsTab.TOOLS -> {
                                // 1. App Drawer Mode
                                item {
                                    Column(modifier = Modifier.alpha(chromeAlpha)) {
                                        SectionLabel("APP DRAWER STYLE")
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = "Tap the center hub or swipe up to open your drawer.",
                                            color = palette.inkMuted,
                                            fontSize = 11.sp
                                        )
                                        Spacer(modifier = Modifier.height(8.dp))
                                        SegmentedRow(
                                            options = listOf(
                                                com.spinelauncher.data.DrawerMode.T9_DIAL to "T9 Quick-Dial",
                                                com.spinelauncher.data.DrawerMode.AZ_LIST to "A–Z Browse"
                                            ),
                                            selected = prefs.drawerMode,
                                            onSelect = onSetDrawerMode
                                        )
                                    }
                                }

                                // 2. Quick Actions Strip
                                item {
                                    Column(modifier = Modifier.alpha(chromeAlpha)) {
                                        HorizontalDivider(thickness = 0.75.dp, color = palette.divider)
                                        Spacer(modifier = Modifier.height(14.dp))
                                        SectionLabel("QUICK ACTIONS BAR")
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = "Tap to toggle shortcuts in the bottom scrollable pill bar.",
                                            color = palette.inkMuted,
                                            fontSize = 11.sp
                                        )
                                        Spacer(modifier = Modifier.height(8.dp))
                                        val rowsOfActions = QuickActionType.entries.chunked(4)
                                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                            rowsOfActions.forEach { rowItems ->
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                ) {
                                                    rowItems.forEach { action ->
                                                        val enabled = action in prefs.enabledQuickActions
                                                        val chipShape = RoundedCornerShape(12.dp)
                                                        Box(
                                                            modifier = Modifier
                                                                .weight(1f)
                                                                .clip(chipShape)
                                                                .background(if (enabled) palette.scrubberActiveBg else palette.glassSurface)
                                                                .border(
                                                                    width = 1.dp,
                                                                    color = if (enabled) palette.scrubberActiveBg else palette.glassBorder,
                                                                    shape = chipShape
                                                                )
                                                                .clickable { onToggleQuickAction(action) }
                                                                .padding(vertical = 8.dp),
                                                            contentAlignment = Alignment.Center
                                                        ) {
                                                            Text(
                                                                text = action.label,
                                                                color = if (enabled) palette.scrubberActiveInk else palette.ink,
                                                                fontSize = 11.sp,
                                                                fontWeight = if (enabled) FontWeight.SemiBold else FontWeight.Normal,
                                                                maxLines = 1
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }

                                // 3. Gestures & Smart Auto-Decks
                                item {
                                    Column(modifier = Modifier.alpha(chromeAlpha)) {
                                        HorizontalDivider(thickness = 0.75.dp, color = palette.divider)
                                        Spacer(modifier = Modifier.height(14.dp))
                                        SectionLabel("GESTURES & SMART MODES")
                                        Spacer(modifier = Modifier.height(8.dp))
                                        ToggleRow(
                                            title = "Smart Auto-Decks",
                                            subtitle = "Work weekdays 9–5, Chill at night or on Bluetooth audio",
                                            checked = prefs.smartAutoDecks,
                                            onCheckedChange = onSetSmartAutoDecks
                                        )
                                        ToggleRow(
                                            title = "Swipe Right → Google Discover",
                                            subtitle = "Pull from the left edge to open your Google Feed",
                                            checked = prefs.swipeRightForGoogleFeed,
                                            onCheckedChange = onSetSwipeRightForGoogleFeed
                                        )
                                        ToggleRow(
                                            title = "Swipe Down → Notification Shade",
                                            subtitle = "Pull shade from anywhere on empty home canvas",
                                            checked = prefs.swipeDownForShade,
                                            onCheckedChange = onSetSwipeDownForShade
                                        )
                                        ToggleRow(
                                            title = "Double-Tap → Lock Screen",
                                            subtitle = if (state.accessibilityConnected)
                                                "Accessibility active ✓"
                                            else
                                                "Requires Spine Accessibility service in System tab",
                                            checked = prefs.doubleTapToSleep,
                                            onCheckedChange = onSetDoubleTapToSleep
                                        )
                                    }
                                }

                                // 4. Mindful Pause, Hidden Apps & Rail Anchors
                                item {
                                    Column(modifier = Modifier.alpha(chromeAlpha)) {
                                        HorizontalDivider(thickness = 0.75.dp, color = palette.divider)
                                        Spacer(modifier = Modifier.height(14.dp))
                                        SectionLabel("MINDFULNESS & APP VISIBILITY")
                                        Spacer(modifier = Modifier.height(8.dp))
                                        ActionPill(
                                            label = "Mindful \"Breathe Pause\" Apps (${prefs.mindfulAppIds.size})",
                                            onClick = { onManageMindfulApps(true) },
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                        Spacer(modifier = Modifier.height(8.dp))
                                        ActionPill(
                                            label = "Manage Hidden Apps (${prefs.hiddenAppIds.size})",
                                            onClick = { onManageHiddenApps(true) },
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                        if (prefs.homeLayout == HomeLayout.SPINE_RAIL) {
                                            Spacer(modifier = Modifier.height(8.dp))
                                            ActionPill(
                                                label = "Pinned Anchor Slots (${prefs.pinnedAnchorIds.size}/2 locked across decks)",
                                                onClick = { onManageAnchors(true) },
                                                modifier = Modifier.fillMaxWidth()
                                            )
                                        }
                                    }
                                }

                                // 5. Live Weather
                                item {
                                    Column(modifier = Modifier.alpha(chromeAlpha)) {
                                        HorizontalDivider(thickness = 0.75.dp, color = palette.divider)
                                        Spacer(modifier = Modifier.height(14.dp))
                                        SectionLabel("LIVE WEATHER (OPEN-METEO)")
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            val inputShape = RoundedCornerShape(14.dp)
                                            Box(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .clip(inputShape)
                                                    .background(palette.glassSurface)
                                                    .border(1.dp, palette.glassBorder, inputShape)
                                                    .padding(horizontal = 12.dp, vertical = 10.dp)
                                            ) {
                                                if (cityInput.isEmpty()) {
                                                    Text(
                                                        text = "City (e.g. Seattle) or blank for GPS",
                                                        color = palette.inkMuted,
                                                        fontSize = 12.sp
                                                    )
                                                }
                                                BasicTextField(
                                                    value = cityInput,
                                                    onValueChange = { cityInput = it },
                                                    singleLine = true,
                                                    textStyle = TextStyle(color = palette.ink, fontSize = 13.sp),
                                                    cursorBrush = SolidColor(palette.ink),
                                                    modifier = Modifier.fillMaxWidth()
                                                )
                                            }
                                            ActionPill(
                                                label = "Save",
                                                onClick = { onSetWeatherCity(cityInput) }
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(8.dp))
                                        SegmentedRow(
                                            options = listOf(
                                                TempUnit.FAHRENHEIT to "°F Fahrenheit",
                                                TempUnit.CELSIUS to "°C Celsius"
                                            ),
                                            selected = prefs.tempUnit,
                                            onSelect = onSetTempUnit
                                        )
                                        Spacer(modifier = Modifier.height(8.dp))
                                        ActionPill(
                                            label = "Use Coarse Location for Local Weather",
                                            onClick = onRequestLocationPermission,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }
                                }

                                // 6. Classic Spine Rail Info Card & Widget (when using Spine Rail)
                                if (prefs.homeLayout == HomeLayout.SPINE_RAIL) {
                                    item {
                                        Column(modifier = Modifier.alpha(chromeAlpha)) {
                                            HorizontalDivider(thickness = 0.75.dp, color = palette.divider)
                                            Spacer(modifier = Modifier.height(14.dp))
                                            SectionLabel("SPINE RAIL BOTTOM CARD & WIDGET")
                                            Spacer(modifier = Modifier.height(8.dp))
                                            SegmentedRow(
                                                options = listOf(
                                                    CanvasMode.TIMELINE to "Timeline",
                                                    CanvasMode.MEDIA to "Media",
                                                    CanvasMode.FOCUS to "Focus",
                                                    CanvasMode.WEATHER to "Weather",
                                                    CanvasMode.WIDGET to "Widget"
                                                ),
                                                selected = prefs.canvasMode,
                                                onSelect = onSetCanvasMode
                                            )
                                            Spacer(modifier = Modifier.height(8.dp))
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                ActionPill(
                                                    label = if (prefs.canvasWidgetId > 0) "Swap Android Widget" else "Pick Android Widget",
                                                    onClick = onPickWidget,
                                                    modifier = Modifier.weight(1f)
                                                )
                                                if (prefs.canvasWidgetId > 0) {
                                                    ActionPill(
                                                        label = "Remove",
                                                        onClick = onClearWidget
                                                    )
                                                }
                                            }
                                            Spacer(modifier = Modifier.height(6.dp))
                                            ActionPill(
                                                label = if (prefs.canvasMode == CanvasMode.CLEAN) "Hide Info Card (Active ✓)" else "Hide Info Card (Clean Canvas)",
                                                onClick = {
                                                    onSetCanvasMode(if (prefs.canvasMode == CanvasMode.CLEAN) CanvasMode.TIMELINE else CanvasMode.CLEAN)
                                                },
                                                modifier = Modifier.fillMaxWidth()
                                            )
                                        }
                                    }
                                }
                            }

                            SettingsTab.SYSTEM -> {
                                // 1. Backup & Restore
                                item {
                                    Column(modifier = Modifier.alpha(chromeAlpha)) {
                                        SectionLabel("BACKUP & RESTORE")
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            ActionPill(
                                                label = "Export JSON",
                                                onClick = onExportBackup,
                                                modifier = Modifier.weight(1f)
                                            )
                                            ActionPill(
                                                label = "Import JSON",
                                                onClick = onImportBackup,
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(8.dp))
                                        ActionPill(
                                            label = "Replay 3-Step Welcome Tour",
                                            onClick = onReplayOnboarding,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }
                                }

                                // 2. Permissions & 100% On-Device Privacy
                                item {
                                    Column(modifier = Modifier.alpha(chromeAlpha)) {
                                        HorizontalDivider(thickness = 0.75.dp, color = palette.divider)
                                        Spacer(modifier = Modifier.height(14.dp))
                                        SectionLabel("PRIVACY, PERMISSIONS & DEFAULT HOME")
                                        Spacer(modifier = Modifier.height(8.dp))

                                        val privacyShape = RoundedCornerShape(14.dp)
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(privacyShape)
                                                .background(palette.glassSurface)
                                                .border(0.75.dp, palette.glassBorder, privacyShape)
                                                .padding(horizontal = 12.dp, vertical = 10.dp)
                                        ) {
                                            Text(
                                                text = "100% On-Device Privacy",
                                                color = palette.ink,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Text(
                                                text = "Every permission below is optional and stays strictly on your phone. Spine has zero ads, zero analytics, and never uploads personal data.",
                                                color = palette.inkMuted,
                                                fontSize = 11.sp,
                                                lineHeight = 15.sp
                                            )
                                        }

                                        Spacer(modifier = Modifier.height(10.dp))
                                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                            PermissionActionCard(
                                                title = if (state.notificationServiceConnected)
                                                    "Alert Digest, Badges & Media: Active ✓"
                                                else
                                                    "Enable Alert Digest, Badges & Media",
                                                subtitle = "Reads active notifications locally for counts, dots, inline replies & Now Playing.",
                                                onClick = onOpenNotificationAccess
                                            )
                                            PermissionActionCard(
                                                title = if (state.usageAccessConnected)
                                                    "Mindful Screen-Time Pulse: Active ✓"
                                                else
                                                    "Enable Usage Access (Screen-Time Pulse)",
                                                subtitle = "Counts today's opens & minutes locally for Mindful Pause apps.",
                                                onClick = onOpenUsageAccessSettings
                                            )
                                            PermissionActionCard(
                                                title = if (state.accessibilityConnected)
                                                    "Double-Tap Lock Accessibility: Active ✓"
                                                else
                                                    "Enable Double-Tap Lock (Accessibility)",
                                                subtitle = "Only locks screen & pulls shade on gesture — never reads screen content.",
                                                onClick = onOpenAccessibilitySettings
                                            )
                                            PermissionActionCard(
                                                title = "Enable Calendar Glance Permission",
                                                subtitle = "Displays your next upcoming event in the Home header & Timeline.",
                                                onClick = onRequestCalendarPermission
                                            )
                                            PermissionActionCard(
                                                title = "Enable Contacts in Universal Search",
                                                subtitle = "Lets you Call or Text contacts directly from swipe-up Search.",
                                                onClick = onRequestContactsPermission
                                            )
                                            PermissionActionCard(
                                                title = "Set Spine as Default Home Launcher",
                                                subtitle = "Makes the Home gesture return smoothly to Spine every time.",
                                                onClick = onOpenDefaultLauncher
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PermissionActionCard(
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    val palette = LocalSpinePalette.current
    val shape = RoundedCornerShape(14.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(palette.glassSurface)
            .border(1.dp, palette.glassBorder, shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 10.dp)
    ) {
        Text(
            text = title,
            color = palette.ink,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = subtitle,
            color = palette.inkMuted,
            fontSize = 10.5.sp,
            lineHeight = 14.sp
        )
    }
}

@Composable
private fun SectionLabel(text: String) {
    val palette = LocalSpinePalette.current
    Text(
        text = text,
        color = palette.inkMuted,
        fontSize = 11.sp,
        letterSpacing = 1.6.sp,
        fontWeight = FontWeight.Medium
    )
}

@Composable
private fun ToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val palette = LocalSpinePalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, color = palette.ink, fontSize = 13.sp, fontWeight = FontWeight.Medium)
            Text(text = subtitle, color = palette.inkMuted, fontSize = 11.sp)
        }
        Spacer(modifier = Modifier.width(8.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = palette.scrubberActiveInk,
                checkedTrackColor = palette.scrubberActiveBg,
                uncheckedThumbColor = palette.inkMuted,
                uncheckedTrackColor = palette.glassSurface
            )
        )
    }
}

@Composable
private fun SliderRow(
    sliderKey: String,
    activeSliderKey: String?,
    label: String,
    valueText: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit,
    onActiveChange: (Boolean) -> Unit
) {
    val palette = LocalSpinePalette.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val isDragged by interactionSource.collectIsDraggedAsState()
    val isInteracting = isPressed || isDragged

    LaunchedEffect(isInteracting) {
        onActiveChange(isInteracting)
    }

    val isThisActive = activeSliderKey == sliderKey
    val otherActive = activeSliderKey != null && !isThisActive
    val rowAlpha by animateFloatAsState(
        targetValue = if (otherActive) 0f else 1f,
        animationSpec = tween(140),
        label = "sliderRowAlpha"
    )
    val pillShape = RoundedCornerShape(18.dp)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .alpha(rowAlpha)
            .padding(top = 6.dp)
            .then(
                if (isThisActive) {
                    Modifier
                        .clip(pillShape)
                        .background(palette.glassCard.copy(alpha = 0.78f))
                        .border(1.dp, palette.glassBorder, pillShape)
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                } else {
                    Modifier
                }
            )
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = label, color = palette.ink, fontSize = 12.sp, fontWeight = if (isThisActive) FontWeight.Medium else FontWeight.Normal)
            Text(text = valueText, color = if (isThisActive) palette.ink else palette.inkMuted, fontSize = 12.sp)
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            onValueChangeFinished = { onActiveChange(false) },
            valueRange = range,
            interactionSource = interactionSource,
            colors = SliderDefaults.colors(
                thumbColor = palette.ink,
                activeTrackColor = palette.ink,
                inactiveTrackColor = palette.inkFaint
            )
        )
    }
}

@Composable
private fun <T> SegmentedRow(
    options: List<Pair<T, String>>,
    selected: T,
    onSelect: (T) -> Unit
) {
    val palette = LocalSpinePalette.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        options.forEach { (value, label) ->
            val isSelected = value == selected
            val shape = RoundedCornerShape(14.dp)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(shape)
                    .background(if (isSelected) palette.scrubberActiveBg else palette.glassSurface)
                    .border(
                        width = 1.dp,
                        color = if (isSelected) palette.scrubberActiveBg else palette.glassBorder,
                        shape = shape
                    )
                    .clickable { onSelect(value) }
                    .padding(vertical = 10.dp, horizontal = 2.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = label,
                    color = if (isSelected) palette.scrubberActiveInk else palette.ink,
                    fontSize = 11.5.sp,
                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun ActionPill(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalSpinePalette.current
    val shape = RoundedCornerShape(14.dp)
    Box(
        modifier = modifier
            .clip(shape)
            .background(palette.glassSurface)
            .border(1.dp, palette.glassBorder, shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 11.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = palette.ink,
            fontSize = 12.sp,
            fontWeight = FontWeight.Normal,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
