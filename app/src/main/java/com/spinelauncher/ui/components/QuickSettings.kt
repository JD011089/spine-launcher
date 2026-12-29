package com.spinelauncher.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.outlined.Label
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import com.spinelauncher.ui.theme.SpineText as Text
import androidx.compose.runtime.*
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.spinelauncher.LauncherUiState
import com.spinelauncher.data.*
import com.spinelauncher.ui.theme.LocalSpinePalette

enum class EditorTab(val title: String, val icon: ImageVector) {
    LAYOUT("Layout", Icons.Outlined.Home),
    WEATHER("Weather", Icons.Outlined.WbSunny),
    ICONS("Icons", Icons.Outlined.Apps)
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
    Box(Modifier.size(44.dp, 25.dp).background(
        if (checked) settingsAccent else if (light) Color(0xFFADB7B2) else Color(0xFF55655E),
        CircleShape).padding(3.dp), contentAlignment = if (checked) Alignment.CenterEnd else Alignment.CenterStart) {
        Box(Modifier.size(19.dp).background(if (checked && !light) Color(0xFF103326) else Color.White, CircleShape))
    }
}

internal fun Modifier.settingAction(checked: Boolean?, action: () -> Unit): Modifier =
    if (checked == null) clickable(role = Role.Button, onClick = action)
    else semantics { toggleableState = ToggleableState(checked) }.clickable(role = Role.Switch, onClick = action)

@Composable
internal fun QuickSettings(
    state: LauncherUiState, callbacks: SpineSettingsCallbacks,
    category: (SettingsCategory) -> Unit, edit: (EditorTab) -> Unit
) {
    val palette = LocalSpinePalette.current
    val light = palette.isLight
    val prefs = state.prefs
    var query by remember { mutableStateOf("") }
    var editing by remember { mutableStateOf(false) }
    var slot by remember { mutableIntStateOf(-1) }
    val results = remember(query) { SettingsSearchIndex.search(query) }
    val glass = if (light) Color.White.copy(alpha = .78f) else Color.White.copy(alpha = .103f)
    val border = if (light) Color(0x18002518) else Color(0x35D3FBE8)
    val mint = settingsAccent
    val update = state.updateCheckResult is UpdateCheckResult.UpdateAvailable
    BackHandler(enabled = editing || query.isNotBlank()) { editing = false; query = "" }
    if (slot >= 0) {
        AlertDialog(onDismissRequest = { slot = -1 }, title = { Text("Choose shortcut") },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    SettingsPin.entries.forEach { pin ->
                        Row(Modifier.fillMaxWidth().clickable {
                            callbacks.onSetPins(prefs.settingsPins.replacePin(slot, pin))
                            slot = -1
                        }.heightIn(min = 48.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(pin.label, Modifier.weight(1f))
                            val position = prefs.settingsPins.indexOf(pin)
                            if (position == slot) Icon(Icons.Outlined.Check, "Selected")
                            else if (position >= 0) Text("Swap with ${position + 1}", fontSize = 13.sp)
                        }
                    }
                }
            }, confirmButton = { TextButton(onClick = { slot = -1 }) { Text("Cancel") } })
    }
    val background = if (light) listOf(Color(0xFFEEF5F0), Color(0xFFF7F6F1), Color(0xFFDFEEE5))
        else listOf(Color(0xFF101E19), Color(0xFF152F25), Color(0xFF0B1813))
    Column(Modifier.fillMaxSize().background(Brush.verticalGradient(background)).pointerInput(Unit) { }
        .systemBarsPadding().imePadding().padding(horizontal = 14.dp)) {
        Row(Modifier.fillMaxWidth().heightIn(min = 64.dp).padding(start = 5.dp),
            verticalAlignment = Alignment.CenterVertically) {
            Text("Settings", Modifier.weight(1f), color = palette.ink, fontSize = 34.sp, fontWeight = FontWeight.Bold)
            IconButton(onClick = callbacks.onClose) { Icon(Icons.Outlined.Close, "Close settings", Modifier.size(30.dp), tint = palette.ink) }
        }
        SettingsSearchBar(query) { query = it; editing = false }
        key(query.isBlank()) {
            LazyColumn(Modifier.weight(1f), contentPadding = PaddingValues(top = 10.dp, bottom = 18.dp)) {
                if (query.isNotBlank()) {
                    if (results.isEmpty()) item { Text("No matching settings", Modifier.padding(16.dp), color = palette.ink) }
                    items(results, key = { it.id }) { entry ->
                        Box(Modifier.padding(vertical = 4.dp)) {
                            SettingsSearchResultRow(entry) {
                                query = ""
                                when (entry.id) {
                                    "home_layout", "living_halo", "charging_animation" -> edit(EditorTab.LAYOUT)
                                    "weather" -> edit(EditorTab.WEATHER)
                                    "app_labels" -> edit(EditorTab.ICONS)
                                    else -> when (entry.quickAction) {
                                        SettingsQuickAction.MANAGE_HIDDEN_APPS -> callbacks.onManageHiddenApps(true)
                                        SettingsQuickAction.MANAGE_MINDFUL_APPS -> callbacks.onManageMindfulApps(true)
                                        SettingsQuickAction.MANAGE_ANCHORS -> if (prefs.homeLayout == HomeLayout.SPINE_RAIL)
                                            callbacks.onManageAnchors(true) else category(entry.category)
                                        SettingsQuickAction.PICK_PREFERRED_MUSIC_APP -> callbacks.onPickPreferredMusicApp()
                                        SettingsQuickAction.PICK_PREFERRED_WEATHER_APP -> callbacks.onPickPreferredWeatherApp()
                                        SettingsQuickAction.OPEN_CATEGORY -> category(entry.category)
                                    }
                                }
                            }
                        }
                    }
                    return@LazyColumn
                }
                item {
                    Row(Modifier.fillMaxWidth().padding(start = 3.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text("Pinned", Modifier.weight(1f), fontSize = 23.sp, fontWeight = FontWeight.Bold, color = palette.ink)
                        TextButton(onClick = { editing = !editing }) { Text(if (editing) "Done" else "Edit", fontSize = 17.sp, color = mint) }
                    }
                }
                items(2) { row ->
                    Row(Modifier.fillMaxWidth().padding(bottom = 10.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        repeat(2) { col ->
                            val index = 2 * row + col
                            val pin = prefs.settingsPins[index]
                            val checked = when (pin) {
                                SettingsPin.HALO -> prefs.haloRingEnabled
                                SettingsPin.DARK -> !light
                                SettingsPin.LABELS -> prefs.showAppLabels
                                SettingsPin.CHARGING -> prefs.chargingAnimationEnabled
                                else -> null
                            }
                            val shape = RoundedCornerShape(17.dp)
                            Column(Modifier.weight(1f).clip(shape).background(glass).border(1.dp, border, shape)
                                .settingAction(if (editing) null else checked) {
                                    if (editing) slot = index
                                    else when (pin) {
                                        SettingsPin.LAYOUT -> edit(EditorTab.LAYOUT)
                                        SettingsPin.WEATHER -> edit(EditorTab.WEATHER)
                                        SettingsPin.ICONS -> edit(EditorTab.ICONS)
                                        SettingsPin.HALO -> callbacks.onSetHaloRingEnabled(!prefs.haloRingEnabled)
                                        SettingsPin.DARK -> callbacks.onSetThemeMode(if (light) ThemeMode.DARK else ThemeMode.LIGHT)
                                        SettingsPin.LABELS -> callbacks.onSetShowAppLabels(!prefs.showAppLabels)
                                        SettingsPin.CHARGING -> callbacks.onSetChargingAnimationEnabled(!prefs.chargingAnimationEnabled)
                                        SettingsPin.BADGES -> category(SettingsCategory.ICONS_SIZES)
                                        SettingsPin.WALLPAPER -> category(SettingsCategory.APPEARANCE)
                                        SettingsPin.UPDATES -> category(SettingsCategory.SYSTEM_UPDATES)
                                        SettingsPin.GESTURES -> category(SettingsCategory.GESTURES_WEATHER)
                                        SettingsPin.PRIVACY -> category(SettingsCategory.DRAWER_PRIVACY)
                                    }
                                }.heightIn(min = if (row == 0) 110.dp else 96.dp).padding(13.dp), verticalArrangement = Arrangement.SpaceBetween) {
                                val glyph = when (pin) {
                                    SettingsPin.LAYOUT -> Icons.Outlined.Home
                                    SettingsPin.WEATHER -> Icons.Outlined.WbCloudy
                                    SettingsPin.HALO -> Icons.Outlined.RadioButtonUnchecked
                                    SettingsPin.DARK -> Icons.Outlined.DarkMode
                                    SettingsPin.ICONS -> Icons.Outlined.Apps
                                    SettingsPin.BADGES -> Icons.Outlined.Notifications
                                    SettingsPin.LABELS -> Icons.AutoMirrored.Outlined.Label
                                    SettingsPin.CHARGING -> Icons.Outlined.Bolt
                                    SettingsPin.UPDATES -> Icons.Outlined.SystemUpdate
                                    SettingsPin.GESTURES -> Icons.Outlined.TouchApp
                                    SettingsPin.WALLPAPER -> Icons.Outlined.Wallpaper
                                    SettingsPin.PRIVACY -> Icons.Outlined.Lock
                                }
                                val tint = listOf(mint, if (light) Color(0xFFAD5900) else Color(0xFFFFC583),
                                    if (light) Color(0xFF7252A5) else Color(0xFFCFABFF),
                                    if (light) Color(0xFF2A659E) else Color(0xFF9BC8FF))[index]
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    if (pin == SettingsPin.WEATHER) {
                                        Box(Modifier.size(36.dp)) {
                                            Icon(Icons.Outlined.WbSunny, null, Modifier.size(24.dp), tint)
                                            Icon(Icons.Outlined.Cloud, null, Modifier.size(27.dp).align(Alignment.BottomEnd), tint)
                                        }
                                    } else Icon(glyph, null, Modifier.size(36.dp), tint)
                                    if (editing) Icon(Icons.Outlined.Edit, "Change shortcut", Modifier.size(19.dp), palette.ink)
                                }
                                Column {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(pin.label, Modifier.weight(1f), fontSize = 16.sp, lineHeight = 20.sp,
                                            fontWeight = FontWeight.SemiBold, color = palette.ink)
                                        if (checked != null && !editing) SettingsSwitch(checked)
                                    }
                                    if (checked == null) {
                                        val detail = when (pin) {
                                            SettingsPin.LAYOUT -> prefs.homeLayout.displayName
                                            SettingsPin.WEATHER -> (prefs.weatherCity.ifBlank { state.weather?.locationName ?: "Set location" }) +
                                                if (prefs.tempUnit == TempUnit.FAHRENHEIT) " · °F" else " · °C"
                                            SettingsPin.ICONS -> "${prefs.iconSizeDp.toInt()} dp"
                                            SettingsPin.UPDATES -> if (update) "Update available" else state.appVersionName
                                            else -> "Configure"
                                        }
                                        Text(detail, fontSize = 14.sp, lineHeight = 19.sp, color = palette.inkMuted,
                                            maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                }
                            }
                        }
                    }
                }
                item {
                    Text("All settings", Modifier.padding(start = 3.dp, top = 11.dp, bottom = 12.dp),
                        fontSize = 23.sp, fontWeight = FontWeight.Bold, color = palette.ink)
                    val shape = RoundedCornerShape(19.dp)
                    Column(Modifier.clip(shape).background(glass).border(1.dp, border, shape)) {
                        listOf(
                            Triple("Home & decks", Icons.Outlined.Layers, SettingsCategory.HOME_DECKS),
                            Triple("Appearance", Icons.Outlined.Palette, SettingsCategory.APPEARANCE),
                            Triple("Apps & privacy", Icons.Outlined.Shield, SettingsCategory.DRAWER_PRIVACY),
                            Triple("Gestures", Icons.Outlined.TouchApp, SettingsCategory.GESTURES_WEATHER),
                            Triple("System & updates", Icons.Outlined.Sync, SettingsCategory.SYSTEM_UPDATES)
                        ).forEachIndexed { i, (label, icon, target) ->
                            if (i > 0) HorizontalDivider(Modifier.padding(start = 54.dp, end = 14.dp), color = border)
                            Row(Modifier.fillMaxWidth().clickable { category(target) }.heightIn(min = 48.dp)
                                .padding(horizontal = 15.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(icon, null, Modifier.size(23.dp), palette.ink)
                                Text(label, Modifier.weight(1f).padding(start = 16.dp), fontSize = 16.sp,
                                    fontWeight = FontWeight.Medium, color = palette.ink)
                                if (update && target == SettingsCategory.SYSTEM_UPDATES) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        modifier = Modifier.padding(end = 4.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(8.dp)
                                                .clip(CircleShape)
                                                .background(Color(0xFF22C55E))
                                        )
                                        Text("Update", color = mint, fontWeight = FontWeight.SemiBold)
                                    }
                                }
                                Icon(Icons.AutoMirrored.Outlined.KeyboardArrowRight, null, tint = palette.ink)
                            }
                        }
                    }
                }
                if (!state.isDefaultHome) item {
                    TextButton(onClick = callbacks.onOpenDefaultLauncher, modifier = Modifier.fillMaxWidth()) {
                        Text("Set Spine as default launcher", color = mint)
                    }
                }
            }
        }
    }
}
