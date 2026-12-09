package com.nizam.app.ui.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nizam.app.core.model.BusyWindow
import com.nizam.app.core.model.GrammaticalGender
import com.nizam.app.core.model.LifeAspect
import com.nizam.app.core.model.MaritalStatus
import com.nizam.app.data.local.entity.UserProfileEntity
import com.nizam.app.data.repository.AspectsRepository
import com.nizam.app.data.repository.ContextRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class OnboardingUiState(
    val isLoading: Boolean = true,
    val profile: UserProfileEntity = UserProfileEntity(),
    val aspectScores: Map<LifeAspect, Int> = LifeAspect.entries.associateWith { 5 },
    val isSaved: Boolean = false
)

class OnboardingViewModel(
    private val contextRepository: ContextRepository,
    private val aspectsRepository: AspectsRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(OnboardingUiState())
    val uiState: StateFlow<OnboardingUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val existing = contextRepository.getProfile()
            val scores = aspectsRepository.getAspectScores()
            _uiState.update {
                it.copy(
                    isLoading = false,
                    profile = existing,
                    aspectScores = LifeAspect.entries.associateWith { aspect -> scores[aspect] ?: 5 }
                )
            }
        }
    }

    fun updateName(name: String) {
        _uiState.update { state ->
            val currentSalutation = state.profile.salutation
            val autoSalutation = if (currentSalutation.isBlank() || currentSalutation == state.profile.name) {
                name
            } else {
                currentSalutation
            }
            state.copy(profile = state.profile.copy(name = name, salutation = autoSalutation))
        }
    }

    fun updateSalutation(salutation: String) {
        _uiState.update { it.copy(profile = it.profile.copy(salutation = salutation)) }
    }

    fun updateGender(gender: GrammaticalGender) {
        _uiState.update { it.copy(profile = it.profile.copy(grammaticalGender = gender)) }
    }

    fun updateMaritalStatus(status: MaritalStatus) {
        _uiState.update { it.copy(profile = it.profile.copy(maritalStatus = status)) }
    }

    fun updateSleepTimes(startMinute: Int, endMinute: Int) {
        _uiState.update {
            it.copy(profile = it.profile.copy(sleepStartMinute = startMinute, sleepEndMinute = endMinute))
        }
    }

    fun addBusyWindow(startMinute: Int, endMinute: Int, label: String) {
        val cleanLabel = label.trim().ifEmpty { "انشغال يومي" }
        _uiState.update { state ->
            val updated = state.profile.busyWindows + BusyWindow(startMinute, endMinute, cleanLabel)
            state.copy(profile = state.profile.copy(busyWindows = updated))
        }
    }

    fun removeBusyWindow(index: Int) {
        _uiState.update { state ->
            val updated = state.profile.busyWindows.filterIndexed { i, _ -> i != index }
            state.copy(profile = state.profile.copy(busyWindows = updated))
        }
    }

    fun updateAspectScore(aspect: LifeAspect, score: Int) {
        _uiState.update { state ->
            state.copy(aspectScores = state.aspectScores + (aspect to score.coerceIn(1, 10)))
        }
    }

    fun saveAndContinue(onCompleted: () -> Unit) {
        viewModelScope.launch {
            val cleanProfile = _uiState.value.profile.copy(
                name = _uiState.value.profile.name.trim(),
                salutation = _uiState.value.profile.salutation.trim().ifEmpty {
                    _uiState.value.profile.name.trim()
                },
                onboardingCompleted = true
            )
            contextRepository.saveProfile(cleanProfile)
            _uiState.value.aspectScores.forEach { (aspect, score) ->
                aspectsRepository.setAspectScore(aspect, score)
            }
            _uiState.update { it.copy(profile = cleanProfile, isSaved = true) }
            onCompleted()
        }
    }
}
