package com.example.teacherassistant.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.teacherassistant.viewmodel.CourseViewModel
import com.example.teacherassistant.viewmodel.ReminderViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CourseDetailScreen(
    courseId: Long,
    courseViewModel: CourseViewModel,
    reminderViewModel: ReminderViewModel,
    onBack: () -> Unit,
    onEditCourse: (Long) -> Unit,
    onAddReminder: (Long) -> Unit,
    onEditReminder: (Long, Long) -> Unit,
    onStartClass: (Long) -> Unit
) {
    val course by courseViewModel.getCourseById(courseId).collectAsStateWithLifecycle()
    val reminders by reminderViewModel.remindersByCourse(courseId).collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("课程详情") },
                navigationIcon = { TextButton(onClick = onBack) { Text("返回") } }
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
                if (course == null) {
                    Text("课程不存在")
                } else {
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("课程：${course!!.courseName}")
                            Text("班级：${course!!.className}")
                            Text("地点：${course!!.location}")
                            Text("时间：周${course!!.weekday} 第${course!!.section}节 ${course!!.startTime}")
                            Text("时长：${course!!.durationMinutes} 分钟")
                            Text("备注：${course!!.note.ifBlank { "无" }}")
                        }
                    }
                }
            }
            item {
                Button(onClick = { onEditCourse(courseId) }, modifier = Modifier.fillMaxWidth(), enabled = course != null) {
                    Text("编辑课程")
                }
            }
            item {
                Button(onClick = { onStartClass(courseId) }, modifier = Modifier.fillMaxWidth(), enabled = course != null) {
                    Text("开始上课")
                }
            }
            item {
                Button(onClick = { onAddReminder(courseId) }, modifier = Modifier.fillMaxWidth(), enabled = course != null) {
                    Text("新增倒计时节点")
                }
            }
            item { Text("倒计时节点") }
            if (reminders.isEmpty()) {
                item { Text("暂无节点") }
            } else {
                items(reminders, key = { it.id }) { reminder ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("${reminder.minuteOffset} 分钟：${reminder.title}")
                            Text("震动提醒：${if (reminder.vibrate) "是" else "否"}")
                            Button(
                                onClick = { onEditReminder(courseId, reminder.id) },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("编辑节点")
                            }
                        }
                    }
                }
            }
        }
    }
}
