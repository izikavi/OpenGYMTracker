package com.bbr.mygymtracker.ui.screen.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.bbr.mygymtracker.MyGymTrackerApp
import com.bbr.mygymtracker.data.local.entity.UserProfileEntity
import com.bbr.mygymtracker.data.repository.SettingsRepository
import com.bbr.mygymtracker.data.repository.UserRepository
import com.bbr.mygymtracker.domain.model.ActivityLevel
import com.bbr.mygymtracker.domain.model.UnitSystem
import com.bbr.mygymtracker.domain.util.UnitConverter
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class OnboardingState(
    val name: String = "",
    val age: String = "",
    val height: String = "",
    val weight: String = "",
    val activityLevel: ActivityLevel? = null,
    val unitSystem: UnitSystem = UnitSystem.METRIC,
    val currentStep: Int = 0,
    val isSaving: Boolean = false,
    val error: String? = null
)

class OnboardingViewModel(
    private val userRepository: UserRepository,
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    private val _state = MutableStateFlow(OnboardingState())
    val state: StateFlow<OnboardingState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            settingsRepository.preferences.collect { prefs ->
                _state.update { it.copy(unitSystem = prefs.unitSystem) }
            }
        }
    }

    fun updateName(name: String) = _state.update { it.copy(name = name, error = null) }
    fun updateAge(age: String) = _state.update { it.copy(age = age, error = null) }
    fun updateHeight(height: String) = _state.update { it.copy(height = height, error = null) }
    fun updateWeight(weight: String) = _state.update { it.copy(weight = weight, error = null) }
    fun updateActivityLevel(level: ActivityLevel) = _state.update { it.copy(activityLevel = level, error = null) }

    fun nextStep() {
        val s = _state.value
        when (s.currentStep) {
            0 -> {
                if (s.name.isBlank()) {
                    _state.update { it.copy(error = "Please enter your name") }
                    return
                }
                if (s.age.toIntOrNull() == null || s.age.toInt() < 1) {
                    _state.update { it.copy(error = "Please enter a valid age") }
                    return
                }
            }
            1 -> {
                if (s.height.toDoubleOrNull() == null || s.height.toDouble() <= 0) {
                    _state.update { it.copy(error = "Please enter a valid height") }
                    return
                }
                if (s.weight.toDoubleOrNull() == null || s.weight.toDouble() <= 0) {
                    _state.update { it.copy(error = "Please enter a valid weight") }
                    return
                }
            }
            2 -> {
                if (s.activityLevel == null) {
                    _state.update { it.copy(error = "Please select your activity level") }
                    return
                }
            }
        }
        _state.update { it.copy(currentStep = it.currentStep + 1, error = null) }
    }

    fun previousStep() {
        _state.update { it.copy(currentStep = maxOf(0, it.currentStep - 1), error = null) }
    }

    fun saveProfile(onComplete: () -> Unit) {
        val s = _state.value
        _state.update { it.copy(isSaving = true) }

        viewModelScope.launch {
            val heightMm = when (s.unitSystem) {
                UnitSystem.METRIC -> UnitConverter.cmToMm(s.height.toDouble())
                UnitSystem.IMPERIAL -> UnitConverter.cmToMm(s.height.toDouble() * 2.54)
            }
            val weightGrams = when (s.unitSystem) {
                UnitSystem.METRIC -> UnitConverter.kgToGrams(s.weight.toDouble())
                UnitSystem.IMPERIAL -> UnitConverter.lbsToGrams(s.weight.toDouble())
            }

            userRepository.saveProfile(
                UserProfileEntity(
                    name = s.name.trim(),
                    age = s.age.toInt(),
                    heightMm = heightMm,
                    weightGrams = weightGrams,
                    activityLevel = s.activityLevel!!.name,
                    updatedAt = System.currentTimeMillis()
                )
            )
            settingsRepository.completeOnboarding()
            _state.update { it.copy(isSaving = false) }
            onComplete()
        }
    }

    companion object {
        fun factory(app: MyGymTrackerApp) = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return OnboardingViewModel(app.userRepository, app.settingsRepository) as T
            }
        }
    }
}
