package com.example.teacherassistant.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.teacherassistant.data.entity.CalendarEventEntity
import com.example.teacherassistant.viewmodel.CalendarViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EventEditScreen(
    date: String,
    eventId: Long?,
    viewModel: CalendarViewModel,
    onBack: () -> Unit
) {
    val existingEventFlow = remember(eventId) {
        if (eventId != null && eventId > 0L) viewModel.eventById(eventId) else null
    }
    val existingEvent by existingEventFlow?.collectAsStateWithLifecycle() ?: remember { mutableStateOf(null) }

    var time by remember { mutableStateOf("") }
    var title by remember { mutableStateOf("") }
    var content by remember { mutableStateOf("") }
    var important by remember { mutableStateOf(false) }

    LaunchedEffect(existingEvent?.id) {
        existingEvent?.let {
            time = it.time ?: ""
            title = it.title
            content = it.content
            important = it.important
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (eventId == null) "新增事项" else "编辑事项") },
                navigationIcon = { TextButton(onClick = onBack) { Text("返回") } }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(value = date, onValueChange = {}, enabled = false, label = { Text("日期") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = time, onValueChange = { time = it }, label = { Text("时间（可空，如 08:00）") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("标题") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = content, onValueChange = { content = it }, label = { Text("内容") }, modifier = Modifier.fillMaxWidth())
            Button(onClick = { important = !important }, modifier = Modifier.fillMaxWidth()) {
                Text("重要事项：${if (important) "是" else "否"}")
            }
            Button(
                onClick = {
                    val now = System.currentTimeMillis()
                    viewModel.saveEvent(
                        CalendarEventEntity(
                            id = existingEvent?.id ?: 0L,
                            date = date,
                            time = time.trim().ifBlank { null },
                            title = title.trim(),
                            content = content.trim(),
                            important = important,
                            createdAt = existingEvent?.createdAt ?: now,
                            updatedAt = now
                        )
                    )
                    onBack()
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = title.isNotBlank()
            ) {
                Text("保存")
            }
            if (existingEvent != null) {
                Button(
                    onClick = {
                        viewModel.deleteEvent(existingEvent!!)
                        onBack()
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("删除事项")
                }
            }
        }
    }
}
