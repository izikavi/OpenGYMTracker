package com.bbr.mygymtracker.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.bbr.mygymtracker.ui.screen.activeworkout.ActiveWorkoutScreen
import com.bbr.mygymtracker.ui.screen.dashboard.DashboardScreen
import com.bbr.mygymtracker.ui.screen.exercises.ExercisesScreen
import com.bbr.mygymtracker.ui.screen.history.HistoryScreen
import com.bbr.mygymtracker.ui.screen.onboarding.OnboardingScreen
import com.bbr.mygymtracker.ui.screen.profile.ProfileScreen
import com.bbr.mygymtracker.ui.screen.settings.SettingsScreen
import com.bbr.mygymtracker.ui.screen.summary.WorkoutSummaryScreen
import com.bbr.mygymtracker.ui.screen.templatebuilder.TemplateBuilderScreen

@Composable
fun GymNavGraph(
    navController: NavHostController,
    startDestination: String,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier
    ) {
        composable(Screen.Onboarding.route) {
            OnboardingScreen(
                onComplete = {
                    navController.navigate(Screen.Dashboard.route) {
                        popUpTo(Screen.Onboarding.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Dashboard.route) {
            DashboardScreen(
                onStartEmptyWorkout = { sessionId ->
                    navController.navigate(Screen.ActiveWorkout.createRoute(sessionId))
                },
                onStartFromTemplate = { sessionId ->
                    navController.navigate(Screen.ActiveWorkout.createRoute(sessionId))
                },
                onCreateTemplate = {
                    navController.navigate(Screen.TemplateBuilder.createRoute())
                },
                onEditTemplate = { templateId ->
                    navController.navigate(Screen.TemplateBuilder.createRoute(templateId))
                },
                onResumeWorkout = { sessionId ->
                    navController.navigate(Screen.ActiveWorkout.createRoute(sessionId))
                }
            )
        }

        composable(
            route = Screen.TemplateBuilder.route,
            arguments = listOf(
                navArgument("templateId") {
                    defaultValue = -1L
                    type = NavType.LongType
                }
            )
        ) {
            TemplateBuilderScreen(
                onSaved = { navController.popBackStack() },
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.ActiveWorkout.route,
            arguments = listOf(
                navArgument("sessionId") { type = NavType.LongType }
            )
        ) {
            ActiveWorkoutScreen(
                onFinished = { sessionId ->
                    navController.navigate(Screen.WorkoutSummary.createRoute(sessionId)) {
                        popUpTo(Screen.Dashboard.route)
                    }
                },
                onDiscard = {
                    navController.navigate(Screen.Dashboard.route) {
                        popUpTo(Screen.Dashboard.route) { inclusive = true }
                    }
                }
            )
        }

        composable(
            route = Screen.WorkoutSummary.route,
            arguments = listOf(
                navArgument("sessionId") { type = NavType.LongType }
            )
        ) {
            WorkoutSummaryScreen(
                onDone = {
                    navController.navigate(Screen.Dashboard.route) {
                        popUpTo(Screen.Dashboard.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Exercises.route) {
            ExercisesScreen()
        }

        composable(Screen.History.route) {
            HistoryScreen()
        }

        composable(Screen.Profile.route) {
            ProfileScreen(
                onNavigateToSettings = {
                    navController.navigate(Screen.Settings.route)
                }
            )
        }

        composable(Screen.Settings.route) {
            SettingsScreen()
        }
    }
}
