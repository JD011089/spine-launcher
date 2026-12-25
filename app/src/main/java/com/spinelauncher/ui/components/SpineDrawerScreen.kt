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
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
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

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(palette.drawerScrim)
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
                        onDigitsChange = { t9Digits = it },
                        onSwitchToAZ = { autoFocusSearch ->
                            requestQwertyFocus = autoFocusSearch
                            activeMode = DrawerMode.AZ_LIST
                        },
                        onLaunchApp = onLaunchApp,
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
    onDigitsChange: (String) -> Unit,
    onSwitchToAZ: (autoFocusSearch: Boolean) -> Unit,
    onLaunchApp: (AppEntry) -> Unit,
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
    onClose: () -> Unit
) {
    val palette = LocalSpinePalette.current
    val haptic = LocalHapticFeedback.current
    val prefs = state.prefs
    val railSide = prefs.railSide
    var actionMenuAppId by remember { mutableStateOf<String?>(null) }

    val activeDeckAppIds = remember(state.decks, state.activeDeckIndex) {
        state.decks.getOrNull(state.activeDeckIndex)?.appIds?.toSet().orEmpty()
    }

    val isActiveProfileQuiet = state.activeProfileInfo?.isQuietMode == true &&
        state.activeDrawerProfile != AppProfileType.PERSONAL

    val matches = remember(state.drawerScopeApps, t9Digits, prefs.launchCounts, prefs.hiddenAppIds, state.t9ContactResults.size) {
        SearchEngine.filterAppsByT9(
            apps = state.drawerScopeApps,
            digits = t9Digits,
            launchCounts = prefs.launchCounts,
            hiddenAppIds = prefs.hiddenAppIds
        ).take(if (state.t9ContactResults.isNotEmpty()) 4 else 5)
    }

    // Inverted bottom-up stack so the #1 best match sits right above the user's thumb!
    val bottomUpMatches = remember(matches) { matches.reversed() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        // Top Header: Mode Switcher + Close
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "QUICK-DIAL SPINE",
                    color = palette.accent,
                    fontSize = 11.sp,
                    letterSpacing = 1.6.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1
                )
                Text(
                    text = if (t9Digits.isEmpty()) "Intentional launch · Apps & Contacts" else "Long-press any app to pin, rename, or uninstall",
                    color = palette.inkMuted,
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.width(8.dp))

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
                            onSwitchToAZ(false)
                        }
                        .padding(horizontal = 11.dp, vertical = 6.dp)
                ) {
                    Text("A–Z", color = palette.ink, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(palette.glassSurface)
                        .border(0.75.dp, palette.glassBorder, RoundedCornerShape(10.dp))
                        .clickable(onClick = onClose)
                        .padding(horizontal = 11.dp, vertical = 6.dp)
                ) {
                    Text("Close", color = palette.ink, fontSize = 12.sp)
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

        // Bottom-Up Results Stack (fills open middle space, anchors matches to bottom!)
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            verticalArrangement = Arrangement.Bottom
        ) {
            // Secret Hidden Profile Reveal Banners (when dialing 9675=WORK, 7748=PRIV, etc.)
            if (state.t9SecretRevealedProfiles.isNotEmpty()) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.padding(bottom = 8.dp)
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
                // T9 Contact Matches (when Contacts permission is granted and dialing 2+ digits)
                if (t9Digits.length >= 2 && state.t9ContactResults.isNotEmpty()) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.padding(bottom = 8.dp)
                    ) {
                        state.t9ContactResults.forEach { contact ->
                            val cShape = RoundedCornerShape(16.dp)
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(cShape)
                                    .background(palette.glassSurface)
                                    .border(0.75.dp, palette.glassBorder, cShape)
                                    .padding(horizontal = 12.dp, vertical = 7.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Person,
                                    contentDescription = null,
                                    tint = palette.ink,
                                    modifier = Modifier.size(17.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = contact.name,
                                        color = palette.ink,
                                        fontSize = 13.5.sp,
                                        fontWeight = FontWeight.Medium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = contact.phoneNumber,
                                        color = palette.inkMuted,
                                        fontSize = 10.5.sp,
                                        maxLines = 1
                                    )
                                }
                                IconButton(
                                    onClick = { onMessageContact(contact.phoneNumber) },
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Outlined.Message,
                                        contentDescription = "Message",
                                        tint = palette.ink,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                                IconButton(
                                    onClick = { onDialContact(contact.phoneNumber) },
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Call,
                                        contentDescription = "Call",
                                        tint = palette.ink,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                if (bottomUpMatches.isEmpty() && state.t9ContactResults.isEmpty() && state.t9SecretRevealedProfiles.isEmpty()) {
                    val emptyShape = RoundedCornerShape(18.dp)
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(emptyShape)
                            .background(palette.glassSurface)
                            .border(0.75.dp, palette.glassBorder, emptyShape)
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
                        if (t9Digits.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(palette.accentContainer)
                                    .border(0.9.dp, palette.accent.copy(alpha = 0.5f), RoundedCornerShape(999.dp))
                                    .clickable {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onSwitchToAZ(true)
                                    }
                                    .padding(horizontal = 14.dp, vertical = 7.dp)
                            ) {
                                Text(
                                    text = "Switch to QWERTY Search →",
                                    color = palette.onAccentContainer,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                } else if (bottomUpMatches.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        bottomUpMatches.forEachIndexed { idx, app ->
                            val isTopMatch = idx == bottomUpMatches.lastIndex && t9Digits.isNotEmpty()
                            val showActions = actionMenuAppId == app.id
                            val isInActiveDeck = app.id in activeDeckAppIds
                            val rowShape = RoundedCornerShape(18.dp)
                            val rowBg = if (isTopMatch) palette.accentContainer else palette.glassSurface
                            val rowInk = if (isTopMatch) palette.onAccentContainer else palette.ink
                            val rowSub = if (isTopMatch) palette.onAccentContainer.copy(alpha = 0.78f) else palette.inkMuted

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(rowShape)
                                    .background(rowBg)
                                    .border(
                                        width = if (isTopMatch) 1.dp else 0.75.dp,
                                        color = if (isTopMatch) palette.accent.copy(alpha = 0.55f) else palette.glassBorder,
                                        shape = rowShape
                                    )
                                    .combinedClickable(
                                        onClick = {
                                            if (showActions) actionMenuAppId = null
                                            else onLaunchApp(app)
                                        },
                                        onLongClick = {
                                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                            actionMenuAppId = if (showActions) null else app.id
                                        }
                                    )
                                    .padding(horizontal = 12.dp, vertical = if (isTopMatch) 10.dp else 8.dp)
                            ) {
                                val unreadCount = state.unreadCountsByPackage[app.packageName] ?: 0
                                MonochromeGlassIcon(
                                    app = app,
                                    iconCache = iconCache,
                                    size = if (isTopMatch) 44.dp else 38.dp,
                                    cornerRadius = 12.dp,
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
                                    onLongClick = { actionMenuAppId = if (showActions) null else app.id }
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = app.label,
                                            color = rowInk,
                                            fontSize = if (isTopMatch) 15.5.sp else 14.sp,
                                            fontWeight = if (isTopMatch) FontWeight.SemiBold else FontWeight.Normal,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f, fill = false)
                                        )
                                        if (state.visibleProfileTabs.isEmpty() && app.profileType != AppProfileType.PERSONAL) {
                                            ProfileBadgeChip(
                                                type = app.profileType,
                                                highlighted = isTopMatch
                                            )
                                        }
                                    }
                                    if (isTopMatch && !showActions) {
                                        Text(
                                            text = "Top match · Tap to launch",
                                            color = rowSub,
                                            fontSize = 11.sp
                                        )
                                    } else if (t9Digits.isEmpty() && idx == bottomUpMatches.lastIndex && !showActions) {
                                        Text(
                                            text = "Most frequent",
                                            color = rowSub,
                                            fontSize = 10.5.sp
                                        )
                                    }
                                }

                                if (showActions) {
                                    IconButton(
                                        onClick = {
                                            actionMenuAppId = null
                                            onToggleAppInActiveDeck(app.id)
                                        },
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (isInActiveDeck) Icons.Outlined.CheckCircle else Icons.Outlined.AddCircleOutline,
                                            contentDescription = if (isInActiveDeck) "Remove from Deck" else "Add to Deck",
                                            tint = rowInk,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                    IconButton(
                                        onClick = {
                                            actionMenuAppId = null
                                            onRenameApp(app.id)
                                        },
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(Icons.Outlined.Edit, "Rename", tint = rowInk, modifier = Modifier.size(17.dp))
                                    }
                                    IconButton(
                                        onClick = {
                                            actionMenuAppId = null
                                            onOpenAppInfo(app)
                                        },
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(Icons.Outlined.Info, "App Info", tint = rowInk, modifier = Modifier.size(17.dp))
                                    }
                                    IconButton(
                                        onClick = {
                                            actionMenuAppId = null
                                            onHideApp(app.id)
                                        },
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(Icons.Outlined.VisibilityOff, "Hide App", tint = rowInk, modifier = Modifier.size(17.dp))
                                    }
                                    IconButton(
                                        onClick = {
                                            actionMenuAppId = null
                                            onUninstallApp(app)
                                        },
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(Icons.Outlined.DeleteOutline, "Uninstall", tint = rowInk, modifier = Modifier.size(17.dp))
                                    }
                                } else if (isTopMatch) {
                                    Text(
                                        text = "↵",
                                        color = rowInk,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.padding(end = 4.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Dial Readout Bar + 1-Tap QWERTY Universal Search Toggle
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            val readoutShape = RoundedCornerShape(999.dp)
            Box(
                modifier = Modifier
                    .weight(1f, fill = false)
                    .clip(readoutShape)
                    .background(palette.glassSurface)
                    .border(0.75.dp, palette.glassBorder, readoutShape)
                    .padding(horizontal = 14.dp, vertical = 7.dp)
            ) {
                Text(
                    text = if (t9Digits.isNotEmpty()) "T9: $t9Digits" else "Tap keys (e.g. 7-7, 2-2, 6-6)",
                    color = if (t9Digits.isNotEmpty()) palette.ink else palette.inkMuted,
                    fontSize = 12.sp,
                    fontWeight = if (t9Digits.isNotEmpty()) FontWeight.SemiBold else FontWeight.Normal,
                    letterSpacing = if (t9Digits.isNotEmpty()) 1.5.sp else 0.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                modifier = Modifier
                    .clip(readoutShape)
                    .background(palette.glassSurface)
                    .border(0.75.dp, palette.glassBorder, readoutShape)
                    .clickable {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onSwitchToAZ(true)
                    }
                    .padding(horizontal = 12.dp, vertical = 7.dp)
            ) {
                Icon(Icons.Outlined.Keyboard, "QWERTY Search", tint = palette.ink, modifier = Modifier.size(14.dp))
                Text("QWERTY", color = palette.ink, fontSize = 11.5.sp, fontWeight = FontWeight.Medium)
            }
        }

        // 3×4 Translucent Frosted Glass T9 Thumb Keypad
        val keypadRows = listOf(
            listOf("1" to "1 · #", "2" to "ABC", "3" to "DEF"),
            listOf("4" to "GHI", "5" to "JKL", "6" to "MNO"),
            listOf("7" to "PQRS", "8" to "TUV", "9" to "WXYZ"),
            listOf("CLR" to "", "0" to "SPACE", "BACK" to "")
        )

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            keypadRows.forEach { rowKeys ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    rowKeys.forEach { (primary, sub) ->
                        val keyShape = RoundedCornerShape(18.dp)
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(58.dp)
                                .clip(keyShape)
                                .background(palette.glassSurface)
                                .border(0.9.dp, palette.glassBorder, keyShape)
                                .combinedClickable(
                                    onClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        when (primary) {
                                            "CLR" -> onDigitsChange("")
                                            "BACK" -> if (t9Digits.isNotEmpty()) onDigitsChange(t9Digits.dropLast(1))
                                            else -> if (t9Digits.length < 10) onDigitsChange(t9Digits + primary)
                                        }
                                    },
                                    onLongClick = {
                                        if (primary == "BACK" || primary == "CLR") {
                                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                            onDigitsChange("")
                                        }
                                    }
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            when (primary) {
                                "BACK" -> {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Outlined.Backspace,
                                        contentDescription = "Backspace",
                                        tint = palette.ink,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                "CLR" -> {
                                    Text(
                                        text = "CLR",
                                        color = palette.inkMuted,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Medium,
                                        letterSpacing = 1.sp
                                    )
                                }
                                else -> {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(
                                            text = primary,
                                            color = palette.ink,
                                            fontSize = 20.sp,
                                            fontWeight = FontWeight.Light,
                                            lineHeight = 22.sp
                                        )
                                        if (sub.isNotEmpty()) {
                                            Text(
                                                text = sub,
                                                color = palette.inkMuted,
                                                fontSize = 9.5.sp,
                                                letterSpacing = 1.2.sp,
                                                fontWeight = FontWeight.Medium
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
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

