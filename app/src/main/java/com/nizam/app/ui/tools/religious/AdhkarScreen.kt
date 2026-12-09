package com.nizam.app.ui.tools.religious

import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nizam.app.core.model.LifeAspect
import com.nizam.app.data.local.entity.DhikrCategory
import com.nizam.app.data.local.entity.DhikrEntity
import com.nizam.app.data.repository.AspectsRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AdhkarViewModel(
    private val aspectsRepository: AspectsRepository
) : ViewModel() {

    val adhkar: StateFlow<List<DhikrEntity>> = aspectsRepository.observeAdhkar()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    init {
        viewModelScope.launch { aspectsRepository.ensureDailyAdhkarReset() }
    }

    fun increment(item: DhikrEntity) {
        viewModelScope.launch { aspectsRepository.incrementDhikr(item) }
    }

    fun reset(item: DhikrEntity) {
        viewModelScope.launch { aspectsRepository.resetDhikr(item) }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AdhkarScreen(
    viewModel: AdhkarViewModel,
    initialCategoryQuery: String?,
    onBack: () -> Unit
) {
    val allItems by viewModel.adhkar.collectAsState()
    val initialCat = remember(initialCategoryQuery) {
        when (initialCategoryQuery?.lowercase()) {
            "morning" -> DhikrCategory.MORNING
            "evening" -> DhikrCategory.EVENING
            "sleep" -> DhikrCategory.SLEEP
            "general" -> DhikrCategory.GENERAL
            else -> null
        }
    }
    var selectedCategory by remember { mutableStateOf(initialCat) }
    val filtered = remember(allItems, selectedCategory) {
        if (selectedCategory == null) allItems else allItems.filter { it.category == selectedCategory }
    }

    val accent = Color(LifeAspect.RELIGIOUS.accentHex)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("ديني • أذكار اليوم") },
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
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = selectedCategory == null,
                        onClick = { selectedCategory = null },
                        label = { Text("الكل") }
                    )
                    DhikrCategory.entries.forEach { category ->
                        FilterChip(
                            selected = selectedCategory == category,
                            onClick = { selectedCategory = category },
                            label = { Text(category.titleAr) }
                        )
                    }
                }
            }

            items(filtered, key = { it.id }) { item ->
                val done = item.currentCount >= item.targetCount
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { viewModel.increment(item) },
                    colors = CardDefaults.cardColors(
                        containerColor = if (done) accent.copy(alpha = 0.12f) else MaterialTheme.colorScheme.surface
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = item.category.titleAr,
                                style = MaterialTheme.typography.labelMedium,
                                color = accent
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "${item.currentCount} / ${item.targetCount}",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = accent
                                )
                                IconButton(onClick = { viewModel.reset(item) }) {
                                    Icon(Icons.Default.Refresh, contentDescription = "تصفير")
                                }
                            }
                        }
                        Text(item.text, style = MaterialTheme.typography.bodyLarge)
                        Text(
                            text = item.benefitNote,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        LinearProgressIndicator(
                            progress = { (item.currentCount.toFloat() / item.targetCount.coerceAtLeast(1)).coerceIn(0f, 1f) },
                            color = accent,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}
