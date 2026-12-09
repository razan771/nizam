package com.nizam.app.ui.tools.social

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
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nizam.app.core.model.LifeAspect
import com.nizam.app.core.model.MaritalStatus
import com.nizam.app.core.util.DateTimeUtils
import com.nizam.app.data.local.entity.SocialEventEntity
import com.nizam.app.data.local.entity.SocialRelationType
import com.nizam.app.data.local.entity.UserProfileEntity
import com.nizam.app.data.repository.AspectsRepository
import com.nizam.app.data.repository.ContextRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

data class SocialUiState(
    val profile: UserProfileEntity = UserProfileEntity(),
    val events: List<SocialEventEntity> = emptyList()
)

class SocialViewModel(
    private val contextRepository: ContextRepository,
    private val aspectsRepository: AspectsRepository
) : ViewModel() {

    val uiState: StateFlow<SocialUiState> = combine(
        contextRepository.observeProfile(),
        aspectsRepository.observeSocialEvents()
    ) { profile, events ->
        SocialUiState(profile, events)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SocialUiState())

    fun addEvent(
        title: String,
        relationType: SocialRelationType,
        daysFromToday: Int,
        isAnnual: Boolean,
        notes: String,
        syncToCalendar: Boolean
    ) {
        val targetDay = DateTimeUtils.currentEpochDay() + daysFromToday.coerceAtLeast(0)
        viewModelScope.launch {
            aspectsRepository.addSocialEvent(
                title = title,
                relationType = relationType,
                eventDateEpochDay = targetDay,
                isAnnual = isAnnual,
                notes = notes,
                syncToCalendar = syncToCalendar
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SocialEventsScreen(
    viewModel: SocialViewModel,
    onBack: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    var title by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var daysOffset by remember { mutableIntStateOf(0) }
    var relation by remember { mutableStateOf(SocialRelationType.MOTHER) }
    var isAnnual by remember { mutableStateOf(false) }
    var exportToCalendar by remember(state.profile.calendarSyncEnabled) {
        mutableStateOf(state.profile.calendarSyncEnabled)
    }

    val accent = Color(LifeAspect.SOCIAL.accentHex)
    val familyReminder = when (state.profile.maritalStatus) {
        MaritalStatus.MARRIED -> "تذكرة مودة: برّ الوالدين وكلمة طيبة لشريك الحياة تصنع بركة البيت."
        MaritalStatus.MARRIED_WITH_KIDS -> "تذكرة أسرة: اجمع بين برّ والديك وحضورك الهادئ مع أبنائك وأسرتك."
        MaritalStatus.PARENTS_CARE -> "فضل عظيم: رعايتك لوالديك وبشاشة وجهك لهما من أحب الأعمال إلى الله."
        MaritalStatus.SINGLE -> "تذكرة صلة: اتصال سريع بوالدتك أو والدك أو رحمك يطيل الأثر والبركة."
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("اجتماعي • الصلة والمواعيد") },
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
                Card(
                    colors = CardDefaults.cardColors(containerColor = accent.copy(alpha = 0.14f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = familyReminder,
                        modifier = Modifier.padding(14.dp),
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }

            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("حفظ موعد أو ذكرى عائلية", style = MaterialTheme.typography.titleMedium)
                        OutlinedTextField(
                            value = title,
                            onValueChange = { title = it },
                            label = { Text("العنوان (مثال: زيارة الوالدة / ذكرى عائلية)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            SocialRelationType.entries.forEach { rel ->
                                FilterChip(
                                    selected = relation == rel,
                                    onClick = { relation = rel },
                                    label = { Text(rel.titleAr) }
                                )
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(0 to "اليوم", 1 to "غداً", 7 to "بعد أسبوع").forEach { (d, lbl) ->
                                FilterChip(
                                    selected = daysOffset == d,
                                    onClick = { daysOffset = d },
                                    label = { Text(lbl) }
                                )
                            }
                        }
                        OutlinedTextField(
                            value = notes,
                            onValueChange = { notes = it },
                            label = { Text("ملاحظة أو هدية مقترحة") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(checked = isAnnual, onCheckedChange = { isAnnual = it })
                            Text("ذكرى تتكرر سنوياً")
                        }
                        if (state.profile.calendarSyncEnabled) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(checked = exportToCalendar, onCheckedChange = { exportToCalendar = it })
                                Text("تصدير إلى تقويم الجهاز")
                            }
                        }
                        Button(
                            onClick = {
                                if (title.isNotBlank()) {
                                    viewModel.addEvent(title, relation, daysOffset, isAnnual, notes, exportToCalendar)
                                    title = ""
                                    notes = ""
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("حفظ الموعد")
                        }
                    }
                }
            }

            items(state.events, key = { it.id }) { event ->
                val dateText = LocalDate.ofEpochDay(event.eventDateEpochDay).toString()
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(event.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text(event.relationType.titleAr, color = accent, style = MaterialTheme.typography.labelMedium)
                        }
                        Text("التاريخ: $dateText ${if (event.isAnnual) "• سنوي" else ""}")
                        if (event.notes.isNotBlank()) {
                            Text(event.notes, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        if (event.calendarEventId != null) {
                            Text("متزامن مع تقويم الجهاز", style = MaterialTheme.typography.labelMedium, color = accent)
                        }
                    }
                }
            }
        }
    }
}
