package com.spinelauncher.data

/**
 * Plain-English "What's New" highlights for the current Spine Launcher release,
 * shown right inside Settings -> System -> Updates, Backup & About so users immediately see what changed.
 * Replace these items with each new release to keep the changelog clean and focused.
 */
object LatestReleaseNotes {
    const val VERSION_LABEL = "v2.5.18"

    data class Highlight(
        val title: String,
        val summary: String
    )

    val highlights: List<Highlight> = listOf(
        Highlight(
            title = "Rotary Orbital App Wheel (Continuous Carousel)",
            summary = "Drag clockwise or counterclockwise directly along the app icon arch in Nebula Console, Thumb Arc, and Crescent Bar to smoothly spin through up to 18 apps with crisp haptic detents, horizon fade/scale, and momentum spring snap."
        ),
        Highlight(
            title = "Settings Toggle & Backup Sync",
            summary = "Toggle Rotary Orbital App Wheel on or off anytime under Settings → Home → Home Layout, with full JSON backup and Spanish (Español) support."
        ),
        Highlight(
            title = "Android 16 (API 36) & Privacy Hardening",
            summary = "Upgraded to target Android 16 (API 36), disabled cloud Auto Backup (android:allowBackup=false) so preferences stay strictly on-device, and added a clear in-app disclosure before enabling optional Accessibility gestures."
        )
    )
}
