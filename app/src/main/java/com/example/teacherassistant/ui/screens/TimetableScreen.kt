package com.example.teacherassistant.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.teacherassistant.viewmodel.CourseViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TimetableScreen(
    viewModel: CourseViewModel,
    onBack: () -> Unit,
    onAddCourse: () -> Unit,
    onOpenCourseDetail: (Long) -> Unit
) {
    val allCourses by viewModel.allCourses.collectAsStateWithLifecycle()
    var selectedWeekday by remember { mutableIntStateOf(1) }
    val weekdayCourses = allCourses.filter { it.weekday == selectedWeekday }.sortedBy { it.section }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("课程表") },
                navigationIcon = {
                    TextButton(onClick = onBack) { Text("返回") }
                }
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    (1..7).forEach { weekday ->
                        FilterChip(
                            selected = selectedWeekday == weekday,
                            onClick = { selectedWeekday = weekday },
                            label = { Text("周$weekday") }
                        )
                    }
                }
            }
            item {
                Button(onClick = onAddCourse, modifier = Modifier.fillMaxWidth()) {
                    Text("新增课程")
                }
            }
            if (weekdayCourses.isEmpty()) {
                item { Text("当天暂无课程") }
            } else {
                items(weekdayCourses, key = { it.id }) { course ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenCourseDetail(course.id) }
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text("第${course.section}节 ${course.courseName}", style = MaterialTheme.typography.titleMedium)
                            Text("${course.className} | ${course.location}")
                            Text("开始时间 ${course.startTime}，时长 ${course.durationMinutes} 分钟")
                        }
                    }
                }
            }
        }
    }
}
