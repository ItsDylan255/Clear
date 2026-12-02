package com.example.clear.ui.anker

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.clear.data.AnchorImage
import com.example.clear.data.AnkerPreferences
import com.example.clear.data.AnkerSection
import com.example.clear.data.ClearDatabase
import com.example.clear.data.EveningEntry
import com.example.clear.data.EveningType
import com.example.clear.data.Letter
import com.example.clear.data.MusicTrack
import com.example.clear.data.Quote
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

/** Persoenliche Inhalte des Ankers. */
data class AnkerContent(
    val quotes: List<Quote> = emptyList(),
    val images: List<AnchorImage> = emptyList(),
    val tracks: List<MusicTrack> = emptyList(),
    val letters: List<Letter> = emptyList(),
    val successes: List<EveningEntry> = emptyList(),
    val goodThings: List<EveningEntry> = emptyList()
)

/** Inhalte und die eingeschalteten Bereiche in der gewaehlten Reihenfolge. */
data class AnkerOverviewState(
    val content: AnkerContent,
    val sections: List<AnkerSection>
) {
    /** Eingeschaltete Bereiche, die auch Inhalte haben. */
    val filledSections: List<AnkerSection>
        get() = sections.filter { section ->
            when (section) {
                AnkerSection.Music -> content.tracks.isNotEmpty()
                AnkerSection.Images -> content.images.isNotEmpty()
                AnkerSection.Quotes -> content.quotes.isNotEmpty()
                AnkerSection.Letters -> content.letters.isNotEmpty()
                AnkerSection.Successes -> content.successes.isNotEmpty()
                AnkerSection.GoodThings -> content.goodThings.isNotEmpty()
            }
        }
}

/**
 * Ein allgemeiner Anker: alle Zitate, Bilder, Musik und Briefe (gemischt) sowie Erfolge und
 * gute Dinge aus dem Abend-Archiv (neueste zuerst). Welche Bereiche in welcher Reihenfolge
 * erscheinen, steht in den Einstellungen ([AnkerPreferences]).
 * Die Daten werden beobachtet, damit Aenderungen sofort sichtbar sind.
 */
class AnkerOverviewViewModel(app: Application) : AndroidViewModel(app) {
    private val db = ClearDatabase.getInstance(app)

    private val content = combine(
        db.quoteDao().observeAll(),
        db.imageDao().observeAll(),
        db.musicDao().observeAll(),
        db.letterDao().observeAll(),
        db.eveningDao().observeAll()
    ) { quotes, images, tracks, letters, evening ->
        AnkerContent(
            quotes = quotes.shuffled(),
            images = images.shuffled(),
            tracks = tracks.shuffled(),
            letters = letters.shuffled(),
            successes = evening.filter { it.type == EveningType.SUCCESS },
            goodThings = evening.filter { it.type == EveningType.GOOD }
        )
    }

    /** null = wird noch geladen. */
    val state: StateFlow<AnkerOverviewState?> = combine(content, AnkerPreferences.sections) { c, settings ->
        AnkerOverviewState(c, settings.filter { it.visible }.map { it.section })
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)
}
