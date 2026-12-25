package com.kunto.customstudio

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Intent
import android.net.VpnService
import android.os.Build
import android.os.ParcelFileDescriptor

/**
 * Android VPN lifecycle shell.
 * A real SSH/UDP/DNS/V2Ray engine must consume the TUN file descriptor and
 * forward packets to a configured remote server. This class deliberately
 * does not report CONNECTED until such an engine is integrated.
 */
class KuntoVpnService : VpnService() {
    private var tun: ParcelFileDescriptor? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_DISCONNECT) {
            tun?.close()
            tun = null
            stopForeground(STOP_FOREGROUND_REMOVE)
            stopSelf()
            return START_NOT_STICKY
        }
        startForeground(NOTIFICATION_ID, notification("Tunnel engine belum dikonfigurasi"))
        // Do not establish a black-hole TUN interface: without packet forwarding
        // it would break device connectivity while pretending to be connected.
        return START_NOT_STICKY
    }

    private fun notification(message: String): Notification {
        val channelId = "kunto_vpn"
        val manager = getSystemService(NotificationManager::class.java)
        if (Build.VERSION.SDK_INT >= 26) {
            manager.createNotificationChannel(NotificationChannel(
                channelId, "Kunto VPN", NotificationManager.IMPORTANCE_LOW
            ))
        }
        val disconnect = PendingIntent.getService(
            this, 1, Intent(this, KuntoVpnService::class.java).setAction(ACTION_DISCONNECT),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        return if (Build.VERSION.SDK_INT >= 26) {
            Notification.Builder(this, channelId)
        } else Notification.Builder(this)
        .setContentTitle("Kunto Custom Studio")
        .setContentText(message)
        .setSmallIcon(android.R.drawable.stat_sys_warning)
        .addAction(Notification.Action.Builder(null, "Disconnect", disconnect).build())
        .setOngoing(true).build()
    }

    override fun onDestroy() {
        tun?.close()
        tun = null
        super.onDestroy()
    }

    companion object {
        const val ACTION_DISCONNECT = "com.kunto.customstudio.DISCONNECT"
        const val NOTIFICATION_ID = 701
    }
}
