package com.example.teacherassistant.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.teacherassistant.data.entity.CourseEntity
import com.example.teacherassistant.data.entity.ReminderEntity
import com.example.teacherassistant.data.repository.CourseRepository
import com.example.teacherassistant.data.repository.ReminderRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class TimerUiState(
    val course: CourseEntity? = null,
    val reminders: List<ReminderEntity> = emptyList(),
    val isRunning: Boolean = false,
    val isPaused: Boolean = false,
    val elapsedSeconds: Int = 0,
    val triggeredReminderIds: Set<Long> = emptySet(),
    val classEnded: Boolean = false
) {
    val totalSeconds: Int get() = (course?.durationMinutes ?: 0) * 60
    val remainingSeconds: Int get() = (totalSeconds - elapsedSeconds).coerceAtLeast(0)
}

sealed class TimerAlert {
    data class ReminderReached(val reminder: ReminderEntity) : TimerAlert()
    data object ClassFinished : TimerAlert()
}

class ClassTimerViewModel(
    courseRepository: CourseRepository,
    private val reminderRepository: ReminderRepository
) : ViewModel() {
    private var tickerJob: Job? = null
    private var startEpochMillis: Long = 0L
    private var pausedTotalMillis: Long = 0L
    private var pauseStartMillis: Long = 0L

    private val _elapsedSeconds = MutableStateFlow(0)
    private val _isRunning = MutableStateFlow(false)
    private val _isPaused = MutableStateFlow(false)
    private val _triggeredIds = MutableStateFlow<Set<Long>>(emptySet())
    private val _classEnded = MutableStateFlow(false)
    private val _alerts = MutableSharedFlow<TimerAlert>(extraBufferCapacity = 8)

    val alerts = _alerts.asSharedFlow()

    val courses = courseRepository.observeAllCourses().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    fun timerState(courseId: Long): StateFlow<TimerUiState> {
        val remindersFlow = reminderRepository.observeByCourseId(courseId)
        return combine(courses, remindersFlow) { coursesList, reminders ->
            TimerUiState(
                course = coursesList.find { it.id == courseId },
                reminders = reminders
            )
        }
            .combine(_isRunning) { state, isRunning -> state.copy(isRunning = isRunning) }
            .combine(_isPaused) { state, isPaused -> state.copy(isPaused = isPaused) }
            .combine(_elapsedSeconds) { state, elapsed -> state.copy(elapsedSeconds = elapsed) }
            .combine(_triggeredIds) { state, triggered -> state.copy(triggeredReminderIds = triggered) }
            .combine(_classEnded) { state, ended -> state.copy(classEnded = ended) }
            .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = TimerUiState()
        )
    }

    fun startClass() {
        if (_isRunning.value) return
        _isRunning.value = true
        _isPaused.value = false
        _classEnded.value = false
        _triggeredIds.value = emptySet()
        _elapsedSeconds.value = 0
        pausedTotalMillis = 0L
        pauseStartMillis = 0L
        startEpochMillis = System.currentTimeMillis()
        startTicker()
    }

    fun pauseClass() {
        if (!_isRunning.value || _isPaused.value) return
        _isPaused.value = true
        pauseStartMillis = System.currentTimeMillis()
    }

    fun resumeClass() {
        if (!_isRunning.value || !_isPaused.value) return
        _isPaused.value = false
        if (pauseStartMillis > 0L) {
            pausedTotalMillis += System.currentTimeMillis() - pauseStartMillis
        }
        pauseStartMillis = 0L
    }

    fun endClass() {
        _isRunning.value = false
        _isPaused.value = false
        _classEnded.value = true
        tickerJob?.cancel()
        viewModelScope.launch { _alerts.emit(TimerAlert.ClassFinished) }
    }

    private fun startTicker() {
        tickerJob?.cancel()
        tickerJob = viewModelScope.launch {
            while (_isRunning.value) {
                if (!_isPaused.value) {
                    val elapsedMillis = System.currentTimeMillis() - startEpochMillis - pausedTotalMillis
                    _elapsedSeconds.value = (elapsedMillis / 1000L).toInt().coerceAtLeast(0)
                }
                delay(1000L)
            }
        }
    }

    fun processReminders(state: TimerUiState) {
        if (!state.isRunning || state.isPaused || state.classEnded) return
        viewModelScope.launch {
            val triggeredNow = mutableSetOf<Long>()
            state.reminders.forEach { reminder ->
                val targetSeconds = reminder.minuteOffset * 60
                if (state.elapsedSeconds >= targetSeconds && !state.triggeredReminderIds.contains(reminder.id)) {
                    triggeredNow.add(reminder.id)
                    _alerts.emit(TimerAlert.ReminderReached(reminder))
                }
            }
            if (triggeredNow.isNotEmpty()) {
                _triggeredIds.value = _triggeredIds.value + triggeredNow
            }
            if (state.remainingSeconds <= 0 && !state.classEnded) {
                _isRunning.value = false
                _classEnded.value = true
                _alerts.emit(TimerAlert.ClassFinished)
            }
        }
    }
}

class ClassTimerViewModelFactory(
    private val courseRepository: CourseRepository,
    private val reminderRepository: ReminderRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ClassTimerViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return ClassTimerViewModel(courseRepository, reminderRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
