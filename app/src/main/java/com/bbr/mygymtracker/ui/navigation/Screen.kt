package com.bbr.mygymtracker.ui.navigation

sealed class Screen(val route: String) {
    data object Onboarding : Screen("onboarding")
    data object Dashboard : Screen("dashboard")
    data object Exercises : Screen("exercises")
    data object History : Screen("history")
    data object TemplateBuilder : Screen("template_builder?templateId={templateId}") {
        fun createRoute(templateId: Long? = null) =
            "template_builder?templateId=${templateId ?: -1}"
    }
    data object ActiveWorkout : Screen("active_workout/{sessionId}") {
        fun createRoute(sessionId: Long) = "active_workout/$sessionId"
    }
    data object WorkoutSummary : Screen("workout_summary/{sessionId}") {
        fun createRoute(sessionId: Long) = "workout_summary/$sessionId"
    }
    data object Profile : Screen("profile")
    data object Settings : Screen("settings")
}
