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
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.teacherassistant.util.TimeUtils
import com.example.teacherassistant.viewmodel.CalendarViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalendarScreen(
    viewModel: CalendarViewModel,
    onBack: () -> Unit,
    onAddEvent: (String) -> Unit,
    onEditEvent: (String, Long) -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var dateInput by remember(uiState.selectedDate) { mutableStateOf(uiState.selectedDate) }
    var errorText by remember { mutableStateOf<String?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("日历事项") },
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
                OutlinedTextField(
                    value = dateInput,
                    onValueChange = { dateInput = it },
                    label = { Text("日期（yyyy-MM-dd）") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
            item {
                Button(onClick = {
                    val targetDate = dateInput.trim()
                    if (TimeUtils.isValidDate(targetDate)) {
                        errorText = null
                        viewModel.selectDate(targetDate)
                    } else {
                        errorText = "日期格式错误，请使用 yyyy-MM-dd"
                    }
                }, modifier = Modifier.fillMaxWidth()) {
                    Text("切换日期")
                }
            }
            if (errorText != null) {
                item { Text(errorText!!) }
            }
            item {
                Button(onClick = { onAddEvent(uiState.selectedDate) }, modifier = Modifier.fillMaxWidth()) {
                    Text("新增事项")
                }
            }
            if (uiState.events.isEmpty()) {
                item { Text("该日期暂无事项") }
            } else {
                items(uiState.events, key = { it.id }) { event ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(if (event.time.isNullOrBlank()) event.title else "${event.time} ${event.title}")
                            Text(event.content)
                            Text("重要：${if (event.important) "是" else "否"}")
                            Button(onClick = { onEditEvent(uiState.selectedDate, event.id) }, modifier = Modifier.fillMaxWidth()) {
                                Text("编辑事项")
                            }
                        }
                    }
                }
            }
        }
    }
}
