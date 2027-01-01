package com.spinelauncher.ui.components

import android.content.Intent
import android.provider.Settings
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material.icons.outlined.Bedtime
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.BugReport
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.CloudDownload
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.Dialpad
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.HourglassBottom
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Layers
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.Smartphone
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material.icons.outlined.SystemUpdate
import androidx.compose.material.icons.outlined.TouchApp
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.Upload
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material.icons.outlined.Wallpaper
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material.icons.outlined.Widgets
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.spinelauncher.LauncherUiState
import com.spinelauncher.data.AppLanguage
import com.spinelauncher.data.CanvasMode
import com.spinelauncher.data.ClockStyle
import com.spinelauncher.data.DrawerMode
import com.spinelauncher.data.ExpressiveHomeWidget
import com.spinelauncher.data.HomeLayout
import com.spinelauncher.data.IconColorStyle
import com.spinelauncher.data.IconRenderStyle
import com.spinelauncher.data.IconShapeStyle
import com.spinelauncher.data.LatestReleaseNotes
import com.spinelauncher.data.MonochromeIconCache
import com.spinelauncher.data.NotificationBadgeStyle
import com.spinelauncher.data.QuickActionType
import com.spinelauncher.data.RailSide
import com.spinelauncher.data.StudioWallpaper
import com.spinelauncher.data.StudioWallpaperTarget
import com.spinelauncher.data.T9Option
import com.spinelauncher.data.T9ThemeStyle
import com.spinelauncher.data.TempUnit
import com.spinelauncher.data.ThemeMode
import com.spinelauncher.data.UpdateCheckResult
import com.spinelauncher.ui.theme.LocalSpinePalette
import com.spinelauncher.ui.theme.SpineArchitecturalBackdrop
import com.spinelauncher.ui.theme.SpineText as Text
import kotlin.math.roundToInt

/**
 * Dedicated, single-purpose Liquid Crystal Studio sub-pages opened from the 4-Tab Studio Hub.
 * Each page is implemented in its own focused composable for clarity and low DEX register counts.
 */
enum class StudioSubPage(val tabLabel: String, val title: String) {
    WALLPAPER("Look", "Wallpaper & Day/Night Pair"),
    CLOCK("Look", "Living Clock World"),
    T9_THEME("Look", "T9 Menu & Search"),
    ICON_PACKS("Icons", "Icon Packs & Finish"),
    ICONS_SIZES("Icons", "Icons & Sizes"),
    BADGES("Icons", "Notification Badges"),
    LAYOUT("Home", "Home Layout"),
    DECKS_WIDGETS("Home", "Decks, Widgets & Actions"),
    STANDBY_CHARGING("Home", "Standby & Charging"),
    GESTURES_WEATHER("Home", "Gestures & Weather"),
    PRIVACY_PROFILES("System", "Privacy & Permissions"),
    LANGUAGE("System", "Language"),
    UPDATES_BACKUP("System", "Updates, Backup & About")
}

@Composable
internal fun SpineSettingsSubPageHost(
    page: StudioSubPage,
    state: LauncherUiState,
    iconCache: MonochromeIconCache,
    callbacks: SpineSettingsCallbacks,
    onBack: () -> Unit,
    onEditHome: (EditorTab) -> Unit
) {
    val palette = LocalSpinePalette.current
    val light = palette.isLight
    val mint = settingsAccent
    val view = LocalView.current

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
        // Sub-Page Studio Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp)
                .heightIn(min = 52.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(if (light) Color.White.copy(alpha = 0.85f) else Color.White.copy(alpha = 0.10f))
                    .border(1.dp, if (light) Color(0x1A002518) else Color(0x28D3FBE8), CircleShape)
                    .clickable {
                        SpineHaptics.tick(view)
                        onBack()
                    },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                    contentDescription = "Back",
                    tint = palette.ink,
                    modifier = Modifier.size(21.dp)
                )
            }
            Column(Modifier.weight(1f)) {
                Text(
                    text = "${page.tabLabel.uppercase()} TAB",
                    color = mint,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
                Text(
                    text = page.title,
                    color = palette.ink,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            IconButton(onClick = callbacks.onClose) {
                Icon(Icons.Outlined.Close, "Close settings", Modifier.size(24.dp), tint = palette.ink)
            }
        }

        // Focused Sub-Page Content
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(top = 4.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(11.dp)
        ) {
            when (page) {
                StudioSubPage.WALLPAPER -> item { WallpaperSubPage(state, callbacks) }
                StudioSubPage.CLOCK -> item { ClockSubPage(state, callbacks) }
                StudioSubPage.T9_THEME -> item { T9ThemeSubPage(state, callbacks) }
                StudioSubPage.ICON_PACKS -> item { IconPacksSubPage(state, iconCache, callbacks) }
                StudioSubPage.ICONS_SIZES -> item { IconsSizesSubPage(state, iconCache, callbacks, onEditHome) }
                StudioSubPage.BADGES -> item { BadgesSubPage(state, iconCache, callbacks) }
                StudioSubPage.LAYOUT -> item { LayoutSubPage(state, callbacks, onEditHome) }
                StudioSubPage.DECKS_WIDGETS -> item { DecksWidgetsSubPage(state, callbacks) }
                StudioSubPage.STANDBY_CHARGING -> item { StandbyChargingSubPage(state, callbacks) }
                StudioSubPage.GESTURES_WEATHER -> item { GesturesWeatherSubPage(state, callbacks, onEditHome) }
                StudioSubPage.PRIVACY_PROFILES -> item { PrivacyProfilesSubPage(state, callbacks) }
                StudioSubPage.LANGUAGE -> item { LanguageSubPage(state, callbacks) }
                StudioSubPage.UPDATES_BACKUP -> item { UpdatesBackupSubPage(state, callbacks) }
            }
        }
    }
}

/* ============================================================================
 * 1. LOOK — WALLPAPER & DAY/NIGHT PAIR
 * ========================================================================== */
@Composable
private fun WallpaperSubPage(state: LauncherUiState, callbacks: SpineSettingsCallbacks) {
    val palette = LocalSpinePalette.current
    val prefs = state.prefs
    val mint = settingsAccent
    val view = LocalView.current

    Column(verticalArrangement = Arrangement.spacedBy(11.dp)) {
        // Live Wallpaper Stage
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(136.dp)
                .clip(RoundedCornerShape(22.dp))
                .border(1.dp, mint.copy(alpha = 0.45f), RoundedCornerShape(22.dp))
        ) {
            SpineArchitecturalBackdrop(
                isLight = palette.isLight,
                wallpaper = state.activeStudioWallpaper,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(Color.Black.copy(alpha = 0.15f), Color.Black.copy(alpha = 0.62f))
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(14.dp)
            ) {
                Text(
                    text = if (prefs.useSystemWallpaper) "SYSTEM WALLPAPER" else "ACTIVE STUDIO WORLD",
                    color = Color(0xFF9CF4CE),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = if (prefs.useSystemWallpaper) "Android System Wallpaper" else state.activeStudioWallpaper.title,
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = if (prefs.autoDayNightWallpaperPair) "Auto Day / Night pair synced with theme" else state.activeStudioWallpaper.subtitle,
                    color = Color.White.copy(alpha = 0.82f),
                    fontSize = 12.sp
                )
            }
        }

        // Theme Mode
        StudioCardContainer {
            Text("Theme Mode", color = palette.ink, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(2.dp))
            Text("Switch between Automatic, Light, or Dark appearance", color = palette.inkMuted, fontSize = 12.sp)
            Spacer(Modifier.height(10.dp))
            StudioInlineChips(
                options = listOf(
                    ThemeMode.AUTO_WALLPAPER to "Auto",
                    ThemeMode.LIGHT to "Light",
                    ThemeMode.DARK to "Dark"
                ),
                selected = prefs.themeMode,
                onSelect = {
                    SpineHaptics.tick(view)
                    callbacks.onSetThemeMode(it)
                }
            )
        }

        // Use Spine Studio vs System Wallpaper
        StudioToggleRow(
            icon = Icons.Outlined.Wallpaper,
            tint = Color(0xFF38BDF8),
            title = "Use Android System Wallpaper",
            subtitle = "Turn off to use Spine Studio animated & Day/Night worlds",
            checked = prefs.useSystemWallpaper,
            onToggle = {
                SpineHaptics.tick(view)
                callbacks.onSetUseSystemWallpaper(!prefs.useSystemWallpaper)
            }
        )

        if (prefs.useSystemWallpaper) {
            StudioSectionRow(
                icon = Icons.Outlined.PhotoLibrary,
                tint = mint,
                title = "Open Android Wallpaper Picker",
                subtitle = "Choose any photo or live wallpaper from your device",
                pill = "Open",
                onClick = callbacks.onOpenSystemWallpaperPicker
            )
        } else {
            StudioToggleRow(
                icon = Icons.Outlined.DarkMode,
                tint = Color(0xFF818CF8),
                title = "Auto Day / Night Wallpaper Pair",
                subtitle = "Automatically swap wallpaper & icons between Light and Dark mode",
                checked = prefs.autoDayNightWallpaperPair,
                onToggle = {
                    SpineHaptics.tick(view)
                    callbacks.onSetAutoDayNightWallpaperPair(!prefs.autoDayNightWallpaperPair)
                }
            )

            if (prefs.autoDayNightWallpaperPair) {
                StudioWallpaperStripCard(
                    title = "Daytime Wallpaper (Light Mode)",
                    wallpapers = StudioWallpaper.entries,
                    selected = prefs.lightStudioWallpaper,
                    previewLight = true,
                    onSelect = {
                        SpineHaptics.tick(view)
                        callbacks.onSetLightStudioWallpaper(it)
                    }
                )
                val darkOptions = remember { StudioWallpaper.entries.filter { !it.alwaysLight } }
                StudioWallpaperStripCard(
                    title = "Nighttime Wallpaper (Dark Mode)",
                    wallpapers = darkOptions,
                    selected = prefs.darkStudioWallpaper,
                    previewLight = false,
                    onSelect = {
                        SpineHaptics.tick(view)
                        callbacks.onSetDarkStudioWallpaper(it)
                    }
                )
                StudioCardContainer {
                    Text("Custom Day / Night Photos", color = palette.ink, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        StudioActionButton(
                            label = if (state.hasCustomDayPhoto) "Change Day Photo" else "Pick Day Photo",
                            highlighted = false,
                            modifier = Modifier.weight(1f),
                            onClick = callbacks.onPickDayPhoto
                        )
                        StudioActionButton(
                            label = if (state.hasCustomNightPhoto) "Change Night Photo" else "Pick Night Photo",
                            highlighted = false,
                            modifier = Modifier.weight(1f),
                            onClick = callbacks.onPickNightPhoto
                        )
                    }
                }
            } else {
                StudioWallpaperStripCard(
                    title = "Studio Worlds & Bundles",
                    wallpapers = StudioWallpaper.entries,
                    selected = prefs.studioWallpaper,
                    previewLight = palette.isLight,
                    onSelect = {
                        SpineHaptics.tick(view)
                        callbacks.onSetStudioWallpaper(it)
                    }
                )
            }

            // Apply to System Home / Lock
            StudioCardContainer {
                Text("Apply Active World to Android", color = palette.ink, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(2.dp))
                Text("Set this Studio wallpaper on your Home or Lock screen", color = palette.inkMuted, fontSize = 12.sp)
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                    StudioWallpaperTarget.entries.forEach { target ->
                        StudioActionButton(
                            label = target.label,
                            highlighted = prefs.studioWallpaperTarget == target,
                            modifier = Modifier.weight(1f),
                            onClick = {
                                SpineHaptics.confirm(view)
                                callbacks.onApplyStudioWallpaperTo(target)
                            }
                        )
                    }
                }
            }
        }

        StudioToggleRow(
            icon = Icons.Outlined.Palette,
            tint = Color(0xFF34D399),
            title = "Material You Accent",
            subtitle = "Tint glass highlights from your active wallpaper palette",
            checked = prefs.materialYouEnabled,
            onToggle = {
                SpineHaptics.tick(view)
                callbacks.onSetMaterialYouEnabled(!prefs.materialYouEnabled)
            }
        )

        StudioToggleRow(
            icon = Icons.Outlined.WbSunny,
            tint = Color(0xFFF59E0B),
            title = "Wallpaper Contrast Vignette",
            subtitle = "Soft edge shading so clocks and icons always stay crisp",
            checked = prefs.wallpaperVignette,
            onToggle = {
                SpineHaptics.tick(view)
                callbacks.onSetWallpaperVignette(!prefs.wallpaperVignette)
            }
        )
    }
}

@Composable
private fun StudioWallpaperStripCard(
    title: String,
    wallpapers: List<StudioWallpaper>,
    selected: StudioWallpaper,
    previewLight: Boolean,
    onSelect: (StudioWallpaper) -> Unit
) {
    val palette = LocalSpinePalette.current
    val mint = settingsAccent
    StudioCardContainer {
        Text(title, color = palette.ink, fontSize = 14.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(10.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            items(wallpapers, key = { "${title}_${it.name}" }) { wp ->
                val isSelected = wp == selected
                val cardShape = RoundedCornerShape(16.dp)
                Column(
                    modifier = Modifier
                        .width(108.dp)
                        .clip(cardShape)
                        .background(if (palette.isLight) Color(0x10000000) else Color(0x16FFFFFF))
                        .border(if (isSelected) 2.dp else 1.dp, if (isSelected) mint else palette.glassBorder, cardShape)
                        .clickable { onSelect(wp) }
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(66.dp)
                            .clip(RoundedCornerShape(topStart = 15.dp, topEnd = 15.dp))
                    ) {
                        SpineArchitecturalBackdrop(
                            isLight = previewLight,
                            wallpaper = wp,
                            modifier = Modifier.fillMaxSize()
                        )
                        if (isSelected) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(6.dp)
                                    .size(20.dp)
                                    .clip(CircleShape)
                                    .background(mint),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Outlined.Check,
                                    contentDescription = "Selected",
                                    tint = if (palette.isLight) Color.White else Color(0xFF0A241A),
                                    modifier = Modifier.size(12.dp)
                                )
                            }
                        }
                    }
                    Text(
                        text = wp.title,
                        color = palette.ink,
                        fontSize = 11.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                    )
                }
            }
        }
    }
}

/* ============================================================================
 * 2. LOOK — LIVING CLOCK WORLD
 * ========================================================================== */
@Composable
private fun ClockSubPage(state: LauncherUiState, callbacks: SpineSettingsCallbacks) {
    val palette = LocalSpinePalette.current
    val prefs = state.prefs
    val mint = settingsAccent
    val view = LocalView.current

    Column(verticalArrangement = Arrangement.spacedBy(11.dp)) {
        // Live Clock Preview Stage
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(144.dp)
                .clip(RoundedCornerShape(22.dp))
                .border(1.dp, mint.copy(alpha = 0.45f), RoundedCornerShape(22.dp)),
            contentAlignment = Alignment.Center
        ) {
            SpineArchitecturalBackdrop(
                isLight = palette.isLight,
                wallpaper = state.activeStudioWallpaper,
                modifier = Modifier.fillMaxSize()
            )
            Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.32f)))
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = state.clockBattery.dateText.ifBlank { "Live Clock Preview" },
                    color = Color(0xFF9CF4CE),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = state.clockBattery.timeText.ifBlank { "09:41" },
                    color = Color.White,
                    fontSize = (prefs.clockSizeSp * 0.72f).coerceIn(34f, 60f).sp,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = "${prefs.clockStyle.label}${if (prefs.depthClockEnabled) " · Depth Layer On" else ""}",
                    color = Color.White.copy(alpha = 0.8f),
                    fontSize = 11.sp
                )
            }
        }

        // Clock Style Cards
        StudioCardContainer {
            Text("Choose Clock Style", color = palette.ink, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(2.dp))
            Text("Auto-Match adapts automatically to your active bundle", color = palette.inkMuted, fontSize = 12.sp)
            Spacer(Modifier.height(10.dp))
            Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                ClockStyle.entries.forEach { style ->
                    StudioRadioOptionRow(
                        title = style.label,
                        subtitle = style.subtitle,
                        selected = prefs.clockStyle == style,
                        onClick = {
                            SpineHaptics.tick(view)
                            callbacks.onSetClockStyle(style)
                        }
                    )
                }
            }
        }

        // Depth Clock Toggle
        StudioToggleRow(
            icon = Icons.Outlined.Layers,
            tint = Color(0xFF38BDF8),
            title = "Interactive Depth Layer",
            subtitle = "Let wallpaper scenery, clouds & horizons overlap clock digits",
            checked = prefs.depthClockEnabled,
            onToggle = {
                SpineHaptics.tick(view)
                callbacks.onSetDepthClockEnabled(!prefs.depthClockEnabled)
            }
        )

        // Clock Size Slider
        StudioSliderCard(
            title = "Clock Size",
            valueLabel = "${prefs.clockSizeSp.roundToInt()} sp",
            value = prefs.clockSizeSp,
            range = 42f..82f,
            onValueChange = callbacks.onSetClockSizeSp
        )

        // Living Ambient Pill
        StudioToggleRow(
            icon = Icons.Outlined.Schedule,
            tint = Color(0xFFFBBF24),
            title = "Living Ambient Pill",
            subtitle = "Show live next-event, battery & media glance beneath clock",
            checked = prefs.livingAmbientPillEnabled,
            onToggle = {
                SpineHaptics.tick(view)
                callbacks.onSetLivingAmbientPillEnabled(!prefs.livingAmbientPillEnabled)
            }
        )
    }
}

/* ============================================================================
 * 3. LOOK — T9 MENU & SEARCH
 * ========================================================================== */
@Composable
private fun T9ThemeSubPage(state: LauncherUiState, callbacks: SpineSettingsCallbacks) {
    val palette = LocalSpinePalette.current
    val prefs = state.prefs
    val view = LocalView.current

    Column(verticalArrangement = Arrangement.spacedBy(11.dp)) {
        if (!state.contactsGranted) {
            StudioSectionRow(
                icon = Icons.Outlined.Dialpad,
                tint = Color(0xFFF59E0B),
                title = "Enable Contacts for T9 People Search",
                subtitle = "Grant Contacts permission so typing names in T9 shows people",
                pill = "Enable",
                highlighted = true,
                onClick = callbacks.onRequestContactsPermission
            )
        }

        // Drawer Mode
        StudioCardContainer {
            Text("App Drawer Mode", color = palette.ink, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(2.dp))
            Text("Choose your default one-handed drawer experience", color = palette.inkMuted, fontSize = 12.sp)
            Spacer(Modifier.height(10.dp))
            StudioInlineChips(
                options = listOf(
                    DrawerMode.T9_DIAL to "T9 Dial Pad",
                    DrawerMode.AZ_LIST to "Classic A–Z"
                ),
                selected = prefs.drawerMode,
                onSelect = {
                    SpineHaptics.tick(view)
                    callbacks.onSetDrawerMode(it)
                }
            )
        }

        // T9 Visual Theme
        StudioCardContainer {
            Text("T9 Keypad Visual Theme", color = palette.ink, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(2.dp))
            Text("Match your active wallpaper bundle or choose a dedicated look", color = palette.inkMuted, fontSize = 12.sp)
            Spacer(Modifier.height(10.dp))
            Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                T9ThemeStyle.entries.forEach { theme ->
                    StudioRadioOptionRow(
                        title = theme.label,
                        subtitle = theme.subtitle,
                        selected = prefs.t9ThemeStyle == theme,
                        onClick = {
                            SpineHaptics.tick(view)
                            callbacks.onSetT9ThemeStyle(theme)
                        }
                    )
                }
            }
        }

        // T9 Search Sources
        StudioCardContainer {
            Text("T9 Search Results", color = palette.ink, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(2.dp))
            Text("Choose what appears while typing on the T9 pad", color = palette.inkMuted, fontSize = 12.sp)
            Spacer(Modifier.height(10.dp))
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                T9Option.entries.forEach { option ->
                    val enabled = option in prefs.t9Options
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .settingAction(enabled) {
                                SpineHaptics.tick(view)
                                callbacks.onSetT9Option(option, !enabled)
                            }
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(option.label, color = palette.ink, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                            Text(option.detail, color = palette.inkMuted, fontSize = 12.sp)
                        }
                        Spacer(Modifier.width(8.dp))
                        SettingsSwitch(enabled)
                    }
                }
            }
        }

        // T9 Muscle-Memory Pins Manager
        StudioCardContainer {
            Text("T9 Muscle-Memory Pins", color = palette.ink, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(2.dp))
            Text(
                text = if (prefs.t9PinnedApps.isEmpty()) {
                    "Dial any T9 code (like 225) and tap Pin or hold a match to lock it to #1."
                } else {
                    "Locked #1 matches that never shift with launch counts"
                },
                color = palette.inkMuted,
                fontSize = 12.sp
            )
            if (prefs.t9PinnedApps.isNotEmpty()) {
                Spacer(Modifier.height(10.dp))
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    prefs.t9PinnedApps.entries.sortedBy { it.key }.forEach { (code, appId) ->
                        val appLabel = state.allApps.firstOrNull { it.id == appId }?.label ?: appId
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (palette.isLight) Color(0x0D002518) else Color(0x14FFFFFF))
                                .padding(horizontal = 12.dp, vertical = 9.dp)
                        ) {
                            Text(
                                text = code,
                                color = settingsAccent,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(Modifier.width(10.dp))
                            Text(
                                text = appLabel,
                                color = palette.ink,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "Remove",
                                color = Color(0xFFFB7185),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.clickable {
                                    SpineHaptics.tick(view)
                                    callbacks.onSetT9Pin(code, null)
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

/* ============================================================================
 * 4. ICONS — ICON PACKS & FINISH
 * ========================================================================== */
@Composable
private fun IconPacksSubPage(
    state: LauncherUiState,
    iconCache: MonochromeIconCache,
    callbacks: SpineSettingsCallbacks
) {
    val palette = LocalSpinePalette.current
    val prefs = state.prefs
    val view = LocalView.current

    Column(verticalArrangement = Arrangement.spacedBy(11.dp)) {
        // Live 4-Icon Preview Strip
        LiveIconStripCard(state, iconCache, "Live Icon Pack Preview")

        // Open Spine Icon Store / Studio Theme Bundles Hero
        val isPlay = com.spinelauncher.BuildConfig.IS_PLAY_BUILD
        StudioSectionRow(
            icon = Icons.Outlined.Storefront,
            tint = Color(0xFF34D399),
            title = if (isPlay) "Studio Theme Bundles" else "Spine Icon Store",
            subtitle = if (isPlay) "Apply built-in 3D Day/Night worlds, Living Clocks & T9 themes" else "Browse & download official 3D Day/Night packs & bundles",
            pill = if (isPlay) "Browse" else "Open Store",
            highlighted = true,
            onClick = {
                SpineHaptics.confirm(view)
                callbacks.onOpenIconStore()
            }
        )

        // Color Finish
        StudioCardContainer {
            Text("Icon Color Finish", color = palette.ink, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(2.dp))
            Text("Use Original for full-color packs or tint icons to match glass", color = palette.inkMuted, fontSize = 12.sp)
            Spacer(Modifier.height(10.dp))
            StudioInlineChips(
                options = listOf(
                    IconColorStyle.ORIGINAL_COLOR to "Original",
                    IconColorStyle.MONOCHROME to "Mono",
                    IconColorStyle.STAINED_GLASS to "Glass"
                ),
                selected = prefs.iconColorStyle,
                onSelect = {
                    SpineHaptics.tick(view)
                    callbacks.onSetIconColorStyle(it)
                }
            )
            Spacer(Modifier.height(6.dp))
            StudioInlineChips(
                options = listOf(
                    IconColorStyle.JEWEL_RIM to "Jewel Rim",
                    IconColorStyle.VIVID_DUOTONE to "Duotone"
                ),
                selected = prefs.iconColorStyle,
                onSelect = {
                    SpineHaptics.tick(view)
                    callbacks.onSetIconColorStyle(it)
                }
            )
        }

        // Render Style
        StudioCardContainer {
            Text("Glyph Render Style", color = palette.ink, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            StudioInlineChips(
                options = listOf(
                    IconRenderStyle.PURE_SILHOUETTE to "Pure Silhouette",
                    IconRenderStyle.SOFT_MONOCHROME to "Soft Monochrome"
                ),
                selected = prefs.iconRenderStyle,
                onSelect = {
                    SpineHaptics.tick(view)
                    callbacks.onSetIconRenderStyle(it)
                }
            )
        }

        // Installed Packs
        StudioCardContainer {
            Text("Installed Icon Packs", color = palette.ink, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                StudioRadioOptionRow(
                    title = "Built-in Spine Vectors",
                    subtitle = "Default crisp launcher icons",
                    selected = prefs.iconPackPackage == null,
                    onClick = {
                        SpineHaptics.tick(view)
                        callbacks.onSetIconPack(null)
                    }
                )
                state.installedIconPacks.forEach { pack ->
                    StudioRadioOptionRow(
                        title = pack.label,
                        subtitle = pack.packageName,
                        selected = prefs.iconPackPackage == pack.packageName,
                        onClick = {
                            SpineHaptics.tick(view)
                            callbacks.onSetIconPack(pack.packageName)
                        }
                    )
                }
            }
        }

        StudioToggleRow(
            icon = Icons.Outlined.Apps,
            tint = Color(0xFF38BDF8),
            title = "Use Bespoke Spine Vectors",
            subtitle = "Use hand-crafted Spine vector glyphs when no pack icon matches",
            checked = prefs.useBespokeVectors,
            onToggle = {
                SpineHaptics.tick(view)
                callbacks.onSetUseBespokeVectors(!prefs.useBespokeVectors)
            }
        )
    }
}

/* ============================================================================
 * 5. ICONS — ICONS & SIZES
 * ========================================================================== */
@Composable
private fun IconsSizesSubPage(
    state: LauncherUiState,
    iconCache: MonochromeIconCache,
    callbacks: SpineSettingsCallbacks,
    onEditHome: (EditorTab) -> Unit
) {
    val palette = LocalSpinePalette.current
    val prefs = state.prefs
    val view = LocalView.current

    Column(verticalArrangement = Arrangement.spacedBy(11.dp)) {
        LiveIconStripCard(state, iconCache, "${prefs.iconSizeDp.roundToInt()} dp · Full-Bleed Preview")

        // 5-Shape Picker
        StudioCardContainer {
            Text("Icon Shape", color = palette.ink, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(2.dp))
            Text("Fills edge-to-edge across all 5 home layouts", color = palette.inkMuted, fontSize = 12.sp)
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

        StudioSliderCard(
            title = "Icon Size",
            valueLabel = "${prefs.iconSizeDp.roundToInt()} dp",
            value = prefs.iconSizeDp,
            range = 42f..68f,
            onValueChange = callbacks.onSetIconSizeDp
        )

        StudioSliderCard(
            title = "Bottom Dock / Rail Offset",
            valueLabel = "${prefs.railBottomOffsetDp.roundToInt()} dp",
            value = prefs.railBottomOffsetDp,
            range = 0f..96f,
            onValueChange = callbacks.onSetRailBottomOffsetDp
        )

        StudioSliderCard(
            title = "Glass Strength & Blur",
            valueLabel = "${(prefs.glassStrength * 100).roundToInt()}%",
            value = prefs.glassStrength,
            range = 0.15f..1.0f,
            onValueChange = callbacks.onSetGlassStrength
        )

        StudioToggleRow(
            icon = Icons.Outlined.Apps,
            tint = Color(0xFF94A3B8),
            title = "Show App Labels",
            subtitle = "Display app names neatly underneath home icons",
            checked = prefs.showAppLabels,
            onToggle = {
                SpineHaptics.tick(view)
                callbacks.onSetShowAppLabels(!prefs.showAppLabels)
            }
        )

        StudioSectionRow(
            icon = Icons.Outlined.Tune,
            tint = Color(0xFFF59E0B),
            title = "Open Live Editor Over Wallpaper",
            subtitle = "Fine-tune icon size while watching your actual home screen",
            pill = "Live",
            highlighted = true,
            onClick = { onEditHome(EditorTab.ICONS) }
        )
    }
}

@Composable
private fun LiveIconStripCard(
    state: LauncherUiState,
    iconCache: MonochromeIconCache,
    subtitle: String
) {
    val palette = LocalSpinePalette.current
    val prefs = state.prefs
    val previewApps = remember(state.activeDeckApps, state.allApps) {
        (state.activeDeckApps + state.allApps).distinctBy { it.id }.take(4)
    }
    StudioCardContainer {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("LIVE PREVIEW", color = settingsAccent, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            Text(subtitle, color = palette.inkMuted, fontSize = 11.sp)
        }
        Spacer(Modifier.height(10.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(if (palette.isLight) Color(0x10002518) else Color.Black.copy(alpha = 0.28f))
                .padding(vertical = 12.dp, horizontal = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            previewApps.forEach { app ->
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    MonochromeGlassIcon(
                        app = app,
                        iconCache = iconCache,
                        size = prefs.iconSizeDp.coerceIn(42f, 58f).dp,
                        shapeStyle = prefs.iconShapeStyle,
                        colorStyle = prefs.iconColorStyle,
                        renderStyle = prefs.iconRenderStyle,
                        iconPackPackage = prefs.iconPackPackage,
                        useBespokeVectors = prefs.useBespokeVectors,
                        onClick = {}
                    )
                    if (prefs.showAppLabels) {
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = app.label,
                            color = palette.inkMuted,
                            fontSize = 10.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.width(62.dp)
                        )
                    }
                }
            }
        }
    }
}

/* ============================================================================
 * 6. ICONS — NOTIFICATION BADGES
 * ========================================================================== */
@Composable
private fun BadgesSubPage(
    state: LauncherUiState,
    iconCache: MonochromeIconCache,
    callbacks: SpineSettingsCallbacks
) {
    val palette = LocalSpinePalette.current
    val prefs = state.prefs
    val view = LocalView.current
    val sampleApp = remember(state.activeDeckApps, state.allApps) {
        (state.activeDeckApps + state.allApps).firstOrNull()
    }

    Column(verticalArrangement = Arrangement.spacedBy(11.dp)) {
        // Live Badge Preview
        StudioCardContainer {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                if (sampleApp != null) {
                    MonochromeGlassIcon(
                        app = sampleApp,
                        iconCache = iconCache,
                        size = 54.dp,
                        shapeStyle = prefs.iconShapeStyle,
                        colorStyle = prefs.iconColorStyle,
                        renderStyle = prefs.iconRenderStyle,
                        iconPackPackage = prefs.iconPackPackage,
                        useBespokeVectors = prefs.useBespokeVectors,
                        hasUnreadDot = prefs.notificationBadgeStyle != NotificationBadgeStyle.OFF,
                        unreadCount = 3,
                        badgeStyle = prefs.notificationBadgeStyle,
                        onClick = {}
                    )
                }
                Column(Modifier.weight(1f)) {
                    Text("Live Badge Preview", color = palette.ink, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "Badges sit cleanly outside the icon shape so they are never clipped",
                        color = palette.inkMuted,
                        fontSize = 12.sp
                    )
                }
            }
        }

        // Badge Style Selector
        StudioCardContainer {
            Text("Badge Style", color = palette.ink, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(10.dp))
            StudioInlineChips(
                options = listOf(
                    NotificationBadgeStyle.COUNT to "Unread Numbers",
                    NotificationBadgeStyle.DOT to "Subtle Dots",
                    NotificationBadgeStyle.OFF to "Off"
                ),
                selected = prefs.notificationBadgeStyle,
                onSelect = {
                    SpineHaptics.tick(view)
                    callbacks.onSetNotificationBadgeStyle(it)
                }
            )
        }

        StudioToggleRow(
            icon = Icons.Outlined.Notifications,
            tint = Color(0xFFFB7185),
            title = "Other-Deck Alert Dots",
            subtitle = "Show subtle dots on deck tabs when off-screen apps ping",
            checked = prefs.showOtherDeckAlerts,
            onToggle = {
                SpineHaptics.tick(view)
                callbacks.onSetShowOtherDeckAlerts(!prefs.showOtherDeckAlerts)
            }
        )

        StudioPermissionRow(
            title = "Notification Access",
            subtitle = if (state.notificationServiceConnected) "Connected · Badges & inline reply active" else "Required for unread badges & quick replies",
            granted = state.notificationServiceConnected,
            onAction = callbacks.onOpenNotificationAccess
        )
    }
}

/* ============================================================================
 * 7. HOME — HOME LAYOUT
 * ========================================================================== */
@Composable
private fun LayoutSubPage(
    state: LauncherUiState,
    callbacks: SpineSettingsCallbacks,
    onEditHome: (EditorTab) -> Unit
) {
    val palette = LocalSpinePalette.current
    val prefs = state.prefs
    val view = LocalView.current

    Column(verticalArrangement = Arrangement.spacedBy(11.dp)) {
        StudioCardContainer {
            Text("Home Screen Architecture", color = palette.ink, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(2.dp))
            Text("Pick the layout that best fits your thumb reach", color = palette.inkMuted, fontSize = 12.sp)
            Spacer(Modifier.height(10.dp))
            val layoutDescs = mapOf(
                HomeLayout.NEBULA_CONSOLE to "Orbital top arc + scrubbable center dial",
                HomeLayout.THUMB_ARC to "Ergonomic curved thumb-reach arc",
                HomeLayout.CRESCENT_BAR to "Floating crescent dock along the bottom",
                HomeLayout.ORBIT_DIAL to "Circular radial dial around your clock",
                HomeLayout.SPINE_RAIL to "Classic vertical edge rail + pinned anchors"
            )
            Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                HomeLayout.entries.forEach { layout ->
                    StudioRadioOptionRow(
                        title = layout.displayName,
                        subtitle = layoutDescs[layout] ?: "",
                        selected = prefs.homeLayout == layout,
                        onClick = {
                            SpineHaptics.tick(view)
                            callbacks.onSetHomeLayout(layout)
                        }
                    )
                }
            }
        }

        StudioCardContainer {
            Text("Preferred Hand (Rail Side)", color = palette.ink, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(10.dp))
            StudioInlineChips(
                options = listOf(RailSide.LEFT to "Left Hand", RailSide.RIGHT to "Right Hand"),
                selected = prefs.railSide,
                onSelect = {
                    SpineHaptics.tick(view)
                    callbacks.onSetRailSide(it)
                }
            )
        }

        StudioToggleRow(
            icon = Icons.Outlined.Home,
            tint = Color(0xFF38BDF8),
            title = "Hide Status Bar",
            subtitle = "Clean edge-to-edge canvas without top system icons",
            checked = prefs.hideStatusBar,
            onToggle = {
                SpineHaptics.tick(view)
                callbacks.onSetHideStatusBar(!prefs.hideStatusBar)
            }
        )

        StudioToggleRow(
            icon = Icons.Outlined.Layers,
            tint = Color(0xFFA78BFA),
            title = "Hide Deck Switcher Bar",
            subtitle = "Switch between Daily / Work / Chill via swipe gestures only",
            checked = prefs.hideDeckBar,
            onToggle = {
                SpineHaptics.tick(view)
                callbacks.onSetHideDeckBar(!prefs.hideDeckBar)
            }
        )

        StudioToggleRow(
            icon = Icons.Outlined.Refresh,
            tint = Color(0xFF34D399),
            title = "Rotary Orbital App Wheel",
            subtitle = "Spin the icon arch clockwise or counterclockwise to browse more apps",
            checked = prefs.rotaryAppArchEnabled,
            onToggle = {
                SpineHaptics.tick(view)
                callbacks.onSetRotaryAppArchEnabled(!prefs.rotaryAppArchEnabled)
            }
        )

        StudioToggleRow(
            icon = Icons.Outlined.RadioButtonUnchecked,
            tint = Color(0xFF2DD4BF),
            title = "Radial Quick-Orb Edge Handle",
            subtitle = "Subtle translucent edge handle for 1-thumb quick actions",
            checked = prefs.radialEdgeWheelEnabled,
            onToggle = {
                SpineHaptics.tick(view)
                callbacks.onSetRadialEdgeWheelEnabled(!prefs.radialEdgeWheelEnabled)
            }
        )

        StudioSectionRow(
            icon = Icons.Outlined.Tune,
            tint = settingsAccent,
            title = "Open Live Layout Editor",
            subtitle = "Switch layouts live right over your home screen",
            pill = "Live",
            highlighted = true,
            onClick = { onEditHome(EditorTab.LAYOUT) }
        )
    }
}

/* ============================================================================
 * 8. HOME — DECKS, WIDGETS & QUICK ACTIONS
 * ========================================================================== */
@Composable
private fun DecksWidgetsSubPage(state: LauncherUiState, callbacks: SpineSettingsCallbacks) {
    val palette = LocalSpinePalette.current
    val prefs = state.prefs
    val view = LocalView.current

    Column(verticalArrangement = Arrangement.spacedBy(11.dp)) {
        // Decks
        StudioCardContainer {
            Text("Your Decks", color = palette.ink, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(2.dp))
            Text("Tap any deck to reorder, add, or remove home apps", color = palette.inkMuted, fontSize = 12.sp)
            Spacer(Modifier.height(10.dp))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                state.decks.forEachIndexed { idx, deck ->
                    StudioSectionRow(
                        icon = Icons.Outlined.Layers,
                        tint = if (idx == state.activeDeckIndex) settingsAccent else Color(0xFF38BDF8),
                        title = deck.name,
                        subtitle = "${deck.appIds.size} apps${if (idx == state.activeDeckIndex) " · Active deck" else ""}",
                        pill = "Edit",
                        highlighted = idx == state.activeDeckIndex,
                        onClick = { callbacks.onEditDeck(idx) }
                    )
                }
            }
        }

        StudioToggleRow(
            icon = Icons.Outlined.Schedule,
            tint = Color(0xFF34D399),
            title = "Smart Auto-Decks",
            subtitle = "Automatically switch decks by time of day",
            checked = prefs.smartAutoDecks,
            onToggle = {
                SpineHaptics.tick(view)
                callbacks.onSetSmartAutoDecks(!prefs.smartAutoDecks)
            }
        )

        if (prefs.smartAutoDecks) {
            StudioToggleRow(
                icon = Icons.Outlined.Bolt,
                tint = Color(0xFF60A5FA),
                title = "Bluetooth Audio Context",
                subtitle = "Switch to Chill deck when headphones or car audio connect",
                checked = prefs.smartAutoDecksUseBluetooth,
                onToggle = {
                    SpineHaptics.tick(view)
                    callbacks.onSetSmartAutoDecksUseBluetooth(!prefs.smartAutoDecksUseBluetooth)
                }
            )
        }

        if (prefs.homeLayout == HomeLayout.SPINE_RAIL) {
            StudioSectionRow(
                icon = Icons.Outlined.PushPin,
                tint = Color(0xFFF59E0B),
                title = "Pinned Anchor Apps",
                subtitle = "${prefs.pinnedAnchorIds.size}/2 apps stay anchored across every deck",
                pill = "Manage",
                onClick = { callbacks.onManageAnchors(true) }
            )
        }

        // Home Canvas & Widgets
        StudioCardContainer {
            Text("Home Canvas & Widgets", color = palette.ink, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            StudioInlineChips(
                options = listOf(
                    CanvasMode.TIMELINE to "Timeline",
                    CanvasMode.FOCUS to "Focus",
                    CanvasMode.WIDGET to "Widget"
                ),
                selected = prefs.canvasMode,
                onSelect = {
                    SpineHaptics.tick(view)
                    callbacks.onSetCanvasMode(it)
                }
            )
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                StudioActionButton(
                    label = if (prefs.canvasWidgetId != 0) "Change Android Widget" else "Pick Android Widget",
                    highlighted = false,
                    modifier = Modifier.weight(1f),
                    onClick = callbacks.onPickWidget
                )
                if (prefs.canvasWidgetId != 0) {
                    StudioActionButton(
                        label = "Clear Widget",
                        highlighted = false,
                        modifier = Modifier.weight(0.65f),
                        onClick = callbacks.onClearWidget
                    )
                }
            }
        }

        // Expressive Widget Picker
        StudioCardContainer {
            Text("Expressive Home Card", color = palette.ink, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                ExpressiveHomeWidget.entries.forEach { w ->
                    StudioRadioOptionRow(
                        title = w.title,
                        subtitle = w.subtitle,
                        selected = prefs.expressiveWidget == w,
                        onClick = {
                            SpineHaptics.tick(view)
                            callbacks.onSetExpressiveWidget(w)
                        }
                    )
                }
            }
        }

        // Quick Actions
        StudioCardContainer {
            Text("Quick Action Pills", color = palette.ink, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                QuickActionType.entries.forEach { qa ->
                    val enabled = qa in prefs.enabledQuickActions
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .settingAction(enabled) {
                                SpineHaptics.tick(view)
                                callbacks.onToggleQuickAction(qa)
                            }
                    ) {
                        Text(qa.label, color = palette.ink, fontSize = 14.sp, modifier = Modifier.weight(1f))
                        SettingsSwitch(enabled)
                    }
                }
            }
        }
    }
}

/* ============================================================================
 * 9. HOME — STANDBY & CHARGING
 * ========================================================================== */
@Composable
private fun StandbyChargingSubPage(state: LauncherUiState, callbacks: SpineSettingsCallbacks) {
    val context = LocalContext.current
    val prefs = state.prefs
    val view = LocalView.current

    Column(verticalArrangement = Arrangement.spacedBy(11.dp)) {
        // Standby Hero Preview
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .background(
                    Brush.linearGradient(
                        listOf(Color(0xFF0A1024), Color(0xFF151C3A), Color(0xFF0B1320))
                    )
                )
                .border(1.dp, Color(0xFF60A5FA).copy(alpha = 0.45f), RoundedCornerShape(22.dp))
                .padding(16.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("SPINE STANDBY · 4 WORLDS", color = Color(0xFF9CF4CE), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(Color(0xFF9CF4CE))
                            .clickable {
                                SpineHaptics.confirm(view)
                                callbacks.onPreviewStandby()
                            }
                            .padding(horizontal = 12.dp, vertical = 5.dp)
                    ) {
                        Text("Preview ▶", color = Color(0xFF0A241A), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
                Text(
                    text = state.clockBattery.timeText.ifBlank { "11:42" },
                    color = Color.White,
                    fontSize = 36.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = "Astrolabe · Vinyl · Split-Flap · Pulse · Auto OLED Sleep Shield dims in dark rooms & drifts every 60s.",
                    color = Color.White.copy(alpha = 0.78f),
                    fontSize = 12.sp
                )
            }
        }

        StudioSectionRow(
            icon = Icons.Outlined.Bedtime,
            tint = Color(0xFFF43F5E),
            title = "Set as Android Charging Screen Saver",
            subtitle = "Opens Android Screen Saver settings to select Spine Standby",
            pill = "Setup",
            highlighted = true,
            onClick = {
                runCatching {
                    context.startActivity(
                        Intent(Settings.ACTION_DREAM_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    )
                }
            }
        )

        StudioToggleRow(
            icon = Icons.Outlined.Bolt,
            tint = Color(0xFFFBBF24),
            title = "Charging Halo Animation",
            subtitle = "Pulse luminous charging energy around the center dome when plugged in",
            checked = prefs.chargingAnimationEnabled,
            onToggle = {
                SpineHaptics.tick(view)
                callbacks.onSetChargingAnimationEnabled(!prefs.chargingAnimationEnabled)
            }
        )

        StudioToggleRow(
            icon = Icons.Outlined.RadioButtonUnchecked,
            tint = Color(0xFF2DD4BF),
            title = "Living Halo Ring",
            subtitle = "Live ring around Center Dome for Music playback, Timer & Devices",
            checked = prefs.haloRingEnabled,
            onToggle = {
                SpineHaptics.tick(view)
                callbacks.onSetHaloRingEnabled(!prefs.haloRingEnabled)
            }
        )
    }
}

/* ============================================================================
 * 10. HOME — GESTURES & WEATHER
 * ========================================================================== */
@Composable
private fun GesturesWeatherSubPage(
    state: LauncherUiState,
    callbacks: SpineSettingsCallbacks,
    onEditHome: (EditorTab) -> Unit
) {
    val palette = LocalSpinePalette.current
    val prefs = state.prefs
    val view = LocalView.current
    var cityInput by remember(prefs.weatherCity) { mutableStateOf(prefs.weatherCity) }

    Column(verticalArrangement = Arrangement.spacedBy(11.dp)) {
        // Home Gestures
        StudioToggleRow(
            icon = Icons.Outlined.TouchApp,
            tint = Color(0xFF60A5FA),
            title = "Double-Tap Empty Space to Sleep",
            subtitle = if (state.accessibilityConnected) "Accessibility connected · Ready" else "Requires Spine Accessibility permission",
            checked = prefs.doubleTapToSleep,
            onToggle = {
                SpineHaptics.tick(view)
                callbacks.onSetDoubleTapToSleep(!prefs.doubleTapToSleep)
            }
        )

        StudioToggleRow(
            icon = Icons.Outlined.Notifications,
            tint = Color(0xFF38BDF8),
            title = "Swipe Down for Notification Shade",
            subtitle = "Pull down anywhere on the home canvas to expand notifications",
            checked = prefs.swipeDownForShade,
            onToggle = {
                SpineHaptics.tick(view)
                callbacks.onSetSwipeDownForShade(!prefs.swipeDownForShade)
            }
        )

        StudioToggleRow(
            icon = Icons.Outlined.Smartphone,
            tint = Color(0xFFA78BFA),
            title = "Swipe Right for Google Feed",
            subtitle = "Open Google Discover when swiping right from home",
            checked = prefs.swipeRightForGoogleFeed,
            onToggle = {
                SpineHaptics.tick(view)
                callbacks.onSetSwipeRightForGoogleFeed(!prefs.swipeRightForGoogleFeed)
            }
        )

        // Weather City & Units
        StudioCardContainer {
            Text("Weather Location & Units", color = palette.ink, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(2.dp))
            Text(
                text = state.weather?.let { "${it.locationName} · ${it.tempDisplay}" } ?: "Set a city or enable GPS location",
                color = palette.inkMuted,
                fontSize = 12.sp
            )
            Spacer(Modifier.height(10.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (palette.isLight) Color(0x12002518) else Color(0x1CFFFFFF))
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                ) {
                    if (cityInput.isBlank()) {
                        Text("City name (e.g. Austin)", color = palette.inkMuted, fontSize = 13.sp)
                    }
                    BasicTextField(
                        value = cityInput,
                        onValueChange = { cityInput = it },
                        singleLine = true,
                        textStyle = TextStyle(color = palette.ink, fontSize = 13.sp),
                        cursorBrush = SolidColor(settingsAccent),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                StudioActionButton(
                    label = "Save",
                    highlighted = true,
                    onClick = {
                        SpineHaptics.confirm(view)
                        callbacks.onSetWeatherCity(cityInput.trim())
                    }
                )
            }
            Spacer(Modifier.height(10.dp))
            StudioInlineChips(
                options = listOf(TempUnit.FAHRENHEIT to "Fahrenheit (°F)", TempUnit.CELSIUS to "Celsius (°C)"),
                selected = prefs.tempUnit,
                onSelect = {
                    SpineHaptics.tick(view)
                    callbacks.onSetTempUnit(it)
                }
            )
        }

        StudioToggleRow(
            icon = Icons.Outlined.WbSunny,
            tint = Color(0xFFFBBF24),
            title = "Animate Weather Condition Icons",
            subtitle = "Gentle ambient motion on sun, clouds & rain indicators",
            checked = prefs.animateWeather,
            onToggle = {
                SpineHaptics.tick(view)
                callbacks.onSetAnimateWeather(!prefs.animateWeather)
            }
        )

        StudioSectionRow(
            icon = Icons.Outlined.Tune,
            tint = settingsAccent,
            title = "Edit Weather on Home Screen",
            subtitle = "Adjust live weather appearance right over your wallpaper",
            pill = "Live",
            onClick = { onEditHome(EditorTab.WEATHER) }
        )
    }
}

/* ============================================================================
 * 11. SYSTEM — PRIVACY & PERMISSIONS
 * ========================================================================== */
@Composable
private fun PrivacyProfilesSubPage(state: LauncherUiState, callbacks: SpineSettingsCallbacks) {
    val palette = LocalSpinePalette.current
    val prefs = state.prefs
    val view = LocalView.current
    var showAccessibilityDisclosure by remember { mutableStateOf(false) }

    if (showAccessibilityDisclosure) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { showAccessibilityDisclosure = false },
            title = { Text("Optional Accessibility Service", fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "Spine uses Android's optional Accessibility Service strictly to perform Double-Tap to Lock Screen and Swipe-Down Notification Shade gestures when you trigger them.\n\nSpine configures canRetrieveWindowContent=false and never reads screen content, text input, passwords, or personal data."
                )
            },
            confirmButton = {
                androidx.compose.material3.TextButton(onClick = {
                    showAccessibilityDisclosure = false
                    callbacks.onOpenAccessibilitySettings()
                }) {
                    Text("Continue to Settings", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                androidx.compose.material3.TextButton(onClick = { showAccessibilityDisclosure = false }) {
                    Text("Not Now")
                }
            }
        )
    }

    Column(verticalArrangement = Arrangement.spacedBy(11.dp)) {
        // Permissions Health Checklist
        val readyCount = listOf(
            state.isDefaultHome,
            state.notificationServiceConnected,
            state.contactsGranted,
            state.accessibilityConnected,
            state.locationGranted
        ).count { it }

        StudioCardContainer {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Permissions Health", color = palette.ink, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Text("$readyCount / 5 Ready", color = settingsAccent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(10.dp))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                StudioPermissionRow("Default Home App", "Keep Spine as your home screen", state.isDefaultHome, callbacks.onOpenDefaultLauncher)
                StudioPermissionRow("Notification Access", "Badges, unread peeks & inline replies", state.notificationServiceConnected, callbacks.onOpenNotificationAccess)
                StudioPermissionRow("Contacts (T9 People Search)", "Type names directly on the T9 keypad", state.contactsGranted, callbacks.onRequestContactsPermission)
                StudioPermissionRow("Accessibility (Double-Tap Sleep)", "Lock screen with double-tap gesture", state.accessibilityConnected) {
                    if (state.accessibilityConnected) callbacks.onOpenAccessibilitySettings()
                    else showAccessibilityDisclosure = true
                }
                StudioPermissionRow("Location (Local Weather)", "Auto-detect local forecast", state.locationGranted, callbacks.onRequestLocationPermission)
                StudioPermissionRow("Calendar Glance", "Show next meeting in Ambient Pill", state.calendarGranted, callbacks.onRequestCalendarPermission)
                StudioPermissionRow("Usage Access", "Smart frequent-app ranking", state.usageAccessConnected, callbacks.onOpenUsageAccessSettings)
            }
        }

        // Privacy & Focus App Managers
        StudioSectionRow(
            icon = Icons.Outlined.VisibilityOff,
            tint = Color(0xFFA78BFA),
            title = "Hidden Apps",
            subtitle = "${prefs.hiddenAppIds.size} hidden from drawer & T9 suggestions",
            pill = "Manage",
            onClick = { callbacks.onManageHiddenApps(true) }
        )

        StudioSectionRow(
            icon = Icons.Outlined.HourglassBottom,
            tint = Color(0xFF34D399),
            title = "Mindful Pause Apps",
            subtitle = "${prefs.mindfulAppIds.size} apps show a calm breath check before opening",
            pill = "Manage",
            onClick = { callbacks.onManageMindfulApps(true) }
        )

        // Android Work & Private Profiles
        StudioCardContainer {
            Text("Android Work & Private Profiles", color = palette.ink, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(10.dp))
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                StudioMiniToggle("Separate Profile Tabs in Drawer", prefs.separateProfilesInDrawer) {
                    SpineHaptics.tick(view)
                    callbacks.onSetSeparateProfilesInDrawer(!prefs.separateProfilesInDrawer)
                }
                StudioMiniToggle("Hide Work Profile Apps", prefs.hideWorkProfile) {
                    SpineHaptics.tick(view)
                    callbacks.onSetHideWorkProfile(!prefs.hideWorkProfile)
                }
                StudioMiniToggle("Hide Private Space Apps", prefs.hidePrivateSpace) {
                    SpineHaptics.tick(view)
                    callbacks.onSetHidePrivateSpace(!prefs.hidePrivateSpace)
                }
            }
        }
    }
}

/* ============================================================================
 * 12. SYSTEM — LANGUAGE
 * ========================================================================== */
@Composable
private fun LanguageSubPage(state: LauncherUiState, callbacks: SpineSettingsCallbacks) {
    val palette = LocalSpinePalette.current
    val prefs = state.prefs
    val view = LocalView.current

    StudioCardContainer {
        Text("Choose Launcher Language", color = palette.ink, fontSize = 15.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(2.dp))
        Text("Changes every menu, label, and prompt immediately", color = palette.inkMuted, fontSize = 12.sp)
        Spacer(Modifier.height(12.dp))
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            StudioRadioOptionRow(
                title = "System Default (Auto)",
                subtitle = "Follows your Android device language",
                selected = prefs.appLanguage == AppLanguage.SYSTEM,
                onClick = {
                    SpineHaptics.confirm(view)
                    callbacks.onSetAppLanguage(AppLanguage.SYSTEM)
                }
            )
            StudioRadioOptionRow(
                title = "English",
                subtitle = "United States",
                selected = prefs.appLanguage == AppLanguage.ENGLISH,
                onClick = {
                    SpineHaptics.confirm(view)
                    callbacks.onSetAppLanguage(AppLanguage.ENGLISH)
                }
            )
            StudioRadioOptionRow(
                title = "Español",
                subtitle = "Traducción completa de Spine Launcher",
                selected = prefs.appLanguage == AppLanguage.SPANISH,
                onClick = {
                    SpineHaptics.confirm(view)
                    callbacks.onSetAppLanguage(AppLanguage.SPANISH)
                }
            )
        }
    }
}

/* ============================================================================
 * 13. SYSTEM — UPDATES, BACKUP & ABOUT
 * ========================================================================== */
@Composable
private fun UpdatesBackupSubPage(state: LauncherUiState, callbacks: SpineSettingsCallbacks) {
    val palette = LocalSpinePalette.current
    val prefs = state.prefs
    val mint = settingsAccent
    val view = LocalView.current
    val updateResult = state.updateCheckResult

    Column(verticalArrangement = Arrangement.spacedBy(11.dp)) {
        // Version & GitHub Update Hero
        StudioCardContainer {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text("Spine Launcher ${state.appVersionName}", color = palette.ink, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(2.dp))
                    val statusText = if (com.spinelauncher.BuildConfig.IS_PLAY_BUILD) {
                        "Updates are managed automatically by Google Play"
                    } else {
                        when (updateResult) {
                            is UpdateCheckResult.UpdateAvailable -> "New release ${updateResult.release.tagName} available!"
                            is UpdateCheckResult.UpToDate -> "Up to date with GitHub"
                            is UpdateCheckResult.Error -> updateResult.message
                            else -> "Tap below to check GitHub for updates"
                        }
                    }
                    Text(
                        text = statusText,
                        color = if (!com.spinelauncher.BuildConfig.IS_PLAY_BUILD && updateResult is UpdateCheckResult.UpdateAvailable) mint else palette.inkMuted,
                        fontSize = 12.sp
                    )
                }
                Icon(Icons.Outlined.SystemUpdate, contentDescription = null, tint = mint, modifier = Modifier.size(26.dp))
            }
            if (!com.spinelauncher.BuildConfig.IS_PLAY_BUILD) {
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    StudioActionButton(
                        label = if (updateResult is UpdateCheckResult.Checking) "Checking..." else "Check for Updates",
                        highlighted = updateResult !is UpdateCheckResult.UpdateAvailable,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            SpineHaptics.tick(view)
                            callbacks.onCheckForUpdates()
                        }
                    )
                    if (updateResult is UpdateCheckResult.UpdateAvailable) {
                        StudioActionButton(
                            label = "Download ${updateResult.release.tagName}",
                            highlighted = true,
                            modifier = Modifier.weight(1f),
                            onClick = {
                                SpineHaptics.confirm(view)
                                callbacks.onOpenUpdateDownload(updateResult.release)
                            }
                        )
                    }
                }
            }
        }

        if (!com.spinelauncher.BuildConfig.IS_PLAY_BUILD) {
            StudioToggleRow(
                icon = Icons.Outlined.Refresh,
                tint = Color(0xFF34D399),
                title = "Auto-Check GitHub Releases",
                subtitle = "Show a green notification dot on System tab when updates arrive",
                checked = prefs.autoCheckUpdates,
                onToggle = {
                    SpineHaptics.tick(view)
                    callbacks.onSetAutoCheckUpdates(!prefs.autoCheckUpdates)
                }
            )
        }

        // What's New
        StudioCardContainer {
            Text("What's New", color = palette.ink, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                LatestReleaseNotes.highlights.forEach { note ->
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text("• ${note.title}", color = palette.ink, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Text(note.summary, color = palette.inkMuted, fontSize = 12.sp)
                    }
                }
            }
        }

        // Backup & Share
        StudioCardContainer {
            Text("Backup & Share Setup", color = palette.ink, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                StudioActionButton("Export JSON", false, Modifier.weight(1f), callbacks.onExportBackup)
                StudioActionButton("Import JSON", false, Modifier.weight(1f), callbacks.onImportBackup)
            }
            Spacer(Modifier.height(8.dp))
            StudioActionButton("Share Spine Setup Card", true, Modifier.fillMaxWidth(), callbacks.onOpenShareSetup)
        }

        StudioSectionRow(
            icon = Icons.Outlined.BugReport,
            tint = Color(0xFF60A5FA),
            title = "Send Feedback on GitHub",
            subtitle = "Report a bug or request a feature directly on GitHub",
            pill = "Open",
            onClick = callbacks.onOpenFeedbackGitHub
        )

        StudioSectionRow(
            icon = Icons.Outlined.Refresh,
            tint = Color(0xFF94A3B8),
            title = "Replay Welcome Onboarding",
            subtitle = "Walk through Spine Launcher's quick setup guide again",
            pill = "Start",
            onClick = callbacks.onReplayOnboarding
        )
    }
}

/* ============================================================================
 * SHARED LIQUID CRYSTAL STUDIO SUB-PAGE BUILDING BLOCKS
 * ========================================================================== */
@Composable
private fun StudioRadioOptionRow(
    title: String,
    subtitle: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val palette = LocalSpinePalette.current
    val light = palette.isLight
    val mint = settingsAccent
    val shape = RoundedCornerShape(14.dp)
    val fill = if (selected) mint.copy(alpha = if (light) 0.14f else 0.18f)
    else if (light) Color(0x0D002518) else Color(0x12FFFFFF)
    val border = if (selected) mint.copy(alpha = 0.65f) else Color.Transparent

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(fill)
            .border(1.dp, border, shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, color = palette.ink, fontSize = 14.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            if (subtitle.isNotBlank()) {
                Spacer(Modifier.height(1.dp))
                Text(subtitle, color = palette.inkMuted, fontSize = 11.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
            }
        }
        Spacer(Modifier.width(10.dp))
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(22.dp)
                .clip(CircleShape)
                .background(if (selected) mint else Color.Transparent)
                .border(1.5.dp, if (selected) mint else palette.inkMuted.copy(alpha = 0.45f), CircleShape)
        ) {
            if (selected) {
                Icon(
                    Icons.Outlined.Check,
                    contentDescription = "Selected",
                    tint = if (light) Color.White else Color(0xFF0A241A),
                    modifier = Modifier.size(14.dp)
                )
            }
        }
    }
}

@Composable
private fun StudioSliderCard(
    title: String,
    valueLabel: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit
) {
    val palette = LocalSpinePalette.current
    val mint = settingsAccent
    StudioCardContainer {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(title, color = palette.ink, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            Text(valueLabel, color = mint, fontSize = 13.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(4.dp))
        Slider(
            value = value.coerceIn(range.start, range.endInclusive),
            onValueChange = onValueChange,
            valueRange = range,
            colors = SliderDefaults.colors(
                thumbColor = mint,
                activeTrackColor = mint,
                inactiveTrackColor = palette.inkMuted.copy(alpha = 0.25f)
            )
        )
    }
}

@Composable
private fun StudioActionButton(
    label: String,
    highlighted: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val palette = LocalSpinePalette.current
    val light = palette.isLight
    val mint = settingsAccent
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(if (highlighted) mint else if (light) Color(0x14002518) else Color(0x1CFFFFFF))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        Text(
            text = label,
            color = if (highlighted) (if (light) Color.White else Color(0xFF0A241A)) else palette.ink,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun StudioPermissionRow(
    title: String,
    subtitle: String,
    granted: Boolean,
    onAction: () -> Unit
) {
    val palette = LocalSpinePalette.current
    val light = palette.isLight
    val shape = RoundedCornerShape(13.dp)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(if (light) Color(0x0D002518) else Color(0x14FFFFFF))
            .clickable(onClick = onAction)
            .padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, color = palette.ink, fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(subtitle, color = palette.inkMuted, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Spacer(Modifier.width(8.dp))
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(999.dp))
                .background(if (granted) Color(0xFF34D399).copy(alpha = 0.20f) else Color(0xFFF59E0B))
                .padding(horizontal = 10.dp, vertical = 4.dp)
        ) {
            Text(
                text = if (granted) "Ready" else "Enable",
                color = if (granted) (if (light) Color(0xFF047857) else Color(0xFF6EE7B7)) else Color(0xFF1A1200),
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun StudioMiniToggle(title: String, checked: Boolean, onToggle: () -> Unit) {
    val palette = LocalSpinePalette.current
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .settingAction(checked, onToggle)
    ) {
        Text(title, color = palette.ink, fontSize = 13.sp, fontWeight = FontWeight.Medium, modifier = Modifier.weight(1f))
        SettingsSwitch(checked)
    }
}
