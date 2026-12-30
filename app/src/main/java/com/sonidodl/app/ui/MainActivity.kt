package com.sonidodl.app.ui

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import com.sonidodl.app.SonidoDLApp
import com.sonidodl.app.model.DownloadStatus
import com.sonidodl.app.model.TrackRecord
import com.sonidodl.app.model.extractFirstUrl
import com.sonidodl.app.ui.components.AppIcons
import com.sonidodl.app.ui.components.FullPlayerSheet
import com.sonidodl.app.ui.components.MiniPlayerBar
import com.sonidodl.app.ui.screens.DownloadScreen
import com.sonidodl.app.ui.screens.LibraryScreen
import com.sonidodl.app.ui.screens.QueueScreen
import com.sonidodl.app.ui.screens.SettingsScreen
import com.sonidodl.app.ui.theme.SonidoColors
import com.sonidodl.app.ui.theme.SonidoDLTheme
import kotlinx.coroutines.flow.MutableStateFlow
import java.io.File

private enum class AppTab(val label: String, val icon: ImageVector) {
    DOWNLOAD("Descargar", AppIcons.Download),
    QUEUE("Cola", AppIcons.Queue),
    LIBRARY("Biblioteca", AppIcons.MusicNote),
    SETTINGS("Ajustes", AppIcons.Settings)
}

class MainActivity : ComponentActivity() {

    private val sharedUrlFlow = MutableStateFlow<String?>(null)

    private val notifPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { /* La app funciona igual si el usuario niega el permiso */ }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestNotificationPermissionIfNeeded()
        handleIncomingIntent(intent)

        setContent {
            SonidoDLTheme {
                SonidoDLMainScaffold(
                    sharedUrlFlow = sharedUrlFlow,
                    onShareTrack = ::shareTrackFile
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIncomingIntent(intent)
    }

    private fun handleIncomingIntent(intent: Intent?) {
        if (intent?.action == Intent.ACTION_SEND && intent.type?.startsWith("text/") == true) {
            val raw = intent.getStringExtra(Intent.EXTRA_TEXT) ?: return
            val extracted = extractFirstUrl(raw) ?: raw.trim()
            if (extracted.isNotBlank()) {
                sharedUrlFlow.value = extracted
            }
        }
    }

    private fun requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) {
                notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    private fun shareTrackFile(track: TrackRecord) {
        runCatching {
            val uri: Uri = if (track.filePath.startsWith("content://")) {
                Uri.parse(track.filePath)
            } else {
                val file = File(track.filePath)
                FileProvider.getUriForFile(this, "$packageName.fileprovider", file)
            }
            val send = Intent(Intent.ACTION_SEND).apply {
                type = "audio/*"
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            startActivity(Intent.createChooser(send, "Compartir audio"))
        }
    }
}

@Composable
private fun SonidoDLMainScaffold(
    sharedUrlFlow: MutableStateFlow<String?>,
    onShareTrack: (TrackRecord) -> Unit
) {
    val app = SonidoDLApp.instance
    val settings by app.settingsStore.settings.collectAsState()
    val engineState by app.engineState.collectAsState()
    val queue by app.downloadManager.queue.collectAsState()
    val tracks by app.historyStore.tracks.collectAsState()
    val playerState by app.audioPlayer.state.collectAsState()
    val incomingSharedUrl by sharedUrlFlow.collectAsState()

    var currentTab by remember { mutableStateOf(AppTab.DOWNLOAD) }
    var showFullPlayer by remember { mutableStateOf(false) }

    val activeDownloadCount = queue.count {
        it.status == DownloadStatus.QUEUED ||
            it.status == DownloadStatus.PREPARING ||
            it.status == DownloadStatus.DOWNLOADING ||
            it.status == DownloadStatus.CONVERTING
    }

    androidx.compose.runtime.LaunchedEffect(incomingSharedUrl) {
        if (incomingSharedUrl != null && currentTab != AppTab.DOWNLOAD) {
            currentTab = AppTab.DOWNLOAD
        }
    }

    Scaffold(
        containerColor = SonidoColors.Background,
        bottomBar = {
            Column(modifier = Modifier.background(SonidoColors.Background)) {
                if (playerState.currentTrack != null) {
                    MiniPlayerBar(
                        state = playerState,
                        onTogglePlay = { app.audioPlayer.togglePlayPause() },
                        onNext = { app.audioPlayer.next() },
                        onExpand = { showFullPlayer = true },
                        onClose = { app.audioPlayer.stopAndDismiss() }
                    )
                }

                NavigationBar(
                    containerColor = SonidoColors.Surface,
                    contentColor = SonidoColors.TextPrimary
                ) {
                    AppTab.entries.forEach { tab ->
                        val selected = currentTab == tab
                        NavigationBarItem(
                            selected = selected,
                            onClick = { currentTab = tab },
                            icon = {
                                if (tab == AppTab.QUEUE && activeDownloadCount > 0) {
                                    BadgedBox(
                                        badge = {
                                            Badge(
                                                containerColor = SonidoColors.GreenDownload,
                                                contentColor = SonidoColors.OnGreen
                                            ) {
                                                Text(activeDownloadCount.toString(), fontSize = 10.sp)
                                            }
                                        }
                                    ) {
                                        Icon(tab.icon, contentDescription = tab.label)
                                    }
                                } else {
                                    Icon(tab.icon, contentDescription = tab.label)
                                }
                            },
                            label = { Text(tab.label) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = SonidoColors.BluePrimary,
                                selectedTextColor = SonidoColors.BluePrimary,
                                indicatorColor = SonidoColors.BlueContainer,
                                unselectedIconColor = SonidoColors.TextMuted,
                                unselectedTextColor = SonidoColors.TextMuted
                            )
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(SonidoColors.Background)
        ) {
            when (currentTab) {
                AppTab.DOWNLOAD -> DownloadScreen(
                    settings = settings,
                    engineState = engineState,
                    incomingSharedUrl = incomingSharedUrl,
                    onConsumeSharedUrl = { sharedUrlFlow.value = null },
                    onRetryEngine = { app.initializeEngine() },
                    onEnqueue = { url, title, artist, thumb, overrides ->
                        app.downloadManager.enqueue(url, title, artist, thumb, overrides)
                    },
                    onOpenQueue = { currentTab = AppTab.QUEUE }
                )

                AppTab.QUEUE -> QueueScreen(
                    items = queue,
                    onCancel = { app.downloadManager.cancel(it) },
                    onRetry = { app.downloadManager.retry(it) },
                    onRemove = { app.downloadManager.remove(it) },
                    onPlayPath = { path ->
                        val found = tracks.firstOrNull { it.filePath == path }
                        if (found != null) {
                            app.audioPlayer.playTrack(found, tracks)
                        }
                    },
                    onClearFinished = { app.downloadManager.clearFinished() }
                )

                AppTab.LIBRARY -> LibraryScreen(
                    tracks = tracks,
                    currentTrackId = playerState.currentTrack?.id,
                    isPlaying = playerState.isPlaying,
                    onPlay = { track, list ->
                        if (playerState.currentTrack?.id == track.id) {
                            app.audioPlayer.togglePlayPause()
                        } else {
                            app.audioPlayer.playTrack(track, list)
                        }
                    },
                    onShare = onShareTrack,
                    onDelete = { id, deleteFile ->
                        if (playerState.currentTrack?.id == id) {
                            app.audioPlayer.stopAndDismiss()
                        }
                        app.historyStore.removeTrack(id, deleteFile)
                    }
                )

                AppTab.SETTINGS -> SettingsScreen(
                    settings = settings,
                    engineState = engineState,
                    onUpdateSettings = { app.settingsStore.update(it) },
                    onEngineUpdated = { app.refreshEngineVersion() }
                )
            }
        }
    }

    if (showFullPlayer && playerState.currentTrack != null) {
        FullPlayerSheet(
            state = playerState,
            onDismiss = { showFullPlayer = false },
            onTogglePlay = { app.audioPlayer.togglePlayPause() },
            onSeek = { app.audioPlayer.seekTo(it) },
            onPrev = { app.audioPlayer.previous() },
            onNext = { app.audioPlayer.next() },
            onToggleShuffle = { app.audioPlayer.toggleShuffle() },
            onCycleRepeat = { app.audioPlayer.cycleRepeat() }
        )
    }
}
