package com.spinelauncher.data

import android.content.Context
import java.util.Locale

/**
 * Lightweight, zero-bloat localization engine for Spine Launcher.
 * Loads curated translations from assets/i18n/es.json once and handles both
 * exact UI strings and interpolated dynamic templates, while preserving user
 * app names, contacts, and notification bodies untouched.
 */
object SpineI18n {

    @Volatile
    var currentIsSpanish: Boolean = false
        private set

    @Volatile
    private var esMap: Map<String, String> = emptyMap()

    @Volatile
    private var esUpperMap: Map<String, String> = emptyMap()

    @Volatile
    private var initialized: Boolean = false

    fun init(context: Context) {
        if (initialized) return
        synchronized(this) {
            if (initialized) return
            val json = runCatching {
                context.assets.open("i18n/es.json").bufferedReader(Charsets.UTF_8).use { it.readText() }
            }.getOrNull()
            if (!json.isNullOrBlank()) {
                loadSpanishJson(json)
            }
            initialized = true
        }
    }

    internal fun loadSpanishJson(jsonText: String) {
        val parsed = parseFlatStringMap(jsonText)
        esMap = parsed
        val upper = HashMap<String, String>(parsed.size)
        for ((k, v) in parsed) {
            if (k.length <= 40) {
                upper.putIfAbsent(k.uppercase(Locale.US), v.uppercase(Locale("es")))
            }
        }
        esUpperMap = upper
    }

    fun resolveIsSpanish(language: AppLanguage, systemLocale: Locale = Locale.getDefault()): Boolean =
        when (language) {
            AppLanguage.ENGLISH -> false
            AppLanguage.SPANISH -> true
            AppLanguage.SYSTEM -> systemLocale.language.equals("es", ignoreCase = true)
        }

    fun setActiveLanguage(language: AppLanguage, systemLocale: Locale = Locale.getDefault()): Boolean {
        val es = resolveIsSpanish(language, systemLocale)
        currentIsSpanish = es
        return es
    }

    fun activeLocale(isSpanish: Boolean = currentIsSpanish): Locale =
        if (isSpanish) Locale("es") else Locale.US

    fun t(text: String, isSpanish: Boolean = currentIsSpanish): String {
        if (!isSpanish || text.isBlank()) return text
        esMap[text]?.let { return it }

        // Handle trimmed match preserving outer whitespace
        val trimmed = text.trim()
        if (trimmed.length != text.length) {
            esMap[trimmed]?.let { translated ->
                val lead = text.substring(0, text.indexOf(trimmed))
                val tail = text.substring(text.indexOf(trimmed) + trimmed.length)
                return "$lead$translated$tail"
            }
        }

        // Handle ALL-CAPS variants of known terms (e.g., "CLEAR", "PARTLY CLOUDY", "DAILY")
        if (text.length <= 40 && text == text.uppercase(Locale.US) && text.any { it in 'A'..'Z' }) {
            esUpperMap[text]?.let { return it }
        }

        return translateDynamicEs(text)
    }

    private val RE_DOWNLOADING = Regex("""^Downloading (\d+)%…$""")
    private val RE_DOWNLOADING_GH = Regex("""^Downloading from GitHub… (\d+)%$""")
    private val RE_UPDATE_V = Regex("""^Update v(.+)$""")
    private val RE_PHONE_PCT = Regex("""^PHONE (\d+)%$""")
    private val RE_STEPS_PCT = Regex("""^STEPS (\d+)%$""")
    private val RE_STEPS_COUNT = Regex("""^([\d,]+) Steps$""")
    private val RE_PCT_OF_GOAL = Regex("""^(\d+)% of ([\d,]+)$""")
    private val RE_HL_SPACE = Regex("""^H (\S+)°\s+L (\S+)°$""")
    private val RE_LOC_HL = Regex("""^(.+) • H:(\S+)° L:(\S+)°$""")
    private val RE_DATE_TEMP_COND = Regex("""^(.+) • (-?\d+°) (.+)$""")
    private val RE_TEMP_COND = Regex("""^(-?\d+°[FC]?) (.+)$""")
    private val RE_DECK_UPPER = Regex("""^(.+) DECK$""")
    private val RE_ACTIVE_ALERTS = Regex("""^(\d+) active  •  Inline reply ready$""")
    private val RE_REPLIED = Regex("""^✓ Replied: "(.+)"$""")
    private val RE_CONTINUE_TO = Regex("""^Continue to (.+)$""")
    private val RE_OPENING_APP = Regex("""^Opening (.+)$""")
    private val RE_WAIT_SEC = Regex("""^Wait (\d+)s to continue\.\.\.$""")
    private val RE_OPENED_MINS = Regex("""^Opened (\d+)× today  •  (.+)$""")
    private val RE_OPENED_SPINE = Regex("""^Opened (\d+)× today via Spine$""")
    private val RE_IN_MINS = Regex("""^in (\d+)m$""")
    private val RE_DOT_IN_MINS = Regex("""^ · in (\d+)m$""")
    private val RE_OPEN_APP = Regex("""^Open (.+)$""")
    private val RE_RENAME_DECK = Regex("""^Rename (.+) Deck$""")
    private val RE_RENAME_APP = Regex("""^Rename (.+)$""")
    private val RE_ADDED_DECK = Regex("""^Added to (.+) ✓$""")
    private val RE_REMOVED_DECK = Regex("""^Removed from (.+)$""")
    private val RE_DECK_FULL = Regex("""^(.+) is full \((\d+)/(\d+)\) — edit in Settings$""")
    private val RE_APPLIED_BUNDLE = Regex("""^Applied (.+) Bundle \(Icons \+ Auto Day/Night Wallpaper\)$""")
    private val RE_APPLIED_ICONS = Regex("""^Applied (.+) icons$""")
    private val RE_APPLIED_WP_AUTO = Regex("""^Applied (.+) \(Auto Day/Night\)$""")
    private val RE_APPLIED_WP_TO = Regex("""^Applied (.+) to (.+) ✓$""")
    private val RE_APPLIED_GENERIC = Regex("""^Applied (.+)$""")
    private val RE_DAY_WP_SET = Regex("""^Day wallpaper set to (.+) ✓$""")
    private val RE_NIGHT_WP_SET = Regex("""^Night wallpaper set to (.+) ✓$""")
    private val RE_MUSIC_APP_SET = Regex("""^Music app set to (.+) ✓$""")
    private val RE_WEATHER_APP_SET = Regex("""^Weather app set to (.+) ✓$""")
    private val RE_WIDGET_ADDED = Regex("""^(.+) widget added ✓$""")
    private val RE_UP_TO_DATE_V = Regex("""^Spine v(.+) is up to date ✓$""")
    private val RE_UPDATE_AVAIL_GH = Regex("""^Update (.+) available on GitHub!$""")
    private val RE_UPDATE_CHECK_FAILED = Regex("""^Update check failed: (.+)$""")
    private val RE_UNABLE_DOWNLOAD = Regex("""^Unable to download (.+)$""")
    private val RE_PACK_DL_HTTP = Regex("""^Pack download failed \(HTTP (\d+)\)$""")
    private val RE_ICONS_META = Regex("""^(\d+) icons • (.+) • (.+)$""")
    private val RE_ICONS_V = Regex("""^(\d+) icons • v(.+)$""")
    private val RE_ICONS_ONLY = Regex("""^(\d+) icons$""")
    private val RE_HANDCRAFTED = Regex("""^(\d+) handcrafted icons$""")
    private val RE_CURATED_PACKS = Regex("""^(\d+) curated packs • verified before install$""")
    private val RE_OFFICIAL_PACKS = Regex("""^(\d+) official packs \+ Day/Night wallpaper bundles$""")
    private val RE_BUNDLE_TITLE = Regex("""^(.+) Bundle$""")
    private val RE_FILTER_COUNT = Regex("""^(All Packs|Installed|Official) \((\d+)\)$""")
    private val RE_ENABLED_COUNT = Regex("""^(\d+) enabled$""")
    private val RE_HIDDEN_MINDFUL = Regex("""^(\d+) hidden · (\d+) mindful$""")
    private val RE_HIDDEN_APPS_N = Regex("""^Hidden Apps \((\d+)\)$""")
    private val RE_MANAGE_HIDDEN_N = Regex("""^Manage Hidden Apps \((\d+)\)$""")
    private val RE_MINDFUL_N = Regex("""^Mindful Pause \((\d+)\)$""")
    private val RE_MINDFUL_BREATHE_N = Regex("""^Mindful "Breathe Pause" Apps \((\d+)\)$""")
    private val RE_ANCHORS_N = Regex("""^Pinned Anchors \((\d+)/2\)$""")
    private val RE_ANCHORS_SLOTS_N = Regex("""^Pinned Anchor Slots \((\d+)/2 locked across decks\)$""")
    private val RE_ICONS_CLOCK_SUMMARY = Regex("""^Icons (\d+) dp · Clock (\d+) sp$""")
    private val RE_CHECK_FAILED = Regex("""^Check failed: (.+)$""")
    private val RE_CHECKED_AT = Regex("""^Checked (.+)$""")
    private val RE_UP_TO_DATE_CHECKED = Regex("""^Up to date ✓  •  (.+)$""")
    private val RE_DOWNLOAD_UPDATE_TAG = Regex("""^Download update (.+)$""")
    private val RE_NEW_VERSION_TAG = Regex("""^New version (.+) available!$""")
    private val RE_PREF_MUSIC = Regex("""^Preferred Music App: (.+)$""")
    private val RE_PREF_WEATHER = Regex("""^Preferred Weather App: (.+)$""")
    private val RE_SUB_TRAY_FOR = Regex("""^Sub-Tray: (.+)$""")
    private val RE_PICK_SUB_APPS = Regex("""^Pick up to 3 sub-apps for (.+)$""")
    private val RE_EDIT_DECK_COUNT = Regex("""^Edit (.+) \((\d+)/(\d+)\)$""")
    private val RE_UP_TO_DECK_CAP = Regex("""^Up to (\d+) apps\. Reorder with ↑↓, or search below to add\.$""")
    private val RE_THUMB_ARC_BTNS = Regex("""^Thumb Arc displays up to 4 circular buttons flanking the dome \(2 left, 2 right\)\. Currently (\d+) enabled\.$""")
    private val RE_CONNECTED_TRACKING = Regex("""^Connected ✓ • Tracking (\d+) active notifications? across (\d+) apps?$""")
    private val RE_NO_APPS_IN = Regex("""^No apps in (.+)$""")
    private val RE_NO_APPS_MATCH = Regex("""^No apps matching "(.+)"$""")
    private val RE_NO_APPS_MATCH_DOT = Regex("""^No apps match "(.+)"\.$""")
    private val RE_SEARCH_WEB = Regex("""^Search web for "(.+)"$""")
    private val RE_PROFILE_PAUSED = Regex("""^(.+) Profile is Paused$""")
    private val RE_OPEN_HIDDEN_PROFILE = Regex("""^Open Hidden (.+) Profile$""")
    private val RE_RESUME_PROFILE = Regex("""^Resume (.+) Profile$""")
    private val RE_PAUSE_PROFILE = Regex("""^Pause (.+) Profile$""")
    private val RE_PROFILE_APPS_REHIDE = Regex("""^(\d+) apps · Re-hides when drawer closes$""")
    private val RE_UNREAD_HERO = Regex("""^(\d+) Unread$""")
    private val RE_ALERTS_COUNT = Regex("""^(\d+) alerts$""")
    private val RE_SWAP_WITH = Regex("""^Swap with (\d+)$""")
    private val RE_CATEGORY_SUB = Regex("""^(.+) · (.+)$""")

    private fun translateDynamicEs(text: String): String {
        RE_DOWNLOADING.matchEntire(text)?.let { return "Descargando ${it.groupValues[1]}%…" }
        RE_DOWNLOADING_GH.matchEntire(text)?.let { return "Descargando desde GitHub… ${it.groupValues[1]}%" }
        RE_UPDATE_V.matchEntire(text)?.let { return "Actualizar v${it.groupValues[1]}" }
        RE_PHONE_PCT.matchEntire(text)?.let { return "TELÉFONO ${it.groupValues[1]}%" }
        RE_STEPS_PCT.matchEntire(text)?.let { return "PASOS ${it.groupValues[1]}%" }
        RE_STEPS_COUNT.matchEntire(text)?.let { return "${it.groupValues[1]} pasos" }
        RE_PCT_OF_GOAL.matchEntire(text)?.let { return "${it.groupValues[1]}% de ${it.groupValues[2]}" }
        RE_HL_SPACE.matchEntire(text)?.let { return "Máx ${it.groupValues[1]}°   Mín ${it.groupValues[2]}°" }
        RE_LOC_HL.matchEntire(text)?.let { return "${it.groupValues[1]} • Máx:${it.groupValues[2]}° Mín:${it.groupValues[3]}°" }
        RE_DATE_TEMP_COND.matchEntire(text)?.let {
            val cond = esMap[it.groupValues[3]] ?: esUpperMap[it.groupValues[3].uppercase(Locale.US)] ?: it.groupValues[3]
            return "${it.groupValues[1]} • ${it.groupValues[2]} $cond"
        }
        RE_TEMP_COND.matchEntire(text)?.let {
            val cond = esMap[it.groupValues[2]] ?: esUpperMap[it.groupValues[2].uppercase(Locale.US)] ?: it.groupValues[2]
            return "${it.groupValues[1]} $cond"
        }
        RE_DECK_UPPER.matchEntire(text)?.let {
            val deck = esUpperMap[it.groupValues[1]] ?: it.groupValues[1]
            return "PANEL $deck"
        }
        RE_ACTIVE_ALERTS.matchEntire(text)?.let { return "${it.groupValues[1]} activas  •  Respuesta rápida lista" }
        RE_REPLIED.matchEntire(text)?.let { return "✓ Respondido: \"${it.groupValues[1]}\"" }
        RE_CONTINUE_TO.matchEntire(text)?.let { return "Continuar a ${it.groupValues[1]}" }
        RE_OPENING_APP.matchEntire(text)?.let { return "Abriendo ${it.groupValues[1]}" }
        RE_WAIT_SEC.matchEntire(text)?.let { return "Espera ${it.groupValues[1]}s para continuar..." }
        RE_OPENED_MINS.matchEntire(text)?.let { return "Abierta ${it.groupValues[1]}× hoy  •  ${it.groupValues[2]}" }
        RE_OPENED_SPINE.matchEntire(text)?.let { return "Abierta ${it.groupValues[1]}× hoy con Spine" }
        RE_IN_MINS.matchEntire(text)?.let { return "en ${it.groupValues[1]}m" }
        RE_DOT_IN_MINS.matchEntire(text)?.let { return " · en ${it.groupValues[1]}m" }
        RE_OPEN_APP.matchEntire(text)?.let { return "Abrir ${it.groupValues[1]}" }
        RE_RENAME_DECK.matchEntire(text)?.let { return "Renombrar panel ${t(it.groupValues[1], true)}" }
        RE_RENAME_APP.matchEntire(text)?.let { return "Renombrar ${it.groupValues[1]}" }
        RE_ADDED_DECK.matchEntire(text)?.let { return "Añadido a ${t(it.groupValues[1], true)} ✓" }
        RE_REMOVED_DECK.matchEntire(text)?.let { return "Quitado de ${t(it.groupValues[1], true)}" }
        RE_DECK_FULL.matchEntire(text)?.let { return "${t(it.groupValues[1], true)} está lleno (${it.groupValues[2]}/${it.groupValues[3]}) — edita en Ajustes" }
        RE_APPLIED_BUNDLE.matchEntire(text)?.let { return "Paquete ${it.groupValues[1]} aplicado (Iconos + Fondo Día/Noche)" }
        RE_APPLIED_ICONS.matchEntire(text)?.let { return "Iconos de ${it.groupValues[1]} aplicados" }
        RE_APPLIED_WP_AUTO.matchEntire(text)?.let { return "${t(it.groupValues[1], true)} aplicado (Día/Noche automático)" }
        RE_APPLIED_WP_TO.matchEntire(text)?.let { return "${t(it.groupValues[1], true)} aplicado en ${t(it.groupValues[2], true)} ✓" }
        RE_APPLIED_GENERIC.matchEntire(text)?.let { return "${t(it.groupValues[1], true)} aplicado" }
        RE_DAY_WP_SET.matchEntire(text)?.let { return "Fondo de Día: ${t(it.groupValues[1], true)} ✓" }
        RE_NIGHT_WP_SET.matchEntire(text)?.let { return "Fondo de Noche: ${t(it.groupValues[1], true)} ✓" }
        RE_MUSIC_APP_SET.matchEntire(text)?.let { return "App de música: ${it.groupValues[1]} ✓" }
        RE_WEATHER_APP_SET.matchEntire(text)?.let { return "App del clima: ${it.groupValues[1]} ✓" }
        RE_WIDGET_ADDED.matchEntire(text)?.let { return "Widget ${t(it.groupValues[1], true)} añadido ✓" }
        RE_UP_TO_DATE_V.matchEntire(text)?.let { return "Spine v${it.groupValues[1]} está actualizado ✓" }
        RE_UPDATE_AVAIL_GH.matchEntire(text)?.let { return "¡Actualización ${it.groupValues[1]} disponible en GitHub!" }
        RE_UPDATE_CHECK_FAILED.matchEntire(text)?.let { return "Error al comprobar actualizaciones: ${it.groupValues[1]}" }
        RE_UNABLE_DOWNLOAD.matchEntire(text)?.let { return "No se pudo descargar ${it.groupValues[1]}" }
        RE_PACK_DL_HTTP.matchEntire(text)?.let { return "Error al descargar paquete (HTTP ${it.groupValues[1]})" }
        RE_ICONS_META.matchEntire(text)?.let { return "${it.groupValues[1]} iconos • ${it.groupValues[2]} • ${it.groupValues[3]}" }
        RE_ICONS_V.matchEntire(text)?.let { return "${it.groupValues[1]} iconos • v${it.groupValues[2]}" }
        RE_ICONS_ONLY.matchEntire(text)?.let { return "${it.groupValues[1]} iconos" }
        RE_HANDCRAFTED.matchEntire(text)?.let { return "${it.groupValues[1]} iconos artesanales" }
        RE_CURATED_PACKS.matchEntire(text)?.let { return "${it.groupValues[1]} paquetes curados • verificados antes de instalar" }
        RE_OFFICIAL_PACKS.matchEntire(text)?.let { return "${it.groupValues[1]} paquetes oficiales + fondos Día/Noche" }
        RE_BUNDLE_TITLE.matchEntire(text)?.let { return "Paquete ${t(it.groupValues[1], true)}" }
        RE_FILTER_COUNT.matchEntire(text)?.let { return "${t(it.groupValues[1], true)} (${it.groupValues[2]})" }
        RE_ENABLED_COUNT.matchEntire(text)?.let { return "${it.groupValues[1]} activados" }
        RE_HIDDEN_MINDFUL.matchEntire(text)?.let { return "${it.groupValues[1]} ocultas · ${it.groupValues[2]} conscientes" }
        RE_HIDDEN_APPS_N.matchEntire(text)?.let { return "Apps ocultas (${it.groupValues[1]})" }
        RE_MANAGE_HIDDEN_N.matchEntire(text)?.let { return "Gestionar apps ocultas (${it.groupValues[1]})" }
        RE_MINDFUL_N.matchEntire(text)?.let { return "Pausa consciente (${it.groupValues[1]})" }
        RE_MINDFUL_BREATHE_N.matchEntire(text)?.let { return "Apps con Pausa Consciente (${it.groupValues[1]})" }
        RE_ANCHORS_N.matchEntire(text)?.let { return "Anclajes fijos (${it.groupValues[1]}/2)" }
        RE_ANCHORS_SLOTS_N.matchEntire(text)?.let { return "Espacios fijos (${it.groupValues[1]}/2 en todos los paneles)" }
        RE_ICONS_CLOCK_SUMMARY.matchEntire(text)?.let { return "Iconos ${it.groupValues[1]} dp · Reloj ${it.groupValues[2]} sp" }
        RE_CHECK_FAILED.matchEntire(text)?.let { return "Error al comprobar: ${it.groupValues[1]}" }
        RE_CHECKED_AT.matchEntire(text)?.let { return "Comprobado ${it.groupValues[1]}" }
        RE_UP_TO_DATE_CHECKED.matchEntire(text)?.let { return "Actualizado ✓  •  ${t(it.groupValues[1], true)}" }
        RE_DOWNLOAD_UPDATE_TAG.matchEntire(text)?.let { return "Descargar actualización ${it.groupValues[1]}" }
        RE_NEW_VERSION_TAG.matchEntire(text)?.let { return "¡Nueva versión ${it.groupValues[1]} disponible!" }
        RE_PREF_MUSIC.matchEntire(text)?.let { return "App de música preferida: ${t(it.groupValues[1], true)}" }
        RE_PREF_WEATHER.matchEntire(text)?.let { return "App del clima preferida: ${t(it.groupValues[1], true)}" }
        RE_SUB_TRAY_FOR.matchEntire(text)?.let { return "Subbandeja: ${it.groupValues[1]}" }
        RE_PICK_SUB_APPS.matchEntire(text)?.let { return "Elige hasta 3 sub-apps para ${it.groupValues[1]}" }
        RE_EDIT_DECK_COUNT.matchEntire(text)?.let { return "Editar ${t(it.groupValues[1], true)} (${it.groupValues[2]}/${it.groupValues[3]})" }
        RE_UP_TO_DECK_CAP.matchEntire(text)?.let { return "Hasta ${it.groupValues[1]} apps. Reordena con ↑↓ o busca abajo para añadir." }
        RE_THUMB_ARC_BTNS.matchEntire(text)?.let { return "Arco Pulgar muestra hasta 4 botones circulares junto al domo (2 izq., 2 der.). Actualmente ${it.groupValues[1]} activados." }
        RE_CONNECTED_TRACKING.matchEntire(text)?.let { return "Conectado ✓ • Siguiendo ${it.groupValues[1]} notificaciones en ${it.groupValues[2]} apps" }
        RE_NO_APPS_IN.matchEntire(text)?.let { return "Sin apps en ${t(it.groupValues[1], true)}" }
        RE_NO_APPS_MATCH.matchEntire(text)?.let { return "Sin apps para \"${it.groupValues[1]}\"" }
        RE_NO_APPS_MATCH_DOT.matchEntire(text)?.let { return "Sin apps para \"${it.groupValues[1]}\"." }
        RE_SEARCH_WEB.matchEntire(text)?.let { return "Buscar en la web \"${it.groupValues[1]}\"" }
        RE_PROFILE_PAUSED.matchEntire(text)?.let { return "Perfil ${t(it.groupValues[1], true)} en pausa" }
        RE_OPEN_HIDDEN_PROFILE.matchEntire(text)?.let { return "Abrir perfil ${t(it.groupValues[1], true)} oculto" }
        RE_RESUME_PROFILE.matchEntire(text)?.let { return "Reanudar perfil ${t(it.groupValues[1], true)}" }
        RE_PAUSE_PROFILE.matchEntire(text)?.let { return "Pausar perfil ${t(it.groupValues[1], true)}" }
        RE_PROFILE_APPS_REHIDE.matchEntire(text)?.let { return "${it.groupValues[1]} apps · Se oculta al cerrar el cajón" }
        RE_UNREAD_HERO.matchEntire(text)?.let { return "${it.groupValues[1]} sin leer" }
        RE_ALERTS_COUNT.matchEntire(text)?.let { return "${it.groupValues[1]} alertas" }
        RE_SWAP_WITH.matchEntire(text)?.let { return "Intercambiar con ${it.groupValues[1]}" }
        RE_CATEGORY_SUB.matchEntire(text)?.let {
            val a = esMap[it.groupValues[1]]
            val b = esMap[it.groupValues[2]]
            if (a != null || b != null) return "${a ?: it.groupValues[1]} · ${b ?: it.groupValues[2]}"
        }
        return text
    }

    internal fun parseFlatStringMap(s: String): Map<String, String> {
        val out = HashMap<String, String>(1024)
        var i = 0
        fun skipWs() { while (i < s.length && s[i] <= ' ') i++ }
        fun readStr(): String {
            i++ // opening '"'
            val sb = StringBuilder()
            while (i < s.length) {
                val c = s[i++]
                if (c == '"') break
                if (c == '\\' && i < s.length) {
                    when (val esc = s[i++]) {
                        '"', '\\', '/' -> sb.append(esc)
                        'b' -> sb.append('\b')
                        'f' -> sb.append('\u000C')
                        'n' -> sb.append('\n')
                        'r' -> sb.append('\r')
                        't' -> sb.append('\t')
                        'u' -> if (i + 4 <= s.length) {
                            sb.append(s.substring(i, i + 4).toInt(16).toChar())
                            i += 4
                        }
                        else -> sb.append(esc)
                    }
                } else {
                    sb.append(c)
                }
            }
            return sb.toString()
        }
        skipWs()
        if (i >= s.length || s[i] != '{') return out
        i++
        while (i < s.length) {
            skipWs()
            if (i >= s.length || s[i] == '}') break
            if (s[i] != '"') { i++; continue }
            val key = readStr()
            skipWs()
            if (i < s.length && s[i] == ':') i++
            skipWs()
            if (i < s.length && s[i] == '"') {
                val value = readStr()
                out[key] = value
            }
            skipWs()
            if (i < s.length && s[i] == ',') i++
        }
        return out
    }
}
