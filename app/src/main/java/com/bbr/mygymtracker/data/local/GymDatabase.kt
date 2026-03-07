package com.bbr.mygymtracker.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.bbr.mygymtracker.data.local.dao.ExerciseDao
import com.bbr.mygymtracker.data.local.dao.PersonalRecordDao
import com.bbr.mygymtracker.data.local.dao.UserProfileDao
import com.bbr.mygymtracker.data.local.dao.WorkoutSessionDao
import com.bbr.mygymtracker.data.local.dao.WorkoutTemplateDao
import com.bbr.mygymtracker.data.local.entity.ExerciseEntity
import com.bbr.mygymtracker.data.local.entity.PersonalRecordEntity
import com.bbr.mygymtracker.data.local.entity.SessionExerciseEntity
import com.bbr.mygymtracker.data.local.entity.SessionSetEntity
import com.bbr.mygymtracker.data.local.entity.TemplateExerciseEntity
import com.bbr.mygymtracker.data.local.entity.UserProfileEntity
import com.bbr.mygymtracker.data.local.entity.WorkoutSessionEntity
import com.bbr.mygymtracker.data.local.entity.WorkoutTemplateEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        ExerciseEntity::class,
        WorkoutTemplateEntity::class,
        TemplateExerciseEntity::class,
        WorkoutSessionEntity::class,
        SessionExerciseEntity::class,
        SessionSetEntity::class,
        UserProfileEntity::class,
        PersonalRecordEntity::class
    ],
    version = 1,
    exportSchema = true
)
abstract class GymDatabase : RoomDatabase() {
    abstract fun exerciseDao(): ExerciseDao
    abstract fun workoutTemplateDao(): WorkoutTemplateDao
    abstract fun workoutSessionDao(): WorkoutSessionDao
    abstract fun userProfileDao(): UserProfileDao
    abstract fun personalRecordDao(): PersonalRecordDao

    companion object {
        @Volatile
        private var INSTANCE: GymDatabase? = null

        fun getInstance(context: Context): GymDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    GymDatabase::class.java,
                    "gym_tracker.db"
                )
                    .addCallback(SeedDatabaseCallback(context))
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}

private class SeedDatabaseCallback(private val context: Context) : RoomDatabase.Callback() {
    override fun onCreate(db: SupportSQLiteDatabase) {
        super.onCreate(db)
        CoroutineScope(Dispatchers.IO).launch {
            val database = GymDatabase.getInstance(context)
            val exerciseDao = database.exerciseDao()
            val templateDao = database.workoutTemplateDao()

            // Seed exercises
            if (exerciseDao.count() == 0) {
                exerciseDao.insertAll(SeedData.exercises)
            }

            // Seed pre-written templates
            seedTemplates(exerciseDao, templateDao)
        }
    }

    private suspend fun seedTemplates(
        exerciseDao: ExerciseDao,
        templateDao: WorkoutTemplateDao
    ) {
        val now = System.currentTimeMillis()
        // Collect all exercises to build a name->id lookup
        val allExercises = exerciseDao.getAllExercisesOnce()
        val exerciseByName = allExercises.associateBy { it.name }

        for (seedTemplate in SeedData.templates) {
            val templateId = templateDao.insertTemplate(
                WorkoutTemplateEntity(
                    name = seedTemplate.name,
                    description = seedTemplate.description,
                    createdAt = now,
                    updatedAt = now
                )
            )

            val templateExercises = seedTemplate.exercises.mapIndexedNotNull { idx, seedEx ->
                val exerciseId = exerciseByName[seedEx.exerciseName]?.id ?: return@mapIndexedNotNull null
                TemplateExerciseEntity(
                    templateId = templateId,
                    exerciseId = exerciseId,
                    orderIndex = idx,
                    targetSets = seedEx.targetSets,
                    targetReps = seedEx.targetReps,
                    restSeconds = seedEx.restSeconds
                )
            }
            templateDao.insertTemplateExercises(templateExercises)
        }
    }
}
