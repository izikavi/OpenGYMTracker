package com.bbr.mygymtracker.ui.screen.activeworkout

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.CreationExtras
import com.bbr.mygymtracker.MyGymTrackerApp
import com.bbr.mygymtracker.data.local.entity.PersonalRecordEntity
import com.bbr.mygymtracker.data.local.entity.SessionExerciseEntity
import com.bbr.mygymtracker.data.local.entity.SessionSetEntity
import com.bbr.mygymtracker.data.repository.ExerciseRepository
import com.bbr.mygymtracker.data.repository.SettingsRepository
import com.bbr.mygymtracker.data.repository.WorkoutRepository
import com.bbr.mygymtracker.domain.model.UnitSystem
import com.bbr.mygymtracker.domain.util.UnitConverter
import com.bbr.mygymtracker.domain.util.VolumeCalculator
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ActiveSetUi(
    val id: Long = 0,
    val setIndex: Int,
    val weightText: String = "",
    val repsText: String = "",
    val weightGrams: Long? = null,
    val reps: Int? = null,
    val isCompleted: Boolean = false,
    val isPersonalRecord: Boolean = false
)

data class ActiveExerciseUi(
    val sessionExerciseId: Long,
    val exerciseId: Long,
    val exerciseName: String,
    val restSeconds: Int,
    val sets: List<ActiveSetUi>
)

data class ActiveWorkoutState(
    val sessionId: Long = 0,
    val templateName: String? = null,
    val exercises: List<ActiveExerciseUi> = emptyList(),
    val elapsedSeconds: Long = 0,
    val restTimerActive: Boolean = false,
    val restTimerRemaining: Int = 0,
    val restTimerTotal: Int = 0,
    val unitSystem: UnitSystem = UnitSystem.METRIC,
    val showPlateCalculator: Boolean = false,
    val plateCalcExerciseIdx: Int = -1,
    val plateCalcSetIdx: Int = -1,
    val showFinishDialog: Boolean = false,
    val hasUnfinishedSets: Boolean = false,
    val showExercisePicker: Boolean = false,
    val availableExercises: List<com.bbr.mygymtracker.data.local.entity.ExerciseEntity> = emptyList(),
    val exerciseSearchQuery: String = "",
    val exerciseFilterMuscle: String? = null,
    val exerciseFilterEquipment: String? = null,
    val showDiscardConfirm: Boolean = false,
    val isLoading: Boolean = true
)

class ActiveWorkoutViewModel(
    savedStateHandle: SavedStateHandle,
    private val workoutRepository: WorkoutRepository,
    private val exerciseRepository: ExerciseRepository,
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    private val _state = MutableStateFlow(ActiveWorkoutState())
    val state: StateFlow<ActiveWorkoutState> = _state.asStateFlow()

    private var timerJob: Job? = null
    private var restTimerJob: Job? = null
    private var startTimeMillis: Long = 0

    init {
        val sessionId = savedStateHandle.get<Long>("sessionId") ?: 0L
        _state.update { it.copy(sessionId = sessionId) }
        loadSession(sessionId)
        startElapsedTimer()
        loadPreferences()
        loadAvailableExercises()
    }

    private fun loadPreferences() {
        viewModelScope.launch {
            settingsRepository.preferences.collect { prefs ->
                _state.update { it.copy(unitSystem = prefs.unitSystem) }
            }
        }
    }

    private fun loadAvailableExercises() {
        viewModelScope.launch {
            exerciseRepository.getAllExercises().collect { exercises ->
                _state.update { it.copy(availableExercises = exercises) }
            }
        }
    }

    private fun loadSession(sessionId: Long) {
        viewModelScope.launch {
            val session = workoutRepository.getFullSession(sessionId) ?: return@launch
            startTimeMillis = session.session.startedAt
            _state.update { it.copy(templateName = session.session.templateName) }

            workoutRepository.getSessionExercisesWithSets(sessionId).collect { exercisesWithSets ->
                val uiExercises = exercisesWithSets.map { ews ->
                    ActiveExerciseUi(
                        sessionExerciseId = ews.exercise.id,
                        exerciseId = ews.exercise.exerciseId,
                        exerciseName = ews.exercise.exerciseName,
                        restSeconds = ews.exercise.restSeconds,
                        sets = ews.sets.sortedBy { it.setIndex }.map { set ->
                            ActiveSetUi(
                                id = set.id,
                                setIndex = set.setIndex,
                                weightText = set.weightGrams?.let {
                                    "%.1f".format(UnitConverter.displayWeightValue(it, _state.value.unitSystem))
                                } ?: "",
                                repsText = set.reps?.toString() ?: "",
                                weightGrams = set.weightGrams,
                                reps = set.reps,
                                isCompleted = set.isCompleted,
                                isPersonalRecord = set.isPersonalRecord
                            )
                        }
                    )
                }
                _state.update { it.copy(exercises = uiExercises, isLoading = false) }
            }
        }
    }

    private fun startElapsedTimer() {
        timerJob = viewModelScope.launch {
            while (true) {
                val elapsed = if (startTimeMillis > 0)
                    (System.currentTimeMillis() - startTimeMillis) / 1000
                else 0
                _state.update { it.copy(elapsedSeconds = elapsed) }
                delay(1000)
            }
        }
    }

    fun updateWeight(exerciseIdx: Int, setIdx: Int, text: String) {
        _state.update {
            val exercises = it.exercises.toMutableList()
            val sets = exercises[exerciseIdx].sets.toMutableList()
            val weightGrams = text.toDoubleOrNull()?.let { w ->
                UnitConverter.inputToGrams(w, it.unitSystem)
            }
            sets[setIdx] = sets[setIdx].copy(weightText = text, weightGrams = weightGrams)
            exercises[exerciseIdx] = exercises[exerciseIdx].copy(sets = sets)
            it.copy(exercises = exercises)
        }
    }

    fun updateReps(exerciseIdx: Int, setIdx: Int, text: String) {
        _state.update {
            val exercises = it.exercises.toMutableList()
            val sets = exercises[exerciseIdx].sets.toMutableList()
            sets[setIdx] = sets[setIdx].copy(repsText = text, reps = text.toIntOrNull())
            exercises[exerciseIdx] = exercises[exerciseIdx].copy(sets = sets)
            it.copy(exercises = exercises)
        }
    }

    fun completeSet(exerciseIdx: Int, setIdx: Int) {
        val s = _state.value
        val exercise = s.exercises[exerciseIdx]
        val set = exercise.sets[setIdx]

        if (set.weightGrams == null || set.reps == null) return

        viewModelScope.launch {
            // Check for PR
            val prevMax = workoutRepository.getMaxWeightForExerciseAtReps(
                exercise.exerciseId, set.reps
            )
            val isPR = prevMax == null || set.weightGrams > prevMax

            val updatedSet = SessionSetEntity(
                id = set.id,
                sessionExerciseId = exercise.sessionExerciseId,
                setIndex = set.setIndex,
                weightGrams = set.weightGrams,
                reps = set.reps,
                isCompleted = true,
                isPersonalRecord = isPR
            )
            workoutRepository.updateSet(updatedSet)

            if (isPR) {
                workoutRepository.insertPersonalRecord(
                    PersonalRecordEntity(
                        exerciseId = exercise.exerciseId,
                        weightGrams = set.weightGrams,
                        reps = set.reps,
                        achievedAt = System.currentTimeMillis()
                    )
                )
            }

            // Start rest timer
            startRestTimer(exercise.restSeconds)
        }
    }

    fun uncompleteSet(exerciseIdx: Int, setIdx: Int) {
        val s = _state.value
        val exercise = s.exercises[exerciseIdx]
        val set = exercise.sets[setIdx]

        viewModelScope.launch {
            val updatedSet = SessionSetEntity(
                id = set.id,
                sessionExerciseId = exercise.sessionExerciseId,
                setIndex = set.setIndex,
                weightGrams = set.weightGrams,
                reps = set.reps,
                isCompleted = false,
                isPersonalRecord = false
            )
            workoutRepository.updateSet(updatedSet)
        }
    }

    fun addSet(exerciseIdx: Int) {
        val exercise = _state.value.exercises[exerciseIdx]
        val nextIndex = exercise.sets.size

        viewModelScope.launch {
            workoutRepository.insertSet(
                SessionSetEntity(
                    sessionExerciseId = exercise.sessionExerciseId,
                    setIndex = nextIndex,
                    weightGrams = null,
                    reps = null,
                    isCompleted = false
                )
            )
        }
    }

    fun showExercisePicker() = _state.update { it.copy(showExercisePicker = true) }
    fun hideExercisePicker() = _state.update { it.copy(showExercisePicker = false, exerciseSearchQuery = "", exerciseFilterMuscle = null, exerciseFilterEquipment = null) }
    fun updateExerciseSearch(q: String) = _state.update { it.copy(exerciseSearchQuery = q) }
    fun filterByMuscle(group: String?) = _state.update { it.copy(exerciseFilterMuscle = group) }
    fun filterByEquipment(equipment: String?) = _state.update { it.copy(exerciseFilterEquipment = equipment) }

    fun addExercise(exercise: com.bbr.mygymtracker.data.local.entity.ExerciseEntity) {
        val s = _state.value
        val orderIndex = s.exercises.size

        viewModelScope.launch {
            val sessionExerciseId = workoutRepository.addSessionExercise(
                SessionExerciseEntity(
                    sessionId = s.sessionId,
                    exerciseId = exercise.id,
                    exerciseName = exercise.name,
                    orderIndex = orderIndex,
                    restSeconds = 90
                )
            )
            // Add 3 empty sets
            repeat(3) { idx ->
                workoutRepository.insertSet(
                    SessionSetEntity(
                        sessionExerciseId = sessionExerciseId,
                        setIndex = idx,
                        weightGrams = null,
                        reps = null,
                        isCompleted = false
                    )
                )
            }
            _state.update { it.copy(showExercisePicker = false, exerciseSearchQuery = "") }
        }
    }

    // Plate Calculator
    fun openPlateCalculator(exerciseIdx: Int, setIdx: Int) {
        _state.update {
            it.copy(showPlateCalculator = true, plateCalcExerciseIdx = exerciseIdx, plateCalcSetIdx = setIdx)
        }
    }

    fun closePlateCalculator() {
        _state.update { it.copy(showPlateCalculator = false) }
    }

    fun applyPlateResult(weightGrams: Long) {
        val s = _state.value
        val displayVal = "%.1f".format(UnitConverter.displayWeightValue(weightGrams, s.unitSystem))
        updateWeight(s.plateCalcExerciseIdx, s.plateCalcSetIdx, displayVal)
        closePlateCalculator()
    }

    // Rest timer
    private fun startRestTimer(seconds: Int) {
        restTimerJob?.cancel()
        _state.update { it.copy(restTimerActive = true, restTimerRemaining = seconds, restTimerTotal = seconds) }
        restTimerJob = viewModelScope.launch {
            for (i in seconds downTo 0) {
                _state.update { it.copy(restTimerRemaining = i) }
                if (i > 0) delay(1000)
            }
            _state.update { it.copy(restTimerActive = false) }
        }
    }

    fun cancelRestTimer() {
        restTimerJob?.cancel()
        _state.update { it.copy(restTimerActive = false) }
    }

    // Finish flow
    fun requestFinish() {
        val hasUnfinished = _state.value.exercises.any { ex ->
            ex.sets.any { !it.isCompleted }
        }
        _state.update { it.copy(showFinishDialog = true, hasUnfinishedSets = hasUnfinished) }
    }

    fun dismissFinishDialog() = _state.update { it.copy(showFinishDialog = false) }

    fun requestDiscard() = _state.update { it.copy(showDiscardConfirm = true) }
    fun dismissDiscardConfirm() = _state.update { it.copy(showDiscardConfirm = false) }

    fun discardWorkout(onDiscarded: () -> Unit) {
        val s = _state.value
        viewModelScope.launch {
            workoutRepository.deleteSession(s.sessionId)
            timerJob?.cancel()
            restTimerJob?.cancel()
            onDiscarded()
        }
    }

    fun confirmFinish(discardIncomplete: Boolean, onFinished: (Long) -> Unit) {
        val s = _state.value
        viewModelScope.launch {
            if (discardIncomplete) {
                workoutRepository.discardIncompleteSets(s.sessionId)
            } else {
                workoutRepository.markAllSetsComplete(s.sessionId)
            }

            // Calculate total volume from completed sets
            val fullSession = workoutRepository.getFullSession(s.sessionId)
            val totalVolume = fullSession?.let { VolumeCalculator.calculateTotalVolume(it.exercises) } ?: 0L
            val duration = s.elapsedSeconds

            workoutRepository.finishSession(s.sessionId, totalVolume, duration)
            timerJob?.cancel()
            restTimerJob?.cancel()
            onFinished(s.sessionId)
        }
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
        restTimerJob?.cancel()
    }

    companion object {
        fun factory(app: MyGymTrackerApp) = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T {
                val savedStateHandle = extras.createSavedStateHandle()
                return ActiveWorkoutViewModel(
                    savedStateHandle, app.workoutRepository, app.exerciseRepository, app.settingsRepository
                ) as T
            }
        }
    }
}
