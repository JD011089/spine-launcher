package com.spinelauncher.data

/**
 * Plain-English "What's New" highlights for the current Spine Launcher release,
 * shown right inside Settings -> System & Updates so users immediately see what changed.
 * Replace these items with each new release to keep the changelog clean and focused.
 */
object LatestReleaseNotes {
    const val VERSION_LABEL = "v2.5.9"

    data class Highlight(
        val title: String,
        val summary: String
    )

    val highlights: List<Highlight> = listOf(
        Highlight(
            title = "Preview your layout",
            summary = "Open Home & Decks and swipe through five layout choices. Tap a layout to apply it or tap the preview to open the live editor."
        ),
        Highlight(
            title = "Edit decks at a glance",
            summary = "See the apps in each deck and tap a row to change the lineup."
        ),
        Highlight(
            title = "Expandable settings",
            summary = "Tap a section to expand or collapse it. See current choices in the summaries and keep frequently used controls in view."
        )
    )
}
