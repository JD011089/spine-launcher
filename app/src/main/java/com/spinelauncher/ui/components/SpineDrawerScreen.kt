package com.spinelauncher.ui.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Message
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.Call
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.spinelauncher.LauncherUiState
import com.spinelauncher.data.AppEntry
import com.spinelauncher.data.MonochromeIconCache
import com.spinelauncher.data.RailSide
import com.spinelauncher.data.ShortcutSearchResult
import com.spinelauncher.ui.theme.LocalSpinePalette
import kotlinx.coroutines.launch

private val ALPHABET = ('A'..'Z').toList()

private sealed interface DrawerRowItem {
    data class Header(val letter: Char) : DrawerRowItem
    data class AppRow(val app: AppEntry) : DrawerRowItem
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun SpineDrawerScreen(
    state: LauncherUiState,
    iconCache: MonochromeIconCache,
    onLaunchApp: (AppEntry) -> Unit,
    onLaunchShortcut: (ShortcutSearchResult) -> Unit,
    onDialContact: (String) -> Unit,
    onMessageContact: (String) -> Unit,
    onLaunchWebSearch: (String) -> Unit,
    onOpenAppInfo: (String) -> Unit,
    onHideApp: (String) -> Unit,
    onQueryChange: (String) -> Unit,
    onSelectLetter: (Char) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalSpinePalette.current
    val haptic = LocalHapticFeedback.current
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val prefs = state.prefs
    val railSide = prefs.railSide

    var actionMenuAppId by remember { mutableStateOf<String?>(null) }

    val rows: List<DrawerRowItem> = remember(state.filteredDrawerApps, state.searchQuery) {
        if (state.searchQuery.isNotBlank()) {
            state.filteredDrawerApps.map { DrawerRowItem.AppRow(it) }
        } else {
            buildList<DrawerRowItem> {
                var currentLetter: Char? = null
                state.filteredDrawerApps.forEach { app ->
                    if (app.firstLetter != currentLetter) {
                        currentLetter = app.firstLetter
                        add(DrawerRowItem.Header(app.firstLetter))
                    }
                    add(DrawerRowItem.AppRow(app))
                }
            }
        }
    }

    val letterIndexMap = remember(rows) {
        val map = mutableMapOf<Char, Int>()
        rows.forEachIndexed { idx, item ->
            if (item is DrawerRowItem.Header) {
                map.putIfAbsent(item.letter, idx)
            }
        }
        map
    }

    LaunchedEffect(listState.firstVisibleItemIndex, rows) {
        if (state.searchQuery.isBlank()) {
            val first = rows.getOrNull(listState.firstVisibleItemIndex)
            val letter = when (first) {
                is DrawerRowItem.Header -> first.letter
                is DrawerRowItem.AppRow -> first.app.firstLetter
                null -> null
            }
            if (letter != null && letter in 'A'..'Z' && letter != state.activeScrubberLetter) {
                onSelectLetter(letter)
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(palette.drawerScrim)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    start = if (railSide == RailSide.LEFT) 54.dp else 22.dp,
                    end = if (railSide == RailSide.RIGHT) 54.dp else 22.dp,
                    top = 18.dp,
                    bottom = 14.dp
                )
        ) {
            // Top bar: Frequent / Search + Close
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = if (state.searchQuery.isBlank()) "FREQUENT" else "UNIVERSAL SEARCH",
                    color = palette.inkMuted,
                    fontSize = 11.sp,
                    letterSpacing = 1.8.sp,
                    fontWeight = FontWeight.Medium
                )
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(palette.glassSurface)
                        .border(0.75.dp, palette.glassBorder, RoundedCornerShape(10.dp))
                        .clickable(onClick = onClose)
                        .padding(horizontal = 12.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = "Close",
                        color = palette.ink,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Normal
                    )
                }
            }

            // Frequent 4-app row when not typing
            if (state.searchQuery.isBlank() && state.frequentApps.isNotEmpty()) {
                Spacer(modifier = Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    state.frequentApps.forEach { app ->
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.weight(1f)
                        ) {
                            MonochromeGlassIcon(
                                app = app,
                                iconCache = iconCache,
                                size = 50.dp,
                                cornerRadius = 15.dp,
                                shapeStyle = prefs.iconShapeStyle,
                                colorStyle = prefs.iconColorStyle,
                                renderStyle = prefs.iconRenderStyle,
                                iconPackPackage = prefs.iconPackPackage,
                                useBespokeVectors = prefs.useBespokeVectors,
                                railSide = railSide,
                                onClick = { onLaunchApp(app) },
                                onLongClick = { onOpenAppInfo(app.packageName) }
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = app.label,
                                color = palette.inkMuted,
                                fontSize = 11.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))
            } else {
                Spacer(modifier = Modifier.height(12.dp))
            }

            // Instant Math OR Unit Conversion Card
            val instantAnswer = state.instantUnitResult ?: state.instantMathResult
            val instantTitle = if (state.instantUnitResult != null) "UNIT CONVERSION" else "INSTANT MATH"
            if (instantAnswer != null) {
                val cardShape = RoundedCornerShape(16.dp)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(cardShape)
                        .background(palette.glassSurface)
                        .border(1.dp, palette.glassBorder, cardShape)
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    Text(
                        text = instantTitle,
                        color = palette.inkMuted,
                        fontSize = 10.sp,
                        letterSpacing = 1.4.sp
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "= $instantAnswer",
                        color = palette.ink,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Light
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
            }

            // Alphabetized App List + Supercharged Search Sections
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Contacts section when searching
                if (state.contactResults.isNotEmpty()) {
                    item(key = "sec_contacts") {
                        Text(
                            text = "CONTACTS",
                            color = palette.inkMuted,
                            fontSize = 10.sp,
                            letterSpacing = 1.5.sp,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                    items(state.contactResults, key = { "contact_${it.id}" }) { contact ->
                        val cShape = RoundedCornerShape(15.dp)
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(cShape)
                                .background(palette.glassSurface)
                                .border(0.75.dp, palette.glassBorder, cShape)
                                .padding(horizontal = 12.dp, vertical = 9.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Person,
                                contentDescription = null,
                                tint = palette.ink,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = contact.name,
                                    color = palette.ink,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Medium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = contact.phoneNumber,
                                    color = palette.inkMuted,
                                    fontSize = 11.sp,
                                    maxLines = 1
                                )
                            }
                            IconButton(
                                onClick = { onMessageContact(contact.phoneNumber) },
                                modifier = Modifier.size(34.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Outlined.Message,
                                    contentDescription = "Message",
                                    tint = palette.ink,
                                    modifier = Modifier.size(17.dp)
                                )
                            }
                            IconButton(
                                onClick = { onDialContact(contact.phoneNumber) },
                                modifier = Modifier.size(34.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Call,
                                    contentDescription = "Call",
                                    tint = palette.ink,
                                    modifier = Modifier.size(17.dp)
                                )
                            }
                        }
                    }
                }

                // Dynamic / Manifest App Shortcuts section when searching
                if (state.shortcutResults.isNotEmpty()) {
                    item(key = "sec_shortcuts") {
                        Text(
                            text = "SHORTCUTS",
                            color = palette.inkMuted,
                            fontSize = 10.sp,
                            letterSpacing = 1.5.sp,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                    items(state.shortcutResults, key = { "sc_${it.id}" }) { sc ->
                        val sShape = RoundedCornerShape(15.dp)
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(sShape)
                                .background(palette.glassSurface)
                                .border(0.75.dp, palette.glassBorder, sShape)
                                .clickable { onLaunchShortcut(sc) }
                                .padding(horizontal = 12.dp, vertical = 10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Bolt,
                                contentDescription = null,
                                tint = palette.ink,
                                modifier = Modifier.size(17.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = sc.label,
                                    color = palette.ink,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Medium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = sc.appLabel,
                                    color = palette.inkMuted,
                                    fontSize = 11.sp,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }

                // Apps List
                items(
                    items = rows,
                    key = { item ->
                        when (item) {
                            is DrawerRowItem.Header -> "hdr_${item.letter}"
                            is DrawerRowItem.AppRow -> item.app.id
                        }
                    }
                ) { item ->
                    when (item) {
                        is DrawerRowItem.Header -> {
                            Text(
                                text = item.letter.toString(),
                                color = palette.ink,
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Light,
                                modifier = Modifier.padding(top = 8.dp, bottom = 2.dp)
                            )
                        }
                        is DrawerRowItem.AppRow -> {
                            val showActions = actionMenuAppId == item.app.id
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .combinedClickable(
                                        onClick = {
                                            if (showActions) actionMenuAppId = null
                                            else onLaunchApp(item.app)
                                        },
                                        onLongClick = {
                                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                            actionMenuAppId = if (showActions) null else item.app.id
                                        }
                                    )
                                    .padding(vertical = 3.dp)
                            ) {
                                MonochromeGlassIcon(
                                    app = item.app,
                                    iconCache = iconCache,
                                    size = 44.dp,
                                    cornerRadius = 13.dp,
                                    shapeStyle = prefs.iconShapeStyle,
                                    colorStyle = prefs.iconColorStyle,
                                    renderStyle = prefs.iconRenderStyle,
                                    iconPackPackage = prefs.iconPackPackage,
                                    useBespokeVectors = prefs.useBespokeVectors,
                                    hasUnreadDot = state.notificationsByPackage.containsKey(item.app.packageName),
                                    railSide = railSide,
                                    onClick = { onLaunchApp(item.app) },
                                    onLongClick = { actionMenuAppId = if (showActions) null else item.app.id }
                                )
                                Spacer(modifier = Modifier.width(14.dp))
                                Text(
                                    text = item.app.label,
                                    color = palette.ink,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Normal,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                if (showActions) {
                                    IconButton(
                                        onClick = {
                                            actionMenuAppId = null
                                            onOpenAppInfo(item.app.packageName)
                                        },
                                        modifier = Modifier.size(34.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.Info,
                                            contentDescription = "App Info",
                                            tint = palette.ink,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                    IconButton(
                                        onClick = {
                                            actionMenuAppId = null
                                            onHideApp(item.app.id)
                                        },
                                        modifier = Modifier.size(34.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.VisibilityOff,
                                            contentDescription = "Hide App",
                                            tint = palette.ink,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Web Search Fallback when query is non-empty
                if (state.searchQuery.isNotBlank()) {
                    item(key = "web_search_fallback") {
                        val wShape = RoundedCornerShape(15.dp)
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 4.dp)
                                .clip(wShape)
                                .background(palette.glassSurface)
                                .border(0.75.dp, palette.glassBorder, wShape)
                                .clickable { onLaunchWebSearch(state.searchQuery) }
                                .padding(horizontal = 14.dp, vertical = 12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Language,
                                contentDescription = "Web Search",
                                tint = palette.inkMuted,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "Search web for \"${state.searchQuery.trim()}\"",
                                color = palette.ink,
                                fontSize = 13.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            // Universal Search Pill (Revealed only inside Drawer)
            val searchShape = RoundedCornerShape(999.dp)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(searchShape)
                    .background(palette.glassSurface)
                    .border(1.dp, palette.glassBorder, searchShape)
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.Search,
                    contentDescription = "Search",
                    tint = palette.inkMuted,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Box(modifier = Modifier.weight(1f)) {
                    if (state.searchQuery.isEmpty()) {
                        Text(
                            text = "Apps, contacts, 72f to c, 24*7...",
                            color = palette.inkMuted,
                            fontSize = 13.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    BasicTextField(
                        value = state.searchQuery,
                        onValueChange = onQueryChange,
                        singleLine = true,
                        textStyle = TextStyle(
                            color = palette.ink,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Normal
                        ),
                        cursorBrush = SolidColor(palette.ink),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Go),
                        keyboardActions = KeyboardActions(
                            onGo = {
                                val topApp = state.filteredDrawerApps.firstOrNull()
                                if (topApp != null) onLaunchApp(topApp)
                                else if (state.searchQuery.isNotBlank()) onLaunchWebSearch(state.searchQuery)
                            }
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                if (state.searchQuery.isNotEmpty()) {
                    Icon(
                        imageVector = Icons.Outlined.Close,
                        contentDescription = "Clear",
                        tint = palette.inkMuted,
                        modifier = Modifier
                            .size(18.dp)
                            .clickable { onQueryChange("") }
                    )
                }
            }
        }

        // Morphed Edge A-Z Scrubber Pill
        if (state.searchQuery.isBlank()) {
            AlphabetScrubberPill(
                activeLetter = state.activeScrubberLetter,
                onScrubLetter = { letter ->
                    if (letter != state.activeScrubberLetter) {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onSelectLetter(letter)
                    }
                    val targetIdx = letterIndexMap[letter]
                        ?: letterIndexMap.entries.firstOrNull { it.key >= letter }?.value
                    if (targetIdx != null) {
                        scope.launch { listState.scrollToItem(targetIdx) }
                    }
                },
                modifier = Modifier
                    .align(if (railSide == RailSide.RIGHT) Alignment.CenterEnd else Alignment.CenterStart)
                    .padding(
                        start = if (railSide == RailSide.LEFT) 10.dp else 0.dp,
                        end = if (railSide == RailSide.RIGHT) 10.dp else 0.dp,
                        top = 56.dp,
                        bottom = 78.dp
                    )
            )
        }
    }
}

@Composable
private fun AlphabetScrubberPill(
    activeLetter: Char,
    onScrubLetter: (Char) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalSpinePalette.current
    var pillHeightPx by remember { mutableIntStateOf(1) }

    fun letterAtY(y: Float): Char {
        val fraction = (y / pillHeightPx.coerceAtLeast(1)).coerceIn(0f, 0.999f)
        val idx = (fraction * ALPHABET.size).toInt().coerceIn(0, ALPHABET.lastIndex)
        return ALPHABET[idx]
    }

    Column(
        modifier = modifier
            .width(30.dp)
            .fillMaxHeight()
            .clip(RoundedCornerShape(999.dp))
            .background(palette.scrubberPillBg)
            .border(0.75.dp, palette.glassBorder, RoundedCornerShape(999.dp))
            .padding(vertical = 8.dp)
            .onSizeChanged { pillHeightPx = it.height }
            .pointerInput(Unit) {
                detectVerticalDragGestures(
                    onDragStart = { offset -> onScrubLetter(letterAtY(offset.y)) },
                    onVerticalDrag = { change, _ ->
                        change.consume()
                        onScrubLetter(letterAtY(change.position.y))
                    }
                )
            },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        ALPHABET.forEach { ch ->
            val isActive = ch == activeLetter
            Box(
                modifier = Modifier
                    .size(20.dp)
                    .clip(CircleShape)
                    .background(if (isActive) palette.scrubberActiveBg else androidx.compose.ui.graphics.Color.Transparent)
                    .clickable { onScrubLetter(ch) },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = ch.toString(),
                    color = if (isActive) palette.scrubberActiveInk else palette.inkMuted,
                    fontSize = if (isActive) 11.sp else 9.5.sp,
                    fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium
                )
            }
        }
    }
}
