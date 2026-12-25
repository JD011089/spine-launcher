package com.spinelauncher.data

/**
 * Plain-English "What's New" highlights for the current Spine Launcher release,
 * shown right inside Settings -> System & Updates so users immediately see what changed.
 * Replace these items with each new release to keep the changelog clean and focused.
 */
object LatestReleaseNotes {
    const val VERSION_LABEL = "v2.4.6"

    data class Highlight(
        val title: String,
        val summary: String
    )

    val highlights: List<Highlight> = listOf(
        Highlight(
            title = "Futuristic Crescent Island Dock",
            summary = "Redesigned the Thumb Arc bottom section into a floating, smoothly rounded frosted-glass crescent with balanced curved shortcuts and a recessed concentric center dome."
        ),
        Highlight(
            title = "Smoother Spring Touch & Dome Motion",
            summary = "Shortcut buttons, app orbs, and the center dome now respond with buttery GPU spring press feedback and directional swipe transitions."
        ),
        Highlight(
            title = "Layout-Matched Charging Animation",
            summary = "Plugging in plays a charging animation matching your layout (Thumb Arc, Orbit Dial, or Spine Rail)—and you can enable Spine Charging as your Android Screen Saver for the lock screen."
        ),
        Highlight(
            title = "Stability & Android 14/15 Polish",
            summary = "Faster, safer startup across all Android 14/15 devices with leaner screen modules and built-in crash-loop protection."
        )
    )
}
