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
import com.example.teacherassistant.data.entity.ReminderEntity
import com.example.teacherassistant.viewmodel.ReminderViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReminderEditScreen(
    courseId: Long,
    reminderId: Long?,
    viewModel: ReminderViewModel,
    onBack: () -> Unit
) {
    val reminderFlow = remember(courseId, reminderId) {
        if (reminderId != null && reminderId > 0) viewModel.reminderById(courseId, reminderId) else null
    }
    val existingReminder by reminderFlow?.collectAsStateWithLifecycle() ?: remember { mutableStateOf(null) }

    var minuteOffset by remember { mutableStateOf("5") }
    var title by remember { mutableStateOf("") }
    var vibrate by remember { mutableStateOf(true) }

    LaunchedEffect(existingReminder?.id) {
        existingReminder?.let {
            minuteOffset = it.minuteOffset.toString()
            title = it.title
            vibrate = it.vibrate
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (reminderId == null) "新增提醒节点" else "编辑提醒节点") },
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
            OutlinedTextField(
                value = minuteOffset,
                onValueChange = { minuteOffset = it },
                label = { Text("第几分钟提醒") },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("提醒内容") },
                modifier = Modifier.fillMaxWidth()
            )
            Button(onClick = { vibrate = !vibrate }, modifier = Modifier.fillMaxWidth()) {
                Text("震动提醒：${if (vibrate) "开启" else "关闭"}")
            }
            Button(
                onClick = {
                    viewModel.saveReminder(
                        ReminderEntity(
                            id = existingReminder?.id ?: 0L,
                            courseId = courseId,
                            minuteOffset = (minuteOffset.toIntOrNull() ?: 5).coerceAtLeast(1),
                            title = title.trim(),
                            vibrate = vibrate
                        )
                    )
                    onBack()
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = title.isNotBlank()
            ) {
                Text("保存")
            }
            if (existingReminder != null) {
                Button(
                    onClick = {
                        viewModel.deleteReminder(existingReminder!!)
                        onBack()
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("删除节点")
                }
            }
        }
    }
}
