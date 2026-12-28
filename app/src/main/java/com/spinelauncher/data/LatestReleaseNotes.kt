package com.spinelauncher.data

/**
 * Plain-English "What's New" highlights for the current Spine Launcher release,
 * shown right inside Settings -> System & Updates so users immediately see what changed.
 * Replace these items with each new release to keep the changelog clean and focused.
 */
object LatestReleaseNotes {
    const val VERSION_LABEL = "v2.5.6"

    data class Highlight(
        val title: String,
        val summary: String
    )

    val highlights: List<Highlight> = listOf(
        Highlight(
            title = "Accurate step progress",
            summary = "The Steps page now uses the entire ring for your daily goal. Zero steps shows 0%, even when Bluetooth accessories are connected."
        ),
        Highlight(
            title = "Step sensor status",
            summary = "Spine tells you when Physical activity access is off or the step sensor is unavailable. Tap the step count to learn when tracking starts."
        ),
        Highlight(
            title = "Music controls",
            summary = "Tap the access prompt on Music to open Android’s Notification access settings or reconnect the listener. Long-press Music to choose your player."
        )
    )
}
