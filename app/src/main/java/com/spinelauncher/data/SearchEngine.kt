package com.spinelauncher.data

import java.util.Locale
import kotlin.math.abs

/**
 * Pure-Kotlin fuzzy search ranking, safe arithmetic evaluator, and offline unit converter
 * for Spine's universal search.
 */
object SearchEngine {

    data class RankedApp(
        val app: AppEntry,
        val score: Int
    )

    fun filterApps(
        apps: List<AppEntry>,
        query: String,
        launchCounts: Map<String, Int> = emptyMap(),
        hiddenAppIds: Set<String> = emptySet(),
        excludedProfileTypes: Set<AppProfileType> = emptySet()
    ): List<AppEntry> {
        val eligibleApps = if (excludedProfileTypes.isEmpty()) apps
        else apps.filter { it.profileType !in excludedProfileTypes }

        val trimmed = query.trim().lowercase()
        if (trimmed.isEmpty()) {
            return eligibleApps.filter { it.id !in hiddenAppIds }
        }

        return eligibleApps.mapNotNull { app ->
            val labelScore = matchScore(app.label.lowercase(), trimmed)
            val originalScore = if (app.originalLabel != app.label) {
                matchScore(app.originalLabel.lowercase(), trimmed)
            } else 0
            val score = maxOf(labelScore, originalScore)
            val isHidden = app.id in hiddenAppIds
            // Hidden apps stay out of noise unless the user types a strong match (>= 3 chars prefix/exact)
            if (score <= 0 || (isHidden && (trimmed.length < 3 || score < 500))) null
            else RankedApp(app, score + (launchCounts[app.id] ?: 0).coerceAtMost(40))
        }
            .sortedWith(compareByDescending<RankedApp> { it.score }.thenBy { it.app.label.lowercase() })
            .map { it.app }
    }

    internal fun matchScore(target: String, query: String): Int {
        if (query.isEmpty()) return 1
        if (target == query) return 1000
        if (target.startsWith(query)) return 750 - (target.length - query.length)

        val words = target.split(' ', '-', '_', '.')
            .filter { it.isNotEmpty() }
        if (words.any { it.startsWith(query) }) return 550

        val acronym = words.map { it.first() }.joinToString("")
        if (acronym.startsWith(query)) return 520

        val containsIdx = target.indexOf(query)
        if (containsIdx >= 0) return 400 - containsIdx

        var qi = 0
        var consecutiveBonus = 0
        var lastMatch = -2
        for (ti in target.indices) {
            if (qi < query.length && target[ti] == query[qi]) {
                if (ti == lastMatch + 1) consecutiveBonus += 15
                lastMatch = ti
                qi++
            }
        }
        return if (qi == query.length) 200 + consecutiveBonus - target.length else 0
    }

    private fun charToT9Digit(c: Char): Char? = when (c.lowercaseChar()) {
        in 'a'..'c', 'á', 'à', 'ä', 'â', 'ã', 'å', 'ç' -> '2'
        in 'd'..'f', 'é', 'è', 'ë', 'ê' -> '3'
        in 'g'..'i', 'í', 'ì', 'ï', 'î' -> '4'
        in 'j'..'l' -> '5'
        in 'm'..'o', 'ñ', 'ó', 'ò', 'ö', 'ô', 'õ' -> '6'
        in 'p'..'s' -> '7'
        in 't'..'v', 'ú', 'ù', 'ü', 'û' -> '8'
        in 'w'..'z', 'ý', 'ÿ' -> '9'
        in '0'..'9' -> c
        ' ' -> '0'
        else -> null
    }

    internal fun toT9Digits(text: String): String {
        val sb = StringBuilder(text.length)
        for (c in text) {
            charToT9Digit(c)?.let { sb.append(it) }
        }
        return sb.toString()
    }

    internal fun t9Score(target: String, digits: String): Int {
        if (digits.isEmpty()) return 1
        val fullDigits = toT9Digits(target)
        if (fullDigits == digits) return 1000
        if (fullDigits.startsWith(digits)) return 900 - (fullDigits.length - digits.length).coerceAtLeast(0)

        val words = target.split(' ', '-', '_', '.').filter { it.isNotEmpty() }
        if (words.any { toT9Digits(it).startsWith(digits) }) return 700

        val acronymDigits = words.mapNotNull { charToT9Digit(it.first()) }.joinToString("")
        if (acronymDigits.startsWith(digits)) return 600

        val containsIdx = fullDigits.indexOf(digits)
        if (containsIdx >= 0) return 400 - containsIdx

        return 0
    }

    fun filterAppsByT9(
        apps: List<AppEntry>,
        digits: String,
        launchCounts: Map<String, Int> = emptyMap(),
        hiddenAppIds: Set<String> = emptySet(),
        excludedProfileTypes: Set<AppProfileType> = emptySet(),
        t9PinnedApps: Map<String, String> = emptyMap()
    ): List<AppEntry> {
        val eligibleApps = if (excludedProfileTypes.isEmpty()) apps
        else apps.filter { it.profileType !in excludedProfileTypes }

        val cleaned = digits.filter { it in '0'..'9' }
        if (cleaned.isEmpty()) {
            return eligibleApps
                .filter { it.id !in hiddenAppIds }
                .sortedWith(compareByDescending<AppEntry> { launchCounts[it.id] ?: 0 }.thenBy { it.label.lowercase() })
                .take(6)
        }

        val pinnedAppId = t9PinnedApps[cleaned]

        return eligibleApps.mapNotNull { app ->
            val labelScore = t9Score(app.label, cleaned)
            val originalScore = if (app.originalLabel != app.label) t9Score(app.originalLabel, cleaned) else 0
            val score = maxOf(labelScore, originalScore)
            val isHidden = app.id in hiddenAppIds
            val isPinned = pinnedAppId != null && app.id == pinnedAppId
            if (!isPinned && (score <= 0 || (isHidden && (cleaned.length < 3 || score < 600)))) null
            else {
                val pinBoost = if (isPinned) 10_000 else 0
                RankedApp(app, pinBoost + score + (launchCounts[app.id] ?: 0).coerceAtMost(40))
            }
        }
            .sortedWith(compareByDescending<RankedApp> { it.score }.thenBy { it.app.label.lowercase() })
            .map { it.app }
    }

    /**
     * Secret search reveal for hidden Android profiles (QWERTY search):
     * Typing "work", "private", "private space", "clone"/"other", or "profiles"/"hidden"
     * surfaces a clean one-tap reveal banner for matching hidden profiles on the device.
     */
    fun detectSecretProfileReveal(
        query: String,
        hiddenProfiles: Set<AppProfileType>,
        availableProfiles: Set<AppProfileType>
    ): List<AppProfileType> {
        val q = query.trim().lowercase(Locale.US)
        if (q.length < 4) return emptyList()
        val hiddenAvailable = availableProfiles.filter { it != AppProfileType.PERSONAL && it in hiddenProfiles }
        if (hiddenAvailable.isEmpty()) return emptyList()

        val matched = LinkedHashSet<AppProfileType>()
        if (q == "work" || q == "work profile" || q == "work apps") {
            if (AppProfileType.WORK in hiddenAvailable) matched.add(AppProfileType.WORK)
        }
        if (q == "private" || q == "private space" || q == "priv" || q == "vault") {
            if (AppProfileType.PRIVATE in hiddenAvailable) matched.add(AppProfileType.PRIVATE)
        }
        if (q == "other" || q == "clone" || q == "dual" || q == "dual apps") {
            if (AppProfileType.OTHER in hiddenAvailable) matched.add(AppProfileType.OTHER)
        }
        if (q == "profiles" || q == "profile" || q == "hidden" || q == "hidden profiles") {
            matched.addAll(hiddenAvailable)
        }
        return matched.toList()
    }

    /**
     * Secret search reveal for hidden Android profiles in T9 Quick-Dial:
     * 9675 = WORK, 7748 / 7748283 = PRIV / PRIVATE, 25663 / 68437 = CLONE / OTHER, 7763453 = PROFILE.
     */
    fun detectSecretProfileRevealT9(
        digits: String,
        hiddenProfiles: Set<AppProfileType>,
        availableProfiles: Set<AppProfileType>
    ): List<AppProfileType> {
        val cleaned = digits.filter { it in '0'..'9' }
        if (cleaned.length < 4) return emptyList()
        val hiddenAvailable = availableProfiles.filter { it != AppProfileType.PERSONAL && it in hiddenProfiles }
        if (hiddenAvailable.isEmpty()) return emptyList()

        val matched = LinkedHashSet<AppProfileType>()
        if (cleaned == "9675" && AppProfileType.WORK in hiddenAvailable) {
            matched.add(AppProfileType.WORK)
        }
        if ((cleaned == "7748" || cleaned == "7748283") && AppProfileType.PRIVATE in hiddenAvailable) {
            matched.add(AppProfileType.PRIVATE)
        }
        if ((cleaned == "25663" || cleaned == "68437") && AppProfileType.OTHER in hiddenAvailable) {
            matched.add(AppProfileType.OTHER)
        }
        if (cleaned == "7763453" || cleaned == "443336") {
            matched.addAll(hiddenAvailable)
        }
        return matched.toList()
    }

    /**
     * Evaluates basic arithmetic expressions like "24*7", "(120 + 45) / 3", "18.5 * 0.2".
     */
    fun evaluateMath(input: String): String? {
        val raw = input.trim().replace("×", "*").replace("÷", "/")
        if (raw.length < 3) return null
        if (!raw.any { it == '+' || it == '-' || it == '*' || it == '/' }) return null
        if (!raw.all { it.isDigit() || it in "+-*/(). " }) return null

        val value = MathParser(raw).parse() ?: return null
        if (value.isNaN() || value.isInfinite()) return null

        return formatNumber(value)
    }

    private val conversionRegex = Regex(
        """^\s*(-?\d+(?:\.\d+)?)\s*([a-zA-Z°]+)\s+(?:to|in)\s+([a-zA-Z°]+)\s*$"""
    )

    private val lengthToMeters = mapOf(
        "mm" to 0.001, "cm" to 0.01, "m" to 1.0, "meters" to 1.0, "meter" to 1.0,
        "km" to 1000.0, "in" to 0.0254, "inch" to 0.0254, "inches" to 0.0254,
        "ft" to 0.3048, "feet" to 0.3048, "yd" to 0.9144, "mi" to 1609.344, "miles" to 1609.344
    )

    private val weightToGrams = mapOf(
        "mg" to 0.001, "g" to 1.0, "kg" to 1000.0,
        "oz" to 28.3495231, "lb" to 453.59237, "lbs" to 453.59237
    )

    private val volumeToMl = mapOf(
        "ml" to 1.0, "l" to 1000.0, "liter" to 1000.0, "liters" to 1000.0,
        "floz" to 29.5735, "cup" to 236.588, "cups" to 236.588,
        "pt" to 473.176, "qt" to 946.353, "gal" to 3785.41178
    )

    private val dataToBytes = mapOf(
        "b" to 1.0, "kb" to 1024.0, "mb" to 1048576.0,
        "gb" to 1073741824.0, "tb" to 1099511627776.0
    )

    /**
     * Offline instant unit conversions: "72f to c", "10 km to mi", "150 lb to kg", "2.5 gb to mb".
     */
    fun evaluateUnitConversion(input: String): String? {
        val m = conversionRegex.matchEntire(input) ?: return null
        val value = m.groupValues[1].toDoubleOrNull() ?: return null
        val from = m.groupValues[2].lowercase(Locale.US).replace("°", "")
        val to = m.groupValues[3].lowercase(Locale.US).replace("°", "")
        if (from == to) return null

        // Temperature
        val tempResult = convertTemp(value, from, to)
        if (tempResult != null) return tempResult

        // Linear ratio families
        val tables = listOf(lengthToMeters, weightToGrams, volumeToMl, dataToBytes)
        for (table in tables) {
            val fromFactor = table[from]
            val toFactor = table[to]
            if (fromFactor != null && toFactor != null) {
                val out = (value * fromFactor) / toFactor
                val unitOut = displayUnit(to)
                return "${formatNumber(out)} $unitOut"
            }
        }
        return null
    }

    private fun convertTemp(value: Double, from: String, to: String): String? {
        val fNorm = when (from) {
            "f", "fahrenheit" -> "f"
            "c", "celsius" -> "c"
            "k", "kelvin" -> "k"
            else -> return null
        }
        val tNorm = when (to) {
            "f", "fahrenheit" -> "f"
            "c", "celsius" -> "c"
            "k", "kelvin" -> "k"
            else -> return null
        }
        if (fNorm == tNorm) return null
        val celsius = when (fNorm) {
            "c" -> value
            "f" -> (value - 32.0) * 5.0 / 9.0
            else -> value - 273.15
        }
        val out = when (tNorm) {
            "c" -> celsius
            "f" -> (celsius * 9.0 / 5.0) + 32.0
            else -> celsius + 273.15
        }
        val label = when (tNorm) {
            "c" -> "°C"
            "f" -> "°F"
            else -> "K"
        }
        return "${formatNumber(out)} $label"
    }

    private fun displayUnit(unit: String): String = when (unit) {
        "kb", "mb", "gb", "tb" -> unit.uppercase(Locale.US)
        "l", "liter", "liters" -> "L"
        else -> unit
    }

    private fun formatNumber(value: Double): String {
        return if (abs(value - value.toLong()) < 1e-6) {
            value.toLong().toString()
        } else {
            String.format(Locale.US, "%.2f", value).trimEnd('0').trimEnd('.')
        }
    }

    private class MathParser(private val s: String) {
        private var pos = 0

        fun parse(): Double? {
            val result = parseExpr() ?: return null
            skipWhitespace()
            return if (pos == s.length) result else null
        }

        private fun skipWhitespace() {
            while (pos < s.length && s[pos].isWhitespace()) pos++
        }

        private fun parseExpr(): Double? {
            var left = parseTerm() ?: return null
            while (true) {
                skipWhitespace()
                when (peek()) {
                    '+' -> { pos++; left += parseTerm() ?: return null }
                    '-' -> { pos++; left -= parseTerm() ?: return null }
                    else -> return left
                }
            }
        }

        private fun parseTerm(): Double? {
            var left = parseFactor() ?: return null
            while (true) {
                skipWhitespace()
                when (peek()) {
                    '*' -> { pos++; left *= parseFactor() ?: return null }
                    '/' -> {
                        pos++
                        val right = parseFactor() ?: return null
                        if (abs(right) < 1e-12) return null
                        left /= right
                    }
                    else -> return left
                }
            }
        }

        private fun parseFactor(): Double? {
            skipWhitespace()
            return when (peek()) {
                '+' -> { pos++; parseFactor() }
                '-' -> { pos++; parseFactor()?.let { -it } }
                '(' -> {
                    pos++
                    val inside = parseExpr() ?: return null
                    skipWhitespace()
                    if (peek() != ')') return null
                    pos++
                    inside
                }
                else -> parseNumber()
            }
        }

        private fun parseNumber(): Double? {
            skipWhitespace()
            val start = pos
            var hasDot = false
            while (pos < s.length) {
                val c = s[pos]
                if (c.isDigit()) {
                    pos++
                } else if (c == '.' && !hasDot) {
                    hasDot = true
                    pos++
                } else {
                    break
                }
            }
            if (pos == start) return null
            return s.substring(start, pos).toDoubleOrNull()
        }

        private fun peek(): Char? = if (pos < s.length) s[pos] else null
    }
}
