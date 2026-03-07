package com.bbr.mygymtracker.ui.screen.exercises

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.bbr.mygymtracker.MyGymTrackerApp
import com.bbr.mygymtracker.data.local.entity.ExerciseEntity
import com.bbr.mygymtracker.data.repository.ExerciseRepository
import kotlinx.coroutines.flow.Flow

class ExercisesViewModel(
    private val exerciseRepository: ExerciseRepository
) : ViewModel() {

    val exercises: Flow<List<ExerciseEntity>> = exerciseRepository.getAllExercises()

    companion object {
        fun factory(app: MyGymTrackerApp) = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return ExercisesViewModel(app.exerciseRepository) as T
            }
        }
    }
}
