package com.spinelauncher.ui.components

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
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import com.spinelauncher.ui.theme.SpineText as Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.spinelauncher.data.AppEntry
import com.spinelauncher.data.AppProfileType
import com.spinelauncher.data.LauncherPrefs
import com.spinelauncher.data.MonochromeIconCache
import com.spinelauncher.ui.theme.LocalSpinePalette
import java.util.Locale

/**
 * Pure-Kotlin detector that surfaces installed weather apps at the top of Spine's
 * Choose Weather App picker (alongside the built-in Google Weather option).
 */
object WeatherAppCatalog {

    private val knownHints = listOf(
        "weather",
        "sec.android.daemonapp",
        "accuweather",
        "wunderground",
        "breezy",
        "overdrop",
        "carrot",
        "myradar",
        "windy",
        "rainviewer",
        "foreca",
        "meteo",
        "clime",
        "flowx",
        "shadowweather",
        "weawow",
        "1weather",
        "yahoo.mobile.client.android.weather",
        "twc.android",
        "no.nrk.yr",
        "darksky",
        "forecast"
    )

    fun isLikelyWeatherApp(packageName: String, label: String): Boolean {
        val pkg = packageName.lowercase(Locale.US)
        val lbl = label.lowercase(Locale.US)
        return knownHints.any { hint -> pkg.contains(hint) || lbl.contains(hint) }
    }

    fun partitionApps(apps: List<AppEntry>): Pair<List<AppEntry>, List<AppEntry>> {
        val weather = mutableListOf<AppEntry>()
        val others = mutableListOf<AppEntry>()
        apps.forEach { app ->
            if (isLikelyWeatherApp(app.packageName, app.originalLabel) || isLikelyWeatherApp(app.packageName, app.label)) {
                weather.add(app)
            } else {
                others.add(app)
            }
        }
        return weather to others
    }
}

@Composable
fun WeatherAppPickerOverlay(
    allApps: List<AppEntry>,
    selectedAppId: String?,
    prefs: LauncherPrefs,
    iconCache: MonochromeIconCache,
    onSelectGoogleWeather: () -> Unit,
    onSelectApp: (AppEntry) -> Unit,
    onClearPreferred: () -> Unit,
    onDismiss: () -> Unit
) {
    val palette = LocalSpinePalette.current
    var query by remember { mutableStateOf("") }

    val q = query.trim().lowercase(Locale.US)
    val showGoogleWeather = q.isEmpty() || "google weather".contains(q) || "google".contains(q) || "weather".contains(q) || "froggy".contains(q)

    val filtered = remember(allApps, q) {
        if (q.isEmpty()) allApps
        else allApps.filter {
            it.label.lowercase(Locale.US).contains(q) ||
                it.originalLabel.lowercase(Locale.US).contains(q) ||
                it.packageName.lowercase(Locale.US).contains(q)
        }
    }
    val (weatherApps, otherApps) = remember(filtered) { WeatherAppCatalog.partitionApps(filtered) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.drawerScrim)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
            .clickable(onClick = onDismiss)
            .padding(20.dp),
        contentAlignment = Alignment.Center
    ) {
        val cardShape = RoundedCornerShape(26.dp)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .clip(cardShape)
                .background(palette.glassCard)
                .border(1.dp, palette.glassBorder, cardShape)
                .clickable(enabled = false) {}
                .padding(18.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(palette.accentContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.WbSunny,
                        contentDescription = null,
                        tint = palette.onAccentContainer,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Choose Weather App",
                        color = palette.ink,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "Opens when you tap the circular Weather dome",
                        color = palette.inkMuted,
                        fontSize = 12.sp
                    )
                }
                IconButton(onClick = onDismiss, modifier = Modifier.size(36.dp)) {
                    Icon(
                        imageVector = Icons.Outlined.Close,
                        contentDescription = "Close",
                        tint = palette.inkMuted,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            val searchShape = RoundedCornerShape(14.dp)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(searchShape)
                    .background(palette.glassSurface)
                    .border(1.dp, palette.glassBorder, searchShape)
                    .padding(horizontal = 12.dp, vertical = 10.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.Search,
                    contentDescription = null,
                    tint = palette.inkMuted,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Box(modifier = Modifier.weight(1f)) {
                    if (query.isEmpty()) {
                        Text(
                            text = "Search Google Weather or installed apps...",
                            color = palette.inkFaint,
                            fontSize = 13.sp
                        )
                    }
                    BasicTextField(
                        value = query,
                        onValueChange = { query = it },
                        singleLine = true,
                        textStyle = TextStyle(color = palette.ink, fontSize = 13.sp),
                        cursorBrush = SolidColor(palette.accent),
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

            Spacer(modifier = Modifier.height(12.dp))

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (showGoogleWeather) {
                    item(key = "hdr_builtin") {
                        Text(
                            text = "BUILT-IN WEATHER OPTION",
                            color = palette.accent,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 1.4.sp,
                            modifier = Modifier.padding(top = 2.dp, bottom = 2.dp)
                        )
                    }
                    item(key = "opt_google_weather") {
                        val isSelected = selectedAppId == LauncherPrefs.GOOGLE_WEATHER_APP_ID
                        val rowShape = RoundedCornerShape(16.dp)
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(rowShape)
                                .background(if (isSelected) palette.accentContainer else palette.glassSurface)
                                .border(
                                    width = 1.dp,
                                    color = if (isSelected) palette.accent else palette.glassBorder,
                                    shape = rowShape
                                )
                                .clickable(onClick = onSelectGoogleWeather)
                                .padding(horizontal = 12.dp, vertical = 10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF38BDF8).copy(alpha = 0.22f))
                                    .border(1.dp, Color(0xFF38BDF8).copy(alpha = 0.55f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.WbSunny,
                                    contentDescription = "Google Weather",
                                    tint = Color(0xFF38BDF8),
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Google Weather",
                                    color = if (isSelected) palette.onAccentContainer else palette.ink,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "Opens Google's built-in Weather experience",
                                    color = if (isSelected) palette.onAccentContainer.copy(alpha = 0.80f) else palette.inkMuted,
                                    fontSize = 11.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Outlined.Check,
                                    contentDescription = "Selected",
                                    tint = palette.accent,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }

                if (weatherApps.isNotEmpty()) {
                    item(key = "hdr_weather_apps") {
                        Text(
                            text = "DETECTED WEATHER APPS",
                            color = palette.accent,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 1.4.sp,
                            modifier = Modifier.padding(top = 8.dp, bottom = 2.dp)
                        )
                    }
                    items(weatherApps, key = { "wx_${it.id}" }) { app ->
                        WeatherPickerAppRow(
                            app = app,
                            isSelected = app.id == selectedAppId,
                            prefs = prefs,
                            iconCache = iconCache,
                            onClick = { onSelectApp(app) }
                        )
                    }
                }

                if (otherApps.isNotEmpty()) {
                    item(key = "hdr_other_weather") {
                        Text(
                            text = if (weatherApps.isNotEmpty()) "ALL OTHER APPS" else "ALL APPS",
                            color = palette.inkMuted,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 1.4.sp,
                            modifier = Modifier.padding(top = 8.dp, bottom = 2.dp)
                        )
                    }
                    items(otherApps, key = { "wother_${it.id}" }) { app ->
                        WeatherPickerAppRow(
                            app = app,
                            isSelected = app.id == selectedAppId,
                            prefs = prefs,
                            iconCache = iconCache,
                            onClick = { onSelectApp(app) }
                        )
                    }
                }

                if (!showGoogleWeather && weatherApps.isEmpty() && otherApps.isEmpty()) {
                    item(key = "wx_empty") {
                        Text(
                            text = "No apps match \"$query\".",
                            color = palette.inkMuted,
                            fontSize = 13.sp,
                            modifier = Modifier.padding(vertical = 20.dp)
                        )
                    }
                }
            }

            if (selectedAppId != null) {
                Spacer(modifier = Modifier.height(10.dp))
                val resetShape = RoundedCornerShape(14.dp)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(resetShape)
                        .background(palette.glassSurface)
                        .border(1.dp, palette.glassBorder, resetShape)
                        .clickable(onClick = onClearPreferred)
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Reset Preferred Weather App",
                        color = palette.inkMuted,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}

@Composable
private fun WeatherPickerAppRow(
    app: AppEntry,
    isSelected: Boolean,
    prefs: LauncherPrefs,
    iconCache: MonochromeIconCache,
    onClick: () -> Unit
) {
    val palette = LocalSpinePalette.current
    val rowShape = RoundedCornerShape(16.dp)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clip(rowShape)
            .background(if (isSelected) palette.accentContainer else palette.glassSurface.copy(alpha = 0.65f))
            .border(
                width = 1.dp,
                color = if (isSelected) palette.accent else palette.glassBorder.copy(alpha = 0.6f),
                shape = rowShape
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 9.dp)
    ) {
        MonochromeGlassIcon(
            app = app,
            iconCache = iconCache,
            size = 38.dp,
            cornerRadius = 12.dp,
            shapeStyle = prefs.iconShapeStyle,
            colorStyle = prefs.iconColorStyle,
            renderStyle = prefs.iconRenderStyle,
            iconPackPackage = prefs.iconPackPackage,
            useBespokeVectors = prefs.useBespokeVectors,
            railSide = prefs.railSide,
            onClick = onClick
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = if (app.profileType == AppProfileType.PERSONAL) app.label else "${app.label} (${app.profileType.label})",
                color = if (isSelected) palette.onAccentContainer else palette.ink,
                fontSize = 14.sp,
                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = app.packageName,
                color = if (isSelected) palette.onAccentContainer.copy(alpha = 0.72f) else palette.inkFaint,
                fontSize = 10.5.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        if (isSelected) {
            Icon(
                imageVector = Icons.Outlined.Check,
                contentDescription = "Selected",
                tint = palette.accent,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}
