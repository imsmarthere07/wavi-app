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

    // Phase 2: Study
    @Query("SELECT * FROM study_profiles WHERE username = :username LIMIT 1")
    fun observeStudyProfile(username: String): Flow<StudyProfileEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertStudyProfile(profile: StudyProfileEntity)

    // Phase 2: Schedule
    @Query("SELECT * FROM schedule_tasks WHERE username = :username ORDER BY id DESC")
    fun observeScheduleTasks(username: String): Flow<List<ScheduleTaskEntity>>

    @Insert
    suspend fun insertScheduleTask(task: ScheduleTaskEntity)

    @Query("UPDATE schedule_tasks SET isCompleted = :completed WHERE id = :id")
    suspend fun setScheduleTaskCompleted(id: Long, completed: Boolean)

    // Phase 2: Content Studio
    @Query("SELECT * FROM content_ideas WHERE username = :username ORDER BY id DESC")
    fun observeContentIdeas(username: String): Flow<List<ContentIdeaEntity>>

    @Insert
    suspend fun insertContentIdea(idea: ContentIdeaEntity)

    @Query("UPDATE content_ideas SET isCompleted = :completed WHERE id = :id")
    suspend fun setContentIdeaCompleted(id: Long, completed: Boolean)

    // Phase 4: Quick Notes
    @Query("SELECT * FROM quick_notes WHERE username = :username ORDER BY updatedAtEpochMs DESC")
    fun observeNotes(username: String): Flow<List<QuickNoteEntity>>

    @Insert
    suspend fun insertNote(note: QuickNoteEntity)

    // Phase 3 & 5: Messages (Online + Offline Mesh)
    @Query("SELECT * FROM chat_messages WHERE peerName = :peerName ORDER BY sentAtEpochMs ASC")
    fun observeMessagesForPeer(peerName: String): Flow<List<ChatMessageEntity>>

    @Insert
    suspend fun insertMessage(msg: ChatMessageEntity)
}
