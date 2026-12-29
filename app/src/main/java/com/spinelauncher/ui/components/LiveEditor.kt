package com.spinelauncher.ui.components

import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.*
import androidx.compose.material3.*
import com.spinelauncher.ui.theme.SpineText as Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.*
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.*
import com.spinelauncher.LauncherUiState
import com.spinelauncher.data.*
import com.spinelauncher.ui.theme.LocalSpinePalette

@Composable
private fun Choices(labels: List<String>, selected: Int, modifier: Modifier, select: (Int) -> Unit) {
    val palette = LocalSpinePalette.current
    Row(modifier.clip(CircleShape).background(palette.ink.copy(.09f))
        .border(1.dp, palette.ink.copy(.24f), CircleShape).padding(2.dp)) {
        labels.forEachIndexed { i, label ->
            val active = i == selected
            Box(Modifier.weight(1f).clip(CircleShape)
                .background(if (active) settingsAccent else Color.Transparent)
                .clickable { select(i) }.heightIn(min = 32.dp), contentAlignment = Alignment.Center) {
                Text(label, fontSize = 15.sp, fontWeight = FontWeight.Medium,
                    color = if (!active) palette.ink else if (palette.isLight) Color.White else Color(0xFF10271C))
            }
        }
    }
}

@Composable
private fun EditorRow(label: String, detail: String = "", checked: Boolean? = null, click: () -> Unit) {
    val ink = LocalSpinePalette.current.ink
    Row(Modifier.fillMaxWidth().settingAction(checked, click).heightIn(min = 44.dp),
        verticalAlignment = Alignment.CenterVertically) {
        Text(label, Modifier.weight(1f), color = ink, fontSize = 17.sp)
        if (checked != null) SettingsSwitch(checked)
        else {
            Text(detail, Modifier.widthIn(max = 162.dp), color = ink, fontSize = 16.sp,
                maxLines = 1, overflow = TextOverflow.Ellipsis)
            Icon(Icons.AutoMirrored.Outlined.KeyboardArrowRight, null, tint = ink)
        }
    }
    HorizontalDivider(color = ink.copy(.17f))
}

@Composable
internal fun LiveEditor(state: LauncherUiState, callbacks: SpineSettingsCallbacks, tab: EditorTab) {
    val p = state.prefs
    val palette = LocalSpinePalette.current
    val ink = palette.ink
    val accent = settingsAccent
    var dialog by remember(tab) { mutableStateOf(false) }
    if (dialog) {
        AlertDialog(onDismissRequest = { dialog = false },
            title = { Text(if (tab == EditorTab.LAYOUT) "Home layout" else "Icon shape") },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    val labels = if (tab == EditorTab.LAYOUT) HomeLayout.entries.map { it.displayName }
                        else IconShapeStyle.entries.map { it.name.lowercase().replace('_', ' ') }
                    labels.forEachIndexed { index, name ->
                        TextButton(onClick = {
                            if (tab == EditorTab.LAYOUT) callbacks.onSetHomeLayout(HomeLayout.entries[index])
                            else callbacks.onSetIconShapeStyle(IconShapeStyle.entries[index])
                            dialog = false
                        }) { Text(name.replaceFirstChar { it.uppercase() }) }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { dialog = false }) { Text("Cancel") } })
    }
    BoxWithConstraints(Modifier.fillMaxSize().pointerInput(Unit) { detectTapGestures { } }
        .background(Brush.verticalGradient(listOf(Color.Black.copy(.45f), Color.Transparent), endY = 440f))) {
        val heightPx = constraints.maxHeight.toFloat()
        val fraction = callbacks.sheetFraction
        Column(Modifier.statusBarsPadding().padding(horizontal = 22.dp)) {
            Row(Modifier.heightIn(min = 56.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("Edit home", Modifier.weight(1f), fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.White)
                Button(onClick = callbacks.onClose, colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF9CF4CE), contentColor = Color(0xFF10271C))) { Text("Done", fontSize = 16.sp) }
            }
            if (this@BoxWithConstraints.maxHeight * (1f - fraction) > 330.dp && p.homeLayout != HomeLayout.SPINE_RAIL)
                Text(state.clockBattery.timeText, fontSize = 56.sp, lineHeight = 62.sp,
                    fontWeight = FontWeight.Light, color = Color.White, maxLines = 1)
        }
        val shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
        Column(Modifier.align(Alignment.BottomCenter).fillMaxWidth().fillMaxHeight(fraction)
            .clip(shape).background(if (palette.isLight) Color(0xFAF3F8F5) else Color(0xFA202827))
            .border(1.dp, ink.copy(.25f), shape).navigationBarsPadding().padding(horizontal = 20.dp)) {
            var drag by remember { mutableFloatStateOf(fraction) }
            Column(Modifier.fillMaxWidth().draggable(rememberDraggableState { dy ->
                drag = (drag - dy / heightPx).coerceIn(.36f, .85f)
                callbacks.onSheetFraction(drag)
            }, Orientation.Vertical, onDragStarted = { drag = fraction })) {
                Box(Modifier.align(Alignment.CenterHorizontally).padding(top = 8.dp)
                    .size(38.dp, 4.dp).background(ink.copy(.65f), CircleShape))
                Row(Modifier.heightIn(min = 48.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(tab.icon, null, Modifier.size(30.dp), if (tab == EditorTab.WEATHER && !palette.isLight) Color(0xFFFFCA61) else accent)
                    Text(tab.title, Modifier.padding(start = 12.dp), fontSize = 23.sp, fontWeight = FontWeight.Bold, color = ink)
                }
            }
            Choices(EditorTab.entries.map { it.title }, tab.ordinal, Modifier.fillMaxWidth()) {
                callbacks.onEditHome(EditorTab.entries[it])
            }
            key(tab) {
                Column(Modifier.verticalScroll(rememberScrollState()).padding(top = 4.dp)) {
                    when (tab) {
                        EditorTab.WEATHER -> {
                            EditorRow("Location", p.weatherCity.ifBlank { state.weather?.locationName ?: "Device location" }, click = callbacks.onWeatherSetup)
                            Row(Modifier.heightIn(min = 44.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text("Units", Modifier.weight(1f), color = ink, fontSize = 17.sp)
                                Choices(listOf("°F", "°C"), p.tempUnit.ordinal, Modifier.width(128.dp)) {
                                    callbacks.onSetTempUnit(TempUnit.entries[it])
                                }
                            }
                            HorizontalDivider(color = ink.copy(.17f))
                            EditorRow("Animate weather", checked = p.animateWeather) { callbacks.onSetAnimateWeather(!p.animateWeather) }
                            EditorRow("Weather app", state.preferredWeatherAppLabel ?: "Choose") { callbacks.onPickPreferredWeatherApp() }
                        }
                        EditorTab.LAYOUT -> {
                            EditorRow("Home layout", p.homeLayout.displayName) { dialog = true }
                            EditorRow("Living Halo", checked = p.haloRingEnabled) { callbacks.onSetHaloRingEnabled(!p.haloRingEnabled) }
                            EditorRow("Charging animation", checked = p.chargingAnimationEnabled) { callbacks.onSetChargingAnimationEnabled(!p.chargingAnimationEnabled) }
                            EditorRow("Show deck bar", checked = !p.hideDeckBar) { callbacks.onSetHideDeckBar(!p.hideDeckBar) }
                        }
                        EditorTab.ICONS -> {
                            Text("Icon size · " + p.iconSizeDp.toInt() + " dp", color = ink, fontSize = 17.sp)
                            Slider(p.iconSizeDp, callbacks.onSetIconSizeDp, valueRange = 44f..64f, steps = 19)
                            EditorRow("Icon shape", p.iconShapeStyle.name.lowercase().replace('_', ' ')) { dialog = true }
                            EditorRow("App labels", checked = p.showAppLabels) { callbacks.onSetShowAppLabels(!p.showAppLabels) }
                        }
                    }
                    Row(Modifier.fillMaxWidth().clickable { callbacks.onEditHome(null) }.heightIn(min = 48.dp),
                        verticalAlignment = Alignment.CenterVertically) {
                        Text("All settings", color = accent, fontSize = 17.sp, fontWeight = FontWeight.Medium)
                        Icon(Icons.AutoMirrored.Outlined.ArrowForward, null, Modifier.padding(start = 8.dp).size(20.dp), accent)
                    }
                }
            }
        }
    }
}
