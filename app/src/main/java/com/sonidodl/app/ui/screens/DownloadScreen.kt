package com.sonidodl.app.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.sonidodl.app.EngineInitState
import com.sonidodl.app.engine.MusicEngine
import com.sonidodl.app.model.AppSettings
import com.sonidodl.app.model.AudioFormat
import com.sonidodl.app.model.AudioQuality
import com.sonidodl.app.model.ChannelMode
import com.sonidodl.app.model.DownloadOverrides
import com.sonidodl.app.model.MediaPreview
import com.sonidodl.app.model.SampleRate
import com.sonidodl.app.model.extractFirstUrl
import com.sonidodl.app.model.formatDuration
import com.sonidodl.app.ui.components.AppIcons
import com.sonidodl.app.ui.components.ArtworkBox
import com.sonidodl.app.ui.components.BlueCard
import com.sonidodl.app.ui.components.GreenDownloadButton
import com.sonidodl.app.ui.components.SelectPill
import com.sonidodl.app.ui.theme.SonidoColors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun DownloadScreen(
    settings: AppSettings,
    engineState: EngineInitState,
    incomingSharedUrl: String?,
    onConsumeSharedUrl: () -> Unit,
    onRetryEngine: () -> Unit,
    onEnqueue: (url: String, title: String, artist: String, thumb: String?, overrides: DownloadOverrides) -> Unit,
    onOpenQueue: () -> Unit
) {
    val clipboard = LocalClipboardManager.current
    val scope = rememberCoroutineScope()

    var urlText by remember { mutableStateOf("") }
    var format by remember(settings.format) { mutableStateOf(settings.format) }
    var quality by remember(settings.quality) { mutableStateOf(settings.quality) }
    var sampleRate by remember(settings.sampleRate) { mutableStateOf(settings.sampleRate) }
    var channels by remember(settings.channels) { mutableStateOf(settings.channels) }
    var isPlaylist by remember(settings.allowPlaylists) { mutableStateOf(settings.allowPlaylists) }
    var playlistItems by remember { mutableStateOf("") }
    var embedMetadata by remember(settings.embedMetadata) { mutableStateOf(settings.embedMetadata) }
    var embedThumbnail by remember(settings.embedThumbnail) { mutableStateOf(settings.embedThumbnail) }
    var customArgs by remember(settings.customArgs) { mutableStateOf(settings.customArgs) }
    var showAdvanced by remember { mutableStateOf(false) }

    var preview by remember { mutableStateOf<MediaPreview?>(null) }
    var fetching by remember { mutableStateOf(false) }
    var errorText by remember { mutableStateOf<String?>(null) }
    var feedbackText by remember { mutableStateOf<String?>(null) }

    fun currentOverrides() = DownloadOverrides(
        format = format,
        quality = quality,
        isPlaylist = isPlaylist,
        playlistItems = playlistItems.trim(),
        sampleRate = sampleRate,
        channels = channels,
        embedMetadata = embedMetadata,
        embedThumbnail = embedThumbnail,
        customArgs = customArgs.trim()
    )

    fun startFetch(targetUrl: String) {
        val clean = extractFirstUrl(targetUrl) ?: targetUrl.trim()
        if (clean.isBlank()) return
        fetching = true
        errorText = null
        feedbackText = null
        preview = null
        scope.launch {
            try {
                val result = withContext(Dispatchers.IO) {
                    MusicEngine.fetchPreview(clean, isPlaylist)
                }
                preview = result
            } catch (t: Throwable) {
                errorText = t.message?.take(200) ?: "No se pudo analizar el enlace"
            } finally {
                fetching = false
            }
        }
    }

    fun startDownload(targetUrl: String) {
        val clean = extractFirstUrl(targetUrl) ?: targetUrl.trim()
        if (clean.isBlank()) {
            errorText = "Pega un enlace válido primero"
            return
        }
        val p = preview
        onEnqueue(
            clean,
            p?.title ?: "Audio desde enlace",
            p?.artist ?: "Analizando con yt-dlp…",
            p?.thumbnailUrl,
            currentOverrides()
        )
        feedbackText = "Añadido a la cola de descargas"
        errorText = null
    }

    LaunchedEffect(incomingSharedUrl, engineState) {
        if (!incomingSharedUrl.isNullOrBlank()) {
            urlText = incomingSharedUrl
            if (settings.autoDownloadOnShare && engineState is EngineInitState.Ready) {
                startDownload(incomingSharedUrl)
                onConsumeSharedUrl()
                onOpenQueue()
            } else if (settings.autoFetchOnShare && engineState is EngineInitState.Ready) {
                startFetch(incomingSharedUrl)
                onConsumeSharedUrl()
            } else {
                onConsumeSharedUrl()
            }
        }
    }

    val engineReady = engineState is EngineInitState.Ready

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Cabecera
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("Dawn Songs", style = MaterialTheme.typography.headlineSmall)
                Text(
                    "Solo música · Motor yt-dlp + FFmpeg",
                    style = MaterialTheme.typography.bodySmall,
                    color = SonidoColors.BlueSoft
                )
            }
            EngineBadge(engineState = engineState, onRetry = onRetryEngine)
        }

        // Tarjeta de enlace
        BlueCard(borderColor = SonidoColors.BluePrimary.copy(alpha = 0.4f)) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Enlace de audio o playlist", style = MaterialTheme.typography.titleSmall)
                OutlinedTextField(
                    value = urlText,
                    onValueChange = {
                        urlText = it
                        errorText = null
                        feedbackText = null
                    },
                    placeholder = {
                        Text("Pega aquí el enlace (sin DRM)…", color = SonidoColors.TextMuted)
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    trailingIcon = {
                        Row {
                            if (urlText.isNotBlank()) {
                                IconButton(onClick = {
                                    urlText = ""
                                    preview = null
                                    errorText = null
                                    feedbackText = null
                                }) {
                                    Icon(AppIcons.Close, contentDescription = "Limpiar", tint = SonidoColors.TextMuted)
                                }
                            } else {
                                IconButton(onClick = {
                                    val clip = clipboard.getText()?.text ?: ""
                                    val found = extractFirstUrl(clip) ?: clip.trim()
                                    if (found.isNotBlank()) {
                                        urlText = found
                                        errorText = null
                                    }
                                }) {
                                    Icon(AppIcons.Paste, contentDescription = "Pegar", tint = SonidoColors.BlueSoft)
                                }
                            }
                        }
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = SonidoColors.BluePrimary,
                        unfocusedBorderColor = SonidoColors.BorderBlue,
                        focusedContainerColor = SonidoColors.SurfaceElevated,
                        unfocusedContainerColor = SonidoColors.SurfaceElevated,
                        cursorColor = SonidoColors.BluePrimary,
                        focusedTextColor = SonidoColors.TextPrimary,
                        unfocusedTextColor = SonidoColors.TextPrimary
                    )
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { startFetch(urlText) },
                        enabled = engineReady && !fetching && urlText.isNotBlank(),
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SonidoColors.BluePrimary,
                            contentColor = SonidoColors.Background,
                            disabledContainerColor = SonidoColors.BlueContainer,
                            disabledContentColor = SonidoColors.TextMuted
                        )
                    ) {
                        if (fetching) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                strokeWidth = 2.dp,
                                color = SonidoColors.Background
                            )
                            Spacer(Modifier.width(8.dp))
                            Text("Analizando…", fontWeight = FontWeight.SemiBold)
                        } else {
                            Icon(AppIcons.Search, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Vista previa", fontWeight = FontWeight.SemiBold)
                        }
                    }

                    Button(
                        onClick = {
                            val clip = clipboard.getText()?.text ?: ""
                            val found = extractFirstUrl(clip) ?: clip.trim()
                            if (found.isNotBlank()) {
                                urlText = found
                                errorText = null
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SonidoColors.SurfaceElevated,
                            contentColor = SonidoColors.BlueSoft
                        ),
                        border = BorderStroke(1.dp, SonidoColors.BorderBlue)
                    ) {
                        Icon(AppIcons.Paste, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Pegar")
                    }
                }
            }
        }

        // Vista previa de metadatos
        preview?.let { info ->
            BlueCard(
                containerColor = SonidoColors.SurfaceElevated,
                borderColor = SonidoColors.BluePrimary.copy(alpha = 0.5f)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ArtworkBox(url = info.thumbnailUrl, size = 68.dp, cornerRadius = 14.dp)
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = info.title,
                            style = MaterialTheme.typography.titleSmall,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.height(3.dp))
                        Text(
                            text = info.artist,
                            style = MaterialTheme.typography.bodySmall,
                            color = SonidoColors.BlueSoft,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.height(5.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (info.isPlaylist) {
                                TagPill("Playlist · ${info.itemCount} pistas", SonidoColors.BluePrimary)
                            } else if (info.durationSec > 0) {
                                TagPill(formatDuration(info.durationSec), SonidoColors.BluePrimary)
                            }
                            if (info.extractor.isNotBlank()) {
                                TagPill(info.extractor, SonidoColors.TextMuted)
                            }
                        }
                    }
                }
            }
        }

        // Personalización rápida de formato y calidad
        BlueCard {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Formato de audio", style = MaterialTheme.typography.titleSmall)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AudioFormat.entries.forEach { fmt ->
                        SelectPill(
                            label = if (fmt.lossless) "${fmt.label} ★" else fmt.label,
                            selected = format == fmt,
                            onClick = { format = fmt }
                        )
                    }
                }

                if (!format.lossless && format != AudioFormat.ORIGINAL) {
                    Text("Calidad / Bitrate", style = MaterialTheme.typography.titleSmall)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AudioQuality.entries.forEach { q ->
                            SelectPill(
                                label = q.label,
                                selected = quality == q,
                                onClick = { quality = q }
                            )
                        }
                    }
                } else {
                    Text(
                        text = if (format.lossless) {
                            "Formato sin pérdida: conserva la máxima fidelidad disponible."
                        } else {
                            "Descarga el flujo de audio original sin recodificar."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = SonidoColors.BlueSoft
                    )
                }

                // Toggles rápidos
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Descargar playlist completa", style = MaterialTheme.typography.bodyMedium)
                        Text("Si el enlace contiene varias pistas", style = MaterialTheme.typography.bodySmall)
                    }
                    Switch(
                        checked = isPlaylist,
                        onCheckedChange = { isPlaylist = it },
                        colors = blueSwitchColors()
                    )
                }

                AnimatedVisibility(visible = isPlaylist) {
                    OutlinedTextField(
                        value = playlistItems,
                        onValueChange = { playlistItems = it },
                        label = { Text("Rango opcional (ej: 1-10 o 1,3,5)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = SonidoColors.BluePrimary,
                            unfocusedBorderColor = SonidoColors.BorderBlue,
                            focusedLabelColor = SonidoColors.BlueSoft,
                            unfocusedLabelColor = SonidoColors.TextMuted
                        )
                    )
                }

                // Desplegable de opciones rápidas extra
                Text(
                    text = if (showAdvanced) "▾ Ocultar personalización extra" else "▸ Más personalización (FFmpeg, portada, flags)",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = SonidoColors.BlueSoft,
                    modifier = Modifier
                        .clickable { showAdvanced = !showAdvanced }
                        .padding(vertical = 4.dp)
                )

                AnimatedVisibility(visible = showAdvanced) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Frecuencia de muestreo", style = MaterialTheme.typography.labelMedium)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            SampleRate.entries.forEach { sr ->
                                SelectPill(
                                    label = sr.label,
                                    selected = sampleRate == sr,
                                    onClick = { sampleRate = sr }
                                )
                            }
                        }

                        Text("Canales", style = MaterialTheme.typography.labelMedium)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            ChannelMode.entries.forEach { ch ->
                                SelectPill(
                                    label = ch.label,
                                    selected = channels == ch,
                                    onClick = { channels = ch }
                                )
                            }
                        }

                        MiniToggle("Incrustar metadatos (artista, título, álbum)", embedMetadata) {
                            embedMetadata = it
                        }
                        MiniToggle("Incrustar carátula / portada", embedThumbnail) {
                            embedThumbnail = it
                        }

                        OutlinedTextField(
                            value = customArgs,
                            onValueChange = { customArgs = it },
                            label = { Text("Flags extra de yt-dlp (solo esta descarga)") },
                            placeholder = { Text("--sleep-interval 2") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = SonidoColors.BluePrimary,
                                unfocusedBorderColor = SonidoColors.BorderBlue,
                                focusedLabelColor = SonidoColors.BlueSoft,
                                unfocusedLabelColor = SonidoColors.TextMuted
                            )
                        )
                    }
                }
            }
        }

        // Botón principal VERDE de descarga
        GreenDownloadButton(
            text = when {
                !engineReady -> "Preparando yt-dlp…"
                preview?.isPlaylist == true && isPlaylist -> "DESCARGAR PLAYLIST (${format.label})"
                else -> "DESCARGAR AUDIO (${format.label})"
            },
            enabled = engineReady && urlText.isNotBlank(),
            onClick = { startDownload(urlText) }
        )

        if (feedbackText != null) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = feedbackText!!,
                    color = SonidoColors.GreenDownload,
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold)
                )
                TextButton(onClick = onOpenQueue) {
                    Text("Ver cola", color = SonidoColors.BlueSoft)
                }
            }
        }

        if (errorText != null) {
            BlueCard(
                containerColor = SonidoColors.ErrorRed.copy(alpha = 0.12f),
                borderColor = SonidoColors.ErrorRed.copy(alpha = 0.5f)
            ) {
                Text(
                    text = errorText!!,
                    color = SonidoColors.ErrorRed,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(12.dp)
                )
            }
        }

        Spacer(Modifier.height(6.dp))
    }
}

@Composable
private fun EngineBadge(engineState: EngineInitState, onRetry: () -> Unit) {
    val (label, color) = when (engineState) {
        is EngineInitState.Loading -> "Iniciando…" to SonidoColors.WarningAmber
        is EngineInitState.Ready -> "yt-dlp listo" to SonidoColors.GreenDownload
        is EngineInitState.Error -> "Reintentar" to SonidoColors.ErrorRed
    }
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = color.copy(alpha = 0.15f),
        border = BorderStroke(1.dp, color.copy(alpha = 0.5f)),
        modifier = if (engineState is EngineInitState.Error) Modifier.clickable(onClick = onRetry) else Modifier
    ) {
        Text(
            text = label,
            color = color,
            style = MaterialTheme.typography.labelSmall,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
        )
    }
}

@Composable
private fun TagPill(text: String, color: androidx.compose.ui.graphics.Color) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = color.copy(alpha = 0.18f)
    ) {
        Text(
            text = text,
            color = color,
            style = MaterialTheme.typography.labelSmall,
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
        )
    }
}

@Composable
private fun MiniToggle(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onChange, colors = blueSwitchColors())
    }
}

@Composable
fun blueSwitchColors() = SwitchDefaults.colors(
    checkedThumbColor = SonidoColors.Background,
    checkedTrackColor = SonidoColors.BluePrimary,
    uncheckedThumbColor = SonidoColors.TextMuted,
    uncheckedTrackColor = SonidoColors.SurfaceElevated,
    uncheckedBorderColor = SonidoColors.BorderBlue
)
