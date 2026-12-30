package com.sonidodl.app

import android.app.Application
import com.sonidodl.app.data.HistoryStore
import com.sonidodl.app.data.SettingsStore
import com.sonidodl.app.engine.DownloadManager
import com.sonidodl.app.player.AudioPlayer
import com.yausername.ffmpeg.FFmpeg
import com.yausername.youtubedl_android.YoutubeDL
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface EngineInitState {
    data object Loading : EngineInitState
    data class Ready(val version: String) : EngineInitState
    data class Error(val message: String) : EngineInitState
}

class SonidoDLApp : Application() {

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    lateinit var settingsStore: SettingsStore
        private set
    lateinit var historyStore: HistoryStore
        private set
    lateinit var downloadManager: DownloadManager
        private set
    lateinit var audioPlayer: AudioPlayer
        private set

    private val _engineState = MutableStateFlow<EngineInitState>(EngineInitState.Loading)
    val engineState: StateFlow<EngineInitState> = _engineState.asStateFlow()

    override fun onCreate() {
        super.onCreate()
        instance = this

        settingsStore = SettingsStore(this)
        historyStore = HistoryStore(this)
        audioPlayer = AudioPlayer(this)
        downloadManager = DownloadManager(this, settingsStore, historyStore)

        initializeEngine()
    }

    fun initializeEngine() {
        _engineState.value = EngineInitState.Loading
        appScope.launch {
            try {
                YoutubeDL.getInstance().init(applicationContext)
                FFmpeg.getInstance().init(applicationContext)
                val ver = runCatching {
                    YoutubeDL.getInstance().versionName(applicationContext)
                }.getOrNull() ?: "integrada"
                _engineState.value = EngineInitState.Ready(ver)
            } catch (t: Throwable) {
                _engineState.value = EngineInitState.Error(
                    t.message ?: "No se pudo inicializar yt-dlp"
                )
            }
        }
    }

    fun refreshEngineVersion() {
        val ver = runCatching {
            YoutubeDL.getInstance().versionName(applicationContext)
        }.getOrNull() ?: "integrada"
        _engineState.value = EngineInitState.Ready(ver)
    }

    companion object {
        lateinit var instance: SonidoDLApp
            private set
    }
}
