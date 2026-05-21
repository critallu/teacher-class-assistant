package com.example.teacherassistant.data.repository

import com.example.teacherassistant.data.entity.ReminderEntity
import com.example.teacherassistant.data.local.ReminderDao
import kotlinx.coroutines.flow.Flow

class ReminderRepository(private val reminderDao: ReminderDao) {
    fun observeByCourseId(courseId: Long): Flow<List<ReminderEntity>> = reminderDao.observeByCourseId(courseId)
    suspend fun insertReminder(reminder: ReminderEntity): Long = reminderDao.insertReminder(reminder)
    suspend fun updateReminder(reminder: ReminderEntity) = reminderDao.updateReminder(reminder)
    suspend fun deleteReminder(reminder: ReminderEntity) = reminderDao.deleteReminder(reminder)
}
