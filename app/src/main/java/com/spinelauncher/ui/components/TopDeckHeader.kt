package com.spinelauncher.ui.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import com.spinelauncher.ui.theme.SpineText as Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.spinelauncher.data.ClockBatteryState
import com.spinelauncher.data.DeckConfig
import com.spinelauncher.data.RailSide
import com.spinelauncher.data.WeatherGlance
import com.spinelauncher.ui.theme.LocalSpinePalette
import com.spinelauncher.ui.theme.adaptiveTextShadow

/**
 * Spine Rail Editorial Top Header:
 * Displays the clean editorial clock, title-case date/weather/battery line, and single-row
 * Material 3 Expressive Daily / Work / Chill context deck pills (long-press any pill to edit apps).
 * Discreet utility controls (G / Alerts / Settings) live on the opposite top corner in SpineHomeScreen.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun TopDeckHeader(
    clockBattery: ClockBatteryState,
    clockSizeSp: Float,
    weather: WeatherGlance?,
    decks: List<DeckConfig>,
    activeDeckIndex: Int,
    railSide: RailSide,
    onSelectDeck: (Int) -> Unit,
    onEditDeckDirect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    clockEndReserveDp: androidx.compose.ui.unit.Dp = 0.dp,
    showDeckPills: Boolean = true,
    unreadCountByDeckIndex: Map<Int, Int> = emptyMap(),
    otherDeckAlerts: List<com.spinelauncher.data.OffScreenDeckAlert> = emptyList(),
    clockStyle: com.spinelauncher.data.ClockStyle = com.spinelauncher.data.ClockStyle.CLASSIC
) {
    val palette = LocalSpinePalette.current
    val haptic = LocalHapticFeedback.current
    val horizontalAlign = if (railSide == RailSide.RIGHT) Alignment.Start else Alignment.End
    val clockShadow = adaptiveTextShadow(palette.isLight, strong = true)
    val metaShadow = adaptiveTextShadow(palette.isLight, strong = false)

    val cleanDate = remember(clockBattery.dateText) {
        val parts = clockBattery.dateText.trim().split(Regex("\\s+"))
        if (parts.size >= 3) {
            val day = parts[0].lowercase().replaceFirstChar { it.uppercase() }.trimEnd(',', '·')
            val mon = parts[1].lowercase().replaceFirstChar { it.uppercase() }
            "$day, $mon ${parts[2]}"
        } else {
            clockBattery.dateText
        }
    }

    Column(
        modifier = modifier,
        horizontalAlignment = horizontalAlign
    ) {
        if (clockStyle != com.spinelauncher.data.ClockStyle.CLASSIC) {
            SpineBespokeClock(
                style = clockStyle,
                timeText = clockBattery.timeText,
                dateText = clockBattery.dateText,
                weatherSummary = weather?.let { "${it.tempDisplay}° ${it.condition}" },
                batteryPercent = clockBattery.batteryPercent,
                isLight = palette.isLight,
                clockSizeSp = (clockSizeSp * 0.86f).coerceIn(44f, 66f),
                modifier = Modifier.padding(
                    start = if (railSide == RailSide.LEFT) clockEndReserveDp else 0.dp,
                    end = if (railSide == RailSide.RIGHT) clockEndReserveDp else 0.dp
                )
            )
        } else {
        // Editorial Clock (reserves space for opposite-corner utility controls so they never collide)
        Text(
            text = clockBattery.timeText,
            color = palette.ink,
            fontSize = clockSizeSp.sp,
            fontWeight = if (palette.isLight) FontWeight.Normal else FontWeight.Light,
            letterSpacing = (-2).sp,
            lineHeight = (clockSizeSp * 1.02f).sp,
            maxLines = 1,
            softWrap = false,
            style = TextStyle(shadow = clockShadow),
            modifier = Modifier.padding(
                start = if (railSide == RailSide.LEFT) clockEndReserveDp else 0.dp,
                end = if (railSide == RailSide.RIGHT) clockEndReserveDp else 0.dp
            )
        )

        Spacer(modifier = Modifier.height(6.dp))

        // Crisp Single-Line Title-Case Metadata: Thu, Dec 24 • 72° Clear • 94%
        val metaLine = buildString {
            append(cleanDate)
            if (weather != null) {
                append("  •  ${weather.tempDisplay}° ${weather.condition}")
            }
            append("  •  ${clockBattery.batteryPercent}%")
            if (clockBattery.isCharging) append(" ⚡")
        }
        Text(
            text = metaLine,
            color = palette.inkMuted,
            fontSize = 12.5.sp,
            fontWeight = FontWeight.Medium,
            letterSpacing = 0.2.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            style = TextStyle(shadow = metaShadow)
        )
        }

        if (showDeckPills) {
            Spacer(modifier = Modifier.height(12.dp))

            // Clean Single-Row Material 3 Expressive Context Deck Pills (Daily | Work | Chill)
            Row(
                horizontalArrangement = Arrangement.spacedBy(7.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                decks.forEachIndexed { idx, deck ->
                    val isSelected = idx == activeDeckIndex
                    val hasOtherUnread = !isSelected && (unreadCountByDeckIndex[idx] ?: 0) > 0
                    val pillShape = RoundedCornerShape(999.dp)
                    Box(
                        modifier = Modifier
                            .shadow(
                                elevation = if (isSelected) 5.dp else 0.dp,
                                shape = pillShape,
                                ambientColor = palette.glassDropHalo,
                                spotColor = palette.glassDropHalo
                            )
                            .clip(pillShape)
                            .background(
                                if (isSelected) palette.accentContainer
                                else palette.glassCard.copy(alpha = if (palette.isLight) 0.78f else 0.56f)
                            )
                            .border(
                                width = if (isSelected) 1.dp else 0.85.dp,
                                color = if (isSelected) palette.accent.copy(alpha = 0.45f) else palette.glassBorder,
                                shape = pillShape
                            )
                            .combinedClickable(
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onSelectDeck(idx)
                                },
                                onLongClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    onEditDeckDirect(idx)
                                }
                            )
                            .padding(horizontal = 13.dp, vertical = 6.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Text(
                                text = deck.name,
                                color = if (isSelected) palette.onAccentContainer else palette.inkMuted,
                                fontSize = 12.sp,
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                                maxLines = 1
                            )
                            if (hasOtherUnread) {
                                Box(
                                    modifier = Modifier
                                        .size(5.5.dp)
                                        .clip(androidx.compose.foundation.shape.CircleShape)
                                        .background(palette.accent)
                                )
                            }
                        }
                    }
                }
            }
        } else if (otherDeckAlerts.isNotEmpty()) {
            Spacer(modifier = Modifier.height(10.dp))
            OtherDeckAlertWhisperPill(
                alerts = otherDeckAlerts,
                onSelectDeck = onSelectDeck
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun OtherDeckAlertWhisperPill(
    alerts: List<com.spinelauncher.data.OffScreenDeckAlert>,
    onSelectDeck: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val top = alerts.firstOrNull() ?: return
    val palette = LocalSpinePalette.current
    val haptic = LocalHapticFeedback.current
    val pillShape = RoundedCornerShape(999.dp)
    val label = if (top.swipeDirection < 0) {
        "← ${top.deckName} (${top.unreadCount})"
    } else {
        "${top.deckName} (${top.unreadCount}) →"
    }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        modifier = modifier
            .clip(pillShape)
            .background(palette.glassCard.copy(alpha = if (palette.isLight) 0.90f else 0.76f))
            .border(1.dp, palette.accent.copy(alpha = 0.50f), pillShape)
            .combinedClickable(
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onSelectDeck(top.deckIndex)
                },
                onLongClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onSelectDeck(top.deckIndex)
                }
            )
            .padding(horizontal = 12.dp, vertical = 5.dp)
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(androidx.compose.foundation.shape.CircleShape)
                .background(palette.accent)
        )
        Text(
            text = label,
            color = palette.ink,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1
        )
    }
}

/**
 * Unified top-right Settings icon button used across all 5 home layouts.
 * Shows a crisp glowing notification badge dot on the top-right rim whenever a newer
 * GitHub release has been detected.
 */
@Composable
fun SettingsIconButton(
    hasUpdate: Boolean,
    isLightMode: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalSpinePalette.current
    val haptic = LocalHapticFeedback.current
    Box(
        modifier = modifier.size(30.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(30.dp)
                .clip(androidx.compose.foundation.shape.CircleShape)
                .background(palette.glassCard.copy(alpha = if (isLightMode) 0.78f else 0.56f))
                .border(
                    width = if (hasUpdate) 1.1.dp else 0.85.dp,
                    color = if (hasUpdate) Color(0xFF4ADE80).copy(alpha = 0.85f) else palette.glassBorder,
                    shape = androidx.compose.foundation.shape.CircleShape
                )
                .clickable {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onClick()
                },
            contentAlignment = Alignment.Center
        ) {
            androidx.compose.material3.Icon(
                imageVector = androidx.compose.material.icons.Icons.Outlined.Tune,
                contentDescription = "Settings",
                tint = palette.ink,
                modifier = Modifier.size(14.dp)
            )
        }
        if (hasUpdate) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(9.dp)
                    .clip(androidx.compose.foundation.shape.CircleShape)
                    .background(Color(0xFF22C55E))
                    .border(
                        width = 1.5.dp,
                        color = if (isLightMode) Color.White else Color(0xFF0B1220),
                        shape = androidx.compose.foundation.shape.CircleShape
                    )
            )
        }
    }
}

