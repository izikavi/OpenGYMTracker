package com.bbr.mygymtracker.ui.screen.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.bbr.mygymtracker.MyGymTrackerApp
import com.bbr.mygymtracker.data.local.entity.WorkoutSessionEntity
import com.bbr.mygymtracker.data.repository.SettingsRepository
import com.bbr.mygymtracker.data.repository.WorkoutRepository
import com.bbr.mygymtracker.domain.model.UnitSystem
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class HistoryViewModel(
    workoutRepository: WorkoutRepository,
    settingsRepository: SettingsRepository
) : ViewModel() {

    val sessions: Flow<List<WorkoutSessionEntity>> = workoutRepository.getCompletedSessions()
    val unitSystem: Flow<UnitSystem> = settingsRepository.preferences.map { it.unitSystem }

    companion object {
        fun factory(app: MyGymTrackerApp) = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return HistoryViewModel(app.workoutRepository, app.settingsRepository) as T
            }
        }
    }
}
