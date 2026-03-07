package com.bbr.mygymtracker.data.repository

import com.bbr.mygymtracker.data.local.dao.UserProfileDao
import com.bbr.mygymtracker.data.local.entity.UserProfileEntity
import kotlinx.coroutines.flow.Flow

class UserRepository(private val userProfileDao: UserProfileDao) {
    fun getProfile(): Flow<UserProfileEntity?> = userProfileDao.getProfile()

    suspend fun saveProfile(profile: UserProfileEntity) = userProfileDao.upsert(profile)

    suspend fun hasProfile(): Boolean = userProfileDao.count() > 0
}
