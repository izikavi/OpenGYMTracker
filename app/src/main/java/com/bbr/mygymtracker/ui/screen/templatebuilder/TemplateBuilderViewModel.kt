package com.bbr.mygymtracker.ui.screen.templatebuilder

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.CreationExtras
import com.bbr.mygymtracker.MyGymTrackerApp
import com.bbr.mygymtracker.data.local.entity.ExerciseEntity
import com.bbr.mygymtracker.data.local.entity.TemplateExerciseEntity
import com.bbr.mygymtracker.data.local.entity.WorkoutTemplateEntity
import com.bbr.mygymtracker.data.repository.ExerciseRepository
import com.bbr.mygymtracker.data.repository.WorkoutRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class TemplateExerciseUi(
    val exerciseId: Long,
    val exerciseName: String,
    val targetSets: Int = 3,
    val targetReps: Int = 10,
    val restSeconds: Int = 90
)

data class TemplateBuilderState(
    val templateId: Long? = null,
    val name: String = "",
    val description: String = "",
    val exercises: List<TemplateExerciseUi> = emptyList(),
    val availableExercises: List<ExerciseEntity> = emptyList(),
    val searchQuery: String = "",
    val selectedMuscleGroup: String? = null,
    val showExercisePicker: Boolean = false,
    val isSaving: Boolean = false
)

class TemplateBuilderViewModel(
    savedStateHandle: SavedStateHandle,
    private val workoutRepository: WorkoutRepository,
    private val exerciseRepository: ExerciseRepository
) : ViewModel() {

    private val _state = MutableStateFlow(TemplateBuilderState())
    val state: StateFlow<TemplateBuilderState> = _state.asStateFlow()

    init {
        val templateId = savedStateHandle.get<Long>("templateId") ?: -1L
        if (templateId > 0) {
            loadTemplate(templateId)
        }
        loadExercises()
    }

    private fun loadTemplate(templateId: Long) {
        viewModelScope.launch {
            val template = workoutRepository.getTemplateWithExercises(templateId)
            if (template != null) {
                // We need exercise names - load them
                val exercises = mutableListOf<TemplateExerciseUi>()
                for (te in template.exercises.sortedBy { it.orderIndex }) {
                    exercises.add(
                        TemplateExerciseUi(
                            exerciseId = te.exerciseId,
                            exerciseName = "", // Will be filled once available exercises load
                            targetSets = te.targetSets,
                            targetReps = te.targetReps,
                            restSeconds = te.restSeconds
                        )
                    )
                }
                _state.update {
                    it.copy(
                        templateId = templateId,
                        name = template.template.name,
                        description = template.template.description ?: "",
                        exercises = exercises
                    )
                }
            }
        }
    }

    private fun loadExercises() {
        viewModelScope.launch {
            exerciseRepository.getAllExercises().collect { exercises ->
                _state.update { s ->
                    // Fill in exercise names for loaded template exercises
                    val updatedExercises = s.exercises.map { te ->
                        if (te.exerciseName.isEmpty()) {
                            val ex = exercises.find { it.id == te.exerciseId }
                            te.copy(exerciseName = ex?.name ?: "Unknown")
                        } else te
                    }
                    s.copy(availableExercises = exercises, exercises = updatedExercises)
                }
            }
        }
    }

    fun updateName(name: String) = _state.update { it.copy(name = name) }
    fun updateDescription(desc: String) = _state.update { it.copy(description = desc) }
    fun showExercisePicker() = _state.update { it.copy(showExercisePicker = true) }
    fun hideExercisePicker() = _state.update { it.copy(showExercisePicker = false, searchQuery = "", selectedMuscleGroup = null) }
    fun updateSearchQuery(query: String) = _state.update { it.copy(searchQuery = query) }
    fun selectMuscleGroup(group: String?) = _state.update { it.copy(selectedMuscleGroup = group) }

    fun addExercise(exercise: ExerciseEntity) {
        _state.update {
            it.copy(
                exercises = it.exercises + TemplateExerciseUi(
                    exerciseId = exercise.id,
                    exerciseName = exercise.name
                ),
                showExercisePicker = false,
                searchQuery = "",
                selectedMuscleGroup = null
            )
        }
    }

    fun removeExercise(index: Int) {
        _state.update { it.copy(exercises = it.exercises.toMutableList().apply { removeAt(index) }) }
    }

    fun updateSets(index: Int, sets: Int) {
        _state.update {
            val list = it.exercises.toMutableList()
            list[index] = list[index].copy(targetSets = sets)
            it.copy(exercises = list)
        }
    }

    fun updateReps(index: Int, reps: Int) {
        _state.update {
            val list = it.exercises.toMutableList()
            list[index] = list[index].copy(targetReps = reps)
            it.copy(exercises = list)
        }
    }

    fun updateRest(index: Int, seconds: Int) {
        _state.update {
            val list = it.exercises.toMutableList()
            list[index] = list[index].copy(restSeconds = seconds)
            it.copy(exercises = list)
        }
    }

    fun saveTemplate(onSaved: () -> Unit) {
        val s = _state.value
        if (s.name.isBlank()) return
        _state.update { it.copy(isSaving = true) }

        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val template = WorkoutTemplateEntity(
                id = s.templateId ?: 0,
                name = s.name.trim(),
                description = s.description.takeIf { it.isNotBlank() },
                createdAt = if (s.templateId != null) 0 else now, // preserve on edit
                updatedAt = now
            )
            val exercises = s.exercises.mapIndexed { idx, ex ->
                TemplateExerciseEntity(
                    templateId = 0, // will be set by repository
                    exerciseId = ex.exerciseId,
                    orderIndex = idx,
                    targetSets = ex.targetSets,
                    targetReps = ex.targetReps,
                    restSeconds = ex.restSeconds
                )
            }
            workoutRepository.saveTemplate(template, exercises)
            _state.update { it.copy(isSaving = false) }
            onSaved()
        }
    }

    fun getFilteredExercises(): List<ExerciseEntity> {
        val s = _state.value
        var list = s.availableExercises
        if (s.selectedMuscleGroup != null) {
            list = list.filter { it.muscleGroup == s.selectedMuscleGroup }
        }
        if (s.searchQuery.isNotBlank()) {
            list = list.filter { it.name.contains(s.searchQuery, ignoreCase = true) }
        }
        return list
    }

    companion object {
        fun factory(app: MyGymTrackerApp) = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T {
                val savedStateHandle = extras.createSavedStateHandle()
                return TemplateBuilderViewModel(
                    savedStateHandle, app.workoutRepository, app.exerciseRepository
                ) as T
            }
        }
    }
}
