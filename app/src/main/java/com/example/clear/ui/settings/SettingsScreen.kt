package com.example.clear.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.clickable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Anchor
import androidx.compose.material.icons.outlined.Label
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.example.clear.tr
import com.example.clear.ui.components.ClearCard
import com.example.clear.ui.components.ClearDetailScreen
import com.example.clear.ui.theme.ClearSpacing

/** Einstellungen: Darstellung, Sprache, Erinnerungen, Extras, Anker, Notfallkarte, Daten. */
@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    onOpenAppearance: () -> Unit,
    onOpenLanguage: () -> Unit,
    onOpenReminders: () -> Unit,
    onOpenExtras: () -> Unit,
    onOpenAnker: () -> Unit,
    onOpenEmergency: () -> Unit,
    onOpenMyData: () -> Unit
) {
    ClearDetailScreen(title = tr("Einstellungen", "Settings"), onBack = onBack) {
        ClearCard {
            SettingsRow(Icons.Outlined.Palette, tr("Darstellung", "Appearance"), tr("Hell, Dunkel oder System", "Light, dark or system"), onOpenAppearance)
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            SettingsRow(Icons.Outlined.Language, tr("Sprache", "Language"), tr("Deutsch oder Englisch", "German or English"), onOpenLanguage)
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            SettingsRow(
                Icons.Outlined.Notifications, tr("Erinnerungen", "Reminders"),
                tr(
                    "Hinweise zu Check-in, Fragebögen und mehr",
                    "Reminders for check-in, questionnaires and more"
                ), onOpenReminders
            )
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            SettingsRow(Icons.Outlined.Label, tr("Extras", "Extras"), tr("Eigene Chips im Check-in", "Your own chips in the check-in"), onOpenExtras)
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            SettingsRow(Icons.Outlined.Anchor, tr("Anker", "Anchor"), tr("Reihenfolge und sichtbare Bereiche", "Order and visible sections"), onOpenAnker)
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            SettingsRow(Icons.Outlined.Phone, tr("Notfallkarte", "Emergency card"), tr("Person, Plan und Warnzeichen", "Contact, plan and warning signs"), onOpenEmergency)
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            SettingsRow(Icons.Outlined.Lock, tr("Meine Daten", "My data"), tr("Verwalten und vollständig löschen", "Manage and delete completely"), onOpenMyData)
        }
    }
}

/** Abschnitt mit kleiner Ueberschrift und einer gemeinsamen Karte fuer alle Zeilen. */
@Composable
fun SettingsGroup(title: String, content: @Composable ColumnScope.() -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(ClearSpacing.small)) {
        Text(
            title,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(start = 4.dp)
        )
        ClearCard(content = content)
    }
}

/** Eine Zeile mit rundem Symbol, Titel, kurzer Erklaerung und Pfeil. Ohne eigene Karte. */
@Composable
fun SettingsRow(
    icon: ImageVector,
    title: String,
    description: String,
    onClick: (() -> Unit)?,
    showArrow: Boolean = onClick != null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clip(MaterialTheme.shapes.small).clickable(onClick = onClick) else Modifier)
            .heightIn(min = 64.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(ClearSpacing.medium)
    ) {
        Box(
            modifier = Modifier.size(44.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimaryContainer)
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(
                description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        if (showArrow) {
            Icon(
                Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

/** Karte mit Icon, Titel, kurzer Erklaerung und Pfeil (zum Beispiel in der Liste der Erinnerungen). */
@Composable
fun SettingsCard(icon: ImageVector, title: String, description: String, onClick: (() -> Unit)?) {
    ClearCard(onClick = onClick) {
        SettingsRow(icon, title, description, onClick = null, showArrow = onClick != null)
    }
}
