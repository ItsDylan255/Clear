package com.example.clear.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.clear.ui.anker.ImageViewScreen
import com.example.clear.ui.anker.LetterViewScreen
import com.example.clear.ui.anker.QuoteViewScreen
import com.example.clear.ui.anker.TrackViewScreen

/**
 * Routen der Einzelansichten, die von der Anker-Startseite aus geoeffnet werden.
 *
 * Die Einzelansichten bekommen die Reihenfolge der Elemente als "ids" (z. B. "12-5-9").
 * So kann man dort nach links und rechts zum naechsten Element wischen.
 */
class AnkerViewRoutes(private val prefix: String) {
    val quotePattern = "${prefix}_zitat/{itemId}?ids={ids}"
    val imagePattern = "${prefix}_bild/{itemId}?ids={ids}"
    val trackPattern = "${prefix}_musik/{itemId}?ids={ids}"
    val letterPattern = "${prefix}_brief/{itemId}?ids={ids}"

    /** Einzelansichten: die untere Leiste ist dort ausgeblendet. */
    val singleViewPatterns: List<String>
        get() = listOf(quotePattern, imagePattern, trackPattern, letterPattern)

    fun quote(id: Long, ids: List<Long>) = "${prefix}_zitat/$id?ids=${ids.joinToString("-")}"
    fun image(id: Long, ids: List<Long>) = "${prefix}_bild/$id?ids=${ids.joinToString("-")}"
    fun track(id: Long, ids: List<Long>) = "${prefix}_musik/$id?ids=${ids.joinToString("-")}"
    fun letter(id: Long, ids: List<Long>) = "${prefix}_brief/$id?ids=${ids.joinToString("-")}"
}

fun NavGraphBuilder.ankerViewRoutes(nav: NavHostController, r: AnkerViewRoutes) {
    val itemArgs = listOf(
        navArgument("itemId") { type = NavType.LongType },
        navArgument("ids") {
            type = NavType.StringType
            defaultValue = ""
        }
    )
    composable(route = r.quotePattern, arguments = itemArgs) {
        QuoteViewScreen(onBack = { nav.popBackStack() })
    }
    composable(route = r.imagePattern, arguments = itemArgs) {
        ImageViewScreen(onBack = { nav.popBackStack() })
    }
    composable(route = r.trackPattern, arguments = itemArgs) {
        TrackViewScreen(onBack = { nav.popBackStack() })
    }
    composable(route = r.letterPattern, arguments = itemArgs) {
        LetterViewScreen(onBack = { nav.popBackStack() })
    }
}
