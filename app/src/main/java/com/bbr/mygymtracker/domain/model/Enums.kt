package com.bbr.mygymtracker.domain.model

enum class ThemeMode { LIGHT, DARK, SYSTEM }

enum class UnitSystem { METRIC, IMPERIAL }

enum class ActivityLevel(val displayName: String) {
    SEDENTARY("Sedentary"),
    LIGHT("Light (1-2 days/week)"),
    MODERATE("Moderate (3-4 days/week)"),
    ACTIVE("Active (5-6 days/week)"),
    VERY_ACTIVE("Very Active (Daily)")
}

enum class MuscleGroup(val displayName: String) {
    CHEST("Chest"),
    BACK("Back"),
    SHOULDERS("Shoulders"),
    LEGS("Legs"),
    ARMS("Arms"),
    CORE("Core")
}

enum class Equipment(val displayName: String) {
    BARBELL("Barbell"),
    DUMBBELL("Dumbbell"),
    CABLE("Cable"),
    MACHINE("Machine"),
    BODYWEIGHT("Bodyweight"),
    OTHER("Other")
}
