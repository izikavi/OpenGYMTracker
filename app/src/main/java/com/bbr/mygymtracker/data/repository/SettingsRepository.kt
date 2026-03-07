package com.bbr.mygymtracker.data.repository

import com.bbr.mygymtracker.data.preferences.UserPreferencesManager
import com.bbr.mygymtracker.domain.model.ThemeMode
import com.bbr.mygymtracker.domain.model.UnitSystem
import com.bbr.mygymtracker.domain.model.UserPreferences
import kotlinx.coroutines.flow.Flow

class SettingsRepository(private val prefsManager: UserPreferencesManager) {
    val preferences: Flow<UserPreferences> = prefsManager.preferencesFlow

    suspend fun setTheme(mode: ThemeMode) = prefsManager.setThemeMode(mode)

    suspend fun setUnits(system: UnitSystem) = prefsManager.setUnitSystem(system)

    suspend fun completeOnboarding() = prefsManager.setOnboardingComplete()
}
