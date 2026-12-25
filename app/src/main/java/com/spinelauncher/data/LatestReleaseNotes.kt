package com.spinelauncher.data

/**
 * Plain-English "What's New" highlights for the current Spine Launcher release,
 * shown right inside Settings -> System & Updates so users immediately see what changed.
 * Replace these items with each new release to keep the changelog clean and focused.
 */
object LatestReleaseNotes {
    const val VERSION_LABEL = "v2.4.5"

    data class Highlight(
        val title: String,
        val summary: String
    )

    val highlights: List<Highlight> = listOf(
        Highlight(
            title = "Cleaner, Searchable Settings",
            summary = "Settings is now organized into 6 simple categories with an instant search bar at the top."
        ),
        Highlight(
            title = "Circular Music & Weather Dome",
            summary = "Full-color album art with large playback controls, a live wavy Material 3 Expressive audio progress ring, and a built-in Google Weather & Weather App picker. Your center circle also stays on whichever face you leave it on."
        ),
        Highlight(
            title = "Live Weather & Smart Halo Rings",
            summary = "The glowing ring now reacts live to song progress, temperature/sky colors (freezing blue to hot red, cloudy gray, rain & storms), timer countdown, and battery."
        ),
        Highlight(
            title = "Custom Material 3 Expressive Widgets",
            summary = "Add built-in Weather Bloom, Music Wave, Agenda & Battery, or Focus & Note widgets right on your home screen."
        ),
        Highlight(
            title = "True Auto Day/Night Mode & Light Wallpapers",
            summary = "Auto mode now follows your phone's real daytime/nighttime schedule, includes 4 bright Light Studio wallpapers, and lets you pair separate Day & Night wallpapers or photos."
        ),
        Highlight(
            title = "Other-Deck Notification Indicator",
            summary = "Optional subtle dot or tap-to-jump whisper pill lets you know when an app in Work or Chill has an unread notification—even with Deck Pills or the status bar hidden."
        )
    )
}
