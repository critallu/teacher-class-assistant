package com.example.teacherassistant.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.teacherassistant.data.entity.CalendarEventEntity
import com.example.teacherassistant.data.entity.CourseEntity
import com.example.teacherassistant.data.entity.ReminderEntity

@Database(
    entities = [CourseEntity::class, ReminderEntity::class, CalendarEventEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun courseDao(): CourseDao
    abstract fun reminderDao(): ReminderDao
    abstract fun calendarEventDao(): CalendarEventDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "teacher_assistant.db"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
