package com.nizam.app.ui.tools.financial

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
import androidx.compose.material3.AlertDialog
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
import androidx.compose.material3.TextButton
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
import com.nizam.app.data.local.entity.SavingsGoalEntity
import com.nizam.app.data.repository.AspectsRepository
import com.nizam.app.domain.engine.SavingsGoalCalculator
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SavingsViewModel(
    private val aspectsRepository: AspectsRepository
) : ViewModel() {
    val goals: StateFlow<List<SavingsGoalEntity>> = aspectsRepository.observeSavingsGoals()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun addGoal(title: String, targetAmount: Double) {
        viewModelScope.launch { aspectsRepository.addSavingsGoal(title, targetAmount) }
    }

    fun deposit(goalId: Long, amount: Double, note: String) {
        viewModelScope.launch { aspectsRepository.addDeposit(goalId, amount, note) }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SavingsScreen(
    viewModel: SavingsViewModel,
    onBack: () -> Unit
) {
    val goals by viewModel.goals.collectAsState()
    var title by remember { mutableStateOf("") }
    var targetText by remember { mutableStateOf("") }
    var depositTargetGoal by remember { mutableStateOf<SavingsGoalEntity?>(null) }
    var depositAmountText by remember { mutableStateOf("") }
    var depositNote by remember { mutableStateOf("") }
    val accent = Color(LifeAspect.FINANCIAL.accentHex)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("مالي • المدخرات والأهداف") },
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
                        Text("إضافة هدف ادخاري جديد", style = MaterialTheme.typography.titleMedium)
                        OutlinedTextField(
                            value = title,
                            onValueChange = { title = it },
                            label = { Text("اسم الهدف (مثال: صندوق الطوارئ)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = targetText,
                            onValueChange = { targetText = it },
                            label = { Text("المبلغ المستهدف") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Button(
                            onClick = {
                                val target = targetText.toDoubleOrNull() ?: 0.0
                                if (title.isNotBlank() && target > 0.0) {
                                    viewModel.addGoal(title, target)
                                    title = ""
                                    targetText = ""
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("حفظ الهدف")
                        }
                    }
                }
            }

            items(goals, key = { it.id }) { goal ->
                val progress = SavingsGoalCalculator.calculateProgress(goal.currentAmount, goal.targetAmount)
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(goal.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text("${progress.progressPercent}%", color = accent, fontWeight = FontWeight.Bold)
                        }
                        Text("المدخر: ${"%.0f".format(progress.currentAmount)} / ${"%.0f".format(progress.targetAmount)}")
                        Text(
                            text = if (progress.isGoalReached) "تم تحقيق الهدف بحمد الله" else "المتبقي: ${"%.0f".format(progress.remainingAmount)}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        LinearProgressIndicator(
                            progress = { progress.progressFraction },
                            color = accent,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedButton(
                            onClick = { depositTargetGoal = goal },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("تسجيل إيداع جديد")
                        }
                    }
                }
            }
        }
    }

    depositTargetGoal?.let { goal ->
        AlertDialog(
            onDismissRequest = { depositTargetGoal = null },
            title = { Text("إيداع في: ${goal.title}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = depositAmountText,
                        onValueChange = { depositAmountText = it },
                        label = { Text("المبلغ المضاف") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = depositNote,
                        onValueChange = { depositNote = it },
                        label = { Text("ملاحظة اختيارية") },
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    val amount = depositAmountText.toDoubleOrNull() ?: 0.0
                    if (amount > 0.0) {
                        viewModel.deposit(goal.id, amount, depositNote)
                        depositAmountText = ""
                        depositNote = ""
                        depositTargetGoal = null
                    }
                }) {
                    Text("تأكيد الإيداع")
                }
            },
            dismissButton = {
                TextButton(onClick = { depositTargetGoal = null }) {
                    Text("إلغاء")
                }
            }
        )
    }
}
