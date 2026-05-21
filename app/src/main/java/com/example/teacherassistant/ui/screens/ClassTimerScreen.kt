package com.example.teacherassistant.ui.screens

import android.os.Build
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.teacherassistant.util.AlarmScheduler
import com.example.teacherassistant.util.NotificationUtils
import com.example.teacherassistant.util.VibrationUtils
import com.example.teacherassistant.viewmodel.ClassTimerViewModel
import com.example.teacherassistant.viewmodel.TimerAlert

private fun formatSeconds(totalSeconds: Int): String {
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return "%02d:%02d".format(minutes, seconds)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClassTimerScreen(
    courseId: Long,
    viewModel: ClassTimerViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val state by viewModel.timerState(courseId).collectAsStateWithLifecycle()
    var dialogMessage by remember { mutableStateOf<String?>(null) }
    var alarmsScheduled by remember { mutableStateOf(false) }

    LaunchedEffect(courseId) {
        viewModel.startClass()
    }

    LaunchedEffect(state.isRunning, state.elapsedSeconds, state.course, state.reminders) {
        if (state.isRunning && state.elapsedSeconds == 0 && state.course != null && !alarmsScheduled) {
            if (AlarmScheduler.canScheduleExactAlarms(context)) {
                AlarmScheduler.scheduleClassAlarms(
                    context = context,
                    course = state.course!!,
                    reminders = state.reminders,
                    startAtMillis = System.currentTimeMillis()
                )
            }
            alarmsScheduled = true
        }
    }

    LaunchedEffect(state.elapsedSeconds, state.isRunning, state.isPaused, state.classEnded, state.reminders) {
        viewModel.processReminders(state)
    }

    LaunchedEffect(Unit) {
        viewModel.alerts.collect { alert ->
            when (alert) {
                is TimerAlert.ReminderReached -> {
                    if (alert.reminder.vibrate) {
                        VibrationUtils.vibrateOnce(context = context)
                    }
                    NotificationUtils.notifyReminder(
                        context = context,
                        title = "课堂提醒",
                        content = alert.reminder.title
                    )
                    dialogMessage = "提醒：${alert.reminder.title}"
                }
                TimerAlert.ClassFinished -> {
                    VibrationUtils.vibrateOnce(context = context, milliseconds = 500L)
                    NotificationUtils.notifyReminder(
                        context = context,
                        title = "课堂结束",
                        content = "本节课已结束"
                    )
                    dialogMessage = "本节课已结束"
                }
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("上课计时") },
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
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !AlarmScheduler.canScheduleExactAlarms(context)) {
                item {
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("后台精确提醒未授权，当前仅保证前台计时提醒。")
                            Button(
                                onClick = { context.startActivity(AlarmScheduler.buildExactAlarmPermissionIntent()) },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("开启精确闹钟权限")
                            }
                        }
                    }
                }
            }
            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("课程：${state.course?.courseName ?: "未知"}")
                        Text("班级：${state.course?.className ?: "未知"}")
                        Text("总时长：${state.course?.durationMinutes ?: 0} 分钟")
                        Text("已上课：${formatSeconds(state.elapsedSeconds)}")
                        Text("剩余时间：${formatSeconds(state.remainingSeconds)}", style = MaterialTheme.typography.headlineMedium)
                    }
                }
            }
            item {
                if (!state.isRunning && !state.classEnded) {
                    Button(onClick = { viewModel.startClass() }, modifier = Modifier.fillMaxWidth()) { Text("开始") }
                } else if (state.isRunning && !state.isPaused) {
                    Button(onClick = { viewModel.pauseClass() }, modifier = Modifier.fillMaxWidth()) { Text("暂停") }
                } else if (state.isRunning && state.isPaused) {
                    Button(onClick = { viewModel.resumeClass() }, modifier = Modifier.fillMaxWidth()) { Text("继续") }
                }
            }
            item {
                Button(
                    onClick = {
                        if (state.course != null) {
                            AlarmScheduler.cancelClassAlarms(context, state.course!!, state.reminders)
                        }
                        viewModel.endClass()
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = state.isRunning || state.isPaused
                ) {
                    Text("结束本节课")
                }
            }
            item { Text("提醒节点状态") }
            if (state.reminders.isEmpty()) {
                item { Text("暂无提醒节点") }
            } else {
                items(state.reminders, key = { it.id }) { reminder ->
                    val done = state.triggeredReminderIds.contains(reminder.id)
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("${reminder.minuteOffset} 分钟：${reminder.title}")
                            Text(if (done) "状态：已触发" else "状态：未触发")
                        }
                    }
                }
            }
        }
    }

    if (dialogMessage != null) {
        AlertDialog(
            onDismissRequest = { dialogMessage = null },
            title = { Text("课堂提醒") },
            text = { Text(dialogMessage ?: "") },
            confirmButton = { TextButton(onClick = { dialogMessage = null }) { Text("知道了") } }
        )
    }
}
