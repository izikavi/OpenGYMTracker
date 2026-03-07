package com.bbr.mygymtracker.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "workout_sessions")
data class WorkoutSessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val templateId: Long?,
    val templateName: String?,
    val startedAt: Long,
    val finishedAt: Long?,
    val durationSeconds: Long?,
    val totalVolumeGrams: Long?,
    val notes: String? = null
)
