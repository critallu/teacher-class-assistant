package com.example.teacherassistant.data.repository

import com.example.teacherassistant.data.entity.CalendarEventEntity
import com.example.teacherassistant.data.local.CalendarEventDao
import kotlinx.coroutines.flow.Flow

class CalendarRepository(private val calendarEventDao: CalendarEventDao) {
    fun observeByDate(date: String): Flow<List<CalendarEventEntity>> = calendarEventDao.observeByDate(date)
    fun observeImportantByDate(date: String): Flow<List<CalendarEventEntity>> = calendarEventDao.observeImportantByDate(date)
    suspend fun insertEvent(event: CalendarEventEntity): Long = calendarEventDao.insertEvent(event)
    suspend fun updateEvent(event: CalendarEventEntity) = calendarEventDao.updateEvent(event)
    suspend fun deleteEvent(event: CalendarEventEntity) = calendarEventDao.deleteEvent(event)
}
