package com.spinelauncher.data

/**
 * Plain-English "What's New" highlights for the current Spine Launcher release,
 * shown right inside Settings -> System & Updates so users immediately see what changed.
 * Replace these items with each new release to keep the changelog clean and focused.
 */
object LatestReleaseNotes {
    const val VERSION_LABEL = "v2.5.7"

    data class Highlight(
        val title: String,
        val summary: String
    )

    val highlights: List<Highlight> = listOf(
        Highlight(
            title = "Update from Spine",
            summary = "In Settings → System & Updates, check for updates, download the APK and tap Install update. Android asks for confirmation and may require permission to install from Spine."
        ),
        Highlight(
            title = "Weather in the circle",
            summary = "Tap Weather to choose a city or approximate location. See the temperature and animated conditions, with daily highs and lows on larger circles."
        ),
        Highlight(
            title = "Weather shortcuts",
            summary = "Tap a loaded forecast to open your weather app. Long-press to choose another app. Spine refreshes the forecast every 30 minutes while the weather circle is active."
        )
    )
}
