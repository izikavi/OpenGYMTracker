package com.bbr.mygymtracker.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profile")
data class UserProfileEntity(
    @PrimaryKey val id: Int = 1,
    val name: String,
    val age: Int,
    val heightMm: Long,
    val weightGrams: Long,
    val activityLevel: String,
    val updatedAt: Long
)
