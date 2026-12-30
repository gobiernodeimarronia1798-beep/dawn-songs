package com.sonidodl.app.ui.screens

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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.sonidodl.app.EngineInitState
import com.sonidodl.app.engine.MusicEngine
import com.sonidodl.app.model.AppSettings
import com.sonidodl.app.model.AudioFormat
import com.sonidodl.app.model.AudioQuality
import com.sonidodl.app.model.ChannelMode
import com.sonidodl.app.model.FilenamePreset
import com.sonidodl.app.model.SampleRate
import com.sonidodl.app.ui.components.AppIcons
import com.sonidodl.app.ui.components.BlueCard
import com.sonidodl.app.ui.components.SelectPill
import com.sonidodl.app.ui.theme.SonidoColors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun SettingsScreen(
    settings: AppSettings,
    engineState: EngineInitState,
    onUpdateSettings: ((AppSettings) -> AppSettings) -> Unit,
    onEngineUpdated: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var updating by remember { mutableStateOf(false) }
    var updateResult by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Column {
            Text("Personalización avanzada", style = MaterialTheme.typography.headlineSmall)
            Text(
                "Control total sobre formatos, FFmpeg, nombres y yt-dlp",
                style = MaterialTheme.typography.bodySmall,
                color = SonidoColors.BlueSoft
            )
        }

        // 1. Formato y calidad
        BlueCard {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SectionHeader("Formato y calidad por defecto")

                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AudioFormat.entries.forEach { fmt ->
                        SelectPill(
                            label = if (fmt.lossless) "${fmt.label} ★" else fmt.label,
                            selected = settings.format == fmt,
                            onClick = { onUpdateSettings { it.copy(format = fmt) } }
                        )
                    }
                }

                Text("Bitrate / VBR (formatos con pérdida)", style = MaterialTheme.typography.labelMedium)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AudioQuality.entries.forEach { q ->
                        SelectPill(
                            label = q.label,
                            selected = settings.quality == q,
                            onClick = { onUpdateSettings { it.copy(quality = q) } }
                        )
                    }
                }

                Text("Frecuencia de muestreo (FFmpeg)", style = MaterialTheme.typography.labelMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SampleRate.entries.forEach { sr ->
                        SelectPill(
                            label = sr.label,
                            selected = settings.sampleRate == sr,
                            onClick = { onUpdateSettings { it.copy(sampleRate = sr) } }
                        )
                    }
                }

                Text("Canales de audio", style = MaterialTheme.typography.labelMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ChannelMode.entries.forEach { ch ->
                        SelectPill(
                            label = ch.label,
                            selected = settings.channels == ch,
                            onClick = { onUpdateSettings { it.copy(channels = ch) } }
                        )
                    }
                }

                SettingTextField(
                    value = settings.customAudioFormatSelector,
                    onValueChange = { v -> onUpdateSettings { it.copy(customAudioFormatSelector = v) } },
                    label = "Selector de stream (-f) opcional",
                    placeholder = "bestaudio/best"
                )
            }
        }

        // 2. Metadatos y procesamiento FFmpeg
        BlueCard {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SectionHeader("Metadatos y procesamiento")

                SettingSwitch(
                    title = "Incrustar metadatos",
                    subtitle = "Título, artista, álbum y año (--embed-metadata)",
                    checked = settings.embedMetadata
                ) { v -> onUpdateSettings { it.copy(embedMetadata = v) } }

                SettingSwitch(
                    title = "Incrustar carátula",
                    subtitle = "Agrega la portada dentro del audio (--embed-thumbnail)",
                    checked = settings.embedThumbnail
                ) { v -> onUpdateSettings { it.copy(embedThumbnail = v) } }

                SettingSwitch(
                    title = "Convertir portada a JPG",
                    subtitle = "Mejor compatibilidad con reproductores Android",
                    checked = settings.convertCoverToJpg
                ) { v -> onUpdateSettings { it.copy(convertCoverToJpg = v) } }

                SettingSwitch(
                    title = "Normalizar volumen (loudnorm)",
                    subtitle = "Nivelación EBU R128 mediante FFmpeg",
                    checked = settings.normalizeAudio
                ) { v -> onUpdateSettings { it.copy(normalizeAudio = v) } }

                SettingSwitch(
                    title = "Dividir por capítulos",
                    subtitle = "Crea un archivo por capítulo si existe (--split-chapters)",
                    checked = settings.splitChapters
                ) { v -> onUpdateSettings { it.copy(splitChapters = v) } }

                SettingSwitch(
                    title = "Omitir partes no musicales",
                    subtitle = "SponsorBlock music_offtopic (--sponsorblock-remove)",
                    checked = settings.removeSponsorMusicOfftopic
                ) { v -> onUpdateSettings { it.copy(removeSponsorMusicOfftopic = v) } }
            }
        }

        // 3. Playlists, nombres y almacenamiento
        BlueCard {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SectionHeader("Playlists y nombres de archivo")

                SettingSwitch(
                    title = "Permitir listas de reproducción",
                    subtitle = "Descarga todas las pistas cuando el enlace es una playlist",
                    checked = settings.allowPlaylists
                ) { v -> onUpdateSettings { it.copy(allowPlaylists = v) } }

                SettingSwitch(
                    title = "Subcarpeta por playlist",
                    subtitle = "Agrupa las canciones dentro de una carpeta con el nombre de la lista",
                    checked = settings.subfolderPerPlaylist
                ) { v -> onUpdateSettings { it.copy(subfolderPerPlaylist = v) } }

                SettingSwitch(
                    title = "Omitir duplicados (archivo)",
                    subtitle = "Guarda IDs ya descargados (--download-archive)",
                    checked = settings.skipExistingWithArchive
                ) { v -> onUpdateSettings { it.copy(skipExistingWithArchive = v) } }

                SettingSwitch(
                    title = "Nombres compatibles (ASCII)",
                    subtitle = "Evita espacios y símbolos especiales (--restrict-filenames)",
                    checked = settings.restrictFilenames
                ) { v -> onUpdateSettings { it.copy(restrictFilenames = v) } }

                Text("Plantilla de nombre", style = MaterialTheme.typography.labelMedium)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilenamePreset.entries.forEach { preset ->
                        SelectPill(
                            label = preset.label,
                            selected = settings.filenamePreset == preset,
                            onClick = { onUpdateSettings { it.copy(filenamePreset = preset) } }
                        )
                    }
                }

                if (settings.filenamePreset == FilenamePreset.CUSTOM) {
                    SettingTextField(
                        value = settings.customFilenameTemplate,
                        onValueChange = { v -> onUpdateSettings { it.copy(customFilenameTemplate = v) } },
                        label = "Plantilla personalizada (-o)",
                        placeholder = "%(artist,uploader)s - %(title)s.%(ext)s"
                    )
                    Text(
                        "Variables útiles: %(title)s, %(artist,uploader)s, %(album)s, %(playlist_index)02d, %(ext)s",
                        style = MaterialTheme.typography.bodySmall,
                        color = SonidoColors.TextMuted
                    )
                }

                SettingTextField(
                    value = settings.storageSubfolder,
                    onValueChange = { v -> onUpdateSettings { it.copy(storageSubfolder = v) } },
                    label = "Subcarpeta dentro de Música/",
                    placeholder = "Dawn Songs"
                )
            }
        }

        // 4. Compartir y concurrencia
        BlueCard {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SectionHeader("Compartir y rendimiento")

                SettingSwitch(
                    title = "Analizar al compartir enlace",
                    subtitle = "Muestra portada y título automáticamente al recibir un enlace",
                    checked = settings.autoFetchOnShare
                ) { v -> onUpdateSettings { it.copy(autoFetchOnShare = v) } }

                SettingSwitch(
                    title = "Descargar al instante al compartir",
                    subtitle = "Inicia la descarga directamente con tus ajustes actuales",
                    checked = settings.autoDownloadOnShare
                ) { v -> onUpdateSettings { it.copy(autoDownloadOnShare = v) } }

                Text("Descargas simultáneas", style = MaterialTheme.typography.labelMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(1, 2, 3).forEach { n ->
                        SelectPill(
                            label = if (n == 1) "1 (Ligero)" else "$n a la vez",
                            selected = settings.concurrentLimit == n,
                            onClick = { onUpdateSettings { it.copy(concurrentLimit = n) } }
                        )
                    }
                }
            }
        }

        // 5. Avanzado & Actualización de yt-dlp
        BlueCard(borderColor = SonidoColors.BluePrimary.copy(alpha = 0.45f)) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SectionHeader("Motor yt-dlp y flags globales")

                val versionLabel = when (engineState) {
                    is EngineInitState.Ready -> "Versión instalada: ${engineState.version}"
                    is EngineInitState.Loading -> "Inicializando motor…"
                    is EngineInitState.Error -> "Error: ${engineState.message}"
                }
                Text(versionLabel, style = MaterialTheme.typography.bodySmall, color = SonidoColors.BlueSoft)

                SettingTextField(
                    value = settings.customArgs,
                    onValueChange = { v -> onUpdateSettings { it.copy(customArgs = v) } },
                    label = "Argumentos extra globales de yt-dlp",
                    placeholder = "--sleep-interval 1 --retries 5"
                )

                SettingSwitch(
                    title = "Usar canal Nightly",
                    subtitle = "Actualizaciones más frecuentes de yt-dlp",
                    checked = settings.useNightlyUpdates
                ) { v -> onUpdateSettings { it.copy(useNightlyUpdates = v) } }

                Button(
                    onClick = {
                        updating = true
                        updateResult = null
                        scope.launch {
                            val msg = withContext(Dispatchers.IO) {
                                runCatching {
                                    MusicEngine.updateEngine(context, settings.useNightlyUpdates)
                                }.getOrElse { "Error al actualizar: ${it.message}" }
                            }
                            updateResult = msg
                            updating = false
                            onEngineUpdated()
                        }
                    },
                    enabled = !updating,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SonidoColors.BluePrimary,
                        contentColor = SonidoColors.Background
                    )
                ) {
                    if (updating) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp,
                            color = SonidoColors.Background
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("Actualizando yt-dlp…", fontWeight = FontWeight.Bold)
                    } else {
                        Icon(AppIcons.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Actualizar yt-dlp ahora", fontWeight = FontWeight.Bold)
                    }
                }

                updateResult?.let { msg ->
                    Text(
                        text = msg,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (msg.startsWith("Error")) SonidoColors.ErrorRed else SonidoColors.GreenDownload
                    )
                }

                Text(
                    "Nota: yt-dlp solo admite fuentes sin DRM. Úsalo únicamente con audio que tengas derecho a descargar.",
                    style = MaterialTheme.typography.bodySmall,
                    color = SonidoColors.TextMuted
                )
            }
        }

        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun SectionHeader(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        color = SonidoColors.BlueSoft
    )
}

@Composable
private fun SettingSwitch(
    title: String,
    subtitle: String,
    checked: Boolean,
    onChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
            Text(title, style = MaterialTheme.typography.bodyMedium)
            Text(subtitle, style = MaterialTheme.typography.bodySmall)
        }
        Switch(checked = checked, onCheckedChange = onChange, colors = blueSwitchColors())
    }
}

@Composable
private fun SettingTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        placeholder = { Text(placeholder, color = SonidoColors.TextMuted) },
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = SonidoColors.BluePrimary,
            unfocusedBorderColor = SonidoColors.BorderBlue,
            focusedLabelColor = SonidoColors.BlueSoft,
            unfocusedLabelColor = SonidoColors.TextMuted,
            focusedContainerColor = SonidoColors.SurfaceElevated,
            unfocusedContainerColor = SonidoColors.SurfaceElevated
        )
    )
}
