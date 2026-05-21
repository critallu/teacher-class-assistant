package com.example.teacherassistant.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "calendar_events")
data class CalendarEventEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val date: String,
    val time: String?,
    val title: String,
    val content: String,
    val important: Boolean,
    val createdAt: Long,
    val updatedAt: Long
)
