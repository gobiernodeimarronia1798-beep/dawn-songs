package com.sonidodl.app.data

import android.content.Context
import com.sonidodl.app.model.AppSettings
import com.sonidodl.app.model.AudioFormat
import com.sonidodl.app.model.AudioQuality
import com.sonidodl.app.model.ChannelMode
import com.sonidodl.app.model.FilenamePreset
import com.sonidodl.app.model.SampleRate
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class SettingsStore(context: Context) {

    private val prefs = context.getSharedPreferences("sonidodl_settings", Context.MODE_PRIVATE)

    private val _settings = MutableStateFlow(load())
    val settings: StateFlow<AppSettings> = _settings.asStateFlow()

    private fun load(): AppSettings = AppSettings(
        format = AudioFormat.fromId(prefs.getString("format", AudioFormat.M4A.id) ?: AudioFormat.M4A.id),
        quality = AudioQuality.fromId(prefs.getString("quality", AudioQuality.BEST.id) ?: AudioQuality.BEST.id),
        sampleRate = SampleRate.fromId(prefs.getString("sample_rate", SampleRate.AUTO.id) ?: SampleRate.AUTO.id),
        channels = ChannelMode.fromId(prefs.getString("channels", ChannelMode.AUTO.id) ?: ChannelMode.AUTO.id),
        embedMetadata = prefs.getBoolean("embed_metadata", true),
        embedThumbnail = prefs.getBoolean("embed_thumbnail", true),
        normalizeAudio = prefs.getBoolean("normalize_audio", false),
        convertCoverToJpg = prefs.getBoolean("convert_cover_jpg", true),
        allowPlaylists = prefs.getBoolean("allow_playlists", true),
        subfolderPerPlaylist = prefs.getBoolean("subfolder_playlist", true),
        skipExistingWithArchive = prefs.getBoolean("skip_archive", false),
        removeSponsorMusicOfftopic = prefs.getBoolean("sponsor_music", false),
        splitChapters = prefs.getBoolean("split_chapters", false),
        restrictFilenames = prefs.getBoolean("restrict_filenames", false),
        customAudioFormatSelector = prefs.getString("custom_format_selector", "") ?: "",
        filenamePreset = FilenamePreset.fromId(
            prefs.getString("filename_preset", FilenamePreset.ARTIST_TITLE.id) ?: FilenamePreset.ARTIST_TITLE.id
        ),
        customFilenameTemplate = prefs.getString(
            "custom_filename_template",
            FilenamePreset.ARTIST_TITLE.template
        ) ?: FilenamePreset.ARTIST_TITLE.template,
        storageSubfolder = prefs.getString("storage_subfolder", "Dawn Songs") ?: "Dawn Songs",
        customArgs = prefs.getString("custom_args", "") ?: "",
        concurrentLimit = prefs.getInt("concurrent_limit", 1).coerceIn(1, 3),
        autoFetchOnShare = prefs.getBoolean("auto_fetch_share", true),
        autoDownloadOnShare = prefs.getBoolean("auto_download_share", false),
        useNightlyUpdates = prefs.getBoolean("use_nightly", false)
    )

    fun update(transform: (AppSettings) -> AppSettings) {
        val next = transform(_settings.value)
        _settings.value = next
        save(next)
    }

    private fun save(s: AppSettings) {
        prefs.edit()
            .putString("format", s.format.id)
            .putString("quality", s.quality.id)
            .putString("sample_rate", s.sampleRate.id)
            .putString("channels", s.channels.id)
            .putBoolean("embed_metadata", s.embedMetadata)
            .putBoolean("embed_thumbnail", s.embedThumbnail)
            .putBoolean("normalize_audio", s.normalizeAudio)
            .putBoolean("convert_cover_jpg", s.convertCoverToJpg)
            .putBoolean("allow_playlists", s.allowPlaylists)
            .putBoolean("subfolder_playlist", s.subfolderPerPlaylist)
            .putBoolean("skip_archive", s.skipExistingWithArchive)
            .putBoolean("sponsor_music", s.removeSponsorMusicOfftopic)
            .putBoolean("split_chapters", s.splitChapters)
            .putBoolean("restrict_filenames", s.restrictFilenames)
            .putString("custom_format_selector", s.customAudioFormatSelector)
            .putString("filename_preset", s.filenamePreset.id)
            .putString("custom_filename_template", s.customFilenameTemplate)
            .putString("storage_subfolder", s.storageSubfolder.ifBlank { "Dawn Songs" })
            .putString("custom_args", s.customArgs)
            .putInt("concurrent_limit", s.concurrentLimit.coerceIn(1, 3))
            .putBoolean("auto_fetch_share", s.autoFetchOnShare)
            .putBoolean("auto_download_share", s.autoDownloadOnShare)
            .putBoolean("use_nightly", s.useNightlyUpdates)
            .apply()
    }
}
