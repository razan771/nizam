package com.nizam.app.widget

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.action.ActionParameters
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.nizam.app.MainActivity
import com.nizam.app.NizamApplication
import com.nizam.app.notification.NizamDeepLinks
import com.nizam.app.notification.VoiceAlarmScheduler
import com.nizam.app.notification.VoiceAlarmService
import kotlinx.coroutines.flow.first

class NizamGlanceWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val app = context.applicationContext as NizamApplication
        val container = app.container
        val summary = container.aspectsRepository.getBalanceSummary()
        val profile = container.contextRepository.getProfile()
        val alarms = container.alarmRepository.observeAlarms().first()
        val wheelBitmap = BalanceWheelBitmapRenderer.render(summary)

        provideContent {
            GlanceTheme {
                NizamWidgetContent(
                    context = context,
                    wheelBitmap = wheelBitmap,
                    activeCount = summary.activeCount,
                    neglectedTitle = summary.mostNeglected?.titleAr ?: "متوازن",
                    salutation = profile.salutation.ifBlank { profile.name },
                    hasVoiceAlarm = alarms.isNotEmpty()
                )
            }
        }
    }
}

@Composable
private fun NizamWidgetContent(
    context: Context,
    wheelBitmap: android.graphics.Bitmap,
    activeCount: Int,
    neglectedTitle: String,
    salutation: String,
    hasVoiceAlarm: Boolean
) {
    val greeting = if (salutation.isNotBlank()) "توازن $salutation" else "توازن نظام"

    Row(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(ColorProvider(Color(0xFFF6F8F7)))
            .cornerRadius(20.dp)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            provider = ImageProvider(wheelBitmap),
            contentDescription = "دائرة الاتزان الثمانية",
            modifier = GlanceModifier
                .size(116.dp)
                .clickable(actionStartActivity<MainActivity>())
        )

        Spacer(modifier = GlanceModifier.width(12.dp))

        Column(
            modifier = GlanceModifier.defaultWeight(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = greeting,
                style = TextStyle(
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = ColorProvider(Color(0xFF0A2E25))
                )
            )
            Text(
                text = "نشط: $activeCount/8 • يحتاج عناية: $neglectedTitle",
                style = TextStyle(
                    fontSize = 12.sp,
                    color = ColorProvider(Color(0xFF4B5B55))
                )
            )

            Spacer(modifier = GlanceModifier.height(8.dp))

            Row(modifier = GlanceModifier.fillMaxWidth()) {
                WidgetPill(
                    label = "الأذكار",
                    modifier = GlanceModifier
                        .defaultWeight()
                        .clickable(
                            actionStartActivity(
                                deepLinkIntent(context, NizamDeepLinks.RELIGIOUS_ADHKAR)
                            )
                        )
                )
                Spacer(modifier = GlanceModifier.width(6.dp))
                WidgetPill(
                    label = "العادات",
                    modifier = GlanceModifier
                        .defaultWeight()
                        .clickable(
                            actionStartActivity(
                                deepLinkIntent(context, NizamDeepLinks.PSYCHOLOGICAL_HABITS)
                            )
                        )
                )
            }

            Spacer(modifier = GlanceModifier.height(6.dp))

            Row(modifier = GlanceModifier.fillMaxWidth()) {
                WidgetPill(
                    label = if (hasVoiceAlarm) "نطق المنبه" else "منبه صوتي",
                    modifier = GlanceModifier
                        .defaultWeight()
                        .clickable(
                            if (hasVoiceAlarm) {
                                actionRunCallback<TriggerLatestVoiceAlarmAction>()
                            } else {
                                actionStartActivity(
                                    deepLinkIntent(context, NizamDeepLinks.PERSONAL_ALARMS)
                                )
                            }
                        )
                )
                Spacer(modifier = GlanceModifier.width(6.dp))
                WidgetPill(
                    label = "المدخرات",
                    modifier = GlanceModifier
                        .defaultWeight()
                        .clickable(
                            actionStartActivity(
                                deepLinkIntent(context, NizamDeepLinks.FINANCIAL_SAVINGS)
                            )
                        )
                )
            }
        }
    }
}

@Composable
private fun WidgetPill(
    label: String,
    modifier: GlanceModifier = GlanceModifier
) {
    Column(
        modifier = modifier
            .background(ColorProvider(Color(0xFFD5EFE7)))
            .cornerRadius(10.dp)
            .padding(vertical = 6.dp, horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = label,
            style = TextStyle(
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                color = ColorProvider(Color(0xFF0A2E25))
            )
        )
    }
}

private fun deepLinkIntent(context: Context, uriString: String): Intent {
    return Intent(Intent.ACTION_VIEW, Uri.parse(uriString), context, MainActivity::class.java).apply {
        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
    }
}

class TriggerLatestVoiceAlarmAction : ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters
    ) {
        val app = context.applicationContext as? NizamApplication ?: return
        val alarms = app.container.alarmRepository.observeAlarms().first()
        val latest = alarms.firstOrNull { it.isEnabled } ?: alarms.firstOrNull()
        val message = latest?.spokenMessage ?: "تذكير سريع من نظام بالثبات على خطتك"
        val raw = latest?.rawText ?: "منبه سريع"
        val intent = Intent(context, VoiceAlarmService::class.java).apply {
            action = VoiceAlarmService.ACTION_PLAY_ALARM
            putExtra(VoiceAlarmScheduler.EXTRA_ALARM_ID, latest?.id ?: -1L)
            putExtra(VoiceAlarmScheduler.EXTRA_SPOKEN_MESSAGE, message)
            putExtra(VoiceAlarmScheduler.EXTRA_RAW_TEXT, raw)
        }
        ContextCompat.startForegroundService(context, intent)
    }
}
