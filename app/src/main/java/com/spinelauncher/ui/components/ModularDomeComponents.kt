package com.spinelauncher.ui.components

import android.content.Intent
import android.provider.Settings
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.DirectionsWalk
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.BatteryChargingFull
import androidx.compose.material.icons.outlined.Bluetooth
import androidx.compose.material.icons.outlined.Headphones
import androidx.compose.material.icons.outlined.Smartphone
import androidx.compose.material3.Icon
import com.spinelauncher.ui.theme.SpineText as Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.spinelauncher.LauncherUiState
import com.spinelauncher.data.ConnectedBtDevice
import com.spinelauncher.ui.theme.LocalSpinePalette
import androidx.compose.runtime.mutableStateOf
import com.spinelauncher.data.DeviceEcosystemState
import com.spinelauncher.data.stepReading
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.roundToInt

internal val DUAL_HALO_PHONE_CYAN = Color(0xFF38BDF8)
internal val DUAL_HALO_ACCESSORY_VIOLET = Color(0xFFC084FC)

internal sealed interface DevicesSubPage {
    data object Overview : DevicesSubPage
    data class BluetoothAccessory(val device: ConnectedBtDevice?) : DevicesSubPage
    data object StepsGoal : DevicesSubPage
    data object PhonePower : DevicesSubPage
}

// Shared with the outer halo so changing pages updates both readings together.
internal class DevicesPager {
    var page by mutableStateOf<DevicesSubPage>(DevicesSubPage.Overview)
    val stepsSelected get() = page == DevicesSubPage.StepsGoal
}

/**
 * Modular Smart Dome "Devices & Steps" face matching Mockup #3:
 * - Swipe up/down on the dome to switch main dome faces (T9 · Music · Timer · Weather · Devices)
 * - Tap the left/right chevrons (`<` / `>`) to cycle sub-pages INSIDE Devices:
 *     Overview → Each Connected Bluetooth Device → Daily Steps & Goal → Phone Battery
 */
@Composable
internal fun ModularDevicesDomeFace(
    state: LauncherUiState,
    pager: DevicesPager,
    onRequestEcosystemPermissions: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalSpinePalette.current
    val haptic = LocalHapticFeedback.current
    val context = LocalContext.current
    val eco = state.deviceEcosystem

    val subPages = remember(eco.connectedDevices) {
        buildList {
            add(DevicesSubPage.Overview)
            if (eco.connectedDevices.isNotEmpty()) {
                eco.connectedDevices.forEach { dev ->
                    add(DevicesSubPage.BluetoothAccessory(dev))
                }
            } else {
                add(DevicesSubPage.BluetoothAccessory(null))
            }
            add(DevicesSubPage.StepsGoal)
            add(DevicesSubPage.PhonePower)
        }
    }

    var slideDir by remember { mutableIntStateOf(1) }
    val safeIndex = subPages.indexOfFirst { candidate ->
        val selected = pager.page
        if (candidate is DevicesSubPage.BluetoothAccessory && selected is DevicesSubPage.BluetoothAccessory)
            candidate.device?.fullName == selected.device?.fullName
        else candidate == selected
    }.coerceAtLeast(0)
    val activePage = subPages[safeIndex]

    fun stepSubPage(delta: Int) {
        slideDir = if (delta >= 0) 1 else -1
        val count = subPages.size
        pager.page = subPages[(safeIndex + delta + count) % count]
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        // Left & right chevrons cycle sub-pages WITHIN Devices (never leaving Devices!)
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .align(Alignment.CenterStart)
                .size(26.dp)
                .clip(CircleShape)
                .clickable {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    stepSubPage(-1)
                }
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowLeft,
                contentDescription = "Previous device view",
                tint = palette.inkMuted.copy(alpha = 0.78f),
                modifier = Modifier.size(18.dp)
            )
        }

        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .size(26.dp)
                .clip(CircleShape)
                .clickable {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    stepSubPage(1)
                }
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                contentDescription = "Next device view",
                tint = palette.inkMuted.copy(alpha = 0.78f),
                modifier = Modifier.size(18.dp)
            )
        }

        // Animated horizontal slide between Devices sub-pages
        AnimatedContent(
            targetState = activePage,
            transitionSpec = {
                val enterSlide = slideInHorizontally(tween(190)) { fullW -> (fullW * 0.35f * slideDir).roundToInt() }
                val exitSlide = slideOutHorizontally(tween(150)) { fullW -> (-fullW * 0.30f * slideDir).roundToInt() }
                (fadeIn(tween(190)) + enterSlide) togetherWith (fadeOut(tween(140)) + exitSlide)
            },
            label = "devicesSubPage",
            modifier = Modifier
                .padding(horizontal = 24.dp, vertical = 14.dp)
                .fillMaxWidth()
        ) { page ->
            when (page) {
                is DevicesSubPage.Overview -> {
                    DevicesOverviewSubPage(
                        state = state,
                        onTap = onRequestEcosystemPermissions
                    )
                }
                is DevicesSubPage.BluetoothAccessory -> {
                    BluetoothAccessorySubPage(
                        device = page.device,
                        hasPermission = eco.hasBluetoothPermission,
                        onTap = {
                            if (!eco.hasBluetoothPermission) {
                                onRequestEcosystemPermissions()
                            } else {
                                runCatching {
                                    context.startActivity(
                                        Intent(Settings.ACTION_BLUETOOTH_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                    )
                                }
                            }
                        }
                    )
                }
                is DevicesSubPage.StepsGoal -> {
                    StepsGoalSubPage(
                        eco = eco,
                        onTap = {
                            if (!eco.hasActivityPermission) {
                                onRequestEcosystemPermissions()
                            } else {
                                val hint = if (eco.stepSensorReady)
                                    "Counts from the first sensor reading each day. Walk a few steps to update."
                                else "Android did not provide a step counter on this device."
                                android.widget.Toast.makeText(
                                    context,
                                    com.spinelauncher.data.SpineI18n.t(hint),
                                    android.widget.Toast.LENGTH_LONG
                                ).show()
                            }
                        }
                    )
                }
                is DevicesSubPage.PhonePower -> {
                    PhonePowerSubPage(
                        batteryPercent = state.clockBattery.batteryPercent,
                        isCharging = state.clockBattery.isCharging,
                        onTap = {
                            runCatching {
                                context.startActivity(
                                    Intent(Intent.ACTION_POWER_USAGE_SUMMARY).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                )
                            }.onFailure {
                                runCatching {
                                    context.startActivity(
                                        Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                    )
                                }
                            }
                        }
                    )
                }
            }
        }

        // Subtle sub-page indicator pips at the bottom inside the dome
        Row(
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 4.dp)
        ) {
            subPages.indices.forEach { idx ->
                val isCurrent = idx == safeIndex
                Box(
                    modifier = Modifier
                        .size(width = if (isCurrent) 10.dp else 4.dp, height = 4.dp)
                        .clip(RoundedCornerShape(99.dp))
                        .background(
                            if (isCurrent) DUAL_HALO_PHONE_CYAN
                            else palette.inkFaint.copy(alpha = 0.45f)
                        )
                )
            }
        }
    }
}

@Composable
private fun DevicesOverviewSubPage(
    state: LauncherUiState,
    onTap: () -> Unit
) {
    val palette = LocalSpinePalette.current
    val haptic = LocalHapticFeedback.current
    val eco = state.deviceEcosystem
    val stepsFormatted = NumberFormat.getIntegerInstance(Locale.US).format(eco.dailySteps)

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(5.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onTap()
            }
    ) {
        // Row 1: Phone battery %
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Outlined.Smartphone,
                contentDescription = "Phone Battery",
                tint = DUAL_HALO_PHONE_CYAN,
                modifier = Modifier.size(13.5.dp)
            )
            Spacer(modifier = Modifier.width(5.dp))
            Text(
                text = "${state.clockBattery.batteryPercent}%",
                color = palette.ink,
                fontSize = 13.5.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1
            )
        }

        // Row 2: Connected Bluetooth Buds / Watch battery %
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Outlined.Headphones,
                contentDescription = "Bluetooth Device Battery",
                tint = DUAL_HALO_ACCESSORY_VIOLET,
                modifier = Modifier.size(13.5.dp)
            )
            Spacer(modifier = Modifier.width(5.dp))
            Text(
                text = when {
                    eco.btBatteryPercent != null -> "${eco.btBatteryPercent}%"
                    eco.btDeviceName != null -> eco.btDeviceName
                    !eco.hasBluetoothPermission -> "Allow BT"
                    else -> "BT Ready"
                },
                color = if (eco.btBatteryPercent != null) palette.ink else palette.inkMuted,
                fontSize = 12.5.sp,
                fontWeight = if (eco.btBatteryPercent != null) FontWeight.SemiBold else FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        // Row 3: Live Daily Steps
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.AutoMirrored.Outlined.DirectionsWalk,
                contentDescription = "Daily Steps",
                tint = palette.accent,
                modifier = Modifier.size(13.5.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = when {
                    !eco.hasActivityPermission -> "Enable Steps"
                    !eco.stepSensorReady -> "No step sensor"
                    else -> "$stepsFormatted Steps"
                },
                color = if (eco.hasActivityPermission) palette.inkMuted else palette.accent,
                fontSize = 10.5.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun BluetoothAccessorySubPage(
    device: ConnectedBtDevice?,
    hasPermission: Boolean,
    onTap: () -> Unit
) {
    val palette = LocalSpinePalette.current
    val haptic = LocalHapticFeedback.current

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onTap()
            }
            .padding(vertical = 2.dp)
    ) {
        Icon(
            imageVector = if (device != null) Icons.Outlined.Headphones else Icons.Outlined.Bluetooth,
            contentDescription = "Bluetooth",
            tint = DUAL_HALO_ACCESSORY_VIOLET,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.height(3.dp))
        if (device != null) {
            Text(
                text = device.batteryPercent?.let { "$it%" } ?: "Active",
                color = palette.ink,
                fontSize = 21.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1
            )
            Text(
                text = device.fullName,
                color = palette.inkMuted,
                fontSize = 10.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
            Text(
                text = "Tap for BT",
                color = DUAL_HALO_ACCESSORY_VIOLET.copy(alpha = 0.85f),
                fontSize = 8.5.sp,
                maxLines = 1
            )
        } else {
            Text(
                text = if (hasPermission) "No Device" else "Allow BT",
                color = palette.ink,
                fontSize = 13.5.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = if (hasPermission) "Tap to pair" else "Tap to enable",
                color = palette.inkMuted,
                fontSize = 9.5.sp,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun StepsGoalSubPage(
    eco: DeviceEcosystemState,
    onTap: () -> Unit
) {
    val palette = LocalSpinePalette.current
    val haptic = LocalHapticFeedback.current
    val formatted = NumberFormat.getIntegerInstance(Locale.US).format(eco.dailySteps)
    val safeGoal = eco.stepGoal.coerceAtLeast(1)
    val progressFrac = eco.stepReading().fraction
    val pct = (progressFrac * 100).roundToInt()

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onTap()
            }
            .padding(vertical = 2.dp)
    ) {
        Icon(
            imageVector = Icons.AutoMirrored.Outlined.DirectionsWalk,
            contentDescription = "Steps",
            tint = palette.accent,
            modifier = Modifier.size(17.dp)
        )
        Spacer(modifier = Modifier.height(2.dp))
        if (eco.hasActivityPermission && eco.stepSensorReady) {
            Text(
                text = formatted,
                color = palette.ink,
                fontSize = 20.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1
            )
            Text(
                text = "$pct% of ${NumberFormat.getIntegerInstance(Locale.US).format(safeGoal)}",
                color = palette.inkMuted,
                fontSize = 9.sp,
                maxLines = 1
            )
            Spacer(modifier = Modifier.height(5.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.74f)
                    .height(4.dp)
                    .clip(RoundedCornerShape(99.dp))
                    .background(palette.inkFaint.copy(alpha = 0.28f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(progressFrac)
                        .height(4.dp)
                        .clip(RoundedCornerShape(99.dp))
                        .background(palette.accent)
                )
            }
        } else {
            Text(
                text = if (eco.hasActivityPermission) "No sensor" else "Steps Off",
                color = palette.ink,
                fontSize = 13.5.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1
            )
            Text(
                text = if (eco.hasActivityPermission) "Unavailable" else "Tap to allow",
                color = palette.accent,
                fontSize = 9.5.sp,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun PhonePowerSubPage(
    batteryPercent: Int,
    isCharging: Boolean,
    onTap: () -> Unit
) {
    val palette = LocalSpinePalette.current
    val haptic = LocalHapticFeedback.current

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onTap()
            }
            .padding(vertical = 2.dp)
    ) {
        Icon(
            imageVector = if (isCharging) Icons.Outlined.BatteryChargingFull else Icons.Outlined.Smartphone,
            contentDescription = "Phone Power",
            tint = DUAL_HALO_PHONE_CYAN,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = "$batteryPercent%",
            color = palette.ink,
            fontSize = 22.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1
        )
        Text(
            text = if (isCharging) "Charging ⚡" else "Phone Battery",
            color = if (isCharging) Color(0xFF4ADE80) else palette.inkMuted,
            fontSize = 9.5.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1
        )
        Text(
            text = "Tap for power",
            color = DUAL_HALO_PHONE_CYAN.copy(alpha = 0.85f),
            fontSize = 8.5.sp,
            maxLines = 1
        )
    }
}

/**
 * Shared Focus Timer dome face used across Nebula Console, Thumb Arc, and Orbit Dial:
 * - Tap the dome to start, pause, or resume
 * - Dedicated high-contrast Reset pill appears whenever the timer has started/paused (seconds != 15:00)
 * - Long-pressing the dome also resets cleanly to 15:00
 */
@Composable
internal fun FocusTimerDomeFace(
    secondsRemaining: Int,
    isRunning: Boolean,
    accentColor: Color,
    onResetTimer: () -> Unit,
    onSetTimerDurationMinutes: ((Int) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val palette = LocalSpinePalette.current
    val view = androidx.compose.ui.platform.LocalView.current
    val mins = (secondsRemaining / 60).coerceAtLeast(0)
    val secs = (secondsRemaining % 60).coerceAtLeast(0)
    val isModified = isRunning || secondsRemaining != 15 * 60

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = modifier
    ) {
        Text(
            text = when {
                isRunning -> "FOCUS ACTIVE"
                isModified -> "FOCUS PAUSED"
                else -> "FOCUS DIAL"
            },
            color = accentColor,
            fontSize = 9.5.sp,
            letterSpacing = 1.4.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = String.format(Locale.US, "%02d:%02d", mins, secs),
            color = palette.ink,
            fontSize = 30.sp,
            fontWeight = FontWeight.ExtraLight,
            letterSpacing = (-1).sp,
            maxLines = 1
        )
        Spacer(modifier = Modifier.height(6.dp))
        if (!isRunning && onSetTimerDurationMinutes != null) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                listOf(5, 15, 25, 45).forEach { preset ->
                    val selected = secondsRemaining == preset * 60
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(
                                when {
                                    selected -> accentColor.copy(alpha = 0.28f)
                                    palette.isLight -> Color(0x180F172A)
                                    else -> Color(0x26FFFFFF)
                                }
                            )
                            .clickable {
                                SpineHaptics.tick(view)
                                onSetTimerDurationMinutes(preset)
                            }
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "${preset}m",
                            color = if (selected) accentColor else palette.inkMuted,
                            fontSize = 9.5.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1
                        )
                    }
                }
            }
        } else if (isModified) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isRunning) "Pause" else "Resume",
                    color = palette.inkMuted,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1
                )
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(
                            if (palette.isLight) Color(0x220F172A) else Color(0x38FFFFFF)
                        )
                        .clickable {
                            SpineHaptics.heavy(view)
                            onResetTimer()
                        }
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "↺ Reset",
                        color = palette.ink,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1
                    )
                }
            }
        } else {
            Text(
                text = "Tap to start",
                color = palette.inkMuted,
                fontSize = 10.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1
            )
        }
    }
}

