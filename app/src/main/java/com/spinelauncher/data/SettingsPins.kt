package com.spinelauncher.data

enum class SettingsPin(val label: String) {
    LAYOUT("Layout"), WEATHER("Weather"), HALO("Living Halo"), DARK("Dark mode"),
    ICONS("Icons"), BADGES("Badges"), LABELS("App labels"), CHARGING("Charging"),
    UPDATES("Updates"), GESTURES("Gestures"), WALLPAPER("Wallpaper"), PRIVACY("Privacy");

    companion object {
        val defaults = listOf(LAYOUT, WEATHER, HALO, DARK)

        fun decode(raw: String?): List<SettingsPin> {
            val valid = raw.orEmpty().split(',').mapNotNull { key -> entries.find { it.name == key } }
            return (valid + defaults).distinct().take(defaults.size)
        }
    }
}

fun List<SettingsPin>.replacePin(slot: Int, pin: SettingsPin): List<SettingsPin> {
    val previous = indexOf(pin)
    return toMutableList().apply {
        if (previous >= 0) this[previous] = this[slot]
        this[slot] = pin
    }
}
