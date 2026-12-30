package com.sonidodl.app.engine

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.sonidodl.app.R
import com.sonidodl.app.SonidoDLApp
import com.sonidodl.app.model.DownloadStatus
import com.sonidodl.app.ui.MainActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class DownloadService : Service() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private lateinit var notifManager: NotificationManager

    override fun onCreate() {
        super.onCreate()
        notifManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        ensureChannel()

        val initial = buildNotification("Preparando descargas…", "Dawn Songs activo", 0, true)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(NOTIF_ID, initial, ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC)
        } else {
            startForeground(NOTIF_ID, initial)
        }

        scope.launch {
            SonidoDLApp.instance.downloadManager.queue.collectLatest { items ->
                val active = items.firstOrNull {
                    it.status == DownloadStatus.PREPARING ||
                        it.status == DownloadStatus.DOWNLOADING ||
                        it.status == DownloadStatus.CONVERTING
                }
                val queuedCount = items.count { it.status == DownloadStatus.QUEUED }

                if (active == null && queuedCount == 0) {
                    stopForeground(STOP_FOREGROUND_REMOVE)
                    stopSelf()
                } else if (active != null) {
                    val indeterminate = active.progress < 0f || active.status == DownloadStatus.PREPARING
                    val pct = if (active.progress >= 0f) (active.progress * 100).toInt().coerceIn(0, 100) else 0
                    val extra = if (queuedCount > 0) " (+$queuedCount en cola)" else ""
                    val notif = buildNotification(
                        title = active.title,
                        text = "${active.detailText}$extra",
                        progress = pct,
                        indeterminate = indeterminate,
                        cancelId = active.id
                    )
                    notifManager.notify(NOTIF_ID, notif)
                }
            }
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_CANCEL) {
            val id = intent.getStringExtra(EXTRA_ITEM_ID)
            if (!id.isNullOrBlank()) {
                SonidoDLApp.instance.downloadManager.cancel(id)
            }
        }
        return START_NOT_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        scope.cancel()
        super.onDestroy()
    }

    private fun ensureChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val ch = NotificationChannel(
                CHANNEL_ID,
                getString(R.string.notif_channel_name),
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = getString(R.string.notif_channel_desc)
                setShowBadge(false)
            }
            notifManager.createNotificationChannel(ch)
        }
    }

    private fun buildNotification(
        title: String,
        text: String,
        progress: Int,
        indeterminate: Boolean,
        cancelId: String? = null
    ) = NotificationCompat.Builder(this, CHANNEL_ID)
        .setSmallIcon(R.drawable.ic_stat_music)
        .setContentTitle(title)
        .setContentText(text)
        .setOngoing(true)
        .setOnlyAlertOnce(true)
        .setColor(0xFF22C55E.toInt())
        .setProgress(100, progress, indeterminate)
        .setContentIntent(
            PendingIntent.getActivity(
                this,
                0,
                Intent(this, MainActivity::class.java),
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
            )
        )
        .apply {
            if (cancelId != null) {
                val cancelIntent = Intent(this@DownloadService, DownloadService::class.java).apply {
                    action = ACTION_CANCEL
                    putExtra(EXTRA_ITEM_ID, cancelId)
                }
                val pi = PendingIntent.getService(
                    this@DownloadService,
                    cancelId.hashCode(),
                    cancelIntent,
                    PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
                )
                addAction(0, "Cancelar", pi)
            }
        }
        .build()

    companion object {
        private const val CHANNEL_ID = "sonidodl_downloads"
        private const val NOTIF_ID = 1001
        private const val ACTION_CANCEL = "com.sonidodl.app.CANCEL_DOWNLOAD"
        private const val EXTRA_ITEM_ID = "item_id"

        fun start(context: Context) {
            val intent = Intent(context, DownloadService::class.java)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                runCatching { context.startForegroundService(intent) }
            } else {
                runCatching { context.startService(intent) }
            }
        }
    }
}
