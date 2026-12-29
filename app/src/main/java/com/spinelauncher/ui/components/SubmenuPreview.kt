package com.spinelauncher.ui.components

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.Icon
import com.spinelauncher.ui.theme.SpineText as Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.*
import com.spinelauncher.LauncherUiState
import com.spinelauncher.data.*
import com.spinelauncher.ui.theme.LocalSpinePalette
import com.spinelauncher.ui.theme.SpineArchitecturalBackdrop
import kotlin.math.*

@Composable
internal fun SettingsGroupCard(
    title: String, icon: ImageVector, summary: String,
    modifier: Modifier = Modifier, initialOpen: Boolean = false,
    tint: Color = settingsAccent, chrome: Float = 1f,
    content: @Composable ColumnScope.() -> Unit
) {
    val palette = LocalSpinePalette.current
    var open by rememberSaveable(title) { mutableStateOf(initialOpen) }
    val shape = RoundedCornerShape(18.dp)
    val ink = palette.ink
    Column(modifier.fillMaxWidth().clip(shape)
        .background(if (palette.isLight) Color.White.copy(.85f * chrome) else Color.White.copy(.095f * chrome))
        .border(1.dp, ink.copy(.15f * chrome), shape)) {
        Row(Modifier.fillMaxWidth().semantics { stateDescription = if (open) "Expanded" else "Collapsed" }
            .clickable(onClickLabel = if (open) "Collapse" else "Expand") { open = !open }
            .padding(horizontal = 15.dp, vertical = 15.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, Modifier.size(25.dp), if (palette.isLight) settingsAccent else tint)
            Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
                Text(title, color = ink, fontSize = 17.sp, lineHeight = 21.sp, fontWeight = FontWeight.SemiBold)
                if (!open) Text(summary, color = palette.inkMuted, fontSize = 14.sp, lineHeight = 19.sp,
                    maxLines = 2, overflow = TextOverflow.Ellipsis)
            }
            Icon(if (open) Icons.Outlined.KeyboardArrowUp else Icons.Outlined.KeyboardArrowDown, null, tint = ink)
        }
        if (open) {
            Column(Modifier.fillMaxWidth().padding(start = 15.dp, end = 15.dp, bottom = 14.dp)) {
                androidx.compose.material3.HorizontalDivider(color = ink.copy(.15f * chrome))
                Spacer(Modifier.height(6.dp))
                content()
            }
        }
    }
}

@Composable
internal fun AppThumbnail(app: AppEntry, cache: MonochromeIconCache, pack: String?, modifier: Modifier) {
    val isDarkMode = !LocalSpinePalette.current.isLight
    val asset by produceState(cache.getCached(app.id, pack, isDarkMode), app.id, pack, isDarkMode) {
        value = cache.loadAsset(app, pack, isDarkMode)
    }
    val image = asset?.originalColor
    if (image != null) Image(image, app.label, modifier)
    else {
        val glyph = remember(app) { BespokeGlyphLibrary.resolveGlyph(app) }
        val colors = listOf(0xFF3265BA, 0xFF8960A1, 0xFF287761, 0xFFB84843, 0xFF98612E)
        Box(modifier.background(Color(colors[app.packageName.hashCode().mod(colors.size)]), CircleShape),
            contentAlignment = Alignment.Center) {
            if (glyph != null) Icon(glyph, app.label, Modifier.fillMaxSize(.64f), Color.White)
            else Text(app.firstLetter.toString(), fontSize = 12.sp, color = Color.White)
        }
    }
}

@Composable
internal fun DeckRows(state: LauncherUiState, cache: MonochromeIconCache, edit: (Int) -> Unit) {
    val palette = LocalSpinePalette.current
    val apps = remember(state.allApps) { state.allApps.associateBy { it.id } }
    state.decks.forEachIndexed { index, deck ->
        val entries = deck.appIds.mapNotNull { apps[it] }
        Row(Modifier.fillMaxWidth().clickable { edit(index) }.heightIn(min = 50.dp),
            verticalAlignment = Alignment.CenterVertically) {
            Text(deck.name, Modifier.weight(.32f), color = palette.ink, fontSize = 16.sp,
                fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Row(Modifier.weight(.68f).padding(end = 8.dp), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                if (entries.isEmpty()) Text("Choose apps", color = settingsAccent, fontSize = 14.sp)
                entries.forEach { app ->
                    key(app.id) {
                        AppThumbnail(app, cache, state.prefs.iconPackPackage, Modifier.weight(1f, fill = false).size(27.dp))
                    }
                }
            }
            Icon(Icons.Outlined.Edit, "Edit " + deck.name, Modifier.size(19.dp), palette.ink)
        }
        androidx.compose.material3.HorizontalDivider(color = palette.ink.copy(.14f))
    }
}

// Shared normalized app positions keep the thumbnails and larger preview in sync.
private fun HomeLayout.position(i: Int, count: Int, left: Boolean): Offset {
    val t = if (count <= 1) .5f else i.toFloat() / (count - 1)
    return when (this) {
        HomeLayout.THUMB_ARC -> Offset(.12f + t * .76f, .17f + .33f * (2*t-1).pow(2))
        HomeLayout.CRESCENT_BAR -> Offset(.1f + t * .8f, .73f + .12f * sin(t * PI).toFloat())
        HomeLayout.SPINE_RAIL -> Offset(if (left) .16f else .84f, .09f + .82f*t)
        HomeLayout.NEBULA_CONSOLE -> Offset(if (i % 2 == 0) .15f else .85f, .2f + .3f * (i / 2))
        HomeLayout.ORBIT_DIAL -> {
            val angle = 2 * PI * i / count
            Offset(.5f + .34f * cos(angle).toFloat(), .5f + .37f * sin(angle).toFloat())
        }
    }
}

@Composable
internal fun LayoutPreview(state: LauncherUiState, cache: MonochromeIconCache, edit: () -> Unit) {
    val p = state.prefs
    val layout = p.homeLayout
    val palette = LocalSpinePalette.current
    val shape = RoundedCornerShape(19.dp)
    val apps = state.activeDeckApps.take(if (layout == HomeLayout.SPINE_RAIL) 7 else 6)
    BoxWithConstraints(Modifier.fillMaxWidth().height(196.dp).clip(shape)
        .border(1.dp, palette.ink.copy(.18f), shape).clickable(onClickLabel = "Edit home", onClick = edit)) {
        if (p.useSystemWallpaper) {
            Canvas(Modifier.fillMaxSize()) {
                drawRect(Brush.verticalGradient(listOf(Color(0xFF104352), Color(0xFFDB9C7B), Color(0xFF113D40))))
                repeat(5) { layer ->
                    val path = Path().apply {
                        moveTo(0f, size.height)
                        for (j in 0..100) {
                            val y = .38f + .14f * layer + .08f * sin(j*.075f + layer*3) + .012f * sin(j*1.7f)
                            lineTo(size.width*j/100, size.height*y)
                        }
                        lineTo(size.width, size.height)
                        close()
                    }
                    drawPath(path, Color(0xFF04292F).copy(alpha = .45f + layer*.1f))
                }
            }
        } else SpineArchitecturalBackdrop(state.isLightMode, state.activeStudioWallpaper, Modifier.fillMaxSize())
        Box(Modifier.fillMaxSize().background(Color.Black.copy(.18f)))
        val centerY = when (layout) {
            HomeLayout.THUMB_ARC -> .64f
            HomeLayout.CRESCENT_BAR -> .34f
            else -> .5f
        }
        val diameter = if (layout == HomeLayout.ORBIT_DIAL) 96.dp else 108.dp
        if (layout != HomeLayout.SPINE_RAIL) {
            Box(Modifier.align(Alignment.Center).offset(y = maxHeight * (centerY - .5f)).size(diameter)
                .background(if (palette.isLight) Color(0xE8FFFFFF) else Color(0xCC102928), CircleShape)
                .border(1.dp, Color.White.copy(.55f), CircleShape), contentAlignment = Alignment.Center) {
                if (p.haloRingEnabled) Canvas(Modifier.fillMaxSize()) {
                    val weather = state.weather
                    val progress = if (weather != null) LivingHaloResolver.weatherProgress(weather)
                        else state.clockBattery.batteryPercent / 100f
                    val tint = if (weather != null) Color(LivingHaloResolver.weatherColorArgb(weather)) else Color(0xFF9CF4CE)
                    drawArc(tint, -90f, 360f * progress, false,
                        style = androidx.compose.ui.graphics.drawscope.Stroke(3.dp.toPx(), cap = StrokeCap.Round))
                }
                if (state.weather != null) Box(Modifier.fillMaxSize(.76f)) { WeatherDomeFace(state) }
                else Text(state.clockBattery.timeText, color = palette.ink, fontSize = 23.sp)
            }
        } else Text(state.clockBattery.timeText, Modifier.align(Alignment.Center), color = Color.White, fontSize = 38.sp)
        val size = if (layout == HomeLayout.SPINE_RAIL) 23.dp else (p.iconSizeDp * .61f).dp
        apps.forEachIndexed { i, app ->
            val pos = layout.position(i, apps.size, p.railSide == RailSide.LEFT)
            key(app.id) {
                AppThumbnail(app, cache, p.iconPackPackage, Modifier.offset(maxWidth * pos.x - size/2,
                    maxHeight * pos.y - size/2).size(size))
            }
        }
        Icon(Icons.Outlined.Edit, "Edit home", Modifier.align(if (layout == HomeLayout.SPINE_RAIL && p.railSide == RailSide.RIGHT) Alignment.BottomStart else Alignment.BottomEnd).padding(8.dp)
            .background(Color.Black.copy(.5f), CircleShape).padding(7.dp).size(16.dp), Color.White)
    }
}

@Composable
internal fun LayoutChoices(prefs: LauncherPrefs, choose: (HomeLayout) -> Unit) {
    val options = listOf(HomeLayout.THUMB_ARC, HomeLayout.ORBIT_DIAL, HomeLayout.SPINE_RAIL,
        HomeLayout.NEBULA_CONSOLE, HomeLayout.CRESCENT_BAR)
    val scroll = rememberLazyListState(initialFirstVisibleItemIndex = (options.indexOf(prefs.homeLayout) - 1).coerceAtLeast(0))
    LaunchedEffect(prefs.homeLayout) {
        val index = options.indexOf(prefs.homeLayout)
        val info = scroll.layoutInfo
        val item = info.visibleItemsInfo.find { it.index == index }
        if (item == null || item.offset < 0 || item.offset + item.size > info.viewportEndOffset) {
            scroll.animateScrollToItem((index - 1).coerceAtLeast(0))
        }
    }
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val width = ((maxWidth - 32.dp)/3).coerceIn(101.dp, 142.dp)
        LazyRow(state = scroll, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(options) { layout ->
                val active = prefs.homeLayout == layout
                val mint = settingsAccent
                val ink = LocalSpinePalette.current.ink
                val shape = RoundedCornerShape(15.dp)
                Box(Modifier.width(width).clip(shape).background(if (active) mint.copy(.13f) else ink.copy(.08f))
                    .border(if (active) 2.dp else 1.dp, if (active) mint else ink.copy(.2f), shape)
                    .semantics { selected = active }.clickable { choose(layout) }.padding(vertical = 9.dp)) {
                    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                        Canvas(Modifier.size(60.dp, 35.dp)) {
                            repeat(6) { i ->
                                val pos = layout.position(i, 6, prefs.railSide == RailSide.LEFT)
                                drawCircle(ink, 2.5.dp.toPx(), Offset(size.width*pos.x, size.height*pos.y))
                            }
                            if (layout != HomeLayout.SPINE_RAIL) {
                                val y = when (layout) {
                                    HomeLayout.THUMB_ARC -> .72f
                                    HomeLayout.CRESCENT_BAR -> .32f
                                    else -> .5f
                                }
                                drawCircle(ink.copy(.45f), 7.dp.toPx(), Offset(size.width/2, size.height*y))
                            }
                        }
                        Text(layout.displayName, textAlign = androidx.compose.ui.text.style.TextAlign.Center, fontSize = 13.sp, color = ink, fontWeight = FontWeight.SemiBold)
                    }
                    if (active) Icon(Icons.Outlined.Check, "Selected", Modifier.align(Alignment.TopEnd)
                        .padding(end = 6.dp).size(17.dp).background(mint, CircleShape), if (LocalSpinePalette.current.isLight) Color.White else Color.Black)
                }
            }
        }
    }
}
