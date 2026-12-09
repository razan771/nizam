package com.nizam.app.notification

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.content.ContextCompat
import com.nizam.app.NizamApplication
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val alarmId = intent.getLongExtra(VoiceAlarmScheduler.EXTRA_ALARM_ID, -1L)
        val spokenMessage = intent.getStringExtra(VoiceAlarmScheduler.EXTRA_SPOKEN_MESSAGE)
            ?: "حان موعد منبه نظام"
        val rawText = intent.getStringExtra(VoiceAlarmScheduler.EXTRA_RAW_TEXT) ?: "منبه صوتي"

        val serviceIntent = Intent(context, VoiceAlarmService::class.java).apply {
            action = VoiceAlarmService.ACTION_PLAY_ALARM
            putExtra(VoiceAlarmScheduler.EXTRA_ALARM_ID, alarmId)
            putExtra(VoiceAlarmScheduler.EXTRA_SPOKEN_MESSAGE, spokenMessage)
            putExtra(VoiceAlarmScheduler.EXTRA_RAW_TEXT, rawText)
            putExtra(
                VoiceAlarmScheduler.EXTRA_AUDIO_PATH,
                intent.getStringExtra(VoiceAlarmScheduler.EXTRA_AUDIO_PATH)
            )
        }
        ContextCompat.startForegroundService(context, serviceIntent)
        val pendingResult = goAsync()
        val app = context.applicationContext as? NizamApplication
        CoroutineScope(Dispatchers.IO).launch {
            try {
                if (alarmId >= 0L) app?.container?.alarmRepository?.onAlarmTriggered(alarmId)
            } finally {
                pendingResult.finish()
            }
        }
    }
}
