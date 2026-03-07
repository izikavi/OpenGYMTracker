package com.bbr.mygymtracker.domain.util

import com.bbr.mygymtracker.data.local.dao.SessionExerciseWithSets

object VolumeCalculator {
    fun calculateTotalVolume(exercises: List<SessionExerciseWithSets>): Long {
        return exercises.flatMap { it.sets }
            .filter { it.isCompleted && it.weightGrams != null && it.reps != null }
            .sumOf { it.weightGrams!! * it.reps!! }
    }

    fun formatDuration(seconds: Long): String {
        val hours = seconds / 3600
        val minutes = (seconds % 3600) / 60
        val secs = seconds % 60
        return if (hours > 0) {
            "%d:%02d:%02d".format(hours, minutes, secs)
        } else {
            "%d:%02d".format(minutes, secs)
        }
    }
}
