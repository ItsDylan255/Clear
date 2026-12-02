package com.example.clear.data

import android.content.Context
import android.content.SharedPreferences
import com.example.clear.tr
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Die Bereiche der Anker-Startseite. Die id wird gespeichert und darf sich nicht aendern. */
enum class AnkerSection(val id: String, private val labelDe: String, private val labelEn: String) {
    Music("music", "Musik", "Music"),
    Images("images", "Bilder", "Images"),
    Quotes("quotes", "Zitate", "Quotes"),
    Letters("letters", "Briefe", "Letters"),
    Successes("successes", "Erfolge", "Successes"),
    GoodThings("good_things", "Gute Dinge", "Good things");

    val label: String get() = tr(labelDe, labelEn)
}

/** Ein Bereich mit seiner Sichtbarkeit. */
data class AnkerSectionSetting(val section: AnkerSection, val visible: Boolean)

/**
 * Merkt sich Reihenfolge und Sichtbarkeit der Bereiche auf der Anker-Startseite.
 * Gespeichert als "music:1,images:1,..." (kleine Einstellung, keine Datenbank noetig).
 */
object AnkerPreferences {
    private const val FILE = "clear_prefs"
    private const val KEY = "anker_sections"

    private var prefs: SharedPreferences? = null

    private val defaults: List<AnkerSectionSetting> =
        AnkerSection.entries.map { AnkerSectionSetting(it, visible = true) }

    private val _sections = MutableStateFlow(defaults)
    val sections: StateFlow<List<AnkerSectionSetting>> = _sections.asStateFlow()

    /** Einmal beim App-Start aufrufen. */
    fun init(context: Context) {
        if (prefs != null) return
        val p = context.applicationContext.getSharedPreferences(FILE, Context.MODE_PRIVATE)
        prefs = p
        _sections.value = parse(p.getString(KEY, null))
    }

    fun setVisible(section: AnkerSection, visible: Boolean) {
        save(_sections.value.map { if (it.section == section) it.copy(visible = visible) else it })
    }

    /** Verschiebt einen Bereich um [delta] Plaetze (-1 = nach oben, +1 = nach unten). */
    fun move(section: AnkerSection, delta: Int) {
        val list = _sections.value.toMutableList()
        val from = list.indexOfFirst { it.section == section }
        val to = from + delta
        if (from < 0 || to !in list.indices) return
        list.add(to, list.removeAt(from))
        save(list)
    }

    fun reset() {
        prefs?.edit()?.remove(KEY)?.apply()
        _sections.value = defaults
    }

    private fun save(list: List<AnkerSectionSetting>) {
        _sections.value = list
        prefs?.edit()?.putString(
            KEY, list.joinToString(",") { "${it.section.id}:${if (it.visible) 1 else 0}" }
        )?.apply()
    }

    /** Liest die gespeicherte Liste. Unbekannte Eintraege fallen weg, neue Bereiche kommen ans Ende. */
    private fun parse(stored: String?): List<AnkerSectionSetting> {
        if (stored.isNullOrBlank()) return defaults
        val parsed = stored.split(',').mapNotNull { part ->
            val id = part.substringBefore(':')
            val section = AnkerSection.entries.firstOrNull { it.id == id } ?: return@mapNotNull null
            AnkerSectionSetting(section, part.substringAfter(':', "1") != "0")
        }.distinctBy { it.section }
        val missing = AnkerSection.entries
            .filter { s -> parsed.none { it.section == s } }
            .map { AnkerSectionSetting(it, visible = true) }
        return parsed + missing
    }
}
