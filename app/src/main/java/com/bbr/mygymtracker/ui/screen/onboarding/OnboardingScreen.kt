package com.bbr.mygymtracker.ui.screen.onboarding

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.bbr.mygymtracker.MyGymTrackerApp
import com.bbr.mygymtracker.domain.model.ActivityLevel
import com.bbr.mygymtracker.domain.model.UnitSystem

@Composable
fun OnboardingScreen(
    onComplete: () -> Unit,
    viewModel: OnboardingViewModel = viewModel(
        factory = OnboardingViewModel.factory(
            LocalContext.current.applicationContext as MyGymTrackerApp
        )
    )
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(32.dp))

        Text(
            text = "Welcome to GYM Tracker",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.primary
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Step indicator
        StepIndicator(currentStep = state.currentStep, totalSteps = 4)

        Spacer(modifier = Modifier.height(32.dp))

        AnimatedContent(targetState = state.currentStep, label = "onboarding_step") { step ->
            when (step) {
                0 -> NameAgeStep(state, viewModel)
                1 -> HeightWeightStep(state, viewModel)
                2 -> ActivityLevelStep(state, viewModel)
                3 -> SummaryStep(state, viewModel, onComplete)
            }
        }

        state.error?.let { error ->
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = error,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall
            )
        }

        Spacer(modifier = Modifier.weight(1f))

        // Navigation buttons
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            if (state.currentStep > 0) {
                OutlinedButton(onClick = { viewModel.previousStep() }) {
                    Text("Back")
                }
            } else {
                Spacer(modifier = Modifier.size(1.dp))
            }

            if (state.currentStep < 3) {
                Button(onClick = { viewModel.nextStep() }) {
                    Text("Next")
                }
            } else {
                Button(
                    onClick = { viewModel.saveProfile(onComplete) },
                    enabled = !state.isSaving
                ) {
                    if (state.isSaving) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp))
                    } else {
                        Text("Get Started")
                    }
                }
            }
        }
    }
}

@Composable
private fun StepIndicator(currentStep: Int, totalSteps: Int) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        repeat(totalSteps) { index ->
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(
                        if (index <= currentStep) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.surfaceVariant
                    )
            )
        }
    }
}

@Composable
private fun NameAgeStep(state: OnboardingState, viewModel: OnboardingViewModel) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text("Let's get to know you", style = MaterialTheme.typography.titleLarge)
        Spacer(modifier = Modifier.height(24.dp))

        OutlinedTextField(
            value = state.name,
            onValueChange = { viewModel.updateName(it) },
            label = { Text("Name") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = state.age,
            onValueChange = { viewModel.updateAge(it) },
            label = { Text("Age") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun HeightWeightStep(state: OnboardingState, viewModel: OnboardingViewModel) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text("Your measurements", style = MaterialTheme.typography.titleLarge)
        Spacer(modifier = Modifier.height(24.dp))

        val heightLabel = when (state.unitSystem) {
            UnitSystem.METRIC -> "Height (cm)"
            UnitSystem.IMPERIAL -> "Height (inches)"
        }
        val weightLabel = when (state.unitSystem) {
            UnitSystem.METRIC -> "Weight (kg)"
            UnitSystem.IMPERIAL -> "Weight (lbs)"
        }

        OutlinedTextField(
            value = state.height,
            onValueChange = { viewModel.updateHeight(it) },
            label = { Text(heightLabel) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = state.weight,
            onValueChange = { viewModel.updateWeight(it) },
            label = { Text(weightLabel) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun ActivityLevelStep(state: OnboardingState, viewModel: OnboardingViewModel) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text("Activity Level", style = MaterialTheme.typography.titleLarge)
        Spacer(modifier = Modifier.height(24.dp))

        ActivityLevel.entries.forEach { level ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
                    .clickable { viewModel.updateActivityLevel(level) },
                colors = CardDefaults.cardColors(
                    containerColor = if (state.activityLevel == level)
                        MaterialTheme.colorScheme.primaryContainer
                    else MaterialTheme.colorScheme.surfaceVariant
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    text = level.displayName,
                    modifier = Modifier.padding(16.dp),
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        }
    }
}

@Composable
private fun SummaryStep(
    state: OnboardingState,
    viewModel: OnboardingViewModel,
    onComplete: () -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text("All set!", style = MaterialTheme.typography.titleLarge)
        Spacer(modifier = Modifier.height(24.dp))

        val unitLabel = when (state.unitSystem) {
            UnitSystem.METRIC -> "Metric"
            UnitSystem.IMPERIAL -> "Imperial"
        }

        SummaryRow("Name", state.name)
        SummaryRow("Age", state.age)
        SummaryRow("Height", "${state.height} ${if (state.unitSystem == UnitSystem.METRIC) "cm" else "in"}")
        SummaryRow("Weight", "${state.weight} ${if (state.unitSystem == UnitSystem.METRIC) "kg" else "lbs"}")
        SummaryRow("Activity", state.activityLevel?.displayName ?: "")
        SummaryRow("Units", unitLabel)
    }
}

@Composable
private fun SummaryRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(text = value, style = MaterialTheme.typography.bodyLarge)
    }
}
