package com.spinelauncher.ui.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.spinelauncher.data.ClockBatteryState
import com.spinelauncher.data.DeckConfig
import com.spinelauncher.data.RailSide
import com.spinelauncher.data.WeatherGlance
import com.spinelauncher.ui.theme.LocalSpinePalette
import com.spinelauncher.ui.theme.adaptiveTextShadow

/**
 * Option C Top Header: zero duplication with the bottom Canvas.
 * Displays the editorial clock, date/temp/battery metadata, 1-tap Daily/Work/Chill deck pills,
 * an optional compact "G Feed" pill for Google Discover, and a quiet live Unread Alerts / Settings pill.
 */
@OptIn(ExperimentalFoundationApi::class, ExperimentalLayoutApi::class)
@Composable
fun TopDeckHeader(
    clockBattery: ClockBatteryState,
    clockSizeSp: Float,
    weather: WeatherGlance?,
    decks: List<DeckConfig>,
    activeDeckIndex: Int,
    unreadCount: Int,
    showGoogleFeedPill: Boolean,
    railSide: RailSide,
    onSelectDeck: (Int) -> Unit,
    onOpenGoogleFeed: () -> Unit,
    onOpenLatestAlert: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalSpinePalette.current
    val haptic = LocalHapticFeedback.current
    val horizontalAlign = if (railSide == RailSide.RIGHT) Alignment.Start else Alignment.End
    val clockShadow = adaptiveTextShadow(palette.isLight, strong = true)
    val metaShadow = adaptiveTextShadow(palette.isLight, strong = false)

    Column(
        modifier = modifier,
        horizontalAlignment = horizontalAlign
    ) {
        // Editorial Clock
        Text(
            text = clockBattery.timeText,
            color = palette.ink,
            fontSize = clockSizeSp.sp,
            fontWeight = if (palette.isLight) FontWeight.Light else FontWeight.ExtraLight,
            letterSpacing = (-2).sp,
            lineHeight = (clockSizeSp + 2f).sp,
            style = TextStyle(shadow = clockShadow)
        )

        Spacer(modifier = Modifier.height(6.dp))

        // Crisp Single-Line Metadata: Date • Temp • Battery
        val metaLine = buildString {
            append(clockBattery.dateText)
            if (weather != null) {
                append("  •  ${weather.tempDisplay}°")
            }
            append("  •  ${clockBattery.batteryPercent}%")
        }
        Text(
            text = metaLine,
            color = palette.ink,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            letterSpacing = 1.3.sp,
            style = TextStyle(shadow = metaShadow)
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Instant 1-Tap Deck Switcher Pills + Option C "G Feed" Pill + Unread Alert / Settings Pill
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(7.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            decks.forEachIndexed { idx, deck ->
                val isSelected = idx == activeDeckIndex
                val pillShape = RoundedCornerShape(999.dp)
                Box(
                    modifier = Modifier
                        .shadow(
                            elevation = if (isSelected) 4.dp else 0.dp,
                            shape = pillShape,
                            ambientColor = palette.glassDropHalo,
                            spotColor = palette.glassDropHalo
                        )
                        .clip(pillShape)
                        .background(if (isSelected) palette.scrubberActiveBg else palette.glassSurface)
                        .border(
                            width = 1.dp,
                            color = if (isSelected) palette.scrubberActiveBg else palette.glassBorder,
                            shape = pillShape
                        )
                        .clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onSelectDeck(idx)
                        }
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = deck.name,
                        color = if (isSelected) palette.scrubberActiveInk else palette.ink,
                        fontSize = 11.5.sp,
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                    )
                }
            }

            // Option C: Compact monochrome "G Feed" micro-pill (tap OR swipe right for Google Discover)
            if (showGoogleFeedPill) {
                val feedShape = RoundedCornerShape(999.dp)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(feedShape)
                        .background(palette.glassSurface)
                        .border(1.dp, palette.glassBorder, feedShape)
                        .clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onOpenGoogleFeed()
                        }
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "G",
                        color = palette.ink,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Feed",
                        color = palette.inkMuted,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Normal
                    )
                }
            }

            // Quiet Unread Alert / Settings Pill
            val alertShape = RoundedCornerShape(999.dp)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(alertShape)
                    .background(palette.glassSurface)
                    .border(1.dp, palette.glassBorder, alertShape)
                    .combinedClickable(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            if (unreadCount > 0) onOpenLatestAlert() else onOpenSettings()
                        },
                        onLongClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onOpenSettings()
                        }
                    )
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                if (unreadCount > 0) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(palette.ink)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Icon(
                        imageVector = Icons.Outlined.NotificationsNone,
                        contentDescription = "Alerts",
                        tint = palette.ink,
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(
                        text = "$unreadCount",
                        color = palette.ink,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Medium
                    )
                } else {
                    Icon(
                        imageVector = Icons.Outlined.Tune,
                        contentDescription = "Spine Settings",
                        tint = palette.inkMuted,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }
    }
}
