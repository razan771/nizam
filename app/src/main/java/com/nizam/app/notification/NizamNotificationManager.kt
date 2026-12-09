package com.nizam.app.notification

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.nizam.app.MainActivity
import com.nizam.app.R

class NizamNotificationManager(private val context: Context) {

    companion object {
        const val CHANNEL_CONTEXTUAL = "nizam_contextual"
        const val CHANNEL_VOICE_ALARMS = "nizam_voice_alarms"
        const val CHANNEL_USAGE_ALERTS = "nizam_usage_alerts"
    }

    fun ensureChannels() {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        val contextual = NotificationChannel(
            CHANNEL_CONTEXTUAL,
            "تنبيهات التوازن والسياق",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "تذكيرات لطيفة تراعي حالتك وأوقاتك عبر الجوانب الثمانية"
        }

        val voiceAlarms = NotificationChannel(
            CHANNEL_VOICE_ALARMS,
            "المنبهات الصوتية الشخصية",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "تنبيهات المنبهات الصوتية المنطوقة باسمك"
        }

        val usageAlerts = NotificationChannel(
            CHANNEL_USAGE_ALERTS,
            "توازن الاستخدام الرقمي",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "تنبيهات رفيقة عند تجاوز حد تطبيقات التواصل أو السهر"
        }

        manager.createNotificationChannels(listOf(contextual, voiceAlarms, usageAlerts))
    }

    fun canPostNotifications(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
                PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun showDeepLinkNotification(
        notificationId: Int,
        channelId: String,
        title: String,
        message: String,
        deepLinkUri: String
    ) {
        if (!canPostNotifications()) return
        ensureChannels()

        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(deepLinkUri), context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }

        val pendingIntent = PendingIntent.getActivity(
            context,
            notificationId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_nizam_notification)
            .setContentTitle(title)
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat.from(context).notify(notificationId, notification)
    }
}
