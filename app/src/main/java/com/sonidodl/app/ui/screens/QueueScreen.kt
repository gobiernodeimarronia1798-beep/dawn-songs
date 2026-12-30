package com.sonidodl.app.ui.screens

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.sonidodl.app.model.DownloadStatus
import com.sonidodl.app.model.QueueItem
import com.sonidodl.app.model.formatFileSize
import com.sonidodl.app.ui.components.AppIcons
import com.sonidodl.app.ui.components.ArtworkBox
import com.sonidodl.app.ui.components.BlueCard
import com.sonidodl.app.ui.theme.SonidoColors

@Composable
fun QueueScreen(
    items: List<QueueItem>,
    onCancel: (String) -> Unit,
    onRetry: (String) -> Unit,
    onRemove: (String) -> Unit,
    onPlayPath: (String) -> Unit,
    onClearFinished: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("Cola de descargas", style = MaterialTheme.typography.headlineSmall)
                val activeCount = items.count {
                    it.status == DownloadStatus.QUEUED ||
                        it.status == DownloadStatus.PREPARING ||
                        it.status == DownloadStatus.DOWNLOADING ||
                        it.status == DownloadStatus.CONVERTING
                }
                Text(
                    text = if (activeCount > 0) "$activeCount activa(s) · ${items.size} total" else "${items.size} elemento(s)",
                    style = MaterialTheme.typography.bodySmall,
                    color = SonidoColors.BlueSoft
                )
            }
            if (items.any { it.status == DownloadStatus.COMPLETED || it.status == DownloadStatus.FAILED || it.status == DownloadStatus.CANCELLED }) {
                TextButton(onClick = onClearFinished) {
                    Text("Limpiar", color = SonidoColors.BlueSoft)
                }
            }
        }

        if (items.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = AppIcons.Queue,
                        contentDescription = null,
                        tint = SonidoColors.BlueContainer,
                        modifier = Modifier.size(64.dp)
                    )
                    Spacer(Modifier.height(12.dp))
                    Text("No hay descargas en cola", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Pega un enlace en Descargar o compártelo desde otra app.",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(items, key = { it.id }) { item ->
                    QueueItemCard(
                        item = item,
                        onCancel = { onCancel(item.id) },
                        onRetry = { onRetry(item.id) },
                        onRemove = { onRemove(item.id) },
                        onPlay = { item.outputFilePath?.let(onPlayPath) }
                    )
                }
            }
        }
    }
}

@Composable
private fun QueueItemCard(
    item: QueueItem,
    onCancel: () -> Unit,
    onRetry: () -> Unit,
    onRemove: () -> Unit,
    onPlay: () -> Unit
) {
    val isActive = item.status == DownloadStatus.PREPARING ||
        item.status == DownloadStatus.DOWNLOADING ||
        item.status == DownloadStatus.CONVERTING

    val statusColor = when (item.status) {
        DownloadStatus.COMPLETED -> SonidoColors.GreenDownload
        DownloadStatus.FAILED -> SonidoColors.ErrorRed
        DownloadStatus.CANCELLED -> SonidoColors.WarningAmber
        else -> SonidoColors.BluePrimary
    }

    BlueCard(borderColor = statusColor.copy(alpha = 0.35f)) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                ArtworkBox(url = item.thumbnailUrl, size = 48.dp, cornerRadius = 10.dp)
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.titleSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = item.artist,
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(4.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = SonidoColors.BlueContainer
                        ) {
                            Text(
                                text = item.overrides.format.label,
                                color = SonidoColors.BlueSoft,
                                style = MaterialTheme.typography.labelSmall,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                        if (item.outputSizeBytes > 0L) {
                            Text(
                                text = formatFileSize(item.outputSizeBytes),
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }

                when (item.status) {
                    DownloadStatus.QUEUED,
                    DownloadStatus.PREPARING,
                    DownloadStatus.DOWNLOADING,
                    DownloadStatus.CONVERTING -> {
                        IconButton(onClick = onCancel) {
                            Icon(AppIcons.Close, contentDescription = "Cancelar", tint = SonidoColors.WarningAmber)
                        }
                    }
                    DownloadStatus.COMPLETED -> {
                        if (item.outputFilePath != null) {
                            IconButton(onClick = onPlay) {
                                Icon(AppIcons.Play, contentDescription = "Reproducir", tint = SonidoColors.GreenDownload)
                            }
                        }
                        IconButton(onClick = onRemove) {
                            Icon(AppIcons.Delete, contentDescription = "Quitar", tint = SonidoColors.TextMuted)
                        }
                    }
                    DownloadStatus.FAILED, DownloadStatus.CANCELLED -> {
                        IconButton(onClick = onRetry) {
                            Icon(AppIcons.Refresh, contentDescription = "Reintentar", tint = SonidoColors.BluePrimary)
                        }
                        IconButton(onClick = onRemove) {
                            Icon(AppIcons.Delete, contentDescription = "Quitar", tint = SonidoColors.TextMuted)
                        }
                    }
                }
            }

            Spacer(Modifier.height(8.dp))

            if (isActive) {
                if (item.progress >= 0f) {
                    LinearProgressIndicator(
                        progress = { item.progress.coerceIn(0f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(5.dp),
                        color = SonidoColors.GreenDownload,
                        trackColor = SonidoColors.BlueContainer
                    )
                } else {
                    LinearProgressIndicator(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(5.dp),
                        color = SonidoColors.BluePrimary,
                        trackColor = SonidoColors.BlueContainer
                    )
                }
                Spacer(Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(item.detailText, style = MaterialTheme.typography.bodySmall, color = SonidoColors.BlueSoft, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                    if (item.progress >= 0f) {
                        Text(
                            "${(item.progress * 100).toInt()}%",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = SonidoColors.GreenDownload
                        )
                    }
                }
            } else {
                Text(
                    text = item.errorMessage?.let { "${item.detailText}: $it" } ?: item.detailText,
                    style = MaterialTheme.typography.bodySmall,
                    color = statusColor,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
