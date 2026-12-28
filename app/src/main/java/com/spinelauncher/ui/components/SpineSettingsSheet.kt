package com.spinelauncher.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsDraggedAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material.icons.outlined.ArrowDownward
import androidx.compose.material.icons.outlined.ArrowUpward
import androidx.compose.material.icons.outlined.BugReport
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.HourglassBottom
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Smartphone
import androidx.compose.material.icons.outlined.TouchApp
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
import androidx.compose.ui.platform.LocalContext
import android.content.Intent
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.spinelauncher.LauncherUiState
import com.spinelauncher.data.AppProfileType
import com.spinelauncher.data.CanvasMode
import com.spinelauncher.data.DeckResolver
import com.spinelauncher.data.DrawerMode
import com.spinelauncher.data.GitHubReleaseInfo
import com.spinelauncher.data.HomeLayout
import com.spinelauncher.data.IconColorStyle
import com.spinelauncher.data.IconRenderStyle
import com.spinelauncher.data.IconShapeStyle
import com.spinelauncher.data.MonochromeIconCache
import com.spinelauncher.data.NotificationBadgeStyle
import com.spinelauncher.service.SpineNotificationService
import com.spinelauncher.data.QuickActionType
import com.spinelauncher.data.RailSide
import com.spinelauncher.data.SettingsCategory
import com.spinelauncher.data.SettingsQuickAction
import com.spinelauncher.data.SettingsSearchEntry
import com.spinelauncher.data.SettingsSearchIndex
import com.spinelauncher.data.StudioMoodPreset
import com.spinelauncher.data.StudioWallpaper
import com.spinelauncher.data.StudioWallpaperTarget
import com.spinelauncher.data.TempUnit
import com.spinelauncher.data.ThemeMode
import com.spinelauncher.data.UpdateCheckResult
import com.spinelauncher.ui.theme.LocalSpinePalette
import com.spinelauncher.ui.theme.SpineArchitecturalBackdrop
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

private fun categoryIcon(category: SettingsCategory): ImageVector = when (category) {
    SettingsCategory.HOME_DECKS -> Icons.Outlined.Home
    SettingsCategory.APPEARANCE -> Icons.Outlined.Palette
    SettingsCategory.ICONS_SIZES -> Icons.Outlined.Apps
    SettingsCategory.DRAWER_PRIVACY -> Icons.Outlined.VisibilityOff
    SettingsCategory.GESTURES_WEATHER -> Icons.Outlined.TouchApp
    SettingsCategory.SYSTEM_UPDATES -> Icons.Outlined.Settings
}

@androidx.compose.runtime.Immutable
class SpineSettingsCallbacks(
    val onLivePreviewChange: (Boolean) -> Unit,
    val onApplyMoodPreset: (StudioMoodPreset) -> Unit,
    val onSetHomeLayout: (HomeLayout) -> Unit,
    val onSetHaloRingEnabled: (Boolean) -> Unit,
    val onSetChargingAnimationEnabled: (Boolean) -> Unit,
    val onSetNotificationBadgeStyle: (NotificationBadgeStyle) -> Unit,
    val onSetThemeMode: (ThemeMode) -> Unit,
    val onSetRailSide: (RailSide) -> Unit,
    val onSetDrawerMode: (com.spinelauncher.data.DrawerMode) -> Unit,
    val onSetUseSystemWallpaper: (Boolean) -> Unit,
    val onSetStudioWallpaper: (StudioWallpaper) -> Unit,
    val onSetAutoDayNightWallpaperPair: (Boolean) -> Unit,
    val onSetLightStudioWallpaper: (StudioWallpaper) -> Unit,
    val onSetDarkStudioWallpaper: (StudioWallpaper) -> Unit,
    val onPickDayPhoto: () -> Unit,
    val onPickNightPhoto: () -> Unit,
    val onApplyStudioWallpaperTo: (StudioWallpaperTarget) -> Unit,
    val onSetMaterialYouEnabled: (Boolean) -> Unit,
    val onOpenSystemWallpaperPicker: () -> Unit,
    val onSetHideStatusBar: (Boolean) -> Unit,
    val onSetHideDeckBar: (Boolean) -> Unit,
    val onSetShowOtherDeckAlerts: (Boolean) -> Unit,
    val onSetCanvasMode: (CanvasMode) -> Unit,
    val onSetExpressiveWidget: (com.spinelauncher.data.ExpressiveHomeWidget) -> Unit,
    val onSetCanvasWidgetHeightDp: (Float) -> Unit,
    val onPickWidget: () -> Unit,
    val onClearWidget: () -> Unit,
    val onToggleQuickAction: (QuickActionType) -> Unit,
    val onSetIconShapeStyle: (IconShapeStyle) -> Unit,
    val onSetIconColorStyle: (IconColorStyle) -> Unit,
    val onSetIconRenderStyle: (IconRenderStyle) -> Unit,
    val onSetIconPack: (String?) -> Unit,
    val onSetUseBespokeVectors: (Boolean) -> Unit,
    val onSetShowAppLabels: (Boolean) -> Unit,
    val onSetIconSizeDp: (Float) -> Unit,
    val onSetRailBottomOffsetDp: (Float) -> Unit,
    val onSetClockSizeSp: (Float) -> Unit,
    val onSetGlassStrength: (Float) -> Unit,
    val onSetWallpaperVignette: (Boolean) -> Unit,
    val onSetSmartAutoDecks: (Boolean) -> Unit,
    val onSetSmartAutoDecksUseBluetooth: (Boolean) -> Unit,
    val onSetDoubleTapToSleep: (Boolean) -> Unit,
    val onSetSwipeDownForShade: (Boolean) -> Unit,
    val onSetSwipeRightForGoogleFeed: (Boolean) -> Unit,
    val onSetWeatherCity: (String) -> Unit,
    val onSetTempUnit: (TempUnit) -> Unit,
    val onEditDeck: (Int?) -> Unit,
    val onRenameDeck: (String) -> Unit,
    val onToggleAppInDeck: (Int, String) -> Unit,
    val onMoveAppInDeck: (Int, String, Int) -> Unit,
    val onEditSubTray: (String?) -> Unit,
    val onToggleAppInSubTray: (String, String) -> Unit,
    val onResetSubTray: (String) -> Unit,
    val onRenameApp: (String?) -> Unit,
    val onManageAnchors: (Boolean) -> Unit,
    val onTogglePinnedAnchor: (String) -> Unit,
    val onClearPinnedAnchors: () -> Unit,
    val onManageMindfulApps: (Boolean) -> Unit,
    val onToggleMindfulApp: (String) -> Unit,
    val onManageHiddenApps: (Boolean) -> Unit,
    val onToggleHiddenApp: (String) -> Unit,
    val onSetSeparateProfilesInDrawer: (Boolean) -> Unit,
    val onSetHideWorkProfile: (Boolean) -> Unit,
    val onSetHidePrivateSpace: (Boolean) -> Unit,
    val onSetHideOtherProfiles: (Boolean) -> Unit,
    val onToggleProfileQuietMode: (AppProfileType) -> Unit,
    val onExportBackup: () -> Unit,
    val onImportBackup: () -> Unit,
    val onReplayOnboarding: () -> Unit,
    val onSetAutoCheckUpdates: (Boolean) -> Unit,
    val onCheckForUpdates: () -> Unit,
    val onOpenUpdateDownload: (GitHubReleaseInfo) -> Unit,
    val onOpenFeedbackGitHub: () -> Unit,
    val onOpenNotificationAccess: () -> Unit,
    val onOpenAccessibilitySettings: () -> Unit,
    val onOpenUsageAccessSettings: () -> Unit,
    val onRequestCalendarPermission: () -> Unit,
    val onRequestContactsPermission: () -> Unit,
    val onRequestLocationPermission: () -> Unit,
    val onOpenDefaultLauncher: () -> Unit,
    val onPickPreferredMusicApp: () -> Unit,
    val onPickPreferredWeatherApp: () -> Unit,
    val onSetLivingAmbientPillEnabled: (Boolean) -> Unit = {},
    val onSetRadialEdgeWheelEnabled: (Boolean) -> Unit = {},
    val onSetRadialEdgeWheelSide: (RailSide) -> Unit = {},
    val onSetDepthClockEnabled: (Boolean) -> Unit = {},
    val onOpenShareSetup: () -> Unit = {},
    val onClose: () -> Unit
)

@Composable
fun SpineSettingsSheet(
    state: LauncherUiState,
    iconCache: MonochromeIconCache,
    callbacks: SpineSettingsCallbacks
) { with(callbacks) {

    val palette = LocalSpinePalette.current
    val prefs = state.prefs
    val editingIdx = state.editingDeckIndex
    val editingSubTrayId = state.editingSubTrayAppId
    var cityInput by remember(prefs.weatherCity) { mutableStateOf(prefs.weatherCity) }
    var activeSliderKey by remember { mutableStateOf<String?>(null) }
    var activeCategory by remember { mutableStateOf<SettingsCategory?>(null) }
    var settingsSearchQuery by remember { mutableStateOf("") }
    var pickerQuery by remember { mutableStateOf("") }

    LaunchedEffect(editingIdx, editingSubTrayId, state.managingAnchors, state.managingMindfulApps, state.managingHiddenApps) {
        pickerQuery = ""
    }
    LaunchedEffect(state.isSettingsOpen) {
        if (!state.isSettingsOpen) {
            activeCategory = null
            settingsSearchQuery = ""
        }
    }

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

    BackHandler(enabled = !isInSubPicker && (activeCategory != null || settingsSearchQuery.isNotEmpty())) {
        if (activeCategory != null) {
            activeCategory = null
        } else {
            settingsSearchQuery = ""
        }
    }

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
            // Sheet Header (Back arrow when inside a category or picker + Title + Close button)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .alpha(chromeAlpha),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                val showBackButton = isInSubPicker || activeCategory != null
                if (showBackButton) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(palette.glassSurface)
                            .border(0.75.dp, palette.glassBorder, CircleShape)
                            .clickable {
                                when {
                                    editingSubTrayId != null -> onEditSubTray(null)
                                    editingIdx != null -> onEditDeck(null)
                                    state.managingAnchors -> onManageAnchors(false)
                                    state.managingMindfulApps -> onManageMindfulApps(false)
                                    state.managingHiddenApps -> onManageHiddenApps(false)
                                    else -> activeCategory = null
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                            contentDescription = "Back",
                            tint = palette.ink,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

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
                    activeCategory != null -> activeCategory!!.title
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
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(palette.glassSurface)
                        .border(0.75.dp, palette.glassBorder, CircleShape)
                        .clickable {
                            when {
                                editingSubTrayId != null -> onEditSubTray(null)
                                editingIdx != null -> onEditDeck(null)
                                state.managingAnchors -> onManageAnchors(false)
                                state.managingMindfulApps -> onManageMindfulApps(false)
                                state.managingHiddenApps -> onManageHiddenApps(false)
                                else -> onClose()
                            }
                        },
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

            Spacer(modifier = Modifier.height(14.dp))

            when {
                isInSubPicker -> {
                    SpineSettingsAppPickerBranch(
                        state = state,
                        iconCache = iconCache,
                        editingSubTrayId = editingSubTrayId,
                        editingIdx = editingIdx,
                        pickerQuery = pickerQuery,
                        onPickerQueryChange = { pickerQuery = it },
                        onToggleAppInSubTray = onToggleAppInSubTray,
                        onResetSubTray = onResetSubTray,
                        onEditSubTray = onEditSubTray,
                        onToggleAppInDeck = onToggleAppInDeck,
                        onMoveAppInDeck = onMoveAppInDeck,
                        onRenameDeck = onRenameDeck,
                        onRenameApp = onRenameApp,
                        onTogglePinnedAnchor = onTogglePinnedAnchor,
                        onClearPinnedAnchors = onClearPinnedAnchors,
                        onToggleMindfulApp = onToggleMindfulApp,
                        onToggleHiddenApp = onToggleHiddenApp
                    )
                }

                // Main Settings: Category Hub + Instant Search + 6 Focused Sub-Pages
                else -> {
                    AnimatedContent(
                        targetState = activeCategory,
                        transitionSpec = { fadeIn(tween(150)) togetherWith fadeOut(tween(110)) },
                        label = "settingsCategoryNav",
                        modifier = Modifier.weight(1f)
                    ) { category ->
                        if (category == null) {
                            // CATEGORY HUB + INSTANT SEARCH
                            val searchResults = remember(settingsSearchQuery) {
                                SettingsSearchIndex.search(settingsSearchQuery)
                            }
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .alpha(chromeAlpha)
                            ) {
                                SettingsSearchBar(
                                    query = settingsSearchQuery,
                                    onQueryChange = { settingsSearchQuery = it }
                                )
                                Spacer(modifier = Modifier.height(12.dp))

                                LazyColumn(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(10.dp),
                                    contentPadding = PaddingValues(bottom = 8.dp)
                                ) {
                                    if (settingsSearchQuery.isNotBlank()) {
                                        if (searchResults.isEmpty()) {
                                            item(key = "search_empty") {
                                                val emptyShape = RoundedCornerShape(18.dp)
                                                Column(
                                                    horizontalAlignment = Alignment.CenterHorizontally,
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .clip(emptyShape)
                                                        .background(palette.glassSurface)
                                                        .border(0.8.dp, palette.glassBorder, emptyShape)
                                                        .padding(horizontal = 16.dp, vertical = 20.dp)
                                                ) {
                                                    Text(
                                                        text = "No settings matching \"${settingsSearchQuery.trim()}\"",
                                                        color = palette.ink,
                                                        fontSize = 13.5.sp,
                                                        fontWeight = FontWeight.Medium
                                                    )
                                                    Spacer(modifier = Modifier.height(8.dp))
                                                    ActionPill(
                                                        label = "Clear search",
                                                        onClick = { settingsSearchQuery = "" }
                                                    )
                                                }
                                            }
                                        } else {
                                            items(searchResults, key = { "sr_${it.id}" }) { entry ->
                                                SettingsSearchResultRow(
                                                    entry = entry,
                                                    onClick = {
                                                        settingsSearchQuery = ""
                                                        activeCategory = entry.category
                                                        when (entry.quickAction) {
                                                            SettingsQuickAction.MANAGE_HIDDEN_APPS -> onManageHiddenApps(true)
                                                            SettingsQuickAction.MANAGE_MINDFUL_APPS -> onManageMindfulApps(true)
                                                            SettingsQuickAction.MANAGE_ANCHORS -> {
                                                                if (prefs.homeLayout == HomeLayout.SPINE_RAIL) {
                                                                    onManageAnchors(true)
                                                                }
                                                            }
                                                            SettingsQuickAction.PICK_PREFERRED_MUSIC_APP -> onPickPreferredMusicApp()
                                                            SettingsQuickAction.PICK_PREFERRED_WEATHER_APP -> onPickPreferredWeatherApp()
                                                            SettingsQuickAction.OPEN_CATEGORY -> Unit
                                                        }
                                                    }
                                                )
                                            }
                                        }
                                    } else {
                                        // Update available banner right on the Hub when a new GitHub release exists
                                        val updateState = state.updateCheckResult
                                        if (updateState is UpdateCheckResult.UpdateAvailable) {
                                            item(key = "hub_update_banner") {
                                                val bannerShape = RoundedCornerShape(18.dp)
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .clip(bannerShape)
                                                        .background(palette.accentContainer)
                                                        .border(1.dp, palette.accent.copy(alpha = 0.55f), bannerShape)
                                                        .clickable { activeCategory = SettingsCategory.SYSTEM_UPDATES }
                                                        .padding(horizontal = 14.dp, vertical = 11.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Outlined.Download,
                                                        contentDescription = null,
                                                        tint = palette.onAccentContainer,
                                                        modifier = Modifier.size(18.dp)
                                                    )
                                                    Spacer(modifier = Modifier.width(10.dp))
                                                    Column(modifier = Modifier.weight(1f)) {
                                                        Text(
                                                            text = "Spine ${updateState.release.tagName} Available",
                                                            color = palette.onAccentContainer,
                                                            fontSize = 13.sp,
                                                            fontWeight = FontWeight.SemiBold
                                                        )
                                                        Text(
                                                            text = "Tap to review and install the update",
                                                            color = palette.onAccentContainer.copy(alpha = 0.82f),
                                                            fontSize = 11.sp
                                                        )
                                                    }
                                                    Icon(
                                                        imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                                                        contentDescription = null,
                                                        tint = palette.onAccentContainer,
                                                        modifier = Modifier.size(18.dp)
                                                    )
                                                }
                                            }
                                        }

                                        // 6 Clean Material 3 Expressive Category Cards with Live Summaries
                                        items(SettingsCategory.entries, key = { it.name }) { cat ->
                                            val liveSummary = when (cat) {
                                                SettingsCategory.HOME_DECKS -> {
                                                    val layoutLabel = when (prefs.homeLayout) {
                                                        HomeLayout.THUMB_ARC -> "Thumb Arc"
                                                        HomeLayout.NEBULA_CONSOLE -> "Nebula Console"
                                                        HomeLayout.CRESCENT_BAR -> "Crescent Bar"
                                                        HomeLayout.ORBIT_DIAL -> "Orbit Dial"
                                                        HomeLayout.SPINE_RAIL -> "Spine Rail"
                                                    }
                                                    val deckStatus = if (prefs.hideDeckBar) "Deck pills hidden" else "Daily · Work · Chill"
                                                    "$layoutLabel · $deckStatus"
                                                }
                                                SettingsCategory.APPEARANCE -> {
                                                    val modeLabel = when (prefs.themeMode) {
                                                        ThemeMode.AUTO_WALLPAPER -> "Auto"
                                                        ThemeMode.DARK -> "Dark"
                                                        ThemeMode.LIGHT -> "Light"
                                                    }
                                                    val wallLabel = if (prefs.useSystemWallpaper) "System Wallpaper" else prefs.studioWallpaper.title
                                                    val m3 = if (prefs.materialYouEnabled) " · Material You" else ""
                                                    "$modeLabel · $wallLabel$m3"
                                                }
                                                SettingsCategory.ICONS_SIZES -> {
                                                    val badgeLabel = when (prefs.notificationBadgeStyle) {
                                                        NotificationBadgeStyle.COUNT -> "Numbers"
                                                        NotificationBadgeStyle.DOT -> "Dots"
                                                        NotificationBadgeStyle.OFF -> "Badges off"
                                                    }
                                                    "${prefs.iconSizeDp.roundToInt()}dp · Clock ${((prefs.clockSizeSp / 60f) * 100f).roundToInt()}% · $badgeLabel"
                                                }
                                                SettingsCategory.DRAWER_PRIVACY -> {
                                                    val drawerLabel = if (prefs.drawerMode == DrawerMode.T9_DIAL) "T9 Dial" else "A–Z List"
                                                    "$drawerLabel · ${prefs.hiddenAppIds.size} hidden · ${prefs.mindfulAppIds.size} mindful"
                                                }
                                                SettingsCategory.GESTURES_WEATHER -> {
                                                    val activeGestures = listOf(
                                                        prefs.swipeRightForGoogleFeed,
                                                        prefs.swipeDownForShade,
                                                        prefs.doubleTapToSleep
                                                    ).count { it }
                                                    val unit = if (prefs.tempUnit == TempUnit.FAHRENHEIT) "°F" else "°C"
                                                    val city = prefs.weatherCity.ifBlank { "GPS" }
                                                    "$activeGestures gestures · $city ($unit)"
                                                }
                                                SettingsCategory.SYSTEM_UPDATES -> {
                                                    val homeTag = if (state.isDefaultHome) "Default Home ✓" else "Not default Home"
                                                    "v${state.appVersionName} · $homeTag"
                                                }
                                            }
                                            SettingsHubCategoryCard(
                                                title = cat.title,
                                                subtitle = liveSummary,
                                                icon = categoryIcon(cat),
                                                accentHighlight = cat == SettingsCategory.SYSTEM_UPDATES &&
                                                    state.updateCheckResult is UpdateCheckResult.UpdateAvailable,
                                                onClick = { activeCategory = cat }
                                            )
                                        }

                                        if (!state.isDefaultHome) {
                                            item(key = "hub_default_home_nudge") {
                                                Spacer(modifier = Modifier.height(2.dp))
                                                ActionPill(
                                                    label = "Set Spine as Default Home Launcher →",
                                                    onClick = onOpenDefaultLauncher,
                                                    modifier = Modifier.fillMaxWidth()
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        } else {
                            // FOCUSED CATEGORY SUB-PAGE
                            LazyColumn(
                                modifier = Modifier.fillMaxSize(),
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                                contentPadding = PaddingValues(bottom = 10.dp)
                            ) {
                                when (category) {
                                    SettingsCategory.HOME_DECKS -> {
                                        // 1. Home Layout
                                        item {
                                            SettingsGroupCard(
                                                title = "HOME LAYOUT",
                                                modifier = Modifier.alpha(chromeAlpha)
                                            ) {
                                                Text(
                                                    text = "Pick your spatial home style — Thumb Arc, Nebula Console, Crescent Bar, Orbit Dial, or Spine Rail.",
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
                                                Spacer(modifier = Modifier.height(6.dp))
                                                SegmentedRow(
                                                    options = listOf(
                                                        HomeLayout.NEBULA_CONSOLE to "Nebula Console",
                                                        HomeLayout.CRESCENT_BAR to "Crescent Bar"
                                                    ),
                                                    selected = prefs.homeLayout,
                                                    onSelect = onSetHomeLayout
                                                )
                                                Spacer(modifier = Modifier.height(6.dp))
                                                ToggleRow(
                                                    title = "Charging Animation",
                                                    subtitle = "Plays a charging animation matching your layout when you plug in",
                                                    checked = prefs.chargingAnimationEnabled,
                                                    onCheckedChange = onSetChargingAnimationEnabled
                                                )
                                                Spacer(modifier = Modifier.height(6.dp))
                                                val chargingContext = LocalContext.current
                                                ActionPill(
                                                    label = "Charging Screen Saver (Lock Screen)",
                                                    onClick = {
                                                        try {
                                                            chargingContext.startActivity(
                                                                Intent(android.provider.Settings.ACTION_DREAM_SETTINGS)
                                                                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                                            )
                                                        } catch (_: android.content.ActivityNotFoundException) {
                                                            android.widget.Toast.makeText(
                                                                chargingContext,
                                                                "Screen saver settings unavailable on this device",
                                                                android.widget.Toast.LENGTH_LONG
                                                            ).show()
                                                        }
                                                    },
                                                    modifier = Modifier.fillMaxWidth()
                                                )
                                                Text(
                                                    text = "Choose Spine Charging → While charging in Android settings to show it over the lock screen when plugged in.",
                                                    color = palette.inkMuted,
                                                    fontSize = 11.sp,
                                                    lineHeight = 14.sp,
                                                    modifier = Modifier.padding(top = 4.dp, bottom = 2.dp)
                                                )
                                                if (prefs.homeLayout != HomeLayout.SPINE_RAIL) {
                                                    Spacer(modifier = Modifier.height(6.dp))
                                                    ToggleRow(
                                                        title = "Living Halo Progress Ring",
                                                        subtitle = "Live arc for Battery, Timer, Music timeline & Weather temp/sky",
                                                        checked = prefs.haloRingEnabled,
                                                        onCheckedChange = onSetHaloRingEnabled
                                                    )
                                                }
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
                                                Spacer(modifier = Modifier.height(4.dp))
                                                ToggleRow(
                                                    title = "Hide Android Status Bar",
                                                    subtitle = "Ultra-clean edge-to-edge canvas",
                                                    checked = prefs.hideStatusBar,
                                                    onCheckedChange = onSetHideStatusBar
                                                )
                                                Spacer(modifier = Modifier.height(8.dp))
                                                ActionPill(
                                                    label = "Preferred Music App: ${state.preferredMusicApp?.label ?: "Not set (Tap to choose)"}",
                                                    onClick = onPickPreferredMusicApp,
                                                    modifier = Modifier.fillMaxWidth()
                                                )
                                                Spacer(modifier = Modifier.height(6.dp))
                                                ActionPill(
                                                    label = "Preferred Weather App: ${state.preferredWeatherAppLabel ?: "Not set (Tap to choose)"}",
                                                    onClick = onPickPreferredWeatherApp,
                                                    modifier = Modifier.fillMaxWidth()
                                                )
                                            }
                                        }

                                        item {
                                            EnhancementsSettingsCard(
                                                state = state,
                                                chromeAlpha = chromeAlpha,
                                                onSetLivingAmbientPillEnabled = onSetLivingAmbientPillEnabled,
                                                onSetRadialEdgeWheelEnabled = onSetRadialEdgeWheelEnabled,
                                                onSetRadialEdgeWheelSide = onSetRadialEdgeWheelSide,
                                                onSetDepthClockEnabled = onSetDepthClockEnabled
                                            )
                                        }

                                        // 2. Decks (Daily / Work / Chill)
                                        item {
                                            SettingsGroupCard(
                                                title = "DECKS (DAILY / WORK / CHILL)",
                                                modifier = Modifier.alpha(chromeAlpha)
                                            ) {
                                                Text(
                                                    text = "Choose the exact apps shown in each deck. Tip: long-press any deck pill on Home to jump straight here.",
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
                                                Spacer(modifier = Modifier.height(6.dp))
                                                ToggleRow(
                                                    title = "Hide Deck Pills on Home",
                                                    subtitle = "Hide the Daily · Work · Chill bar on all 3 views for a cleaner look — swipe the arc, hub, or rail to switch",
                                                    checked = prefs.hideDeckBar,
                                                    onCheckedChange = onSetHideDeckBar
                                                )
                                                ToggleRow(
                                                    title = "Other-Deck Notification Indicator",
                                                    subtitle = "Show a dot on inactive decks — or a swipe pill when deck pills are hidden — for unread notifications",
                                                    checked = prefs.showOtherDeckAlerts,
                                                    onCheckedChange = onSetShowOtherDeckAlerts
                                                )
                                                ToggleRow(
                                                    title = "Smart Auto-Decks",
                                                    subtitle = "Work weekdays 9–5, Chill late evening (respects manual switches)",
                                                    checked = prefs.smartAutoDecks,
                                                    onCheckedChange = onSetSmartAutoDecks
                                                )
                                                if (prefs.smartAutoDecks) {
                                                    ToggleRow(
                                                        title = "Bluetooth Audio → Chill",
                                                        subtitle = "Also switch to Chill when headphones/speakers connect",
                                                        checked = prefs.smartAutoDecksUseBluetooth,
                                                        onCheckedChange = onSetSmartAutoDecksUseBluetooth
                                                    )
                                                }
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

                                        // 3. Quick Actions
                                        item {
                                            SettingsGroupCard(
                                                title = "QUICK ACTIONS",
                                                modifier = Modifier.alpha(chromeAlpha)
                                            ) {
                                                Text(
                                                    text = if (prefs.homeLayout == HomeLayout.THUMB_ARC)
                                                        "Thumb Arc displays up to 4 circular buttons flanking the dome (2 left, 2 right). Currently ${prefs.enabledQuickActions.size} enabled."
                                                    else
                                                        "Tap to toggle shortcuts in the bottom scrollable pill bar.",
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
                                                                        .background(if (enabled) palette.accentContainer else palette.glassCard)
                                                                        .border(
                                                                            width = 1.dp,
                                                                            color = if (enabled) palette.accent.copy(alpha = 0.55f) else palette.glassBorder,
                                                                            shape = chipShape
                                                                        )
                                                                        .clickable { onToggleQuickAction(action) }
                                                                        .padding(vertical = 8.dp),
                                                                    contentAlignment = Alignment.Center
                                                                ) {
                                                                    Text(
                                                                        text = action.label,
                                                                        color = if (enabled) palette.onAccentContainer else palette.ink,
                                                                        fontSize = 11.sp,
                                                                        fontWeight = if (enabled) FontWeight.SemiBold else FontWeight.Normal,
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

                                        // 4. Material 3 Expressive Home Widgets & Optional Android Widget
                                        item {
                                            SettingsGroupCard(
                                                title = "HOME WIDGETS (M3 EXPRESSIVE & ANDROID)",
                                                modifier = Modifier.alpha(chromeAlpha)
                                            ) {
                                                if (prefs.homeLayout != HomeLayout.SPINE_RAIL) {
                                                    Text(
                                                        text = "Add a custom Material 3 Expressive widget to your home canvas, or pin any native Android widget.",
                                                        color = palette.inkMuted,
                                                        fontSize = 11.sp
                                                    )
                                                    Spacer(modifier = Modifier.height(8.dp))
                                                    val widgetRows = com.spinelauncher.data.ExpressiveHomeWidget.entries.chunked(2)
                                                    Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                                                        widgetRows.forEach { rowItems ->
                                                            Row(
                                                                modifier = Modifier.fillMaxWidth(),
                                                                horizontalArrangement = Arrangement.spacedBy(7.dp)
                                                            ) {
                                                                rowItems.forEach { w ->
                                                                    val isActive = prefs.expressiveWidget == w &&
                                                                        (w != com.spinelauncher.data.ExpressiveHomeWidget.NONE || prefs.canvasWidgetId <= 0)
                                                                    val wShape = RoundedCornerShape(16.dp)
                                                                    Column(
                                                                        modifier = Modifier
                                                                            .weight(1f)
                                                                            .clip(wShape)
                                                                            .background(if (isActive) palette.accentContainer else palette.glassSurface)
                                                                            .border(
                                                                                width = if (isActive) 1.3.dp else 0.9.dp,
                                                                                color = if (isActive) palette.accent else palette.glassBorder,
                                                                                shape = wShape
                                                                            )
                                                                            .clickable { onSetExpressiveWidget(w) }
                                                                            .padding(horizontal = 11.dp, vertical = 9.dp)
                                                                    ) {
                                                                        Text(
                                                                            text = w.title,
                                                                            color = if (isActive) palette.onAccentContainer else palette.ink,
                                                                            fontSize = 12.sp,
                                                                            fontWeight = if (isActive) FontWeight.SemiBold else FontWeight.Medium,
                                                                            maxLines = 1,
                                                                            overflow = TextOverflow.Ellipsis
                                                                        )
                                                                        Text(
                                                                            text = w.subtitle,
                                                                            color = if (isActive) palette.onAccentContainer.copy(alpha = 0.78f) else palette.inkMuted,
                                                                            fontSize = 10.sp,
                                                                            maxLines = 1,
                                                                            overflow = TextOverflow.Ellipsis
                                                                        )
                                                                    }
                                                                }
                                                                if (rowItems.size == 1) {
                                                                    Spacer(modifier = Modifier.weight(1f))
                                                                }
                                                            }
                                                        }
                                                    }
                                                } else {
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
                                                }
                                                if (prefs.homeLayout == HomeLayout.THUMB_ARC || prefs.homeLayout == HomeLayout.SPINE_RAIL) {
                                                    Spacer(modifier = Modifier.height(10.dp))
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
                                                }
                                                if (prefs.homeLayout == HomeLayout.SPINE_RAIL) {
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

                                    SettingsCategory.APPEARANCE -> {
                                        // 1. Theme & Dynamic Color
                                        item {
                                            SettingsGroupCard(
                                                title = "THEME & DYNAMIC COLOR",
                                                modifier = Modifier.alpha(chromeAlpha)
                                            ) {
                                                SegmentedRow(
                                                    options = listOf(
                                                        ThemeMode.AUTO_WALLPAPER to "Auto",
                                                        ThemeMode.DARK to "Dark",
                                                        ThemeMode.LIGHT to "Light"
                                                    ),
                                                    selected = prefs.themeMode,
                                                    onSelect = onSetThemeMode
                                                )
                                                Spacer(modifier = Modifier.height(6.dp))
                                                Text(
                                                    text = "Auto follows your phone's system Light/Dark schedule (day & night) automatically.",
                                                    color = palette.inkMuted,
                                                    fontSize = 11.sp
                                                )
                                                Spacer(modifier = Modifier.height(4.dp))
                                                ToggleRow(
                                                    title = "Material You Dynamic Color",
                                                    subtitle = "Material 3 Expressive tonal accents extracted from your wallpaper",
                                                    checked = prefs.materialYouEnabled,
                                                    onCheckedChange = onSetMaterialYouEnabled
                                                )
                                                ToggleRow(
                                                    title = "Wallpaper Legibility Vignette",
                                                    subtitle = "Soft edge wash behind clock & icons on busy photos",
                                                    checked = prefs.wallpaperVignette,
                                                    onCheckedChange = onSetWallpaperVignette
                                                )
                                            }
                                        }

                                        // 2. Wallpaper (System vs Spine Studio)
                                        item {
                                            SettingsGroupCard(
                                                title = "WALLPAPER",
                                                modifier = Modifier.alpha(chromeAlpha)
                                            ) {
                                                SegmentedRow(
                                                    options = listOf(
                                                        true to "System Wallpaper",
                                                        false to "Spine Studio"
                                                    ),
                                                    selected = prefs.useSystemWallpaper,
                                                    onSelect = onSetUseSystemWallpaper
                                                )
                                                if (prefs.themeMode == ThemeMode.AUTO_WALLPAPER) {
                                                    Spacer(modifier = Modifier.height(6.dp))
                                                    ToggleRow(
                                                        title = "Auto Day / Night Wallpaper Pair",
                                                        subtitle = "Automatically switch between separate Light (Day) and Dark (Night) wallpapers with your phone's theme",
                                                        checked = prefs.autoDayNightWallpaperPair,
                                                        onCheckedChange = onSetAutoDayNightWallpaperPair
                                                    )
                                                }
                                                if (prefs.useSystemWallpaper && prefs.themeMode == ThemeMode.AUTO_WALLPAPER && prefs.autoDayNightWallpaperPair) {
                                                    Spacer(modifier = Modifier.height(6.dp))
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                    ) {
                                                        ActionPill(
                                                            label = if (state.hasCustomDayPhoto) "Day Photo (Light) ✓" else "Pick Day Photo",
                                                            onClick = onPickDayPhoto,
                                                            modifier = Modifier.weight(1f)
                                                        )
                                                        ActionPill(
                                                            label = if (state.hasCustomNightPhoto) "Night Photo (Dark) ✓" else "Pick Night Photo",
                                                            onClick = onPickNightPhoto,
                                                            modifier = Modifier.weight(1f)
                                                        )
                                                    }
                                                }
                                                if (!prefs.useSystemWallpaper) {
                                                    Spacer(modifier = Modifier.height(10.dp))
                                                    if (prefs.themeMode == ThemeMode.AUTO_WALLPAPER && prefs.autoDayNightWallpaperPair) {
                                                        Text(
                                                            text = "DAY WALLPAPER (LIGHT MODE)",
                                                            color = palette.inkMuted,
                                                            fontSize = 10.sp,
                                                            letterSpacing = 1.1.sp,
                                                            fontWeight = FontWeight.SemiBold
                                                        )
                                                        Spacer(modifier = Modifier.height(6.dp))
                                                        LazyRow(
                                                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                                                            contentPadding = PaddingValues(end = 4.dp),
                                                            modifier = Modifier.fillMaxWidth()
                                                        ) {
                                                            items(StudioWallpaper.entries, key = { "day_${it.name}" }) { wp ->
                                                                val isSelected = prefs.lightStudioWallpaper == wp
                                                                val wpCardShape = RoundedCornerShape(20.dp)
                                                                Column(
                                                                    modifier = Modifier
                                                                        .width(104.dp)
                                                                        .clip(wpCardShape)
                                                                        .background(palette.glassCard)
                                                                        .border(
                                                                            width = if (isSelected) 2.dp else 1.dp,
                                                                            color = if (isSelected) palette.accent else palette.glassBorder,
                                                                            shape = wpCardShape
                                                                        )
                                                                        .clickable { onSetLightStudioWallpaper(wp) }
                                                                ) {
                                                                    Box(
                                                                        modifier = Modifier
                                                                            .fillMaxWidth()
                                                                            .height(64.dp)
                                                                            .clip(RoundedCornerShape(topStart = 19.dp, topEnd = 19.dp))
                                                                    ) {
                                                                        SpineArchitecturalBackdrop(
                                                                            isLight = true,
                                                                            wallpaper = wp,
                                                                            modifier = Modifier.fillMaxSize()
                                                                        )
                                                                        if (isSelected) {
                                                                            Box(
                                                                                modifier = Modifier
                                                                                    .align(Alignment.TopEnd)
                                                                                    .padding(6.dp)
                                                                                    .size(20.dp)
                                                                                    .clip(RoundedCornerShape(999.dp))
                                                                                    .background(palette.accent),
                                                                                contentAlignment = Alignment.Center
                                                                            ) {
                                                                                Icon(Icons.Outlined.Check, contentDescription = "Selected", tint = palette.onAccent, modifier = Modifier.size(12.dp))
                                                                            }
                                                                        }
                                                                    }
                                                                    Text(
                                                                        text = wp.title,
                                                                        color = palette.ink,
                                                                        fontSize = 10.5.sp,
                                                                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                                                                        maxLines = 1,
                                                                        overflow = TextOverflow.Ellipsis,
                                                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                                                                    )
                                                                }
                                                            }
                                                        }
                                                        Spacer(modifier = Modifier.height(10.dp))
                                                        Text(
                                                            text = "NIGHT WALLPAPER (DARK MODE)",
                                                            color = palette.inkMuted,
                                                            fontSize = 10.sp,
                                                            letterSpacing = 1.1.sp,
                                                            fontWeight = FontWeight.SemiBold
                                                        )
                                                        Spacer(modifier = Modifier.height(6.dp))
                                                        val darkOptions = remember { StudioWallpaper.entries.filter { !it.alwaysLight } }
                                                        LazyRow(
                                                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                                                            contentPadding = PaddingValues(end = 4.dp),
                                                            modifier = Modifier.fillMaxWidth()
                                                        ) {
                                                            items(darkOptions, key = { "night_${it.name}" }) { wp ->
                                                                val isSelected = prefs.darkStudioWallpaper == wp
                                                                val wpCardShape = RoundedCornerShape(20.dp)
                                                                Column(
                                                                    modifier = Modifier
                                                                        .width(104.dp)
                                                                        .clip(wpCardShape)
                                                                        .background(palette.glassCard)
                                                                        .border(
                                                                            width = if (isSelected) 2.dp else 1.dp,
                                                                            color = if (isSelected) palette.accent else palette.glassBorder,
                                                                            shape = wpCardShape
                                                                        )
                                                                        .clickable { onSetDarkStudioWallpaper(wp) }
                                                                ) {
                                                                    Box(
                                                                        modifier = Modifier
                                                                            .fillMaxWidth()
                                                                            .height(64.dp)
                                                                            .clip(RoundedCornerShape(topStart = 19.dp, topEnd = 19.dp))
                                                                    ) {
                                                                        SpineArchitecturalBackdrop(
                                                                            isLight = false,
                                                                            wallpaper = wp,
                                                                            modifier = Modifier.fillMaxSize()
                                                                        )
                                                                        if (isSelected) {
                                                                            Box(
                                                                                modifier = Modifier
                                                                                    .align(Alignment.TopEnd)
                                                                                    .padding(6.dp)
                                                                                    .size(20.dp)
                                                                                    .clip(RoundedCornerShape(999.dp))
                                                                                    .background(palette.accent),
                                                                                contentAlignment = Alignment.Center
                                                                            ) {
                                                                                Icon(Icons.Outlined.Check, contentDescription = "Selected", tint = palette.onAccent, modifier = Modifier.size(12.dp))
                                                                            }
                                                                        }
                                                                    }
                                                                    Text(
                                                                        text = wp.title,
                                                                        color = palette.ink,
                                                                        fontSize = 10.5.sp,
                                                                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                                                                        maxLines = 1,
                                                                        overflow = TextOverflow.Ellipsis,
                                                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                                                                    )
                                                                }
                                                            }
                                                        }
                                                    } else {
                                                        Text(
                                                            text = if (state.isApplyingWallpaper) {
                                                                "SPINE STUDIO WALLPAPERS • APPLYING..."
                                                            } else {
                                                                "SPINE STUDIO WALLPAPERS (DAY/NIGHT & LIGHT)"
                                                            },
                                                            color = palette.inkMuted,
                                                            fontSize = 10.sp,
                                                            letterSpacing = 1.1.sp,
                                                            fontWeight = FontWeight.SemiBold
                                                        )
                                                        Spacer(modifier = Modifier.height(6.dp))
                                                        LazyRow(
                                                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                                                            contentPadding = PaddingValues(end = 4.dp),
                                                            modifier = Modifier.fillMaxWidth()
                                                        ) {
                                                            items(StudioWallpaper.entries, key = { it.name }) { wp ->
                                                                val isSelected = prefs.studioWallpaper == wp
                                                                val wpCardShape = RoundedCornerShape(20.dp)
                                                                Column(
                                                                    modifier = Modifier
                                                                        .width(108.dp)
                                                                        .clip(wpCardShape)
                                                                        .background(palette.glassCard)
                                                                        .border(
                                                                            width = if (isSelected) 2.dp else 1.dp,
                                                                            color = if (isSelected) palette.accent else palette.glassBorder,
                                                                            shape = wpCardShape
                                                                        )
                                                                        .clickable { onSetStudioWallpaper(wp) }
                                                                ) {
                                                                    Box(
                                                                        modifier = Modifier
                                                                            .fillMaxWidth()
                                                                            .height(74.dp)
                                                                            .clip(RoundedCornerShape(topStart = 19.dp, topEnd = 19.dp))
                                                                    ) {
                                                                        SpineArchitecturalBackdrop(
                                                                            isLight = if (wp.alwaysLight) true else state.isLightMode,
                                                                            wallpaper = wp,
                                                                            modifier = Modifier.fillMaxSize()
                                                                        )
                                                                        if (wp.alwaysLight) {
                                                                            Box(
                                                                                modifier = Modifier
                                                                                    .align(Alignment.TopStart)
                                                                                    .padding(6.dp)
                                                                                    .clip(RoundedCornerShape(999.dp))
                                                                                    .background(Color.White.copy(alpha = 0.82f))
                                                                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                                                                            ) {
                                                                                Text(
                                                                                    text = "LIGHT",
                                                                                    color = Color(0xFF1F2937),
                                                                                    fontSize = 8.sp,
                                                                                    fontWeight = FontWeight.Bold,
                                                                                    letterSpacing = 0.7.sp
                                                                                )
                                                                            }
                                                                        }
                                                                        if (isSelected) {
                                                                            Box(
                                                                                modifier = Modifier
                                                                                    .align(Alignment.TopEnd)
                                                                                    .padding(6.dp)
                                                                                    .size(22.dp)
                                                                                    .clip(RoundedCornerShape(999.dp))
                                                                                    .background(palette.accent),
                                                                                contentAlignment = Alignment.Center
                                                                            ) {
                                                                                Icon(
                                                                                    Icons.Outlined.Check,
                                                                                    contentDescription = "Selected",
                                                                                    tint = palette.onAccent,
                                                                                    modifier = Modifier.size(13.dp)
                                                                                )
                                                                            }
                                                                        }
                                                                    }
                                                                    Column(
                                                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 7.dp)
                                                                    ) {
                                                                        Text(
                                                                            text = wp.title,
                                                                            color = palette.ink,
                                                                            fontSize = 11.sp,
                                                                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                                                                            maxLines = 1,
                                                                            overflow = TextOverflow.Ellipsis
                                                                        )
                                                                        Text(
                                                                            text = wp.subtitle,
                                                                            color = palette.inkMuted,
                                                                            fontSize = 9.5.sp,
                                                                            maxLines = 1,
                                                                            overflow = TextOverflow.Ellipsis
                                                                        )
                                                                    }
                                                                }
                                                            }
                                                        }
                                                    }
                                                    Spacer(modifier = Modifier.height(10.dp))
                                                    Text(
                                                        text = "APPLY WALLPAPER TO",
                                                        color = palette.inkMuted,
                                                        fontSize = 10.sp,
                                                        letterSpacing = 1.1.sp,
                                                        fontWeight = FontWeight.SemiBold
                                                    )
                                                    Spacer(modifier = Modifier.height(6.dp))
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                    ) {
                                                        val targets: List<Triple<StudioWallpaperTarget, String, ImageVector>> = listOf(
                                                            Triple(StudioWallpaperTarget.HOME_ONLY, "Home", Icons.Outlined.Home),
                                                            Triple(StudioWallpaperTarget.LOCK_ONLY, "Lock", Icons.Outlined.Lock),
                                                            Triple(StudioWallpaperTarget.BOTH, "Home & Lock", Icons.Outlined.Smartphone)
                                                        )
                                                        targets.forEach { (target, label, icon) ->
                                                            val isActive = prefs.studioWallpaperTarget == target
                                                            val pillShape = RoundedCornerShape(999.dp)
                                                            Row(
                                                                verticalAlignment = Alignment.CenterVertically,
                                                                horizontalArrangement = Arrangement.Center,
                                                                modifier = Modifier
                                                                    .weight(1f)
                                                                    .clip(pillShape)
                                                                    .background(
                                                                        if (isActive) palette.accentContainer else palette.glassCard
                                                                    )
                                                                    .border(
                                                                        width = if (isActive) 1.3.dp else 0.9.dp,
                                                                        color = if (isActive) palette.accent else palette.glassBorder,
                                                                        shape = pillShape
                                                                    )
                                                                    .clickable(enabled = !state.isApplyingWallpaper) {
                                                                        onApplyStudioWallpaperTo(target)
                                                                    }
                                                                    .padding(horizontal = 8.dp, vertical = 9.dp)
                                                            ) {
                                                                Icon(
                                                                    imageVector = icon,
                                                                    contentDescription = label,
                                                                    tint = if (isActive) palette.onAccentContainer else palette.ink,
                                                                    modifier = Modifier.size(14.dp)
                                                                )
                                                                Spacer(modifier = Modifier.width(4.dp))
                                                                Text(
                                                                    text = label,
                                                                    color = if (isActive) palette.onAccentContainer else palette.ink,
                                                                    fontSize = 10.5.sp,
                                                                    fontWeight = if (isActive) FontWeight.SemiBold else FontWeight.Medium,
                                                                    maxLines = 1,
                                                                    overflow = TextOverflow.Ellipsis
                                                                )
                                                            }
                                                        }
                                                    }
                                                    Spacer(modifier = Modifier.height(4.dp))
                                                    Text(
                                                        text = "Syncs directly with Android's system wallpaper so swiping home never flashes your previous background.",
                                                        color = palette.inkMuted,
                                                        fontSize = 10.5.sp,
                                                        lineHeight = 14.sp
                                                    )
                                                }
                                                Spacer(modifier = Modifier.height(8.dp))
                                                ActionPill(
                                                    label = if (prefs.useSystemWallpaper) {
                                                        "Change System Wallpaper →"
                                                    } else {
                                                        "Switch to System Wallpaper Picker →"
                                                    },
                                                    onClick = onOpenSystemWallpaperPicker,
                                                    modifier = Modifier.fillMaxWidth()
                                                )
                                            }
                                        }

                                        // 3. 1-Tap Studio Mood Presets (Orbit Dial & Spine Rail)
                                        if (prefs.homeLayout != HomeLayout.THUMB_ARC) {
                                            item {
                                                SettingsGroupCard(
                                                    title = "1-TAP STUDIO PRESETS",
                                                    modifier = Modifier.alpha(chromeAlpha)
                                                ) {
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
                                                                            .background(if (isActive) palette.accentContainer else palette.glassCard)
                                                                            .border(
                                                                                width = 1.dp,
                                                                                color = if (isActive) palette.accent.copy(alpha = 0.55f) else palette.glassBorder,
                                                                                shape = chipShape
                                                                            )
                                                                            .clickable { onApplyMoodPreset(preset) }
                                                                            .padding(horizontal = 12.dp, vertical = 10.dp)
                                                                    ) {
                                                                        Text(
                                                                            text = preset.title,
                                                                            color = if (isActive) palette.onAccentContainer else palette.ink,
                                                                            fontSize = 12.sp,
                                                                            fontWeight = FontWeight.SemiBold,
                                                                            maxLines = 1,
                                                                            overflow = TextOverflow.Ellipsis
                                                                        )
                                                                        Spacer(modifier = Modifier.height(2.dp))
                                                                        Text(
                                                                            text = preset.subtitle,
                                                                            color = if (isActive) palette.onAccentContainer.copy(alpha = 0.80f) else palette.inkMuted,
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
                                    }

                                    SettingsCategory.ICONS_SIZES -> {
                                        // 1. Live Icon Shapes & Color Studio
                                        item {
                                            SettingsGroupCard(
                                                title = if (prefs.homeLayout == HomeLayout.THUMB_ARC) "THUMB ARC ORB STYLE" else "ICON SHAPE & COLOR",
                                                modifier = Modifier.alpha(chromeAlpha)
                                            ) {
                                                val previewApps = state.activeDeckApps.take(5)
                                                if (previewApps.isNotEmpty()) {
                                                    Row(
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .clip(RoundedCornerShape(16.dp))
                                                            .background(palette.glassCard)
                                                            .border(0.75.dp, palette.glassBorder, RoundedCornerShape(16.dp))
                                                            .padding(horizontal = 10.dp, vertical = 11.dp),
                                                        horizontalArrangement = Arrangement.SpaceEvenly,
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        previewApps.forEachIndexed { idx, app ->
                                                            if (prefs.homeLayout == HomeLayout.THUMB_ARC) {
                                                                ThumbArcOrbIcon(
                                                                    app = app,
                                                                    iconCache = iconCache,
                                                                    size = 42.dp,
                                                                    shapeStyle = prefs.iconShapeStyle,
                                                                    colorStyle = prefs.iconColorStyle,
                                                                    renderStyle = prefs.iconRenderStyle,
                                                                    iconPackPackage = prefs.iconPackPackage,
                                                                    useBespokeVectors = prefs.useBespokeVectors,
                                                                    unreadCount = if (idx == 0) 3 else 0,
                                                                    badgeStyle = prefs.notificationBadgeStyle,
                                                                    isFocused = false,
                                                                    isDimmed = false,
                                                                    onClick = {},
                                                                    onLongClick = {}
                                                                )
                                                            } else {
                                                                MonochromeGlassIcon(
                                                                    app = app,
                                                                    iconCache = iconCache,
                                                                    size = 42.dp,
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
                                                    }
                                                    Spacer(modifier = Modifier.height(10.dp))
                                                }

                                                if (prefs.homeLayout == HomeLayout.THUMB_ARC) {
                                                    val isSquircle = prefs.iconShapeStyle == IconShapeStyle.SQUIRCLE
                                                    SegmentedRow(
                                                        options = listOf(
                                                            false to "Circle Orbs",
                                                            true to "Squircle Orbs"
                                                        ),
                                                        selected = isSquircle,
                                                        onSelect = { wantSquircle ->
                                                            onSetIconShapeStyle(
                                                                if (wantSquircle) IconShapeStyle.SQUIRCLE else IconShapeStyle.SCULPTED_LEAF
                                                            )
                                                        }
                                                    )
                                                    Spacer(modifier = Modifier.height(8.dp))
                                                    val arcFinish = when (prefs.iconColorStyle) {
                                                        IconColorStyle.MONOCHROME -> IconColorStyle.MONOCHROME
                                                        IconColorStyle.ORIGINAL_COLOR -> IconColorStyle.ORIGINAL_COLOR
                                                        else -> IconColorStyle.STAINED_GLASS
                                                    }
                                                    SegmentedRow(
                                                        options = listOf(
                                                            IconColorStyle.STAINED_GLASS to "Tinted Glass",
                                                            IconColorStyle.MONOCHROME to "Monochrome",
                                                            IconColorStyle.ORIGINAL_COLOR to "Original"
                                                        ),
                                                        selected = arcFinish,
                                                        onSelect = onSetIconColorStyle
                                                    )
                                                } else {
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
                                                }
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

                                        // 2. Notification Badges on Icons
                                        item {
                                            NotificationBadgesSettingsCard(
                                                state = state,
                                                chromeAlpha = chromeAlpha,
                                                onSetNotificationBadgeStyle = onSetNotificationBadgeStyle,
                                                onOpenNotificationAccess = onOpenNotificationAccess
                                            )
                                        }

                                        // 3. Live-Preview Ergonomics Sliders (fades card chrome while dragging so Home previews live!)
                                        item {
                                            val sliderCardShape = RoundedCornerShape(20.dp)
                                            Column(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clip(sliderCardShape)
                                                    .background(palette.glassSurface.copy(alpha = palette.glassSurface.alpha * chromeAlpha))
                                                    .border(
                                                        width = 0.85.dp,
                                                        color = palette.glassBorder.copy(alpha = palette.glassBorder.alpha * chromeAlpha),
                                                        shape = sliderCardShape
                                                    )
                                                    .padding(14.dp)
                                            ) {
                                                Column(modifier = Modifier.alpha(chromeAlpha)) {
                                                    SectionLabel("SIZE & GLASS (HOLD SLIDER TO LIVE-PREVIEW)")
                                                    Spacer(modifier = Modifier.height(6.dp))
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
                                                    label = "Clock Scale",
                                                    valueText = "${((prefs.clockSizeSp / 60f) * 100f).roundToInt()}%",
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
                                                }
                                                if (prefs.homeLayout == HomeLayout.SPINE_RAIL || (prefs.homeLayout == HomeLayout.THUMB_ARC && prefs.canvasWidgetId > 0)) {
                                                    SliderRow(
                                                        sliderKey = "widget_height",
                                                        activeSliderKey = activeSliderKey,
                                                        label = "Android Widget Card Height",
                                                        valueText = "${prefs.canvasWidgetHeightDp.roundToInt()} dp",
                                                        value = prefs.canvasWidgetHeightDp,
                                                        range = 110f..220f,
                                                        onValueChange = onSetCanvasWidgetHeightDp,
                                                        onActiveChange = { active ->
                                                            activeSliderKey = if (active) "widget_height" else if (activeSliderKey == "widget_height") null else activeSliderKey
                                                        }
                                                    )
                                                }
                                            }
                                        }

                                        // 4. Glyph Engine & Icon Packs
                                        item {
                                            SettingsGroupCard(
                                                title = "GLYPH ENGINE & ICON PACKS",
                                                modifier = Modifier.alpha(chromeAlpha)
                                            ) {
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

                                    SettingsCategory.DRAWER_PRIVACY -> {
                                        // 1. App Drawer Style
                                        item {
                                            SettingsGroupCard(
                                                title = "APP DRAWER STYLE",
                                                modifier = Modifier.alpha(chromeAlpha)
                                            ) {
                                                Text(
                                                    text = "Tap the center dome/hub or swipe up to open your drawer.",
                                                    color = palette.inkMuted,
                                                    fontSize = 11.sp
                                                )
                                                Spacer(modifier = Modifier.height(8.dp))
                                                SegmentedRow(
                                                    options = listOf(
                                                        DrawerMode.T9_DIAL to "T9 Quick-Dial",
                                                        DrawerMode.AZ_LIST to "A–Z Browse"
                                                    ),
                                                    selected = prefs.drawerMode,
                                                    onSelect = onSetDrawerMode
                                                )
                                            }
                                        }

                                        // 2. Hidden Apps & Mindful Pause
                                        item {
                                            SettingsGroupCard(
                                                title = "APP VISIBILITY & MINDFUL PAUSE",
                                                modifier = Modifier.alpha(chromeAlpha)
                                            ) {
                                                ActionPill(
                                                    label = "Manage Hidden Apps (${prefs.hiddenAppIds.size})",
                                                    onClick = { onManageHiddenApps(true) },
                                                    modifier = Modifier.fillMaxWidth()
                                                )
                                                Spacer(modifier = Modifier.height(8.dp))
                                                ActionPill(
                                                    label = "Mindful \"Breathe Pause\" Apps (${prefs.mindfulAppIds.size})",
                                                    onClick = { onManageMindfulApps(true) },
                                                    modifier = Modifier.fillMaxWidth()
                                                )
                                            }
                                        }

                                        // 3. Android Profiles (Work Profile & Private Space)
                                        item {
                                            val secondaryProfiles = state.deviceProfiles.filter { it.type != AppProfileType.PERSONAL }
                                            val hasOtherProfile = secondaryProfiles.any { it.type == AppProfileType.OTHER }
                                            SettingsGroupCard(
                                                title = "ANDROID PROFILES (WORK & PRIVATE SPACE)",
                                                modifier = Modifier.alpha(chromeAlpha)
                                            ) {
                                                val summaryText = if (secondaryProfiles.isEmpty()) {
                                                    "Only your Personal profile is active on this device. These options apply automatically if you enable Android Work Profile or Private Space."
                                                } else {
                                                    "Detected: " + state.deviceProfiles.joinToString(" · ") { p ->
                                                        when {
                                                            p.isQuietMode && p.type == AppProfileType.PRIVATE -> "${p.type.label} (Locked)"
                                                            p.isQuietMode -> "${p.type.label} (Paused)"
                                                            else -> "${p.type.label} (${p.appCount})"
                                                        }
                                                    }
                                                }
                                                Text(
                                                    text = summaryText,
                                                    color = palette.inkMuted,
                                                    fontSize = 11.sp,
                                                    lineHeight = 15.sp
                                                )
                                                Spacer(modifier = Modifier.height(6.dp))
                                                ToggleRow(
                                                    title = "Separate Profiles in Drawer",
                                                    subtitle = "Show Personal / Work / Private tabs instead of mixing all apps together",
                                                    checked = prefs.separateProfilesInDrawer,
                                                    onCheckedChange = onSetSeparateProfilesInDrawer
                                                )
                                                ToggleRow(
                                                    title = "Hide Work Profile",
                                                    subtitle = "Keep Work tab & apps hidden · Type \"work\" (or T9 9675) to reveal",
                                                    checked = prefs.hideWorkProfile,
                                                    onCheckedChange = onSetHideWorkProfile
                                                )
                                                ToggleRow(
                                                    title = "Hide Private Space",
                                                    subtitle = "Keep Private Space hidden · Type \"private\" (or T9 7748) to reveal",
                                                    checked = prefs.hidePrivateSpace,
                                                    onCheckedChange = onSetHidePrivateSpace
                                                )
                                                if (hasOtherProfile) {
                                                    ToggleRow(
                                                        title = "Hide Clone / Other Profile",
                                                        subtitle = "Keep secondary clone apps hidden · Type \"clone\" to reveal",
                                                        checked = prefs.hideOtherProfiles,
                                                        onCheckedChange = onSetHideOtherProfiles
                                                    )
                                                }
                                                secondaryProfiles.forEach { profile ->
                                                    Spacer(modifier = Modifier.height(6.dp))
                                                    val pillLabel = when (profile.type) {
                                                        AppProfileType.PRIVATE -> if (profile.isQuietMode) {
                                                            "Unlock Private Space"
                                                        } else {
                                                            "Lock Private Space"
                                                        }
                                                        AppProfileType.WORK -> if (profile.isQuietMode) {
                                                            "Resume Work Profile"
                                                        } else {
                                                            "Pause Work Profile"
                                                        }
                                                        else -> if (profile.isQuietMode) {
                                                            "Resume ${profile.type.label} Profile"
                                                        } else {
                                                            "Pause ${profile.type.label} Profile"
                                                        }
                                                    }
                                                    ActionPill(
                                                        label = pillLabel,
                                                        onClick = { onToggleProfileQuietMode(profile.type) },
                                                        modifier = Modifier.fillMaxWidth()
                                                    )
                                                }
                                            }
                                        }
                                    }

                                    SettingsCategory.GESTURES_WEATHER -> {
                                        // 1. Home Gestures
                                        item {
                                            SettingsGroupCard(
                                                title = "HOME GESTURES",
                                                modifier = Modifier.alpha(chromeAlpha)
                                            ) {
                                                ToggleRow(
                                                    title = "Swipe Right → Google App",
                                                    subtitle = if (state.isGoogleAppInstalled)
                                                        "Pull from the left edge (or tap G) to open Google Discover"
                                                    else
                                                        "Google App not installed on this device",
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
                                                        "Requires Spine Accessibility service in System & Updates",
                                                    checked = prefs.doubleTapToSleep,
                                                    onCheckedChange = onSetDoubleTapToSleep
                                                )
                                            }
                                        }

                                        // 2. Live Weather
                                        item {
                                            SettingsGroupCard(
                                                title = "LIVE WEATHER (OPEN-METEO)",
                                                modifier = Modifier.alpha(chromeAlpha)
                                            ) {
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
                                                            .background(palette.glassCard)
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
                                                    label = if (state.locationGranted)
                                                        "Coarse Location for Local Weather: Active ✓"
                                                    else
                                                        "Use Coarse Location for Local Weather",
                                                    onClick = onRequestLocationPermission,
                                                    modifier = Modifier.fillMaxWidth()
                                                )
                                            }
                                        }
                                    }

                                    SettingsCategory.SYSTEM_UPDATES -> {
                                        // 0. Plain-English What's New Changelog (latest update only)
                                        item {
                                            SettingsGroupCard(
                                                title = "WHAT'S NEW IN ${com.spinelauncher.data.LatestReleaseNotes.VERSION_LABEL.uppercase()}",
                                                modifier = Modifier.alpha(chromeAlpha)
                                            ) {
                                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                                    com.spinelauncher.data.LatestReleaseNotes.highlights.forEach { entry ->
                                                        Row(
                                                            verticalAlignment = Alignment.Top,
                                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                            modifier = Modifier.fillMaxWidth()
                                                        ) {
                                                            Box(
                                                                modifier = Modifier
                                                                    .padding(top = 5.dp)
                                                                    .size(6.dp)
                                                                    .clip(CircleShape)
                                                                    .background(palette.accent)
                                                            )
                                                            Column(modifier = Modifier.weight(1f)) {
                                                                Text(
                                                                    text = entry.title,
                                                                    color = palette.ink,
                                                                    fontSize = 12.5.sp,
                                                                    fontWeight = FontWeight.SemiBold
                                                                )
                                                                Text(
                                                                    text = entry.summary,
                                                                    color = palette.inkMuted,
                                                                    fontSize = 11.sp,
                                                                    lineHeight = 15.sp
                                                                )
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }

                                        // 1. GitHub Releases App Updates
                                        item {
                                            SettingsGroupCard(
                                                title = "APP UPDATES (GITHUB)",
                                                modifier = Modifier.alpha(chromeAlpha)
                                            ) {
                                                val updateCardShape = RoundedCornerShape(16.dp)
                                                val updateState = state.updateCheckResult
                                                val lastCheckedText = remember(prefs.lastUpdateCheckMillis) {
                                                    if (prefs.lastUpdateCheckMillis <= 0L) {
                                                        "Not checked yet"
                                                    } else {
                                                        val fmt = SimpleDateFormat("MMM d, h:mm a", Locale.getDefault())
                                                        "Checked ${fmt.format(Date(prefs.lastUpdateCheckMillis))}"
                                                    }
                                                }
                                                val isUpdateAvailable = updateState is UpdateCheckResult.UpdateAvailable

                                                Column(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .clip(updateCardShape)
                                                        .background(
                                                            if (isUpdateAvailable) palette.accentContainer.copy(alpha = 0.72f)
                                                            else palette.glassCard
                                                        )
                                                        .border(
                                                            width = if (isUpdateAvailable) 1.4.dp else 0.9.dp,
                                                            color = if (isUpdateAvailable) palette.accent else palette.glassBorder,
                                                            shape = updateCardShape
                                                        )
                                                        .padding(12.dp)
                                                ) {
                                                    Text(
                                                        text = "Spine Launcher v${state.appVersionName}",
                                                        color = if (isUpdateAvailable) palette.onAccentContainer else palette.ink,
                                                        fontSize = 13.5.sp,
                                                        fontWeight = FontWeight.SemiBold
                                                    )
                                                    Spacer(modifier = Modifier.height(2.dp))
                                                    val subtitle = when (updateState) {
                                                        is UpdateCheckResult.Idle -> lastCheckedText
                                                        is UpdateCheckResult.Checking -> "Checking GitHub Releases..."
                                                        is UpdateCheckResult.UpdateAvailable ->
                                                            "New version ${updateState.release.tagName} available!"
                                                        is UpdateCheckResult.UpToDate ->
                                                            "Up to date ✓  •  $lastCheckedText"
                                                        is UpdateCheckResult.Error ->
                                                            "Check failed: ${updateState.message}"
                                                    }
                                                    Text(
                                                        text = subtitle,
                                                        color = if (isUpdateAvailable) palette.onAccentContainer.copy(alpha = 0.85f) else palette.inkMuted,
                                                        fontSize = 11.sp,
                                                        maxLines = 2,
                                                        overflow = TextOverflow.Ellipsis
                                                    )

                                                    if (updateState is UpdateCheckResult.UpdateAvailable) {
                                                        if (updateState.release.releaseNotes.isNotBlank()) {
                                                            Spacer(modifier = Modifier.height(8.dp))
                                                            Text(
                                                                text = updateState.release.releaseNotes,
                                                                color = palette.onAccentContainer.copy(alpha = 0.90f),
                                                                fontSize = 11.sp,
                                                                lineHeight = 15.sp,
                                                                maxLines = 3,
                                                                overflow = TextOverflow.Ellipsis
                                                            )
                                                        }
                                                        Spacer(modifier = Modifier.height(10.dp))
                                                        val dlShape = RoundedCornerShape(999.dp)
                                                        Row(
                                                            verticalAlignment = Alignment.CenterVertically,
                                                            horizontalArrangement = Arrangement.Center,
                                                            modifier = Modifier
                                                                .fillMaxWidth()
                                                                .clip(dlShape)
                                                                .background(palette.accent)
                                                                .clickable { onOpenUpdateDownload(updateState.release) }
                                                                .padding(horizontal = 14.dp, vertical = 10.dp)
                                                        ) {
                                                            Icon(
                                                                Icons.Outlined.Download,
                                                                contentDescription = "Download Update",
                                                                tint = palette.onAccent,
                                                                modifier = Modifier.size(16.dp)
                                                            )
                                                            Spacer(modifier = Modifier.width(6.dp))
                                                            Text(
                                                                text = "Download update ${updateState.release.tagName}",
                                                                color = palette.onAccent,
                                                                fontSize = 12.sp,
                                                                fontWeight = FontWeight.SemiBold
                                                            )
                                                        }
                                                    }

                                                    Spacer(modifier = Modifier.height(10.dp))
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                    ) {
                                                        val btnShape = RoundedCornerShape(999.dp)
                                                        val checking = updateState is UpdateCheckResult.Checking
                                                        Row(
                                                            verticalAlignment = Alignment.CenterVertically,
                                                            horizontalArrangement = Arrangement.Center,
                                                            modifier = Modifier
                                                                .weight(1f)
                                                                .clip(btnShape)
                                                                .background(palette.glassSurface)
                                                                .border(0.9.dp, palette.glassBorder, btnShape)
                                                                .clickable(enabled = !checking) { onCheckForUpdates() }
                                                                .padding(horizontal = 12.dp, vertical = 9.dp)
                                                        ) {
                                                            Icon(
                                                                Icons.Outlined.Refresh,
                                                                contentDescription = "Check for Updates",
                                                                tint = palette.ink,
                                                                modifier = Modifier.size(15.dp)
                                                            )
                                                            Spacer(modifier = Modifier.width(5.dp))
                                                            Text(
                                                                text = if (checking) "Checking..." else "Check for Updates",
                                                                color = palette.ink,
                                                                fontSize = 11.5.sp,
                                                                fontWeight = FontWeight.Medium,
                                                                maxLines = 1
                                                            )
                                                        }
                                                        val releaseContext = LocalContext.current
                                                        ActionPill(
                                                            label = "GitHub →",
                                                            onClick = {
                                                                val intent = Intent(Intent.ACTION_VIEW, android.net.Uri.parse(
                                                                    com.spinelauncher.data.GitHubUpdateChecker.RELEASES_PAGE_URL))
                                                                runCatching { releaseContext.startActivity(intent) }
                                                            }
                                                        )
                                                    }
                                                }

                                                Spacer(modifier = Modifier.height(6.dp))
                                                ToggleRow(
                                                    title = "Daily Auto-Check for Updates",
                                                    subtitle = "Automatically checks GitHub Releases once every 24 hours",
                                                    checked = prefs.autoCheckUpdates,
                                                    onCheckedChange = onSetAutoCheckUpdates
                                                )
                                            }
                                        }

                                        // 2. Feedback & Feature Requests (GitHub Issues)
                                        item {
                                            SettingsGroupCard(
                                                title = "SEND FEEDBACK",
                                                modifier = Modifier.alpha(chromeAlpha)
                                            ) {
                                                Text(
                                                    text = "Help shape Spine Launcher",
                                                    color = palette.ink,
                                                    fontSize = 13.sp,
                                                    fontWeight = FontWeight.SemiBold
                                                )
                                                Spacer(modifier = Modifier.height(3.dp))
                                                Text(
                                                    text = "Share ideas, report a bug, or suggest a layout tweak directly on GitHub Issues.",
                                                    color = palette.inkMuted,
                                                    fontSize = 11.sp,
                                                    lineHeight = 15.sp
                                                )
                                                Spacer(modifier = Modifier.height(10.dp))
                                                val pillShape = RoundedCornerShape(999.dp)
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.Center,
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .clip(pillShape)
                                                        .background(palette.accentContainer)
                                                        .border(1.dp, palette.accent, pillShape)
                                                        .clickable { onOpenFeedbackGitHub() }
                                                        .padding(horizontal = 12.dp, vertical = 10.dp)
                                                ) {
                                                    Icon(
                                                        Icons.Outlined.BugReport,
                                                        contentDescription = "Send Feedback on GitHub",
                                                        tint = palette.onAccentContainer,
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                    Spacer(modifier = Modifier.width(6.dp))
                                                    Text(
                                                        text = "Send Feedback on GitHub →",
                                                        color = palette.onAccentContainer,
                                                        fontSize = 12.sp,
                                                        fontWeight = FontWeight.SemiBold,
                                                        maxLines = 1
                                                    )
                                                }
                                            }
                                        }

                                        // 3. Backup, Restore & Welcome Tour
                                        item {
                                            SettingsGroupCard(
                                                title = "BACKUP, RESTORE & TOUR",
                                                modifier = Modifier.alpha(chromeAlpha)
                                            ) {
                                                ActionPill(
                                                    label = "Share Your Spine Setup (QR & Code)",
                                                    onClick = onOpenShareSetup,
                                                    modifier = Modifier.fillMaxWidth()
                                                )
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

                                        // 4. Privacy, Permissions & Default Home
                                        item {
                                            SettingsGroupCard(
                                                title = "PRIVACY, PERMISSIONS & DEFAULT HOME",
                                                modifier = Modifier.alpha(chromeAlpha)
                                            ) {
                                                val privacyShape = RoundedCornerShape(14.dp)
                                                Column(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .clip(privacyShape)
                                                        .background(palette.glassCard)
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
                                                            "Notification access for media & badges",
                                                        subtitle = "Reads notifications locally for badges, replies and music controls. If Android blocks access on a sideloaded build, check App info for restricted settings. Only allow apps you trust.",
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
                                                        title = if (state.calendarGranted)
                                                            "Calendar Glance Permission: Active ✓"
                                                        else
                                                            "Enable Calendar Glance Permission",
                                                        subtitle = "Displays your next upcoming event in the Home glance pill.",
                                                        onClick = onRequestCalendarPermission
                                                    )
                                                    PermissionActionCard(
                                                        title = if (state.contactsGranted)
                                                            "Contacts in T9 & Search: Active ✓"
                                                        else
                                                            "Enable Contacts in T9 & Search",
                                                        subtitle = "Lets you dial or text contacts directly from T9 Quick-Dial and Search.",
                                                        onClick = onRequestContactsPermission
                                                    )
                                                    PermissionActionCard(
                                                        title = if (state.locationGranted)
                                                            "Local Weather Location: Active ✓"
                                                        else
                                                            "Enable Coarse Location for Weather",
                                                        subtitle = "Fetches local weather via Open-Meteo without storing your coordinates.",
                                                        onClick = onRequestLocationPermission
                                                    )
                                                    PermissionActionCard(
                                                        title = if (state.isDefaultHome)
                                                            "Default Home Launcher: Active ✓"
                                                        else
                                                            "Set Spine as Default Home Launcher",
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
    }
}
}

@Composable
private fun androidx.compose.foundation.layout.ColumnScope.SpineSettingsAppPickerBranch(
    state: LauncherUiState,
    iconCache: MonochromeIconCache,
    editingSubTrayId: String?,
    editingIdx: Int?,
    pickerQuery: String,
    onPickerQueryChange: (String) -> Unit,
    onToggleAppInSubTray: (String, String) -> Unit,
    onResetSubTray: (String) -> Unit,
    onEditSubTray: (String?) -> Unit,
    onToggleAppInDeck: (Int, String) -> Unit,
    onMoveAppInDeck: (Int, String, Int) -> Unit,
    onRenameDeck: (String) -> Unit,
    onRenameApp: (String) -> Unit,
    onTogglePinnedAnchor: (String) -> Unit,
    onClearPinnedAnchors: () -> Unit,
    onToggleMindfulApp: (String) -> Unit,
    onToggleHiddenApp: (String) -> Unit
) {
    val palette = LocalSpinePalette.current
    val prefs = state.prefs
    when {
        // Sub-Tray Editor (pick up to 3 hidden sub-apps for any Spine app)
        editingSubTrayId != null -> {
            val primary = state.allApps.firstOrNull { it.id == editingSubTrayId }
            val currentSubIds = if (primary != null) {
                prefs.customSubTrays[editingSubTrayId]
                    ?: DeckResolver.resolveSubTray(primary, state.allApps, emptyMap()).map { it.id }
            } else emptyList()
            val selectedSet = currentSubIds.toSet()
            val q = pickerQuery.trim().lowercase()
            val filteredApps = state.allApps.filter {
                it.id != editingSubTrayId && (q.isEmpty() || it.label.lowercase().contains(q) || it.originalLabel.lowercase().contains(q))
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Pick up to 3 sub-apps for ${primary?.label ?: "this icon"}.",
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
            Spacer(modifier = Modifier.height(8.dp))
            PickerSearchField(query = pickerQuery, onQueryChange = onPickerQueryChange)
            Spacer(modifier = Modifier.height(10.dp))
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(filteredApps, key = { "sub_${it.id}" }) { app ->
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
                            text = if (app.profileType == AppProfileType.PERSONAL) app.label else "${app.label} (${app.profileType.label})",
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

        // Deck Editor with Up/Down Reordering, Search, Rename Deck, Rename App & Sub-Tray Editing
        editingIdx != null -> {
            val deck = state.decks.getOrNull(editingIdx)
            val appsById = remember(state.allApps) { state.allApps.associateBy { it.id } }
            val pinnedApps = deck?.appIds?.mapNotNull { appsById[it] }.orEmpty()
            val selectedIds = deck?.appIds?.toSet().orEmpty()
            val q = pickerQuery.trim().lowercase()
            val addableApps = state.allApps.filter {
                it.id !in selectedIds && (q.isEmpty() || it.label.lowercase().contains(q) || it.originalLabel.lowercase().contains(q))
            }

            val deckCap = if (prefs.homeLayout == HomeLayout.SPINE_RAIL) 7 else 6
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Up to $deckCap apps. Reorder with ↑↓, or search below to add.",
                    color = palette.inkMuted,
                    fontSize = 12.sp,
                    modifier = Modifier.weight(1f)
                )
                if (deck != null) {
                    Spacer(modifier = Modifier.width(8.dp))
                    ActionPill(
                        label = "Rename",
                        onClick = { onRenameDeck(deck.id) }
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            PickerSearchField(query = pickerQuery, onQueryChange = onPickerQueryChange)
            Spacer(modifier = Modifier.height(10.dp))
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (pinnedApps.isNotEmpty() && q.isEmpty()) {
                    item { SectionLabel("PINNED ORDER (LEFT → RIGHT / TOP → BOTTOM)") }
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
                                    text = if (app.profileType == AppProfileType.PERSONAL) app.label else "${app.label} (${app.profileType.label})",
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

                items(addableApps, key = { "add_${it.id}" }) { app ->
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
                            text = if (app.profileType == AppProfileType.PERSONAL) app.label else "${app.label} (${app.profileType.label})",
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
            val q = pickerQuery.trim().lowercase()
            val filtered = state.allApps.filter {
                q.isEmpty() || it.label.lowercase().contains(q) || it.originalLabel.lowercase().contains(q)
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Lock up to 2 apps at the bottom of your Spine rail across decks.",
                    color = palette.inkMuted,
                    fontSize = 12.sp,
                    modifier = Modifier.weight(1f)
                )
                if (prefs.pinnedAnchorIds.isNotEmpty()) {
                    Spacer(modifier = Modifier.width(8.dp))
                    ActionPill(label = "Clear", onClick = onClearPinnedAnchors)
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            PickerSearchField(query = pickerQuery, onQueryChange = onPickerQueryChange)
            Spacer(modifier = Modifier.height(10.dp))
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(filtered, key = { "anc_${it.id}" }) { app ->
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
                            text = if (app.profileType == AppProfileType.PERSONAL) app.label else "${app.label} (${app.profileType.label})",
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
            val q = pickerQuery.trim().lowercase()
            val filtered = state.allApps.filter {
                q.isEmpty() || it.label.lowercase().contains(q) || it.originalLabel.lowercase().contains(q)
            }
            Text(
                text = "Selected apps trigger a 3-second calm Breathe Pause + today's Screen-Time Pulse before opening.",
                color = palette.inkMuted,
                fontSize = 12.sp
            )
            Spacer(modifier = Modifier.height(8.dp))
            PickerSearchField(query = pickerQuery, onQueryChange = onPickerQueryChange)
            Spacer(modifier = Modifier.height(10.dp))
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(filtered, key = { "mnd_${it.id}" }) { app ->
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
                            text = if (app.profileType == AppProfileType.PERSONAL) app.label else "${app.label} (${app.profileType.label})",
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
            val q = pickerQuery.trim().lowercase()
            val filtered = state.allApps.filter {
                q.isEmpty() || it.label.lowercase().contains(q) || it.originalLabel.lowercase().contains(q)
            }
            Text(
                text = "Hidden apps stay out of the drawer list. Tap any app to hide or unhide it.",
                color = palette.inkMuted,
                fontSize = 12.sp
            )
            Spacer(modifier = Modifier.height(8.dp))
            PickerSearchField(query = pickerQuery, onQueryChange = onPickerQueryChange)
            Spacer(modifier = Modifier.height(10.dp))
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(filtered, key = { "hid_${it.id}" }) { app ->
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
                            text = if (app.profileType == AppProfileType.PERSONAL) app.label else "${app.label} (${app.profileType.label})",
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

    }
}

@Composable
private fun SettingsGroupCard(
    title: String,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    val palette = LocalSpinePalette.current
    val shape = RoundedCornerShape(20.dp)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(palette.glassSurface)
            .border(0.85.dp, palette.glassBorder, shape)
            .padding(14.dp)
    ) {
        SectionLabel(title)
        Spacer(modifier = Modifier.height(8.dp))
        content()
    }
}

@Composable
private fun SettingsSearchBar(
    query: String,
    onQueryChange: (String) -> Unit
) {
    val palette = LocalSpinePalette.current
    val shape = RoundedCornerShape(999.dp)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(palette.glassSurface)
            .border(0.9.dp, palette.glassBorder, shape)
            .padding(horizontal = 14.dp, vertical = 10.dp)
    ) {
        Icon(
            imageVector = Icons.Outlined.Search,
            contentDescription = "Search settings",
            tint = palette.inkMuted,
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Box(modifier = Modifier.weight(1f)) {
            if (query.isEmpty()) {
                Text(
                    text = "Search settings (deck, clock, weather, badges...)",
                    color = palette.inkMuted,
                    fontSize = 12.5.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            BasicTextField(
                value = query,
                onValueChange = onQueryChange,
                singleLine = true,
                textStyle = TextStyle(color = palette.ink, fontSize = 13.sp),
                cursorBrush = SolidColor(palette.ink),
                modifier = Modifier.fillMaxWidth()
            )
        }
        if (query.isNotEmpty()) {
            Icon(
                imageVector = Icons.Outlined.Close,
                contentDescription = "Clear search",
                tint = palette.inkMuted,
                modifier = Modifier
                    .size(16.dp)
                    .clickable { onQueryChange("") }
            )
        }
    }
}

@Composable
private fun SettingsHubCategoryCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accentHighlight: Boolean = false,
    onClick: () -> Unit
) {
    val palette = LocalSpinePalette.current
    val cardShape = RoundedCornerShape(20.dp)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clip(cardShape)
            .background(palette.glassSurface)
            .border(
                width = if (accentHighlight) 1.2.dp else 0.85.dp,
                color = if (accentHighlight) palette.accent.copy(alpha = 0.65f) else palette.glassBorder,
                shape = cardShape
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 13.dp)
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(palette.accentContainer)
                .border(0.8.dp, palette.accent.copy(alpha = 0.35f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = palette.onAccentContainer,
                modifier = Modifier.size(19.dp)
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                color = palette.ink,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                color = palette.inkMuted,
                fontSize = 11.5.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Spacer(modifier = Modifier.width(6.dp))
        Icon(
            imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
            contentDescription = null,
            tint = palette.inkMuted,
            modifier = Modifier.size(18.dp)
        )
    }
}

@Composable
private fun SettingsSearchResultRow(
    entry: SettingsSearchEntry,
    onClick: () -> Unit
) {
    val palette = LocalSpinePalette.current
    val shape = RoundedCornerShape(16.dp)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(palette.glassSurface)
            .border(0.85.dp, palette.glassBorder, shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 13.dp, vertical = 11.dp)
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(palette.accentContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = categoryIcon(entry.category),
                contentDescription = null,
                tint = palette.onAccentContainer,
                modifier = Modifier.size(16.dp)
            )
        }
        Spacer(modifier = Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = entry.title,
                color = palette.ink,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(1.dp))
            Text(
                text = "${entry.category.title} · ${entry.subtitle}",
                color = palette.inkMuted,
                fontSize = 11.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Spacer(modifier = Modifier.width(6.dp))
        Icon(
            imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
            contentDescription = null,
            tint = palette.inkMuted,
            modifier = Modifier.size(16.dp)
        )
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
            .background(palette.glassCard)
            .border(0.9.dp, palette.glassBorder, shape)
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
        color = palette.accent,
        fontSize = 11.sp,
        letterSpacing = 1.5.sp,
        fontWeight = FontWeight.SemiBold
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
                checkedThumbColor = palette.onAccent,
                checkedTrackColor = palette.accent,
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
                thumbColor = palette.accent,
                activeTrackColor = palette.accent,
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
    val isDense = options.size >= 5
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(if (isDense) 4.dp else 6.dp)
    ) {
        options.forEach { (value, label) ->
            val isSelected = value == selected
            val shape = RoundedCornerShape(14.dp)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(shape)
                    .background(if (isSelected) palette.accentContainer else palette.glassSurface)
                    .border(
                        width = 1.dp,
                        color = if (isSelected) palette.accent.copy(alpha = 0.55f) else palette.glassBorder,
                        shape = shape
                    )
                    .clickable { onSelect(value) }
                    .padding(vertical = 10.dp, horizontal = 2.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = label,
                    color = if (isSelected) palette.onAccentContainer else palette.ink,
                    fontSize = if (isDense) 10.5.sp else 11.5.sp,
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

@Composable
private fun PickerSearchField(
    query: String,
    onQueryChange: (String) -> Unit
) {
    val palette = LocalSpinePalette.current
    val shape = RoundedCornerShape(14.dp)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(palette.glassSurface)
            .border(1.dp, palette.glassBorder, shape)
            .padding(horizontal = 12.dp, vertical = 9.dp)
    ) {
        Icon(
            imageVector = Icons.Outlined.Search,
            contentDescription = "Search apps",
            tint = palette.inkMuted,
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Box(modifier = Modifier.weight(1f)) {
            if (query.isEmpty()) {
                Text(
                    text = "Search apps…",
                    color = palette.inkMuted,
                    fontSize = 12.5.sp
                )
            }
            BasicTextField(
                value = query,
                onValueChange = onQueryChange,
                singleLine = true,
                textStyle = TextStyle(color = palette.ink, fontSize = 13.sp),
                cursorBrush = SolidColor(palette.ink),
                modifier = Modifier.fillMaxWidth()
            )
        }
        if (query.isNotEmpty()) {
            Icon(
                imageVector = Icons.Outlined.Close,
                contentDescription = "Clear search",
                tint = palette.inkMuted,
                modifier = Modifier
                    .size(16.dp)
                    .clickable { onQueryChange("") }
            )
        }
    }
}

@Composable
private fun NotificationBadgesSettingsCard(
    state: LauncherUiState,
    chromeAlpha: Float,
    onSetNotificationBadgeStyle: (NotificationBadgeStyle) -> Unit,
    onOpenNotificationAccess: () -> Unit
) {
    val palette = LocalSpinePalette.current
    val ctx = LocalContext.current
    var hasNotifAccess by remember(ctx) { mutableStateOf(SpineNotificationService.isAccessGranted(ctx)) }
    androidx.lifecycle.compose.LifecycleEventEffect(androidx.lifecycle.Lifecycle.Event.ON_RESUME) {
        hasNotifAccess = SpineNotificationService.isAccessGranted(ctx)
    }
    val totalBadges = remember(state.unreadCountsByPackage) {
        state.unreadCountsByPackage.values.sum()
    }
    val appCount = state.unreadCountsByPackage.size

    SettingsGroupCard(
        title = "NOTIFICATION BADGES ON ICONS",
        modifier = Modifier.alpha(chromeAlpha)
    ) {
        Text(
            text = when {
                state.notificationServiceConnected && totalBadges > 0 ->
                    "Connected ✓ • Tracking $totalBadges active notification${if (totalBadges == 1) "" else "s"} across $appCount app${if (appCount == 1) "" else "s"}."
                state.notificationServiceConnected ->
                    "Connected ✓ • Show live unread counts or subtle dots on your app icons."
                hasNotifAccess ->
                    "Notification Access is enabled, but Android unbound the listener after an update or restart. Tap below to reconnect live badges."
                else ->
                    "Enable Notification Access for this Spine build to display live badges."
            },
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
            selected = state.prefs.notificationBadgeStyle,
            onSelect = onSetNotificationBadgeStyle
        )
        if (!state.notificationServiceConnected && hasNotifAccess) {
            Spacer(modifier = Modifier.height(8.dp))
            ActionPill(
                label = "Reconnect Notification Service",
                onClick = { SpineNotificationService.ensureBoundOrRefresh(ctx) },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(6.dp))
            ActionPill(
                label = "Open Notification Access Settings →",
                onClick = onOpenNotificationAccess,
                modifier = Modifier.fillMaxWidth()
            )
        } else if (!state.notificationServiceConnected) {
            Spacer(modifier = Modifier.height(8.dp))
            ActionPill(
                label = "Enable Notification Access →",
                onClick = onOpenNotificationAccess,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun EnhancementsSettingsCard(
    state: LauncherUiState,
    chromeAlpha: Float,
    onSetLivingAmbientPillEnabled: (Boolean) -> Unit,
    onSetRadialEdgeWheelEnabled: (Boolean) -> Unit,
    onSetRadialEdgeWheelSide: (RailSide) -> Unit,
    onSetDepthClockEnabled: (Boolean) -> Unit
) {
    val prefs = state.prefs
    SettingsGroupCard(
        title = "ENHANCEMENTS & EDGE TOOLS",
        modifier = Modifier.alpha(chromeAlpha)
    ) {
        ToggleRow(
            title = "Top Living Ambient Pill",
            subtitle = "Shows live music waveform, focus timer & next meeting right below the clock",
            checked = prefs.livingAmbientPillEnabled,
            onCheckedChange = onSetLivingAmbientPillEnabled
        )
        ToggleRow(
            title = "Radial Thumb Edge Wheel",
            subtitle = "Swipe inward from the screen edge for Flashlight, Screenshot, Voice Note, DND & QR",
            checked = prefs.radialEdgeWheelEnabled,
            onCheckedChange = onSetRadialEdgeWheelEnabled
        )
        if (prefs.radialEdgeWheelEnabled) {
            Spacer(modifier = Modifier.height(4.dp))
            SegmentedRow(
                options = listOf(
                    RailSide.RIGHT to "Right Edge",
                    RailSide.LEFT to "Left Edge"
                ),
                selected = prefs.radialEdgeWheelSide,
                onSelect = onSetRadialEdgeWheelSide
            )
            Spacer(modifier = Modifier.height(4.dp))
        }
        ToggleRow(
            title = "3D Depth-Effect Clock (Obsidian Peaks)",
            subtitle = "Layers the glowing mountain peak subtly over the clock's bottom edge",
            checked = prefs.depthClockEnabled,
            onCheckedChange = onSetDepthClockEnabled
        )
    }
}


