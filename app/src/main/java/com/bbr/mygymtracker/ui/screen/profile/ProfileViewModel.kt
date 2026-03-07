package com.bbr.mygymtracker.ui.screen.profile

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
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ProfileState(
    val name: String = "",
    val age: Int = 0,
    val heightMm: Long = 0,
    val weightGrams: Long = 0,
    val activityLevel: ActivityLevel? = null,
    val unitSystem: UnitSystem = UnitSystem.METRIC,
    val isEditing: Boolean = false,
    val isSaving: Boolean = false,
    val editName: String = "",
    val editAge: String = "",
    val editHeight: String = "",
    val editWeight: String = "",
    val editActivityLevel: ActivityLevel? = null
)

class ProfileViewModel(
    private val userRepository: UserRepository,
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    private val _state = MutableStateFlow(ProfileState())
    val state: StateFlow<ProfileState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            combine(
                userRepository.getProfile(),
                settingsRepository.preferences
            ) { profile, prefs ->
                Pair(profile, prefs)
            }.collect { (profile, prefs) ->
                if (profile != null) {
                    _state.update {
                        it.copy(
                            name = profile.name,
                            age = profile.age,
                            heightMm = profile.heightMm,
                            weightGrams = profile.weightGrams,
                            activityLevel = try {
                                ActivityLevel.valueOf(profile.activityLevel)
                            } catch (_: Exception) { null },
                            unitSystem = prefs.unitSystem
                        )
                    }
                }
            }
        }
    }

    fun startEditing() {
        val s = _state.value
        val heightDisplay = when (s.unitSystem) {
            UnitSystem.METRIC -> "%.1f".format(UnitConverter.mmToCm(s.heightMm))
            UnitSystem.IMPERIAL -> "%.1f".format(UnitConverter.mmToInches(s.heightMm))
        }
        val weightDisplay = when (s.unitSystem) {
            UnitSystem.METRIC -> "%.1f".format(UnitConverter.gramsToKg(s.weightGrams))
            UnitSystem.IMPERIAL -> "%.1f".format(UnitConverter.gramsToLbs(s.weightGrams))
        }
        _state.update {
            it.copy(
                isEditing = true,
                editName = s.name,
                editAge = s.age.toString(),
                editHeight = heightDisplay,
                editWeight = weightDisplay,
                editActivityLevel = s.activityLevel
            )
        }
    }

    fun cancelEditing() = _state.update { it.copy(isEditing = false) }

    fun updateEditName(v: String) = _state.update { it.copy(editName = v) }
    fun updateEditAge(v: String) = _state.update { it.copy(editAge = v) }
    fun updateEditHeight(v: String) = _state.update { it.copy(editHeight = v) }
    fun updateEditWeight(v: String) = _state.update { it.copy(editWeight = v) }
    fun updateEditActivityLevel(v: ActivityLevel) = _state.update { it.copy(editActivityLevel = v) }

    fun saveChanges() {
        val s = _state.value
        _state.update { it.copy(isSaving = true) }

        viewModelScope.launch {
            val heightMm = when (s.unitSystem) {
                UnitSystem.METRIC -> UnitConverter.cmToMm(s.editHeight.toDouble())
                UnitSystem.IMPERIAL -> (s.editHeight.toDouble() * 25.4).toLong()
            }
            val weightGrams = when (s.unitSystem) {
                UnitSystem.METRIC -> UnitConverter.kgToGrams(s.editWeight.toDouble())
                UnitSystem.IMPERIAL -> UnitConverter.lbsToGrams(s.editWeight.toDouble())
            }

            userRepository.saveProfile(
                UserProfileEntity(
                    name = s.editName.trim(),
                    age = s.editAge.toIntOrNull() ?: s.age,
                    heightMm = heightMm,
                    weightGrams = weightGrams,
                    activityLevel = (s.editActivityLevel ?: s.activityLevel)?.name ?: "MODERATE",
                    updatedAt = System.currentTimeMillis()
                )
            )
            _state.update { it.copy(isEditing = false, isSaving = false) }
        }
    }

    companion object {
        fun factory(app: MyGymTrackerApp) = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return ProfileViewModel(app.userRepository, app.settingsRepository) as T
            }
        }
    }
}
