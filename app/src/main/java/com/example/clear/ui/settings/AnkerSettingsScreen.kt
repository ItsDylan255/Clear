package com.example.clear.ui.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.clear.data.AnkerPreferences
import com.example.clear.tr
import com.example.clear.ui.components.ClearCard
import com.example.clear.ui.components.ClearDetailScreen

/**
 * Einstellungen fuer die Anker-Startseite: Reihenfolge der Bereiche (Pfeile) und ob ein
 * Bereich ueberhaupt angezeigt wird (Schalter).
 */
@Composable
fun AnkerSettingsScreen(onBack: () -> Unit) {
    val sections by AnkerPreferences.sections.collectAsState()

    ClearDetailScreen(title = tr("Anker", "Anchor"), onBack = onBack) {
        Text(
            tr(
                "Lege fest, in welcher Reihenfolge die Bereiche auf deiner Anker-Seite erscheinen und welche angezeigt werden.",
                "Choose the order of the sections on your anchor page and which ones are shown."
            ),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        ClearCard {
            sections.forEachIndexed { index, setting ->
                if (index > 0) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Row(
                    modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        setting.section.label,
                        style = MaterialTheme.typography.titleMedium,
                        color = if (setting.visible) MaterialTheme.colorScheme.onSurface
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(
                        onClick = { AnkerPreferences.move(setting.section, -1) },
                        enabled = index > 0
                    ) {
                        Icon(
                            Icons.Filled.KeyboardArrowUp,
                            contentDescription = tr("${setting.section.label} nach oben", "Move ${setting.section.label} up")
                        )
                    }
                    IconButton(
                        onClick = { AnkerPreferences.move(setting.section, 1) },
                        enabled = index < sections.lastIndex
                    ) {
                        Icon(
                            Icons.Filled.KeyboardArrowDown,
                            contentDescription = tr("${setting.section.label} nach unten", "Move ${setting.section.label} down")
                        )
                    }
                    Switch(
                        checked = setting.visible,
                        onCheckedChange = { AnkerPreferences.setVisible(setting.section, it) }
                    )
                }
            }
        }
    }
}
