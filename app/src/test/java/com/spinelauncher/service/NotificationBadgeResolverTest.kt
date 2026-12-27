package com.spinelauncher.service

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NotificationBadgeResolverTest {

    private fun record(
        key: String,
        pkg: String = "com.example.chat",
        groupKey: String = "grp_$pkg",
        postTime: Long = 1000L,
        isGroupSummary: Boolean = false,
        isOngoing: Boolean = false,
        isForegroundService: Boolean = false,
        isClearable: Boolean = true,
        number: Int = 0,
        title: String = "Alex",
        text: String = "Hey there!",
        canReply: Boolean = false,
        replyHint: String? = null
    ) = ActiveNotificationRecord(
        key = key,
        packageName = pkg,
        groupKey = groupKey,
        postTime = postTime,
        isGroupSummary = isGroupSummary,
        isOngoing = isOngoing,
        isForegroundService = isForegroundService,
        isClearable = isClearable,
        number = number,
        title = title,
        text = text,
        canReply = canReply,
        replyHint = replyHint
    )

    @Test
    fun countsRegularNotificationsAndRespectsNotificationNumber() {
        val result = NotificationBadgeResolver.resolve(
            records = listOf(
                record(key = "1", pkg = "com.whatsapp", postTime = 100, number = 0),
                record(key = "2", pkg = "com.whatsapp", postTime = 200, number = 3),
                record(key = "3", pkg = "com.gmail", postTime = 300, number = 1)
            ),
            selfPackageName = "com.spinelauncher"
        )

        assertEquals(4, result.unreadCountsByPackage["com.whatsapp"])
        assertEquals(1, result.unreadCountsByPackage["com.gmail"])
        assertEquals("2", result.latestByPackage["com.whatsapp"]?.key)
    }

    @Test
    fun keepsSummaryNotificationWhenGroupHasNoNonSummaryChildren() {
        val result = NotificationBadgeResolver.resolve(
            records = listOf(
                record(
                    key = "summary_only",
                    pkg = "com.google.android.gm",
                    groupKey = "mail_group",
                    isGroupSummary = true,
                    number = 2,
                    title = "2 new messages",
                    text = "Inbox"
                )
            ),
            selfPackageName = "com.spinelauncher"
        )

        assertEquals(2, result.unreadCountsByPackage["com.google.android.gm"])
        assertTrue(result.latestByPackage.containsKey("com.google.android.gm"))
        assertTrue("summary_only" in result.keptKeys)
    }

    @Test
    fun avoidsDoubleCountingSummaryWhenNonSummaryChildrenExistInSameGroup() {
        val result = NotificationBadgeResolver.resolve(
            records = listOf(
                record(
                    key = "summary",
                    pkg = "com.google.android.apps.messaging",
                    groupKey = "sms_group",
                    postTime = 300,
                    isGroupSummary = true,
                    number = 2
                ),
                record(
                    key = "child_1",
                    pkg = "com.google.android.apps.messaging",
                    groupKey = "sms_group",
                    postTime = 100,
                    isGroupSummary = false
                ),
                record(
                    key = "child_2",
                    pkg = "com.google.android.apps.messaging",
                    groupKey = "sms_group",
                    postTime = 200,
                    isGroupSummary = false
                )
            ),
            selfPackageName = "com.spinelauncher"
        )

        assertEquals(2, result.unreadCountsByPackage["com.google.android.apps.messaging"])
        assertFalse("summary" in result.keptKeys)
        assertTrue("child_1" in result.keptKeys)
        assertTrue("child_2" in result.keptKeys)
    }

    @Test
    fun countsNotificationsEvenWhenTitleAndTextAreBlank() {
        val result = NotificationBadgeResolver.resolve(
            records = listOf(
                record(
                    key = "redacted",
                    pkg = "com.samsung.android.messaging",
                    title = "",
                    text = ""
                )
            ),
            selfPackageName = "com.spinelauncher"
        )

        assertEquals(1, result.unreadCountsByPackage["com.samsung.android.messaging"])
        val peek = result.latestByPackage["com.samsung.android.messaging"]
        assertEquals("New notification", peek?.title)
        assertEquals("Tap to open", peek?.text)
    }

    @Test
    fun excludesSelfPackageOngoingAndForegroundServiceNotifications() {
        val result = NotificationBadgeResolver.resolve(
            records = listOf(
                record(key = "self", pkg = "com.spinelauncher"),
                record(key = "ongoing", pkg = "com.spotify.music", isOngoing = true),
                record(key = "fgs", pkg = "com.vpn.app", isForegroundService = true),
                record(key = "real", pkg = "com.discord", title = "Discord", text = "Ping!")
            ),
            selfPackageName = "com.spinelauncher"
        )

        assertEquals(mapOf("com.discord" to 1), result.unreadCountsByPackage)
        assertEquals(1, result.activeAlerts.size)
        assertEquals("real", result.activeAlerts.first().key)
    }
}
