package com.nizam.app.ui.settings

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.nizam.app.NizamApplication
import com.nizam.app.core.util.DateTimeUtils
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsAndPermissionsScreen(
    onOpenUsageGuide: () -> Unit,
    onEditContext: () -> Unit,
    onReplayIntro: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val container = (context.applicationContext as NizamApplication).container
    val profile by container.contextRepository.observeProfile().collectAsState(
        initial = com.nizam.app.data.local.entity.UserProfileEntity()
    )
    val scope = rememberCoroutineScope()

    var hasNotifPerm by remember { mutableStateOf(container.notificationManager.canPostNotifications()) }
    var hasExactAlarm by remember { mutableStateOf(container.voiceAlarmScheduler.canScheduleExactAlarms()) }
    var hasCalendarPerm by remember {
        mutableStateOf(
            container.calendarDataSource.hasReadPermission() &&
                container.calendarDataSource.hasWritePermission()
        )
    }

    val notifLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasNotifPerm = granted
    }

    val calendarLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        val granted = results.values.all { it }
        hasCalendarPerm = granted
        if (granted) {
            scope.launch {
                container.contextRepository.saveProfile(profile.copy(calendarSyncEnabled = true))
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("الإعدادات والتكاملات") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "رجوع")
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text("الإشعارات والمنبهات الصوتية", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("إذن الإشعارات: ${if (hasNotifPerm) "مفعّل" else "مطلوب"}")
                            if (!hasNotifPerm && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                OutlinedButton(onClick = { notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) }) {
                                    Text("تفعيل")
                                }
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("المنبه الدقيق: ${if (hasExactAlarm) "مفعّل" else "اختياري"}")
                            if (!hasExactAlarm && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                                OutlinedButton(onClick = {
                                    context.startActivity(
                                        Intent(
                                            Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,
                                            Uri.parse("package:${context.packageName}")
                                        ).apply { flags = Intent.FLAG_ACTIVITY_NEW_TASK }
                                    )
                                    hasExactAlarm = container.voiceAlarmScheduler.canScheduleExactAlarms()
                                }) {
                                    Text("منح الإذن")
                                }
                            }
                        }
                    }
                }
            }

            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text("حدود تطبيقات التواصل الاجتماعي", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text("الحد اليومي: ${profile.socialDailyLimitMinutes} دقيقة")
                        Slider(
                            value = profile.socialDailyLimitMinutes.toFloat(),
                            onValueChange = { minutes ->
                                scope.launch {
                                    container.contextRepository.saveProfile(
                                        profile.copy(socialDailyLimitMinutes = (minutes.roundToInt() / 5) * 5)
                                    )
                                }
                            },
                            valueRange = 15f..240f
                        )
                        Text("بدء تنبيه السهر الليلي: ${DateTimeUtils.formatMinuteOfDay(profile.lateNightStartMinute)}")
                        OutlinedButton(onClick = onOpenUsageGuide, modifier = Modifier.fillMaxWidth()) {
                            Text("إدارة إذن إحصاءات الاستخدام")
                        }
                    }
                }
            }

            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("مزامنة تقويم الجهاز (اختياري)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(
                            "قراءة أوقات الانشغال لتفادي الإزعاج وتصدير المواعيد العائلية إلى التقويم.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("تفعيل مزامنة التقويم")
                            Switch(
                                checked = profile.calendarSyncEnabled && hasCalendarPerm,
                                onCheckedChange = { enable ->
                                    if (enable && !hasCalendarPerm) {
                                        calendarLauncher.launch(
                                            arrayOf(
                                                Manifest.permission.READ_CALENDAR,
                                                Manifest.permission.WRITE_CALENDAR
                                            )
                                        )
                                    } else {
                                        scope.launch {
                                            container.contextRepository.saveProfile(
                                                profile.copy(calendarSyncEnabled = enable)
                                            )
                                        }
                                    }
                                }
                            )
                        }
                    }
                }
            }

            item {
                Button(onClick = onEditContext, modifier = Modifier.fillMaxWidth()) {
                    Text("تعديل بياناتك وتقييم الجوانب")
                }
            }

            item {
                OutlinedButton(onClick = onReplayIntro, modifier = Modifier.fillMaxWidth()) {
                    Text("إعادة مشاهدة المقدمة")
                }
            }
        }
    }
}
