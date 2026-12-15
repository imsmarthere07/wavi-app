package com.wavi.app.core.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [
        UserProfileEntity::class,
        LoginHistoryEntity::class,
        StudyProfileEntity::class,
        ScheduleTaskEntity::class,
        ContentIdeaEntity::class,
        QuickNoteEntity::class,
        ChatMessageEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class WaviDatabase : RoomDatabase() {
    abstract fun waviDao(): WaviDao
}
