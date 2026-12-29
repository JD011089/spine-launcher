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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.Icon
import com.spinelauncher.ui.theme.SpineText as Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.spinelauncher.ui.theme.LocalSpinePalette

/**
 * Explicit Prominent Disclosure shown before opening Android Accessibility Settings,
 * clearly explaining Spine's narrow, privacy-first use of AccessibilityService.
 */
@Composable
fun AccessibilityDisclosureOverlay(
    onAgreeAndContinue: () -> Unit,
    onDecline: () -> Unit
) {
    val palette = LocalSpinePalette.current
    val cardShape = RoundedCornerShape(26.dp)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.drawerScrim)
            .clickable(onClick = onDecline)
            .padding(22.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .shadow(18.dp, cardShape, ambientColor = palette.glassDropHalo, spotColor = palette.glassDropHalo)
                .clip(cardShape)
                .background(palette.glassCard)
                .border(1.dp, palette.glassBorder, cardShape)
                .clickable(enabled = false) {}
                .padding(22.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.Lock,
                    contentDescription = null,
                    tint = palette.ink,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = "Accessibility Service Disclosure",
                    color = palette.ink,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Text(
                text = "Spine Launcher uses Android's AccessibilityService API strictly to perform two optional home screen gestures when you trigger them:",
                color = palette.ink,
                fontSize = 13.sp,
                lineHeight = 18.sp
            )

            val bulletShape = RoundedCornerShape(14.dp)
            Column(
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(bulletShape)
                    .background(palette.glassSurface)
                    .border(0.75.dp, palette.glassBorder, bulletShape)
                    .padding(12.dp)
            ) {
                Text(
                    text = "• Double-tap empty home space → Lock the screen",
                    color = palette.ink,
                    fontSize = 12.sp
                )
                Text(
                    text = "• Swipe down on empty home space → Expand the notification shade",
                    color = palette.ink,
                    fontSize = 12.sp
                )
            }

            Text(
                text = "Spine's accessibility config sets canRetrieveWindowContent=\"false\". It never reads screen text, keystrokes, or personal data, and never sends information off your device. You can disable it anytime in Android Settings.",
                color = palette.inkMuted,
                fontSize = 12.sp,
                lineHeight = 17.sp
            )

            val context = androidx.compose.ui.platform.LocalContext.current
            val tipShape = RoundedCornerShape(14.dp)
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(tipShape)
                    .background(palette.accentContainer.copy(alpha = 0.24f))
                    .border(0.75.dp, palette.accent.copy(alpha = 0.42f), tipShape)
                    .padding(12.dp)
            ) {
                Text(
                    text = "Greyed out on Android 13+?",
                    color = palette.ink,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "Android locks Accessibility for sideloaded APKs by default. Tap Open App Info below → tap the ⋮ menu (top-right) → Allow restricted settings, then return here.",
                    color = palette.inkMuted,
                    fontSize = 11.5.sp,
                    lineHeight = 16.sp
                )
                val infoBtnShape = RoundedCornerShape(12.dp)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(infoBtnShape)
                        .background(palette.glassSurface)
                        .border(1.dp, palette.accent.copy(alpha = 0.55f), infoBtnShape)
                        .clickable {
                            runCatching {
                                val intent = android.content.Intent(
                                    android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                    android.net.Uri.fromParts("package", context.packageName, null)
                                ).addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
                                context.startActivity(intent)
                            }
                        }
                        .padding(vertical = 9.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Open App Info (Allow Restricted Settings)",
                        color = palette.accent,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Spacer(modifier = Modifier.height(2.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                val declineShape = RoundedCornerShape(14.dp)
                Box(
                    modifier = Modifier
                        .weight(0.45f)
                        .clip(declineShape)
                        .background(palette.glassSurface)
                        .border(1.dp, palette.glassBorder, declineShape)
                        .clickable(onClick = onDecline)
                        .padding(vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Not Now", color = palette.ink, fontSize = 13.sp)
                }

                val agreeShape = RoundedCornerShape(14.dp)
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(agreeShape)
                        .background(palette.accentContainer)
                        .border(1.dp, palette.accent.copy(alpha = 0.55f), agreeShape)
                        .clickable(onClick = onAgreeAndContinue)
                        .padding(vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Agree & Open Settings",
                        color = palette.onAccentContainer,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}
