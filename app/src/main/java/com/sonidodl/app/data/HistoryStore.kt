package com.sonidodl.app.data

import android.content.Context
import com.sonidodl.app.model.TrackRecord
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

class HistoryStore(context: Context) {

    private val file = File(context.filesDir, "history.json")
    private val lock = Any()

    private val _tracks = MutableStateFlow(load())
    val tracks: StateFlow<List<TrackRecord>> = _tracks.asStateFlow()

    private fun load(): List<TrackRecord> = synchronized(lock) {
        if (!file.exists()) return emptyList()
        runCatching {
            val arr = JSONArray(file.readText())
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    add(
                        TrackRecord(
                            id = o.optString("id"),
                            title = o.optString("title"),
                            artist = o.optString("artist"),
                            formatLabel = o.optString("formatLabel"),
                            filePath = o.optString("filePath"),
                            sizeBytes = o.optLong("sizeBytes"),
                            durationSec = o.optInt("durationSec"),
                            thumbnailUrl = o.optString("thumbnailUrl").ifBlank { null },
                            sourceUrl = o.optString("sourceUrl"),
                            downloadedAt = o.optLong("downloadedAt")
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    fun addTracks(newTracks: List<TrackRecord>) {
        if (newTracks.isEmpty()) return
        synchronized(lock) {
            val merged = (newTracks + _tracks.value).distinctBy { it.filePath }
            _tracks.value = merged
            persist(merged)
        }
    }

    fun removeTrack(trackId: String, deleteFile: Boolean) {
        synchronized(lock) {
            val target = _tracks.value.firstOrNull { it.id == trackId }
            if (deleteFile && target != null) {
                runCatching { File(target.filePath).delete() }
            }
            val next = _tracks.value.filterNot { it.id == trackId }
            _tracks.value = next
            persist(next)
        }
    }

    fun clearHistory() {
        synchronized(lock) {
            _tracks.value = emptyList()
            persist(emptyList())
        }
    }

    private fun persist(list: List<TrackRecord>) {
        runCatching {
            val arr = JSONArray()
            list.take(500).forEach { t ->
                val o = JSONObject()
                    .put("id", t.id)
                    .put("title", t.title)
                    .put("artist", t.artist)
                    .put("formatLabel", t.formatLabel)
                    .put("filePath", t.filePath)
                    .put("sizeBytes", t.sizeBytes)
                    .put("durationSec", t.durationSec)
                    .put("thumbnailUrl", t.thumbnailUrl ?: "")
                    .put("sourceUrl", t.sourceUrl)
                    .put("downloadedAt", t.downloadedAt)
                arr.put(o)
            }
            file.writeText(arr.toString())
        }
    }
}
