package com.spinelauncher.data

/**
 * Plain-English "What's New" highlights for the current Spine Launcher release,
 * shown right inside Settings -> System & Updates so users immediately see what changed.
 * Replace these items with each new release to keep the changelog clean and focused.
 */
object LatestReleaseNotes {
    const val VERSION_LABEL = "v2.5.14"

    data class Highlight(
        val title: String,
        val summary: String
    )

    val highlights: List<Highlight> = listOf(
        Highlight(
            title = "6 Bespoke Wallpaper-Matched Clocks",
            summary = "Auto-Match pairs a custom architectural clock to your active wallpaper across all 5 home layouts — Molten Split, Aurora Mask, Glass Capsules, Solar Eclipse, Kintsugi Seal, and Brickcraft 3D — or pick any design manually under Settings → Appearance → Clock design."
        ),
        Highlight(
            title = "Holographic Split-Stage T9 Menu + Alert Peek",
            summary = "Your T9 drawer now features a floating Hero Match Card with accent matched-letter highlighting, a live inline notification preview with 1-tap Open/Reply whenever the top app has an unread alert, and a scrollable horizontal circular icon carousel for your next matches."
        ),
        Highlight(
            title = "Wallpaper & Bundle-Matched T9 Themes",
            summary = "Your T9 keypad, hero card, and carousel automatically match your active wallpaper and setup bundle — including 3D studded Brickcraft keycaps, 24k gold-vein Kintsugi Porcelain, Liquid Prism, Volumetric Aurora, Solar Eclipse, and Obsidian Silk — with Default Glass always one tap away under Settings → Appearance → T9 menu design."
        ),
        Highlight(
            title = "Music Pill Live Playback Timer Fix",
            summary = "Fixed an issue where the Music Pill under the clock could tick 0:01–0:02 and reset back to 0:00 on certain devices and players. Live elapsed time now stays rock-solid across MediaSession updates while still respecting seeks, pauses, and track changes."
        )
    )
}
