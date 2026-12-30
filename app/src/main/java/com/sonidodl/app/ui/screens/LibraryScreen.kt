package com.sonidodl.app.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.sonidodl.app.model.TrackRecord
import com.sonidodl.app.model.formatDuration
import com.sonidodl.app.model.formatFileSize
import com.sonidodl.app.ui.components.AppIcons
import com.sonidodl.app.ui.components.ArtworkBox
import com.sonidodl.app.ui.components.BlueCard
import com.sonidodl.app.ui.components.SelectPill
import com.sonidodl.app.ui.theme.SonidoColors

@Composable
fun LibraryScreen(
    tracks: List<TrackRecord>,
    currentTrackId: String?,
    isPlaying: Boolean,
    onPlay: (TrackRecord, List<TrackRecord>) -> Unit,
    onShare: (TrackRecord) -> Unit,
    onDelete: (trackId: String, deleteFile: Boolean) -> Unit
) {
    var query by remember { mutableStateOf("") }
    var selectedFormat by remember { mutableStateOf("TODOS") }
    var pendingDelete by remember { mutableStateOf<TrackRecord?>(null) }

    val availableFormats = remember(tracks) {
        listOf("TODOS") + tracks.map { it.formatLabel.uppercase() }.distinct().sorted()
    }

    val filtered = remember(tracks, query, selectedFormat) {
        tracks.filter { t ->
            val matchFormat = selectedFormat == "TODOS" || t.formatLabel.equals(selectedFormat, ignoreCase = true)
            val matchQuery = query.isBlank() ||
                t.title.contains(query, ignoreCase = true) ||
                t.artist.contains(query, ignoreCase = true)
            matchFormat && matchQuery
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
            Text("Biblioteca e historial", style = MaterialTheme.typography.headlineSmall)
            Text(
                "${tracks.size} pista(s) descargada(s)",
                style = MaterialTheme.typography.bodySmall,
                color = SonidoColors.BlueSoft
            )
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Buscar canción o artista…", color = SonidoColors.TextMuted) },
                leadingIcon = { Icon(AppIcons.Search, contentDescription = null, tint = SonidoColors.BlueSoft) },
                trailingIcon = {
                    if (query.isNotBlank()) {
                        IconButton(onClick = { query = "" }) {
                            Icon(AppIcons.Close, contentDescription = "Limpiar", tint = SonidoColors.TextMuted)
                        }
                    }
                },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = SonidoColors.BluePrimary,
                    unfocusedBorderColor = SonidoColors.BorderBlue,
                    focusedContainerColor = SonidoColors.Surface,
                    unfocusedContainerColor = SonidoColors.Surface
                )
            )
            if (availableFormats.size > 2) {
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    availableFormats.forEach { fmt ->
                        SelectPill(
                            label = fmt,
                            selected = selectedFormat == fmt,
                            onClick = { selectedFormat = fmt }
                        )
                    }
                }
            }
        }

        if (filtered.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = AppIcons.MusicNote,
                        contentDescription = null,
                        tint = SonidoColors.BlueContainer,
                        modifier = Modifier.size(64.dp)
                    )
                    Spacer(Modifier.height(12.dp))
                    Text(
                        if (tracks.isEmpty()) "Tu biblioteca está vacía" else "Sin resultados",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "La música que descargues aparecerá aquí lista para reproducir.",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filtered, key = { it.id }) { track ->
                    val isCurrent = track.id == currentTrackId
                    BlueCard(
                        borderColor = if (isCurrent) SonidoColors.BluePrimary else SonidoColors.BorderBlue,
                        containerColor = if (isCurrent) SonidoColors.BlueContainer.copy(alpha = 0.5f) else SonidoColors.Surface,
                        modifier = Modifier.clickable { onPlay(track, filtered) }
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            ArtworkBox(url = track.thumbnailUrl, size = 50.dp, cornerRadius = 10.dp)
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = track.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = if (isCurrent) SonidoColors.BlueSoft else SonidoColors.TextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = track.artist,
                                    style = MaterialTheme.typography.bodySmall,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(Modifier.height(4.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = SonidoColors.BlueContainer
                                    ) {
                                        Text(
                                            track.formatLabel,
                                            color = SonidoColors.BlueSoft,
                                            style = MaterialTheme.typography.labelSmall,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                    if (track.durationSec > 0) {
                                        Text(formatDuration(track.durationSec), style = MaterialTheme.typography.bodySmall)
                                    }
                                    val sz = formatFileSize(track.sizeBytes)
                                    if (sz.isNotBlank()) {
                                        Text(sz, style = MaterialTheme.typography.bodySmall)
                                    }
                                }
                            }
                            IconButton(onClick = { onPlay(track, filtered) }) {
                                Icon(
                                    imageVector = if (isCurrent && isPlaying) AppIcons.Pause else AppIcons.Play,
                                    contentDescription = "Reproducir",
                                    tint = if (isCurrent) SonidoColors.GreenDownload else SonidoColors.BluePrimary
                                )
                            }
                            IconButton(onClick = { onShare(track) }) {
                                Icon(AppIcons.Share, contentDescription = "Compartir", tint = SonidoColors.TextSecondary, modifier = Modifier.size(20.dp))
                            }
                            IconButton(onClick = { pendingDelete = track }) {
                                Icon(AppIcons.Delete, contentDescription = "Eliminar", tint = SonidoColors.TextMuted, modifier = Modifier.size(20.dp))
                            }
                        }
                    }
                }
            }
        }
    }

    pendingDelete?.let { target ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            containerColor = SonidoColors.SurfaceElevated,
            titleContentColor = SonidoColors.TextPrimary,
            textContentColor = SonidoColors.TextSecondary,
            title = { Text("Eliminar pista") },
            text = { Text("¿Quieres quitar \"${target.title}\" solo del historial o también borrar el archivo del dispositivo?") },
            confirmButton = {
                TextButton(onClick = {
                    onDelete(target.id, true)
                    pendingDelete = null
                }) {
                    Text("Borrar archivo", color = SonidoColors.ErrorRed)
                }
            },
            dismissButton = {
                Row {
                    TextButton(onClick = { pendingDelete = null }) {
                        Text("Cancelar", color = SonidoColors.TextMuted)
                    }
                    TextButton(onClick = {
                        onDelete(target.id, false)
                        pendingDelete = null
                    }) {
                        Text("Solo historial", color = SonidoColors.BlueSoft)
                    }
                }
            }
        )
    }
}
