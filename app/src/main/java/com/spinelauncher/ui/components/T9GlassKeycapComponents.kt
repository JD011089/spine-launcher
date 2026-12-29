package com.spinelauncher.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Backspace
import androidx.compose.material.icons.automirrored.outlined.Message
import androidx.compose.material.icons.outlined.AddCircleOutline
import androidx.compose.material.icons.outlined.Call
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import com.spinelauncher.ui.theme.SpineText as Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.spinelauncher.LauncherUiState
import com.spinelauncher.data.AppEntry
import com.spinelauncher.data.AppProfileType
import com.spinelauncher.data.ContactSearchResult
import com.spinelauncher.data.MonochromeIconCache
import com.spinelauncher.ui.theme.LocalSpinePalette

private val T9_MINT_BRIGHT = Color(0xFF3AE3A5)
private val T9_MINT_DEEP = Color(0xFF14B881)

/**
 * 3D Cascading Frosted Glass Result Deck matching T9 Mockup #1:
 * - Up to 3 background matches fan out in perspective behind the hero card (progressively narrower
 *   widths 82% -> 88% -> 94%, translucent smoked glass rims, subtle overlap).
 * - The front Hero Match Card is 100% full-width sculpted frosted glass showing the app icon,
 *   bold app name, and inline expressive pill actions (Unread badge pill + Pin/Deck + App Info).
 * - Long-pressing any card reveals full app management tools (Pin, Rename, Info, Hide, Uninstall).
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun T9CascadingResultDeck(
    bottomUpMatches: List<AppEntry>,
    alertCounts: Map<String, Int>,
    state: LauncherUiState,
    iconCache: MonochromeIconCache,
    activeDeckAppIds: Set<String>,
    actionMenuAppId: String?,
    onToggleActionMenu: (String?) -> Unit,
    onLaunchApp: (AppEntry) -> Unit,
    onToggleAppInActiveDeck: (String) -> Unit,
    onRenameApp: (String) -> Unit,
    onOpenAppInfo: (AppEntry) -> Unit,
    onHideApp: (String) -> Unit,
    onUninstallApp: (AppEntry) -> Unit,
    modifier: Modifier = Modifier
) {
    if (bottomUpMatches.isEmpty()) return
    val palette = LocalSpinePalette.current
    val haptic = LocalHapticFeedback.current
    val isLight = palette.isLight

    val heroApp = bottomUpMatches.last()
    // Keep up to 3 cascading depth cards behind the hero card (exact Mockup #1 stack!)
    val stackedApps = bottomUpMatches.dropLast(1).takeLast(3)

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier.fillMaxWidth()
    ) {
        // 1. Perspective Cascading Secondary Cards tucked cleanly behind the Hero Card
        stackedApps.forEachIndexed { idx, app ->
            val depthFromHero = stackedApps.size - idx // 3 = farthest back, 1 = right behind hero
            val widthFrac = when (depthFromHero) {
                3 -> 0.80f
                2 -> 0.87f
                else -> 0.94f
            }
            val cardAlpha = when (depthFromHero) {
                3 -> 0.62f
                2 -> 0.78f
                else -> 0.92f
            }
            val cardShape = RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp, bottomStart = 10.dp, bottomEnd = 10.dp)
            val cardFill = if (isLight) {
                Brush.verticalGradient(listOf(Color(0x98FFFFFF), Color(0x70DCE7EC)))
            } else {
                Brush.verticalGradient(listOf(Color(0x6E384856), Color(0x8A1A242D)))
            }
            val showActions = actionMenuAppId == app.id
            val isInDeck = app.id in activeDeckAppIds

            Column(
                modifier = Modifier
                    .fillMaxWidth(if (showActions) 1f else widthFrac)
                    .zIndex(if (showActions) 14f else (idx + 1).toFloat())
                    .offset(y = if (showActions) 0.dp else (depthFromHero * 9).dp)
                    .alpha(if (showActions) 1f else cardAlpha)
                    .clip(cardShape)
                    .background(cardFill)
                    .border(
                        width = 0.95.dp,
                        brush = Brush.verticalGradient(
                            listOf(
                                Color.White.copy(alpha = if (isLight) 0.90f else 0.34f),
                                Color.White.copy(alpha = if (isLight) 0.25f else 0.08f)
                            )
                        ),
                        shape = cardShape
                    )
                    .combinedClickable(
                        onClick = {
                            if (showActions) onToggleActionMenu(null) else onLaunchApp(app)
                        },
                        onLongClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onToggleActionMenu(if (showActions) null else app.id)
                        }
                    )
                    .padding(horizontal = 16.dp, vertical = 11.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = app.label,
                        color = if (isLight) palette.ink.copy(alpha = 0.86f) else Color(0xFFEAF2F8),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    val unread = alertCounts[app.id] ?: 0
                    if (unread > 0) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(T9_MINT_BRIGHT)
                        )
                    }
                }
                AnimatedVisibility(visible = showActions) {
                    T9InlineManageRow(
                        app = app,
                        isInActiveDeck = isInDeck,
                        inkColor = palette.ink,
                        onDismiss = { onToggleActionMenu(null) },
                        onToggleAppInActiveDeck = onToggleAppInActiveDeck,
                        onRenameApp = onRenameApp,
                        onOpenAppInfo = onOpenAppInfo,
                        onHideApp = onHideApp,
                        onUninstallApp = onUninstallApp
                    )
                }
            }
        }

        // 2. Primary Focused Hero Glass Card (100% width, bold title + inline action pills — Mockup #1!)
        val heroShape = RoundedCornerShape(20.dp)
        val heroFill = if (isLight) {
            Brush.verticalGradient(listOf(Color(0xC6FFFFFF), Color(0x9AD8E7EC)))
        } else {
            Brush.verticalGradient(listOf(Color(0x8C3E5260), Color(0xA61D2933)))
        }
        val heroUnread = alertCounts[heroApp.id] ?: 0
        val heroInDeck = heroApp.id in activeDeckAppIds
        val heroShowActions = actionMenuAppId == heroApp.id

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .zIndex(10f)
                .shadow(
                    elevation = 16.dp,
                    shape = heroShape,
                    ambientColor = Color.Black.copy(alpha = if (isLight) 0.16f else 0.55f),
                    spotColor = Color.Black.copy(alpha = if (isLight) 0.16f else 0.55f)
                )
                .clip(heroShape)
                .background(heroFill)
                .border(
                    width = 1.15.dp,
                    brush = Brush.verticalGradient(
                        listOf(
                            Color.White.copy(alpha = if (isLight) 0.96f else 0.44f),
                            Color.White.copy(alpha = if (isLight) 0.36f else 0.12f)
                        )
                    ),
                    shape = heroShape
                )
                .combinedClickable(
                    onClick = {
                        if (heroShowActions) onToggleActionMenu(null) else onLaunchApp(heroApp)
                    },
                    onLongClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onToggleActionMenu(if (heroShowActions) null else heroApp.id)
                    }
                )
                .padding(horizontal = 15.dp, vertical = 14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                MonochromeGlassIcon(
                    app = heroApp,
                    iconCache = iconCache,
                    size = 44.dp,
                    cornerRadius = 13.dp,
                    shapeStyle = state.prefs.iconShapeStyle,
                    colorStyle = state.prefs.iconColorStyle,
                    renderStyle = state.prefs.iconRenderStyle,
                    iconPackPackage = state.prefs.iconPackPackage,
                    useBespokeVectors = state.prefs.useBespokeVectors,
                    hasUnreadDot = false,
                    unreadCount = 0,
                    badgeStyle = state.prefs.notificationBadgeStyle,
                    railSide = state.prefs.railSide,
                    onClick = { onLaunchApp(heroApp) },
                    onLongClick = { onToggleActionMenu(if (heroShowActions) null else heroApp.id) }
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = heroApp.label,
                        color = palette.ink,
                        fontSize = 17.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (state.visibleProfileTabs.isEmpty() && heroApp.profileType != AppProfileType.PERSONAL) {
                        Text(
                            text = heroApp.profileType.label,
                            color = palette.inkMuted,
                            fontSize = 10.5.sp,
                            maxLines = 1
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(11.dp))

            // Inline Expressive Glass Action Pills right inside Hero Card (Mockup #1!)
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                T9HeroPillChip(
                    label = if (heroInDeck) "In Deck" else "Pin to Deck",
                    isLight = isLight,
                    leadingIcon = {
                        Icon(
                            imageVector = if (heroInDeck) Icons.Outlined.CheckCircle else Icons.Outlined.AddCircleOutline,
                            contentDescription = null,
                            tint = if (heroInDeck) T9_MINT_BRIGHT else palette.ink,
                            modifier = Modifier.size(14.dp)
                        )
                    },
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onToggleAppInActiveDeck(heroApp.id)
                    }
                )

                if (heroUnread > 0) {
                    T9HeroPillChip(
                        label = "$heroUnread Unread",
                        isLight = isLight,
                        leadingIcon = {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(T9_MINT_BRIGHT)
                            )
                        },
                        onClick = { onLaunchApp(heroApp) }
                    )
                } else {
                    T9HeroPillChip(
                        label = "App Info",
                        isLight = isLight,
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Outlined.Info,
                                contentDescription = null,
                                tint = palette.inkMuted,
                                modifier = Modifier.size(13.5.dp)
                            )
                        },
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onOpenAppInfo(heroApp)
                        }
                    )
                }
            }

            AnimatedVisibility(visible = heroShowActions) {
                T9InlineManageRow(
                    app = heroApp,
                    isInActiveDeck = heroInDeck,
                    inkColor = palette.ink,
                    onDismiss = { onToggleActionMenu(null) },
                    onToggleAppInActiveDeck = onToggleAppInActiveDeck,
                    onRenameApp = onRenameApp,
                    onOpenAppInfo = onOpenAppInfo,
                    onHideApp = onHideApp,
                    onUninstallApp = onUninstallApp
                )
            }
        }
    }
}

@Composable
private fun T9HeroPillChip(
    label: String,
    isLight: Boolean,
    leadingIcon: @Composable () -> Unit,
    onClick: () -> Unit
) {
    val palette = LocalSpinePalette.current
    val pillShape = RoundedCornerShape(999.dp)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier
            .clip(pillShape)
            .background(if (isLight) Color(0x88FFFFFF) else Color(0x4AFFFFFF))
            .border(
                width = 0.9.dp,
                color = Color.White.copy(alpha = if (isLight) 0.85f else 0.24f),
                shape = pillShape
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        leadingIcon()
        Text(
            text = label,
            color = palette.ink,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1
        )
    }
}

@Composable
private fun T9InlineManageRow(
    app: AppEntry,
    isInActiveDeck: Boolean,
    inkColor: Color,
    onDismiss: () -> Unit,
    onToggleAppInActiveDeck: (String) -> Unit,
    onRenameApp: (String) -> Unit,
    onOpenAppInfo: (AppEntry) -> Unit,
    onHideApp: (String) -> Unit,
    onUninstallApp: (AppEntry) -> Unit
) {
    Row(
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp)
    ) {
        IconButton(onClick = { onDismiss(); onToggleAppInActiveDeck(app.id) }, modifier = Modifier.size(34.dp)) {
            Icon(
                imageVector = if (isInActiveDeck) Icons.Outlined.CheckCircle else Icons.Outlined.AddCircleOutline,
                contentDescription = "Deck",
                tint = inkColor,
                modifier = Modifier.size(18.dp)
            )
        }
        IconButton(onClick = { onDismiss(); onRenameApp(app.id) }, modifier = Modifier.size(34.dp)) {
            Icon(Icons.Outlined.Edit, "Rename", tint = inkColor, modifier = Modifier.size(17.dp))
        }
        IconButton(onClick = { onDismiss(); onOpenAppInfo(app) }, modifier = Modifier.size(34.dp)) {
            Icon(Icons.Outlined.Info, "App Info", tint = inkColor, modifier = Modifier.size(17.dp))
        }
        IconButton(onClick = { onDismiss(); onHideApp(app.id) }, modifier = Modifier.size(34.dp)) {
            Icon(Icons.Outlined.VisibilityOff, "Hide App", tint = inkColor, modifier = Modifier.size(17.dp))
        }
        IconButton(onClick = { onDismiss(); onUninstallApp(app) }, modifier = Modifier.size(34.dp)) {
            Icon(Icons.Outlined.DeleteOutline, "Uninstall", tint = inkColor, modifier = Modifier.size(17.dp))
        }
    }
}

/**
 * Frosted Translucent Contact Match Card matching T9 Mockup #1:
 * Glowing emerald monogram circle + Name & Phone + 2 glowing circular emerald Call & Message buttons.
 */
@Composable
internal fun T9FrostedContactCard(
    contact: ContactSearchResult,
    onDialContact: (String) -> Unit,
    onMessageContact: (String) -> Unit
) {
    val palette = LocalSpinePalette.current
    val isLight = palette.isLight
    val cShape = RoundedCornerShape(18.dp)
    val initials = contact.name.trim()
        .split(Regex("\\s+"))
        .mapNotNull { it.firstOrNull()?.uppercaseChar() }
        .take(2)
        .joinToString("")
        .ifEmpty { "?" }

    val cardFill = if (isLight) {
        Brush.verticalGradient(listOf(Color(0xB8FFFFFF), Color(0x8CDCE7EC)))
    } else {
        Brush.verticalGradient(listOf(Color(0x7832424E), Color(0x9619232C)))
    }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clip(cShape)
            .background(cardFill)
            .border(
                width = 1.dp,
                brush = Brush.verticalGradient(
                    listOf(
                        Color.White.copy(alpha = if (isLight) 0.90f else 0.34f),
                        Color.White.copy(alpha = if (isLight) 0.28f else 0.09f)
                    )
                ),
                shape = cShape
            )
            .padding(horizontal = 13.dp, vertical = 10.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(38.dp)
                .shadow(8.dp, CircleShape, ambientColor = T9_MINT_BRIGHT.copy(alpha = 0.55f))
                .clip(CircleShape)
                .background(T9_MINT_DEEP.copy(alpha = 0.22f))
                .border(1.5.dp, T9_MINT_BRIGHT.copy(alpha = 0.90f), CircleShape)
        ) {
            Text(
                text = initials,
                color = palette.ink,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
        Spacer(modifier = Modifier.width(11.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = contact.name,
                color = palette.ink,
                fontSize = 14.5.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = contact.phoneNumber,
                color = palette.inkMuted,
                fontSize = 11.5.sp,
                maxLines = 1
            )
        }
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(34.dp)
                .shadow(10.dp, CircleShape, ambientColor = T9_MINT_BRIGHT.copy(alpha = 0.65f))
                .clip(CircleShape)
                .background(Brush.verticalGradient(listOf(T9_MINT_BRIGHT, T9_MINT_DEEP)))
                .clickable { onDialContact(contact.phoneNumber) }
        ) {
            Icon(Icons.Outlined.Call, contentDescription = "Call", tint = Color.White, modifier = Modifier.size(16.dp))
        }
        Spacer(modifier = Modifier.width(8.dp))
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(34.dp)
                .shadow(10.dp, CircleShape, ambientColor = T9_MINT_BRIGHT.copy(alpha = 0.65f))
                .clip(CircleShape)
                .background(Brush.verticalGradient(listOf(T9_MINT_BRIGHT, T9_MINT_DEEP)))
                .clickable { onMessageContact(contact.phoneNumber) }
        ) {
            Icon(Icons.AutoMirrored.Outlined.Message, contentDescription = "Message", tint = Color.White, modifier = Modifier.size(16.dp))
        }
    }
}

/**
 * Floating Glass Keycap Matrix (T9 Mockup #1 — pixel-faithful translucent glass edition):
 * - Frosted translucent live query bar (`63 • ME|` with glowing emerald pin cursor & circular × clear)
 * - 3×4 Semi-Transparent Sculpted Frosted Glass Keycaps (`1`–`9`, `*`, `0`, Backspace) where active
 *   digits currently in the query glow vibrantly in emerald mint with soft bloom & spring press
 * - Compact floating frosted bottom pill switcher (`T9` glowing emerald · `A–Z` · `Search`)
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun T9GlassKeycapMatrix(
    showQuery: Boolean,
    keyCounts: Map<Char, Int>,
    t9Digits: String,
    topMatchLabel: String?,
    onDigitsChange: (String) -> Unit,
    onSwitchToAZ: (Boolean) -> Unit
) {
    val palette = LocalSpinePalette.current
    val haptic = LocalHapticFeedback.current
    val isLight = palette.isLight

    val activeDigitSet = remember(t9Digits) { t9Digits.toSet() }
    val matchedPrefix = remember(t9Digits, topMatchLabel) {
        if (t9Digits.isEmpty() || topMatchLabel.isNullOrBlank()) null
        else topMatchLabel.trim().take(t9Digits.length.coerceAtMost(6)).uppercase()
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        // 1. Floating Translucent Frosted Live Query Bar (`63 • ME|` + circular Clear button)
        val barShape = RoundedCornerShape(16.dp)
        if (showQuery) Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 11.dp)
                .clip(barShape)
                .background(
                    if (isLight) {
                        Brush.verticalGradient(listOf(Color(0x9CFFFFFF), Color(0x76D8E7EC)))
                    } else {
                        Brush.verticalGradient(listOf(Color(0x702B3946), Color(0x8817212B)))
                    }
                )
                .border(
                    width = 1.dp,
                    brush = Brush.verticalGradient(
                        listOf(
                            if (t9Digits.isNotEmpty()) T9_MINT_BRIGHT.copy(alpha = 0.65f) else Color.White.copy(alpha = if (isLight) 0.90f else 0.30f),
                            Color.White.copy(alpha = if (isLight) 0.30f else 0.10f)
                        )
                    ),
                    shape = barShape
                )
                .padding(horizontal = 14.dp, vertical = 11.dp)
        ) {
            if (t9Digits.isNotEmpty()) {
                Text(
                    text = t9Digits,
                    color = palette.ink,
                    fontSize = 15.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 1.4.sp,
                    maxLines = 1
                )
                if (!matchedPrefix.isNullOrBlank()) {
                    Text(text = "  •  ", color = palette.inkFaint, fontSize = 14.sp)
                    Text(
                        text = matchedPrefix,
                        color = if (isLight) Color(0xFF047857) else T9_MINT_BRIGHT,
                        fontSize = 15.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 1.2.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.width(3.dp))
                // Signature glowing emerald pin cursor from Mockup #1
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .width(2.dp)
                            .height(15.dp)
                            .clip(RoundedCornerShape(99.dp))
                            .background(T9_MINT_BRIGHT)
                    )
                    Box(
                        modifier = Modifier
                            .size(4.5.dp)
                            .clip(CircleShape)
                            .background(T9_MINT_BRIGHT)
                    )
                }
            } else {
                Text(
                    text = "Tap keys to quick-dial apps & contacts…",
                    color = palette.inkMuted,
                    fontSize = 12.5.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            if (t9Digits.isNotEmpty()) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(if (isLight) Color(0x380F172A) else Color(0x45FFFFFF))
                        .clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onDigitsChange("")
                        }
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Close,
                        contentDescription = "Clear T9",
                        tint = if (isLight) Color.White else Color(0xFF0E1820),
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }

        // 2. 3×4 Floating Translucent Sculpted Frosted Glass Keycap Matrix (Active keys glow emerald!)
        val keypadRows = listOf(
            listOf("1" to "", "2" to "ABC", "3" to "DEF"),
            listOf("4" to "GHI", "5" to "JKL", "6" to "MNO"),
            listOf("7" to "PQRS", "8" to "TUV", "9" to "WXYZ"),
            listOf("*" to "", "0" to "+", "BACK" to "")
        )

        Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
            keypadRows.forEach { rowKeys ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(9.dp)
                ) {
                    rowKeys.forEach { (primary, sub) ->
                        val isDigitKey = primary.length == 1 && primary[0].isDigit()
                        val isLit = isDigitKey && primary[0] in activeDigitSet
                        GlassT9Keycap(
                            primary = primary,
                            alerts = keyCounts[primary.first()] ?: 0,
                            sub = sub,
                            isLit = isLit,
                            isLight = isLight,
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                when (primary) {
                                    "*" -> onDigitsChange("")
                                    "BACK" -> if (t9Digits.isNotEmpty()) onDigitsChange(t9Digits.dropLast(1))
                                    else -> if (t9Digits.length < 10) onDigitsChange(t9Digits + primary)
                                }
                            },
                            onLongClick = {
                                if (primary == "BACK" || primary == "*") {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    onDigitsChange("")
                                }
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(13.dp))

        // 3. Compact Floating Frosted Bottom Switcher Pill (`T9` glowing emerald · `A–Z` · `Search`)
        val switchShape = RoundedCornerShape(999.dp)
        Row(
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier
                    .clip(switchShape)
                    .background(
                        if (isLight) Brush.verticalGradient(listOf(Color(0xA8FFFFFF), Color(0x82D4E4E8)))
                        else Brush.verticalGradient(listOf(Color(0x78283642), Color(0x98131D26)))
                    )
                    .border(
                        width = 1.dp,
                        brush = Brush.verticalGradient(
                            listOf(
                                Color.White.copy(alpha = if (isLight) 0.90f else 0.30f),
                                Color.White.copy(alpha = if (isLight) 0.25f else 0.08f)
                            )
                        ),
                        shape = switchShape
                    )
                    .padding(horizontal = 5.dp, vertical = 4.dp)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .shadow(12.dp, switchShape, ambientColor = T9_MINT_BRIGHT.copy(alpha = 0.72f), spotColor = T9_MINT_BRIGHT.copy(alpha = 0.72f))
                        .clip(switchShape)
                        .background(Brush.verticalGradient(listOf(T9_MINT_BRIGHT, T9_MINT_DEEP)))
                        .border(0.9.dp, Color.White.copy(alpha = 0.45f), switchShape)
                        .padding(horizontal = 20.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "T9",
                        color = Color.White,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Text("•", color = palette.inkFaint, fontSize = 10.sp)
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .clip(switchShape)
                        .clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onSwitchToAZ(false)
                        }
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "A–Z",
                        color = palette.inkMuted,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
                Text("•", color = palette.inkFaint, fontSize = 10.sp)
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .clip(switchShape)
                        .clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onSwitchToAZ(true)
                        }
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "Search",
                        color = palette.inkMuted,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun GlassT9Keycap(
    alerts: Int,
    primary: String,
    sub: String,
    isLit: Boolean,
    isLight: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalSpinePalette.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.94f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "keycapPress"
    )
    val litGlow = isLit || pressed
    val topRimColor by animateColorAsState(
        targetValue = when {
            litGlow -> Color(0xD8A7F3D0)
            isLight -> Color.White.copy(alpha = 0.94f)
            else -> Color.White.copy(alpha = 0.34f)
        },
        animationSpec = tween(160),
        label = "keycapTopBorder"
    )
    val botRimColor by animateColorAsState(
        targetValue = when {
            litGlow -> T9_MINT_BRIGHT.copy(alpha = 0.92f)
            isLight -> Color(0x4594A3B8)
            else -> Color.White.copy(alpha = 0.08f)
        },
        animationSpec = tween(160),
        label = "keycapBotBorder"
    )
    val keyShape = RoundedCornerShape(16.dp)
    val keyFill = when {
        litGlow -> Brush.verticalGradient(listOf(T9_MINT_BRIGHT.copy(alpha = 0.92f), T9_MINT_DEEP.copy(alpha = 0.96f)))
        alerts > 0 && !isLight -> Brush.verticalGradient(listOf(Color(0xD2377561), Color(0xDE13382F)))
        isLight -> Brush.verticalGradient(listOf(Color(0x94FFFFFF), Color(0x64CFE0E8)))
        else -> Brush.verticalGradient(listOf(Color(0x6C384858), Color(0x881A2430)))
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .height(58.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .shadow(
                elevation = if (litGlow) 16.dp else 8.dp,
                shape = keyShape,
                ambientColor = if (litGlow) T9_MINT_BRIGHT.copy(alpha = 0.78f) else Color.Black.copy(alpha = if (isLight) 0.16f else 0.45f),
                spotColor = if (litGlow) T9_MINT_BRIGHT.copy(alpha = 0.78f) else Color.Black.copy(alpha = if (isLight) 0.16f else 0.45f)
            )
            .clip(keyShape)
            .background(keyFill)
            .border(
                width = if (alerts > 0) 1.8.dp else if (litGlow) 1.35.dp else 1.dp,
                brush = if (alerts > 0) androidx.compose.ui.graphics.SolidColor(settingsAccent)
                    else Brush.verticalGradient(listOf(topRimColor, botRimColor)),
                shape = keyShape
            )
            .combinedClickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
                onLongClick = onLongClick
            )
    ) {
        if (alerts > 0) T9AlertCount(alerts, Modifier.align(Alignment.TopEnd).padding(4.dp))
        when (primary) {
            "BACK" -> {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.Backspace,
                    contentDescription = "Backspace",
                    tint = if (litGlow) Color.White else palette.ink,
                    modifier = Modifier.size(20.dp)
                )
            }
            "*" -> {
                Text(
                    text = "*",
                    color = if (litGlow) Color.White else palette.ink,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Light
                )
            }
            else -> {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = primary,
                        color = if (litGlow) Color.White else palette.ink,
                        fontSize = 20.5.sp,
                        fontWeight = if (litGlow) FontWeight.SemiBold else FontWeight.Medium,
                        lineHeight = 22.sp
                    )
                    if (sub.isNotEmpty()) {
                        Text(
                            text = sub,
                            color = if (litGlow) Color.White.copy(alpha = 0.90f) else palette.inkMuted,
                            fontSize = 9.sp,
                            letterSpacing = 1.4.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }
    }
}
