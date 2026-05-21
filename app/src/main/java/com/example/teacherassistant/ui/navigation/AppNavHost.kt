package com.example.teacherassistant.ui.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.teacherassistant.AppContainer
import com.example.teacherassistant.ui.screens.CalendarScreen
import com.example.teacherassistant.ui.screens.ClassTimerScreen
import com.example.teacherassistant.ui.screens.CourseDetailScreen
import com.example.teacherassistant.ui.screens.CourseEditScreen
import com.example.teacherassistant.ui.screens.EventEditScreen
import com.example.teacherassistant.ui.screens.HomeScreen
import com.example.teacherassistant.ui.screens.ReminderEditScreen
import com.example.teacherassistant.ui.screens.TimetableScreen
import com.example.teacherassistant.viewmodel.CalendarViewModel
import com.example.teacherassistant.viewmodel.CalendarViewModelFactory
import com.example.teacherassistant.viewmodel.ClassTimerViewModel
import com.example.teacherassistant.viewmodel.ClassTimerViewModelFactory
import com.example.teacherassistant.viewmodel.CourseViewModel
import com.example.teacherassistant.viewmodel.CourseViewModelFactory
import com.example.teacherassistant.viewmodel.HomeViewModel
import com.example.teacherassistant.viewmodel.HomeViewModelFactory
import com.example.teacherassistant.viewmodel.ReminderViewModel
import com.example.teacherassistant.viewmodel.ReminderViewModelFactory

@Composable
fun AppNavHost(container: AppContainer) {
    val navController = rememberNavController()

    val homeViewModel: HomeViewModel = viewModel(
        factory = HomeViewModelFactory(container.courseRepository, container.calendarRepository)
    )
    val courseViewModel: CourseViewModel = viewModel(
        factory = CourseViewModelFactory(container.courseRepository)
    )
    val reminderViewModel: ReminderViewModel = viewModel(
        factory = ReminderViewModelFactory(container.reminderRepository)
    )
    val classTimerViewModel: ClassTimerViewModel = viewModel(
        factory = ClassTimerViewModelFactory(container.courseRepository, container.reminderRepository)
    )
    val calendarViewModel: CalendarViewModel = viewModel(
        factory = CalendarViewModelFactory(container.calendarRepository)
    )

    NavHost(
        navController = navController,
        startDestination = AppRoutes.HOME
    ) {
        composable(AppRoutes.HOME) {
            HomeScreen(
                viewModel = homeViewModel,
                onOpenTimetable = { navController.navigate(AppRoutes.TIMETABLE) },
                onOpenCalendar = { navController.navigate(AppRoutes.CALENDAR) }
            )
        }
        composable(AppRoutes.TIMETABLE) {
            TimetableScreen(
                viewModel = courseViewModel,
                onBack = { navController.popBackStack() },
                onAddCourse = { navController.navigate(AppRoutes.COURSE_EDIT) },
                onOpenCourseDetail = { id -> navController.navigate("course_detail/$id") }
            )
        }
        composable(AppRoutes.COURSE_EDIT) {
            CourseEditScreen(
                viewModel = courseViewModel,
                courseId = null,
                onBack = { navController.popBackStack() }
            )
        }
        composable(
            route = AppRoutes.COURSE_EDIT_WITH_ID,
            arguments = listOf(navArgument("courseId") { type = NavType.LongType })
        ) { backStackEntry ->
            val courseId = backStackEntry.arguments?.getLong("courseId")
            CourseEditScreen(
                viewModel = courseViewModel,
                courseId = courseId,
                onBack = { navController.popBackStack() }
            )
        }
        composable(
            route = AppRoutes.COURSE_DETAIL_WITH_ID,
            arguments = listOf(navArgument("courseId") { type = NavType.LongType })
        ) { backStackEntry ->
            val courseId = backStackEntry.arguments?.getLong("courseId") ?: 0L
            CourseDetailScreen(
                courseId = courseId,
                courseViewModel = courseViewModel,
                reminderViewModel = reminderViewModel,
                onBack = { navController.popBackStack() },
                onEditCourse = { id -> navController.navigate("course_edit/$id") },
                onAddReminder = { id -> navController.navigate("reminder_edit/$id") },
                onEditReminder = { id, reminderId -> navController.navigate("reminder_edit/$id/$reminderId") },
                onStartClass = { id -> navController.navigate("class_timer/$id") }
            )
        }
        composable(
            route = AppRoutes.REMINDER_EDIT,
            arguments = listOf(navArgument("courseId") { type = NavType.LongType })
        ) { backStackEntry ->
            val courseId = backStackEntry.arguments?.getLong("courseId") ?: 0L
            ReminderEditScreen(
                courseId = courseId,
                reminderId = null,
                viewModel = reminderViewModel,
                onBack = { navController.popBackStack() }
            )
        }
        composable(
            route = AppRoutes.REMINDER_EDIT_WITH_ID,
            arguments = listOf(
                navArgument("courseId") { type = NavType.LongType },
                navArgument("reminderId") { type = NavType.LongType }
            )
        ) { backStackEntry ->
            val courseId = backStackEntry.arguments?.getLong("courseId") ?: 0L
            val reminderId = backStackEntry.arguments?.getLong("reminderId")
            ReminderEditScreen(
                courseId = courseId,
                reminderId = reminderId,
                viewModel = reminderViewModel,
                onBack = { navController.popBackStack() }
            )
        }
        composable(
            route = AppRoutes.CLASS_TIMER_WITH_ID,
            arguments = listOf(navArgument("courseId") { type = NavType.LongType })
        ) { backStackEntry ->
            val courseId = backStackEntry.arguments?.getLong("courseId") ?: 0L
            ClassTimerScreen(
                courseId = courseId,
                viewModel = classTimerViewModel,
                onBack = { navController.popBackStack() }
            )
        }
        composable(AppRoutes.CALENDAR) {
            CalendarScreen(
                viewModel = calendarViewModel,
                onBack = { navController.popBackStack() },
                onAddEvent = { date -> navController.navigate("event_edit/$date") },
                onEditEvent = { date, eventId -> navController.navigate("event_edit/$date/$eventId") }
            )
        }
        composable(
            route = AppRoutes.EVENT_EDIT,
            arguments = listOf(navArgument("date") { type = NavType.StringType })
        ) { backStackEntry ->
            val date = backStackEntry.arguments?.getString("date") ?: ""
            EventEditScreen(
                date = date,
                eventId = null,
                viewModel = calendarViewModel,
                onBack = { navController.popBackStack() }
            )
        }
        composable(
            route = AppRoutes.EVENT_EDIT_WITH_ID,
            arguments = listOf(
                navArgument("date") { type = NavType.StringType },
                navArgument("eventId") { type = NavType.LongType }
            )
        ) { backStackEntry ->
            val date = backStackEntry.arguments?.getString("date") ?: ""
            val eventId = backStackEntry.arguments?.getLong("eventId")
            EventEditScreen(
                date = date,
                eventId = eventId,
                viewModel = calendarViewModel,
                onBack = { navController.popBackStack() }
            )
        }
    }
}
