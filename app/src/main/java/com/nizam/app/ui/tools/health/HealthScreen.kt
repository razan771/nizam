package com.nizam.app.ui.tools.health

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
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nizam.app.core.model.LifeAspect
import com.nizam.app.core.util.DateTimeUtils
import com.nizam.app.data.local.entity.HealthLogEntity
import com.nizam.app.data.repository.AspectsRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class HealthViewModel(
    private val aspectsRepository: AspectsRepository
) : ViewModel() {

    val todayLog: StateFlow<HealthLogEntity> = aspectsRepository.observeTodayHealth()
        .map { it ?: HealthLogEntity(dateEpochDay = DateTimeUtils.currentEpochDay()) }
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5_000),
            HealthLogEntity(dateEpochDay = DateTimeUtils.currentEpochDay())
        )

    fun addWaterCup() {
        viewModelScope.launch { aspectsRepository.updateHealthLog(addWaterCup = 1) }
    }

    fun addWalkMinutes() {
        viewModelScope.launch { aspectsRepository.updateHealthLog(addWalkMinutes = 15) }
    }

    fun setSleepHours(hours: Float) {
        viewModelScope.launch { aspectsRepository.updateHealthLog(sleepHours = hours) }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HealthScreen(
    viewModel: HealthViewModel,
    alertType: String?,
    onBack: () -> Unit
) {
    val log by viewModel.todayLog.collectAsState()
    val accent = Color(LifeAspect.HEALTH.accentHex)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("صحتي • النوم والرعاية") },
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
            if (alertType == "late_night") {
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = accent.copy(alpha = 0.14f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "تنبيه حماية النوم: إضاءة الشاشة في الساعات المتأخرة تؤخر جودة النوم. ضع الهاتف جانباً وامنح جسمك حقّه من الراحة.",
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                }
            }

            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text("شرب الماء والحركة اليوم", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text("أكواب الماء: ${log.waterCups} كوب")
                        Text("المشي والحركة: ${log.walkedMinutes} دقيقة")
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(onClick = viewModel::addWaterCup, modifier = Modifier.weight(1f)) {
                                Text("+1 كوب ماء")
                            }
                            OutlinedButton(onClick = viewModel::addWalkMinutes, modifier = Modifier.weight(1f)) {
                                Text("+15 د مشي")
                            }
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
                        Text("متابعة النوم والشاشات", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text("ساعات النوم المسجلة: ${"%.1f".format(log.sleepHours)} ساعة")
                        Slider(
                            value = log.sleepHours,
                            onValueChange = viewModel::setSleepHours,
                            valueRange = 3f..11f,
                            steps = 15
                        )
                        Text(
                            text = "تنبيهات السهر الليلية: ${log.lateNightWarningsCount} | وقت الشاشة قبل النوم: ${log.screenMinutesBeforeSleep} د",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}
