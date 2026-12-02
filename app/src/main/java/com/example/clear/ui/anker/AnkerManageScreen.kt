package com.example.clear.ui.anker

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.FormatQuote
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.runtime.Composable
import com.example.clear.tr
import com.example.clear.ui.components.ClearDetailScreen
import com.example.clear.ui.components.ClearNavCard

/**
 * Anker bearbeiten (Stift-Symbol oben rechts im Anker-Tab): Erfolge und gute Dinge
 * und die vier Inhalte Zitate, Bilder, Musik und Briefe. Jede Karte fuehrt zur
 * Liste zum Hinzufuegen, Bearbeiten und Loeschen.
 */
@Composable
fun AnkerManageScreen(
    onBack: () -> Unit,
    onOpenEvening: () -> Unit,
    onOpenType: (AnkerType) -> Unit
) {
    ClearDetailScreen(title = tr("Anker bearbeiten", "Edit anchor"), onBack = onBack) {
        ClearNavCard(Icons.Outlined.WbSunny, tr("Erfolge und gute Dinge", "Successes and good things"), tr("Dein Abend-Archiv", "Your evening archive"), onOpenEvening)
        ClearNavCard(Icons.Outlined.FormatQuote, tr("Zitate", "Quotes"), tr("Gedanken, die dir helfen", "Thoughts that help you"), { onOpenType(AnkerType.Quotes) })
        ClearNavCard(Icons.Outlined.Image, tr("Bilder", "Images"), tr("Bilder, die dir Halt geben", "Images that give you support"), { onOpenType(AnkerType.Images) })
        ClearNavCard(Icons.Outlined.MusicNote, tr("Musik", "Music"), tr("Deine eigene Musik", "Your own music"), { onOpenType(AnkerType.Music) })
        ClearNavCard(Icons.Outlined.Email, tr("Briefe", "Letters"), tr("Briefe an dich selbst", "Letters to yourself"), { onOpenType(AnkerType.Letters) })
    }
}
