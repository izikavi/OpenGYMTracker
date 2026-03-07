package com.bbr.mygymtracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.bbr.mygymtracker.domain.model.ThemeMode
import com.bbr.mygymtracker.domain.model.UserPreferences
import com.bbr.mygymtracker.ui.components.GymBottomBar
import com.bbr.mygymtracker.ui.navigation.GymNavGraph
import com.bbr.mygymtracker.ui.navigation.Screen
import com.bbr.mygymtracker.ui.theme.MyGymTrackerTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val app = application as MyGymTrackerApp
            val preferences by app.settingsRepository.preferences
                .collectAsStateWithLifecycle(initialValue = UserPreferences())

            val darkTheme = when (preferences.themeMode) {
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
            }

            MyGymTrackerTheme(darkTheme = darkTheme) {
                val navController = rememberNavController()
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = navBackStackEntry?.destination?.route

                val startDestination = if (preferences.hasCompletedOnboarding)
                    Screen.Dashboard.route else Screen.Onboarding.route

                val bottomBarRoutes = listOf(
                    Screen.Dashboard.route,
                    Screen.Exercises.route,
                    Screen.History.route,
                    Screen.Profile.route
                )

                Scaffold(
                    bottomBar = {
                        if (currentRoute in bottomBarRoutes) {
                            GymBottomBar(
                                navController = navController,
                                currentRoute = currentRoute
                            )
                        }
                    }
                ) { padding ->
                    GymNavGraph(
                        navController = navController,
                        startDestination = startDestination,
                        modifier = Modifier.padding(padding)
                    )
                }
            }
        }
    }
}
