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

@Entity(tableName = "study_profiles")
data class StudyProfileEntity(
    @PrimaryKey val username: String,
    val course: String,
    val targetExam: String,
    val boardOrUniversity: String,
    val dailyGoalHours: Int,
    val streakDays: Int,
    val completedMcqs: Int,
    val correctMcqs: Int
)

@Entity(tableName = "schedule_tasks")
data class ScheduleTaskEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val username: String,
    val title: String,
    val timeLabel: String,
    val category: String,
    val isCompleted: Boolean = false
)

@Entity(tableName = "content_ideas")
data class ContentIdeaEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val username: String,
    val niche: String,
    val topic: String,
    val hook: String,
    val hashtags: String,
    val isCompleted: Boolean = false
)

@Entity(tableName = "quick_notes")
data class QuickNoteEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val username: String,
    val title: String,
    val body: String,
    val updatedAtEpochMs: Long
)

@Entity(tableName = "chat_messages")
data class ChatMessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val peerName: String,
    val senderName: String,
    val text: String,
    val isMine: Boolean,
    val isMeshOffline: Boolean = false,
    val sentAtEpochMs: Long
)
