package com.spinelauncher.data

import android.os.UserHandle

typealias ProfileCounts = Map<Pair<UserHandle, String>, Int>

enum class T9Option(val label: String, val detail: String, val default: Boolean = true) {
    PILL("Notification pill", "Tap the alert total to show or hide the app row."),
    ROW("Show row immediately", "Open with alerting apps visible, even if the pill is off.", false),
    KEYS("Light up keys", "Show counts on the next matching digit as you type."),
    PRIORITY("Prioritize alerts", "Move matching apps with notifications up in T9 search.")
}

data class T9Alerts(val apps: List<AppEntry>, val counts: Map<String, Int>) {
    val total = counts.values.sum()
    fun keys(prefix: String): Map<Char, Int> {
        val result = mutableMapOf<Char, Int>()
        for (app in apps) {
            val digits = SearchEngine.toT9Digits(app.label.trim())
            if (!digits.startsWith(prefix)) continue
            val digit = digits.getOrNull(prefix.length) ?: continue
            result[digit] = result.getOrDefault(digit, 0) + counts.getValue(app.id)
        }
        return result
    }

    fun prioritize(
        matches: List<AppEntry>,
        digits: String,
        enabled: Boolean,
        pinnedAppId: String? = null
    ): List<AppEntry> =
        if (!enabled || digits.isEmpty() || apps.isEmpty()) matches
        else matches.sortedWith(
            compareByDescending<AppEntry> { pinnedAppId != null && it.id == pinnedAppId }
                .thenByDescending { it.id in counts && SearchEngine.toT9Digits(it.label.trim()).startsWith(digits) }
        )

    companion object {
        fun resolve(scope: List<AppEntry>, hidden: Set<String>, excluded: Set<AppProfileType>,
                    unread: ProfileCounts): T9Alerts {
            val counts = mutableMapOf<String, Int>()
            val apps = scope.filter { app ->
                app.id !in hidden && app.profileType !in excluded &&
                    unread.getOrDefault(app.userHandle to app.packageName, 0) > 0
            }.distinctBy { it.userHandle to it.packageName }
            apps.forEach { counts[it.id] = unread.getValue(it.userHandle to it.packageName) }
            return T9Alerts(apps, counts)
        }
    }
}
