package com.spinelauncher.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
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
import androidx.compose.material.icons.automirrored.outlined.Backspace
import androidx.compose.material.icons.automirrored.outlined.Message
import androidx.compose.material.icons.outlined.AddCircleOutline
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.Call
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Keyboard
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Layers
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.LockOpen
import androidx.compose.material.icons.outlined.PauseCircleOutline
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material.icons.outlined.WorkOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import com.spinelauncher.ui.theme.SpineText as Text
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
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.spinelauncher.LauncherUiState
import com.spinelauncher.data.AppEntry
import com.spinelauncher.data.AppProfileType
import com.spinelauncher.data.DeviceProfileInfo
import com.spinelauncher.data.DrawerMode
import com.spinelauncher.data.MonochromeIconCache
import com.spinelauncher.data.RailSide
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import com.spinelauncher.data.T9Alerts
import com.spinelauncher.data.T9Option
import com.spinelauncher.data.SearchEngine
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
    onSetT9Pin: (String, String?) -> Unit = { _, _ -> },
    onLaunchShortcut: (ShortcutSearchResult) -> Unit,
    onDialContact: (String) -> Unit,
    onMessageContact: (String) -> Unit,
    onLaunchWebSearch: (String) -> Unit,
    onOpenAppInfo: (AppEntry) -> Unit,
    onUninstallApp: (AppEntry) -> Unit,
    onRenameApp: (String) -> Unit,
    onToggleAppInActiveDeck: (String) -> Unit,
    onHideApp: (String) -> Unit,
    onSelectProfile: (AppProfileType) -> Unit,
    onRevealHiddenProfile: (AppProfileType) -> Unit,
    onHideRevealedProfile: (AppProfileType) -> Unit,
    onToggleProfileQuietMode: (AppProfileType) -> Unit,
    onT9DigitsChange: (String) -> Unit,
    onQueryChange: (String) -> Unit,
    onSelectLetter: (Char) -> Unit,
    onRequestContactsPermission: () -> Unit = {},
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalSpinePalette.current
    val prefs = state.prefs

    var activeMode by remember(prefs.drawerMode) { mutableStateOf(prefs.drawerMode) }
    var t9Digits by remember { mutableStateOf("") }
    var requestQwertyFocus by remember { mutableStateOf(false) }

    LaunchedEffect(t9Digits) {
        onT9DigitsChange(t9Digits)
    }

    // Reset transient T9 digits when drawer closes or profile switches
    LaunchedEffect(state.isDrawerOpen) {
        if (!state.isDrawerOpen) {
            t9Digits = ""
            onT9DigitsChange("")
            requestQwertyFocus = false
            activeMode = prefs.drawerMode
        }
    }
    LaunchedEffect(state.activeDrawerProfile) {
        if (t9Digits.isNotEmpty()) {
            t9Digits = ""
        }
    }

    val activeWallpaper = if (prefs.autoDayNightWallpaperPair) {
        if (palette.isLight) prefs.lightStudioWallpaper else prefs.darkStudioWallpaper
    } else {
        prefs.studioWallpaper
    }
    val resolvedT9Style = com.spinelauncher.data.T9ThemeStyle.resolve(
        pref = prefs.t9ThemeStyle,
        wallpaper = activeWallpaper,
        useSystemWallpaper = prefs.useSystemWallpaper,
        iconPackPackage = prefs.iconPackPackage,
        analyzedStyle = state.wallpaperMood?.t9ThemeStyle
    )
    val t9Theme = rememberT9VisualTheme(resolvedT9Style, palette.isLight, palette.glassMaterial)

    Box(
        modifier = modifier
            .fillMaxSize()
            .then(
                if (activeMode == DrawerMode.T9_DIAL) Modifier.background(t9Theme.scrimBrush)
                else Modifier.background(palette.drawerScrim)
            )
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
    ) {
        AnimatedContent(
            targetState = activeMode,
            transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(130)) },
            label = "drawerModeSwitch"
        ) { mode ->
            when (mode) {
                DrawerMode.T9_DIAL -> {
                    T9QuickDialDrawerContent(
                        state = state,
                        iconCache = iconCache,
                        t9Digits = t9Digits,
                        t9Theme = t9Theme,
                        onDigitsChange = { t9Digits = it },
                        onSwitchToAZ = { autoFocusSearch ->
                            requestQwertyFocus = autoFocusSearch
                            activeMode = DrawerMode.AZ_LIST
                        },
                        onLaunchApp = onLaunchApp,
                        onSetT9Pin = onSetT9Pin,
                        onDialContact = onDialContact,
                        onMessageContact = onMessageContact,
                        onOpenAppInfo = onOpenAppInfo,
                        onUninstallApp = onUninstallApp,
                        onRenameApp = onRenameApp,
                        onToggleAppInActiveDeck = onToggleAppInActiveDeck,
                        onHideApp = onHideApp,
                        onSelectProfile = { type ->
                            t9Digits = ""
                            onSelectProfile(type)
                        },
                        onRevealHiddenProfile = { type ->
                            t9Digits = ""
                            onRevealHiddenProfile(type)
                        },
                        onHideRevealedProfile = onHideRevealedProfile,
                        onToggleProfileQuietMode = onToggleProfileQuietMode,
                        onRequestContactsPermission = onRequestContactsPermission,
                        onClose = onClose
                    )
                }

                DrawerMode.AZ_LIST -> {
                    AZBrowseDrawerContent(
                        state = state,
                        iconCache = iconCache,
                        autoFocusSearch = requestQwertyFocus,
                        onSearchFocused = { requestQwertyFocus = false },
                        onSwitchToT9 = {
                            onQueryChange("")
                            requestQwertyFocus = false
                            activeMode = DrawerMode.T9_DIAL
                        },
                        onLaunchApp = onLaunchApp,
                        onLaunchShortcut = onLaunchShortcut,
                        onDialContact = onDialContact,
                        onMessageContact = onMessageContact,
                        onLaunchWebSearch = onLaunchWebSearch,
                        onOpenAppInfo = onOpenAppInfo,
                        onUninstallApp = onUninstallApp,
                        onRenameApp = onRenameApp,
                        onToggleAppInActiveDeck = onToggleAppInActiveDeck,
                        onHideApp = onHideApp,
                        onSelectProfile = onSelectProfile,
                        onRevealHiddenProfile = onRevealHiddenProfile,
                        onHideRevealedProfile = onHideRevealedProfile,
                        onToggleProfileQuietMode = onToggleProfileQuietMode,
                        onQueryChange = onQueryChange,
                        onSelectLetter = onSelectLetter,
                        onClose = onClose
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun T9QuickDialDrawerContent(
    state: LauncherUiState,
    iconCache: MonochromeIconCache,
    t9Digits: String,
    t9Theme: T9VisualTheme,
    onDigitsChange: (String) -> Unit,
    onSwitchToAZ: (autoFocusSearch: Boolean) -> Unit,
    onLaunchApp: (AppEntry) -> Unit,
    onSetT9Pin: (String, String?) -> Unit = { _, _ -> },
    onDialContact: (String) -> Unit,
    onMessageContact: (String) -> Unit,
    onOpenAppInfo: (AppEntry) -> Unit,
    onUninstallApp: (AppEntry) -> Unit,
    onRenameApp: (String) -> Unit,
    onToggleAppInActiveDeck: (String) -> Unit,
    onHideApp: (String) -> Unit,
    onSelectProfile: (AppProfileType) -> Unit,
    onRevealHiddenProfile: (AppProfileType) -> Unit,
    onHideRevealedProfile: (AppProfileType) -> Unit,
    onToggleProfileQuietMode: (AppProfileType) -> Unit,
    onRequestContactsPermission: () -> Unit = {},
    onClose: () -> Unit
) {
    val palette = LocalSpinePalette.current
    val haptic = LocalHapticFeedback.current
    val prefs = state.prefs
    var actionMenuAppId by remember { mutableStateOf<String?>(null) }

    val activeDeckAppIds = remember(state.decks, state.activeDeckIndex) {
        state.decks.getOrNull(state.activeDeckIndex)?.appIds?.toSet().orEmpty()
    }

    val isActiveProfileQuiet = state.activeProfileInfo?.isQuietMode == true &&
        state.activeDrawerProfile != AppProfileType.PERSONAL

    val alerts = remember(state.drawerScopeApps, prefs.hiddenAppIds, state.profileCounts, state.deviceProfiles,
        state.notificationServiceConnected, prefs.hiddenProfileTypes(), isActiveProfileQuiet) {
        val excluded = state.deviceProfiles.filter { it.isQuietMode }.map { it.type }.toSet() + prefs.hiddenProfileTypes()
        T9Alerts.resolve(state.drawerScopeApps, prefs.hiddenAppIds, excluded,
            if (state.notificationServiceConnected && !isActiveProfileQuiet) state.profileCounts else emptyMap())
    }
    val matches = remember(state.drawerScopeApps, t9Digits, prefs.launchCounts, prefs.hiddenAppIds, prefs.t9PinnedApps, state.t9ContactResults.size) {
        SearchEngine.filterAppsByT9(
            apps = state.drawerScopeApps,
            digits = t9Digits,
            launchCounts = prefs.launchCounts,
            hiddenAppIds = prefs.hiddenAppIds,
            t9PinnedApps = prefs.t9PinnedApps
        )
    }

    // Ranked matches: #1 sits on the Hero Stage with live Alert Peek, #2..#13 populate the circular carousel
    val orderedMatches = remember(matches, alerts, t9Digits, prefs.t9Options, prefs.t9PinnedApps) {
        val pinnedId = prefs.t9PinnedApps[t9Digits.filter { it in '0'..'9' }]
        alerts.prioritize(matches, t9Digits, T9Option.PRIORITY in prefs.t9Options, pinnedAppId = pinnedId).take(13)
    }
    val resultsScroll = rememberScrollState()
    LaunchedEffect(t9Digits, state.activeDrawerProfile) { resultsScroll.scrollTo(0) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 14.dp)
    ) {
        // Top header: profile tabs (if multi-profile) + active T9 theme badge + Close circle
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            if (state.visibleProfileTabs.size > 1) {
                Box(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
                    ProfileTabBar(
                        tabs = state.visibleProfileTabs,
                        activeProfile = state.activeDrawerProfile,
                        hiddenProfiles = prefs.hiddenProfileTypes(),
                        onSelectProfile = onSelectProfile
                    )
                }
            } else {
                // Subtle theme indicator pill showing which wallpaper/bundle style is active
                val pillShape = RoundedCornerShape(999.dp)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    modifier = Modifier
                        .clip(pillShape)
                        .background(t9Theme.switcherFill)
                        .border(0.8.dp, t9Theme.medallionBorder.copy(alpha = 0.65f), pillShape)
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(t9Theme.accentBright)
                    )
                    Text(
                        text = t9Theme.style.label,
                        color = palette.inkMuted,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(if (palette.isLight) Color(0x88FFFFFF) else Color(0x52263440))
                    .border(
                        width = 0.9.dp,
                        color = Color.White.copy(alpha = if (palette.isLight) 0.85f else 0.24f),
                        shape = CircleShape
                    )
                    .clickable(onClick = onClose)
            ) {
                Icon(
                    imageVector = Icons.Outlined.Close,
                    contentDescription = "Close",
                    tint = palette.ink,
                    modifier = Modifier.size(16.dp)
                )
            }
        }

        if (state.activeDrawerProfile != AppProfileType.PERSONAL && state.activeProfileInfo != null) {
            Spacer(modifier = Modifier.height(8.dp))
            ProfileStatusBar(
                profile = state.activeProfileInfo,
                isTemporarilyRevealed = state.isViewingHiddenProfile,
                onToggleQuietMode = { onToggleProfileQuietMode(state.activeDrawerProfile) },
                onHideRevealed = { onHideRevealedProfile(state.activeDrawerProfile) }
            )
        }

        // Option #2: Holographic Split-Stage + Inline Alert Peek + Circular Carousel + Contact Card
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(top = 6.dp, bottom = 10.dp)
                .verticalScroll(resultsScroll, reverseScrolling = true),
            verticalArrangement = Arrangement.Bottom
        ) {
            // Secret Hidden Profile Reveal Banners (when dialing 9675=WORK, 7748=PRIV, etc.)
            if (state.t9SecretRevealedProfiles.isNotEmpty()) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.padding(bottom = 10.dp)
                ) {
                    state.t9SecretRevealedProfiles.forEach { profile ->
                        SecretProfileRevealCard(
                            profile = profile,
                            onOpen = { onRevealHiddenProfile(profile.type) }
                        )
                    }
                }
            }

            val quietProfile = state.activeProfileInfo?.takeIf { isActiveProfileQuiet }
            if (quietProfile != null) {
                ProfileLockedCard(
                    profile = quietProfile,
                    onUnlockOrResume = { onToggleProfileQuietMode(quietProfile.type) }
                )
            } else {
                if (orderedMatches.isEmpty() && state.t9ContactResults.isEmpty() && state.t9SecretRevealedProfiles.isEmpty()) {
                    val emptyShape = RoundedCornerShape(18.dp)
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(emptyShape)
                            .background(t9Theme.heroFill)
                            .border(0.9.dp, t9Theme.heroBorder, emptyShape)
                            .padding(horizontal = 16.dp, vertical = 16.dp)
                    ) {
                        Text(
                            text = if (t9Digits.isEmpty()) {
                                "No apps in ${state.activeDrawerProfile.label}"
                            } else {
                                "No apps matching \"$t9Digits\""
                            },
                            color = palette.ink,
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.Medium
                        )
                        if (t9Digits.length >= 3) {
                            Spacer(modifier = Modifier.height(10.dp))
                            T9FrostedContactCard(
                                contact = com.spinelauncher.data.ContactSearchResult(
                                    id = "dial_empty_$t9Digits",
                                    name = t9Digits,
                                    phoneNumber = t9Digits
                                ),
                                t9Theme = t9Theme,
                                onDialContact = onDialContact,
                                onMessageContact = onMessageContact
                            )
                        }
                        if (t9Digits.length >= 2 && !state.contactsGranted) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(t9Theme.accentBright.copy(alpha = 0.22f))
                                    .border(0.9.dp, t9Theme.accentBright.copy(alpha = 0.6f), RoundedCornerShape(999.dp))
                                    .clickable {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onRequestContactsPermission()
                                    }
                                    .padding(horizontal = 14.dp, vertical = 7.dp)
                            ) {
                                Text(
                                    text = "Enable Contacts for T9 People Search →",
                                    color = t9Theme.accentText,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                        if (t9Digits.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(t9Theme.accentBright.copy(alpha = 0.22f))
                                    .border(0.9.dp, t9Theme.accentBright.copy(alpha = 0.6f), RoundedCornerShape(999.dp))
                                    .clickable {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onSwitchToAZ(true)
                                    }
                                    .padding(horizontal = 14.dp, vertical = 7.dp)
                            ) {
                                Text(
                                    text = "Switch to QWERTY Search →",
                                    color = t9Theme.accentText,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                } else {
                    // 1. Holographic Split-Stage Hero Card + Live Alert Peek + Circular Carousel
                    if (orderedMatches.isNotEmpty()) {
                        T9HolographicSplitStage(
                            orderedMatches = orderedMatches,
                            t9Digits = t9Digits,
                            alertCounts = alerts.counts,
                            notificationsByPackage = state.notificationsByPackage,
                            t9Theme = t9Theme,
                            state = state,
                            iconCache = iconCache,
                            activeDeckAppIds = activeDeckAppIds,
                            actionMenuAppId = actionMenuAppId,
                            onToggleActionMenu = { actionMenuAppId = it },
                            onLaunchApp = onLaunchApp,
                            onSetT9Pin = onSetT9Pin,
                            onToggleAppInActiveDeck = onToggleAppInActiveDeck,
                            onRenameApp = onRenameApp,
                            onOpenAppInfo = onOpenAppInfo,
                            onHideApp = onHideApp,
                            onUninstallApp = onUninstallApp
                        )
                    }

                    // 2. Frosted Contact Match Cards tucked right between Split-Stage & Query Bar
                    if (t9Digits.length >= 2 && state.t9ContactResults.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            state.t9ContactResults.take(3).forEach { contact ->
                                T9FrostedContactCard(
                                    contact = contact,
                                    t9Theme = t9Theme,
                                    onDialContact = onDialContact,
                                    onMessageContact = onMessageContact
                                )
                            }
                        }
                    } else if (t9Digits.length >= 3 && state.t9ContactResults.isEmpty()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        T9FrostedContactCard(
                            contact = com.spinelauncher.data.ContactSearchResult(
                                id = "dial_$t9Digits",
                                name = t9Digits,
                                phoneNumber = t9Digits
                            ),
                            t9Theme = t9Theme,
                            onDialContact = onDialContact,
                            onMessageContact = onMessageContact
                        )
                    }
                    if (t9Digits.length >= 2 && !state.contactsGranted) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(t9Theme.accentBright.copy(alpha = 0.20f))
                                .border(0.9.dp, t9Theme.accentBright.copy(alpha = 0.55f), RoundedCornerShape(14.dp))
                                .clickable {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onRequestContactsPermission()
                                }
                                .padding(horizontal = 14.dp, vertical = 9.dp)
                        ) {
                            Text(
                                text = "Enable Contacts for T9 People Search →",
                                color = t9Theme.accentText,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }

        val showAlertStrip = t9Digits.isEmpty() && alerts.apps.isNotEmpty() &&
            (T9Option.PILL in prefs.t9Options || T9Option.ROW in prefs.t9Options)
        if (showAlertStrip) {
            androidx.compose.runtime.key(state.activeDrawerProfile) {
                T9NotificationRow(alerts, prefs, iconCache, onLaunchApp)
            }
        }
        T9GlassKeycapMatrix(
            showQuery = !showAlertStrip,
            keyCounts = if (T9Option.KEYS in prefs.t9Options) alerts.keys(t9Digits) else emptyMap(),
            t9Digits = t9Digits,
            topMatchLabel = orderedMatches.firstOrNull()?.label,
            t9Theme = t9Theme,
            onDigitsChange = onDigitsChange,
            onSwitchToAZ = onSwitchToAZ
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun AZBrowseDrawerContent(
    state: LauncherUiState,
    iconCache: MonochromeIconCache,
    autoFocusSearch: Boolean,
    onSearchFocused: () -> Unit,
    onSwitchToT9: () -> Unit,
    onLaunchApp: (AppEntry) -> Unit,
    onLaunchShortcut: (ShortcutSearchResult) -> Unit,
    onDialContact: (String) -> Unit,
    onMessageContact: (String) -> Unit,
    onLaunchWebSearch: (String) -> Unit,
    onOpenAppInfo: (AppEntry) -> Unit,
    onUninstallApp: (AppEntry) -> Unit,
    onRenameApp: (String) -> Unit,
    onToggleAppInActiveDeck: (String) -> Unit,
    onHideApp: (String) -> Unit,
    onSelectProfile: (AppProfileType) -> Unit,
    onRevealHiddenProfile: (AppProfileType) -> Unit,
    onHideRevealedProfile: (AppProfileType) -> Unit,
    onToggleProfileQuietMode: (AppProfileType) -> Unit,
    onQueryChange: (String) -> Unit,
    onSelectLetter: (Char) -> Unit,
    onClose: () -> Unit
) {
    val palette = LocalSpinePalette.current
    val haptic = LocalHapticFeedback.current
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val prefs = state.prefs
    val railSide = prefs.railSide
    val searchFocusRequester = remember { FocusRequester() }
    val activeDeckAppIds = remember(state.decks, state.activeDeckIndex) {
        state.decks.getOrNull(state.activeDeckIndex)?.appIds?.toSet().orEmpty()
    }
    val isActiveProfileQuiet = state.activeProfileInfo?.isQuietMode == true &&
        state.activeDrawerProfile != AppProfileType.PERSONAL

    var actionMenuAppId by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(autoFocusSearch) {
        if (autoFocusSearch) {
            runCatching { searchFocusRequester.requestFocus() }
            onSearchFocused()
        }
    }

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

    Box(modifier = Modifier.fillMaxSize()) {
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
            // Top bar: Frequent / Profile / Search + T9 Toggle + Close
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = when {
                        state.searchQuery.isNotBlank() -> "UNIVERSAL SEARCH"
                        state.activeDrawerProfile != AppProfileType.PERSONAL -> state.activeDrawerProfile.label.uppercase()
                        else -> "FREQUENT"
                    },
                    color = palette.inkMuted,
                    fontSize = 11.sp,
                    letterSpacing = 1.8.sp,
                    fontWeight = FontWeight.Medium
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(palette.glassSurface)
                            .border(0.75.dp, palette.glassBorder, RoundedCornerShape(10.dp))
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onSwitchToT9()
                            }
                            .padding(horizontal = 11.dp, vertical = 5.dp)
                    ) {
                        Text("T9", color = palette.ink, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(palette.glassSurface)
                            .border(0.75.dp, palette.glassBorder, RoundedCornerShape(10.dp))
                            .clickable(onClick = onClose)
                            .padding(horizontal = 11.dp, vertical = 5.dp)
                    ) {
                        Text(
                            text = "Close",
                            color = palette.ink,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Normal
                        )
                    }
                }
            }

            // Profile Switcher Bar (Personal / Work / Private) when multiple profiles are visible
            if (state.visibleProfileTabs.size > 1) {
                Spacer(modifier = Modifier.height(10.dp))
                ProfileTabBar(
                    tabs = state.visibleProfileTabs,
                    activeProfile = state.activeDrawerProfile,
                    hiddenProfiles = prefs.hiddenProfileTypes(),
                    onSelectProfile = onSelectProfile
                )
            }
            if (state.activeDrawerProfile != AppProfileType.PERSONAL && state.activeProfileInfo != null) {
                Spacer(modifier = Modifier.height(8.dp))
                ProfileStatusBar(
                    profile = state.activeProfileInfo,
                    isTemporarilyRevealed = state.isViewingHiddenProfile,
                    onToggleQuietMode = { onToggleProfileQuietMode(state.activeDrawerProfile) },
                    onHideRevealed = { onHideRevealedProfile(state.activeDrawerProfile) }
                )
            }

            // Frequent 4-app row when not typing and on Personal profile
            if (state.searchQuery.isBlank() &&
                state.activeDrawerProfile == AppProfileType.PERSONAL &&
                state.frequentApps.isNotEmpty()
            ) {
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
                            val unreadCount = state.unreadCountsByPackage[app.packageName] ?: 0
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
                                hasUnreadDot = unreadCount > 0 || state.notificationsByPackage.containsKey(app.packageName),
                                unreadCount = unreadCount,
                                badgeStyle = prefs.notificationBadgeStyle,
                                railSide = railSide,
                                onClick = { onLaunchApp(app) },
                                onLongClick = { onOpenAppInfo(app) }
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

            val quietProfile = state.activeProfileInfo?.takeIf { isActiveProfileQuiet }
            if (quietProfile != null && state.searchQuery.isBlank()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    ProfileLockedCard(
                        profile = quietProfile,
                        onUnlockOrResume = { onToggleProfileQuietMode(quietProfile.type) }
                    )
                }
            } else {
                // Alphabetized App List + Supercharged Search Sections
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentPadding = PaddingValues(bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Secret Hidden Profile Reveal Banners (typing "work", "private", "profiles", etc.)
                    if (state.secretRevealedProfiles.isNotEmpty()) {
                        items(state.secretRevealedProfiles, key = { "reveal_${it.type.name}" }) { profile ->
                            SecretProfileRevealCard(
                                profile = profile,
                                onOpen = { onRevealHiddenProfile(profile.type) }
                            )
                        }
                    }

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
                                    val unreadCount = state.unreadCountsByPackage[item.app.packageName] ?: 0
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
                                        hasUnreadDot = unreadCount > 0 || state.notificationsByPackage.containsKey(item.app.packageName),
                                        unreadCount = unreadCount,
                                        badgeStyle = prefs.notificationBadgeStyle,
                                        railSide = railSide,
                                        onClick = { onLaunchApp(item.app) },
                                        onLongClick = { actionMenuAppId = if (showActions) null else item.app.id }
                                    )
                                    Spacer(modifier = Modifier.width(14.dp))
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text(
                                            text = item.app.label,
                                            color = palette.ink,
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.Normal,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f, fill = false)
                                        )
                                        if (state.visibleProfileTabs.isEmpty() && item.app.profileType != AppProfileType.PERSONAL) {
                                            ProfileBadgeChip(type = item.app.profileType)
                                        }
                                    }
                                    if (showActions) {
                                        val isInActiveDeck = item.app.id in activeDeckAppIds
                                        IconButton(
                                            onClick = {
                                                actionMenuAppId = null
                                                onToggleAppInActiveDeck(item.app.id)
                                            },
                                            modifier = Modifier.size(32.dp)
                                        ) {
                                            Icon(
                                                imageVector = if (isInActiveDeck) Icons.Outlined.CheckCircle else Icons.Outlined.AddCircleOutline,
                                                contentDescription = if (isInActiveDeck) "Remove from Deck" else "Add to Deck",
                                                tint = palette.ink,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                        IconButton(
                                            onClick = {
                                                actionMenuAppId = null
                                                onRenameApp(item.app.id)
                                            },
                                            modifier = Modifier.size(32.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Outlined.Edit,
                                                contentDescription = "Rename",
                                                tint = palette.ink,
                                                modifier = Modifier.size(17.dp)
                                            )
                                        }
                                        IconButton(
                                            onClick = {
                                                actionMenuAppId = null
                                                onOpenAppInfo(item.app)
                                            },
                                            modifier = Modifier.size(32.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Outlined.Info,
                                                contentDescription = "App Info",
                                                tint = palette.ink,
                                                modifier = Modifier.size(17.dp)
                                            )
                                        }
                                        IconButton(
                                            onClick = {
                                                actionMenuAppId = null
                                                onHideApp(item.app.id)
                                            },
                                            modifier = Modifier.size(32.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Outlined.VisibilityOff,
                                                contentDescription = "Hide App",
                                                tint = palette.ink,
                                                modifier = Modifier.size(17.dp)
                                            )
                                        }
                                        IconButton(
                                            onClick = {
                                                actionMenuAppId = null
                                                onUninstallApp(item.app)
                                            },
                                            modifier = Modifier.size(32.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Outlined.DeleteOutline,
                                                contentDescription = "Uninstall",
                                                tint = palette.ink,
                                                modifier = Modifier.size(17.dp)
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
            }

            // Universal Search Pill (Revealed inside A-Z / QWERTY mode)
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
                                val topSecret = state.secretRevealedProfiles.firstOrNull()
                                val topApp = state.filteredDrawerApps.firstOrNull()
                                when {
                                    topSecret != null && topApp == null -> onRevealHiddenProfile(topSecret.type)
                                    topApp != null -> onLaunchApp(topApp)
                                    state.searchQuery.isNotBlank() -> onLaunchWebSearch(state.searchQuery)
                                }
                            }
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .focusRequester(searchFocusRequester)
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
        if (state.searchQuery.isBlank() && !isActiveProfileQuiet && rows.isNotEmpty()) {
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
                        top = if (state.visibleProfileTabs.size > 1) 106.dp else 56.dp,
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
                    .weight(1f)
                    .width(22.dp)
                    .clip(CircleShape)
                    .background(if (isActive) palette.accentContainer else Color.Transparent)
                    .clickable { onScrubLetter(ch) },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = ch.toString(),
                    color = if (isActive) palette.onAccentContainer else palette.inkMuted,
                    fontSize = if (isActive) 10.5.sp else 9.sp,
                    lineHeight = 11.sp,
                    fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium
                )
            }
        }
    }
}

private fun profileIcon(type: AppProfileType) = when (type) {
    AppProfileType.PERSONAL -> Icons.Outlined.Person
    AppProfileType.WORK -> Icons.Outlined.WorkOutline
    AppProfileType.PRIVATE -> Icons.Outlined.Lock
    AppProfileType.OTHER -> Icons.Outlined.Layers
}

@Composable
private fun ProfileTabBar(
    tabs: List<DeviceProfileInfo>,
    activeProfile: AppProfileType,
    hiddenProfiles: Set<AppProfileType>,
    onSelectProfile: (AppProfileType) -> Unit
) {
    val palette = LocalSpinePalette.current
    val haptic = LocalHapticFeedback.current
    val barShape = RoundedCornerShape(999.dp)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(barShape)
            .background(palette.glassSurface)
            .border(0.75.dp, palette.glassBorder, barShape)
            .padding(3.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        tabs.forEach { profile ->
            val selected = profile.type == activeProfile
            val isHidden = profile.type in hiddenProfiles
            val tabShape = RoundedCornerShape(999.dp)
            Row(
                modifier = Modifier
                    .weight(1f)
                    .clip(tabShape)
                    .background(if (selected) palette.accentContainer else Color.Transparent)
                    .border(
                        width = if (selected) 0.9.dp else 0.dp,
                        color = if (selected) palette.accent.copy(alpha = 0.55f) else Color.Transparent,
                        shape = tabShape
                    )
                    .clickable {
                        if (!selected) {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onSelectProfile(profile.type)
                        }
                    }
                    .padding(horizontal = 8.dp, vertical = 7.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = if (isHidden) Icons.Outlined.VisibilityOff else profileIcon(profile.type),
                    contentDescription = null,
                    tint = if (selected) palette.onAccentContainer else palette.inkMuted,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = profile.type.label,
                    color = if (selected) palette.onAccentContainer else palette.inkMuted,
                    fontSize = 12.sp,
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun ProfileStatusBar(
    profile: DeviceProfileInfo,
    isTemporarilyRevealed: Boolean,
    onToggleQuietMode: () -> Unit,
    onHideRevealed: () -> Unit
) {
    val palette = LocalSpinePalette.current
    val haptic = LocalHapticFeedback.current
    val barShape = RoundedCornerShape(14.dp)
    val statusLabel = buildString {
        append(
            when (profile.type) {
                AppProfileType.WORK -> "WORK PROFILE"
                AppProfileType.PRIVATE -> "PRIVATE SPACE"
                else -> profile.type.label.uppercase()
            }
        )
        when {
            profile.isQuietMode && profile.type == AppProfileType.PRIVATE -> append(" · LOCKED")
            profile.isQuietMode -> append(" · PAUSED")
            isTemporarilyRevealed -> append(" · HIDDEN")
            profile.appCount > 0 -> append(" · ${profile.appCount}")
        }
    }
    val actionLabel = when (profile.type) {
        AppProfileType.PRIVATE -> if (profile.isQuietMode) "Unlock" else "Lock"
        else -> if (profile.isQuietMode) "Resume" else "Pause"
    }
    val actionIcon = when (profile.type) {
        AppProfileType.PRIVATE -> if (profile.isQuietMode) Icons.Outlined.LockOpen else Icons.Outlined.Lock
        else -> if (profile.isQuietMode) Icons.Outlined.PlayArrow else Icons.Outlined.PauseCircleOutline
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(barShape)
            .background(palette.glassSurface)
            .border(0.75.dp, palette.glassBorder, barShape)
            .padding(horizontal = 12.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = statusLabel,
            color = palette.inkMuted,
            fontSize = 10.5.sp,
            letterSpacing = 1.2.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (isTemporarilyRevealed) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(palette.glassSurface)
                        .border(0.75.dp, palette.glassBorder, RoundedCornerShape(999.dp))
                        .clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onHideRevealed()
                        }
                        .padding(horizontal = 9.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "Hide",
                        color = palette.inkMuted,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(if (profile.isQuietMode) palette.accentContainer else palette.glassSurface)
                    .border(
                        width = 0.75.dp,
                        color = if (profile.isQuietMode) palette.accent.copy(alpha = 0.55f) else palette.glassBorder,
                        shape = RoundedCornerShape(999.dp)
                    )
                    .clickable {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onToggleQuietMode()
                    }
                    .padding(horizontal = 9.dp, vertical = 4.dp)
            ) {
                Icon(
                    imageVector = actionIcon,
                    contentDescription = actionLabel,
                    tint = if (profile.isQuietMode) palette.onAccentContainer else palette.ink,
                    modifier = Modifier.size(13.dp)
                )
                Text(
                    text = actionLabel,
                    color = if (profile.isQuietMode) palette.onAccentContainer else palette.ink,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

@Composable
private fun ProfileLockedCard(
    profile: DeviceProfileInfo,
    onUnlockOrResume: () -> Unit
) {
    val palette = LocalSpinePalette.current
    val haptic = LocalHapticFeedback.current
    val cardShape = RoundedCornerShape(22.dp)
    val isPrivate = profile.type == AppProfileType.PRIVATE

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxWidth()
            .clip(cardShape)
            .background(palette.glassSurface)
            .border(0.9.dp, palette.glassBorder, cardShape)
            .padding(horizontal = 20.dp, vertical = 22.dp)
    ) {
        Box(
            modifier = Modifier
                .size(46.dp)
                .clip(CircleShape)
                .background(palette.accentContainer)
                .border(0.9.dp, palette.accent.copy(alpha = 0.5f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (isPrivate) Icons.Outlined.Lock else Icons.Outlined.WorkOutline,
                contentDescription = null,
                tint = palette.onAccentContainer,
                modifier = Modifier.size(22.dp)
            )
        }
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = if (isPrivate) "Private Space is Locked" else "${profile.type.label} Profile is Paused",
            color = palette.ink,
            fontSize = 15.5.sp,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = if (isPrivate) {
                "Unlock with your device screen lock to view and launch Private Space apps."
            } else {
                "Apps and notifications in this profile are paused until resumed."
            },
            color = palette.inkMuted,
            fontSize = 12.sp,
            textAlign = TextAlign.Center,
            lineHeight = 16.sp
        )
        Spacer(modifier = Modifier.height(14.dp))
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(999.dp))
                .background(palette.accent)
                .clickable {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onUnlockOrResume()
                }
                .padding(horizontal = 18.dp, vertical = 9.dp)
        ) {
            Text(
                text = if (isPrivate) "Unlock Private Space" else "Resume ${profile.type.label} Profile",
                color = palette.onAccent,
                fontSize = 12.5.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun SecretProfileRevealCard(
    profile: DeviceProfileInfo,
    onOpen: () -> Unit
) {
    val palette = LocalSpinePalette.current
    val haptic = LocalHapticFeedback.current
    val cardShape = RoundedCornerShape(16.dp)
    val title = when (profile.type) {
        AppProfileType.PRIVATE -> "Open Hidden Private Space"
        AppProfileType.WORK -> "Open Hidden Work Profile"
        else -> "Open Hidden ${profile.type.label} Profile"
    }
    val subtitle = when {
        profile.isQuietMode && profile.type == AppProfileType.PRIVATE -> "Locked · Tap to open & unlock"
        profile.isQuietMode -> "Paused · Tap to open & resume"
        else -> "${profile.appCount} apps · Re-hides when drawer closes"
    }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clip(cardShape)
            .background(palette.accentContainer)
            .border(1.dp, palette.accent.copy(alpha = 0.55f), cardShape)
            .clickable {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onOpen()
            }
            .padding(horizontal = 14.dp, vertical = 11.dp)
    ) {
        Icon(
            imageVector = profileIcon(profile.type),
            contentDescription = null,
            tint = palette.onAccentContainer,
            modifier = Modifier.size(19.dp)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                color = palette.onAccentContainer,
                fontSize = 13.5.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                color = palette.onAccentContainer.copy(alpha = 0.8f),
                fontSize = 11.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = "Open →",
            color = palette.onAccentContainer,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun ProfileBadgeChip(
    type: AppProfileType,
    highlighted: Boolean = false
) {
    val palette = LocalSpinePalette.current
    val chipShape = RoundedCornerShape(999.dp)
    Box(
        modifier = Modifier
            .clip(chipShape)
            .background(
                if (highlighted) palette.onAccentContainer.copy(alpha = 0.14f)
                else palette.accentContainer.copy(alpha = 0.72f)
            )
            .padding(horizontal = 6.dp, vertical = 2.dp)
    ) {
        Text(
            text = type.label,
            color = palette.onAccentContainer,
            fontSize = 9.5.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1
        )
    }
}

