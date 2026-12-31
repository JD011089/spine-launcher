package com.spinelauncher.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material.icons.outlined.Bedtime
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.Dialpad
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Layers
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material.icons.outlined.SystemUpdate
import androidx.compose.material.icons.outlined.TouchApp
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.Wallpaper
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.spinelauncher.LauncherUiState
import com.spinelauncher.data.AppLanguage
import com.spinelauncher.data.GlassMaterial
import com.spinelauncher.data.HomeLayout
import com.spinelauncher.data.IconColorStyle
import com.spinelauncher.data.IconShapeStyle
import com.spinelauncher.data.NotificationBadgeStyle
import com.spinelauncher.data.SettingsCategory
import com.spinelauncher.data.SettingsQuickAction
import com.spinelauncher.data.SettingsSearchIndex
import com.spinelauncher.data.TempUnit
import com.spinelauncher.data.ThemeMode
import com.spinelauncher.data.UpdateCheckResult
import com.spinelauncher.ui.theme.LocalSpinePalette
import com.spinelauncher.ui.theme.SpineText as Text

enum class EditorTab(val title: String, val icon: ImageVector) {
    LAYOUT("Layout", Icons.Outlined.Home),
    WEATHER("Weather", Icons.Outlined.WbSunny),
    ICONS("Icons", Icons.Outlined.Apps)
}

private enum class StudioSettingsTab(val label: String, val icon: ImageVector) {
    LOOK("Look", Icons.Outlined.Palette),
    ICONS("Icons", Icons.Outlined.Apps),
    HOME("Home", Icons.Outlined.Home),
    SYSTEM("System", Icons.Outlined.Settings)
}

internal val HomeLayout.displayName get() = when (this) {
    HomeLayout.THUMB_ARC -> "Thumb Arc"
    HomeLayout.NEBULA_CONSOLE -> "Nebula Console"
    HomeLayout.CRESCENT_BAR -> "Crescent Bar"
    HomeLayout.ORBIT_DIAL -> "Orbit Dial"
    HomeLayout.SPINE_RAIL -> "Spine Rail"
}

internal val settingsAccent: Color
    @Composable get() = if (LocalSpinePalette.current.isLight) Color(0xFF006C4C) else Color(0xFF9CF4CE)

@Composable
internal fun SettingsSwitch(checked: Boolean) {
    val light = LocalSpinePalette.current.isLight
    Box(
        Modifier
            .size(44.dp, 25.dp)
            .background(
                if (checked) settingsAccent else if (light) Color(0xFFADB7B2) else Color(0xFF55655E),
                CircleShape
            )
            .padding(3.dp),
        contentAlignment = if (checked) Alignment.CenterEnd else Alignment.CenterStart
    ) {
        Box(
            Modifier
                .size(19.dp)
                .background(if (checked && !light) Color(0xFF103326) else Color.White, CircleShape)
        )
    }
}

internal fun Modifier.settingAction(checked: Boolean?, action: () -> Unit): Modifier =
    if (checked == null) clickable(role = Role.Button, onClick = action)
    else semantics { toggleableState = ToggleableState(checked) }.clickable(role = Role.Switch, onClick = action)

/**
 * Option 3: One-Handed 4-Tab Studio Settings Hub (Look · Icons · Home · System).
 * Thumb-reachable bottom tabs, pinned live search bar, and spacious high-contrast cards
 * with live current-value pills and direct inline controls.
 */
@Composable
internal fun QuickSettings(
    state: LauncherUiState,
    callbacks: SpineSettingsCallbacks,
    openSubPage: (StudioSubPage) -> Unit,
    category: (SettingsCategory) -> Unit,
    edit: (EditorTab) -> Unit
) {
    val palette = LocalSpinePalette.current
    val light = palette.isLight
    val prefs = state.prefs
    val view = LocalView.current
    var query by remember { mutableStateOf("") }
    var activeTab by remember { mutableStateOf(StudioSettingsTab.ICONS) }
    val results = remember(query) { SettingsSearchIndex.search(query) }
    val mint = settingsAccent
    val updateAvailable = !com.spinelauncher.BuildConfig.IS_PLAY_BUILD &&
        state.updateCheckResult is UpdateCheckResult.UpdateAvailable

    BackHandler(enabled = query.isNotBlank()) { query = "" }

    val background = if (light) listOf(Color(0xFFEEF5F0), Color(0xFFF7F6F1), Color(0xFFDFEEE5))
    else listOf(Color(0xFF0E1A16), Color(0xFF132620), Color(0xFF0A1411))

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(background))
            .pointerInput(Unit) { }
            .systemBarsPadding()
            .imePadding()
    ) {
        // Header + Pinned Search Bar
        Column(Modifier.padding(horizontal = 16.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 58.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        text = "Spine Settings",
                        color = palette.ink,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (updateAvailable) "Update available · ${state.appVersionName}" else "${state.appVersionName} · ${prefs.homeLayout.displayName}",
                        color = if (updateAvailable) mint else palette.inkMuted,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
                IconButton(onClick = callbacks.onClose) {
                    Icon(Icons.Outlined.Close, "Close settings", Modifier.size(26.dp), tint = palette.ink)
                }
            }
            SettingsSearchBar(query) { query = it }
            Spacer(Modifier.height(6.dp))
        }

        // Scrollable Content Area (Search Results OR Active Bottom Tab)
        key(query.isBlank(), activeTab) {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 16.dp),
                contentPadding = PaddingValues(top = 6.dp, bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (query.isNotBlank()) {
                    if (results.isEmpty()) {
                        item {
                            Text("No matching settings", Modifier.padding(16.dp), color = palette.inkMuted)
                        }
                    }
                    items(results, key = { it.id }) { entry ->
                        SettingsSearchResultRow(entry) {
                            query = ""
                            when (entry.quickAction) {
                                SettingsQuickAction.MANAGE_HIDDEN_APPS -> callbacks.onManageHiddenApps(true)
                                SettingsQuickAction.MANAGE_MINDFUL_APPS -> callbacks.onManageMindfulApps(true)
                                SettingsQuickAction.MANAGE_ANCHORS -> if (prefs.homeLayout == HomeLayout.SPINE_RAIL)
                                    callbacks.onManageAnchors(true) else openSubPage(StudioSubPage.DECKS_WIDGETS)
                                SettingsQuickAction.PICK_PREFERRED_MUSIC_APP -> callbacks.onPickPreferredMusicApp()
                                SettingsQuickAction.PICK_PREFERRED_WEATHER_APP -> callbacks.onPickPreferredWeatherApp()
                                SettingsQuickAction.OPEN_CATEGORY -> openSubPage(mapSearchEntryToSubPage(entry.id, entry.category))
                            }
                        }
                    }
                    return@LazyColumn
                }

                when (activeTab) {
                    StudioSettingsTab.LOOK -> {
                        item {
                            StudioSectionRow(
                                icon = Icons.Outlined.Wallpaper,
                                tint = Color(0xFF38BDF8),
                                title = "Wallpaper & Day/Night Pair",
                                subtitle = if (prefs.useSystemWallpaper) "Android System Wallpaper" else state.activeStudioWallpaper.title,
                                pill = "Change",
                                onClick = { openSubPage(StudioSubPage.WALLPAPER) }
                            )
                        }
                        item {
                            StudioCardContainer {
                                Text("Glass Material", color = palette.ink, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                                Spacer(Modifier.height(2.dp))
                                Text("System-wide optical translucency across home & T9", color = palette.inkMuted, fontSize = 12.sp)
                                Spacer(Modifier.height(10.dp))
                                StudioInlineChips(
                                    options = listOf(
                                        GlassMaterial.LIQUID_CRYSTAL to "Liquid Crystal",
                                        GlassMaterial.GHOST_CLEAR to "Ghost Clear",
                                        GlassMaterial.FROSTED to "Frosted"
                                    ),
                                    selected = prefs.glassMaterial,
                                    onSelect = {
                                        SpineHaptics.tick(view)
                                        callbacks.onSetGlassMaterial(it)
                                    }
                                )
                            }
                        }
                        item {
                            StudioSectionRow(
                                icon = Icons.Outlined.Schedule,
                                tint = Color(0xFFFBBF24),
                                title = "Living Clock World",
                                subtitle = prefs.clockStyle.label,
                                pill = "Customize",
                                onClick = { openSubPage(StudioSubPage.CLOCK) }
                            )
                        }
                        item {
                            StudioSectionRow(
                                icon = Icons.Outlined.Dialpad,
                                tint = Color(0xFFA78BFA),
                                title = "T9 Menu Theme",
                                subtitle = prefs.t9ThemeStyle.label,
                                pill = "Customize",
                                onClick = { openSubPage(StudioSubPage.T9_THEME) }
                            )
                        }
                        item {
                            StudioToggleRow(
                                icon = Icons.Outlined.DarkMode,
                                tint = Color(0xFF818CF8),
                                title = "Dark Mode",
                                subtitle = when (prefs.themeMode) {
                                    ThemeMode.AUTO_WALLPAPER -> "Auto · Following system schedule"
                                    ThemeMode.DARK -> "Forced Dark"
                                    ThemeMode.LIGHT -> "Forced Light"
                                },
                                checked = !light,
                                onToggle = {
                                    SpineHaptics.tick(view)
                                    callbacks.onSetThemeMode(if (light) ThemeMode.DARK else ThemeMode.LIGHT)
                                }
                            )
                        }
                        item {
                            StudioSectionRow(
                                icon = Icons.Outlined.Share,
                                tint = mint,
                                title = "Share Spine Setup",
                                subtitle = "Generate a QR Setup Card or import a code",
                                pill = "Open",
                                onClick = {
                                    SpineHaptics.tick(view)
                                    callbacks.onOpenShareSetup()
                                }
                            )
                        }
                    }

                    StudioSettingsTab.ICONS -> {
                        item {
                            val isPlay = com.spinelauncher.BuildConfig.IS_PLAY_BUILD
                            StudioSectionRow(
                                icon = Icons.Outlined.Storefront,
                                tint = Color(0xFF34D399),
                                title = if (isPlay) "Studio Theme Bundles" else "Spine Icon Store",
                                subtitle = if (isPlay) "Apply 6 built-in 3D Day/Night worlds, clocks & T9 themes" else "Browse & download 6 official 3D Day/Night bundles",
                                pill = if (isPlay) "Browse" else "Open Store",
                                highlighted = true,
                                onClick = {
                                    SpineHaptics.confirm(view)
                                    callbacks.onOpenIconStore()
                                }
                            )
                        }
                        item {
                            StudioCardContainer {
                                Text("Icon Shape", color = palette.ink, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                                Spacer(Modifier.height(2.dp))
                                Text("Applies edge-to-edge across all 5 layouts", color = palette.inkMuted, fontSize = 12.sp)
                                Spacer(Modifier.height(10.dp))
                                StudioInlineChips(
                                    options = listOf(
                                        IconShapeStyle.CIRCLE to "Circle",
                                        IconShapeStyle.SQUIRCLE to "Squircle",
                                        IconShapeStyle.SCULPTED_LEAF to "Leaf",
                                        IconShapeStyle.CHAMFERED to "Chamfer",
                                        IconShapeStyle.SOFT_HEX to "Hex"
                                    ),
                                    selected = prefs.iconShapeStyle,
                                    onSelect = {
                                        SpineHaptics.tick(view)
                                        callbacks.onSetIconShapeStyle(it)
                                    }
                                )
                            }
                        }
                        item {
                            val activePackLabel = state.installedIconPacks
                                .firstOrNull { it.packageName == prefs.iconPackPackage }?.label
                                ?: "Built-in Spine Vectors"
                            val finishLabel = when (prefs.iconColorStyle) {
                                IconColorStyle.ORIGINAL_COLOR -> "Original"
                                IconColorStyle.MONOCHROME -> "Monochrome"
                                IconColorStyle.STAINED_GLASS -> "Stained Glass"
                                IconColorStyle.JEWEL_RIM -> "Jewel Rim"
                                IconColorStyle.VIVID_DUOTONE -> "Duotone"
                            }
                            StudioSectionRow(
                                icon = Icons.Outlined.Apps,
                                tint = Color(0xFF38BDF8),
                                title = "Installed Packs & Color Finish",
                                subtitle = "$activePackLabel · $finishLabel",
                                pill = "Configure",
                                onClick = { openSubPage(StudioSubPage.ICON_PACKS) }
                            )
                        }
                        item {
                            StudioSectionRow(
                                icon = Icons.Outlined.Tune,
                                tint = Color(0xFFF59E0B),
                                title = "Icons, Sizes & Live Editor",
                                subtitle = "${prefs.iconSizeDp.toInt()} dp · Shape, spacing & glass strength",
                                pill = "Adjust",
                                onClick = { openSubPage(StudioSubPage.ICONS_SIZES) }
                            )
                        }
                        item {
                            val badgeLabel = when (prefs.notificationBadgeStyle) {
                                NotificationBadgeStyle.COUNT -> "Unread Numbers"
                                NotificationBadgeStyle.DOT -> "Subtle Dots"
                                NotificationBadgeStyle.OFF -> "Off"
                            }
                            StudioSectionRow(
                                icon = Icons.Outlined.Notifications,
                                tint = Color(0xFFFB7185),
                                title = "Notification Badges",
                                subtitle = "Style: $badgeLabel",
                                pill = "Edit",
                                onClick = { openSubPage(StudioSubPage.BADGES) }
                            )
                        }
                        item {
                            StudioToggleRow(
                                icon = Icons.Outlined.Apps,
                                tint = Color(0xFF94A3B8),
                                title = "Show App Names Under Icons",
                                subtitle = "Clean labels tucked neatly below each icon",
                                checked = prefs.showAppLabels,
                                onToggle = {
                                    SpineHaptics.tick(view)
                                    callbacks.onSetShowAppLabels(!prefs.showAppLabels)
                                }
                            )
                        }
                    }

                    StudioSettingsTab.HOME -> {
                        item {
                            StudioSectionRow(
                                icon = Icons.Outlined.Home,
                                tint = mint,
                                title = "Home Layout & Live Editor",
                                subtitle = prefs.homeLayout.displayName,
                                pill = "Switch",
                                onClick = { openSubPage(StudioSubPage.LAYOUT) }
                            )
                        }
                        item {
                            StudioSectionRow(
                                icon = Icons.Outlined.Layers,
                                tint = Color(0xFF38BDF8),
                                title = "Decks, Widgets & Quick Actions",
                                subtitle = "Daily / Work / Chill apps, Smart Auto-Decks & widgets",
                                pill = "Edit",
                                onClick = { openSubPage(StudioSubPage.DECKS_WIDGETS) }
                            )
                        }
                        item {
                            StudioSectionRow(
                                icon = Icons.Outlined.Bedtime,
                                tint = Color(0xFFF43F5E),
                                title = "Preview Spine Standby (4 Worlds)",
                                subtitle = "Astrolabe · Vinyl · Split-Flap · Pulse + 3 AM Sleep Shield",
                                pill = "Preview",
                                highlighted = true,
                                onClick = {
                                    SpineHaptics.confirm(view)
                                    callbacks.onPreviewStandby()
                                }
                            )
                        }
                        item {
                            StudioSectionRow(
                                icon = Icons.Outlined.Bolt,
                                tint = Color(0xFFFBBF24),
                                title = "Charging Animation & Lock-Screen Saver",
                                subtitle = if (prefs.chargingAnimationEnabled) "Animation on · Configure Android Screen Saver" else "Animation off · Configure Android Screen Saver",
                                pill = "Setup",
                                onClick = { openSubPage(StudioSubPage.STANDBY_CHARGING) }
                            )
                        }
                        item {
                            StudioToggleRow(
                                icon = Icons.Outlined.RadioButtonUnchecked,
                                tint = Color(0xFF2DD4BF),
                                title = "Living Halo Ring",
                                subtitle = "Live glowing ring around Center Dome for Music, Timer & Devices",
                                checked = prefs.haloRingEnabled,
                                onToggle = {
                                    SpineHaptics.tick(view)
                                    callbacks.onSetHaloRingEnabled(!prefs.haloRingEnabled)
                                }
                            )
                        }
                        item {
                            val cityLabel = prefs.weatherCity.ifBlank { state.weather?.locationName ?: "Set location" }
                            val unitLabel = if (prefs.tempUnit == TempUnit.FAHRENHEIT) "°F" else "°C"
                            StudioSectionRow(
                                icon = Icons.Outlined.TouchApp,
                                tint = Color(0xFF60A5FA),
                                title = "Gestures & Weather",
                                subtitle = "$cityLabel · $unitLabel · Swipe & Double-Tap gestures",
                                pill = "Configure",
                                onClick = { openSubPage(StudioSubPage.GESTURES_WEATHER) }
                            )
                        }
                    }

                    StudioSettingsTab.SYSTEM -> {
                        item {
                            StudioSectionRow(
                                icon = Icons.Outlined.Shield,
                                tint = Color(0xFFA78BFA),
                                title = "T9 Drawer, Privacy & Profiles",
                                subtitle = "Permissions health, hidden apps, Mindful Pause & Work/Private",
                                pill = "Manage",
                                onClick = { openSubPage(StudioSubPage.PRIVACY_PROFILES) }
                            )
                        }
                        item {
                            StudioSectionRow(
                                icon = Icons.Outlined.MusicNote,
                                tint = Color(0xFFFB923C),
                                title = "Preferred Music App",
                                subtitle = state.preferredMusicApp?.label ?: "Tap to choose default music player",
                                pill = "Pick",
                                onClick = {
                                    SpineHaptics.tick(view)
                                    callbacks.onPickPreferredMusicApp()
                                }
                            )
                        }
                        item {
                            StudioSectionRow(
                                icon = Icons.Outlined.WbSunny,
                                tint = Color(0xFF38BDF8),
                                title = "Preferred Weather App",
                                subtitle = state.preferredWeatherAppLabel ?: "Tap to choose default weather app",
                                pill = "Pick",
                                onClick = {
                                    SpineHaptics.tick(view)
                                    callbacks.onPickPreferredWeatherApp()
                                }
                            )
                        }
                        item {
                            val langLabel = when (prefs.appLanguage) {
                                AppLanguage.SYSTEM -> "System Default (Auto)"
                                AppLanguage.ENGLISH -> "English"
                                AppLanguage.SPANISH -> "Español"
                            }
                            StudioSectionRow(
                                icon = Icons.Outlined.Language,
                                tint = Color(0xFF34D399),
                                title = "Language",
                                subtitle = langLabel,
                                pill = "Change",
                                onClick = { openSubPage(StudioSubPage.LANGUAGE) }
                            )
                        }
                        item {
                            val isPlay = com.spinelauncher.BuildConfig.IS_PLAY_BUILD
                            StudioSectionRow(
                                icon = Icons.Outlined.SystemUpdate,
                                tint = if (updateAvailable) Color(0xFF34D399) else Color(0xFF94A3B8),
                                title = if (isPlay) "Backup, What's New & About" else "Updates, Backup & About",
                                subtitle = when {
                                    isPlay -> "${state.appVersionName} · Managed by Google Play · Export JSON"
                                    updateAvailable -> "New GitHub release ready to install!"
                                    else -> "${state.appVersionName} · What's New · Export JSON"
                                },
                                pill = if (updateAvailable) "Update" else "Open",
                                highlighted = updateAvailable,
                                onClick = { openSubPage(StudioSubPage.UPDATES_BACKUP) }
                            )
                        }
                    }
                }
            }
        }

        // Thumb-Reachable 4-Tab Bottom Bar (Look · Icons · Home · System)
        val barBg = if (light) Color(0xEBFFFFFF) else Color(0xEB0A1210)
        val barBorder = if (light) Color(0x1A0F172A) else Color(0x26FFFFFF)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(barBg)
                .border(0.75.dp, barBorder)
                .padding(horizontal = 10.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            StudioSettingsTab.entries.forEach { tab ->
                val selected = tab == activeTab && query.isBlank()
                val showDot = tab == StudioSettingsTab.SYSTEM && updateAvailable
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (selected) mint.copy(alpha = if (light) 0.16f else 0.22f) else Color.Transparent)
                        .clickable {
                            SpineHaptics.tick(view)
                            query = ""
                            activeTab = tab
                        }
                        .padding(vertical = 7.dp)
                ) {
                    Box {
                        Icon(
                            imageVector = tab.icon,
                            contentDescription = tab.label,
                            tint = if (selected) mint else palette.inkMuted,
                            modifier = Modifier.size(21.dp)
                        )
                        if (showDot) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .align(Alignment.TopEnd)
                                    .clip(CircleShape)
                                    .background(Color(0xFF34D399))
                            )
                        }
                    }
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = tab.label,
                        color = if (selected) mint else palette.inkMuted,
                        fontSize = 11.sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

internal fun mapSearchEntryToSubPage(entryId: String, category: SettingsCategory): StudioSubPage = when {
    entryId.contains("clock", ignoreCase = true) || entryId.contains("ambient", ignoreCase = true) -> StudioSubPage.CLOCK
    entryId.contains("t9", ignoreCase = true) || entryId.contains("drawer", ignoreCase = true) -> StudioSubPage.T9_THEME
    entryId.contains("badge", ignoreCase = true) || entryId.contains("notif", ignoreCase = true) -> StudioSubPage.BADGES
    entryId.contains("pack", ignoreCase = true) || entryId.contains("color", ignoreCase = true) -> StudioSubPage.ICON_PACKS
    entryId.contains("size", ignoreCase = true) || entryId.contains("shape", ignoreCase = true) || entryId.contains("label", ignoreCase = true) -> StudioSubPage.ICONS_SIZES
    entryId.contains("layout", ignoreCase = true) || entryId.contains("rail", ignoreCase = true) || entryId.contains("status", ignoreCase = true) -> StudioSubPage.LAYOUT
    entryId.contains("standby", ignoreCase = true) || entryId.contains("charg", ignoreCase = true) || entryId.contains("halo", ignoreCase = true) -> StudioSubPage.STANDBY_CHARGING
    entryId.contains("lang", ignoreCase = true) -> StudioSubPage.LANGUAGE
    entryId.contains("perm", ignoreCase = true) || entryId.contains("priv", ignoreCase = true) || entryId.contains("work", ignoreCase = true) || entryId.contains("hidden", ignoreCase = true) -> StudioSubPage.PRIVACY_PROFILES
    else -> when (category) {
        SettingsCategory.APPEARANCE -> StudioSubPage.WALLPAPER
        SettingsCategory.ICONS_SIZES -> StudioSubPage.ICONS_SIZES
        SettingsCategory.HOME_DECKS -> StudioSubPage.DECKS_WIDGETS
        SettingsCategory.GESTURES_WEATHER -> StudioSubPage.GESTURES_WEATHER
        SettingsCategory.DRAWER_PRIVACY -> StudioSubPage.PRIVACY_PROFILES
        SettingsCategory.SYSTEM_UPDATES -> StudioSubPage.UPDATES_BACKUP
    }
}

@Composable
internal fun StudioCardContainer(content: @Composable () -> Unit) {
    val light = LocalSpinePalette.current.isLight
    val shape = RoundedCornerShape(18.dp)
    val fill = if (light) Color.White.copy(alpha = 0.88f) else Color.White.copy(alpha = 0.085f)
    val border = if (light) Color(0x18002518) else Color(0x28D3FBE8)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(fill)
            .border(1.dp, border, shape)
            .padding(horizontal = 15.dp, vertical = 13.dp)
    ) {
        content()
    }
}

@Composable
internal fun StudioSectionRow(
    icon: ImageVector,
    tint: Color,
    title: String,
    subtitle: String,
    pill: String,
    highlighted: Boolean = false,
    onClick: () -> Unit
) {
    val palette = LocalSpinePalette.current
    val light = palette.isLight
    val shape = RoundedCornerShape(18.dp)
    val fill = if (light) Color.White.copy(alpha = 0.88f) else Color.White.copy(alpha = 0.085f)
    val border = if (highlighted) tint.copy(alpha = 0.65f) else if (light) Color(0x18002518) else Color(0x28D3FBE8)
    val mint = settingsAccent

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(fill)
            .border(if (highlighted) 1.25.dp else 1.dp, border, shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 13.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(tint.copy(alpha = if (light) 0.16f else 0.22f))
        ) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = title,
                color = palette.ink,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = subtitle,
                color = palette.inkMuted,
                fontSize = 12.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
        Spacer(Modifier.width(8.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .clip(RoundedCornerShape(999.dp))
                .background(if (highlighted) mint else mint.copy(alpha = if (light) 0.14f else 0.18f))
                .padding(horizontal = 10.dp, vertical = 5.dp)
        ) {
            Text(
                text = pill,
                color = if (highlighted) (if (light) Color.White else Color(0xFF0A241A)) else mint,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
            Icon(
                imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                contentDescription = null,
                tint = if (highlighted) (if (light) Color.White else Color(0xFF0A241A)) else mint,
                modifier = Modifier.size(14.dp)
            )
        }
    }
}

@Composable
internal fun StudioToggleRow(
    icon: ImageVector,
    tint: Color,
    title: String,
    subtitle: String,
    checked: Boolean,
    onToggle: () -> Unit
) {
    val palette = LocalSpinePalette.current
    val light = palette.isLight
    val shape = RoundedCornerShape(18.dp)
    val fill = if (light) Color.White.copy(alpha = 0.88f) else Color.White.copy(alpha = 0.085f)
    val border = if (light) Color(0x18002518) else Color(0x28D3FBE8)

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(fill)
            .border(1.dp, border, shape)
            .settingAction(checked, onToggle)
            .padding(horizontal = 14.dp, vertical = 13.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(tint.copy(alpha = if (light) 0.16f else 0.22f))
        ) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(title, color = palette.ink, fontSize = 15.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Spacer(Modifier.height(2.dp))
            Text(subtitle, color = palette.inkMuted, fontSize = 12.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
        }
        Spacer(Modifier.width(8.dp))
        SettingsSwitch(checked)
    }
}

@Composable
internal fun <T> StudioInlineChips(
    options: List<Pair<T, String>>,
    selected: T,
    onSelect: (T) -> Unit
) {
    val palette = LocalSpinePalette.current
    val light = palette.isLight
    val mint = settingsAccent
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        options.forEach { (value, label) ->
            val active = value == selected
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(11.dp))
                    .background(
                        if (active) mint else if (light) Color(0x140F172A) else Color(0x1CFFFFFF)
                    )
                    .clickable { onSelect(value) }
                    .padding(horizontal = 4.dp, vertical = 8.dp)
            ) {
                Text(
                    text = label,
                    color = if (active) (if (light) Color.White else Color(0xFF0A241A)) else palette.ink,
                    fontSize = 11.sp,
                    fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
