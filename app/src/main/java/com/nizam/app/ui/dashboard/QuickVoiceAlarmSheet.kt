package com.nizam.app.ui.dashboard

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.nizam.app.core.model.AlarmRepeatMode
import com.nizam.app.core.util.ArabicTextFormatter
import com.nizam.app.core.util.DateTimeUtils
import com.nizam.app.data.local.entity.UserProfileEntity
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId

private val weekdayChoices = listOf(
    7 to "الأحد",
    1 to "الاثنين",
    2 to "الثلاثاء",
    3 to "الأربعاء",
    4 to "الخميس",
    5 to "الجمعة",
    6 to "السبت"
)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun QuickVoiceAlarmSheet(
    profile: UserProfileEntity,
    onDismiss: () -> Unit,
    onCreateAlarm: (
        rawText: String,
        scheduledDateEpochDay: Long,
        hour: Int,
        minute: Int,
        repeatMode: AlarmRepeatMode,
        repeatDaysOfWeek: Set<Int>
    ) -> Unit
) {
    val context = LocalContext.current
    val initialTime = remember { LocalTime.now().plusMinutes(15) }
    var rawText by remember { mutableStateOf("") }
    var hour by remember { mutableIntStateOf(initialTime.hour) }
    var minute by remember { mutableIntStateOf((initialTime.minute / 5) * 5) }
    var scheduledDate by remember { mutableStateOf(LocalDate.now()) }
    var repeatMode by remember { mutableStateOf(AlarmRepeatMode.ONCE) }
    var selectedDays by remember { mutableStateOf(setOf(7, 1, 2, 3, 4)) }

    val preview = ArabicTextFormatter.buildVoiceAlarmMessage(
        userName = profile.name,
        salutation = profile.salutation,
        gender = profile.grammaticalGender,
        rawTaskText = rawText
    )
    val isFutureOneTimeAlarm = repeatMode != AlarmRepeatMode.ONCE ||
        scheduledDate.atTime(hour, minute).atZone(ZoneId.systemDefault()).isAfter(java.time.ZonedDateTime.now())
    val canCreate = rawText.isNotBlank() && isFutureOneTimeAlarm &&
        (repeatMode != AlarmRepeatMode.WEEKLY || selectedDays.isNotEmpty())

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("منبه صوتي ذكي باسمك", style = MaterialTheme.typography.titleLarge)
            OutlinedTextField(
                value = rawText,
                onValueChange = { rawText = it },
                label = { Text("اكتب التذكير (مثال: موعد أو عادة يومية)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Text(
                text = "سيقول المنبه: \"$preview\"",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                "يُجهّز الصوت محلياً على الجهاز قبل الموعد، ولا يحتاج إلى اتصال أو مفتاح API.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        val today = LocalDate.now()
                        DatePickerDialog(
                            context,
                            { _, year, month, day ->
                                scheduledDate = LocalDate.of(year, month + 1, day)
                            },
                            scheduledDate.year,
                            scheduledDate.monthValue - 1,
                            scheduledDate.dayOfMonth
                        ).apply {
                            datePicker.minDate = today.atStartOfDay(ZoneId.systemDefault())
                                .toInstant().toEpochMilli()
                        }.show()
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("التاريخ: $scheduledDate")
                }
                OutlinedButton(
                    onClick = {
                        TimePickerDialog(
                            context,
                            { _, selectedHour, selectedMinute ->
                                hour = selectedHour
                                minute = selectedMinute
                            },
                            hour,
                            minute,
                            android.text.format.DateFormat.is24HourFormat(context)
                        ).show()
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("الوقت: ${DateTimeUtils.formatMinuteOfDay(hour * 60 + minute)}")
                }
            }
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AlarmRepeatMode.entries.forEach { mode ->
                    FilterChip(
                        selected = repeatMode == mode,
                        onClick = { repeatMode = mode },
                        label = { Text(mode.labelAr) }
                    )
                }
            }
            if (repeatMode == AlarmRepeatMode.WEEKLY) {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    weekdayChoices.forEach { (day, label) ->
                        FilterChip(
                            selected = day in selectedDays,
                            onClick = {
                                selectedDays = if (day in selectedDays) {
                                    selectedDays - day
                                } else {
                                    selectedDays + day
                                }
                            },
                            label = { Text(label) }
                        )
                    }
                }
            }
            if (!isFutureOneTimeAlarm) {
                Text(
                    "اختر وقتاً مستقبلياً لهذا الموعد.",
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }
            Button(
                onClick = {
                    onCreateAlarm(
                        rawText,
                        scheduledDate.toEpochDay(),
                        hour,
                        minute,
                        repeatMode,
                        selectedDays
                    )
                    onDismiss()
                },
                enabled = canCreate,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp)
            ) {
                Text("حفظ وجدولة المنبه")
            }
        }
    }
}
