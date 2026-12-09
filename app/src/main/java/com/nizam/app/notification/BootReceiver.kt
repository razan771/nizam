package com.nizam.app.notification

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.nizam.app.NizamApplication
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return
        val pendingResult = goAsync()
        val app = context.applicationContext as? NizamApplication
        CoroutineScope(Dispatchers.IO).launch {
            try {
                app?.container?.alarmRepository?.rescheduleAllEnabled()
                NotificationScheduler.schedulePeriodicWorkers(context.applicationContext)
            } finally {
                pendingResult.finish()
            }
        }
    }
}
