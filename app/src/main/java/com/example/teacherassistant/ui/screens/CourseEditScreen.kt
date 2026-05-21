package com.example.teacherassistant.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.teacherassistant.data.entity.CourseEntity
import com.example.teacherassistant.viewmodel.CourseViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CourseEditScreen(
    viewModel: CourseViewModel,
    courseId: Long?,
    onBack: () -> Unit
) {
    val existingCourseFlow = remember(courseId) {
        if (courseId != null && courseId > 0) viewModel.getCourseById(courseId) else null
    }
    val existingCourse by existingCourseFlow?.collectAsStateWithLifecycle() ?: remember { mutableStateOf(null) }

    var id by remember { mutableLongStateOf(0L) }
    var courseName by remember { mutableStateOf("") }
    var className by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }
    var weekdayText by remember { mutableStateOf("1") }
    var sectionText by remember { mutableStateOf("1") }
    var startTime by remember { mutableStateOf("08:00") }
    var durationText by remember { mutableStateOf("40") }
    var note by remember { mutableStateOf("") }

    LaunchedEffect(existingCourse?.id) {
        existingCourse?.let { course ->
            id = course.id
            courseName = course.courseName
            className = course.className
            location = course.location
            weekdayText = course.weekday.toString()
            sectionText = course.section.toString()
            startTime = course.startTime
            durationText = course.durationMinutes.toString()
            note = course.note
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (courseId == null) "新增课程" else "编辑课程") },
                navigationIcon = { TextButton(onClick = onBack) { Text("返回") } }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(value = courseName, onValueChange = { courseName = it }, label = { Text("课程名称") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = className, onValueChange = { className = it }, label = { Text("班级") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = location, onValueChange = { location = it }, label = { Text("地点") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = weekdayText, onValueChange = { weekdayText = it }, label = { Text("星期（1-7）") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = sectionText, onValueChange = { sectionText = it }, label = { Text("节次") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = startTime, onValueChange = { startTime = it }, label = { Text("开始时间（如 08:00）") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = durationText, onValueChange = { durationText = it }, label = { Text("时长（分钟）") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = note, onValueChange = { note = it }, label = { Text("备注") }, modifier = Modifier.fillMaxWidth())

            Button(
                onClick = {
                    val weekday = weekdayText.toIntOrNull() ?: 1
                    val section = sectionText.toIntOrNull() ?: 1
                    val duration = durationText.toIntOrNull() ?: 40
                    viewModel.saveCourse(
                        CourseEntity(
                            id = id,
                            courseName = courseName.trim(),
                            className = className.trim(),
                            location = location.trim(),
                            weekday = weekday.coerceIn(1, 7),
                            section = section.coerceAtLeast(1),
                            startTime = startTime.trim(),
                            durationMinutes = duration.coerceAtLeast(1),
                            note = note.trim()
                        )
                    )
                    onBack()
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = courseName.isNotBlank() && className.isNotBlank()
            ) {
                Text("保存")
            }
            if (courseId != null && courseId > 0 && existingCourse != null) {
                Button(
                    onClick = {
                        viewModel.deleteCourse(existingCourse!!)
                        onBack()
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("删除课程")
                }
            }
        }
    }
}
