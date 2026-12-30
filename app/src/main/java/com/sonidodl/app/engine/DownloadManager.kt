package com.sonidodl.app.engine

import android.content.Context
import com.sonidodl.app.data.HistoryStore
import com.sonidodl.app.data.SettingsStore
import com.sonidodl.app.model.DownloadOverrides
import com.sonidodl.app.model.DownloadStatus
import com.sonidodl.app.model.QueueItem
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.concurrent.ConcurrentHashMap

class DownloadManager(
    private val context: Context,
    private val settingsStore: SettingsStore,
    private val historyStore: HistoryStore
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val activeJobs = ConcurrentHashMap<String, Job>()
    private val cancelledIds = ConcurrentHashMap.newKeySet<String>()

    private val _queue = MutableStateFlow<List<QueueItem>>(emptyList())
    val queue: StateFlow<List<QueueItem>> = _queue.asStateFlow()

    fun enqueue(
        url: String,
        title: String,
        artist: String,
        thumbnailUrl: String?,
        overrides: DownloadOverrides
    ): QueueItem {
        val item = QueueItem(
            url = url.trim(),
            title = title.ifBlank { "Audio" },
            artist = artist.ifBlank { "Descargando…" },
            thumbnailUrl = thumbnailUrl,
            overrides = overrides
        )
        _queue.update { listOf(item) + it }
        DownloadService.start(context)
        pumpQueue()
        return item
    }

    fun cancel(itemId: String) {
        cancelledIds.add(itemId)
        MusicEngine.cancel(itemId)
        activeJobs.remove(itemId)?.cancel()
        updateItem(itemId) {
            it.copy(
                status = DownloadStatus.CANCELLED,
                detailText = "Cancelado",
                etaSeconds = -1L
            )
        }
        pumpQueue()
    }

    fun retry(itemId: String) {
        cancelledIds.remove(itemId)
        updateItem(itemId) {
            it.copy(
                status = DownloadStatus.QUEUED,
                progress = 0f,
                etaSeconds = -1L,
                errorMessage = null,
                detailText = "En cola"
            )
        }
        DownloadService.start(context)
        pumpQueue()
    }

    fun remove(itemId: String) {
        if (activeJobs.containsKey(itemId)) {
            cancel(itemId)
        }
        _queue.update { list -> list.filterNot { it.id == itemId } }
    }

    fun clearFinished() {
        _queue.update { list ->
            list.filter {
                it.status == DownloadStatus.QUEUED ||
                    it.status == DownloadStatus.PREPARING ||
                    it.status == DownloadStatus.DOWNLOADING ||
                    it.status == DownloadStatus.CONVERTING
            }
        }
    }

    private fun pumpQueue() {
        val limit = settingsStore.settings.value.concurrentLimit.coerceIn(1, 3)
        while (activeJobs.size < limit) {
            val next = _queue.value.lastOrNull { it.status == DownloadStatus.QUEUED } ?: break
            startItem(next)
        }
    }

    private fun startItem(item: QueueItem) {
        cancelledIds.remove(item.id)
        updateItem(item.id) {
            it.copy(status = DownloadStatus.PREPARING, detailText = "Preparando yt-dlp…", progress = -1f)
        }

        val job = scope.launch {
            try {
                val result = MusicEngine.downloadAudio(
                    context = context,
                    item = item,
                    settings = settingsStore.settings.value,
                    processId = item.id
                ) { progress, eta, stage ->
                    val status = when {
                        stage.contains("Convirtiendo", true) ||
                            stage.contains("portada", true) ||
                            stage.contains("metadatos", true) -> DownloadStatus.CONVERTING
                        else -> DownloadStatus.DOWNLOADING
                    }
                    updateItem(item.id) {
                        it.copy(
                            status = status,
                            progress = progress,
                            etaSeconds = eta,
                            detailText = stage
                        )
                    }
                }

                if (cancelledIds.contains(item.id)) return@launch

                historyStore.addTracks(result.tracks)
                val first = result.tracks.firstOrNull()
                updateItem(item.id) {
                    it.copy(
                        title = if (result.tracks.size == 1 && first != null) first.title else it.title,
                        artist = if (result.tracks.size == 1 && first != null) first.artist else "${result.tracks.size} pistas",
                        status = DownloadStatus.COMPLETED,
                        progress = 1f,
                        etaSeconds = -1L,
                        detailText = if (result.tracks.size > 1) {
                            "Completado (${result.tracks.size} pistas)"
                        } else {
                            "Completado · ${it.overrides.format.label}"
                        },
                        outputFilePath = result.primaryPath,
                        outputSizeBytes = result.totalBytes
                    )
                }
            } catch (t: Throwable) {
                if (cancelledIds.contains(item.id)) return@launch
                updateItem(item.id) {
                    it.copy(
                        status = DownloadStatus.FAILED,
                        detailText = "Error al descargar",
                        errorMessage = t.message?.take(220) ?: "Error desconocido",
                        etaSeconds = -1L
                    )
                }
            } finally {
                activeJobs.remove(item.id)
                pumpQueue()
            }
        }
        activeJobs[item.id] = job
    }

    private fun updateItem(id: String, transform: (QueueItem) -> QueueItem) {
        _queue.update { list -> list.map { if (it.id == id) transform(it) else it } }
    }
}
