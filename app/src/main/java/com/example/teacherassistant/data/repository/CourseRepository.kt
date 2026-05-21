package com.example.teacherassistant.data.repository

import com.example.teacherassistant.data.entity.CourseEntity
import com.example.teacherassistant.data.local.CourseDao
import kotlinx.coroutines.flow.Flow

class CourseRepository(private val courseDao: CourseDao) {
    fun observeAllCourses(): Flow<List<CourseEntity>> = courseDao.observeAllCourses()
    suspend fun getCourseById(id: Long): CourseEntity? = courseDao.getCourseById(id)
    suspend fun insertCourse(course: CourseEntity): Long = courseDao.insertCourse(course)
    suspend fun updateCourse(course: CourseEntity) = courseDao.updateCourse(course)
    suspend fun deleteCourse(course: CourseEntity) = courseDao.deleteCourse(course)
}
