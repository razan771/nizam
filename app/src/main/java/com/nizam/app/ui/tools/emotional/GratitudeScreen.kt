package com.nizam.app.ui.tools.emotional

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import com.nizam.app.data.local.entity.GratitudeEntryEntity
import com.nizam.app.data.repository.AspectsRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

class GratitudeViewModel(
    private val aspectsRepository: AspectsRepository
) : ViewModel() {

    val entries: StateFlow<List<GratitudeEntryEntity>> = aspectsRepository.observeGratitudeEntries()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun addEntry(content: String, recipient: String, moodScore: Int) {
        viewModelScope.launch { aspectsRepository.addGratitude(content, recipient, moodScore) }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GratitudeScreen(
    viewModel: GratitudeViewModel,
    onBack: () -> Unit
) {
    val entries by viewModel.entries.collectAsState()
    var content by remember { mutableStateOf("") }
    var recipient by remember { mutableStateOf("") }
    var mood by remember { mutableIntStateOf(4) }
    val accent = Color(LifeAspect.EMOTIONAL.accentHex)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("عاطفي • الامتنان واللفتات") },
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
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("بطاقة امتنان أو لفتة مودة", style = MaterialTheme.typography.titleMedium)
                        OutlinedTextField(
                            value = content,
                            onValueChange = { content = it },
                            label = { Text("ما الذي تشعر بالامتنان له اليوم؟") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = recipient,
                            onValueChange = { recipient = it },
                            label = { Text("شخص تهديه التقدير (اختياري)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Text("درجة الطمأنينة والمشاعر: $mood / 5")
                        Slider(
                            value = mood.toFloat(),
                            onValueChange = { mood = it.roundToInt() },
                            valueRange = 1f..5f,
                            steps = 3
                        )
                        Button(
                            onClick = {
                                if (content.isNotBlank()) {
                                    viewModel.addEntry(content, recipient, mood)
                                    content = ""
                                    recipient = ""
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("حفظ في دفتر الامتنان")
                        }
                    }
                }
            }

            items(entries, key = { it.id }) { entry ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (entry.recipientName.isNotBlank()) {
                            Text(
                                text = "تقدير لـ: ${entry.recipientName}",
                                style = MaterialTheme.typography.labelMedium,
                                color = accent,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(entry.content, style = MaterialTheme.typography.bodyLarge)
                        Text(
                            text = "المشاعر: ${entry.moodScore} / 5",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}
