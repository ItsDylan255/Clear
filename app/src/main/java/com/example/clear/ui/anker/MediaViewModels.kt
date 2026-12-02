package com.example.clear.ui.anker

import com.example.clear.navigation.AnkerRoutes

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.example.clear.data.AnchorImage
import com.example.clear.data.ClearDatabase
import com.example.clear.data.FileStore
import com.example.clear.data.MusicTrack
import com.example.clear.data.Quote
import com.example.clear.data.ReminderPoolEntry
import com.example.clear.data.ReminderSettings
import com.example.clear.model.EmotionTag
import com.example.clear.playback.MusicPlayer
import com.example.clear.playback.MusicPlayerState
import com.example.clear.model.Situations
import com.example.clear.reminder.ReminderScheduler
import com.example.clear.tr
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// ---------- Bilder ----------

class ImagesViewModel(app: Application, handle: SavedStateHandle) : AndroidViewModel(app) {
    private val context: Application get() = getApplication()
    private val dao = ClearDatabase.getInstance(app).imageDao()
    private val emotion: String? = handle.get<String>("emotion")?.takeIf { it != AnkerRoutes.ALL }

    /** Name der gewaehlten Emotion fuer die Ueberschrift. */
    val emotionName: String? = Situations.fromId(emotion)?.name

    /** Nur die Bilder der gewaehlten Emotion. null = wird noch geladen. */
    val images: StateFlow<List<AnchorImage>?> = dao.observeAll()
        .map { list -> list.filter { EmotionTag.matches(it.emotionTags, emotion) } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    fun addImage(uri: Uri) {
        viewModelScope.launch {
            val fileName = FileStore.import(context, uri, FileStore.IMAGES)
            if (fileName == null) {
                _message.value = tr("Das Bild konnte nicht gespeichert werden.", "The image could not be saved.")
            } else {
                _message.value = null
                dao.insert(
                    AnchorImage(
                        fileName = fileName, caption = null, createdAt = System.currentTimeMillis(),
                        emotionTags = EmotionTag.forNewEntry(emotion)
                    )
                )
            }
        }
    }

    fun updateCaption(id: Long, caption: String) {
        viewModelScope.launch { dao.updateCaption(id, caption.trim().ifBlank { null }) }
    }

    fun delete(image: AnchorImage) {
        viewModelScope.launch {
            FileStore.delete(context, FileStore.IMAGES, image.fileName)
            dao.delete(image)
        }
    }
}

class ImageViewerViewModel(app: Application, handle: SavedStateHandle) : AndroidViewModel(app) {
    private val imageId: Long = handle.get<Long>("imageId") ?: -1L

    val image: StateFlow<AnchorImage?> = ClearDatabase.getInstance(app).imageDao()
        .observeById(imageId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)
}

// ---------- Musik ----------

/**
 * Liste der eigenen Musik. Die Wiedergabe laeuft ueber [MusicPlayer] (Hintergrunddienst mit
 * Mediaplayer in der Benachrichtigungsleiste), damit sie beim Verlassen der Seite weiterlaeuft.
 */
class MusicViewModel(app: Application, handle: SavedStateHandle) : AndroidViewModel(app) {
    private val context: Application get() = getApplication()
    private val dao = ClearDatabase.getInstance(app).musicDao()
    private val emotion: String? = handle.get<String>("emotion")?.takeIf { it != AnkerRoutes.ALL }

    /** Name der gewaehlten Emotion fuer die Ueberschrift. */
    val emotionName: String? = Situations.fromId(emotion)?.name

    /** Nur die Titel der gewaehlten Emotion. null = wird noch geladen. */
    val tracks: StateFlow<List<MusicTrack>?> = dao.observeAll()
        .map { list -> list.filter { EmotionTag.matches(it.emotionTags, emotion) } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val playback: StateFlow<MusicPlayerState> = MusicPlayer.state

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    fun addTrack(uri: Uri) {
        viewModelScope.launch {
            val fileName = FileStore.import(context, uri, FileStore.MUSIC)
            if (fileName == null) {
                _message.value = tr(
                    "Die Musik konnte nicht gespeichert werden.",
                    "The music could not be saved."
                )
            } else {
                val title = FileStore.displayName(context, uri)?.substringBeforeLast('.') ?: tr("Musik", "Music")
                dao.insert(
                    MusicTrack(
                        fileName = fileName, title = title, createdAt = System.currentTimeMillis(),
                        emotionTags = EmotionTag.forNewEntry(emotion)
                    )
                )
                _message.value = null
            }
        }
    }

    fun togglePlay(track: MusicTrack) {
        if (MusicPlayer.state.value.trackId == track.id) {
            MusicPlayer.togglePause()
        } else {
            MusicPlayer.play(context, track, tracks.value ?: listOf(track))
        }
    }

    fun delete(track: MusicTrack) {
        if (MusicPlayer.state.value.trackId == track.id) MusicPlayer.stop()
        viewModelScope.launch {
            FileStore.delete(context, FileStore.MUSIC, track.fileName)
            dao.delete(track)
        }
    }
}

// ---------- Zitat-Erinnerungen ----------

data class RemindersUiState(
    val isLoading: Boolean = true,
    val settings: ReminderSettings = ReminderSettings(),
    val quotes: List<Quote> = emptyList(),
    val selectedIds: Set<Long> = emptySet()
)

class RemindersViewModel(app: Application) : AndroidViewModel(app) {
    private val context: Application get() = getApplication()
    private val db = ClearDatabase.getInstance(app)
    private val dao = db.reminderDao()

    val state: StateFlow<RemindersUiState> = combine(
        dao.observeSettings(), db.quoteDao().observeAll(), dao.observePoolIds()
    ) { settings, quotes, ids ->
        RemindersUiState(false, settings ?: ReminderSettings(), quotes, ids.toSet())
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), RemindersUiState())

    fun setEnabled(enabled: Boolean) = update { it.copy(enabled = enabled) }
    fun setTime(hour: Int, minute: Int) = update { it.copy(hour = hour, minute = minute) }
    fun setRandomWindow(enabled: Boolean) = update { it.copy(randomWindow = enabled) }
    fun setEndTime(hour: Int, minute: Int) = update { it.copy(endHour = hour, endMinute = minute) }
    fun setTimesPerDay(count: Int) = update { it.copy(timesPerDay = count) }

    /** dayIndex: 0 = Montag ... 6 = Sonntag */
    fun toggleDay(dayIndex: Int) = update { it.copy(daysMask = it.daysMask xor (1 shl dayIndex)) }

    fun togglePool(quoteId: Long, selected: Boolean) {
        viewModelScope.launch {
            if (selected) dao.addToPool(ReminderPoolEntry(quoteId)) else dao.removeFromPool(quoteId)
        }
    }

    private fun update(change: (ReminderSettings) -> ReminderSettings) {
        viewModelScope.launch {
            val newSettings = change(dao.getSettings() ?: ReminderSettings())
            dao.saveSettings(newSettings)
            ReminderScheduler.reschedule(context, newSettings)
        }
    }
}
