package com.sonidodl.app.player

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.net.Uri
import com.sonidodl.app.model.TrackRecord
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File

enum class RepeatMode { OFF, ALL, ONE }

data class PlayerState(
    val playlist: List<TrackRecord> = emptyList(),
    val currentTrack: TrackRecord? = null,
    val isPlaying: Boolean = false,
    val positionMs: Int = 0,
    val durationMs: Int = 0,
    val shuffle: Boolean = false,
    val repeatMode: RepeatMode = RepeatMode.OFF,
    val error: String? = null
)

class AudioPlayer(private val context: Context) {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var mediaPlayer: MediaPlayer? = null
    private var tickerJob: Job? = null

    private val _state = MutableStateFlow(PlayerState())
    val state: StateFlow<PlayerState> = _state.asStateFlow()

    fun playTrack(track: TrackRecord, queue: List<TrackRecord> = listOf(track)) {
        val list = if (queue.any { it.id == track.id }) queue else listOf(track) + queue
        _state.update { it.copy(playlist = list, currentTrack = track, error = null) }
        startMedia(track)
    }

    private fun startMedia(track: TrackRecord) {
        releasePlayer()
        try {
            val mp = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )
                if (track.filePath.startsWith("content://")) {
                    setDataSource(context, Uri.parse(track.filePath))
                } else {
                    val f = File(track.filePath)
                    if (!f.exists()) throw IllegalStateException("El archivo ya no existe")
                    setDataSource(f.absolutePath)
                }
                setOnPreparedListener { player ->
                    player.start()
                    _state.update {
                        it.copy(
                            isPlaying = true,
                            durationMs = player.duration.coerceAtLeast(0),
                            positionMs = 0,
                            error = null
                        )
                    }
                    startTicker()
                }
                setOnCompletionListener {
                    handleCompletion()
                }
                setOnErrorListener { _, _, _ ->
                    _state.update { it.copy(isPlaying = false, error = "No se pudo reproducir el archivo") }
                    true
                }
                prepareAsync()
            }
            mediaPlayer = mp
        } catch (t: Throwable) {
            _state.update { it.copy(isPlaying = false, error = t.message ?: "Error de reproducción") }
        }
    }

    fun togglePlayPause() {
        val mp = mediaPlayer ?: run {
            _state.value.currentTrack?.let { startMedia(it) }
            return
        }
        if (mp.isPlaying) {
            mp.pause()
            _state.update { it.copy(isPlaying = false) }
            tickerJob?.cancel()
        } else {
            mp.start()
            _state.update { it.copy(isPlaying = true) }
            startTicker()
        }
    }

    fun seekTo(ms: Int) {
        val mp = mediaPlayer ?: return
        val safe = ms.coerceIn(0, _state.value.durationMs.coerceAtLeast(0))
        runCatching { mp.seekTo(safe) }
        _state.update { it.copy(positionMs = safe) }
    }

    fun next() {
        val s = _state.value
        val list = s.playlist
        if (list.isEmpty()) return
        val currentIdx = list.indexOfFirst { it.id == s.currentTrack?.id }
        val nextTrack = if (s.shuffle && list.size > 1) {
            list.filterNot { it.id == s.currentTrack?.id }.random()
        } else {
            val nextIdx = (currentIdx + 1) % list.size
            list[nextIdx]
        }
        _state.update { it.copy(currentTrack = nextTrack) }
        startMedia(nextTrack)
    }

    fun previous() {
        val s = _state.value
        if (s.positionMs > 4000) {
            seekTo(0)
            return
        }
        val list = s.playlist
        if (list.isEmpty()) return
        val currentIdx = list.indexOfFirst { it.id == s.currentTrack?.id }.coerceAtLeast(0)
        val prevIdx = if (currentIdx - 1 < 0) list.lastIndex else currentIdx - 1
        val prevTrack = list[prevIdx]
        _state.update { it.copy(currentTrack = prevTrack) }
        startMedia(prevTrack)
    }

    fun toggleShuffle() {
        _state.update { it.copy(shuffle = !it.shuffle) }
    }

    fun cycleRepeat() {
        _state.update {
            val next = when (it.repeatMode) {
                RepeatMode.OFF -> RepeatMode.ALL
                RepeatMode.ALL -> RepeatMode.ONE
                RepeatMode.ONE -> RepeatMode.OFF
            }
            it.copy(repeatMode = next)
        }
    }

    fun stopAndDismiss() {
        releasePlayer()
        _state.value = PlayerState()
    }

    private fun handleCompletion() {
        val s = _state.value
        when (s.repeatMode) {
            RepeatMode.ONE -> s.currentTrack?.let { startMedia(it) }
            RepeatMode.ALL -> next()
            RepeatMode.OFF -> {
                val idx = s.playlist.indexOfFirst { it.id == s.currentTrack?.id }
                if (idx >= 0 && idx < s.playlist.lastIndex) {
                    next()
                } else {
                    _state.update { it.copy(isPlaying = false, positionMs = it.durationMs) }
                    tickerJob?.cancel()
                }
            }
        }
    }

    private fun startTicker() {
        tickerJob?.cancel()
        tickerJob = scope.launch {
            while (true) {
                val mp = mediaPlayer
                if (mp != null && runCatching { mp.isPlaying }.getOrDefault(false)) {
                    _state.update { it.copy(positionMs = runCatching { mp.currentPosition }.getOrDefault(it.positionMs)) }
                }
                delay(300)
            }
        }
    }

    private fun releasePlayer() {
        tickerJob?.cancel()
        mediaPlayer?.let {
            runCatching { it.stop() }
            runCatching { it.reset() }
            runCatching { it.release() }
        }
        mediaPlayer = null
    }
}
