package com.bbr.mygymtracker.data.repository

import com.bbr.mygymtracker.data.local.dao.ExerciseDao
import com.bbr.mygymtracker.data.local.entity.ExerciseEntity
import kotlinx.coroutines.flow.Flow

class ExerciseRepository(private val exerciseDao: ExerciseDao) {
    fun getAllExercises(): Flow<List<ExerciseEntity>> = exerciseDao.getAllExercises()

    fun getByMuscleGroup(group: String): Flow<List<ExerciseEntity>> =
        exerciseDao.getByMuscleGroup(group)

    fun search(query: String): Flow<List<ExerciseEntity>> = exerciseDao.search(query)

    suspend fun addCustomExercise(exercise: ExerciseEntity): Long = exerciseDao.insert(exercise)
}
