package com.example.clear.ui.anker

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.FormatQuote
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Mail
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.clear.data.AnchorImage
import com.example.clear.data.AnkerSection
import com.example.clear.data.EveningEntry
import com.example.clear.data.FileStore
import com.example.clear.data.Letter
import com.example.clear.data.MusicTrack
import com.example.clear.data.Quote
import com.example.clear.playback.MusicPlayer
import com.example.clear.tr
import com.example.clear.ui.theme.ClearCard as ClearCardColor
import com.example.clear.ui.theme.ClearSpacing
import com.example.clear.ui.theme.ClearTextDark

// Hoehe der Bereiche. Die Seite scrollt, damit alles gross genug bleibt.
// Die Reihenfolge stellt man in den Einstellungen ein.
private fun AnkerSection.height(): Dp = when (this) {
    AnkerSection.Music -> 120.dp
    AnkerSection.Images -> 360.dp
    AnkerSection.Quotes -> 120.dp
    AnkerSection.Letters -> 160.dp
    AnkerSection.Successes -> 120.dp
    AnkerSection.GoodThings -> 120.dp
}

/**
 * Startseite des Anker-Tabs: ruhige Ansicht aller persoenlichen Inhalte. Die Seite scrollt, jeder
 * sichtbare Bereich zeigt ein Element als Vorschau, per Wischen wechselt man zum naechsten.
 * Welche Bereiche in welcher Reihenfolge erscheinen, stellt man in den Einstellungen ein.
 * Hinzufuegen, Bearbeiten und Loeschen erreicht man ueber das Symbol oben rechts.
 * Die Oeffnen-Rueckrufe bekommen die Reihenfolge aller Elemente mit (zum Wischen in der Einzelansicht).
 */
@Composable
fun AnkerScreen(
    onManage: () -> Unit,
    onOpenQuote: (Long, List<Long>) -> Unit,
    onOpenImage: (Long, List<Long>) -> Unit,
    onOpenTrack: (Long, List<Long>) -> Unit,
    onOpenLetter: (Long, List<Long>) -> Unit,
    viewModel: AnkerOverviewViewModel = viewModel()
) {
    val state by viewModel.state.collectAsState()

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = ClearSpacing.large, end = 8.dp, top = ClearSpacing.medium),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                tr("Anker", "Anchor"),
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = onManage) {
                Icon(Icons.Outlined.Edit, contentDescription = tr("Anker bearbeiten", "Edit anchor"))
            }
        }
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = ClearSpacing.large)
                .padding(top = ClearSpacing.small, bottom = ClearSpacing.medium),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            val current = state ?: return@Column
            val sections = current.filledSections
            if (sections.isEmpty()) {
                Text(
                    tr(
                        "Hier ist noch nichts zu sehen. Tippe oben rechts auf das Stift-Symbol, um Zitate, Bilder, Musik oder Briefe hinzuzufügen. In den Einstellungen legst du fest, welche Bereiche hier erscheinen.",
                        "Nothing to show here yet. Tap the pencil icon at the top right to add quotes, images, music or letters. In the settings you choose which sections appear here."
                    ),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                val c = current.content
                sections.forEach { section ->
                    val m = Modifier.height(section.height())
                    when (section) {
                        AnkerSection.Music -> MusicSection(c.tracks, m, onOpenTrack)
                        AnkerSection.Images -> ImagePreview(c.images, m, onOpenImage)
                        AnkerSection.Quotes -> QuotePreview(c.quotes, m, onOpenQuote)
                        AnkerSection.Letters -> LetterPreview(c.letters, m, onOpenLetter)
                        AnkerSection.Successes -> EveningPreview(
                            Icons.Outlined.EmojiEvents, tr("Erfolge", "Successes"), c.successes, m
                        )
                        AnkerSection.GoodThings -> EveningPreview(
                            Icons.Outlined.WbSunny, tr("Gute Dinge", "Good things"), c.goodThings, m
                        )
                    }
                }
            }
        }
    }
}

/** Kopfzeile eines Bereichs: Symbol, Name und "2 von 5". */
@Composable
private fun SectionHeader(icon: ImageVector, label: String, position: String?) {
    Row(
        modifier = Modifier.fillMaxWidth().heightIn(min = 20.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            icon, contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(18.dp)
        )
        Spacer(Modifier.width(6.dp))
        Text(
            label,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f)
        )
        if (position != null) {
            Text(
                position,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

/** Rahmen eines Bereichs: Kopfzeile, darunter wischbare Vorschau. */
@Composable
private fun <T> PreviewSection(
    icon: ImageVector,
    label: String,
    items: List<T>,
    modifier: Modifier,
    page: @Composable (T) -> Unit
) {
    val pager = rememberPagerState(pageCount = { items.size })
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = ClearCardColor, contentColor = ClearTextDark)
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            SectionHeader(
                icon, label,
                if (items.size > 1) tr(
                    "${pager.currentPage + 1} von ${items.size}",
                    "${pager.currentPage + 1} of ${items.size}"
                ) else null
            )
            HorizontalPager(
                state = pager,
                modifier = Modifier.weight(1f).fillMaxWidth(),
                pageSpacing = 12.dp
            ) { index -> page(items[index]) }
        }
    }
}

/** Musik: wischbare Titel mit Abspielen/Pause. Die Wiedergabe laeuft im Hintergrund weiter. */
@Composable
private fun MusicSection(
    tracks: List<MusicTrack>,
    modifier: Modifier,
    onOpen: (Long, List<Long>) -> Unit
) {
    val context = LocalContext.current
    val player by MusicPlayer.state.collectAsState()
    PreviewSection(Icons.Outlined.MusicNote, tr("Musik", "Music"), tracks, modifier) { track ->
        val isCurrent = player.trackId == track.id
        val isPlaying = isCurrent && player.isPlaying
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            IconButton(
                onClick = {
                    if (isCurrent) MusicPlayer.togglePause()
                    else MusicPlayer.play(context, track, tracks)
                }
            ) {
                Icon(
                    if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                    contentDescription =
                        if (isPlaying) tr("Pause: ${track.title}", "Pause: ${track.title}") else tr("Abspielen: ${track.title}", "Play: ${track.title}")
                )
            }
            Text(
                track.title,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .weight(1f)
                    .clickable(onClickLabel = tr("Öffnen", "Open")) {
                        onOpen(track.id, tracks.map { it.id })
                    }
            )
        }
    }
}

/** Erfolge oder gute Dinge aus dem Abend-Archiv: Text und bei guten Dingen der Grund. */
@Composable
private fun EveningPreview(icon: ImageVector, label: String, entries: List<EveningEntry>, modifier: Modifier) {
    PreviewSection(icon, label, entries, modifier) { entry ->
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Top
        ) {
            val reason = entry.reason
            Text(
                entry.text,
                style = MaterialTheme.typography.bodyLarge,
                maxLines = if (reason.isNullOrBlank()) 2 else 1,
                overflow = TextOverflow.Ellipsis
            )
            if (!reason.isNullOrBlank()) {
                Text(
                    reason,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun QuotePreview(quotes: List<Quote>, modifier: Modifier, onOpen: (Long, List<Long>) -> Unit) {
    PreviewSection(Icons.Outlined.FormatQuote, tr("Zitate", "Quotes"), quotes, modifier) { quote ->
        BoxWithConstraints(
            modifier = Modifier.fillMaxSize().clickable(onClickLabel = tr("Öffnen", "Open")) {
                onOpen(quote.id, quotes.map { it.id })
            }
        ) {
            val hasAuthor = !quote.author.isNullOrBlank()
            val lineHeight = with(LocalDensity.current) {
                MaterialTheme.typography.bodyLarge.lineHeight.toDp()
            }
            val lines = ((maxHeight - if (hasAuthor) 22.dp else 0.dp) / lineHeight)
                .toInt().coerceAtLeast(1)
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Top
            ) {
                Text(
                    quote.text,
                    style = MaterialTheme.typography.bodyLarge,
                    maxLines = lines,
                    overflow = TextOverflow.Ellipsis
                )
                if (hasAuthor) {
                    Text(
                        "– ${quote.author}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun ImagePreview(images: List<AnchorImage>, modifier: Modifier, onOpen: (Long, List<Long>) -> Unit) {
    val context = LocalContext.current
    PreviewSection(Icons.Outlined.Image, tr("Bilder", "Images"), images, modifier) { image ->
        val file = remember(image.fileName) {
            FileStore.file(context, FileStore.IMAGES, image.fileName)
        }
        if (file.exists()) {
            AsyncImage(
                model = file,
                contentDescription = image.caption ?: tr("Dein Bild", "Your image"),
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .clip(MaterialTheme.shapes.small)
                    .clickable(onClickLabel = tr("Öffnen", "Open")) { onOpen(image.id, images.map { it.id }) }
            )
        } else {
            Text(
                tr("Diese Bilddatei wurde nicht gefunden.", "This image file was not found."),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun LetterPreview(letters: List<Letter>, modifier: Modifier, onOpen: (Long, List<Long>) -> Unit) {
    PreviewSection(Icons.Outlined.Mail, tr("Briefe", "Letters"), letters, modifier) { letter ->
        Column(
            modifier = Modifier.fillMaxSize().clickable(onClickLabel = tr("Öffnen", "Open")) {
                onOpen(letter.id, letters.map { it.id })
            },
            verticalArrangement = Arrangement.Top
        ) {
            Text(
                letter.title,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (letter.text.isNotBlank()) {
                Text(
                    letter.text,
                    style = MaterialTheme.typography.bodyLarge,
                    maxLines = 4,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = 6.dp)
                )
            }
        }
    }
}
