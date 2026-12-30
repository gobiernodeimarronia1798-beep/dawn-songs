package com.sonidodl.app.model

import java.util.UUID

enum class AudioFormat(
    val id: String,
    val label: String,
    val ytdlpValue: String,
    val extension: String,
    val mimeType: String,
    val lossless: Boolean = false
) {
    MP3("mp3", "MP3", "mp3", "mp3", "audio/mpeg"),
    M4A("m4a", "M4A", "m4a", "m4a", "audio/mp4"),
    OPUS("opus", "Opus", "opus", "opus", "audio/ogg"),
    FLAC("flac", "FLAC", "flac", "flac", "audio/flac", lossless = true),
    WAV("wav", "WAV", "wav", "wav", "audio/wav", lossless = true),
    VORBIS("vorbis", "OGG", "vorbis", "ogg", "audio/ogg"),
    ORIGINAL("original", "Original", "best", "m4a", "audio/*");

    companion object {
        fun fromId(id: String): AudioFormat = entries.firstOrNull { it.id == id } ?: M4A
    }
}

enum class AudioQuality(
    val id: String,
    val label: String,
    val ytdlpArg: String
) {
    BEST("best", "Mejor (VBR 0)", "0"),
    K320("320k", "320 kbps", "320K"),
    K256("256k", "256 kbps", "256K"),
    K192("192k", "192 kbps", "192K"),
    K128("128k", "128 kbps", "128K"),
    K96("96k", "96 kbps", "96K"),
    K64("64k", "64 kbps", "64K");

    companion object {
        fun fromId(id: String): AudioQuality = entries.firstOrNull { it.id == id } ?: BEST
    }
}

enum class SampleRate(val id: String, val label: String, val hz: Int?) {
    AUTO("auto", "Auto", null),
    SR_44100("44100", "44.1 kHz", 44100),
    SR_48000("48000", "48 kHz", 48000);

    companion object {
        fun fromId(id: String): SampleRate = entries.firstOrNull { it.id == id } ?: AUTO
    }
}

enum class ChannelMode(val id: String, val label: String, val count: Int?) {
    AUTO("auto", "Auto", null),
    STEREO("stereo", "Estéreo", 2),
    MONO("mono", "Mono", 1);

    companion object {
        fun fromId(id: String): ChannelMode = entries.firstOrNull { it.id == id } ?: AUTO
    }
}

enum class FilenamePreset(val id: String, val label: String, val template: String) {
    ARTIST_TITLE("artist_title", "Artista - Título", "%(artist,uploader)s - %(title)s.%(ext)s"),
    TITLE_ONLY("title", "Solo título", "%(title)s.%(ext)s"),
    INDEX_TITLE("index_title", "01 - Título", "%(playlist_index)02d - %(title)s.%(ext)s"),
    INDEX_ARTIST_TITLE("index_artist", "01 - Artista - Título", "%(playlist_index)02d - %(artist,uploader)s - %(title)s.%(ext)s"),
    CUSTOM("custom", "Personalizado", "%(artist,uploader)s - %(title)s.%(ext)s");

    companion object {
        fun fromId(id: String): FilenamePreset = entries.firstOrNull { it.id == id } ?: ARTIST_TITLE
    }
}

enum class DownloadStatus {
    QUEUED,
    PREPARING,
    DOWNLOADING,
    CONVERTING,
    COMPLETED,
    FAILED,
    CANCELLED
}

data class AppSettings(
    val format: AudioFormat = AudioFormat.M4A,
    val quality: AudioQuality = AudioQuality.BEST,
    val sampleRate: SampleRate = SampleRate.AUTO,
    val channels: ChannelMode = ChannelMode.AUTO,
    val embedMetadata: Boolean = true,
    val embedThumbnail: Boolean = true,
    val normalizeAudio: Boolean = false,
    val convertCoverToJpg: Boolean = true,
    val allowPlaylists: Boolean = true,
    val subfolderPerPlaylist: Boolean = true,
    val skipExistingWithArchive: Boolean = false,
    val removeSponsorMusicOfftopic: Boolean = false,
    val splitChapters: Boolean = false,
    val restrictFilenames: Boolean = false,
    val customAudioFormatSelector: String = "",
    val filenamePreset: FilenamePreset = FilenamePreset.ARTIST_TITLE,
    val customFilenameTemplate: String = FilenamePreset.ARTIST_TITLE.template,
    val storageSubfolder: String = "Dawn Songs",
    val customArgs: String = "",
    val concurrentLimit: Int = 1,
    val autoFetchOnShare: Boolean = true,
    val autoDownloadOnShare: Boolean = false,
    val useNightlyUpdates: Boolean = false
) {
    val activeTemplate: String
        get() = if (filenamePreset == FilenamePreset.CUSTOM && customFilenameTemplate.isNotBlank()) {
            customFilenameTemplate.trim()
        } else {
            filenamePreset.template
        }
}

data class DownloadOverrides(
    val format: AudioFormat,
    val quality: AudioQuality,
    val isPlaylist: Boolean,
    val playlistItems: String = "",
    val sampleRate: SampleRate,
    val channels: ChannelMode,
    val embedMetadata: Boolean,
    val embedThumbnail: Boolean,
    val customArgs: String = ""
) {
    companion object {
        fun fromSettings(settings: AppSettings, isPlaylist: Boolean = settings.allowPlaylists) =
            DownloadOverrides(
                format = settings.format,
                quality = settings.quality,
                isPlaylist = isPlaylist,
                playlistItems = "",
                sampleRate = settings.sampleRate,
                channels = settings.channels,
                embedMetadata = settings.embedMetadata,
                embedThumbnail = settings.embedThumbnail,
                customArgs = settings.customArgs
            )
    }
}

data class MediaPreview(
    val url: String,
    val title: String,
    val artist: String,
    val durationSec: Int,
    val thumbnailUrl: String?,
    val isPlaylist: Boolean,
    val itemCount: Int,
    val extractor: String
)

data class QueueItem(
    val id: String = UUID.randomUUID().toString(),
    val url: String,
    val title: String,
    val artist: String,
    val thumbnailUrl: String?,
    val overrides: DownloadOverrides,
    val status: DownloadStatus = DownloadStatus.QUEUED,
    val progress: Float = 0f,
    val etaSeconds: Long = -1L,
    val detailText: String = "En cola",
    val errorMessage: String? = null,
    val outputFilePath: String? = null,
    val outputSizeBytes: Long = 0L,
    val createdAt: Long = System.currentTimeMillis()
)

data class TrackRecord(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val artist: String,
    val formatLabel: String,
    val filePath: String,
    val sizeBytes: Long,
    val durationSec: Int,
    val thumbnailUrl: String?,
    val sourceUrl: String,
    val downloadedAt: Long = System.currentTimeMillis()
)

fun formatDuration(seconds: Int): String {
    if (seconds <= 0) return "--:--"
    val h = seconds / 3600
    val m = (seconds % 3600) / 60
    val s = seconds % 60
    return if (h > 0) String.format("%d:%02d:%02d", h, m, s) else String.format("%d:%02d", m, s)
}

fun formatFileSize(bytes: Long): String {
    if (bytes <= 0L) return ""
    val kb = bytes / 1024.0
    val mb = kb / 1024.0
    val gb = mb / 1024.0
    return when {
        gb >= 1.0 -> String.format("%.2f GB", gb)
        mb >= 1.0 -> String.format("%.1f MB", mb)
        else -> String.format("%.0f KB", kb)
    }
}

fun extractFirstUrl(raw: String): String? {
    val regex = Regex("""https?://[^\s<>"{}|\\^`\[\]]+""", RegexOption.IGNORE_CASE)
    return regex.find(raw)?.value?.trimEnd('.', ',', ';', ')', ']')
}
