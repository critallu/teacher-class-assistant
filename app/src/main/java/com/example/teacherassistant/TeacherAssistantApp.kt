package com.example.teacherassistant

import android.app.Application
import com.example.teacherassistant.data.local.AppDatabase
import com.example.teacherassistant.data.repository.CalendarRepository
import com.example.teacherassistant.data.repository.CourseRepository
import com.example.teacherassistant.data.repository.ReminderRepository

class TeacherAssistantApp : Application() {
    lateinit var appContainer: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        appContainer = AppContainer(this)
    }
}

class AppContainer(application: Application) {
    private val database = AppDatabase.getInstance(application)

    val courseRepository = CourseRepository(database.courseDao())
    val reminderRepository = ReminderRepository(database.reminderDao())
    val calendarRepository = CalendarRepository(database.calendarEventDao())
}
