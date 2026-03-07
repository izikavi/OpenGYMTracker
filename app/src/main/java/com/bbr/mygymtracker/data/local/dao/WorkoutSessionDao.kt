package com.bbr.mygymtracker.data.local.dao

import androidx.room.Dao
import androidx.room.Embedded
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Relation
import androidx.room.Transaction
import androidx.room.Update
import com.bbr.mygymtracker.data.local.entity.SessionExerciseEntity
import com.bbr.mygymtracker.data.local.entity.SessionSetEntity
import com.bbr.mygymtracker.data.local.entity.WorkoutSessionEntity
import kotlinx.coroutines.flow.Flow

data class SessionExerciseWithSets(
    @Embedded val exercise: SessionExerciseEntity,
    @Relation(parentColumn = "id", entityColumn = "sessionExerciseId")
    val sets: List<SessionSetEntity>
)

data class SessionWithDetails(
    @Embedded val session: WorkoutSessionEntity,
    @Relation(
        entity = SessionExerciseEntity::class,
        parentColumn = "id",
        entityColumn = "sessionId"
    )
    val exercises: List<SessionExerciseWithSets>
)

@Dao
interface WorkoutSessionDao {
    @Insert
    suspend fun insertSession(session: WorkoutSessionEntity): Long

    @Update
    suspend fun updateSession(session: WorkoutSessionEntity)

    @Insert
    suspend fun insertSessionExercise(exercise: SessionExerciseEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSet(set: SessionSetEntity): Long

    @Update
    suspend fun updateSet(set: SessionSetEntity)

    @Query("SELECT * FROM workout_sessions WHERE finishedAt IS NULL LIMIT 1")
    suspend fun getActiveSession(): WorkoutSessionEntity?

    @Query("SELECT * FROM workout_sessions WHERE id = :id")
    suspend fun getSessionById(id: Long): WorkoutSessionEntity?

    @Transaction
    @Query("SELECT * FROM session_exercises WHERE sessionId = :sessionId ORDER BY orderIndex")
    fun getSessionExercisesWithSets(sessionId: Long): Flow<List<SessionExerciseWithSets>>

    @Query("SELECT * FROM session_sets WHERE sessionExerciseId = :sessionExerciseId ORDER BY setIndex")
    fun getSetsForExercise(sessionExerciseId: Long): Flow<List<SessionSetEntity>>

    @Query("SELECT * FROM workout_sessions WHERE finishedAt IS NOT NULL ORDER BY finishedAt DESC")
    fun getCompletedSessions(): Flow<List<WorkoutSessionEntity>>

    @Query("""
        SELECT MAX(ss.weightGrams) FROM session_sets ss
        INNER JOIN session_exercises se ON ss.sessionExerciseId = se.id
        WHERE se.exerciseId = :exerciseId AND ss.reps = :reps AND ss.isCompleted = 1
    """)
    suspend fun getMaxWeightForExerciseAtReps(exerciseId: Long, reps: Int): Long?

    @Transaction
    @Query("SELECT * FROM workout_sessions WHERE id = :sessionId")
    suspend fun getFullSession(sessionId: Long): SessionWithDetails?

    @Query("DELETE FROM session_sets WHERE sessionExerciseId = :sessionExerciseId AND isCompleted = 0")
    suspend fun deleteIncompleteSets(sessionExerciseId: Long)

    @Query("DELETE FROM workout_sessions WHERE id = :sessionId")
    suspend fun deleteSession(sessionId: Long)
}
