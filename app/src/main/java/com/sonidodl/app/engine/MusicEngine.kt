package com.sonidodl.app.engine

import android.content.ContentValues
import android.content.Context
import android.media.MediaMetadataRetriever
import android.media.MediaScannerConnection
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import com.sonidodl.app.model.AppSettings
import com.sonidodl.app.model.AudioFormat
import com.sonidodl.app.model.MediaPreview
import com.sonidodl.app.model.QueueItem
import com.sonidodl.app.model.TrackRecord
import com.yausername.youtubedl_android.YoutubeDL
import com.yausername.youtubedl_android.YoutubeDLRequest
import org.json.JSONObject
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream

object MusicEngine {

    private val audioExtensions = setOf(
        "mp3", "m4a", "aac", "opus", "ogg", "flac", "wav", "webm", "mka", "alac"
    )

    fun fetchPreview(url: String, allowPlaylists: Boolean): MediaPreview {
        val request = YoutubeDLRequest(url).apply {
            addOption("--dump-single-json")
            addOption("--flat-playlist")
            addOption("--no-warnings")
            if (!allowPlaylists) {
                addOption("--no-playlist")
            }
        }
        val response = YoutubeDL.getInstance().execute(request)
        val raw = response.out.trim()
        val jsonLine = raw.lineSequence().lastOrNull { it.trimStart().startsWith("{") }
            ?: throw IllegalStateException("No se recibió información del enlace")
        val json = JSONObject(jsonLine)

        val isPlaylist = json.optString("_type") == "playlist" || json.has("entries")
        val entries = json.optJSONArray("entries")
        val itemCount = if (isPlaylist) entries?.length() ?: json.optInt("playlist_count", 0) else 1

        val firstEntry = if (isPlaylist && entries != null && entries.length() > 0) {
            entries.optJSONObject(0)
        } else null

        val title = json.optString("title")
            .ifBlank { firstEntry?.optString("title") ?: "" }
            .ifBlank { "Audio sin título" }

        val artist = listOf(
            json.optString("artist"),
            json.optString("track_artist"),
            json.optString("uploader"),
            json.optString("channel"),
            firstEntry?.optString("uploader") ?: ""
        ).firstOrNull { it.isNotBlank() } ?: "Desconocido"

        val thumb = json.optString("thumbnail")
            .ifBlank { firstEntry?.optString("thumbnail") ?: "" }
            .ifBlank {
                json.optJSONArray("thumbnails")?.let { arr ->
                    if (arr.length() > 0) arr.optJSONObject(arr.length() - 1)?.optString("url") else null
                } ?: ""
            }
            .ifBlank { null }

        return MediaPreview(
            url = url,
            title = title,
            artist = artist,
            durationSec = json.optInt("duration", firstEntry?.optInt("duration", 0) ?: 0),
            thumbnailUrl = thumb,
            isPlaylist = isPlaylist,
            itemCount = itemCount.coerceAtLeast(1),
            extractor = json.optString("extractor_key").ifBlank { json.optString("extractor") }
        )
    }

    data class DownloadResult(
        val tracks: List<TrackRecord>,
        val primaryPath: String?,
        val totalBytes: Long
    )

    fun downloadAudio(
        context: Context,
        item: QueueItem,
        settings: AppSettings,
        processId: String,
        onProgress: (progress: Float, etaSec: Long, stage: String) -> Unit
    ): DownloadResult {
        val workRoot = File(context.getExternalFilesDir(Environment.DIRECTORY_MUSIC), "_work/${item.id}")
        if (workRoot.exists()) workRoot.deleteRecursively()
        workRoot.mkdirs()

        try {
            val overrides = item.overrides
            val request = YoutubeDLRequest(item.url)

            // Exclusivamente audio (nunca video)
            request.addOption("--no-warnings")
            request.addOption("--ignore-errors")
            request.addOption("--newline")

            val formatSelector = settings.customAudioFormatSelector.trim().ifBlank { "bestaudio/best" }
            request.addOption("-f", formatSelector)

            if (overrides.format != AudioFormat.ORIGINAL) {
                request.addOption("-x")
                request.addOption("--audio-format", overrides.format.ytdlpValue)
                if (!overrides.format.lossless) {
                    request.addOption("--audio-quality", overrides.quality.ytdlpArg)
                }
            } else {
                request.addOption("-x")
            }

            // Metadatos y carátula
            if (overrides.embedMetadata) {
                request.addOption("--embed-metadata")
            }
            if (overrides.embedThumbnail) {
                request.addOption("--embed-thumbnail")
                if (settings.convertCoverToJpg) {
                    request.addOption("--convert-thumbnails", "jpg")
                }
            }

            // Argumentos de FFmpeg (frecuencia de muestreo, canales, normalización)
            val ffmpegArgs = buildList {
                overrides.sampleRate.hz?.let {
                    add("-ar")
                    add(it.toString())
                }
                overrides.channels.count?.let {
                    add("-ac")
                    add(it.toString())
                }
                if (settings.normalizeAudio) {
                    add("-af")
                    add("loudnorm=I=-14:TP=-1.5:LRA=11")
                }
            }
            if (ffmpegArgs.isNotEmpty()) {
                request.addOption("--postprocessor-args", "ffmpeg:${ffmpegArgs.joinToString(" ")}")
            }

            // Playlist vs pista individual
            if (overrides.isPlaylist) {
                request.addOption("--yes-playlist")
                if (overrides.playlistItems.isNotBlank()) {
                    request.addOption("--playlist-items", overrides.playlistItems.trim())
                }
            } else {
                request.addOption("--no-playlist")
            }

            // Opciones avanzadas
            if (settings.skipExistingWithArchive) {
                val archiveFile = File(context.filesDir, "download_archive.txt")
                request.addOption("--download-archive", archiveFile.absolutePath)
            }
            if (settings.removeSponsorMusicOfftopic) {
                request.addOption("--sponsorblock-remove", "music_offtopic")
            }
            if (settings.splitChapters) {
                request.addOption("--split-chapters")
            }
            if (settings.restrictFilenames) {
                request.addOption("--restrict-filenames")
            }

            // Plantilla de salida dentro de la carpeta temporal de trabajo
            val template = settings.activeTemplate
            val outTemplate = if (overrides.isPlaylist && settings.subfolderPerPlaylist) {
                "${workRoot.absolutePath}/%(playlist_title,album,NA)s/$template"
            } else {
                "${workRoot.absolutePath}/$template"
            }
            request.addOption("-o", outTemplate)

            // Argumentos personalizados de yt-dlp
            val extraArgs = overrides.customArgs.trim()
            if (extraArgs.isNotEmpty()) {
                parseCliArgs(extraArgs).forEach { token ->
                    request.addOption(token)
                }
            }

            onProgress(0f, -1L, "Iniciando descarga…")

            YoutubeDL.getInstance().execute(request, processId) { progress, eta, line ->
                val stage = when {
                    line.contains("[ExtractAudio]", ignoreCase = true) -> "Convirtiendo audio…"
                    line.contains("[EmbedThumbnail]", ignoreCase = true) -> "Incrustando portada…"
                    line.contains("[Metadata]", ignoreCase = true) -> "Escribiendo metadatos…"
                    line.contains("[download]", ignoreCase = true) -> {
                        if (eta > 0) "Descargando · ETA ${eta}s" else "Descargando…"
                    }
                    line.isNotBlank() -> line.take(64)
                    else -> "Procesando…"
                }
                val safeProgress = if (progress >= 0f) (progress / 100f).coerceIn(0f, 1f) else -1f
                onProgress(safeProgress, eta, stage)
            }

            // Recoger todos los archivos de audio generados
            val generatedFiles = workRoot.walkTopDown()
                .filter { it.isFile && it.extension.lowercase() in audioExtensions }
                .filterNot { it.name.endsWith(".part") || it.name.endsWith(".ytdl") }
                .toList()

            if (generatedFiles.isEmpty()) {
                throw IllegalStateException("No se generó ningún archivo de audio (revisa el enlace o el archivo de historial)")
            }

            val baseSubfolder = sanitizeFolderName(settings.storageSubfolder.ifBlank { "Dawn Songs" })
            val publishedTracks = mutableListOf<TrackRecord>()
            var totalBytes = 0L

            for (src in generatedFiles) {
                val relParent = src.parentFile?.relativeToOrNull(workRoot)?.path
                    ?.takeIf { it.isNotBlank() && it != "NA" }
                    ?.let { sanitizeFolderName(it) }
                val targetFolder = if (relParent != null) "$baseSubfolder/$relParent" else baseSubfolder

                val meta = readAudioMeta(src)
                val destPath = publishToMusic(context, src, targetFolder, overrides.format.mimeType)
                val size = src.length()
                totalBytes += size

                publishedTracks.add(
                    TrackRecord(
                        title = meta.title ?: src.nameWithoutExtension.ifBlank { item.title },
                        artist = meta.artist ?: item.artist,
                        formatLabel = src.extension.uppercase().ifBlank { overrides.format.label },
                        filePath = destPath,
                        sizeBytes = size,
                        durationSec = meta.durationSec,
                        thumbnailUrl = item.thumbnailUrl,
                        sourceUrl = item.url
                    )
                )
            }

            return DownloadResult(
                tracks = publishedTracks,
                primaryPath = publishedTracks.firstOrNull()?.filePath,
                totalBytes = totalBytes
            )
        } finally {
            runCatching { workRoot.deleteRecursively() }
        }
    }

    fun cancel(processId: String) {
        runCatching { YoutubeDL.getInstance().destroyProcessById(processId) }
    }

    fun updateEngine(context: Context, nightly: Boolean): String {
        val channel = if (nightly) YoutubeDL.UpdateChannel.NIGHTLY else YoutubeDL.UpdateChannel.STABLE
        val status = YoutubeDL.getInstance().updateYoutubeDL(context, channel)
        val version = runCatching { YoutubeDL.getInstance().versionName(context) }.getOrNull() ?: ""
        return when (status) {
            YoutubeDL.UpdateStatus.DONE -> "Actualizado a $version"
            YoutubeDL.UpdateStatus.ALREADY_UP_TO_DATE -> "Ya está al día ($version)"
            null -> "Sin respuesta al actualizar"
        }
    }

    private fun publishToMusic(
        context: Context,
        srcFile: File,
        relativeSubfolder: String,
        fallbackMime: String
    ): String {
        val mime = guessMimeType(srcFile.extension, fallbackMime)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val resolver = context.contentResolver
            val relPath = "${Environment.DIRECTORY_MUSIC}/$relativeSubfolder"
            val values = ContentValues().apply {
                put(MediaStore.Audio.Media.DISPLAY_NAME, srcFile.name)
                put(MediaStore.Audio.Media.MIME_TYPE, mime)
                put(MediaStore.Audio.Media.RELATIVE_PATH, relPath)
                put(MediaStore.Audio.Media.IS_MUSIC, 1)
                put(MediaStore.Audio.Media.IS_PENDING, 1)
            }
            val uri = resolver.insert(MediaStore.Audio.Media.EXTERNAL_CONTENT_URI, values)
            if (uri != null) {
                resolver.openOutputStream(uri)?.use { out ->
                    FileInputStream(srcFile).use { input -> input.copyTo(out) }
                }
                val doneValues = ContentValues().apply {
                    put(MediaStore.Audio.Media.IS_PENDING, 0)
                }
                resolver.update(uri, doneValues, null, null)

                val diskPath = File(
                    Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_MUSIC),
                    "$relativeSubfolder/${srcFile.name}"
                ).absolutePath
                return if (File(diskPath).exists()) diskPath else uri.toString()
            }
        }

        // Fallback Android 8–9
        val destDir = File(
            Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_MUSIC),
            relativeSubfolder
        )
        destDir.mkdirs()
        var dest = File(destDir, srcFile.name)
        var counter = 1
        while (dest.exists()) {
            dest = File(destDir, "${srcFile.nameWithoutExtension} ($counter).${srcFile.extension}")
            counter++
        }
        FileInputStream(srcFile).use { input ->
            FileOutputStream(dest).use { out -> input.copyTo(out) }
        }
        MediaScannerConnection.scanFile(context, arrayOf(dest.absolutePath), arrayOf(mime), null)
        return dest.absolutePath
    }

    private data class AudioMeta(val title: String?, val artist: String?, val durationSec: Int)

    private fun readAudioMeta(file: File): AudioMeta {
        val retriever = MediaMetadataRetriever()
        return try {
            retriever.setDataSource(file.absolutePath)
            val title = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_TITLE)?.takeIf { it.isNotBlank() }
            val artist = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_ARTIST)?.takeIf { it.isNotBlank() }
            val durationMs = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull() ?: 0L
            AudioMeta(title, artist, (durationMs / 1000L).toInt())
        } catch (_: Throwable) {
            AudioMeta(null, null, 0)
        } finally {
            runCatching { retriever.release() }
        }
    }

    private fun guessMimeType(ext: String, fallback: String): String = when (ext.lowercase()) {
        "mp3" -> "audio/mpeg"
        "m4a", "aac" -> "audio/mp4"
        "opus" -> "audio/ogg"
        "ogg" -> "audio/ogg"
        "flac" -> "audio/flac"
        "wav" -> "audio/wav"
        "webm" -> "audio/webm"
        else -> fallback
    }

    private fun sanitizeFolderName(name: String): String =
        name.replace(Regex("""[\\:*?"<>|]"""), "_").trim().trim('/').ifBlank { "Dawn Songs" }

    internal fun parseCliArgs(input: String): List<String> {
        val tokens = mutableListOf<String>()
        val current = StringBuilder()
        var inQuote: Char? = null
        var escape = false
        for (ch in input) {
            when {
                escape -> {
                    current.append(ch)
                    escape = false
                }
                ch == '\\' -> escape = true
                inQuote != null -> {
                    if (ch == inQuote) inQuote = null else current.append(ch)
                }
                ch == '"' || ch == '\'' -> inQuote = ch
                ch.isWhitespace() -> {
                    if (current.isNotEmpty()) {
                        tokens.add(current.toString())
                        current.clear()
                    }
                }
                else -> current.append(ch)
            }
        }
        if (current.isNotEmpty()) tokens.add(current.toString())
        return tokens
    }
}
