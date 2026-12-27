package com.spinelauncher.data

/**
 * Plain-English "What's New" highlights for the current Spine Launcher release,
 * shown right inside Settings -> System & Updates so users immediately see what changed.
 * Replace these items with each new release to keep the changelog clean and focused.
 */
object LatestReleaseNotes {
    const val VERSION_LABEL = "v2.4.7"

    data class Highlight(
        val title: String,
        val summary: String
    )

    val highlights: List<Highlight> = listOf(
        Highlight(
            title = "Reliable Live Notification Badges",
            summary = "Fixed missing unread badges after updates or launcher restarts—Spine now automatically reconnects to Android's notification service whenever you return Home."
        ),
        Highlight(
            title = "Grouped & Messaging Notification Support",
            summary = "Badges now accurately count summary-only groups, MessagingStyle/InboxStyle alerts, redacted lock-screen alerts, and Samsung custom notifications."
        ),
        Highlight(
            title = "Live Badge Status & Reconnect Button",
            summary = "Settings → Icons & Badges now shows live tracked notification counts and a one-tap Reconnect Notification Service button if Android ever unbinds it."
        )
    )
}
