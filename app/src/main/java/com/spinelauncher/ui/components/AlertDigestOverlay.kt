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
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.automirrored.outlined.Send
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material3.Icon
import com.spinelauncher.ui.theme.SpineText as Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.spinelauncher.data.NotificationPeekItem
import com.spinelauncher.ui.theme.LocalSpinePalette

/**
 * Quiet Alert Digest overlay with real Android RemoteInput inline quick reply,
 * Open, Dismiss, and Clear All actions.
 */
@Composable
fun AlertDigestOverlay(
    alerts: List<NotificationPeekItem>,
    appLabelsByPackage: Map<String, String>,
    notificationServiceConnected: Boolean,
    onSendReply: (key: String, text: String) -> Boolean,
    onOpenAlert: (NotificationPeekItem) -> Unit,
    onDismissAlert: (String) -> Unit,
    onClearAll: () -> Unit,
    onOpenNotificationSettings: () -> Unit,
    onClose: () -> Unit
) {
    val palette = LocalSpinePalette.current
    val haptic = LocalHapticFeedback.current
    val drafts = remember { mutableStateMapOf<String, String>() }
    val sentMessages = remember { mutableStateMapOf<String, String>() }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.drawerScrim)
            .clickable(onClick = onClose)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
            .padding(horizontal = 18.dp, vertical = 22.dp),
        contentAlignment = Alignment.TopCenter
    ) {
        val cardShape = RoundedCornerShape(26.dp)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 580.dp)
                .shadow(16.dp, cardShape, ambientColor = palette.glassDropHalo, spotColor = palette.glassDropHalo)
                .clip(cardShape)
                .background(palette.glassCard)
                .border(1.dp, palette.glassBorder, cardShape)
                .clickable(enabled = false) {}
                .padding(18.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Quiet Alert Digest",
                        color = palette.ink,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = if (!notificationServiceConnected) {
                            "Enable Notification Access to read & reply"
                        } else if (alerts.isEmpty()) {
                            "All quiet — zero unread alerts"
                        } else {
                            "${alerts.size} active  •  Inline reply ready"
                        },
                        color = palette.inkMuted,
                        fontSize = 11.5.sp
                    )
                }

                if (alerts.any { it.isClearable }) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(palette.glassSurface)
                            .border(0.75.dp, palette.glassBorder, RoundedCornerShape(10.dp))
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onClearAll()
                            }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text("Clear All", color = palette.ink, fontSize = 11.5.sp)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                }

                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(palette.glassSurface)
                        .clickable(onClick = onClose),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Outlined.Close, "Close", tint = palette.ink, modifier = Modifier.size(16.dp))
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            when {
                !notificationServiceConnected -> {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 20.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.NotificationsNone,
                            contentDescription = null,
                            tint = palette.inkMuted,
                            modifier = Modifier.size(30.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Grant Notification Access to view alerts and send quick replies without pulling down the shade.",
                            color = palette.inkMuted,
                            fontSize = 12.5.sp
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .background(palette.accentContainer)
                                .border(0.9.dp, palette.accent.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
                                .clickable(onClick = onOpenNotificationSettings)
                                .padding(horizontal = 16.dp, vertical = 10.dp)
                        ) {
                            Text(
                                text = "Enable Notification Access",
                                color = palette.onAccentContainer,
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }

                alerts.isEmpty() -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 28.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Inbox zero — nothing demanding your attention.",
                            color = palette.inkMuted,
                            fontSize = 13.sp
                        )
                    }
                }

                else -> {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(alerts, key = { it.key }) { item ->
                            val appName = appLabelsByPackage[item.packageName]
                                ?: item.packageName.substringAfterLast('.')
                                    .replaceFirstChar { it.uppercase() }
                            val ageMins = ((System.currentTimeMillis() - item.postTimeMillis) / 60_000L).coerceAtLeast(0L)
                            val ageText = if (ageMins < 1) "now" else "${ageMins}m"
                            val itemShape = RoundedCornerShape(18.dp)
                            val draft = drafts[item.key].orEmpty()
                            val sentText = sentMessages[item.key]

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(itemShape)
                                    .background(palette.glassSurface)
                                    .border(0.75.dp, palette.glassBorder, itemShape)
                                    .padding(12.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "${item.title}  •  $appName  •  $ageText",
                                            color = palette.ink,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Spacer(modifier = Modifier.height(3.dp))
                                        Text(
                                            text = item.text,
                                            color = palette.inkMuted,
                                            fontSize = 12.5.sp,
                                            maxLines = 3,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Box(
                                        modifier = Modifier
                                            .size(30.dp)
                                            .clip(CircleShape)
                                            .clickable { onOpenAlert(item) },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Outlined.OpenInNew,
                                            contentDescription = "Open",
                                            tint = palette.ink,
                                            modifier = Modifier.size(15.dp)
                                        )
                                    }
                                    if (item.isClearable) {
                                        Box(
                                            modifier = Modifier
                                                .size(30.dp)
                                                .clip(CircleShape)
                                                .clickable {
                                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                    onDismissAlert(item.key)
                                                },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Outlined.Check,
                                                contentDescription = "Dismiss",
                                                tint = palette.inkMuted,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                }

                                if (sentText != null) {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = "✓ Replied: \"$sentText\"",
                                        color = palette.ink,
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                } else if (item.canReply) {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    val inputShape = RoundedCornerShape(12.dp)
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .clip(inputShape)
                                                .background(palette.glassCard)
                                                .border(0.75.dp, palette.glassBorder, inputShape)
                                                .padding(horizontal = 10.dp, vertical = 8.dp)
                                        ) {
                                            if (draft.isEmpty()) {
                                                Text(
                                                    text = item.replyHint ?: "Quick reply...",
                                                    color = palette.inkFaint,
                                                    fontSize = 12.sp,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                            BasicTextField(
                                                value = draft,
                                                onValueChange = { drafts[item.key] = it },
                                                singleLine = true,
                                                textStyle = TextStyle(color = palette.ink, fontSize = 12.5.sp),
                                                cursorBrush = SolidColor(palette.ink),
                                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                                                keyboardActions = KeyboardActions(
                                                    onSend = {
                                                        val msg = draft.trim()
                                                        if (msg.isNotEmpty() && onSendReply(item.key, msg)) {
                                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                            sentMessages[item.key] = msg
                                                            drafts[item.key] = ""
                                                        }
                                                    }
                                                ),
                                                modifier = Modifier.fillMaxWidth()
                                            )
                                        }

                                        Box(
                                            modifier = Modifier
                                                .size(34.dp)
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(if (draft.isNotBlank()) palette.accentContainer else palette.glassCard)
                                                .clickable(enabled = draft.isNotBlank()) {
                                                    val msg = draft.trim()
                                                    if (msg.isNotEmpty() && onSendReply(item.key, msg)) {
                                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                        sentMessages[item.key] = msg
                                                        drafts[item.key] = ""
                                                    }
                                                },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Outlined.Send,
                                                contentDescription = "Send Reply",
                                                tint = if (draft.isNotBlank()) palette.onAccentContainer else palette.inkMuted,
                                                modifier = Modifier.size(15.dp)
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
