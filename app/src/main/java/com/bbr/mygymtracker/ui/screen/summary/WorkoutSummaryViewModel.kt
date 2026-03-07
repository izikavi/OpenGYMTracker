package com.bbr.mygymtracker.ui.screen.summary

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import androidx.core.content.FileProvider
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.CreationExtras
import com.bbr.mygymtracker.MyGymTrackerApp
import com.bbr.mygymtracker.data.repository.SettingsRepository
import com.bbr.mygymtracker.data.repository.WorkoutRepository
import com.bbr.mygymtracker.domain.model.UnitSystem
import com.bbr.mygymtracker.domain.util.UnitConverter
import com.bbr.mygymtracker.domain.util.VolumeCalculator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class ExerciseSummaryUi(
    val exerciseName: String,
    val setsCompleted: Int,
    val bestSetDisplay: String
)

data class PrUi(
    val exerciseName: String,
    val weightDisplay: String,
    val reps: Int
)

data class SummaryState(
    val sessionId: Long = 0,
    val templateName: String? = null,
    val date: String = "",
    val durationFormatted: String = "",
    val totalVolumeDisplay: String = "",
    val totalSets: Int = 0,
    val exerciseSummaries: List<ExerciseSummaryUi> = emptyList(),
    val personalRecords: List<PrUi> = emptyList(),
    val unitSystem: UnitSystem = UnitSystem.METRIC,
    val isLoading: Boolean = true
)

class WorkoutSummaryViewModel(
    savedStateHandle: SavedStateHandle,
    private val workoutRepository: WorkoutRepository,
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    private val _state = MutableStateFlow(SummaryState())
    val state: StateFlow<SummaryState> = _state.asStateFlow()

    init {
        val sessionId = savedStateHandle.get<Long>("sessionId") ?: 0L
        _state.update { it.copy(sessionId = sessionId) }
        loadSummary(sessionId)
    }

    private fun loadSummary(sessionId: Long) {
        viewModelScope.launch {
            val prefs = settingsRepository.preferences.first()
            val unitSystem = prefs.unitSystem

            val session = workoutRepository.getFullSession(sessionId) ?: return@launch
            val dateFormat = SimpleDateFormat("EEEE, MMM d, yyyy", Locale.getDefault())

            val exerciseSummaries = session.exercises.map { ews ->
                val completedSets = ews.sets.filter { it.isCompleted }
                val bestSet = completedSets
                    .filter { it.weightGrams != null && it.reps != null }
                    .maxByOrNull { (it.weightGrams ?: 0) * (it.reps ?: 0) }

                val bestDisplay = if (bestSet != null) {
                    "${UnitConverter.formatWeight(bestSet.weightGrams!!, unitSystem)} x ${bestSet.reps}"
                } else ""

                ExerciseSummaryUi(
                    exerciseName = ews.exercise.exerciseName,
                    setsCompleted = completedSets.size,
                    bestSetDisplay = bestDisplay
                )
            }

            val prs = session.exercises.flatMap { ews ->
                ews.sets.filter { it.isPersonalRecord && it.isCompleted }.map { set ->
                    PrUi(
                        exerciseName = ews.exercise.exerciseName,
                        weightDisplay = UnitConverter.formatWeight(set.weightGrams ?: 0, unitSystem),
                        reps = set.reps ?: 0
                    )
                }
            }

            val totalSets = session.exercises.sumOf { it.sets.count { s -> s.isCompleted } }

            _state.update {
                it.copy(
                    templateName = session.session.templateName,
                    date = dateFormat.format(Date(session.session.startedAt)),
                    durationFormatted = VolumeCalculator.formatDuration(session.session.durationSeconds ?: 0),
                    totalVolumeDisplay = UnitConverter.formatWeight(session.session.totalVolumeGrams ?: 0, unitSystem),
                    totalSets = totalSets,
                    exerciseSummaries = exerciseSummaries,
                    personalRecords = prs,
                    unitSystem = unitSystem,
                    isLoading = false
                )
            }
        }
    }

    fun shareAsImage(context: Context) {
        val s = _state.value
        viewModelScope.launch {
            val bitmap = createSummaryBitmap(s)
            val file = File(context.cacheDir, "shared_images").apply { mkdirs() }
            val imageFile = File(file, "workout_summary.png")
            FileOutputStream(imageFile).use { out ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
            }

            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                imageFile
            )

            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "image/png"
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(shareIntent, "Share Workout Summary"))
        }
    }

    private fun createSummaryBitmap(state: SummaryState): Bitmap {
        val width = 800
        val lineHeight = 40f
        val lines = mutableListOf<String>()

        lines.add(state.templateName ?: "Workout Summary")
        lines.add(state.date)
        lines.add("")
        lines.add("Duration: ${state.durationFormatted}")
        lines.add("Total Volume: ${state.totalVolumeDisplay}")
        lines.add("Sets Completed: ${state.totalSets}")
        lines.add("")

        if (state.personalRecords.isNotEmpty()) {
            lines.add("--- Personal Records ---")
            state.personalRecords.forEach { pr ->
                lines.add("${pr.exerciseName}: ${pr.weightDisplay} x ${pr.reps}")
            }
            lines.add("")
        }

        lines.add("--- Exercises ---")
        state.exerciseSummaries.forEach { ex ->
            lines.add("${ex.exerciseName}: ${ex.setsCompleted} sets | Best: ${ex.bestSetDisplay}")
        }

        val height = ((lines.size + 2) * lineHeight + 80).toInt()
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        canvas.drawColor(Color.parseColor("#1A1A2E"))

        val titlePaint = Paint().apply {
            color = Color.WHITE
            textSize = 28f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }
        val bodyPaint = Paint().apply {
            color = Color.parseColor("#CCCCCC")
            textSize = 22f
            isAntiAlias = true
        }
        val prPaint = Paint().apply {
            color = Color.parseColor("#FFD700")
            textSize = 22f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }

        var y = 50f
        lines.forEachIndexed { idx, line ->
            val paint = when {
                idx == 0 -> titlePaint
                line.startsWith("---") -> titlePaint
                line.contains("Personal Record") || (state.personalRecords.isNotEmpty() &&
                    lines.indexOf("--- Personal Records ---").let { prIdx ->
                        prIdx >= 0 && idx > prIdx && idx < lines.indexOf("")
                    }) -> prPaint
                else -> bodyPaint
            }
            canvas.drawText(line, 30f, y, paint)
            y += lineHeight
        }

        return bitmap
    }

    companion object {
        fun factory(app: MyGymTrackerApp) = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T {
                val savedStateHandle = extras.createSavedStateHandle()
                return WorkoutSummaryViewModel(
                    savedStateHandle, app.workoutRepository, app.settingsRepository
                ) as T
            }
        }
    }
}
