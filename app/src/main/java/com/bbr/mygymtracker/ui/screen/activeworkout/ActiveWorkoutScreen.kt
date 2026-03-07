package com.bbr.mygymtracker.ui.screen.activeworkout

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.bbr.mygymtracker.MyGymTrackerApp
import com.bbr.mygymtracker.domain.util.UnitConverter
import com.bbr.mygymtracker.domain.util.VolumeCalculator
import com.bbr.mygymtracker.ui.theme.GoldPR
import com.bbr.mygymtracker.ui.theme.GreenSuccess

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ActiveWorkoutScreen(
    onFinished: (Long) -> Unit,
    onDiscard: () -> Unit,
    viewModel: ActiveWorkoutViewModel = viewModel(
        factory = ActiveWorkoutViewModel.factory(
            LocalContext.current.applicationContext as MyGymTrackerApp
        )
    )
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    if (state.isLoading) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    val elapsedMinutes = state.elapsedSeconds / 60

    Scaffold(
        topBar = {
            TopAppBar(
                navigationIcon = {
                    IconButton(onClick = { viewModel.requestDiscard() }) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                },
                title = {
                    Column {
                        Text(
                            state.templateName ?: "Quick Workout",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            "Started ${elapsedMinutes}m ago",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                actions = {
                    Button(
                        onClick = { viewModel.requestFinish() },
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary
                        )
                    ) {
                        Text("Finish", fontWeight = FontWeight.Bold)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Rest timer banner
            if (state.restTimerActive) {
                item {
                    RestTimerBanner(
                        remaining = state.restTimerRemaining,
                        total = state.restTimerTotal,
                        onCancel = { viewModel.cancelRestTimer() }
                    )
                }
            }

            // Inline plate calculator
            if (state.showPlateCalculator) {
                item {
                    PlateCalculatorCard(
                        unitSystem = state.unitSystem,
                        onClose = { viewModel.closePlateCalculator() },
                        onApply = { weightGrams -> viewModel.applyPlateResult(weightGrams) }
                    )
                }
            }

            // Exercise cards
            itemsIndexed(state.exercises) { exerciseIdx, exercise ->
                ActiveExerciseCard(
                    exercise = exercise,
                    unitSystem = state.unitSystem,
                    onWeightChange = { setIdx, text ->
                        viewModel.updateWeight(exerciseIdx, setIdx, text)
                    },
                    onRepsChange = { setIdx, text ->
                        viewModel.updateReps(exerciseIdx, setIdx, text)
                    },
                    onCompleteSet = { setIdx ->
                        viewModel.completeSet(exerciseIdx, setIdx)
                    },
                    onUncompleteSet = { setIdx ->
                        viewModel.uncompleteSet(exerciseIdx, setIdx)
                    },
                    onOpenPlateCalc = { setIdx ->
                        viewModel.openPlateCalculator(exerciseIdx, setIdx)
                    },
                    onAddSet = { viewModel.addSet(exerciseIdx) }
                )
            }

            // Add Exercise button
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .clickable { viewModel.showExercisePicker() },
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                    ),
                    border = androidx.compose.foundation.BorderStroke(
                        1.dp,
                        MaterialTheme.colorScheme.outlineVariant
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.Add,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            "Add Exercise",
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            // Bottom action buttons
            item {
                Spacer(modifier = Modifier.height(8.dp))

                // Finish Workout button
                Button(
                    onClick = { viewModel.requestFinish() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .height(52.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    )
                ) {
                    Text(
                        "Finish Workout",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Discard Workout text button
                TextButton(
                    onClick = { viewModel.requestDiscard() },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        "DISCARD WORKOUT",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }

    // Exercise picker bottom sheet
    if (state.showExercisePicker) {
        ExercisePickerForWorkout(state, viewModel)
    }

    // Finish dialog
    if (state.showFinishDialog) {
        FinishWorkoutDialog(
            hasUnfinished = state.hasUnfinishedSets,
            onDiscard = { viewModel.confirmFinish(discardIncomplete = true, onFinished) },
            onMarkComplete = { viewModel.confirmFinish(discardIncomplete = false, onFinished) },
            onCancel = { viewModel.dismissFinishDialog() }
        )
    }

    // Discard confirm dialog
    if (state.showDiscardConfirm) {
        AlertDialog(
            onDismissRequest = { viewModel.dismissDiscardConfirm() },
            title = { Text("Discard Workout") },
            text = { Text("Are you sure you want to discard this workout? All progress will be lost.") },
            confirmButton = {
                Button(
                    onClick = { viewModel.discardWorkout(onDiscard) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Text("Discard")
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.dismissDiscardConfirm() }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun RestTimerBanner(remaining: Int, total: Int, onCancel: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer
        ),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.Timer,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                        tint = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Rest Timer", style = MaterialTheme.typography.titleSmall)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    val minutes = remaining / 60
                    val seconds = remaining % 60
                    Text(
                        "%02d:%02d".format(minutes, seconds),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    IconButton(onClick = onCancel, modifier = Modifier.size(24.dp)) {
                        Icon(Icons.Default.Close, contentDescription = "Cancel", modifier = Modifier.size(16.dp))
                    }
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            LinearProgressIndicator(
                progress = { if (total > 0) remaining.toFloat() / total else 0f },
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(4.dp)),
            )
        }
    }
}

@Composable
private fun ActiveExerciseCard(
    exercise: ActiveExerciseUi,
    unitSystem: com.bbr.mygymtracker.domain.model.UnitSystem,
    onWeightChange: (Int, String) -> Unit,
    onRepsChange: (Int, String) -> Unit,
    onCompleteSet: (Int) -> Unit,
    onUncompleteSet: (Int) -> Unit,
    onOpenPlateCalc: (Int) -> Unit,
    onAddSet: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Exercise header with name and History link
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    exercise.exerciseName,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    "History",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Sets
            exercise.sets.forEachIndexed { setIdx, set ->
                SetInputRow(
                    set = set,
                    setNumber = setIdx + 1,
                    restSeconds = exercise.restSeconds,
                    unitSystem = unitSystem,
                    onWeightChange = { onWeightChange(setIdx, it) },
                    onRepsChange = { onRepsChange(setIdx, it) },
                    onComplete = { onCompleteSet(setIdx) },
                    onUncomplete = { onUncompleteSet(setIdx) },
                    onOpenPlateCalc = { onOpenPlateCalc(setIdx) }
                )
                if (setIdx < exercise.sets.lastIndex) {
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Add Set - dashed style card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onAddSet() },
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color.Transparent
                ),
                border = androidx.compose.foundation.BorderStroke(
                    1.dp,
                    MaterialTheme.colorScheme.outlineVariant
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Default.Add,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        "Add Set",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun SetInputRow(
    set: ActiveSetUi,
    setNumber: Int,
    restSeconds: Int,
    unitSystem: com.bbr.mygymtracker.domain.model.UnitSystem,
    onWeightChange: (String) -> Unit,
    onRepsChange: (String) -> Unit,
    onComplete: () -> Unit,
    onUncomplete: () -> Unit,
    onOpenPlateCalc: () -> Unit
) {
    val restMinutes = restSeconds / 60
    val restSecs = restSeconds % 60

    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (set.isCompleted)
                GreenSuccess.copy(alpha = 0.08f)
            else
                MaterialTheme.colorScheme.surfaceContainerHigh
        )
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            // Top row: set number circle + target + rest timer
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Blue set number circle
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(
                            if (set.isPersonalRecord) GoldPR
                            else MaterialTheme.colorScheme.primary
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "$setNumber",
                        color = Color.White,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                // Target info
                Text(
                    "Target: ${set.weightText.ifEmpty { "—" }} ${UnitConverter.weightUnitLabel(unitSystem)} x ${set.repsText.ifEmpty { "—" }}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f)
                )

                // Rest timer indicator
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.Timer,
                        contentDescription = null,
                        modifier = Modifier.size(14.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.width(2.dp))
                    Text(
                        "%02d:%02d".format(restMinutes, restSecs),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Bottom row: weight field + reps field + plate calc + checkmark
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Weight input
                OutlinedTextField(
                    value = set.weightText,
                    onValueChange = onWeightChange,
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    textStyle = MaterialTheme.typography.bodyMedium.copy(textAlign = TextAlign.Center),
                    placeholder = { Text(UnitConverter.weightUnitLabel(unitSystem), style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth()) },
                    enabled = !set.isCompleted,
                    shape = RoundedCornerShape(8.dp)
                )

                // Reps input
                OutlinedTextField(
                    value = set.repsText,
                    onValueChange = onRepsChange,
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    textStyle = MaterialTheme.typography.bodyMedium.copy(textAlign = TextAlign.Center),
                    placeholder = { Text("Reps", style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth()) },
                    enabled = !set.isCompleted,
                    shape = RoundedCornerShape(8.dp)
                )

                // Plate calc icon button
                IconButton(
                    onClick = onOpenPlateCalc,
                    modifier = Modifier.size(36.dp),
                    enabled = !set.isCompleted
                ) {
                    Text(
                        "P",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                // Rounded checkmark button
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(
                            if (set.isCompleted) GreenSuccess
                            else MaterialTheme.colorScheme.surfaceVariant
                        )
                        .border(
                            width = if (set.isCompleted) 0.dp else 1.dp,
                            color = MaterialTheme.colorScheme.outlineVariant,
                            shape = CircleShape
                        )
                        .clickable {
                            if (set.isCompleted) onUncomplete() else onComplete()
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.Check,
                        contentDescription = if (set.isCompleted) "Completed" else "Complete",
                        modifier = Modifier.size(20.dp),
                        tint = if (set.isCompleted) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun FinishWorkoutDialog(
    hasUnfinished: Boolean,
    onDiscard: () -> Unit,
    onMarkComplete: () -> Unit,
    onCancel: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onCancel,
        title = { Text("Finish Workout") },
        text = {
            if (hasUnfinished) {
                Text("You have unfinished sets. What would you like to do?")
            } else {
                Text("Complete this workout?")
            }
        },
        confirmButton = {
            if (hasUnfinished) {
                Column {
                    TextButton(onClick = onDiscard) {
                        Text("Discard unfinished sets")
                    }
                    Button(onClick = onMarkComplete) {
                        Text("Mark remaining as completed")
                    }
                }
            } else {
                Button(onClick = onMarkComplete) {
                    Text("Finish")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onCancel) {
                Text("Cancel")
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ExercisePickerForWorkout(
    state: ActiveWorkoutState,
    viewModel: ActiveWorkoutViewModel
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val muscleGroups = listOf("CHEST", "BACK", "SHOULDERS", "LEGS", "ARMS", "CORE")
    val equipmentTypes = listOf("BARBELL", "DUMBBELL", "CABLE", "MACHINE", "BODYWEIGHT", "OTHER")

    ModalBottomSheet(
        onDismissRequest = { viewModel.hideExercisePicker() },
        sheetState = sheetState
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 32.dp)
        ) {
            Text("Add Exercise", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = state.exerciseSearchQuery,
                onValueChange = { viewModel.updateExerciseSearch(it) },
                label = { Text("Search") },
                singleLine = true,
                trailingIcon = {
                    if (state.exerciseSearchQuery.isNotEmpty()) {
                        IconButton(onClick = { viewModel.updateExerciseSearch("") }) {
                            Icon(Icons.Default.Close, contentDescription = "Clear")
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))

            // Muscle group filter
            Text("Muscle Group", style = MaterialTheme.typography.labelMedium)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                FilterChip(
                    selected = state.exerciseFilterMuscle == null,
                    onClick = { viewModel.filterByMuscle(null) },
                    label = { Text("All", style = MaterialTheme.typography.labelSmall) }
                )
                muscleGroups.forEach { group ->
                    FilterChip(
                        selected = state.exerciseFilterMuscle == group,
                        onClick = { viewModel.filterByMuscle(group) },
                        label = { Text(group.lowercase().replaceFirstChar { it.uppercase() }, style = MaterialTheme.typography.labelSmall) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Equipment filter
            Text("Equipment", style = MaterialTheme.typography.labelMedium)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                FilterChip(
                    selected = state.exerciseFilterEquipment == null,
                    onClick = { viewModel.filterByEquipment(null) },
                    label = { Text("All", style = MaterialTheme.typography.labelSmall) }
                )
                equipmentTypes.forEach { eq ->
                    FilterChip(
                        selected = state.exerciseFilterEquipment == eq,
                        onClick = { viewModel.filterByEquipment(eq) },
                        label = { Text(eq.lowercase().replaceFirstChar { it.uppercase() }, style = MaterialTheme.typography.labelSmall) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            val filtered = state.availableExercises.filter { exercise ->
                (state.exerciseSearchQuery.isBlank() ||
                    exercise.name.contains(state.exerciseSearchQuery, ignoreCase = true)) &&
                (state.exerciseFilterMuscle == null || exercise.muscleGroup == state.exerciseFilterMuscle) &&
                (state.exerciseFilterEquipment == null || exercise.equipment == state.exerciseFilterEquipment)
            }

            LazyColumn(
                modifier = Modifier.height(300.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                items(filtered) { exercise ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { viewModel.addExercise(exercise) },
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant
                        ),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(exercise.name, style = MaterialTheme.typography.bodyMedium)
                                Text(
                                    exercise.muscleGroup.lowercase().replaceFirstChar { it.uppercase() },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text(
                                exercise.equipment.lowercase().replaceFirstChar { it.uppercase() },
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}
