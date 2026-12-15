package com.wavi.app.core.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface WaviDao {
    @Query("SELECT * FROM user_profiles WHERE username = :username LIMIT 1")
    suspend fun findUserByUsername(username: String): UserProfileEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertUser(user: UserProfileEntity)

    @Query("UPDATE user_profiles SET passwordHash = :newPasswordHash WHERE username = :username")
    suspend fun updatePasswordHash(username: String, newPasswordHash: String)

    @Query("UPDATE user_profiles SET rememberMe = :rememberMe WHERE username = :username")
    suspend fun updateRememberMe(username: String, rememberMe: Boolean)

    @Insert
    suspend fun insertLoginHistory(entry: LoginHistoryEntity)

    @Query("SELECT * FROM login_history WHERE username = :username ORDER BY loginAtEpochMs DESC LIMIT 20")
    fun observeLoginHistory(username: String): Flow<List<LoginHistoryEntity>>

    @Query("UPDATE login_history SET isActive = 0 WHERE username = :username")
    suspend fun deactivateAllSessions(username: String)
}
