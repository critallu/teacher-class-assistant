package com.example.teacherassistant.util

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat

object NotificationUtils {
    const val CHANNEL_ID_CLASS_ALERT = "class_alert_channel"
    private const val CHANNEL_NAME_CLASS_ALERT = "课堂提醒"
    private const val CHANNEL_DESC_CLASS_ALERT = "课堂节点与下课提醒"

    fun ensureChannels(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val channel = NotificationChannel(
                CHANNEL_ID_CLASS_ALERT,
                CHANNEL_NAME_CLASS_ALERT,
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = CHANNEL_DESC_CLASS_ALERT
            }
            manager.createNotificationChannel(channel)
        }
    }

    fun notifyReminder(context: Context, title: String, content: String, notificationId: Int = (System.currentTimeMillis() % Int.MAX_VALUE).toInt()) {
        ensureChannels(context)
        val notification = NotificationCompat.Builder(context, CHANNEL_ID_CLASS_ALERT)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(title)
            .setContentText(content)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()
        NotificationManagerCompat.from(context).notify(notificationId, notification)
    }
}
