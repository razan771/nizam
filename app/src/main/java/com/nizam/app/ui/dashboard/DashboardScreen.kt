package com.nizam.app.ui.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.nizam.app.core.model.LifeAspect
import com.nizam.app.domain.engine.AspectSectorState
import com.nizam.app.domain.engine.ContextualNotificationEngine

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    viewModel: DashboardViewModel,
    onOpenAspect: (LifeAspect) -> Unit,
    onEditContext: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenUsageGuide: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    var showVoiceSheet by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.refreshUsageStats()
    }

    val callName = state.profile.salutation.ifBlank { state.profile.name }.trim()
    val greeting = if (callName.isNotEmpty()) "أهلاً يا $callName" else "أهلاً بك في نظام"
    val tone = ContextualNotificationEngine.resolveTone(
        state.balance.sectors.associate { it.aspect to it.score }
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(greeting, style = MaterialTheme.typography.titleLarge)
                        Text(
                            text = "نبرة اليوم: ${tone.labelAr}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                },
                actions = {
                    IconButton(onClick = onEditContext) {
                        Icon(Icons.Default.Edit, contentDescription = "تحديث السياق")
                    }
                    IconButton(onClick = onOpenSettings) {
                        Icon(Icons.Default.Settings, contentDescription = "الإعدادات والأذونات")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { showVoiceSheet = true }) {
                Icon(Icons.Default.Mic, contentDescription = "إنشاء منبه صوتي")
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Balance Wheel Card
            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            "دائرة الاتزان اليومي",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        BalanceWheelCanvas(
                            summary = state.balance,
                            onSectorClick = onOpenAspect
                        )
                        val neglected = state.balance.mostNeglected
                        if (neglected != null) {
                            AssistChip(
                                onClick = { onOpenAspect(neglected) },
                                label = {
                                    Text("الجانب الأكثر احتياجاً الآن: ${neglected.titleAr}")
                                }
                            )
                        }
                    }
                }
            }

            // Contextual Notification Preview & Test
            state.nextNotificationPreview?.let { plan ->
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = plan.title,
                                    style = MaterialTheme.typography.titleMedium
                                )
                                IconButton(onClick = viewModel::sendContextualNotificationNow) {
                                    Icon(
                                        Icons.Default.NotificationsActive,
                                        contentDescription = "إرسال إشعار تجريبي"
                                    )
                                }
                            }
                            Text(
                                text = plan.message,
                                style = MaterialTheme.typography.bodyMedium
                            )
                            if (!plan.shouldSendNow && plan.suppressReason != null) {
                                Text(
                                    text = "مؤجّل تلقائياً (${plan.suppressReason})",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }

            // Social Usage Card
            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("مراقبة تطبيقات التواصل", style = MaterialTheme.typography.titleMedium)
                        if (state.hasUsagePermission) {
                            val used = state.todayUsage?.totalSocialMinutes ?: 0
                            val limit = state.profile.socialDailyLimitMinutes.coerceAtLeast(1)
                            val late = state.todayUsage?.lateNightSocialMinutes ?: 0
                            Text("الاستخدام اليوم: $used دقيقة من أصل $limit دقيقة (ليلاً: $late د)")
                            LinearProgressIndicator(
                                progress = { (used.toFloat() / limit.toFloat()).coerceIn(0f, 1f) },
                                modifier = Modifier.fillMaxWidth()
                            )
                        } else {
                            Text(
                                "فعّل إذن إحصاءات الاستخدام لمراقبة وقت تطبيقات التواصل محلياً وتنبيهك بلطف قبل السهر.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            OutlinedButton(onClick = onOpenUsageGuide) {
                                Text("تفعيل مراقبة الاستخدام")
                            }
                        }
                    }
                }
            }

            // 8 Life Aspects Grid (2 columns inside LazyColumn)
            item {
                Text(
                    "جوانب الاتزان الثمانية",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            val rows = state.balance.sectors.chunked(2)
            items(rows.size) { rowIndex ->
                val pair = rows[rowIndex]
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    pair.forEach { sector ->
                        AspectCard(
                            sector = sector,
                            onClick = { onOpenAspect(sector.aspect) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (pair.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(72.dp)) }
        }
    }

    if (showVoiceSheet) {
        QuickVoiceAlarmSheet(
            profile = state.profile,
            onDismiss = { showVoiceSheet = false },
            onCreateAlarm = viewModel::createQuickVoiceAlarm
        )
    }
}

@Composable
private fun AspectCard(
    sector: AspectSectorState,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val aspect = sector.aspect
    val accent = Color(com.nizam.app.domain.engine.AspectScorePalette.band(sector.score).colorHex)

    Card(
        modifier = modifier.clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        listOf(accent.copy(alpha = 0.88f), accent)
                    )
                )
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(12.dp)
                        .clip(CircleShape)
                        .background(Color.White)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = aspect.titleAr,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
            Text(
                text = aspect.toolTitleAr,
                style = MaterialTheme.typography.labelMedium,
                color = Color.White.copy(alpha = 0.9f)
            )
            Text(
                text = "${sector.score} / 10",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Text(
                text = aspect.subtitleAr,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                color = Color.White.copy(alpha = 0.9f)
            )
            LinearProgressIndicator(
                progress = { sector.score / 10f },
                color = Color.White,
                trackColor = Color.White.copy(alpha = 0.28f),
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
