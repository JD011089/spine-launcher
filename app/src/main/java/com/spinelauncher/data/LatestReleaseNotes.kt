package com.spinelauncher.data

/**
 * Plain-English "What's New" highlights for the current Spine Launcher release,
 * shown right inside Settings -> System & Updates so users immediately see what changed.
 * Replace these items with each new release to keep the changelog clean and focused.
 */
object LatestReleaseNotes {
    const val VERSION_LABEL = "v2.5.10"

    data class Highlight(
        val title: String,
        val summary: String
    )

    val highlights: List<Highlight> = listOf(
        Highlight(
            title = "Notifications in T9",
            summary = "Tap the alert total above the keypad to see apps with notifications. Tap an icon to open the app, even if it isn’t on your home screen."
        ),
        Highlight(
            title = "Illuminated keys",
            summary = "Counts on the keys guide you to the next matching digit. Apps with alerts move up in matching searches while your four frequent apps stay in place before you type."
        ),
        Highlight(
            title = "Choose what appears",
            summary = "Open Settings → Apps & Privacy → T9 notifications to adjust the pill, app row, key highlights and search priority. Notification access is required. Hidden apps and paused profiles are excluded from alerts."
        )
    )
}
