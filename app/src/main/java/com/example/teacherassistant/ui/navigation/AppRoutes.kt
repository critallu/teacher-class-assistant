package com.example.teacherassistant.ui.navigation

object AppRoutes {
    const val HOME = "home"
    const val TIMETABLE = "timetable"
    const val COURSE_EDIT = "course_edit"
    const val COURSE_EDIT_WITH_ID = "course_edit/{courseId}"
    const val COURSE_DETAIL_WITH_ID = "course_detail/{courseId}"
    const val REMINDER_EDIT = "reminder_edit/{courseId}"
    const val REMINDER_EDIT_WITH_ID = "reminder_edit/{courseId}/{reminderId}"
    const val CLASS_TIMER_WITH_ID = "class_timer/{courseId}"
    const val CALENDAR = "calendar"
    const val EVENT_EDIT = "event_edit/{date}"
    const val EVENT_EDIT_WITH_ID = "event_edit/{date}/{eventId}"
}
