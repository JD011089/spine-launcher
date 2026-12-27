package com.spinelauncher.service

import com.spinelauncher.data.NotificationPeekItem

/**
 * Pure snapshot of an active Android StatusBarNotification used for deterministic,
 * unit-tested badge counting and alert digest generation.
 */
data class ActiveNotificationRecord(
    val key: String,
    val packageName: String,
    val groupKey: String,
    val postTime: Long,
    val isGroupSummary: Boolean,
    val isOngoing: Boolean,
    val isForegroundService: Boolean,
    val isClearable: Boolean,
    val number: Int,
    val title: String,
    val text: String,
    val canReply: Boolean,
    val replyHint: String?
)

data class ResolvedNotificationSnapshot(
    val latestByPackage: Map<String, NotificationPeekItem>,
    val activeAlerts: List<NotificationPeekItem>,
    val unreadCountsByPackage: Map<String, Int>,
    val keptKeys: Set<String>
)

/**
 * Resolves live unread badge counts and alert items from active status bar notifications.
 *
 * Key rules (matching AOSP Launcher3 / Pixel Launcher behavior):
 * - Excludes Spine's own package, ongoing events, and foreground-service notifications.
 * - Groups notifications by (packageName, groupKey): if a group has non-summary child
 *   notifications, counts the children (avoiding double-counting the summary); if a group
 *   ONLY has a FLAG_GROUP_SUMMARY notification, keeps and counts the summary.
 * - Never drops a valid notification from badge counts solely because EXTRA_TITLE / EXTRA_TEXT
 *   are blank (e.g., MessagingStyle, custom RemoteViews, or lock-screen redacted notifications).
 */
object NotificationBadgeResolver {

    fun resolve(
        records: List<ActiveNotificationRecord>,
        selfPackageName: String,
        maxAlerts: Int = 25
    ): ResolvedNotificationSnapshot {
        val eligible = records.filter { rec ->
            rec.packageName.isNotBlank() &&
                rec.packageName != selfPackageName &&
                !rec.isOngoing &&
                !rec.isForegroundService
        }

        // Identify (packageName, groupKey) pairs that contain at least one non-summary child
        val groupsWithChildren = HashSet<Pair<String, String>>()
        for (rec in eligible) {
            if (!rec.isGroupSummary && rec.groupKey.isNotBlank()) {
                groupsWithChildren.add(rec.packageName to rec.groupKey)
            }
        }

        val kept = eligible
            .filter { rec ->
                if (!rec.isGroupSummary) {
                    true
                } else {
                    rec.groupKey.isBlank() || (rec.packageName to rec.groupKey) !in groupsWithChildren
                }
            }
            .sortedByDescending { it.postTime }

        val latestByPackage = LinkedHashMap<String, NotificationPeekItem>()
        val activeAlerts = ArrayList<NotificationPeekItem>(minOf(kept.size, maxAlerts))
        val countsByPackage = HashMap<String, Int>()
        val keptKeys = HashSet<String>(kept.size)

        for (rec in kept) {
            val increment = rec.number.takeIf { it > 0 } ?: 1
            countsByPackage[rec.packageName] = (countsByPackage[rec.packageName] ?: 0) + increment
            keptKeys.add(rec.key)

            val safeTitle = rec.title.trim().ifEmpty { "New notification" }
            val safeText = rec.text.trim().ifEmpty {
                if (rec.title.isNotBlank()) rec.title.trim() else "Tap to open"
            }

            val item = NotificationPeekItem(
                key = rec.key,
                packageName = rec.packageName,
                title = safeTitle,
                text = safeText,
                postTimeMillis = rec.postTime,
                isClearable = rec.isClearable,
                canReply = rec.canReply,
                replyHint = rec.replyHint?.takeIf { it.isNotBlank() }
            )
            if (activeAlerts.size < maxAlerts) {
                activeAlerts.add(item)
            }
            if (!latestByPackage.containsKey(rec.packageName)) {
                latestByPackage[rec.packageName] = item
            }
        }

        return ResolvedNotificationSnapshot(
            latestByPackage = latestByPackage,
            activeAlerts = activeAlerts,
            unreadCountsByPackage = countsByPackage,
            keptKeys = keptKeys
        )
    }
}
