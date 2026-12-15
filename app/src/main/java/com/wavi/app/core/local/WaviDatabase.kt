package com.wavi.app.core.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [UserProfileEntity::class, LoginHistoryEntity::class],
    version = 1,
    exportSchema = false
)
abstract class WaviDatabase : RoomDatabase() {
    abstract fun waviDao(): WaviDao
}
