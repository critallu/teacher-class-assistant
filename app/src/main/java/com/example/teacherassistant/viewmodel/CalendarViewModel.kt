package com.example.teacherassistant.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.teacherassistant.data.entity.CalendarEventEntity
import com.example.teacherassistant.data.repository.CalendarRepository
import com.example.teacherassistant.util.TimeUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class CalendarUiState(
    val selectedDate: String = TimeUtils.todayDateString(),
    val events: List<CalendarEventEntity> = emptyList()
)

class CalendarViewModel(
    private val calendarRepository: CalendarRepository
) : ViewModel() {
    private val selectedDate = MutableStateFlow(TimeUtils.todayDateString())

    val uiState: StateFlow<CalendarUiState> = selectedDate.flatMapLatest { date ->
        calendarRepository.observeByDate(date).map { list ->
            CalendarUiState(selectedDate = date, events = list)
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = CalendarUiState()
    )

    fun selectDate(date: String) {
        selectedDate.value = date
    }

    fun eventById(eventId: Long): StateFlow<CalendarEventEntity?> {
        return uiState.map { state -> state.events.find { it.id == eventId } }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )
    }

    fun saveEvent(event: CalendarEventEntity) {
        viewModelScope.launch {
            if (event.id == 0L) {
                calendarRepository.insertEvent(event)
            } else {
                calendarRepository.updateEvent(event.copy(updatedAt = System.currentTimeMillis()))
            }
        }
    }

    fun deleteEvent(event: CalendarEventEntity) {
        viewModelScope.launch {
            calendarRepository.deleteEvent(event)
        }
    }
}

class CalendarViewModelFactory(
    private val calendarRepository: CalendarRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(CalendarViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return CalendarViewModel(calendarRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
