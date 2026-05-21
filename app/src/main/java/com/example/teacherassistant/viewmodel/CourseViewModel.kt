package com.example.teacherassistant.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.teacherassistant.data.entity.CourseEntity
import com.example.teacherassistant.data.repository.CourseRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class TimetableUiState(
    val selectedWeekday: Int = 1,
    val allCourses: List<CourseEntity> = emptyList()
) {
    val weekdayCourses: List<CourseEntity>
        get() = allCourses.filter { it.weekday == selectedWeekday }.sortedBy { it.section }
}

class CourseViewModel(
    private val courseRepository: CourseRepository
) : ViewModel() {
    private val coursesFlow = courseRepository.observeAllCourses()

    val allCourses: StateFlow<List<CourseEntity>> = coursesFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    fun getCourseById(courseId: Long): StateFlow<CourseEntity?> {
        return coursesFlow.map { list -> list.find { it.id == courseId } }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )
    }

    fun saveCourse(course: CourseEntity) {
        viewModelScope.launch {
            if (course.id == 0L) {
                courseRepository.insertCourse(course)
            } else {
                courseRepository.updateCourse(course)
            }
        }
    }

    fun deleteCourse(course: CourseEntity) {
        viewModelScope.launch {
            courseRepository.deleteCourse(course)
        }
    }
}

class CourseViewModelFactory(
    private val courseRepository: CourseRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(CourseViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return CourseViewModel(courseRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
