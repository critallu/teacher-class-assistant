package com.example.teacherassistant.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.teacherassistant.data.entity.CalendarEventEntity
import com.example.teacherassistant.data.entity.CourseEntity
import com.example.teacherassistant.data.repository.CalendarRepository
import com.example.teacherassistant.data.repository.CourseRepository
import com.example.teacherassistant.util.TimeUtils
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class HomeUiState(
    val todayCourses: List<CourseEntity> = emptyList(),
    val todayImportantEvents: List<CalendarEventEntity> = emptyList()
)

class HomeViewModel(
    courseRepository: CourseRepository,
    calendarRepository: CalendarRepository
) : ViewModel() {
    private val todayDate = TimeUtils.todayDateString()
    private val todayWeekday = TimeUtils.todayWeekday()

    val uiState: StateFlow<HomeUiState> = combine(
        courseRepository.observeAllCourses(),
        calendarRepository.observeImportantByDate(todayDate)
    ) { courses, importantEvents ->
        HomeUiState(
            todayCourses = courses.filter { it.weekday == todayWeekday }.sortedBy { it.section },
            todayImportantEvents = importantEvents
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = HomeUiState()
    )

    // TODO: 第四阶段增加跨天自动刷新逻辑
}

class HomeViewModelFactory(
    private val courseRepository: CourseRepository,
    private val calendarRepository: CalendarRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(HomeViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return HomeViewModel(courseRepository, calendarRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
