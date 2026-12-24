package com.spinelauncher.data

/**
 * Curated 1-tap aesthetic presets that transform Spine's theme, icon geometry,
 * color contrast, glass frost, and label density together.
 */
enum class StudioMoodPreset(
    val title: String,
    val subtitle: String,
    val themeMode: ThemeMode,
    val iconShapeStyle: IconShapeStyle,
    val iconColorStyle: IconColorStyle,
    val glassStrength: Float,
    val showAppLabels: Boolean,
    val wallpaperVignette: Boolean
) {
    OBSIDIAN_FROST(
        title = "Obsidian Frost",
        subtitle = "Dark · Leaf · Stained Glass",
        themeMode = ThemeMode.DARK,
        iconShapeStyle = IconShapeStyle.SCULPTED_LEAF,
        iconColorStyle = IconColorStyle.STAINED_GLASS,
        glassStrength = 0.68f,
        showAppLabels = true,
        wallpaperVignette = true
    ),
    ALABASTER_MINIMAL(
        title = "Alabaster Minimal",
        subtitle = "Light · Squircle · Jewel Rim",
        themeMode = ThemeMode.LIGHT,
        iconShapeStyle = IconShapeStyle.SQUIRCLE,
        iconColorStyle = IconColorStyle.JEWEL_RIM,
        glassStrength = 0.76f,
        showAppLabels = true,
        wallpaperVignette = true
    ),
    JEWEL_EDITORIAL(
        title = "Jewel Editorial",
        subtitle = "Dark · Chamfer · Vivid Duotone",
        themeMode = ThemeMode.DARK,
        iconShapeStyle = IconShapeStyle.CHAMFERED,
        iconColorStyle = IconColorStyle.VIVID_DUOTONE,
        glassStrength = 0.60f,
        showAppLabels = true,
        wallpaperVignette = true
    ),
    MONOCHROME_PURE(
        title = "Monochrome Pure",
        subtitle = "Dark · Soft Hex · Pure Glass",
        themeMode = ThemeMode.DARK,
        iconShapeStyle = IconShapeStyle.SOFT_HEX,
        iconColorStyle = IconColorStyle.MONOCHROME,
        glassStrength = 0.52f,
        showAppLabels = false,
        wallpaperVignette = true
    )
}
