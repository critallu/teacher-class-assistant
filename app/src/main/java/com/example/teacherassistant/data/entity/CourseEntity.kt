package com.example.teacherassistant.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "courses")
data class CourseEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val courseName: String,
    val className: String,
    val location: String,
    val weekday: Int,
    val section: Int,
    val startTime: String,
    val durationMinutes: Int,
    val note: String
)
