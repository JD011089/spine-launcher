package com.spinelauncher.data

/**
 * Plain-English "What's New" highlights for the current Spine Launcher release,
 * shown right inside Settings -> System & Updates so users immediately see what changed.
 * Replace these items with each new release to keep the changelog clean and focused.
 */
object LatestReleaseNotes {
    const val VERSION_LABEL = "v2.5.15"

    data class Highlight(
        val title: String,
        val summary: String
    )

    val highlights: List<Highlight> = listOf(
        Highlight(
            title = "4-World Spine Standby + Nightstand Sleep Shield",
            summary = "Turn your charging phone into an interactive 4-world Standby lock screen (Orbital Astrolabe, Vinyl Turntable Deck, 3D Split-Flap + Weather Terrarium, and Holographic Pulse Horizon) with automatic Ambient-Light Sensor OLED Sleep Shield (pure #000000 black + zero-blue-light Circadian Red at 3% brightness), 5-second Tap-to-Peek, 60-second burn-in drift, and an instant live preview under Settings → Charging."
        ),
        Highlight(
            title = "3 New Flagship Day/Night Bundles in the Icon Store",
            summary = "Explore 3 brand-new studio bundles — Spine Botanical Terrarium, Spine Analog Synth Hardware, and Spine Celestial Observatory — each with 85 custom 3D icons in the built-in Icon Store plus matching Day/Night wallpapers, palettes, Living Clocks, and T9 themes."
        ),
        Highlight(
            title = "Living Depth Clocks + Smart Wallpaper Mood Analyzer",
            summary = "All 6 bespoke clocks now feature layered animated worlds behind and in front of the digits (clouds, balloons, embers, aurora veils, orbiting moons, gold petals), and an on-device Wallpaper Mood Analyzer automatically pairs the best Living Clock and T9 theme to any system wallpaper or custom photo."
        ),
        Highlight(
            title = "System-Wide Liquid Crystal Glass & Tactile Polish",
            summary = "Choose Liquid Crystal, Ghost Clear, or Frosted glass across the launcher under Settings → Appearance, enjoy optical specular glass bevels and crisp Android 12+ haptic detents, a high-contrast Liquid Crystal Long-Press Popover (with native shortcuts, unread peek + inline quick reply, and Sub-Tray/Rename/Hide/App Info orbs), and horizontal scrubbing right on the Center Dial for Music and adjustable 5m–60m Focus Timers."
        )
    )
}
