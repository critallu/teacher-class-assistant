package com.example.teacherassistant.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.teacherassistant.viewmodel.HomeViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    onOpenTimetable: () -> Unit,
    onOpenCalendar: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(topBar = { TopAppBar(title = { Text("教师课堂助手") }) }) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("今日课程", style = MaterialTheme.typography.titleMedium)
                        if (uiState.todayCourses.isEmpty()) {
                            Text("今天暂无课程")
                        } else {
                            uiState.todayCourses.forEach {
                                Text("第${it.section}节 ${it.courseName}（${it.className}）${it.startTime}")
                            }
                        }
                    }
                }
            }
            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("今日重要事项", style = MaterialTheme.typography.titleMedium)
                        if (uiState.todayImportantEvents.isEmpty()) {
                            Text("今天暂无重要事项")
                        } else {
                            uiState.todayImportantEvents.forEach { event ->
                                Text(if (event.time.isNullOrBlank()) event.title else "${event.time} ${event.title}")
                            }
                        }
                    }
                }
            }
            item {
                Button(onClick = onOpenTimetable, modifier = Modifier.fillMaxWidth()) {
                    Text("进入课程表")
                }
            }
            item {
                Button(onClick = onOpenCalendar, modifier = Modifier.fillMaxWidth()) {
                    Text("进入日历事项")
                }
            }
        }
    }
}
