package com.bbr.mygymtracker

import android.app.Application
import com.bbr.mygymtracker.data.local.GymDatabase
import com.bbr.mygymtracker.data.preferences.UserPreferencesManager
import com.bbr.mygymtracker.data.repository.ExerciseRepository
import com.bbr.mygymtracker.data.repository.SettingsRepository
import com.bbr.mygymtracker.data.repository.UserRepository
import com.bbr.mygymtracker.data.repository.WorkoutRepository

class MyGymTrackerApp : Application() {
    val database: GymDatabase by lazy { GymDatabase.getInstance(this) }
    val preferencesManager: UserPreferencesManager by lazy { UserPreferencesManager(this) }

    val exerciseRepository by lazy { ExerciseRepository(database.exerciseDao()) }
    val workoutRepository by lazy {
        WorkoutRepository(
            database.workoutTemplateDao(),
            database.workoutSessionDao(),
            database.personalRecordDao()
        )
    }
    val userRepository by lazy { UserRepository(database.userProfileDao()) }
    val settingsRepository by lazy { SettingsRepository(preferencesManager) }
}
