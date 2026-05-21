package com.example.teacherassistant.util

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException

object TimeUtils {
    private val dateFormatter = DateTimeFormatter.ISO_LOCAL_DATE

    fun todayDateString(): String = LocalDate.now().format(dateFormatter)

    fun isValidDate(date: String): Boolean {
        return try {
            LocalDate.parse(date, dateFormatter)
            true
        } catch (_: DateTimeParseException) {
            false
        }
    }

    fun todayWeekday(): Int {
        return when (LocalDate.now().dayOfWeek) {
            DayOfWeek.MONDAY -> 1
            DayOfWeek.TUESDAY -> 2
            DayOfWeek.WEDNESDAY -> 3
            DayOfWeek.THURSDAY -> 4
            DayOfWeek.FRIDAY -> 5
            DayOfWeek.SATURDAY -> 6
            DayOfWeek.SUNDAY -> 7
        }
    }
}
