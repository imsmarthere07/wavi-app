package com.wavi.app.core.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profiles")
data class UserProfileEntity(
    @PrimaryKey val username: String,
    val profileName: String,
    val deviceId: String,
    val passwordHash: String,
    val secretQuestion: String,
    val secretAnswerHash: String,
    val recoveryCodeHash: String,
    val rememberMe: Boolean,
    val createdAtEpochMs: Long
)

@Entity(tableName = "login_history")
data class LoginHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val username: String,
    val deviceId: String,
    val loginAtEpochMs: Long,
    val isActive: Boolean
)
