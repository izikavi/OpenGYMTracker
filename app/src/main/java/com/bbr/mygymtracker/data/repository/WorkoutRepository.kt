package com.bbr.mygymtracker.data.repository

import com.bbr.mygymtracker.data.local.dao.PersonalRecordDao
import com.bbr.mygymtracker.data.local.dao.SessionExerciseWithSets
import com.bbr.mygymtracker.data.local.dao.SessionWithDetails
import com.bbr.mygymtracker.data.local.dao.TemplateWithExercises
import com.bbr.mygymtracker.data.local.dao.WorkoutSessionDao
import com.bbr.mygymtracker.data.local.dao.WorkoutTemplateDao
import com.bbr.mygymtracker.data.local.entity.PersonalRecordEntity
import com.bbr.mygymtracker.data.local.entity.SessionExerciseEntity
import com.bbr.mygymtracker.data.local.entity.SessionSetEntity
import com.bbr.mygymtracker.data.local.entity.TemplateExerciseEntity
import com.bbr.mygymtracker.data.local.entity.WorkoutSessionEntity
import com.bbr.mygymtracker.data.local.entity.WorkoutTemplateEntity
import kotlinx.coroutines.flow.Flow

class WorkoutRepository(
    private val templateDao: WorkoutTemplateDao,
    private val sessionDao: WorkoutSessionDao,
    private val personalRecordDao: PersonalRecordDao
) {
    // Templates
    fun getAllTemplates(): Flow<List<WorkoutTemplateEntity>> = templateDao.getAllTemplates()

    suspend fun getTemplateWithExercises(id: Long): TemplateWithExercises? =
        templateDao.getTemplateWithExercises(id)

    suspend fun saveTemplate(
        template: WorkoutTemplateEntity,
        exercises: List<TemplateExerciseEntity>
    ): Long {
        val templateId = if (template.id == 0L) {
            templateDao.insertTemplate(template)
        } else {
            templateDao.updateTemplate(template)
            template.id
        }
        templateDao.clearTemplateExercises(templateId)
        templateDao.insertTemplateExercises(
            exercises.map { it.copy(templateId = templateId) }
        )
        return templateId
    }

    suspend fun deleteTemplate(template: WorkoutTemplateEntity) =
        templateDao.deleteTemplate(template)

    // Sessions
    suspend fun startSession(
        templateId: Long?,
        templateName: String?
    ): Long {
        return sessionDao.insertSession(
            WorkoutSessionEntity(
                templateId = templateId,
                templateName = templateName,
                startedAt = System.currentTimeMillis(),
                finishedAt = null,
                durationSeconds = null,
                totalVolumeGrams = null
            )
        )
    }

    suspend fun getActiveSession(): WorkoutSessionEntity? = sessionDao.getActiveSession()

    fun getSessionExercisesWithSets(sessionId: Long): Flow<List<SessionExerciseWithSets>> =
        sessionDao.getSessionExercisesWithSets(sessionId)

    suspend fun addSessionExercise(exercise: SessionExerciseEntity): Long =
        sessionDao.insertSessionExercise(exercise)

    suspend fun insertSet(set: SessionSetEntity): Long = sessionDao.insertSet(set)

    suspend fun updateSet(set: SessionSetEntity) = sessionDao.updateSet(set)

    suspend fun finishSession(sessionId: Long, totalVolumeGrams: Long, durationSeconds: Long) {
        val session = sessionDao.getSessionById(sessionId) ?: return
        sessionDao.updateSession(
            session.copy(
                finishedAt = System.currentTimeMillis(),
                durationSeconds = durationSeconds,
                totalVolumeGrams = totalVolumeGrams
            )
        )
    }

    suspend fun discardIncompleteSets(sessionId: Long) {
        val details = sessionDao.getFullSession(sessionId) ?: return
        for (exercise in details.exercises) {
            sessionDao.deleteIncompleteSets(exercise.exercise.id)
        }
    }

    suspend fun markAllSetsComplete(sessionId: Long) {
        val details = sessionDao.getFullSession(sessionId) ?: return
        for (exercise in details.exercises) {
            for (set in exercise.sets) {
                if (!set.isCompleted) {
                    sessionDao.updateSet(set.copy(isCompleted = true))
                }
            }
        }
    }

    suspend fun getMaxWeightForExerciseAtReps(exerciseId: Long, reps: Int): Long? =
        sessionDao.getMaxWeightForExerciseAtReps(exerciseId, reps)

    suspend fun getFullSession(sessionId: Long): SessionWithDetails? =
        sessionDao.getFullSession(sessionId)

    fun getCompletedSessions(): Flow<List<WorkoutSessionEntity>> =
        sessionDao.getCompletedSessions()

    suspend fun deleteSession(sessionId: Long) = sessionDao.deleteSession(sessionId)

    // Personal Records
    suspend fun insertPersonalRecord(record: PersonalRecordEntity): Long =
        personalRecordDao.insert(record)

    fun getRecentRecords(limit: Int = 10): Flow<List<PersonalRecordEntity>> =
        personalRecordDao.getRecentRecords(limit)
}
