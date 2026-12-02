package com.example.clear.playback

import android.content.ComponentName
import android.content.Context
import android.net.Uri
import android.os.SystemClock
import androidx.core.content.ContextCompat
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.example.clear.data.FileStore
import com.example.clear.data.MusicTrack
import com.example.clear.tr
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class MusicPlayerState(
    val trackId: Long? = null,
    val title: String? = null,
    val isPlaying: Boolean = false,
    val message: String? = null
)

/**
 * Steuert die Musik-Wiedergabe ueber den Hintergrunddienst [MusicPlaybackService]. Gilt fuer
 * die ganze App, damit die Musik beim Seitenwechsel weiterlaeuft. Solange Musik laeuft, zeigt
 * Android oben in der Benachrichtigungsleiste den Mediaplayer (Pause/Play, vor, zurueck, Stopp).
 *
 * Gespielt wird das gewaehlte Stueck, danach die uebrigen Stuecke der Liste (einmal durch).
 */
object MusicPlayer {
    private var controller: MediaController? = null
    private var startedAt = 0L

    private val _state = MutableStateFlow(MusicPlayerState())
    val state: StateFlow<MusicPlayerState> = _state.asStateFlow()

    private val listener = object : Player.Listener {
        override fun onIsPlayingChanged(isPlaying: Boolean) {
            _state.update { if (it.trackId == null) it else it.copy(isPlaying = isPlaying) }
        }

        // Naechstes Stueck (automatisch oder ueber die Benachrichtigung)
        override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
            if (_state.value.trackId == null || mediaItem == null) return
            val id = mediaItem.mediaId.toLongOrNull() ?: return
            _state.update { it.copy(trackId = id, title = mediaItem.mediaMetadata.title?.toString()) }
        }

        override fun onPlaybackStateChanged(playbackState: Int) {
            if (_state.value.trackId == null) return
            // Ende der Liste oder Stopp ueber die Benachrichtigung. Leerlauf in den ersten
            // Sekunden nach dem Start ignorieren (alte Rueckmeldungen vom Vorgaenger).
            val stopped = playbackState == Player.STATE_IDLE &&
                SystemClock.elapsedRealtime() - startedAt > 2000L
            if (playbackState == Player.STATE_ENDED || stopped) {
                _state.value = MusicPlayerState()
            }
        }

        override fun onPlayerError(error: PlaybackException) {
            if (_state.value.trackId != null) {
                _state.value = MusicPlayerState(message = tr(
                    "Die Datei konnte nicht abgespielt werden.",
                    "The file could not be played."
                ))
            }
        }
    }

    /**
     * Startet [track]. [playlist] ist die Liste, in der das Stueck steht. Danach geht es mit
     * den folgenden Stuecken weiter, in der Benachrichtigung kann man vor- und zurueckspringen.
     */
    fun play(context: Context, track: MusicTrack, playlist: List<MusicTrack> = listOf(track)) {
        val available = playlist.filter { FileStore.file(context, FileStore.MUSIC, it.fileName).exists() }
        val startIndex = available.indexOfFirst { it.id == track.id }
        if (startIndex < 0) {
            _state.update { it.copy(message = tr(
                "Diese Musikdatei wurde nicht gefunden.",
                "This music file was not found."
            )) }
            return
        }
        MeditationPlayer.stop()
        startedAt = SystemClock.elapsedRealtime()
        val items = available.map { t ->
            MediaItem.Builder()
                .setMediaId(t.id.toString())
                .setUri(Uri.fromFile(FileStore.file(context, FileStore.MUSIC, t.fileName)))
                .setMediaMetadata(
                    MediaMetadata.Builder()
                        .setTitle(t.title)
                        .setArtist("Clear")
                        .build()
                )
                .build()
        }
        // Erst den Zustand setzen, damit Rueckmeldungen vom vorigen Stueck nicht stoeren
        _state.value = MusicPlayerState(trackId = track.id, title = track.title, isPlaying = true)
        withController(context) { c ->
            c.volume = 1f
            c.repeatMode = Player.REPEAT_MODE_OFF
            c.setMediaItems(items, startIndex, 0L)
            c.prepare()
            c.play()
        }
    }

    fun togglePause() {
        val c = controller ?: return
        if (c.isPlaying) c.pause() else c.play()
    }

    fun stop() {
        if (_state.value.trackId != null) {
            _state.value = MusicPlayerState()
            controller?.let {
                it.stop()
                it.clearMediaItems()
            }
        }
    }

    /** Hinweis (z. B. Datei fehlt) ausblenden. */
    fun clearMessage() {
        _state.update { it.copy(message = null) }
    }

    private fun withController(context: Context, action: (MediaController) -> Unit) {
        val existing = controller
        if (existing != null && existing.isConnected) {
            action(existing)
            return
        }
        val app = context.applicationContext
        val token = SessionToken(app, ComponentName(app, MusicPlaybackService::class.java))
        val future = MediaController.Builder(app, token).buildAsync()
        future.addListener({
            try {
                val connected = future.get()
                connected.addListener(listener)
                controller = connected
                action(connected)
            } catch (e: Exception) {
                _state.value = MusicPlayerState(message = tr(
                    "Die Musik konnte nicht gestartet werden.",
                    "The music could not be started."
                ))
            }
        }, ContextCompat.getMainExecutor(app))
    }
}
