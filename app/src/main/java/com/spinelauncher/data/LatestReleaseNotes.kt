package com.spinelauncher.data

/**
 * Plain-English "What's New" highlights for the current Spine Launcher release,
 * shown right inside Settings -> System & Updates so users immediately see what changed.
 * Replace these items with each new release to keep the changelog clean and focused.
 */
object LatestReleaseNotes {
    const val VERSION_LABEL = "v2.5.12"

    data class Highlight(
        val title: String,
        val summary: String
    )

    val highlights: List<Highlight> = listOf(
        Highlight(
            title = "Full Spanish (Español) & English Language Support",
            summary = "Switch the entire launcher between System Default (Auto), English, and Español anytime under Settings → System & Updates → Language — updates instantly with no restart required."
        ),
        Highlight(
            title = "Every Screen, Date, Toast & Charging Screen Localized",
            summary = "All 5 home layouts, T9/A–Z Drawer, Settings Hub, Spine Icon Store, Live Editor, Mindful Pause, Alert Digest, Widgets, Smart Dome rim labels, dates, toasts, and the lock-screen charging screensaver adapt cleanly to your selected language while keeping your app names and messages untouched."
        ),
        Highlight(
            title = "Spanish Settings Search & Backup Support",
            summary = "Search Settings in Spanish or English (with or without accents — like 'idioma', 'clima', 'fondo', 'iconos', or 'respaldo') and your chosen language is automatically saved in spine_backup.json exports."
        )
    )
}
