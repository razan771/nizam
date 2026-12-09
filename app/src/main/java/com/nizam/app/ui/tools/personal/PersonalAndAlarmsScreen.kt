package com.nizam.app.ui.tools.personal

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nizam.app.core.model.LifeAspect
import com.nizam.app.core.model.AlarmRepeatMode
import com.nizam.app.core.util.DateTimeUtils
import com.nizam.app.data.local.entity.PersonalCareEntity
import com.nizam.app.data.local.entity.UserProfileEntity
import com.nizam.app.data.local.entity.VoiceAlarmEntity
import com.nizam.app.data.repository.AlarmRepository
import com.nizam.app.data.repository.AspectsRepository
import com.nizam.app.data.repository.ContextRepository
import com.nizam.app.notification.VoiceAlarmScheduler
import com.nizam.app.notification.VoiceAlarmService
import com.nizam.app.ui.dashboard.QuickVoiceAlarmSheet
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class PersonalUiState(
    val profile: UserProfileEntity = UserProfileEntity(),
    val alarms: List<VoiceAlarmEntity> = emptyList(),
    val careItems: List<PersonalCareEntity> = emptyList()
)

class PersonalViewModel(
    private val contextRepository: ContextRepository,
    private val alarmRepository: AlarmRepository,
    private val aspectsRepository: AspectsRepository
) : ViewModel() {

    val uiState: StateFlow<PersonalUiState> = combine(
        contextRepository.observeProfile(),
        alarmRepository.observeAlarms(),
        aspectsRepository.observeCareItems()
    ) { profile, alarms, care ->
        PersonalUiState(profile, alarms, care)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), PersonalUiState())

    fun createAlarm(
        rawText: String,
        scheduledDateEpochDay: Long,
        hour: Int,
        minute: Int,
        repeatMode: AlarmRepeatMode,
        repeatDaysOfWeek: Set<Int>
    ) {
        viewModelScope.launch {
            alarmRepository.createVoiceAlarm(
                rawText,
                scheduledDateEpochDay,
                hour,
                minute,
                repeatMode,
                repeatDaysOfWeek
            )
        }
    }

    fun toggleAlarm(alarm: VoiceAlarmEntity, enabled: Boolean) {
        viewModelScope.launch { alarmRepository.toggleAlarm(alarm, enabled) }
    }

    fun deleteAlarm(alarm: VoiceAlarmEntity) {
        viewModelScope.launch { alarmRepository.deleteAlarm(alarm) }
    }

    fun markCareDone(item: PersonalCareEntity) {
        viewModelScope.launch { aspectsRepository.markCareDone(item) }
    }

    fun testSpeakAlarm(context: Context, alarm: VoiceAlarmEntity) {
        val intent = Intent(context, VoiceAlarmService::class.java).apply {
            action = VoiceAlarmService.ACTION_PLAY_ALARM
            putExtra(VoiceAlarmScheduler.EXTRA_ALARM_ID, alarm.id)
            putExtra(VoiceAlarmScheduler.EXTRA_SPOKEN_MESSAGE, alarm.spokenMessage)
            putExtra(VoiceAlarmScheduler.EXTRA_RAW_TEXT, alarm.rawText)
            putExtra(VoiceAlarmScheduler.EXTRA_AUDIO_PATH, alarm.audioFilePath)
        }
        ContextCompat.startForegroundService(context, intent)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PersonalAndAlarmsScreen(
    viewModel: PersonalViewModel,
    onBack: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    var showCreateSheet by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val accent = Color(LifeAspect.PERSONAL.accentHex)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("شخصي • المنبهات وسنن الفطرة") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "رجوع")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { showCreateSheet = true }) {
                Icon(Icons.Default.Add, contentDescription = "منبه صوتي جديد")
            }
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
                Text("المنبهات الصوتية باسمك", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }

            if (state.alarms.isEmpty()) {
                item {
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "اضغط على زر (+) لإضافة منبه صوتي ينادي باسمك عند الموعد.",
                            modifier = Modifier.padding(16.dp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            items(state.alarms, key = { "alarm_${it.id}" }) { alarm ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = DateTimeUtils.formatMinuteOfDay(alarm.hour * 60 + alarm.minute),
                                    style = MaterialTheme.typography.titleLarge,
                                    color = accent
                                )
                                Text(alarm.rawText, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    "${alarm.scheduledDateEpochDay?.let { java.time.LocalDate.ofEpochDay(it) } ?: "موعد سابق"} • ${
                                        AlarmRepeatMode.fromStoredValue(alarm.repeatMode).labelAr
                                    }",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = alarm.isEnabled,
                                onCheckedChange = { viewModel.toggleAlarm(alarm, it) }
                            )
                        }
                        Text(
                            text = "النص المنطوق: \"${alarm.spokenMessage}\"",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (alarm.audioGenerationError != null) {
                            Text(
                                "تعذر تجهيز الصوت؛ سيعمل المنبه بنغمة احتياطية. ${alarm.audioGenerationError}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            OutlinedButton(onClick = { viewModel.testSpeakAlarm(context, alarm) }) {
                                Icon(Icons.Default.VolumeUp, contentDescription = null)
                                Text(" استماع تجريبي")
                            }
                            IconButton(onClick = { viewModel.deleteAlarm(alarm) }) {
                                Icon(Icons.Default.Delete, contentDescription = "حذف")
                            }
                        }
                    }
                }
            }

            item {
                Text("سنن الفطرة والعناية الشخصية", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }

            items(state.careItems, key = { "care_${it.id}" }) { care ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(care.title, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
                            Text(
                                "${care.category.titleAr} • كل ${care.frequencyDays} يوم",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = { viewModel.markCareDone(care) }) {
                            Icon(Icons.Default.CheckCircle, contentDescription = "تم الإنجاز", tint = accent)
                        }
                    }
                }
            }
        }
    }

    if (showCreateSheet) {
        QuickVoiceAlarmSheet(
            profile = state.profile,
            onDismiss = { showCreateSheet = false },
            onCreateAlarm = viewModel::createAlarm
        )
    }
}
