package com.spinelauncher.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.Icon
import com.spinelauncher.ui.theme.SpineText as Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.*
import com.spinelauncher.data.*
import com.spinelauncher.ui.theme.LocalSpinePalette

@Composable
internal fun T9AlertCount(count: Int, modifier: Modifier) {
    Box(modifier.background(Color(0xFF99F9D2), CircleShape).border(1.dp, Color(0xFF175842), CircleShape)
        .defaultMinSize(20.dp, 20.dp).padding(horizontal = 4.dp).semantics {
            contentDescription = if (count == 1) "1 alert" else "$count alerts"
        }, contentAlignment = Alignment.Center) {
        Text(if (count > 99) "99+" else count.toString(), color = Color(0xFF092F22),
            fontSize = 11.sp, lineHeight = 14.sp, fontWeight = FontWeight.Bold,
            modifier = Modifier.clearAndSetSemantics {})
    }
}

@Composable
internal fun T9NotificationRow(alerts: T9Alerts, prefs: LauncherPrefs,
                               cache: MonochromeIconCache, launch: (AppEntry) -> Unit) {
    val pill = T9Option.PILL in prefs.t9Options
    val startOpen = T9Option.ROW in prefs.t9Options
    if (alerts.apps.isEmpty() || (!pill && !startOpen)) return
    var expanded by remember(startOpen, pill) { mutableStateOf(startOpen) }
    val mint = settingsAccent
    val ink = LocalSpinePalette.current.ink
    BackHandler(enabled = pill && expanded) { expanded = false }
    if (pill) {
        val count = alerts.total
        val apps = alerts.apps.size
        Row(Modifier.fillMaxWidth().padding(bottom = 8.dp).clip(CircleShape)
            .background(if (LocalSpinePalette.current.isLight) Color(0xE6EDFFF7) else Color(0xE312382E))
            .border(1.5.dp, mint.copy(.85f), CircleShape)
            .semantics { stateDescription = if (expanded) "Expanded" else "Collapsed" }
            .clickable { expanded = !expanded }.heightIn(min = 48.dp).padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Icon(Icons.Outlined.Notifications, null, tint = mint)
            val total = if (count == 1) "1 alert" else "$count alerts"
            Text(total + if (apps == 1) " · 1 app" else " · $apps apps", Modifier.weight(1f),
                color = ink, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            Icon(if (expanded) Icons.Outlined.KeyboardArrowUp else Icons.Outlined.KeyboardArrowDown, null, tint = mint)
        }
    }
    if (expanded) LazyRow(Modifier.fillMaxWidth().padding(bottom = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally)) {
        items(alerts.apps, key = { it.id }) { app ->
            Column(Modifier.width(72.dp).clickable { launch(app) }, horizontalAlignment = Alignment.CenterHorizontally) {
                Box(Modifier.size(60.dp), contentAlignment = Alignment.Center) {
                    AppThumbnail(app, cache, prefs.iconPackPackage, Modifier.size(48.dp)
                        .border(1.5.dp, mint, CircleShape).padding(4.dp))
                    T9AlertCount(alerts.counts.getValue(app.id), Modifier.align(Alignment.TopEnd))
                }
                Text(app.label, color = ink, fontSize = 12.sp, lineHeight = 15.sp,
                    maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}
