package com.nizam.app.notification

import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.media.MediaPlayer
import android.media.Ringtone
import android.media.RingtoneManager
import android.net.Uri
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import androidx.core.app.NotificationCompat
import com.nizam.app.MainActivity
import com.nizam.app.R
import java.io.File
import java.io.IOException

class VoiceAlarmService : Service() {

    companion object {
        const val ACTION_PLAY_ALARM = "com.nizam.app.action.PLAY_ALARM"
        const val ACTION_STOP_ALARM = "com.nizam.app.action.STOP_ALARM"
        private const val SERVICE_NOTIFICATION_ID = 4001
    }

    private var mediaPlayer: MediaPlayer? = null
    private var fallbackRingtone: Ringtone? = null
    private var fallbackStarted = false
    private val mainHandler = Handler(Looper.getMainLooper())
    private val autoStopRunnable = Runnable { stopSelfSafely() }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP_ALARM) {
            stopSelfSafely()
            return START_NOT_STICKY
        }

        val alarmId = intent?.getLongExtra(VoiceAlarmScheduler.EXTRA_ALARM_ID, -1L) ?: -1L
        val spokenMessage = intent?.getStringExtra(VoiceAlarmScheduler.EXTRA_SPOKEN_MESSAGE)
            ?: "لديك تنبيه من تطبيق نظام"
        val rawText = intent?.getStringExtra(VoiceAlarmScheduler.EXTRA_RAW_TEXT) ?: "منبه صوتي"
        val audioPath = intent?.getStringExtra(VoiceAlarmScheduler.EXTRA_AUDIO_PATH)

        startForegroundWithNotification(alarmId, rawText, spokenMessage)
        mainHandler.removeCallbacks(autoStopRunnable)
        mainHandler.postDelayed(autoStopRunnable, 20_000L)
        if (audioPath.isNullOrBlank()) {
            playFallbackTone()
        } else {
            playAudioFile(audioPath)
        }
        return START_NOT_STICKY
    }

    private fun playAudioFile(path: String) {
        val audioFile = File(path)
        if (!audioFile.isFile || audioFile.length() == 0L) {
            playFallbackTone()
            return
        }
        val player = MediaPlayer()
        mediaPlayer = player
        player.setOnPreparedListener { it.start() }
        player.setOnCompletionListener { stopSelfSafely() }
        player.setOnErrorListener { failedPlayer, _, _ ->
            failedPlayer.release()
            if (mediaPlayer === failedPlayer) mediaPlayer = null
            playFallbackTone()
            true
        }
        try {
            player.setDataSource(audioFile.absolutePath)
            player.prepareAsync()
        } catch (_: IOException) {
            player.release()
            mediaPlayer = null
            playFallbackTone()
        } catch (_: IllegalArgumentException) {
            player.release()
            mediaPlayer = null
            playFallbackTone()
        } catch (_: IllegalStateException) {
            player.release()
            mediaPlayer = null
            playFallbackTone()
        }
    }

    private fun playFallbackTone() {
        if (fallbackStarted) return
        fallbackStarted = true
        val uri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
            ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
        fallbackRingtone = uri?.let { RingtoneManager.getRingtone(applicationContext, it) }
        fallbackRingtone?.play()
        mainHandler.postDelayed({ stopSelfSafely() }, 3000L)
    }

    private fun startForegroundWithNotification(
        alarmId: Long,
        rawText: String,
        spokenMessage: String
    ) {
        NizamNotificationManager(this).ensureChannels()
        val openIntent = Intent(
            Intent.ACTION_VIEW,
            Uri.parse("${NizamDeepLinks.PERSONAL_ALARMS}?alarmId=$alarmId"),
            this,
            MainActivity::class.java
        ).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val openPendingIntent = PendingIntent.getActivity(
            this,
            SERVICE_NOTIFICATION_ID,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val stopIntent = Intent(this, VoiceAlarmService::class.java).apply {
            action = ACTION_STOP_ALARM
        }
        val stopPendingIntent = PendingIntent.getService(
            this,
            SERVICE_NOTIFICATION_ID + 1,
            stopIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notification = NotificationCompat.Builder(this, NizamNotificationManager.CHANNEL_VOICE_ALARMS)
            .setSmallIcon(R.drawable.ic_nizam_notification)
            .setContentTitle("منبه نظام: $rawText")
            .setContentText(spokenMessage)
            .setContentIntent(openPendingIntent)
            .addAction(0, "إيقاف", stopPendingIntent)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setOngoing(true)
            .build()
        startForeground(SERVICE_NOTIFICATION_ID, notification)
    }

    private fun stopSelfSafely() {
        mainHandler.removeCallbacks(autoStopRunnable)
        mediaPlayer?.release()
        mediaPlayer = null
        fallbackRingtone?.stop()
        fallbackRingtone = null
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    override fun onDestroy() {
        mainHandler.removeCallbacks(autoStopRunnable)
        mediaPlayer?.release()
        mediaPlayer = null
        fallbackRingtone?.stop()
        fallbackRingtone = null
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
