package com.spinelauncher.data

/**
 * Plain-English "What's New" highlights for the current Spine Launcher release,
 * shown right inside Settings -> System & Updates so users immediately see what changed.
 * Replace these items with each new release to keep the changelog clean and focused.
 */
object LatestReleaseNotes {
    const val VERSION_LABEL = "v2.5.8"

    data class Highlight(
        val title: String,
        val summary: String
    )

    val highlights: List<Highlight> = listOf(
        Highlight(
            title = "Pinned settings",
            summary = "Tap Edit next to Pinned to choose four shortcuts or swap their positions. Search for a setting or browse all five categories below."
        ),
        Highlight(
            title = "Live home editor",
            summary = "Tap Layout or Weather to preview changes on your home screen. Switch between Layout, Weather and Icons, or drag the panel to see more."
        ),
        Highlight(
            title = "Weather controls",
            summary = "Choose a location, switch between °F and °C, turn weather animation on or off and pick your weather app in one place."
        )
    )
}
