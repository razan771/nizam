package com.nizam.app.ui.tools.cultural

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nizam.app.core.model.LifeAspect
import com.nizam.app.data.local.entity.CulturalNoteEntity
import com.nizam.app.data.local.entity.ReadingItemEntity
import com.nizam.app.data.repository.AspectsRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class CulturalUiState(
    val readings: List<ReadingItemEntity> = emptyList(),
    val notes: List<CulturalNoteEntity> = emptyList()
)

class ReadingViewModel(
    private val aspectsRepository: AspectsRepository
) : ViewModel() {

    val uiState: StateFlow<CulturalUiState> = combine(
        aspectsRepository.observeReadings(),
        aspectsRepository.observeCulturalNotes()
    ) { readings, notes ->
        CulturalUiState(readings, notes)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), CulturalUiState())

    fun addReading(title: String, author: String, pages: Int) {
        viewModelScope.launch { aspectsRepository.addReading(title, author, pages) }
    }

    fun addReadPages(item: ReadingItemEntity, delta: Int) {
        viewModelScope.launch {
            aspectsRepository.updateReadingProgress(item, item.readPages + delta)
        }
    }

    fun addNote(idea: String) {
        viewModelScope.launch { aspectsRepository.addCulturalNote(idea) }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReadingScreen(
    viewModel: ReadingViewModel,
    onBack: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    var bookTitle by remember { mutableStateOf("") }
    var author by remember { mutableStateOf("") }
    var pagesText by remember { mutableStateOf("150") }
    var ideaText by remember { mutableStateOf("") }
    val accent = Color(LifeAspect.CULTURAL.accentHex)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("ثقافي • القراءة والأفكار") },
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
                        Text("إضافة كتاب أو مادة قراءة", style = MaterialTheme.typography.titleMedium)
                        OutlinedTextField(
                            value = bookTitle,
                            onValueChange = { bookTitle = it },
                            label = { Text("عنوان الكتاب") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = author,
                                onValueChange = { author = it },
                                label = { Text("المؤلف") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = pagesText,
                                onValueChange = { pagesText = it },
                                label = { Text("الصفحات") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                modifier = Modifier.weight(0.6f)
                            )
                        }
                        Button(
                            onClick = {
                                val pages = pagesText.toIntOrNull() ?: 100
                                if (bookTitle.isNotBlank()) {
                                    viewModel.addReading(bookTitle, author, pages)
                                    bookTitle = ""
                                    author = ""
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("بدء المتابعة")
                        }
                    }
                }
            }

            items(state.readings, key = { "read_${it.id}" }) { item ->
                val progress = (item.readPages.toFloat() / item.totalPages.coerceAtLeast(1)).coerceIn(0f, 1f)
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(item.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        if (item.author.isNotBlank()) {
                            Text(item.author, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Text("${item.readPages} / ${item.totalPages} صفحة")
                        LinearProgressIndicator(progress = { progress }, color = accent, modifier = Modifier.fillMaxWidth())
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(onClick = { viewModel.addReadPages(item, 5) }) { Text("+5 صفحات") }
                            OutlinedButton(onClick = { viewModel.addReadPages(item, 15) }) { Text("+15 صفحة") }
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
                        Text("فكرة أو خلاصة معرفية اليوم", style = MaterialTheme.typography.titleMedium)
                        OutlinedTextField(
                            value = ideaText,
                            onValueChange = { ideaText = it },
                            label = { Text("دوّن فكرة أعجبتك") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Button(
                            onClick = {
                                if (ideaText.isNotBlank()) {
                                    viewModel.addNote(ideaText)
                                    ideaText = ""
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("حفظ الفكرة")
                        }
                    }
                }
            }

            items(state.notes, key = { "note_${it.id}" }) { note ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Text(note.ideaText, modifier = Modifier.padding(14.dp), style = MaterialTheme.typography.bodyLarge)
                }
            }
        }
    }
}
