package com.nizam.app.ui.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nizam.app.core.model.LifeAspect
import com.nizam.app.core.model.AlarmRepeatMode
import com.nizam.app.core.util.DateTimeUtils
import com.nizam.app.data.local.entity.SocialUsageEntity
import com.nizam.app.data.local.entity.UserProfileEntity
import com.nizam.app.data.repository.AlarmRepository
import com.nizam.app.data.repository.AspectsRepository
import com.nizam.app.data.repository.ContextRepository
import com.nizam.app.data.repository.UsageRepository
import com.nizam.app.domain.engine.BalanceSummary
import com.nizam.app.domain.engine.BalanceWheelCalculator
import com.nizam.app.domain.engine.ContextualNotificationEngine
import com.nizam.app.domain.engine.ContextualNotificationPlan
import com.nizam.app.notification.NizamNotificationManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class DashboardUiState(
    val profile: UserProfileEntity = UserProfileEntity(),
    val balance: BalanceSummary = BalanceWheelCalculator.calculate(emptyList()),
    val todayUsage: SocialUsageEntity? = null,
    val hasUsagePermission: Boolean = false,
    val nextNotificationPreview: ContextualNotificationPlan? = null
)

class DashboardViewModel(
    private val contextRepository: ContextRepository,
    private val aspectsRepository: AspectsRepository,
    private val alarmRepository: AlarmRepository,
    private val usageRepository: UsageRepository,
    private val notificationManager: NizamNotificationManager
) : ViewModel() {

    private val hasUsagePermFlow = MutableStateFlow(usageRepository.hasUsagePermission())

    val uiState: StateFlow<DashboardUiState> = combine(
        contextRepository.observeProfile(),
        aspectsRepository.observeBalanceSummary(),
        usageRepository.observeTodayUsage(),
        hasUsagePermFlow
    ) { profile, balance, usage, hasUsagePerm ->
        val aspectScores = balance.sectors.associate { it.aspect to it.score }
        val plan = ContextualNotificationEngine.decideNextNotification(
            profile = profile,
            currentMinuteOfDay = DateTimeUtils.currentMinuteOfDay(),
            aspectScores = aspectScores
        )
        DashboardUiState(
            profile = profile,
            balance = balance,
            todayUsage = usage,
            hasUsagePermission = hasUsagePerm,
            nextNotificationPreview = plan
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = DashboardUiState()
    )

    fun refreshUsageStats() {
        viewModelScope.launch {
            hasUsagePermFlow.value = usageRepository.hasUsagePermission()
            usageRepository.refreshAndAnalyzeUsage()
        }
    }

    fun createQuickVoiceAlarm(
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

    fun sendContextualNotificationNow() {
        viewModelScope.launch {
            val state = uiState.value
            val plan = state.nextNotificationPreview ?: return@launch
            notificationManager.showDeepLinkNotification(
                notificationId = 2000 + plan.selectedAspect.ordinal,
                channelId = NizamNotificationManager.CHANNEL_CONTEXTUAL,
                title = plan.title,
                message = plan.message,
                deepLinkUri = plan.deepLink
            )
        }
    }

    fun openAspectHint(aspect: LifeAspect): String = aspect.defaultDeepLink
}
