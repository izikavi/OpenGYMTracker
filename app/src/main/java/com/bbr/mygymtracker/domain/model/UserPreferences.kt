package com.bbr.mygymtracker.domain.model

data class UserPreferences(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val unitSystem: UnitSystem = UnitSystem.METRIC,
    val hasCompletedOnboarding: Boolean = false
)
