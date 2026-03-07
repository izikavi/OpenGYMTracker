package com.bbr.mygymtracker.ui.screen.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.bbr.mygymtracker.MyGymTrackerApp
import com.bbr.mygymtracker.data.local.entity.WorkoutSessionEntity
import com.bbr.mygymtracker.data.local.entity.WorkoutTemplateEntity
import com.bbr.mygymtracker.data.repository.SettingsRepository
import com.bbr.mygymtracker.data.repository.WorkoutRepository
import com.bbr.mygymtracker.domain.model.UnitSystem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class DashboardState(
    val templates: List<WorkoutTemplateEntity> = emptyList(),
    val recentSessions: List<WorkoutSessionEntity> = emptyList(),
    val activeSession: WorkoutSessionEntity? = null,
    val unitSystem: UnitSystem = UnitSystem.METRIC,
    val isLoading: Boolean = true
)

class DashboardViewModel(
    private val workoutRepository: WorkoutRepository,
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    private val _state = MutableStateFlow(DashboardState())
    val state: StateFlow<DashboardState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            combine(
                workoutRepository.getAllTemplates(),
                workoutRepository.getCompletedSessions(),
                settingsRepository.preferences
            ) { templates, sessions, prefs ->
                Triple(templates, sessions, prefs)
            }.collect { (templates, sessions, prefs) ->
                _state.update {
                    it.copy(
                        templates = templates,
                        recentSessions = sessions.take(5),
                        unitSystem = prefs.unitSystem,
                        isLoading = false
                    )
                }
            }
        }
        checkActiveSession()
    }

    private fun checkActiveSession() {
        viewModelScope.launch {
            val active = workoutRepository.getActiveSession()
            _state.update { it.copy(activeSession = active) }
        }
    }

    fun startEmptyWorkout(onStarted: (Long) -> Unit) {
        viewModelScope.launch {
            val sessionId = workoutRepository.startSession(null, null)
            onStarted(sessionId)
        }
    }

    fun startFromTemplate(template: WorkoutTemplateEntity, onStarted: (Long) -> Unit) {
        viewModelScope.launch {
            val sessionId = workoutRepository.startSession(template.id, template.name)
            // Copy template exercises to session
            val templateWithExercises = workoutRepository.getTemplateWithExercises(template.id)
            templateWithExercises?.exercises?.forEachIndexed { index, templateExercise ->
                val sessionExerciseId = workoutRepository.addSessionExercise(
                    com.bbr.mygymtracker.data.local.entity.SessionExerciseEntity(
                        sessionId = sessionId,
                        exerciseId = templateExercise.exerciseId,
                        exerciseName = "", // will be resolved from exercise table
                        orderIndex = index,
                        restSeconds = templateExercise.restSeconds
                    )
                )
                // Create empty sets based on template targets
                repeat(templateExercise.targetSets) { setIdx ->
                    workoutRepository.insertSet(
                        com.bbr.mygymtracker.data.local.entity.SessionSetEntity(
                            sessionExerciseId = sessionExerciseId,
                            setIndex = setIdx,
                            weightGrams = null,
                            reps = templateExercise.targetReps,
                            isCompleted = false
                        )
                    )
                }
            }
            onStarted(sessionId)
        }
    }

    fun deleteTemplate(template: WorkoutTemplateEntity) {
        viewModelScope.launch {
            workoutRepository.deleteTemplate(template)
        }
    }

    companion object {
        fun factory(app: MyGymTrackerApp) = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return DashboardViewModel(app.workoutRepository, app.settingsRepository) as T
            }
        }
    }
}
