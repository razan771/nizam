package com.nizam.app.ui.tools.psychological

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nizam.app.core.model.LifeAspect
import com.nizam.app.core.util.DateTimeUtils
import com.nizam.app.data.local.entity.HabitEntity
import com.nizam.app.data.local.entity.HabitLogEntity
import com.nizam.app.data.local.entity.HabitType
import com.nizam.app.data.repository.AspectsRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class HabitsUiState(
    val habits: List<HabitEntity> = emptyList(),
    val todayLogsByHabit: Map<Long, HabitLogEntity> = emptyMap()
)

class HabitsViewModel(
    private val aspectsRepository: AspectsRepository
) : ViewModel() {

    val uiState: StateFlow<HabitsUiState> = combine(
        aspectsRepository.observeHabits(),
        aspectsRepository.observeTodayHabitLogs()
    ) { habits, logs ->
        HabitsUiState(habits, logs.associateBy { it.habitId })
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HabitsUiState())

    fun addHabit(title: String, type: HabitType) {
        viewModelScope.launch { aspectsRepository.addHabit(title, type) }
    }

    fun evaluateToday(habitId: Long, keptHabit: Boolean) {
        viewModelScope.launch { aspectsRepository.evaluateHabitEndOfDay(habitId, keptHabit) }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun HabitsScreen(
    viewModel: HabitsViewModel,
    openedFromSocialLimit: Boolean,
    onBack: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    var title by remember { mutableStateOf("") }
    var selectedType by remember { mutableStateOf(HabitType.BUILD_GOOD) }
    val accent = Color(LifeAspect.PSYCHOLOGICAL.accentHex)
    val today = DateTimeUtils.currentEpochDay()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("نفسي • عدّاد العادات") },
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
            if (openedFromSocialLimit) {
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = accent.copy(alpha = 0.14f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "وصلت هنا من تنبيه التوازن الرقمي: توقفك الآن عن التصفح المشتت يحمي ثباتك النفسي اليوم.",
                            modifier = Modifier.padding(14.dp),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }

            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("إضافة عادة للمتابعة اليومية", style = MaterialTheme.typography.titleMedium)
                        OutlinedTextField(
                            value = title,
                            onValueChange = { title = it },
                            label = { Text("اسم العادة (مثال: ترك السهر / المشي 20د)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            HabitType.entries.forEach { type ->
                                FilterChip(
                                    selected = selectedType == type,
                                    onClick = { selectedType = type },
                                    label = { Text(type.labelAr) }
                                )
                            }
                        }
                        Button(
                            onClick = {
                                if (title.isNotBlank()) {
                                    viewModel.addHabit(title, selectedType)
                                    title = ""
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("إضافة العادة")
                        }
                    }
                }
            }

            items(state.habits, key = { it.id }) { habit ->
                val alreadyEvaluatedToday = habit.lastEvaluatedEpochDay >= today
                val todayLog = state.todayLogsByHabit[habit.id]
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(habit.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(habit.type.labelAr, style = MaterialTheme.typography.labelMedium, color = accent)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("العدّاد الحالي: ${habit.currentStreak} يوم", fontWeight = FontWeight.Bold)
                            Text("أطول سلسلة: ${habit.bestStreak} يوم", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        if (alreadyEvaluatedToday) {
                            val label = if (todayLog?.keptHabit == true) {
                                "تم تثبيت إنجاز اليوم (+1)"
                            } else {
                                "تم تسجيل تعثّر اليوم، وغداً بداية جديدة"
                            }
                            Text(label, color = accent, style = MaterialTheme.typography.bodyMedium)
                        } else {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = { viewModel.evaluateToday(habit.id, true) },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("حافظتُ اليوم")
                                }
                                OutlinedButton(
                                    onClick = { viewModel.evaluateToday(habit.id, false) },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("تعثّرت اليوم")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
