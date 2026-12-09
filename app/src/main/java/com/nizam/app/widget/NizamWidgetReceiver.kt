package com.nizam.app.widget

import android.content.Context
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.updateAll

class NizamWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = NizamGlanceWidget()
}

object NizamWidgetUpdater {
    suspend fun updateAll(context: Context) {
        runCatching {
            NizamGlanceWidget().updateAll(context.applicationContext)
        }
    }
}
