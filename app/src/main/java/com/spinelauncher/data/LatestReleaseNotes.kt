package com.spinelauncher.data

/**
 * Plain-English "What's New" highlights for the current Spine Launcher release,
 * shown right inside Settings -> System & Updates so users immediately see what changed.
 * Replace these items with each new release to keep the changelog clean and focused.
 */
object LatestReleaseNotes {
    const val VERSION_LABEL = "v2.5.5"

    data class Highlight(
        val title: String,
        val summary: String
    )

    val highlights: List<Highlight> = listOf(
        Highlight(
            title = "2 New Home Layouts: Nebula Console & Crescent Bar",
            summary = "Switch between 5 layouts in Settings → Home & Decks: try Nebula Console (full-bleed sculpted frosted wave console, 3D crystal Smart Dome & recessed shoulder bays) or Crescent Bar (compact single-arc floating glass crescent with a glowing Spine emblem orb)."
        ),
        Highlight(
            title = "Glass Keycap T9 Quick-Dial Drawer",
            summary = "Redesigned the T9 Drawer with translucent frosted glass keycaps that glow emerald as you dial, a 3D cascading perspective result deck with inline quick-action pills, glowing emerald Call/Text contact cards, and a clean bottom T9 · A–Z · Search switcher."
        ),
        Highlight(
            title = "Modular Smart Dome, Dual-Arc Halo & Devices Carousel",
            summary = "Added a Devices & Steps face with a Split Dual-Arc Halo (Phone % + Bluetooth accessory/Steps %), left/right arrows inside Devices to flip through each connected Bluetooth accessory, daily steps goal, and phone power, plus full album-art Play/Pause/Skip controls and a 1-tap Focus Timer Reset."
        ),
        Highlight(
            title = "Living Ambient Pill, Radial Edge Wheel & Share Setup QR",
            summary = "See live Now Playing audio, running timers, or upcoming events in a frosted top pill; swipe inward from the screen edge for a 5-tool Radial Edge Wheel (Flashlight, Screenshot, Voice Note, Do Not Disturb, QR/Setup); and share or import Spine themes with a scannable QR Setup Card."
        ),
        Highlight(
            title = "3 New Studio Wallpapers & Visual QA Polish",
            summary = "Added high-resolution Obsidian Peaks, Nebula Aurora, and Emerald Glass wallpapers (in both Dark & Light editions) with automatic system wallpaper sync, plus crisp outside-rim notification badges across all 5 layouts."
        )
    )
}
