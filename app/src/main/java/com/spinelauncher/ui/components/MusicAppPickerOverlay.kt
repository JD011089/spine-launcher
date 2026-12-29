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
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.Search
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
 * Pure-Kotlin music & audio app detector used to bubble installed music/podcast apps
 * to the top of Spine's Preferred Music App picker.
 */
object MusicAppCatalog {
    private val knownHints = listOf(
        "spotify",
        "youtubemusic",
        "apps.youtube.music",
        "apple.android.music",
        "music",
        "tidal",
        "soundcloud",
        "pandora",
        "amazon.mp3",
        "deezer",
        "qobuz",
        "bandcamp",
        "plexamp",
        "poweramp",
        "maxmpz.audioplayer",
        "symfonium",
        "musicolet",
        "blackplayer",
        "neutron",
        "foobar2000",
        "vlc",
        "audible",
        "pocketcasts",
        "shiftyjelly.pocketcasts",
        "podcasts",
        "overcast",
        "castbox",
        "antenna",
        "iheart",
        "tunein",
        "sirius",
        "audiobook",
        "smart.audiobook",
        "rimusic",
        "innertune",
        "metrolist",
        "spotube",
        "newpipe",
        "revanced.music"
    )

    fun isLikelyMusicApp(packageName: String, label: String): Boolean {
        val pkg = packageName.lowercase(Locale.US)
        val lbl = label.lowercase(Locale.US)
        return knownHints.any { hint -> pkg.contains(hint) || lbl.contains(hint) }
    }

    fun partitionApps(apps: List<AppEntry>): Pair<List<AppEntry>, List<AppEntry>> {
        val music = mutableListOf<AppEntry>()
        val others = mutableListOf<AppEntry>()
        apps.forEach { app ->
            if (isLikelyMusicApp(app.packageName, app.originalLabel) || isLikelyMusicApp(app.packageName, app.label)) {
                music.add(app)
            } else {
                others.add(app)
            }
        }
        return music to others
    }
}

@Composable
fun MusicAppPickerOverlay(
    allApps: List<AppEntry>,
    selectedAppId: String?,
    prefs: LauncherPrefs,
    iconCache: MonochromeIconCache,
    onSelectApp: (AppEntry) -> Unit,
    onClearPreferred: () -> Unit,
    onDismiss: () -> Unit
) {
    val palette = LocalSpinePalette.current
    var query by remember { mutableStateOf("") }

    val filtered = remember(allApps, query) {
        val q = query.trim().lowercase(Locale.US)
        if (q.isEmpty()) allApps
        else allApps.filter {
            it.label.lowercase(Locale.US).contains(q) ||
                it.originalLabel.lowercase(Locale.US).contains(q) ||
                it.packageName.lowercase(Locale.US).contains(q)
        }
    }
    val (musicApps, otherApps) = remember(filtered) { MusicAppCatalog.partitionApps(filtered) }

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
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(palette.accentContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.MusicNote,
                        contentDescription = null,
                        tint = palette.onAccentContainer,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Choose Music App",
                        color = palette.ink,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1
                    )
                    Text(
                        text = "Tapping the Media dome opens this app · Hold dome anytime to change",
                        color = palette.inkMuted,
                        fontSize = 11.sp,
                        maxLines = 2,
                        lineHeight = 14.sp
                    )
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

            Spacer(modifier = Modifier.height(12.dp))

            // Search bar
            val searchShape = RoundedCornerShape(999.dp)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(searchShape)
                    .background(palette.glassSurface)
                    .border(0.85.dp, palette.glassBorder, searchShape)
                    .padding(horizontal = 14.dp, vertical = 9.dp)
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
                            text = "Search music or podcast apps...",
                            color = palette.inkMuted,
                            fontSize = 12.5.sp
                        )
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

            Spacer(modifier = Modifier.height(12.dp))

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (musicApps.isNotEmpty()) {
                    item(key = "hdr_music") {
                        Text(
                            text = "DETECTED MUSIC & AUDIO APPS",
                            color = palette.accent,
                            fontSize = 10.5.sp,
                            letterSpacing = 1.4.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(vertical = 2.dp)
                        )
                    }
                    items(musicApps, key = { "mus_${it.id}" }) { app ->
                        MusicPickerAppRow(
                            app = app,
                            isSelected = app.id == selectedAppId,
                            prefs = prefs,
                            iconCache = iconCache,
                            onClick = { onSelectApp(app) }
                        )
                    }
                }

                if (otherApps.isNotEmpty()) {
                    item(key = "hdr_other") {
                        Text(
                            text = if (musicApps.isNotEmpty()) "ALL OTHER APPS" else "ALL APPS",
                            color = palette.inkMuted,
                            fontSize = 10.5.sp,
                            letterSpacing = 1.4.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(top = if (musicApps.isNotEmpty()) 8.dp else 2.dp, bottom = 2.dp)
                        )
                    }
                    items(otherApps, key = { "oth_${it.id}" }) { app ->
                        MusicPickerAppRow(
                            app = app,
                            isSelected = app.id == selectedAppId,
                            prefs = prefs,
                            iconCache = iconCache,
                            onClick = { onSelectApp(app) }
                        )
                    }
                }
            }

            if (selectedAppId != null) {
                Spacer(modifier = Modifier.height(10.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(999.dp))
                        .background(palette.glassSurface)
                        .border(0.85.dp, palette.glassBorder, RoundedCornerShape(999.dp))
                        .clickable(onClick = onClearPreferred)
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Reset Preferred Music App",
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
private fun MusicPickerAppRow(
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
            .background(if (isSelected) palette.accentContainer else palette.glassSurface)
            .border(
                width = if (isSelected) 1.dp else 0.75.dp,
                color = if (isSelected) palette.accent.copy(alpha = 0.55f) else palette.glassBorder,
                shape = rowShape
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 9.dp)
    ) {
        MonochromeGlassIcon(
            app = app,
            iconCache = iconCache,
            size = 38.dp,
            cornerRadius = 11.dp,
            shapeStyle = prefs.iconShapeStyle,
            colorStyle = prefs.iconColorStyle,
            renderStyle = prefs.iconRenderStyle,
            iconPackPackage = prefs.iconPackPackage,
            useBespokeVectors = prefs.useBespokeVectors,
            railSide = prefs.railSide,
            onClick = onClick
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = if (app.profileType == AppProfileType.PERSONAL) app.label else "${app.label} (${app.profileType.label})",
            color = if (isSelected) palette.onAccentContainer else palette.ink,
            fontSize = 14.sp,
            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        if (isSelected) {
            Icon(
                imageVector = Icons.Outlined.Check,
                contentDescription = "Selected",
                tint = palette.onAccentContainer,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}
