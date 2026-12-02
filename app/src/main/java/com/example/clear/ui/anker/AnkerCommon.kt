package com.example.clear.ui.anker

import com.example.clear.tr

/** Die vier Inhaltstypen von Mein Anker. */
enum class AnkerType(val id: String, private val titleDe: String, private val titleEn: String) {
    Quotes("quotes", "Zitate und Gedanken", "Quotes and thoughts"),
    Images("images", "Meine Bilder", "My images"),
    Music("music", "Meine Musik", "My music"),
    Letters("letters", "Briefe an mich selbst", "Letters to myself");

    val title: String get() = tr(titleDe, titleEn)

    companion object {
        fun fromId(id: String?): AnkerType? = entries.firstOrNull { it.id == id }
    }
}
