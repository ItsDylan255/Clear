package com.example.clear.ui.anker

import androidx.compose.material.icons.outlined.MusicNote
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.clear.data.MusicTrack
import com.example.clear.tr
import com.example.clear.ui.akut.ClearWarningSoft
import com.example.clear.ui.components.AddButton
import com.example.clear.ui.components.ClearCard
import com.example.clear.ui.components.ClearDetailScreen
import com.example.clear.ui.components.ConfirmDeleteDialog
import com.example.clear.ui.components.EmptyHintCard
import com.example.clear.ui.theme.ClearSpacing
import com.example.clear.ui.theme.ClearSurfaceSoft

@Composable
fun MusicScreen(onBack: () -> Unit, viewModel: MusicViewModel = viewModel()) {
    val tracks by viewModel.tracks.collectAsState()
    val playback by viewModel.playback.collectAsState()
    val list = tracks
    val message by viewModel.message.collectAsState()
    var toDelete by remember { mutableStateOf<MusicTrack?>(null) }

    // Dateiauswahl des Systems (Storage Access Framework)
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) viewModel.addTrack(uri)
    }

    ClearDetailScreen(
        title = viewModel.emotionName?.let { tr("Musik · $it", "Music · $it") } ?: tr("Meine Musik", "My music"),
        onBack = onBack
    ) {
        (message ?: playback.message)?.let { text ->
            ClearCard(containerColor = ClearWarningSoft) {
                Text(text, style = MaterialTheme.typography.bodyLarge)
            }
        }
        when {
            list == null -> CircularProgressIndicator(modifier = Modifier.size(32.dp))
            list.isEmpty() -> EmptyHintCard(Icons.Outlined.MusicNote)
            else -> list.forEach { track ->
                val isCurrent = playback.trackId == track.id
                val isPlaying = isCurrent && playback.isPlaying
                ClearCard(containerColor = if (isCurrent) ClearSurfaceSoft else null) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(ClearSpacing.small)
                    ) {
                        IconButton(onClick = { viewModel.togglePlay(track) }) {
                            Icon(
                                if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                contentDescription =
                                    if (isPlaying) tr("Pause: ${track.title}", "Pause: ${track.title}") else tr("Abspielen: ${track.title}", "Play: ${track.title}")
                            )
                        }
                        Text(
                            track.title,
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(onClick = { toDelete = track }) {
                            Icon(Icons.Filled.Delete, contentDescription = tr(
                                "Löschen: ${track.title}",
                                "Delete: ${track.title}"
                            ))
                        }
                    }
                }
            }
        }
        AddButton(tr("Musik hinzufügen", "Add music")) { picker.launch(arrayOf("audio/*")) }
    }

    toDelete?.let { track ->
        ConfirmDeleteDialog(
            title = tr("Musik löschen?", "Delete music?"),
            message = tr(
                "„${track.title}“ wird aus Clear entfernt. Dein Original bleibt unberührt.",
                "“${track.title}” will be removed from Clear. Your original stays untouched."
            ),
            onConfirm = { viewModel.delete(track); toDelete = null },
            onDismiss = { toDelete = null }
        )
    }
}
